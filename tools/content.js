// Stock sizes are shared by the table encoder, validation and generated Java.
var fixedCounts = readContent(String(Java.type('java.nio.file.Paths').get(__DIR__, 'catalog.json')));
var shieldId = fixedCounts.items;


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
    var seller = config.blueprint.seller;
    assertText(seller.name, 32, 'blueprint.seller.name');
    assertText(seller.offer, 250, 'blueprint.seller.offer');
    assertInteger(seller.race, 0, 7, 'blueprint.seller.race');
    assertInteger(seller.stationId, 0, fixedCounts.stations - 1, 'blueprint.seller.stationId');
    assertInteger(seller.systemId, 0, fixedCounts.systems - 1, 'blueprint.seller.systemId');

    assertInteger(config.medals.handymanGold, 7, 14, 'medals.handymanGold');
    assertInteger(config.medals.engineerGold, 7, 14, 'medals.engineerGold');
    assertInteger(config.shipStock.stationId, 0, fixedCounts.stations - 1, 'shipStock.stationId');
    assertInteger(config.shipStock.shipId, 0, fixedCounts.ships - 1, 'shipStock.shipId');
    var width = config.interface.itemCellWidth;
    assertInteger(width, 31, 41, 'interface.itemCellWidth');
    if (width % 2 !== 1) throw 'interface.itemCellWidth must be odd to center the item sprite';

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
