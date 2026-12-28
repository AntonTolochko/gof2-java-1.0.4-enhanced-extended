var J = Java.type;
var Files = J('java.nio.file.Files');
var Paths = J('java.nio.file.Paths');
load(String(Paths.get(__DIR__, 'World.js')));
var UTF8 = J('java.nio.charset.StandardCharsets').UTF_8;
var JavaString = J('java.lang.String');
var Zip = J('java.util.zip.ZipFile');
var ZipWriter = J('java.util.zip.ZipOutputStream');
var ZipEntry = J('java.util.zip.ZipEntry');
var BytesIn = J('java.io.ByteArrayInputStream');
var BytesOut = J('java.io.ByteArrayOutputStream');
var Read = J('java.io.DataInputStream');
var Write = J('java.io.DataOutputStream');
var Arrays = J('java.util.Arrays');

var types = {
    int: ['readInt', 'writeInt', -2147483648, 2147483647],
    short: ['readShort', 'writeShort', -32768, 32767],
    byte: ['readByte', 'writeByte', -128, 127],
    text: ['readUTF', 'writeUTF']
};
function optionalLengthList(count, element) {
    return {count: count, element: element};
}
var ints = optionalLengthList('int', 'int');
var coordinates = [['x', 'int'], ['y', 'int'], ['z', 'int']];
var rotation = [['rotationX', 'short'], ['rotationY', 'short'], ['rotationZ', 'short']];
var part = [['modelId', 'short']].concat(coordinates, rotation);
var shipPart = part.concat([['auxX', 'short'], ['auxY', 'short'], ['auxZ', 'short']]);

var formats = {
    agents: [
        ['name', 'text'], ['id', 'int'], ['stationId', 'int'], ['systemId', 'int'],
        ['race', 'int'], ['maleFlag', 'int'], ['coordinatesSystemId', 'int'],
        ['blueprintItemId', 'int'], ['price', 'int'], ['portrait', optionalLengthList('int', 'byte')]
    ],
    items: [['ingredientIds', ints], ['ingredientQuantities', ints], ['attributes', ints]],
    shipparts: [['modelGroupId', 'byte'], ['parts', optionalLengthList('byte', shipPart)]],
    ships: [
        ['id', 'int'], ['hull', 'int'], ['cargoCapacity', 'int'], ['price', 'int'],
        ['primarySlots', 'int'], ['secondarySlots', 'int'], ['turretSlots', 'int'],
        ['equipmentSlots', 'int'], ['handlingHundredths', 'int']
    ],
    stationparts: [
        ['modelGroupId', 'byte'], ['baseModelId', 'short'],
        ['parts', optionalLengthList('byte', part)]
    ],
    stations: [
        ['name', 'text'], ['id', 'int'], ['systemId', 'int'],
        ['techLevel', 'int'], ['field4', 'int']
    ],
    systems: [
        ['name', 'text'], ['field1', 'int'], ['flag2', 'int'],
        ['race', 'int'], ['field4', 'int'], ['field5', 'int'], ['field6', 'int'],
        ['jumpgateStationId', 'int'], ['field8', 'int'],
        ['coordinates', ints], ['stationIds', ints], ['connectedSystemIds', ints], ['field12', ints]
    ]
};
var fixedCounts = JSON.parse(String(new JavaString(Files.readAllBytes(Paths.get(__DIR__, 'catalog.json')), UTF8)));

// When building without a stock JAR, keep the same record positions and save layout.
var groupIds = {
    shipparts: [
        1,2,4,5,6,7,8,3,12,13,17,22,27,28,26,29,30,31,21,25,23,24,37,19,18,20,32,33,35,36,34,15,10,11,16,9,14
    ],
    stationparts: [
        102,102,102,102,102,102,102,102,6,68,84,43,33,78,77,46,80,48,88,87,39,5,56,81,98,23,24,4,96,21,
        89,49,31,85,57,83,79,11,97,2,100,42,72,67,36,94,82,40,3,44,93,71,69,8,74,95,25,73,9,41,50,38,
        22,76,66,10,34,92,90,45,70,37,32,86,7,99,75,91,58,1,47,101
    ]
};
var recipeSlots = {11:6, 15:6, 25:5, 27:5, 33:3, 37:4, 46:6, 54:5, 59:5, 67:4, 85:8, 90:5, 96:6};
var dictionaries = [
    'bobolan_0', 'bobolan_1', 'cyborg_0', 'grey_0', 'multipod_0', 'multipod_1',
    'nivelian_0', 'nivelian_1', 'terran_0_m', 'terran_0_w', 'terran_1', 'vossk_0', 'vossk_1'
];

function createTableEntries() {
    var entries = {};
    function add(key) {
        entries['txt/' + key + '.json'] = {
            entry: new ZipEntry('data/txt/' + key + '.bin'), key: key, names: /^names_/.test(key)
        };
    }
    Object.keys(formats).forEach(add);
    dictionaries.forEach(function(suffix) { add('names_' + suffix); });
    entries['lang/ru/ru.json'] = {entry: new ZipEntry('data/lang/ru/ru.lang'), key: 'ru', text: true};
    return entries;
}

function readValue(stream, schema) {
    if (typeof schema === 'string') return stream[types[schema][0]]();
    if (Array.isArray(schema)) {
        var row = {};
        for each (var field in schema) row[field[0]] = readValue(stream, field[1]);
        return row;
    }
    var length = readValue(stream, schema.count);
    if (length < 0 || length > stream.available()) throw 'Invalid list length ' + length;
    var list = [];
    for (var i = 0; i < length; i++) list.push(readValue(stream, schema.element));
    return list;
}
function writeValue(stream, schema, value, location) {
    if (typeof schema === 'string') {
        var type = types[schema];
        if (schema === 'text') {
            if (typeof value !== 'string') throw location + ' must be a string';
        } else if (typeof value !== 'number' || value !== Math.floor(value) || value < type[2] || value > type[3]) {
            throw location + ' must fit a signed ' + schema;
        }
        stream[type[1]](value);
        return;
    }
    if (Array.isArray(schema)) {
        if (!value || typeof value !== 'object' || Array.isArray(value)) throw location + ' must be a record';
        for each (var field in schema) writeValue(stream, field[1], value[field[0]], location + '.' + field[0]);
        return;
    }
    if (!Array.isArray(value)) throw location + ' must be an array';
    writeValue(stream, schema.count, value.length, location + '.length');
    for (var i = 0; i < value.length; i++) writeValue(stream, schema.element, value[i], location + '[' + i + ']');
}
function readBytes(zip, entry) {
    var stream = zip.getInputStream(entry);
    var buffer = new BytesOut();
    var block = new (J('byte[]'))(8192);
    try {
        for (var size; (size = stream.read(block)) !== -1;) buffer.write(block, 0, size);
        return buffer.toByteArray();
    } finally { stream.close(); }
}
function tableEntries(zip) {
    var entries = {};
    var entriesIterator = zip.entries();
    while (entriesIterator.hasMoreElements()) {
        var entry = entriesIterator.nextElement();
        var name = String(entry.getName());
        if (!/^data\/(txt\/[^/]+\.bin|lang\/[^/]+\/[^/]+\.lang)$/.test(name)) continue;
        var file = name.slice(name.lastIndexOf('/') + 1);
        var key = file.slice(0, file.lastIndexOf('.'));
        var text = name.indexOf('data/lang/') === 0;
        var names = /^names_/.test(key);
        if (!text && !names && !formats[key]) throw 'No codec for ' + name;
        var relative = name.substring(5).replace(/\.(bin|lang)$/, '.json');
        entries[relative] = {entry: entry, key: key, text: text, names: names};
    }
    return entries;
}
function decode(zip, descriptor) {
    var stream = new Read(new BytesIn(readBytes(zip, descriptor.entry)));
    var rows = [];
    try {
        if (descriptor.names) rows = readValue(stream, optionalLengthList('int', 'text'));
        else {
            var schema = descriptor.text ? 'text' : formats[descriptor.key];
            while (stream.available() > 0) rows.push(readValue(stream, schema));
        }
        if (stream.available() !== 0) throw 'Unconsumed bytes in ' + descriptor.entry.getName();
        if (descriptor.key === 'items') {
            rows.forEach(function(row, itemId) {
                var pairs = [];
                for (var i = 0; i < row.attributes.length; i += 2) {
                    pairs.push({id: row.attributes[i], value: row.attributes[i + 1]});
                }
                row.itemId = itemId;
                row.attributes = pairs;
            });
        }
        return rows;
    } finally { stream.close(); }
}
function itemRecord(row, slots, itemId, location) {
    if (row.itemId !== itemId) throw location + ' must keep its original itemId';
    if (!Array.isArray(row.attributes) || row.attributes.length < 9) throw location + ' needs its core attributes';
    var flat = [];
    var seen = {};
    row.attributes.forEach(function(attribute, index) {
        if (!attribute || typeof attribute.id !== 'number' || attribute.id < 0 ||
                seen[attribute.id] || (index < 9 && attribute.id !== index)) {
            throw location + ' needs unique attribute IDs and the original core attribute order';
        }
        seen[attribute.id] = true;
        flat.push(attribute.id, attribute.value);
    });
    if (flat[1] !== itemId) throw location + ' must keep the original ID in attribute 0';
    if (!Array.isArray(row.ingredientIds) || !Array.isArray(row.ingredientQuantities) ||
            row.ingredientIds.length !== slots ||
            row.ingredientIds.length !== row.ingredientQuantities.length) {
        throw location + ' must keep the original recipe slot count for save compatibility';
    }
    var seenIngredients = {};
    row.ingredientIds.forEach(function(id, index) {
        if (id < 0 || id >= (catalog ? catalog.length : fixedCounts.items) || id === itemId || seenIngredients[id] ||
                row.ingredientQuantities[index] < 1) {
            throw location + ' has an invalid or duplicate recipe ingredient';
        }
        seenIngredients[id] = true;
    });
    return {ingredientIds: row.ingredientIds, ingredientQuantities: row.ingredientQuantities, attributes: flat};
}
function encode(descriptor, rows, stock, location) {
    if (!Array.isArray(rows)) throw location + ' must contain an array';
    var key = descriptor.key;
    var count = fixedCounts[key];
    if (World.keys[key]) count = World.keys[key].length;
    else if (key === 'items' && catalog) count = catalog.length;
    else if (stock) count = stock.length;
    else if (descriptor.text) count = 1198;
    else if (groupIds[key]) {
        count = groupIds[key].length;
        if (command === 'create' && enhancedWorld && rows.length > count) count = rows.length;
    }
    if (!descriptor.names && rows.length !== count) {
        throw location + ' must keep ' + count + ' records in their original order';
    }
    if (descriptor.names && rows.length === 0) throw location + ' must contain at least one name';

    var bytes = new BytesOut(), writer = new Write(bytes);
    var schema = descriptor.text ? 'text' : formats[key];
    try {
        if (descriptor.names) writeValue(writer, optionalLengthList('int', 'text'), rows, location);
        else for (var i = 0; i < rows.length; i++) {
            var row = rows[i], original = stock && stock[i], at = location + '[' + i + ']';
            if (!descriptor.text) {
                if (!row || typeof row !== 'object') throw at + ' must be a record';
                if (key === 'agents' || key === 'ships' || key === 'stations') {
                    if (row.id !== (original ? original.id : i)) throw at + ' must keep its original ID';
                }
                if (groupIds[key] && row.modelGroupId !== (original ? original.modelGroupId :
                    i < groupIds[key].length ? groupIds[key][i] :
                    (key === 'shipparts' ? fixedCounts.ships : fixedCounts.stations + 2) + 1 + i - groupIds[key].length)) {
                    throw at + ' must keep its original modelGroupId';
                }
                if (key === 'items') {
                    var slots = catalog ? row.ingredientIds.length : original ? original.ingredientIds.length : (recipeSlots[i] || 0);
                    row = itemRecord(row, slots, i, at);
                }
            }
            writeValue(writer, schema, row, at);
        }
        writer.flush();
        return bytes.toByteArray();
    } finally { writer.close(); }
}
function checkRows(tables) {
    for each (var table in tables) {
        var count = fixedCounts[table.descriptor.key];
        if (count && table.stock && table.stock.length !== count) throw 'Unexpected stock record count for ' + table.path;
    }
}
function buildOverlay(zip, tableDir, command) {
    var create = command === 'create';
    var descriptors = create ? createTableEntries() : tableEntries(zip);
    var rebuilt = {};
    var source = {};
    if (command !== 'export') {
        Object.keys(descriptors).forEach(function(path) {
            var key = descriptors[path].key;
            source[key] = catalog && key === 'items' ? catalog :
                World.keys[key] && !Files.exists(tableDir.resolve(path)) ? World.base(key) :
                JSON.parse(String(new JavaString(Files.readAllBytes(tableDir.resolve(path)), UTF8)));
        });
        // Keyless numeric exports are for standalone round trips only.
        if (create && catalog) {
            ['ships', 'systems', 'stations'].forEach(function(kind) {
                if (!source[kind].length || source[kind][0].key === undefined)
                    throw kind + ' slot 0: expected ' + World.keys[kind][0] + ', got <missing> (keyless table)';
            });
        }
        var itemKeys = catalog ? catalog.map(function(item) { return item.key; }) : [];
        World.resolve(source, itemKeys);
        if (enhancedWorld || (create && catalog)) ModelAssets.resolve(models, source);
    }
    var tables = [];
    Object.keys(descriptors).sort().forEach(function(path) {
        var descriptor = descriptors[path];
        var stock = create ? null : decode(zip, descriptor);
        var file = tableDir.resolve(path);
        if (command === 'export') {
            Files.createDirectories(file.getParent());
            Files.write(file, new JavaString(JSON.stringify(stock, null, 2) + '\n').getBytes(UTF8));
            print(path + ': ' + stock.length);
        } else {
            var rows = source[descriptor.key];
            if (catalog && descriptor.text) {
                for (var i = 0; i < fixedCounts.items; i++) rows[fixedCounts.firstItemName + i] = catalog[i].name;
            }
            var bytes = encode(descriptor, rows, stock, path);
            if (command === 'verify' && !Arrays.equals(readBytes(zip, descriptor.entry), bytes)) throw 'Round-trip differs: ' + path;
            rebuilt[String(descriptor.entry.getName())] = bytes;
        }
        tables.push({path: path, descriptor: descriptor, stock: stock});
    });
    checkRows(tables);
    if (tables.length === 0) throw 'No Mascot V3 tables found';
    print(command + ': ' + tables.length + ' stock table files');
    return rebuilt;
}
function writeEntry(out, name, bytes) {
    var target = new ZipEntry(name);
    target.setTime(946684800000);
    out.putNextEntry(target);
    out.write(bytes);
    out.closeEntry();
}
function repack(zip, inputPath, overlay, outputPath, create) {
    if (inputPath.equals(outputPath) || (Files.exists(outputPath) && Files.isSameFile(inputPath, outputPath))) {
        throw 'Use an output JAR distinct from the original';
    }
    var entries = zip.entries();
    var changed = create;
    if (create) {
        var hasAtlas = zip.getEntry('data/interface/items.png') !== null;
        if (zip.size() !== fixedCounts.sharedAssets + (hasAtlas ? 1 : 0)) throw 'Incomplete asset archive';
    }
    while (entries.hasMoreElements()) {
        var entry = entries.nextElement(), name = String(entry.getName());
        if (create) {
            if (!/^data\/(interface|sound|textures|v3d)\//.test(name)) throw 'Unexpected asset path: ' + name;
        } else if (overlay[name] && !Arrays.equals(overlay[name], readBytes(zip, entry))) {
            changed = true;
            break;
        }
    }
    if (!changed) {
        Files.copy(inputPath, outputPath, J('java.nio.file.StandardCopyOption').REPLACE_EXISTING);
        print('All table bytes match; original container copied byte for byte.');
        return;
    }
    var out = new ZipWriter(Files.newOutputStream(outputPath));
    try {
        entries = zip.entries();
        while (entries.hasMoreElements()) {
            var original = entries.nextElement();
            var name = String(original.getName());
            writeEntry(out, name, overlay[name] || readBytes(zip, original));
        }
        if (create) Object.keys(overlay).sort().forEach(function(path) {
            writeEntry(out, path, overlay[path]);
        });
    } finally { out.close(); }
}

var command = String(arguments[0]);
var writesJar = command === 'repack' || command === 'create';
if (['export', 'verify', 'repack', 'create'].indexOf(command) < 0 || (!(command === 'create' && (arguments.length === 5 || arguments.length === 7)) && arguments.length !== (writesJar ? 4 : 3))) {
    throw 'Usage: jjs tools/tables.js -- export|verify|repack Base.jar TableDirectory [Output.jar]\n' +
          '       jjs tools/tables.js -- create Assets.jar TableDirectory Output.jar';
}
var input = Paths.get(arguments[1]).toAbsolutePath().normalize();
var tableDir = Paths.get(arguments[2]).toAbsolutePath().normalize();
// Full builds pass the compiler output. Standalone stock checks also accept raw exported tables.
var catalog = null;
var enhancedWorld = arguments.length === 7;
load(String(Paths.get(__DIR__, 'ModelAssets.js')));
var models = enhancedWorld ? ModelAssets.scan(Paths.get(arguments[6])) : [];
if (enhancedWorld) World.configure(arguments[5]);
if (arguments.length >= 5) {
    catalog = JSON.parse(String(new JavaString(Files.readAllBytes(Paths.get(arguments[4])), UTF8)));
} else if (command !== 'export' && !Files.exists(tableDir.resolve('txt/items.json'))) {
    load(String(Paths.get(__DIR__, 'ItemCatalog.js')));
    catalog = ItemCatalog.compile(ItemCatalog.load(String(Paths.get(__DIR__, '../data/items'))), false, 1);
}
var zip = new Zip(input.toFile());
try {
    var overlay = buildOverlay(zip, tableDir, command);
    if (writesJar) repack(zip, input, overlay, Paths.get(arguments[3]).toAbsolutePath().normalize(), command === 'create');
} finally { zip.close(); }

