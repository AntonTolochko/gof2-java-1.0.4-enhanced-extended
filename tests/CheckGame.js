// JDK 8, run in a fresh VM for each build:
// java -Xverify:all -Djava.awt.headless=true -cp "game.jar;KEmulator.jar;micro3d_sw.jar" jdk.nashorn.tools.Shell tests/CheckGame.js -- stock path/to/1.rms
// Use "enhanced" for the 177-item build. Enhanced also checks a fresh save without a fixture.
if (arguments.length < 1 || arguments.length > 2 || !/^(stock|enhanced)$/.test(arguments[0])) {
    throw new Error('Expected stock or enhanced and an optional save path (.rms or Enhanced .sav)');
}
var enhanced = arguments[0] === 'enhanced';
var savePath = arguments.length === 2 ? new java.io.File(arguments[1]).toPath() : null;
var FileRead = Java.type('GoF2.FileRead');
var Globals = Java.type('GoF2.Globals');
var Status = Java.type('GoF2.Status');
var GlobalStatus = Java.type('AE.GlobalStatus');
var RecordHandler = Java.type('GoF2.RecordHandler');
var Galaxy = Java.type('GoF2.Galaxy');
var Achievements = Java.type('GoF2.Achievements');
var Arrays = Java.type('java.util.Arrays');

function expect(condition, message) {
    if (!condition) throw new Error(message);
}

function checkClasses() {
    var file = new java.io.File(FileRead.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    var jar = new java.util.jar.JarFile(file);
    var count = 0;
    try {
        var entries = jar.entries();
        while (entries.hasMoreElements()) {
            var name = String(entries.nextElement().getName());
            if (!/\.class$/.test(name)) continue;
            var className = name.slice(0, -6).replace(/\//g, '.');
            var type = java.lang.Class.forName(className, false, FileRead.class.getClassLoader());
            type.getDeclaredMethods();
            type.getDeclaredConstructors();
            type.getDeclaredFields();
            count++;
        }
    } finally {
        jar.close();
    }
    expect(count >= 125, 'Incomplete game classes: ' + count);
    print('PASS: verified ' + count + ' classes in ' + file.getName());
}

// Read each packed record independently. Model IDs are one-based and not
// ordered by ship/station ID. The first occurrence wins for duplicate IDs.
function checkParts(stations) {
    var table = stations ? 'stationparts' : 'shipparts';
    var input = new java.io.DataInputStream(FileRead.class.getResourceAsStream('/data/txt/' + table + '.bin'));
    var seen = {};
    var width = stations ? 7 : 10;
    var rows = 0;
    var parts = 0;
    try {
        while (input.available() > 0) {
            var id = input.readUnsignedByte();
            var expected = stations ? [input.readShort(), 0, 0, 0, 0, 2048, 0] : [];
            var count = input.readUnsignedByte();
            for (var i = 0; i < count; i++) {
                expected.push(input.readShort(), input.readInt(), input.readInt(), input.readInt());
                for (var j = 4; j < width; j++) expected.push(input.readShort());
            }
            rows++;
            parts += count;
            if (seen[id]) continue;
            seen[id] = true;
            var actual = stations ? FileRead.loadStationParts(id - 1, 0) : FileRead.loadShipParts(id - 1);
            expect(actual !== null && Arrays.equals(actual, Java.to(expected, 'int[]')), table + ' model ' + id);
        }
    } finally {
        input.close();
    }
    expect(rows === (stations ? 82 : 37), table + ' record count: ' + rows);
    print('PASS: ' + table + ', ' + rows + ' records, ' + parts + ' parts, ' + Object.keys(seen).length + ' distinct IDs');
}

function checkTables() {
    var items = Globals.getItems();
    var ships = Globals.getShips();
    expect(items.length === (enhanced ? 177 : 176), 'Item count: ' + items.length);
    expect(ships.length === 37, 'Ship count: ' + ships.length);
    for (var i = 0; i < items.length; i++) {
        expect(items[i].getIndex() === i, 'Item ID ' + i);
    }
    for (var ship = 0; ship < ships.length; ship++) {
        expect(ships[ship].getIndex() === ship, 'Ship ID ' + ship);
    }
    checkParts(false);
    checkParts(true);
    var systems = FileRead.loadSystemsBinary();
    expect(systems.length === 22, 'System count: ' + systems.length);
    var visited = {};
    for (var systemId = 0; systemId < systems.length; systemId++) {
        var system = systems[systemId];
        expect(system.getId() === systemId, 'System ID ' + systemId);
        var stations = FileRead.loadStationsBinary(system);
        expect(stations.length === system.getStations().length, 'Station count for system ' + systemId);
        for each (var station in stations) {
            var id = station.getId();
            expect(!visited[id] && system.stationIsInSystem(id), 'Station membership ' + id);
            visited[id] = true;
            var single = Galaxy.getStation(id);
            expect(single.getId() === id && single.getSystemIndex() === systemId &&
                   single.getName() === station.getName(), 'Station lookup ' + id);
            var model = FileRead.loadStationParts(id, system.getRace());
            expect(model !== null && model.length >= 7, 'Missing station model ' + id);
        }
    }
    expect(Object.keys(visited).length === 100, 'Incomplete station coverage');
    print('PASS: ' + items.length + ' items, 37 ships, 22 systems, 100 stations');
}

// Use the runtime path for Enhanced. The pinned Stock source keeps this logic in its UI.
function restore(record) {
    if (enhanced) {
        record.restore();
        return;
    }
    Status.startNewGame();
    Galaxy.setVisitedStations(record.visitedStations);
    Status.setCredits(record.credits);
    Status.setRating(record.rating);
    Status.setPlayingTime(record.playTime);
    Status.setKills(record.kills);
    Status.setMissionCount(record.missionCount);
    Status.setLevel(record.level);
    Status.setLastXP(record.lastWorth);
    Status.setGoodsProduced(record.goodsProduced);
    Status.setPirateKills(record.pirateKills);
    Status.setJumpgateUsed(record.jumpGateUses);
    Status.setCargoSalvaged(record.cargoSalvaged);
    Status.getUnusedVar(record.unused__);
    Status.setStationsVisited(record.stationsVisited);
    Status.setCurrentCampaignMission(record.currentCampaignMissionIndex);
    Status.setFreelanceMission(record.freelanceMission);
    Status.startStoryMission(record.storyMission);
    Status.setLastVisitedStations(record.lastVisitedStations);
    Achievements.setMedals(record.achievements);
    Status.setShip(record.egoShip);
    Status.loadingTime = record.timeSpentLoading;
    GlobalStatus.somehelpShown_unused_ = record.unused12121_;
    // Nashorn's "in" operator does not enumerate reflected Java fields.
    // Map the actual GameRecord declarations before copying the shared state.
    var fields = Object.create(null);
    for each (var source in record.getClass().getFields()) {
        fields[String(source.getName())] = source;
    }
    for each (var target in [Status.class, GlobalStatus.class]) {
        for each (var field in target.getFields()) {
            var name = String(field.getName());
            if (fields[name]) field.set(null, fields[name].get(record));
        }
    }
    expect(Status.specialAgents === record.specialAgents && Status.blueprints === record.blueprints,
           'Saved agents or blueprint progress were not restored');
    Status.setCurrentStation_andInitSystem_(record.currentStation);
}

function method(type, name, params) {
    var m = java.lang.Class.forName('GoF2.' + type).getDeclaredMethod(name, Java.to(params, 'java.lang.Class[]'));
    m.setAccessible(true);
    return m;
}

function instance(name) {
    var ctor = java.lang.Class.forName('GoF2.' + name).getDeclaredConstructor();
    ctor.setAccessible(true);
    return ctor.newInstance();
}

function checkSave() {
    var array = Java.type('byte[]').class;
    var type = enhanced ? 'SaveSerializer' : 'RecordHandler';
    var read = method(type, enhanced ? 'decode' : 'readRecordFromByteArray', [array]);
    var write = method(type, enhanced ? 'encode' : 'recordStoreToByteArray', []);
    Status.startNewGame();
    var data = savePath ? java.nio.file.Files.readAllBytes(savePath) : write.invoke(instance(type));
    var record = read.invoke(instance(type), data);
    var blueprintCount = enhanced ? 14 : 13;
    expect(record.currentStation && record.egoShip && record.specialAgents, 'Incomplete save');
    expect(record.blueprints.length === blueprintCount, 'Restored blueprint count');
    var medalCount = enhanced ? Java.type('GoF2.MedalIds').keys.length : 37;
    expect(record.achievements.length === medalCount, 'Restored medal count');
    restore(record);
    var bytes = write.invoke(instance(type));
    var restored = read.invoke(instance(type), bytes);
    expect(restored.currentStation.getId() === record.currentStation.getId(), 'Station changed');
    expect(restored.egoShip.getIndex() === record.egoShip.getIndex(), 'Player ship changed');
    expect(restored.credits === record.credits, 'Balance changed from ' + record.credits + ' to ' + restored.credits);
    // Nashorn can wrap Java longs as distinct objects. Compare their exact decimal values.
    expect(String(restored.playTime) === String(record.playTime), 'Play time changed from ' + record.playTime + ' to ' + restored.playTime);
    expect(restored.blueprints.length === blueprintCount, 'Round-trip blueprint count');
    restore(restored);
    expect(Arrays.equals(bytes, write.invoke(instance(type))), 'Save serialization is unstable');
    print('PASS: Save loaded and reserialized in memory, ' + data.length + ' -> ' + bytes.length +
          ' bytes, ' + blueprintCount + ' blueprints, identical to input: ' + Arrays.equals(data, bytes));
    if (enhanced && java.lang.Boolean.getBoolean('gof2.checkLegacy')) {
        checkCatalogProgress(instance('LegacyWriter'),
            method('LegacySaveReader', 'readRecordFromByteArray', [array]),
            method('LegacyWriter', 'recordStoreToByteArray', []));
    }
}

// Append a synthetic plan only in memory. Reuse an existing recipe to exercise
// lookup by ID without adding an item to either shipping catalog.
function checkCatalogProgress(handler, read, write) {
    var Plan = Java.type('GoF2.BluePrint');
    var itemField = Globals.class.getDeclaredField('items');
    itemField.setAccessible(true);
    var items = Globals.getItems(), id = items.length, expanded = Arrays.copyOf(items, id + 1);
    var shield = 176;
    // Keep the entire optional tail empty to get an unambiguous end-of-RCP1 fixture.
    for (var i = shield; i < id; i++) {
        Status.highestItemPrices[i] = Status.lowestItemPrices[i] = 0;
        Status.highestItemPriceSystems[i] = Status.lowestItemPriceSystems[i] = 0;
    }
    checkRecipeProgress(handler, read, write);
    var prefix = write.invoke(handler);
    checkWorldProgress(handler, read, write, prefix);
    try {
        expanded[id] = items[shield];
        itemField.set(null, expanded);
        var existing = Status.blueprints.length;
        Status.blueprints = Arrays.copyOf(Status.blueprints, existing + 1);
        Status.blueprints[existing] = new Plan(id);
        var original = read.invoke(handler, prefix);
        expect(!original.blueprints[existing].unlocked && original.blueprints[existing].getIndex() === id,
               'Older records need empty future plans');
        expect(Arrays.equals(prefix, write.invoke(handler)), 'Unused catalog extensions must not change the save');

        Status.highestItemPrices[shield] = 300001;
        Status.lowestItemPrices[shield] = 294000;
        Status.highestItemPriceSystems[shield] = 8;
        Status.lowestItemPriceSystems[shield] = 11;
        var priced = write.invoke(handler);
        expect(priced.length === prefix.length + 22 && Arrays.equals(prefix, Arrays.copyOf(priced, prefix.length)),
               'Price history must follow RCP1');
        var extra = Status.blueprints[existing];
        extra.unlocked = true;
        extra.timesProduced = 2;
        extra.startProduction(items[174].makeItem(4), 4, Status.getStation().getId());
        var full = write.invoke(handler);
        var rebuilt = read.invoke(handler, full);
        var plan = rebuilt.blueprints[existing];
        expect(rebuilt.highestItemPrices[shield] === 300001 && rebuilt.lowestItemPrices[shield] === 294000 &&
               rebuilt.highestItemPriceSystems[shield] === 8 && rebuilt.lowestItemPriceSystems[shield] === 11,
               'Extended price history lost');
        expect(plan.unlocked && plan.timesProduced === 2 && plan.getIndex() === id &&
               plan.getRemainingAmount(174) === 6 && plan.investedCredits === extra.investedCredits &&
               plan.productionStationId === extra.productionStationId, 'Additional plan state lost');
        restore(rebuilt);
        expect(Arrays.equals(full, write.invoke(handler)), 'Additional state changed on repeat save');

        var cut = read.invoke(handler, Arrays.copyOf(full, full.length - 1));
        expect(!cut.blueprints[existing].unlocked && cut.highestItemPrices[shield] === 300001, 'Truncated plan');
        var bad = Arrays.copyOf(full, full.length);
        bad[prefix.length] = 0;
        var unknown = read.invoke(handler, bad);
        expect(unknown.highestItemPrices[shield] === 0 && unknown.blueprints[existing].unlocked, 'Unknown tag');
        bad = Arrays.copyOf(full, full.length);
        bad[prefix.length + 4] = 127;
        var oversized = read.invoke(handler, bad);
        expect(oversized.highestItemPrices[shield] === 0 && oversized.credits === original.credits, 'Oversized tail');
        bad = Arrays.copyOf(full, full.length);
        bad[priced.length + 8] = 127;
        expect(!read.invoke(handler, bad).blueprints[existing].unlocked, 'Unknown product ID');
        bad = Arrays.copyOf(full, full.length);
        bad[prefix.length + 20] = 127;
        var badSystem = read.invoke(handler, bad);
        expect(badSystem.highestItemPrices[shield] === 0 && badSystem.blueprints[existing].unlocked,
               'Invalid system ID must not corrupt the following plan');
        bad = Arrays.copyOf(full, full.length);
        bad[priced.length + 16] = 127;
        expect(!read.invoke(handler, bad).blueprints[existing].unlocked, 'Mismatched recipe');
    } finally {
        itemField.set(null, items);
        Status.startNewGame();
        restore(read.invoke(handler, prefix));
    }
    print('PASS: optional price and blueprint records, unchanged prefixes, unknown IDs, bad lengths and truncation');
}

// Simulate added slots without shipping any test locations. Exercise the full
// writer, then decode its optional tail with both smaller and larger catalogs.
function checkWorldProgress(handler, read, write, prefix) {
    var GameRecord = Java.type('GoF2.GameRecord');
    var DataInput = Java.type('java.io.DataInputStream');
    var parse = method('LegacySaveReader', 'readCatalogProgress', [DataInput.class, GameRecord.class]);
    parse.setAccessible(true);
    var systems = Status.systemsVisited, visible = Status.visibleSystems, stations = Galaxy.getVisitedStations();
    function decode(data) {
        var result = new GameRecord();
        result.systemsVisited = Arrays.copyOf(systems, 24);
        result.visibleSystems = Arrays.copyOf(visible, 24);
        result.visitedStations = Arrays.copyOf(stations, 102);
        result.visibleSystems[22] = true;
        parse.invoke(null, new DataInput(new java.io.ByteArrayInputStream(data)), result);
        return result;
    }
    try {
        Status.systemsVisited = Arrays.copyOf(systems, 24);
        Status.visibleSystems = Arrays.copyOf(visible, 24);
        Galaxy.setVisitedStations(Arrays.copyOf(stations, 102));
        Status.systemsVisited[22] = true;
        Status.visibleSystems[23] = true;
        Galaxy.visitStation(101);
        var full = write.invoke(handler);
        expect(full.length === prefix.length + 41 && Arrays.equals(prefix, Arrays.copyOf(full, prefix.length)),
               'SYS1/STN1 must follow the unchanged RMS prefix');
        var small = read.invoke(handler, full);
        expect(Arrays.equals(small.systemsVisited, systems) && Arrays.equals(small.visibleSystems, visible) &&
               Arrays.equals(small.visitedStations, stations), 'Unknown world slots changed existing flags');
        var tail = Arrays.copyOfRange(full, prefix.length, full.length);
        var loaded = decode(tail);
        expect(Arrays.equals(loaded.systemsVisited, Status.systemsVisited) && Arrays.equals(loaded.visibleSystems, Status.visibleSystems) &&
               Arrays.equals(loaded.visitedStations, Galaxy.getVisitedStations()), 'World flag round trip');
        var cut = decode(Arrays.copyOf(tail, tail.length - 1));
        expect(cut.systemsVisited[22] && cut.visibleSystems[23] && !cut.visitedStations[101], 'Truncated STN1');
        tail[11] = 0;
        var bad = decode(tail);
        expect(bad.systemsVisited[0] === systems[0] && bad.visibleSystems[0] === visible[0] &&
               bad.visibleSystems[22] && bad.visitedStations[101], 'SYS1 must not overwrite legacy systems');
    } finally {
        Status.systemsVisited = systems;
        Status.visibleSystems = visible;
        Galaxy.setVisitedStations(stations);
    }
    expect(Arrays.equals(prefix, write.invoke(handler)), 'Base world save changed');
    print('PASS: SYS1/STN1 round trip, untouched legacy slots, unknown locations and truncated station');
}

// Exercise the two extra RCP1 slots and the separate Particle Shield record.
// Change only in-memory objects. Use distinct remaining amounts to catch slot swaps.
function checkRecipeProgress(handler, read, write) {
    var Plan = Java.type('GoF2.BluePrint');
    var plans = Status.getBluePrints();
    var station = Status.getStation().getId();
    var scenarios = [
        [9, 67, 171, 2, 1],   // Rhoda Blackhole, Pure Wolperite
        [12, 96, 168, 3, 2],  // Shadow Ninja, Pure Uranium
        [13, 176, 174, 4, 6]  // Particle Shield, Pure Wueterion
    ];
    scenarios.forEach(function (row) {
        var plan = new Plan(row[1]);
        plans[row[0]] = plan;
        plan.unlock();
        plan.startProduction(Globals.getItems()[row[2]].makeItem(row[3]), row[3], station);
    });
    var bytes = write.invoke(handler);
    var loaded = read.invoke(handler, bytes);
    scenarios.forEach(function (row) {
        var plan = loaded.blueprints[row[0]];
        expect(plan.getIndex() === row[1] && plan.unlocked && plan.productionStationId === station &&
               plan.getRemainingAmount(row[2]) === row[4], 'Production progress lost for item ' + row[1]);
    });
    restore(loaded);
    expect(Arrays.equals(bytes, write.invoke(handler)), 'Partial production changed on repeat save');
    // The early Enhanced format ends after the shield, before the 12-byte RCP1 block.
    var end = bytes.length - 12;
    expect(bytes[end] === 82 && bytes[end + 1] === 67 && bytes[end + 2] === 80 && bytes[end + 3] === 49,
           'Missing RCP1 extension at the expected offset');
    var early = read.invoke(handler, Arrays.copyOf(bytes, end));
    var earlyShield = early.blueprints[13];
    expect(earlyShield.unlocked && earlyShield.getRemainingAmount(174) === 6 &&
           earlyShield.productionStationId === station && early.credits === loaded.credits,
           'Pre-RCP1 shield progress or balance changed');
    expect(early.blueprints[9].getRemainingAmount(171) === 3 && early.blueprints[12].getRemainingAmount(168) === 5,
           'Missing RCP1 counters should start at their full recipe quantities');
    print('PASS: early Enhanced record with shield and without RCP1');
    print('PASS: partial Rhoda Blackhole, Shadow Ninja and Particle Shield production survived reload');
}

// All enhanced scenarios start with fresh in-memory game state. No RMS store
// or renderer is opened, including when a test fails.
function freshShip() {
    var ship = Globals.getShips()[10].cloneBase();
    Status.setShip(ship);
    return ship;
}

function add(id, tons) {
    Status.getShip().addCargo(Globals.getItems()[id].makeItem(tons));
}

function cargo(id) {
    var hold = Status.getShip().getCargo();
    var count = 0;
    if (hold) {
        for each (var item in hold) {
            if (item && item.getIndex() === id) count += item.getAmount();
        }
    }
    return count;
}

// The same operations should give the same numbers across source refactors.
// Use real copies of the templates to exercise pricing and equipment resets.
function checkEconomy() {
    Status.startNewGame();
    var items = Globals.getItems();
    var ship = freshShip();
    var prices = [];
    var moduleStats = [];
    for (var id = 0; id < items.length; id++) {
        var item = items[id];
        var copy = item.getCopyInAmmount(3, 42);
        expect(copy.getAmount() === 3 && copy.getSinglePrice() === 42 && copy.getIndex() === id &&
            copy.getSort() === item.getSort() && copy.getType() === item.getType() &&
            copy.getAttribute(7) === item.getMinPrice() && copy.getAttribute(8) === item.getMaxPrice(),
            'Item template ' + id);
        copy.setUnsaleable(true);
        var second = copy.makeItem(2);
        expect(second.setUnsaleable() && !item.setUnsaleable() && second.getTotalPrice() === 84,
               'Item state isolation ' + id);
        if (item.getType() === 3) {
            ship.setEquipment(item.makeItem(), 0);
            moduleStats.push(id, ship.getShield(), ship.getShieldRegenTime(), ship.getAdditionalArmour(),
                ship.getCargoPlus(), ship.getBoostPercent(), ship.getBoostDelay(), ship.getBoostDuration(),
                ship.getAddHandlingPercent(), ship.getMaxPassengers(), +ship.hasRepairBot(), +ship.hasCloak(),
                +ship.hasJumpDrive());
        }
    }
    [10, 14, 41, 78].forEach(function (stationId) {
        var station = Galaxy.getStation(stationId);
        Status.setCurrentStation_andInitSystem_(station);
        var shop = new (Java.type('GoF2.Item[]'))(items.length);
        for (var i = 0; i < items.length; ++i) shop[i] = items[i].makeItem();
        station.setShopItems(shop);
        Status.calcCargoPrices();
        for each (var product in shop) prices.push(product.getSinglePrice());
        for each (var template in Globals.getShips()) {
            var offer = template.cloneBase();
            offer.adjustPrice();
            prices.push(offer.getPrice());
        }
    });
    var loadout = Arrays.hashCode(Java.to(moduleStats, 'int[]'));
    var market = Arrays.hashCode(Java.to(prices, 'int[]'));
    // Recorded on 5b3abf5 with the default tables, in item/ship ID order.
    expect(loadout === (enhanced ? -1877921182 : 1307480910), 'Equipment results changed: ' + loadout);
    expect(market === (enhanced ? 534536279 : 1056600816), 'Market prices changed: ' + market);
    var trade = items[155].getCopyInAmmount(0, 100);
    trade.setStationAmount(1);
    Status.setCredits(99);
    expect(trade.transaction(true) === 0 && trade.getStationAmount() === 1, 'Insufficient funds');
    Status.setCredits(100);
    expect(trade.transaction(true) === -100 && trade.getAmount() === 1 && trade.transaction(true) === 0,
        'Purchase or out of stock');
    expect(trade.transaction(false) === 100 && trade.getAmount() === 0 && trade.getStationAmount() === 1,
        'Sale');
    GlobalStatus.random = new java.util.Random(1);
    print('PASS: item copies, equipment effects, prices at four stations and trade limits');
}

// Ignore wall-clock reseeding while exercising the actual station inventory path.
function checkShops() {
    var rng = new java.util.Random(1623);
    var FixedRandom = Java.extend(java.util.Random, {
        nextInt: function (limit) { return limit === undefined ? rng.nextInt() : rng.nextInt(limit); },
        setSeed: function () {}
    });
    GlobalStatus.random = new FixedRandom();
    // A loaded fixture can already have a cached shop at the first test station.
    Status.setLastVisitedStations(new (Java.type('GoF2.Station[]'))(3));
    Status.startNewGame();
    var snapshot = [];
    [[0, 78], [17, 14], [21, 41], [30, 10], [30, 78]].forEach(function (pair) {
        Status.setCurrentCampaignMission(pair[0]);
        var station = Galaxy.getStation(pair[1]);
        Status.departStation(station);
        var inventory = station.getShopItems();
        expect(inventory && inventory.length, 'Empty inventory at ' + pair[1]);
        snapshot.push(pair[1], inventory.length);
        for each (var item in inventory) {
            snapshot.push(item.getIndex(), item.getAmount(), item.getSinglePrice());
        }
        Status.departStation(Galaxy.getStation(pair[1]));
        expect(Status.getStation() === station && Status.getStation().getShopItems() === inventory,
            'Station lost its inventory on immediate revisit');
    });
    var signature = Arrays.hashCode(Java.to(snapshot, 'int[]'));
    expect(signature === -1140377443, 'Station stock changed: ' + signature);
    print('PASS: tutorial inventory, station stock and repeat visits');
    GlobalStatus.random = new java.util.Random(1);
    Status.setLastVisitedStations(new (Java.type('GoF2.Station[]'))(3));
}

function checkSystemReuse() {
    var definitions = Galaxy.getSystems();
    expect(definitions === Galaxy.getSystems(), 'Reparsed the system table');
    for (var i = 0; i < definitions.length; ++i) {
        expect(Galaxy.loadSystem_(i) === definitions[i], 'System lookup ' + i);
    }
    var first = Galaxy.getStation(41);
    first.setShopItems(Java.to([Globals.getItems()[155].makeItem(1)], 'GoF2.Item[]'));
    var second = Galaxy.getStation(41);
    expect(!second.getShopItems() && first !== second, 'Shared mutable station inventory');
    var release = Galaxy.class.getDeclaredMethod('releaseSystems');
    release.setAccessible(true);
    release.invoke(null);
    expect(definitions !== Galaxy.getSystems() && Galaxy.getSystems()[0].getName() === definitions[0].getName(),
           'System definitions not reloaded after release');
    print('PASS: shared system definitions, independent inventories and cache release');
}

function checkHangar() {
    Status.startNewGame();
    var station = Galaxy.getStation(41);
    Status.setCurrentStation_andInitSystem_(station);
    var oldShip = freshShip();
    oldShip.setRace(2);
    oldShip.adjustPrice();
    add(155, 3);
    oldShip.setEquipment(Globals.getItems()[54].makeItem(1), 0);
    var offer = Globals.getShips()[8].cloneBase();
    offer.setRace(1);
    offer.adjustPrice();
    station.setShopShips(Java.to([offer], 'GoF2.Ship[]'));
    Status.setCredits(10000000);
    var balance = Status.getCredits() + oldShip.getPrice() - offer.getPrice();
    Java.type('GoF2.HangarTransactions').exchangeShip(offer);
    var traded = station.getShopShips()[0];
    expect(Status.getCredits() === balance && Status.getShip().getIndex() === 8 &&
           Status.getShip().getRace() === 1 && traded.getIndex() === 10 && traded.getRace() === 2 &&
           traded.getPrice() === Globals.getShips()[10].getPrice() &&
           cargo(155) === 3 && cargo(54) === 1, 'Ship trade-in, cargo, race or equipment');

    var rows = Java.type('Main.ListItemWindow').class.getDeclaredMethod('recoveryRows',
        Java.type('GoF2.Item').class, java.lang.Boolean.TYPE, java.lang.String.class);
    rows.setAccessible(true);
    function values(item) {
        return String(rows.invoke(null, Java.to([item, true, ''], 'java.lang.Object[]')));
    }
    expect(values(Globals.getItems()[176]) === '55000 ms\n6.91 /s', 'Shield Info');
    expect(values(Globals.getItems()[90]) === '3', 'Drill Info');
    var bot;
    for each (var item in Globals.getItems()) if (item.getSort() === 15) bot = item;
    expect(bot && values(bot) === '1.67 /s\n1.00 /s', 'Repair bot Info');
    print('PASS: trade-in, equipment transfer and shield, drill and bot Info values');
}

function checkItemOrder() {
    var items = Globals.getItems(), ids = Java.type('GoF2.ItemIds');
    var itemArray = Java.type('GoF2.Item[]');
    var sort = Java.type('Main.HangarList').class.getDeclaredMethod('sortedItems', itemArray.class, java.lang.Boolean.TYPE);
    sort.setAccessible(true);
    function sorted(source, display) {
        return sort.invoke(null, Java.to([source, display], 'java.lang.Object[]'));
    }
    var original = Java.from(items).reverse(), input = Java.to(original, 'GoF2.Item[]');
    var storage = sorted(input, false), display = sorted(storage, true);
    var expected = original.slice().sort(function(a, b) {
        return a.getType() - b.getType() || a.getSort() - b.getSort() || a.getIndex() - b.getIndex();
    });
    function beam(item) { return [9, 10, 11].indexOf(item.getIndex()) >= 0; }
    // Default display must match the pre-refactor group/subtype/ID order exactly.
    expect(ids.GOLD === 154 && ids.TITAN === 155 && ids.PARTICLE_SHIELD === 176, 'Released IDs');
    for (var i = 0; i < items.length; i++) {
        expect(input[i] === original[i] && storage[i] === expected[i] && display[i] === expected[i], 'Item order at ' + i);
        expect(items[i].isBeamLaser() === beam(items[i]), 'Beam family at ' + i);
        var label = beam(items[i]) ? 'Beam Laser' : String(GlobalStatus.gameText.getText(98 + items[i].getSort()));
        expect(String(GlobalStatus.gameText.itemTypeName(items[i])) === label, 'Info label at ' + i);
        var single = [8,9,10,13,14,15,16,17,18,19,21].indexOf(items[i].getSort()) >= 0;
        expect(items[i].canBeInstalledMultipleTimes() === !single, 'Mounting rule at ' + i);
    }
    print('PASS: display order, legacy trade order, beam family and equipment limits');
}

function checkModelSelection() {
    var generator = Java.type('GoF2.Generator').class;
    var method = generator.getDeclaredMethod('chooseDeliveryItem', Java.type('GoF2.Item[]').class);
    method.setAccessible(true);
    var items = Globals.getItems(), oldRandom = GlobalStatus.random;
    var copy = Arrays.copyOf(items, items.length + 1);
    copy[items.length] = items[70]; // An equipment slot outside the original ID range.
    var expected = new java.util.Random(47);
    GlobalStatus.random = new java.util.Random(47);
    try {
        for (var n = 0; n < 512; n++) {
            var id;
            do { id = 97 + expected.nextInt(80); }
            while (!items[id].getSinglePrice() || id === 175 || id === 164 || id === 131);
            var actual = method.invoke(null, Java.to([copy], 'java.lang.Object[]'));
            expect(actual.getIndex() === id, 'Delivery pool or RNG changed at pick ' + n);
        }
    } finally { GlobalStatus.random = oldRandom; }
    var ship = freshShip();
    ship.setEquipment(items[75].makeItem(), 0);
    expect(ship.hasRepairBot() && ship.getHullRepairMs() === 600 && ship.getArmorRepairMs() === 1000, 'Bot defaults');
    var intervals = Java.to([0,75,1,3,2,15,3,4,4,8,5,6,6,80,7,4500,8,4721,35,0,38,333,39,555], 'int[]');
    var bot = new (Java.type('GoF2.Item'))(null, null, intervals);
    ship.setEquipment(bot.makeItem(), 0);
    expect(ship.getHullRepairMs() === 333 && ship.getArmorRepairMs() === 555, 'Bot attributes');
    ship.setEquipment(items[70].makeItem(), 0);
    expect(!ship.hasRepairBot() && ship.getFirstEquipmentOfSort(13).getIndex() === 70, 'Equipment reset');
    print('PASS: 512 original delivery draws, equipment filtering and repair intervals');
}

function checkRefinery() {
    var Hangar = Java.type('Main.HangarWindow');
    Status.startNewGame();
    var credits = Status.getCredits();
    var ids = Java.type('GoF2.ItemIds');
    // Keep an independent reference for the ten published recipes.
    var pairs = [
        [ids.GOLD, ids.PURE_GOLD], [ids.TITAN, ids.PURE_TITANIUM],
        [ids.IRON, ids.PURE_IRON], [ids.URANIUM, ids.PURE_URANIUM],
        [ids.HACEKAITE, ids.PURE_HACEKAITE], [ids.BRUNITIUM, ids.PURE_BRUNITIUM],
        [ids.WOLPERITE, ids.PURE_WOLPERITE], [ids.UBERITE, ids.PURE_UBERITE],
        [ids.NAGELATE, ids.PURE_NAGELATE], [ids.WUETERION, ids.PURE_WUETERION]
    ];
    pairs.forEach(function(pair) {
        var ore = pair[0], core = pair[1];
        freshShip();
        add(ore, 29);
        expect(!Hangar.refineCargo(ore, 1) && cargo(ore) === 29 && !cargo(core),
               'Refined less than 30 tons of ore ' + ore);
        add(ore, 1);
        expect(Hangar.refineCargo(ore, 1) && !cargo(ore) && cargo(core) === 1,
               'Wrong 30:1 output for ore ' + ore);
    });
    freshShip();
    add(ids.WOLPERITE, 65);
    add(ids.PURE_WOLPERITE, 2);
    expect(!Hangar.refineCargo(ids.WOLPERITE, 0) && !Hangar.refineCargo(ids.WOLPERITE, 3) &&
           cargo(ids.WOLPERITE) === 65 && cargo(ids.PURE_WOLPERITE) === 2, 'Invalid batch count changed cargo');
    expect(Hangar.refineCargo(ids.WOLPERITE, 2) && cargo(ids.WOLPERITE) === 5 && cargo(ids.PURE_WOLPERITE) === 4,
           'Multi-batch output or remainder');
    freshShip();
    add(ids.VOID_CRYSTALS, 30);
    add(ids.VOID_ESSENCE, 30);
    expect(!Hangar.refineCargo(ids.VOID_CRYSTALS, 1) && !Hangar.refineCargo(ids.VOID_ESSENCE, 1) &&
           cargo(ids.VOID_CRYSTALS) === 30 && cargo(ids.VOID_ESSENCE) === 30, 'Invalid Void recipe');
    expect(Status.getCredits() === credits, 'Refining changed credits');
    print('PASS: all 10 refinery pairs at 29 and 30 tons, multiple batches, remainder, Void exclusion');
}

// Scene constructors expect a live Micro3D context. For these headless
// fixtures, only initialize the fields needed by the game methods under test.
function blank(name) {
    var access = Java.type('sun.misc.Unsafe').class.getDeclaredField('theUnsafe');
    access.setAccessible(true);
    return access.get(null).allocateInstance(Java.type(name).class);
}

function field(object, name) {
    var target = object.getClass().getDeclaredField(name);
    target.setAccessible(true);
    return target;
}

function checkMining() {
    Status.startNewGame();
    var ids = Java.type('GoF2.ItemIds');
    function mine(ore, core, drill, free, success, cores, normal) {
        var ship = freshShip();
        ship.getEquipment()[0] = Globals.getItems()[drill].makeItem(1);
        add(119, ship.getFreeCargo() - free);
        var miner = blank('GoF2.PlayerEgo');
        var rock = blank('GoF2.PlayerAsteroid');
        var game = blank('GoF2.MiningGame');
        var hud = blank('GoF2.Hud');
        var messages = new (Java.type('GoF2.ListItem[]'))(20);
        field(game, 'succeed').setBoolean(game, success);
        field(game, 'levels').setInt(game, 7);
        field(game, 'miningProgress').setFloat(game, 10);
        rock.oreItemId = ore;
        rock.player = blank('GoF2.Player');
        field(hud, 'logMessages').set(hud, messages);
        field(miner, 'shipGroup').set(miner, blank('AE.Group'));
        field(miner, 'lockedAsteroid').set(miner, rock);
        field(miner, 'miningGame').set(miner, game);
        field(miner, 'hud').set(miner, hud);
        Status.minedCores = 0;
        Status.minedOre = 0;
        miner.endMining();
        var scenario = 'ore ' + ore + ', drill ' + drill + ', free ' + free + ', success ' + success;
        expect(cargo(core) === cores && cargo(ore) === normal && ship.getFreeCargo() === 0,
               'Mining cargo for ' + scenario);
        expect(Status.minedCores === cores && Status.minedOre === normal, 'Mining counters for ' + scenario);
        if (cores) {
            expect(messages[1].label === cores + 'x ' + Globals.getItemName(core),
                   'Mining notification for ' + scenario);
        }
    }
    for (var free = 0; free <= 4; free++) {
        mine(ids.WOLPERITE, ids.PURE_WOLPERITE, 90, free, true, Math.min(free, 3), Math.max(0, free - 3));
    }
    mine(ids.WOLPERITE, ids.PURE_WOLPERITE, 86, 4, true, 1, 3);
    mine(ids.WOLPERITE, ids.PURE_WOLPERITE, 90, 4, false, 0, 4);
    var geologist = Java.type('GoF2.MedalIds').GEOLOGIST;
    var coreIds = Java.from(Java.type('GoF2.ModConfig').CORE_IDS);
    Arrays.fill(Status.minedOreTypes, false);
    Arrays.fill(Status.minedCoreTypes, true);
    Status.minedCoreTypes[coreIds.indexOf(ids.VOID_ESSENCE)] = false;
    mine(ids.VOID_CRYSTALS, ids.VOID_ESSENCE, 90, 0, true, 0, 0);
    expect(!Achievements.getMedals()[geologist] && missingItems(geologist).join() === 'Void Essence',
           'Full cargo hold counted as a core');
    mine(ids.VOID_CRYSTALS, ids.VOID_ESSENCE, 90, 1, true, 1, 0);
    expect(Achievements.getMedals()[geologist] && Achievements.takeNewMedal() === geologist &&
           missingItems(geologist).length === 0 && !Java.from(Status.minedOreTypes).some(Boolean),
           'Geologist needs cores alone');
    mine(ids.VOID_CRYSTALS, ids.VOID_ESSENCE, 90, 4, true, 3, 1);
    expect(Achievements.takeNewMedal() === -1, 'Duplicate core notification');
    print('PASS: core priority at 0-4 tons free, ordinary drill, failed core, Void Essence, HUD counts');
}

// Characterize initialization and side effects, without simulating mission completion.
function checkCampaign() {
    var types = [
        4, 11, 18, 11, 18, 11, 22, 4, 11, 11,
        11, 11, 11, 13, 4, 11, 4, 11, 20, 20,
        23, 4, 11, 11, 4, 20, 4, 11, 4, 4,
        20, 11, 11, 8, 11, 11, 12, 24, 4, 11,
        25, 4, 24, 11, 11, -1
    ];
    var stations = [
        78, 78, 78, 78, 78, 78, 78, 78, 78, 78,
        79, 76, 79, 0, 79, 98, 98, 98, 56, 55,
        55, 55, 55, 10, 48, -1, 48, 10, 91, -1,
        91, 98, 10, 10, 30, 29, 27, 27, 22, 30,
        -1, -1, -1, 98, 98, 0
    ];
    Status.startNewGame();
    Status.setMissionCount(5);
    Status.getVisibleSystems()[6] = false;
    var ship = Status.getShip();
    var items = Globals.getItems();
    var freelance = new (Java.type('GoF2.Mission'))(11, 0, 10);
    Status.setFreelanceMission(freelance);
    var encode = method('SaveSerializer', 'encode', []);
    var decode = method('SaveSerializer', 'decode', [Java.type('byte[]').class]);
    for (var stage = 0; stage <= 45; stage++) {
        if (stage === 4 || stage === 6) add(155, 2);
        if (stage === 8) {
            add(155, 1);
            ship.getCargo()[0].setUnsaleable(true);
            ship.getEquipment()[0].setUnsaleable(true);
        }
        if (stage === 10) ship.setEquipment(items[90].makeItem(), 0);
        if (stage === 18) ship.setRace(3);
        if (stage === 25) add(131, 1);
        if (stage === 33) add(175, 6);
        if (stage > 0) Status.nextCampaignMission();

        var m = Status.getCampaignMission();
        var saved = decode.invoke(instance('SaveSerializer'), encode.invoke(instance('SaveSerializer')));
        expect(saved.currentCampaignMissionIndex === stage && saved.storyMission.getType() === types[stage] &&
               saved.storyMission.getTargetStation() === stations[stage], 'Save campaign stage ' + stage);
        expect(saved.achievements[Java.type('GoF2.MedalIds').VOID_TERROR] === (stage === 45),
               'Void Terror at stage ' + stage);
        var threshold = {2:10, 4:25, 13:7, 20:6}[stage] || 0;
        var reward = {23:20000, 31:30000}[stage] || 0;
        var visible = stage !== 13 && stage !== 37 && stage !== 45;
        expect(Status.getCurrentCampaignMission() === stage && Status.getStoryProgress() === stage && m.isCampaignMission() &&
               m.getType() === types[stage] && m.getTargetStation() === stations[stage] &&
               m.getReward() === reward && m.getStatusValue_() === threshold && m.isVisible() === visible &&
               Status.getFreelanceMission() === freelance, 'Campaign mission at stage ' + stage);
        expect(Status.getVisibleSystems()[6] === (stage >= 23) && Status.gameWon() === (stage === 45) &&
               Status.getCredits() === (stage === 45 ? 40000 : 0), 'Campaign progress at stage ' + stage);
        var wormhole = stage >= 42 ? [-10, -10] : stage >= 28 ? [91, 18] :
            stage === 24 || stage === 25 ? [48, 9] : [-1, -1];
        expect(Status.wormholeStation === wormhole[0] && Status.wormholeSystem === wormhole[1],
               'Wormhole at stage ' + stage);
        if (stage === 4 || stage === 6) expect(!ship.getCargo(), 'Cargo reset at stage ' + stage);
        if (stage === 8) {
            var equipment = ship.getEquipment()[0];
            var ore = ship.getCargo()[0];
            expect(!equipment.setUnsaleable() && !ore.setUnsaleable() &&
                   equipment.getSinglePrice() === items[0].getSinglePrice() &&
                   ore.getSinglePrice() === items[0].getSinglePrice(), 'Tutorial sale prices');
        }
        if (stage === 10) expect(!ship.hasEquipment(90), 'Drill removal');
        if (stage === 18) expect(ship.getRace() === 0, 'Ship race');
        if (stage === 25) expect(ship.getCargo()[1].setUnsaleable(), 'Alien remains locked');
        if (stage === 33) expect(m.getCommodityIndex() === 175 && m.getCommodityAmount_() === 5, 'Khador request');
        if (stage === 34) expect(cargo(175) === 1 && Status.getBluePrints()[10].unlocked, 'Khador hand-in');
    }
    Status.nextCampaignMission();
    expect(Status.getCredits() === 40000 && Status.getCampaignMission().isEmpty() &&
           Status.getCurrentCampaignMission() === 45, 'Duplicate ending reward or invalid terminal ID');
    print('PASS: campaign setup and saves for stages 0-45, tutorial, map, cargo, wormholes, rewards and free mission slot');
}

function checkKhador() {
    Status.startNewGame();
    freshShip();
    Status.setCurrentStation_andInitSystem_(Galaxy.getStation(10));
    Status.setCurrentCampaignMission(32);
    Status.nextCampaignMission();
    var mission = Status.getCampaignMission();
    expect(mission.getCommodityIndex() === 175 && mission.getCommodityAmount_() === 5,
           'Khador mission objective');
    add(164, 50);
    expect(Status.missionCompleted_(true, 0) === null, 'Khador accepted Void Crystals');
    add(175, 4);
    expect(Status.missionCompleted_(true, 0) === null, 'Khador accepted four Void Essence');
    add(175, 1);
    expect(Status.missionCompleted_(true, 0) !== null, 'Khador rejected five Void Essence');
    Status.nextCampaignMission();
    var drive = Status.getBluePrints()[10];
    expect(cargo(175) === 0 && cargo(164) === 50 && drive.getIndex() === 85 && drive.unlocked &&
           drive.getTotalAmount(175) === 5 && drive.getRemainingAmount(175) === 0, 'Khador hand-in');
    print('PASS: Khador rejects crystals and four essence, consumes five and credits the recipe');
}

function loungeWith(agents) {
    // Let the lounge wrap text without loading image textures. These calls
    // are internal game events in the test JVM, with no keyboard or window.
    var font = blank('AE.ImageFont');
    var widths = new (Java.type('byte[]'))(240);
    Arrays.fill(widths, 5);
    field(font, 'widths').set(font, widths);
    var maps = Java.type('AE.PaintCanvas.Font').class.getDeclaredField('symbolMaps');
    maps.setAccessible(true);
    maps.set(null, Java.to([font], 'AE.ImageFont[]'));
    var bar = blank('Main.SpaceLounge');
    field(bar, 'agents').set(bar, agents);
    field(bar, 'popup').set(bar, new (Java.type('GoF2.Popup'))());
    return bar;
}

function checkWingmanPay() {
    var Agent = Java.type('GoF2.Agent'), price = 1200;
    function crew(size) {
        var agent = new Agent(-1, 'Ace', Status.getStation().getId(), Status.getSystem().getId(), 0, true, -1, -1, -1);
        agent.setOffer(6);
        agent.wingmanFriendsCount = size - 1;
        if (size >= 2) agent.wingman1Name = 'Bea';
        if (size >= 3) agent.wingman2Name = 'Cal';
        agent.setCosts(size * price);
        return agent;
    }
    function offer(agent) {
        var bar = loungeWith(Java.to([agent], 'GoF2.Agent[]'));
        bar.handleKeystate(256);
        for (var i = 0; i < 10 && field(bar, 'chatType_').getInt(bar) === 1; i++) bar.handleKeystate(256);
        expect(field(bar, 'chatType_').getInt(bar) === 2, 'Missing wingman offer');
        bar.handleKeystate(256);
        return bar;
    }
    function confirmation(bar) {
        expect(field(bar, 'missionConfirmPopup').getBoolean(bar), 'Missing wingman confirmation');
        var popup = field(bar, 'popup').get(bar);
        return Java.from(field(popup, 'rows').get(popup)).join(' ');
    }

    Status.startNewGame();
    Status.setCredits(price - 1);
    var agent = crew(1), bar = offer(agent);
    expect(field(bar, 'transactionConfirmPopup_').getBoolean(bar) && Status.getWingmenNames() === null,
           'Ordinary wingmen require the fee');
    Status.setCredits(price);
    bar = offer(agent);
    expect(confirmation(bar).indexOf('Hire') >= 0, 'Ordinary hire text');
    bar.handleKeystate(256);
    expect(agent.hasAcceptedOffer() && Status.getCredits() === 0, 'Ordinary hire must deduct the fee');

    Status.startNewGame();
    agent = crew(2);
    Status.setCredits(agent.getCosts());
    bar = offer(agent);
    bar.handleKeystate(32);
    bar.handleKeystate(256);
    expect(agent.isKnown() && !agent.hasAcceptedOffer() && Status.getCredits() === 2 * price, 'Declined offer');
    Status.getStation().setBarAgents(Java.to([agent], 'GoF2.Agent[]'));
    Status.setCurrentCampaignMission(Java.type('GoF2.StoryStage').EPILOGUE);
    Status.nextCampaignMission();
    Status.setCredits(0);
    var codec = instance('SaveSerializer');
    var bytes = method('SaveSerializer', 'encode', []).invoke(codec);
    method('SaveSerializer', 'decode', [Java.type('byte[]').class]).invoke(codec, bytes).restore();
    expect(Achievements.getMedals()[Java.type('GoF2.MedalIds').VOID_TERROR] &&
           Java.from(Achievements.getMedals()).filter(Boolean).length === 2, 'Only Veteran and Void Terror');
    agent = Status.getStation().getBarAgents()[0];
    bar = offer(agent);
    expect(agent.getMessage().contains('pay you') && agent.getMessage().contains('Bea') && confirmation(bar).indexOf('Accept') >= 0,
           'Saved offer should now pay the player');
    bar.handleKeystate(256);
    expect(agent.hasAcceptedOffer() && Status.getCredits() === 2 * price && Status.getWingmenNames().length === 2,
           'Fans must pay even at zero credits');
    var other = crew(3);
    bar = offer(other);
    expect(other.getMessage().contains('pay you') && field(bar, 'transactionConfirmPopup_').getBoolean(bar) &&
           !other.hasAcceptedOffer() && Status.getCredits() === 2 * price, 'Second active crew must stay blocked');
    print('PASS: ordinary wingman fee, cached offer after Void Terror, zero credits and active crew guard');
}

function checkBlueprintSales() {
    Status.startNewGame();
    var seller = Status.getSpecialAgents()[0], price = seller.getSellItemPrice();
    var invalid = FileRead.loadAgents()[0];
    field(invalid, 'blueprintItemId').setInt(invalid, Java.type('GoF2.ItemIds').GOLD);
    Status.setCurrentStation_andInitSystem_(Galaxy.getStation(seller.getStationId()));
    Status.getStation().setBarAgents(Java.to([invalid, seller], 'GoF2.Agent[]'));
    Status.setCredits(2 * price);

    // Older builds could save a non-recipe offer. The station and the special
    // agent list also restore independent copies of the same valid seller.
    var legacy = java.lang.Boolean.getBoolean('gof2.checkLegacy');
    var codec = instance(legacy ? 'LegacyWriter' : 'SaveSerializer');
    var write = method(legacy ? 'LegacyWriter' : 'SaveSerializer', legacy ? 'recordStoreToByteArray' : 'encode', []);
    var read = method(legacy ? 'LegacySaveReader' : 'SaveSerializer',
                      legacy ? 'readRecordFromByteArray' : 'decode', [Java.type('byte[]').class]);
    restore(read.invoke(codec, write.invoke(codec)));
    var agents = Status.getStation().getBarAgents(), plan = Status.getBluePrints()[0];
    function unavailable(agent, reason) {
        var bar = loungeWith(Java.to([agent], 'GoF2.Agent[]'));
        var before = write.invoke(codec);
        bar.handleKeystate(256);
        expect(field(bar, 'chatType_').getInt(bar) === 3, reason + ' still offered');
        // A pending confirmation must also recheck the plan before charging.
        field(bar, 'chatType_').setInt(bar, 2);
        field(bar, 'missionConfirmPopup').setBoolean(bar, true);
        field(bar, 'popup').get(bar).set('Confirm', true);
        bar.handleKeystate(256);
        expect(!agent.hasAcceptedOffer() && !bar.hangarNeedsUpdate() && Arrays.equals(before, write.invoke(codec)),
               reason + ' changed credits, acceptance or progress');
    }
    unavailable(agents[0], 'Gold without a recipe');
    var bar = loungeWith(Java.to([agents[1]], 'GoF2.Agent[]'));
    var stage = field(bar, 'chatType_');
    bar.handleKeystate(256);
    for (var i = 0; i < 10 && stage.getInt(bar) === 1; i++) bar.handleKeystate(256);
    expect(stage.getInt(bar) === 2, 'Missing Wolverine offer');
    bar.handleKeystate(256);
    bar.handleKeystate(32); // decline
    bar.handleKeystate(256);
    expect(!plan.unlocked && !agents[1].hasAcceptedOffer() && Status.getCredits() === 2 * price,
           'Cancelled blueprint sale changed state');
    bar.handleKeystate(256);
    bar.handleKeystate(256);
    expect(plan.getIndex() === agents[1].getSellBlueprintIndex() && plan.unlocked && agents[1].hasAcceptedOffer() &&
           bar.hangarNeedsUpdate() && Status.getCredits() === price, 'Wolverine sale');
    unavailable(Status.getSpecialAgents()[0], 'Already owned Wolverine');
    print('PASS: restored ' + (legacy ? 'RMS' : 'G2SV') + ' lounge offers, missing recipe, cancel, purchase and duplicate');
}

function buyParticlePlan(agents, shield) {
    var bar = loungeWith(agents);
    var stage = field(bar, 'chatType_');
    function choose() {
        bar.handleKeystate(256);
    }
    choose();
    var pitch = "I've got the plans for a new plasma shield prototype. How I got them is extra.";
    expect(agents[0].getMessage().contains(pitch) && agents[0].getMessage().contains('Particle Shield'),
           'Incorrect Mashon offer text');
    for (var i = 0; i < 10 && stage.getInt(bar) === 1; i++) choose();
    expect(stage.getInt(bar) === 2, 'No buy option');
    Status.setCredits(159999);
    choose();
    expect(field(bar, 'transactionConfirmPopup_').getBoolean(bar) && !shield.unlocked &&
           Status.getCredits() === 159999, 'Insufficient funds did not block the purchase');
    choose(); // dismiss warning
    Status.setCredits(160000);
    choose(); // request purchase
    expect(field(bar, 'missionConfirmPopup').getBoolean(bar) && !shield.unlocked, 'Missing confirmation');
    choose();
    expect(shield.unlocked && agents[0].hasAcceptedOffer() && Status.getCredits() === 0,
           'Particle Shield purchase failed or charged wrong amount');
    for (var j = 0; j < 10 && stage.getInt(bar) === 3; j++) choose();
    expect(stage.getInt(bar) === 0, 'Purchase dialog did not close');
    choose();
    expect(stage.getInt(bar) === 3, 'Mashon offered a second purchase');
}

function missingItems(id) {
    return String(Achievements.details(id)).split('\n- ').slice(1);
}

function checkCollections() {
    Status.startNewGame();
    var medals = Java.type('GoF2.MedalIds');
    expect(Java.from(medals.keys).sort().join() === 'engineer,explorer,geologist,veteran,void-terror',
           'Medal catalog');
    expect(Achievements.getMedals()[medals.VETERAN] && Java.from(Achievements.getMedals()).filter(Boolean).length === 1 &&
           !Achievements.gotAllMedals() && Achievements.takeNewMedal() === -1, 'Initial medals');
    function name(id) { return String(GlobalStatus.gameText.itemName(id)); }
    var plans = Java.from(Status.getBluePrints()).map(function(plan) { return name(plan.getIndex()); });
    var cores = Java.from(Java.type('GoF2.ModConfig').CORE_IDS).map(name);
    expect(missingItems(medals.ENGINEER).join() === plans.join() &&
           missingItems(medals.GEOLOGIST).join() === cores.join(), 'Missing products and cores at zero progress');

    // The map owns the station list. A system flag or a stale visit counter cannot earn Explorer.
    Arrays.fill(Status.systemsVisited, true);
    Status.setStationsVisited(100);
    var last = Java.type('GoF2.StationIds').THYNOME;
    var flags = Galaxy.getVisitedStations();
    for (var i = 0; i < flags.length; i++) if (i !== last) Galaxy.getStation(i).visit();
    var info = String(Achievements.details(medals.EXPLORER));
    expect(info === medals.descriptions[medals.EXPLORER] + '\n\nProgress: 99/100' &&
           !Achievements.getMedals()[medals.EXPLORER], 'Explorer requires all stations, with count only');
    Arrays.fill(Status.systemsVisited, false);
    Galaxy.getStation(last).visit();
    Galaxy.getStation(last).visit();
    expect(Achievements.getMedals()[medals.EXPLORER] && Achievements.takeNewMedal() === medals.EXPLORER &&
           Achievements.takeNewMedal() === -1, 'Explorer on first docking at the final station');
    print('PASS: five gold medals, complete missing lists at zero progress and Explorer on the last visit');
}

function checkBlueprintsAndMedals() {
    Status.startNewGame();
    freshShip();
    var blueprints = Status.getBluePrints();
    expect(blueprints.length === 14 && blueprints[13].getIndex() === 176, 'New game blueprint list');
    var shield = blueprints[13];
    expect(!shield.unlocked && shield.timesProduced === 0, 'Initial Particle Shield progress');
    var medals = Java.type('GoF2.MedalIds');
    // Restore the other collections and complete the campaign before the last plan.
    Arrays.fill(Status.minedCoreTypes, true);
    Arrays.fill(Galaxy.getVisitedStations(), true);
    Status.setCurrentCampaignMission(Java.type('GoF2.StoryStage').COMPLETE);
    var save = instance('SaveSerializer');
    var bytes = method('SaveSerializer', 'encode', []).invoke(save);
    method('SaveSerializer', 'decode', [Java.type('byte[]').class]).invoke(save, bytes).restore();
    var pending = [Achievements.takeNewMedal(), Achievements.takeNewMedal(), Achievements.takeNewMedal()];
    expect(pending.sort().join() === [medals.GEOLOGIST, medals.EXPLORER, medals.VOID_TERROR].sort().join() &&
           Achievements.takeNewMedal() === -1, 'One notice per newly completed medal after restore');
    blueprints = Status.getBluePrints();
    shield = blueprints[13];
    for (var i = 0; i < 13; i++) {
        blueprints[i].unlock();
        blueprints[i].finishProduction();
    }
    blueprints[0].finishProduction();
    function checkEngineer(complete) {
        expect(Achievements.getMedals()[medals.ENGINEER] === complete && Achievements.gotAllMedals() === complete,
               'Engineer and all-medal status');
        expect(missingItems(medals.ENGINEER).join() === (complete ? '' : 'Particle Shield'),
               'One product list regardless of blueprint ownership');
        expect(Achievements.takeNewMedal() === (complete ? medals.ENGINEER : -1) &&
               Achievements.takeNewMedal() === -1, 'One notification after production');
    }
    function findShip(station, id) {
        Status.setCurrentStation_andInitSystem_(Galaxy.getStation(station));
        var stock = Java.type('GoF2.Generator').getShipBuyList(Status.getStation());
        if (stock) {
            for each (var ship in stock) if (ship.getIndex() === id) return ship;
        }
        return null;
    }
    checkEngineer(false);
    var generator = Java.type('GoF2.Generator');
    var cached = Galaxy.getStation(Java.type('GoF2.StationIds').THYNOME);
    var ships = Java.type('GoF2.ShipIds');
    var original = Globals.getShips()[ships.BETTY].cloneBase();
    cached.setShopShips(Java.to([Globals.getShips()[ships.VOIDX].cloneBase(), original], 'GoF2.Ship[]'));
    generator.refreshVoidXOffer(cached);
    expect(cached.getShopShips().length === 1 && cached.getShopShips()[0] === original,
           'Stale VoidX offer after medal migration');
    expect(!findShip(10, 8), 'VoidX available before gold');
    var phantom = findShip(41, 10);
    expect(phantom && phantom.getPrice() > 0, 'Missing Phantom');

    var AgentArray = Java.type('GoF2.Agent[]');
    var lounge = Java.type('Main.SpaceLounge').class.getDeclaredMethod('particleLounge', AgentArray.class);
    lounge.setAccessible(true);
    function visit(agents) {
        return lounge.invoke(null, Java.to([agents], 'java.lang.Object[]'));
    }
    expect(visit(new AgentArray(0)).length === 0, 'Mashon offered outside K\'ane');
    Status.setCurrentStation_andInitSystem_(Galaxy.getStation(14));
    var agents = visit(new AgentArray(0));
    var mashon = agents[0];
    expect(agents.length === 1 && mashon.getFullName() === 'Mashon Redal' && mashon.getRace() === 2 &&
           mashon.getStationId() === 14 && mashon.getSystemId() === 21 && mashon.getImageParts() !== null &&
           mashon.getSellBlueprintIndex() === 176 && mashon.getSellItemPrice() === 160000 &&
           !mashon.hasAcceptedOffer(), 'Mashon identity or offer at K\'ane');
    buyParticlePlan(agents, shield);
    agents = visit(Status.getStation().getBarAgents());
    expect(agents.length === 1 && agents[0] === mashon && mashon.hasAcceptedOffer(),
           'Mashon missing, duplicated, or still offering the blueprint after unlock');
    checkEngineer(false);

    var items = Globals.getItems();
    var ids = shield.getIngredientList();
    var amounts = items[176].getBlueprintComponentsQuantities();
    expect(Java.from(ids).join(',') === '54,174,121,122,127' &&
           Java.from(amounts).join(',') === '1,10,30,20,25', 'Particle Shield recipe');
    for (var j = 0; j < ids.length; j++) {
        expect(!shield.isComplete(), 'Particle Shield finished without component ' + ids[j]);
        shield.startProduction(items[ids[j]].makeItem(amounts[j]), amounts[j], Status.getStation().getId());
    }
    expect(shield.isComplete(), 'Particle Shield still missing components');
    shield.finishProduction();
    expect(shield.timesProduced === 1 && !shield.isComplete(), 'Particle Shield production reset');
    checkEngineer(true);
    Status.setCurrentStation_andInitSystem_(cached);
    generator.refreshVoidXOffer(cached);
    generator.refreshVoidXOffer(cached);
    expect(cached.getShopShips().length === 2 && cached.getShopShips()[0] === original &&
           cached.getShopShips()[1].getIndex() === ships.VOIDX, 'Refresh cached stock without duplicates or rerolls');
    expect(findShip(10, 8), 'Missing VoidX after five gold medals');
    var after = findShip(41, 10);
    expect(after && after.getPrice() === phantom.getPrice(), 'Phantom price changed after gold');
    print('PASS: Mashon at 159999/160000 credits, repeat dialog, Particle Shield recipe, 14-plan medals, VoidX, Phantom price ' +
          after.getPrice());
}

checkClasses();
// On a desktop JVM, java.lang.Class is loaded by the bootstrap loader.
// Resolve game resources through the same loader as the tested JAR.
var resourceClass = FileRead.class.getDeclaredField('varClass');
resourceClass.setAccessible(true);
resourceClass.set(null, FileRead.class);
GlobalStatus.random = new java.util.Random(1);
Globals.OnInitialize();
checkTables();
checkEconomy();
if (enhanced || savePath !== null) checkSave();
else print('SKIP: pass an RMS record to check stock save compatibility');
if (enhanced) {
    GlobalStatus.screenWidth = 640;
    GlobalStatus.screenHeight = 320;
    GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
    GlobalStatus.gameText.setLanguage(6);
    expect(GlobalStatus.gameText.getText(744) !== '<ERROR|LANG>', 'Missing game text');
    var config = Java.type('GoF2.ModConfig');
    var text = GlobalStatus.gameText;
    for (var id = 0; id < config.STOCK_ITEM_COUNT; id++) {
        expect(String(Globals.getItemName(id)) === String(text.getText(569 + id)), 'Stock name ' + id);
        expect(config.weaponVisual(id) === id, 'Stock weapon visual ' + id);
        expect(String(config.description(id, text)) !== '<ERROR|LANG>', 'Stock description ' + id);
    }
    expect(String(Globals.getItemName(176)) === 'Particle Shield' && String(text.getText(745)) === 'Veteran',
           'Extended name must not alias first medal');
    expect(String(config.description(176, text)).indexOf('antimatter') >= 0 &&
           String(config.description(165, text)).indexOf('30 tons') >= 0, 'Enhanced descriptions');
    print('PASS: stock and extended names, descriptions and weapon templates');
    checkSystemReuse();
    checkShops();
    checkHangar();
    checkItemOrder();
    checkModelSelection();
    var savedRandom = GlobalStatus.random, reference = new java.util.Random(47);
    GlobalStatus.random = new java.util.Random(47);
    for (var draw = 0; draw < 500; draw++) {
        var candidate;
        do { candidate = reference.nextInt(37); } while ([0,8,9,10,13,14,15].indexOf(candidate) >= 0);
        expect(Globals.getRandomEnemyFighter(0) === candidate, 'Random ship ' + draw);
    }
    expect(Globals.getRandomEnemyFighter(1) === 9 && Globals.getRandomEnemyFighter(9) === 8 &&
           GlobalStatus.random.nextInt() === reference.nextInt(), 'Special race selection');
    GlobalStatus.random = savedRandom;
    print('PASS: 500 stock fighter draws and unchanged RNG state');
    checkRefinery();
    checkMining();
    checkKhador();
    checkBlueprintSales();
    checkWingmanPay();
    checkCollections();
    checkBlueprintsAndMedals();
    checkCampaign();
}
