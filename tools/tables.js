var J = Java.type;
var Files = J('java.nio.file.Files');
var Paths = J('java.nio.file.Paths');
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
var fixedCounts = {agents: 16, items: 176, ships: 37, stations: 100, systems: 22};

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
function itemRecord(row, stock, itemId, location) {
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
            row.ingredientIds.length !== stock.ingredientIds.length ||
            row.ingredientIds.length !== row.ingredientQuantities.length) {
        throw location + ' must keep the original recipe slot count for save compatibility';
    }
    var seenIngredients = {};
    row.ingredientIds.forEach(function(id, index) {
        if (id < 0 || id >= fixedCounts.items || id === itemId || seenIngredients[id] ||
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
    if (!descriptor.names && rows.length !== stock.length) {
        throw location + ' must keep ' + stock.length + ' records in their original order';
    }
    if (descriptor.names && rows.length === 0) throw location + ' must contain at least one name';

    var bytes = new BytesOut(), writer = new Write(bytes);
    var schema = descriptor.text ? 'text' : formats[key];
    try {
        if (descriptor.names) writeValue(writer, optionalLengthList('int', 'text'), rows, location);
        else for (var i = 0; i < rows.length; i++) {
            var row = rows[i], original = stock[i], at = location + '[' + i + ']';
            if (!descriptor.text) {
                if (!row || typeof row !== 'object') throw at + ' must be a record';
                if ('id' in original && row.id !== original.id) throw at + ' must keep its original ID';
                if ('modelGroupId' in original && row.modelGroupId !== original.modelGroupId) {
                    throw at + ' must keep its original modelGroupId';
                }
                if (key === 'items') row = itemRecord(row, original, i, at);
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
        if (count && table.stock.length !== count) throw 'Unexpected stock record count for ' + table.path;
    }
}
function buildOverlay(zip, tableDir, command) {
    var descriptors = tableEntries(zip);
    var rebuilt = {};
    var tables = [];
    Object.keys(descriptors).sort().forEach(function(path) {
        var descriptor = descriptors[path];
        var stock = decode(zip, descriptor);
        var file = tableDir.resolve(path);
        if (command === 'export') {
            Files.createDirectories(file.getParent());
            Files.write(file, new JavaString(JSON.stringify(stock, null, 2) + '\n').getBytes(UTF8));
            print(path + ': ' + stock.length);
        } else {
            var rows = JSON.parse(String(new JavaString(Files.readAllBytes(file), UTF8)));
            var bytes = encode(descriptor, rows, stock, path);
            var original = readBytes(zip, descriptor.entry);
            if (command === 'verify' && !Arrays.equals(original, bytes)) throw 'Round-trip differs: ' + path;
            rebuilt[String(descriptor.entry.getName())] = bytes;
        }
        tables.push({path: path, descriptor: descriptor, stock: stock});
    });
    checkRows(tables);
    if (tables.length === 0) throw 'No Mascot V3 tables found';
    print(command + ': ' + tables.length + ' stock table files');
    return rebuilt;
}
function repack(zip, inputPath, overlay, outputPath) {
    if (inputPath.equals(outputPath) || (Files.exists(outputPath) && Files.isSameFile(inputPath, outputPath))) {
        throw 'Use an output JAR distinct from the original';
    }
    var entries = zip.entries();
    var changed = false;
    while (entries.hasMoreElements()) {
        var entry = entries.nextElement(), name = String(entry.getName());
        if (overlay[name] && !Arrays.equals(overlay[name], readBytes(zip, entry))) { changed = true; break; }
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
            var target = new ZipEntry(name);
            target.setTime(946684800000);
            out.putNextEntry(target);
            out.write(overlay[name] || readBytes(zip, original));
            out.closeEntry();
        }
    } finally { out.close(); }
}

var command = String(arguments[0]);
if (['export', 'verify', 'repack'].indexOf(command) < 0 || arguments.length !== (command === 'repack' ? 4 : 3)) {
    throw 'Usage: jjs tools/tables.js -- export|verify|repack Base.jar TableDirectory [Output.jar]';
}
var input = Paths.get(arguments[1]).toAbsolutePath().normalize();
var tableDir = Paths.get(arguments[2]).toAbsolutePath().normalize();
var zip = new Zip(input.toFile());
try {
    var overlay = buildOverlay(zip, tableDir, command);
    if (command === 'repack') repack(zip, input, overlay, Paths.get(arguments[3]).toAbsolutePath().normalize());
} finally { zip.close(); }

