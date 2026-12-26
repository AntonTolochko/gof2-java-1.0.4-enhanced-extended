// Stock sizes are shared by the table encoder, validation and generated Java.
var fixedCounts = readContent(String(Java.type('java.nio.file.Paths').get(__DIR__, 'catalog.json')));
var shieldId = fixedCounts.items;
var itemCount = fixedCounts.items + 1;
var coreYieldAttribute = 37;

function readContent(path) {
    var Files = Java.type('java.nio.file.Files');
    var Paths = Java.type('java.nio.file.Paths');
    var Charset = Java.type('java.nio.charset.StandardCharsets');
    var JavaString = Java.type('java.lang.String');
    return JSON.parse(String(new JavaString(Files.readAllBytes(Paths.get(path)), Charset.UTF_8)));
}

function assertInteger(value, min, max, field) {
    if (typeof value !== 'number' || value !== Math.floor(value) || value < min || value > max) {
        throw field + ' must be an integer from ' + min + ' to ' + max;
    }
}

function assertText(value, maxLength, field) {
    if (typeof value !== 'string' || value.length < 1 || value.length > maxLength || !/^[ -~]+$/.test(value)) {
        throw field + ' must contain 1 to ' + maxLength + ' printable ASCII characters supported by the game font';
    }
}

function validateContent(config, basePath) {
    var shield = config.particleShield;
    assertText(shield.name, 32, 'particleShield.name');
    assertText(shield.description, 250, 'particleShield.description');
    assertInteger(shield.capacity, 1, 20000, 'particleShield.capacity');
    assertInteger(shield.rechargeMs, 100, 1000000, 'particleShield.rechargeMs');
    assertInteger(shield.minPrice, 100, 10000000, 'particleShield.minPrice');
    assertInteger(shield.maxPrice, shield.minPrice, 10000000, 'particleShield.maxPrice');
    assertInteger(shield.techLevel, 1, 10, 'particleShield.techLevel');

    var bp = config.blueprint;
    var seller = bp.seller;
    assertInteger(bp.price, 1, 10000000, 'blueprint.price');
    if (bp.stockPrices !== undefined) {
        if (!bp.stockPrices || typeof bp.stockPrices !== 'object' || Array.isArray(bp.stockPrices)) {
            throw 'blueprint.stockPrices must map item IDs to blueprint prices';
        }
        Object.keys(bp.stockPrices).forEach(function(id) {
            if (!/^(0|[1-9][0-9]*)$/.test(id)) throw 'Invalid blueprint item ID: ' + id;
            assertInteger(Number(id), 0, fixedCounts.items - 1, 'blueprint item ID');
            assertInteger(bp.stockPrices[id], 1, 10000000, 'blueprint.stockPrices.' + id);
        });
    }
    assertText(seller.name, 32, 'blueprint.seller.name');
    assertText(seller.offer, 250, 'blueprint.seller.offer');
    assertInteger(seller.race, 0, 7, 'blueprint.seller.race');
    assertInteger(seller.stationId, 0, fixedCounts.stations - 1, 'blueprint.seller.stationId');
    assertInteger(seller.systemId, 0, fixedCounts.systems - 1, 'blueprint.seller.systemId');

    if (!Array.isArray(bp.ingredients) || bp.ingredients.length !== 5) {
        throw 'blueprint.ingredients requires five entries for compatibility with existing Particle Shield saves';
    }
    var seen = {};
    for each (var ingredient in bp.ingredients) {
        assertInteger(ingredient.itemId, 0, fixedCounts.items - 1, 'ingredient.itemId');
        assertInteger(ingredient.quantity, 1, 1000, 'ingredient.quantity');
        if (seen[ingredient.itemId]) throw 'Duplicate ingredient itemId ' + ingredient.itemId;
        seen[ingredient.itemId] = true;
    }

    assertInteger(config.medals.handymanGold, 7, 14, 'medals.handymanGold');
    assertInteger(config.medals.engineerGold, 7, 14, 'medals.engineerGold');
    assertInteger(config.shipStock.stationId, 0, fixedCounts.stations - 1, 'shipStock.stationId');
    assertInteger(config.shipStock.shipId, 0, fixedCounts.ships - 1, 'shipStock.shipId');
    if (config.mining !== undefined) {
        var yields = config.mining && config.mining.coreYieldByDrill;
        if (!yields || typeof yields !== 'object' || Array.isArray(yields)) {
            throw 'mining.coreYieldByDrill must map drill IDs to core counts';
        }
        Object.keys(yields).forEach(function(id) {
            if (!/^(0|[1-9][0-9]*)$/.test(id)) throw 'Invalid mining drill ID: ' + id;
            assertInteger(Number(id), 0, fixedCounts.items - 1, 'mining drill ID');
            assertInteger(yields[id], 1, 100, 'mining.coreYieldByDrill.' + id);
        });
        if (config.mining.corePriceMultiplier !== undefined) {
            assertInteger(config.mining.corePriceMultiplier, 1, 100, 'mining.corePriceMultiplier');
        }
    }
    if (config.cloaks !== undefined) {
        if (!config.cloaks || typeof config.cloaks !== 'object' || Array.isArray(config.cloaks)) {
            throw 'cloaks must map item IDs to duration and cooldown values';
        }
        Object.keys(config.cloaks).forEach(function(id) {
            if (!/^(0|[1-9][0-9]*)$/.test(id)) throw 'Invalid cloak item ID: ' + id;
            assertInteger(Number(id), 0, fixedCounts.items - 1, 'cloak item ID');
            var cloak = config.cloaks[id];
            if (!cloak) throw 'Missing cloak timings for item ' + id;
            assertInteger(cloak.durationMs, 1, 1000000, 'cloaks.' + id + '.durationMs');
            assertInteger(cloak.cooldownMs, 1, 1000000, 'cloaks.' + id + '.cooldownMs');
            if (cloak.maxPrice !== undefined) {
                assertInteger(cloak.maxPrice, 1, 10000000, 'cloaks.' + id + '.maxPrice');
            }
        });
    }
    var width = config.interface.itemCellWidth;
    assertInteger(width, 31, 41, 'interface.itemCellWidth');
    if (width % 2 !== 1) throw 'interface.itemCellWidth must be odd to center the 31-pixel sprite';

    var Zip = Java.type('java.util.zip.ZipFile');
    var Input = Java.type('java.io.DataInputStream');
    var zip = new Zip(basePath);
    try {
        var stations = new Input(zip.getInputStream(zip.getEntry('data/txt/stations.bin')));
        try {
            var sellerSystem = -1;
            var hasStockStation = false;
            while (stations.available() > 0) {
                stations.readUTF();
                var stationId = stations.readInt();
                var systemId = stations.readInt();
                stations.readInt();
                stations.readInt();
                if (stationId === seller.stationId) sellerSystem = systemId;
                if (stationId === config.shipStock.stationId) hasStockStation = true;
            }
            if (sellerSystem !== seller.systemId) throw 'The seller station does not belong to blueprint.seller.systemId';
            if (!hasStockStation) throw 'Unknown shipStock.stationId';
        } finally {
            stations.close();
        }
    } finally {
        zip.close();
    }
}
