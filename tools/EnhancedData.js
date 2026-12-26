// Java 8 Nashorn: jjs tools/content.js tools/EnhancedData.js -- data.jar enhanced.jar content.json assets ModConfig.java
// Resource-only input and output. EnhancedData.json lives beside this script.
var J = Java.type;
var Files = J('java.nio.file.Files'), Paths = J('java.nio.file.Paths');
var Zip = J('java.util.zip.ZipFile'), ZipOut = J('java.util.zip.ZipOutputStream'), Entry = J('java.util.zip.ZipEntry');
var BytesIn = J('java.io.ByteArrayInputStream'), BytesOut = J('java.io.ByteArrayOutputStream');
var Reader = J('java.io.DataInputStream'), Writer = J('java.io.DataOutputStream');
var ImageIO = J('javax.imageio.ImageIO'), Image = J('java.awt.image.BufferedImage');
var Digest = J('java.security.MessageDigest');

function readEntry(zip, entry) {
    if (entry === null) throw 'Missing required data entry';
    var stream = zip.getInputStream(entry), buffer = new BytesOut(), block = new (J('byte[]'))(8192);
    try {
        for (var n; (n = stream.read(block)) !== -1;) buffer.write(block, 0, n);
        return buffer.toByteArray();
    } finally { stream.close(); }
}

function readArray(input) {
    var count = input.readInt(), values = [];
    if (count < 0 || count > input.available() / 4) throw 'Invalid item array size ' + count;
    for (var i = 0; i < count; i++) values.push(input.readInt());
    return values;
}

function writeArray(output, values) {
    output.writeInt(values.length);
    values.forEach(function(value) {
        assertInteger(value, -2147483648, 2147483647, 'item value');
        output.writeInt(value);
    });
}

// Keep the original attribute order. Search only IDs, never the values interleaved with them.
function attribute(fields, key) {
    for (var i = 0; i < fields.length; i += 2) if (fields[i] === key) return i + 1;
    throw 'Missing attribute ' + key + ' on item ' + fields[1];
}

function modifyEquipment(id, fields, config) {
    var type = fields[attribute(fields, 2)];
    var mining = config.mining || {}, yields = mining.coreYieldByDrill || {};
    if (type === 24) {
        var multiplier = mining.corePriceMultiplier || 1;
        fields[attribute(fields, 7)] *= multiplier;
        fields[attribute(fields, 8)] *= multiplier;
    }
    if (yields[id] !== undefined) {
        if (type !== 19) throw 'Expected a drill at item ' + id;
        var index = 0;
        while (index < fields.length && fields[index] !== coreYieldAttribute) index += 2;
        fields[index] = coreYieldAttribute;
        fields[index + 1] = yields[id];
    }
    var cloak = config.cloaks && config.cloaks[id];
    if (cloak) {
        if (type !== 21) throw 'Expected a cloak at item ' + id;
        fields[attribute(fields, 33)] = cloak.durationMs;
        fields[attribute(fields, 34)] = cloak.cooldownMs;
        if (cloak.maxPrice !== undefined) {
            if (cloak.maxPrice < fields[attribute(fields, 7)]) throw 'Invalid maximum price on cloak ' + id;
            fields[attribute(fields, 8)] = cloak.maxPrice;
        }
    }
}

function shieldFields(fluxed, shield) {
    var replace = {
        0: shieldId, 3: shield.techLevel, 4: 19, 5: 21, 6: 0,
        7: shield.minPrice, 8: shield.maxPrice, 16: shield.capacity, 17: shield.rechargeMs
    };
    var fields = [];
    for (var i = 0; i < fluxed.length; i += 2) {
        var key = fluxed[i];
        if (key === 36 || key === 52) continue;
        fields.push(key, replace[key] === undefined ? fluxed[i + 1] : replace[key]);
        delete replace[key];
    }
    Object.keys(replace).forEach(function(key) { fields.push(Number(key), replace[key]); });
    return fields;
}

function changeRecipe(id, parts, amounts, recipe) {
    // The corresponding Java save migration expects this many active slots per blueprint.
    var sizes = {54: 5, 59: 5, 67: 5, 85: 8, 90: 4, 96: 7};
    if (!Array.isArray(recipe) || recipe.length !== sizes[id]) throw 'Unexpected slot count for recipe ' + id;
    var used = {};
    recipe.forEach(function(pair, slot) {
        // A null slot inherits both values from the editable stock item table.
        if (pair !== null) {
            if (!Array.isArray(pair) || pair.length !== 2) throw 'Expected [itemId, quantity] for recipe ' + id;
            parts[slot] = pair[0];
            amounts[slot] = pair[1];
        }
        assertInteger(parts[slot], 0, fixedCounts.items - 1, 'ingredient ID');
        assertInteger(amounts[slot], 1, 2147483647, 'ingredient quantity');
        if (parts[slot] === id || used[parts[slot]]) throw 'Invalid or duplicate ingredient on item ' + id;
        used[parts[slot]] = true;
    });
    parts.length = amounts.length = recipe.length;
}

function items(bytes, config, recipes) {
    var input = new Reader(new BytesIn(bytes)), buffer = new BytesOut(), output = new Writer(buffer);
    var fluxed;
    for (var id = 0; id < fixedCounts.items; id++) {
        var parts = readArray(input), amounts = readArray(input), fields = readArray(input);
        if (parts.length !== amounts.length || fields.length % 2 !== 0 || fields[attribute(fields, 0)] !== id) {
            throw 'Invalid stock item ' + id;
        }
        if (recipes[id]) changeRecipe(id, parts, amounts, recipes[id]);
        modifyEquipment(id, fields, config);
        if (id === 54) fluxed = fields;
        writeArray(output, parts);
        writeArray(output, amounts);
        writeArray(output, fields);
    }
    if (input.available() !== 0) throw 'Unexpected trailing stock item data';
    var ingredients = config.blueprint.ingredients;
    writeArray(output, ingredients.map(function(part) { return part.itemId; }));
    writeArray(output, ingredients.map(function(part) { return part.quantity; }));
    writeArray(output, shieldFields(fluxed, config.particleShield));
    output.flush();
    return buffer.toByteArray();
}

function language(bytes, strings) {
    // The V3 ru.lang file stores English text as Java modified UTF-8. Preserve all IDs.
    var input = new Reader(new BytesIn(bytes)), buffer = new BytesOut(), output = new Writer(buffer);
    var index = 0;
    while (input.available() > 0) {
        var old = input.readUTF();
        output.writeUTF(strings[index] === undefined ? old : strings[index]);
        index++;
    }
    if (index !== 1198) throw 'Unexpected language table size: ' + index;
    output.flush();
    return buffer.toByteArray();
}

function swap(bytes) {
    var size = bytes.length;
    var count = size < 100 ? 10 + size % 10 : size < 200 ? 50 + size % 20 :
                size < 300 ? 80 + size % 20 : 100 + size % 50;
    for (var i = 0; i < count; i++) {
        var other = size - 1 - i, value = bytes[i];
        bytes[i] = bytes[other];
        bytes[other] = value;
    }
    return bytes;
}
function readImage(bytes, width, height) {
    var image = ImageIO.read(new BytesIn(swap(bytes)));
    if (image === null || image.getWidth() !== width || image.getHeight() !== height) {
        throw 'Expected packed image ' + width + ' x ' + height;
    }
    return image;
}
function writeImage(image) {
    var result = new BytesOut();
    if (!ImageIO.write(image, 'png', result)) throw 'Missing PNG writer';
    return swap(result.toByteArray());
}
function itemAtlas(bytes, assets) {
    var stock = readImage(bytes, 31 * fixedCounts.items, 15);
    var shield = ImageIO.read(assets.resolve('particle-shield.png').toFile());
    if (shield === null || shield.getWidth() !== 31 || shield.getHeight() !== 15 || !shield.getColorModel().hasAlpha()) {
        throw 'Particle Shield needs a transparent 31 x 15 PNG';
    }
    var atlas = new Image(31 * itemCount, 15, Image.TYPE_INT_ARGB);
    var graphics = atlas.createGraphics();
    try { graphics.drawImage(stock, 0, 0, null); } finally { graphics.dispose(); }
    for (var y = 0; y < 15; y++) for (var x = 0; x < 31; x++) {
        atlas.setRGB(31 * shieldId + x, y, shield.getRGB(x, y));
    }
    return writeImage(atlas);
}
function cellBackgrounds(bytes, cells, width) {
    var source = readImage(bytes, 31 * cells, 15);
    var image = new Image(width * cells, 15, Image.TYPE_INT_ARGB);
    // Extend only the central column so the curved ends remain unchanged.
    for (var c = 0; c < cells; c++) for (var x = 0; x < width; x++) {
        var from = x < 15 ? x : x < width - 15 ? 15 : x - (width - 31);
        for (var y = 0; y < 15; y++) image.setRGB(c * width + x, y, source.getRGB(c * 31 + from, y));
    }
    return writeImage(image);
}
function fog(bytes, assets) {
    // An intentional replacement of the stock map takes precedence over the mod's default.
    var original = '4d71203120d31f3920988cd86adf8b8d63115e42f666d9abb926439835982989';
    var hash = Java.from(Digest.getInstance('SHA-256').digest(bytes)).map(function(b) {
        return ('0' + (b & 255).toString(16)).slice(-2);
    }).join('');
    if (hash !== original) return bytes;
    return swap(Files.readAllBytes(assets.resolve('fog-512.png')));
}

function enhance(inputPath, outputPath, config, assets, edits) {
    if (inputPath.equals(outputPath) || (Files.exists(outputPath) && Files.isSameFile(inputPath, outputPath))) {
        throw 'Choose a different output JAR';
    }
    validateContent(config, String(inputPath));
    var width = config.interface.itemCellWidth;
    var changes = {
        'data/interface/fog.png': function(b) { return fog(b, assets); },
        'data/interface/item_types.png': function(b) { return cellBackgrounds(b, 5, width); },
        'data/interface/item_types_sel.png': function(b) { return cellBackgrounds(b, 1, width); },
        'data/interface/items.png': function(b) { return itemAtlas(b, assets); },
        'data/txt/items.bin': function(b) { return items(b, config, edits.recipes); },
        'data/lang/ru/ru.lang': function(b) { return language(b, edits.strings); }
    };
    var zip = new Zip(inputPath.toFile()), result = new BytesOut();
    try {
        if (zip.size() !== 634) throw 'Expected a resource-only archive with 634 entries';
        var output = new ZipOut(result);
        try {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement(), path = String(entry.getName());
                if (path.indexOf('data/') !== 0) throw 'Unexpected file outside data/: ' + path;
                var bytes = readEntry(zip, entry);
                if (changes[path]) {
                    bytes = changes[path](bytes);
                    delete changes[path];
                }
                var target = new Entry(path);
                target.setTime(946684800000);
                output.putNextEntry(target);
                output.write(bytes);
                output.closeEntry();
            }
        } finally { output.close(); }
        if (Object.keys(changes).length) throw 'Missing entries: ' + Object.keys(changes).join(', ');
    } finally { zip.close(); }
    Files.createDirectories(outputPath.getParent());
    Files.write(outputPath, result.toByteArray());
    print('Enhanced 634 data files, ' + itemCount + ' item icons, ' + width + ' x 15 cells');
}

// Content-derived Java constants keep the build configurable without rewriting class files.
function writeModConfig(path, config) {
    var bp = config.blueprint, seller = bp.seller, shield = config.particleShield;
    var lines = [
        'package GoF2;', '',
        'public final class ModConfig {',
        '   private ModConfig() {}'
    ];
    function constant(name, value) {
        var type = typeof value === 'string' ? 'String' : 'int';
        lines.push('   public static final ' + type + ' ' + name + ' = ' + JSON.stringify(value) + ';');
    }
    constant('ITEM_COUNT', itemCount);
    constant('SHIP_COUNT', fixedCounts.ships);
    constant('SYSTEM_COUNT', fixedCounts.systems);
    constant('STATION_COUNT', fixedCounts.stations);
    constant('AGENT_COUNT', fixedCounts.agents);
    constant('SHIELD_ID', shieldId);
    constant('SHIELD_NAME', shield.name);
    constant('SHIELD_DESCRIPTION', shield.description);
    constant('SHIELD_PLAN_PRICE', bp.price);
    constant('SELLER_NAME', seller.name);
    constant('SELLER_OFFER', seller.offer);
    constant('SELLER_RACE', seller.race);
    constant('SELLER_STATION', seller.stationId);
    constant('SELLER_SYSTEM', seller.systemId);
    constant('STOCK_STATION', config.shipStock.stationId);
    constant('STOCK_SHIP', config.shipStock.shipId);
    constant('CELL_WIDTH', config.interface.itemCellWidth);
    constant('HANDYMAN_GOLD', config.medals.handymanGold);
    constant('ENGINEER_GOLD', config.medals.engineerGold);
    lines.push('   public static int blueprintPrice(int productId, int fallback) {',
               '      switch (productId) {');
    Object.keys(bp.stockPrices || {}).sort(function(a, b) { return Number(a) - Number(b); }).forEach(function(id) {
        lines.push('         case ' + id + ': return ' + bp.stockPrices[id] + ';');
    });
    lines.push('         case SHIELD_ID: return SHIELD_PLAN_PRICE;',
               '         default: return fallback;', '      }', '   }', '}', '');
    Files.write(path, new java.lang.String(lines.join('\n')).getBytes('UTF-8'));
}

if (arguments.length !== 5 || typeof validateContent !== 'function') {
    throw 'Usage: jjs tools/content.js tools/EnhancedData.js -- data.jar enhanced.jar content.json assets ModConfig.java';
}
var config = readContent(arguments[2]);
var edits = readContent(String(Paths.get(__DIR__, 'EnhancedData.json')));
enhance(Paths.get(arguments[0]).toAbsolutePath().normalize(), Paths.get(arguments[1]).toAbsolutePath().normalize(),
        config, Paths.get(arguments[3]), edits);
writeModConfig(Paths.get(arguments[4]), config);
