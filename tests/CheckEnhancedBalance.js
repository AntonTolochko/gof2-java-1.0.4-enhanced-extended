// Shared Enhanced rules, pinned independently of the build inputs and extra catalog entries.
var FileRead = Java.type('GoF2.FileRead');
var GlobalStatus = Java.type('AE.GlobalStatus');
var Globals = Java.type('GoF2.Globals');
var Status = Java.type('GoF2.Status');
var Galaxy = Java.type('GoF2.Galaxy');
var StoryStage = Java.type('GoF2.StoryStage');

function check(ok, message) {
    if (!ok) throw new Error(message);
}

function catalogKeys(type) {
    var field = Java.type('GoF2.' + type).class.getDeclaredField('keys');
    field.setAccessible(true);
    return Java.from(field.get(null)).map(String);
}

var itemKeys = catalogKeys('ItemIds');
var stationKeys = catalogKeys('StationIds');

function checkPrices() {
    // These are the two catalog anchors, before the station-specific spread.
    var prices = {
        'pure-gold': [1200, 4500],
        'pure-titanium': [600, 4050],
        'pure-iron': [150, 1800],
        'pure-uranium': [750, 3375],
        'pure-hacekaite': [600, 2925],
        'pure-brunitium': [645, 3375],
        'pure-wolperite': [525, 2700],
        'pure-uberite': [660, 3600],
        'pure-nagelate': [570, 3330],
        'pure-wueterion': [690, 3105],
        'void-essence': [25000, 25000],
        'yin-co-shadow-ninja': [79800, 91699]
    };
    Object.keys(prices).forEach(function(key) {
        var id = itemKeys.indexOf(key);
        check(id >= 0, 'Missing item ' + key);
        var item = Globals.getItems()[id];
        var actual = [item.getMinPrice(), item.getMaxPrice()];
        check(actual.join() === prices[key].join(), key + ' price anchors: expected ' + prices[key] + ', got ' + actual);
    });
    print('PASS: Enhanced price anchors for all 11 original cores and Shadow Ninja');
}

function checkRecipes() {
    // Keep the ingredient order shown in the Hangar. Resolve each slot to its published key.
    var recipes = {
        'm6-a3-wolverine': 'm6-a1-wulf=1 titan=10 plastics=14 noble-gas=10 energy-cells=5 optics=5',
        'hnookk': 'nsaan=1 hydraulics=14 optics=9 energy-cells=8 pure-titanium=1 mechanical-supplies=9',
        '128mj-railgun': 'mechanical-supplies=5 nanotech=8 energy-cells=11 plastics=8 microchips=15',
        'mass-driver-md-10': 'gold=35 energy-cells=21 mechanical-supplies=16 microchips=20 hydraulics=27',
        'amour-rocket': 'electronics=3 energy-cells=1 plastics=2',
        'intelli-jet': 'com-devices=2 optics=2 microchips=2 mechanical-supplies=1',
        'amr-extinctor': 'radioactive-goods=40 explosives=20 com-devices=7 microchips=5 mechanical-supplies=5 electronics=10',
        'fluxed-matter-shield': 'pure-wueterion=5 electronics=75 mechanical-supplies=20 nanotech=65 microchips=80',
        'tyol': 'pure-titanium=5 pure-uranium=10 pure-iron=5 nanotech=40 plastics=30',
        'rhoda-blackhole': 'electronics=45 energy-cells=17 mechanical-supplies=50 hydraulics=60 pure-wolperite=3',
        'khador-drive': 'void-essence=5 pure-hacekaite=1 pure-wolperite=1 pure-wueterion=1 electronics=40 ' +
                        'mechanical-supplies=70 microchips=75 optics=40',
        'yin-co-shadow-ninja': 'noble-gas=40 chemicals=15 hydraulics=20 optics=40 microchips=10 radioactive-goods=40 pure-uranium=5',
        'gunants-drill': 'nanotech=90 mechanical-supplies=80 hydraulics=90 pure-titanium=10'
    };
    var plans = Object.create(null);
    for each (var plan in Status.getBluePrints()) {
        var product = itemKeys[plan.getIndex()];
        check(!plans[product], 'Duplicate blueprint for ' + product);
        plans[product] = plan;
    }
    Object.keys(recipes).forEach(function(key) {
        var plan = plans[key];
        check(plan && !plan.unlocked, 'Expected a locked blueprint for ' + key);
        var ids = plan.getIngredientList();
        var required = Globals.getItems()[plan.getIndex()].getBlueprintComponentsQuantities();
        check(ids.length === required.length && java.util.Arrays.equals(required, plan.missingComponentsTons),
              key + ' initial ingredient quantities');
        var actual = Java.from(ids).map(function(id, slot) {
            return itemKeys[id] + '=' + required[slot];
        }).join(' ');
        check(actual === recipes[key], key + ' recipe: expected ' + recipes[key] + ', got ' + actual);
    });
    print('PASS: all 13 shared recipes and initial production requirements');
    return plans;
}

function checkOffers(plans) {
    // The agent table retains V3 prices. Check the actual quote and eligibility in the lounge.
    var offers = {
        'm6-a3-wolverine': ['gehlon', 30000],
        'hnookk': ['taygete', 10000],
        '128mj-railgun': ['kallsta-omba', 5000],
        'mass-driver-md-10': ['thynome', 15000],
        'amour-rocket': ['arpalys', 2000],
        'intelli-jet': ['kmirkk', 3000],
        'amr-extinctor': ['likirr', 6000],
        'fluxed-matter-shield': ['zepar', 60000],
        'tyol': ['urda-arcturius', 80000],
        'rhoda-blackhole': ['festus', 40000],
        'yin-co-shadow-ninja': ['ekkide', 50000],
        'gunants-drill': ['var-hastra', 130000]
    };
    var generator = new (Java.type('GoF2.Generator'))();
    var available = Java.type('Main.SpaceLounge').class.getDeclaredMethod('availableBlueprint', Java.type('GoF2.Agent').class);
    available.setAccessible(true);

    function sellersAt(station, product, stage) {
        Status.setCurrentCampaignMission(stage);
        return Java.from(generator.createAgents(station)).filter(function(agent) {
            return agent.getType() === 3 && itemKeys[agent.getSellBlueprintIndex()] === product;
        });
    }

    for each (var agent in Status.getSpecialAgents()) {
        check(agent.getType() !== 3 || itemKeys[agent.getSellBlueprintIndex()] !== 'khador-drive',
              'Khador Drive must remain a story reward');
    }
    Object.keys(offers).forEach(function(key) {
        var stationKey = offers[key][0], price = offers[key][1];
        var stationId = stationKeys.indexOf(stationKey);
        check(stationId >= 0, 'Missing station ' + stationKey);
        var station = Galaxy.getStation(stationId);
        Status.setCurrentStation_andInitSystem_(station);
        check(sellersAt(station, key, StoryStage.DEFEND_ALIOTH).length === 0, key + ' offered too early');
        var sellers = sellersAt(station, key, StoryStage.DOCK_AT_ALIOTH);
        check(sellers.length === 1, key + ' sellers at ' + stationKey + ': ' + sellers.length);
        var seller = sellers[0];
        check(seller.getSystemId() === station.getSystemIndex(), key + ' seller system at ' + stationKey);
        check(seller.isSpecialAgent() && seller.getStationId() === stationId &&
              !seller.isKnown() && !seller.hasAcceptedOffer() && available.invoke(null, seller) === plans[key],
              key + ' unavailable at ' + stationKey);
        check(seller.getSellItemPrice() === price, key + ' plan price: expected ' + price + ', got ' + seller.getSellItemPrice());
        plans[key].unlock();
        check(available.invoke(null, seller) === null, key + ' offered after unlock');
    });
    print('PASS: 12 shared blueprint sellers, Alioth unlock, Enhanced quotes and owned-plan exclusion');
}

// Use the game class loader for packed tables in this fresh desktop JVM.
var resourceClass = FileRead.class.getDeclaredField('varClass');
resourceClass.setAccessible(true);
resourceClass.set(null, FileRead.class);
GlobalStatus.random = new java.util.Random(1);
Globals.OnInitialize();
GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
GlobalStatus.gameText.setLanguage(6);
Status.startNewGame();
checkPrices();
var sharedPlans = checkRecipes();
checkOffers(sharedPlans);
