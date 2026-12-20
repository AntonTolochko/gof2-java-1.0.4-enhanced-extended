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
    assertText(seller.name, 32, 'blueprint.seller.name');
    assertText(seller.offer, 250, 'blueprint.seller.offer');
    assertInteger(seller.race, 0, 7, 'blueprint.seller.race');
    assertInteger(seller.stationId, 0, 99, 'blueprint.seller.stationId');
    assertInteger(seller.systemId, 0, 21, 'blueprint.seller.systemId');

    if (!Array.isArray(bp.ingredients) || bp.ingredients.length !== 5) {
        throw 'blueprint.ingredients requires five entries for compatibility with existing Particle Shield saves';
    }
    var seen = {};
    for each (var ingredient in bp.ingredients) {
        assertInteger(ingredient.itemId, 0, 175, 'ingredient.itemId');
        assertInteger(ingredient.quantity, 1, 1000, 'ingredient.quantity');
        if (seen[ingredient.itemId]) throw 'Duplicate ingredient itemId ' + ingredient.itemId;
        seen[ingredient.itemId] = true;
    }

    assertInteger(config.medals.handymanGold, 7, 14, 'medals.handymanGold');
    assertInteger(config.medals.engineerGold, 7, 14, 'medals.engineerGold');
    assertInteger(config.shipStock.stationId, 0, 99, 'shipStock.stationId');
    assertInteger(config.shipStock.shipId, 0, 36, 'shipStock.shipId');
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
