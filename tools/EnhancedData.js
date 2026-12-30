// Java 8 Nashorn: jjs tools/content.js tools/EnhancedData.js -- data.jar enhanced.jar content.json assets ModConfig.java items.json icons world models shipIcons missions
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

function iconPath(row) {
    return 'data/items/' + row.icon;
}

function packIcon(output, root, name, path, width) {
    var file = root.resolve(name);
    if (!/^(?:[a-z0-9-]+\/)?[a-z0-9-]+\.png$/.test(name) ||
        !file.toRealPath().endsWith(Paths.get(name))) throw 'Invalid icon path or case: ' + name;
    var bytes = Files.readAllBytes(file);
    var image = ImageIO.read(new BytesIn(bytes));
    if (!image || bytes[0] !== -119 || bytes[1] !== 80 || bytes[2] !== 78 || bytes[3] !== 71 ||
        image.getWidth() !== width || image.getHeight() !== 15) throw 'Expected ' + width + ' x 15 PNG: ' + file;
    var entry = new Entry(path);
    entry.setTime(946684800000);
    output.putNextEntry(entry);
    output.write(bytes);
    output.closeEntry();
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
        'data/lang/ru/ru.lang': function(b) { return language(b, edits.strings); }
    };
    var zip = new Zip(inputPath.toFile()), result = new BytesOut();
    try {
        if (zip.size() !== fixedCounts.sharedAssets + fixedCounts.tables || zip.getEntry('data/interface/items.png')) throw 'Expected shared resources without an atlas';
        var output = new ZipOut(result);
        try {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement(), path = String(entry.getName());
                if (path.indexOf('data/') !== 0) throw 'Unexpected file outside data/: ' + path;
                if (path === 'data/interface/ships.png') continue;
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
            catalog.forEach(function(row) { packIcon(output, iconRoot, row.icon, iconPath(row), 37); });
            ModelAssets.pack(models, output);
            World.keys.ships.forEach(function(key) {
                packIcon(output, shipIcons, key + '.png', 'data/ships/' + key + '.png', 31);
            });
        } finally { output.close(); }
        if (Object.keys(changes).length) throw 'Missing entries: ' + Object.keys(changes).join(', ');
    } finally { zip.close(); }
    Files.createDirectories(outputPath.getParent());
    Files.write(outputPath, result.toByteArray());
    print('Enhanced shared resources, ' + itemCount + ' item icons, ' + width + ' x 15 cells');
}

// The order assigns local indices. Persistent references use the keys.
function writeConstants(directory, name, keys, saveKeys, medals) {
    var used = Object.create(null);
    var lines = ['package GoF2;', '', 'public final class ' + name + ' {', '   private ' + name + '() {}'];
    keys.forEach(function(key, value) {
        var symbol = key.toUpperCase().replace(/-/g, '_');
        if (/^[0-9]/.test(symbol)) symbol = 'ITEM_' + symbol;
        if (!/^[A-Z][A-Z0-9_]*$/.test(symbol) || used[symbol]) throw 'Invalid Java constant: ' + key;
        used[symbol] = true;
        lines.push('   public static final int ' + symbol + ' = ' + value + ';');
    });
    function strings(field, values) {
        lines.push('   ' + (medals ? 'public ' : '') + 'static final String[] ' + field + ' = {' +
                   values.map(function(value) { return JSON.stringify(value); }).join(',') + '};');
    }
    if (saveKeys) strings('keys', keys);
    if (medals) {
        strings('names', medals.map(function(m) { return m.name; }));
        strings('descriptions', medals.map(function(m) { return m.description; }));
    }
    if (name === 'ItemGroup') {
        lines.push('   public static final int COUNT = ' + keys.length + ';',
                   '   public static final int WEAPON_COUNT = TURRET + 1;',
                   '   public static final int SLOT_COUNT = EQUIPMENT + 1;');
    }
    lines.push('}', '');
    Files.write(directory.resolve(name + '.java'), new java.lang.String(lines.join('\n')).getBytes('UTF-8'));
}

// Content-derived Java constants keep the build configurable without rewriting class files.
function writeModConfig(path, config) {
    var seller = config.blueprint.seller, shield = catalog[shieldId];
    var lines = [
        'package GoF2;', '',
        'public final class ModConfig {',
        '   private ModConfig() {}'
    ];
    function constant(name, value) {
        var type = typeof value === 'string' ? 'String' : 'int';
        lines.push('   public static final ' + type + ' ' + name + ' = ' + JSON.stringify(value) + ';');
    }
    constant('FIRST_SHIP_NAME', fixedCounts.firstShipName);
    constant('FIRST_ITEM_NAME', fixedCounts.firstItemName);
    constant('ITEM_COUNT', itemCount);
    var paths = catalog.map(function(row) { return JSON.stringify('/' + iconPath(row)); });
    lines.push('   private static final String[] ICONS = {' + paths.join(',') + '};',
               '   public static String itemIconPath(int id) { return ICONS[id]; }');
    var ranks = catalog.map(function(row) { return row.displayRank === undefined ? row.itemId : row.displayRank; });
    lines.push('   private static final int[] DISPLAY_ORDER = {' + ranks.join(',') + '};',
               '   public static int displayRank(int id) { return DISPLAY_ORDER[id]; }');
    constant('STOCK_ITEM_COUNT', fixedCounts.items);
    constant('STOCK_SHIP_COUNT', fixedCounts.ships);
    constant('STOCK_STATION_COUNT', fixedCounts.stations);
    constant('STOCK_SYSTEM_COUNT', fixedCounts.systems);
    constant('SHIP_COUNT', World.keys.ships.length);
    constant('SYSTEM_COUNT', World.keys.systems.length);
    constant('STATION_COUNT', World.keys.stations.length);
    constant('AGENT_COUNT', fixedCounts.agents);
    var groups = readContent(String(Paths.get(__DIR__, 'item-fields.json'))).groups;
    var types = [];
    groups.forEach(function(group) { types = types.concat(group.types); });
    var directory = path.toAbsolutePath().getParent();
    writeConstants(directory, 'ShipIds', World.keys.ships, true);
    writeConstants(directory, 'StationIds', World.keys.stations, true);
    writeConstants(directory, 'SystemIds', World.keys.systems, true);
    writeConstants(directory, 'StoryStage', storyKeys, true);
    var medals = readContent(String(Paths.get(__DIR__, '../data/medals.json')));
    // Every entry needs a rule in Achievements. Display order is independent.
    var rules = ['veteran', 'void-terror', 'engineer', 'geologist', 'explorer'];
    var medalKeys = medals.map(function(m) {
        var rule = rules.indexOf(m.key);
        if (rule < 0) throw 'Unknown or duplicate medal: ' + m.key;
        rules.splice(rule, 1);
        assertText(m.name, 32, m.key + '.name');
        assertText(m.description, 250, m.key + '.description');
        return m.key;
    });
    if (rules.length) throw 'Missing medals: ' + rules.join(', ');
    writeConstants(directory, 'MedalIds', medalKeys, true, medals);
    writeConstants(directory, 'ItemIds', catalog.map(function(row) { return row.key; }), true);
    writeConstants(directory, 'ItemType', types);
    writeConstants(directory, 'ItemGroup', groups.map(function(group) { return group.name; }));
    // Match BluePrint.forItems in this build.
    catalog.filter(function(row) { return row.ingredientIds.length > 0; }).forEach(function(row, slot) {
        constant('PLAN_' + row.key.toUpperCase().replace(/-/g, '_'), slot);
    });
    constant('SHIELD_PLAN_PRICE', shield.blueprintPrice);
    constant('SELLER_NAME', seller.name);
    constant('SELLER_OFFER', seller.offer);
    constant('SELLER_RACE', seller.race);
    constant('SELLER_STATION', seller.stationId);
    constant('SELLER_SYSTEM', seller.systemId);
    ModelAssets.java(models, lines);
    var ships = World.base('ships').concat(World.extra.ships);
    function array(type, name, values, expose) {
        lines.push('   ' + (expose ? 'public ' : '') + 'static final ' + type + '[] ' + name + ' = {' + values.join(',') + '};');
    }
    array('short', 'PREVIEW_DISTANCE', ships.map(function(s) { return s.previewDistance; }));
    array('short', 'HANGAR_OFFSET', ships.map(function(s) { return s.hangarOffset; }));
    function ids(type) {
        return catalog.filter(function(row) { return row.type === type; }).map(function(row) { return row.itemId; });
    }
    function lookup(type, name, field) {
        array(type, name, catalog.map(function(row) {
            return row[field] === undefined ? -1 : row[field];
        }));
    }
    var ores = ids('ore');
    array('int', 'ORE_IDS', ores, true);
    array('int', 'CORE_IDS', ids('ore-core'), true);
    array('int', 'DRINK_IDS', ids('drink'), true);
    array('int', 'REFINABLE_ORES', ores.filter(function(id) { return catalog[id].key !== 'void-crystals'; }), true);
    lookup('int', 'ORE_CORE', 'coreId');
    lookup('byte', 'ASTEROID_FRAME', 'asteroidFrame');
    lookup('short', 'PROJECTILE_MODEL', 'projectileModel');
    lookup('byte', 'VISUAL_VARIANT', 'visualVariant');
    var itemKeys = catalog.map(function(item) { return item.key; });
    array('int', 'SYSTEM_DRINK', World.base('systems').concat(World.extra.systems).map(function(system) {
        if (system.drink === undefined || system.drink === null) return -1;
        var drink = itemKeys.indexOf(system.drink);
        if (drink < 0 || catalog[drink].type !== 'drink')
            throw 'Invalid regional drink: ' + system.drink;
        return drink;
    }));
    array('short', 'STATION_MODEL', World.modelSlots('stations', World.base('stations').concat(World.extra.stations)));
    array('short', 'SHIP_MODEL', World.modelSlots('ships', ships));
    array('boolean', 'RANDOM_NPC', ships.map(function(s) { return s.randomNpc; }));
    array('boolean', 'RANDOM_SHOP', ships.map(function(s) { return s.randomShop; }));
    array('int', 'SHIP_STATION', ships.map(function(s, i) {
        if (i === config.shipStock.shipId) return config.shipStock.stationId;
        return s.guaranteedStation === undefined ? -1 : World.id('stations', s.guaranteedStation);
    }));
    constant('CELL_WIDTH', config.interface.itemCellWidth);
    lines.push('   public static String extraShipName(int id) {', '      switch (id) {');
    World.extra.ships.forEach(function(row) {
        lines.push('         case ' + World.id('ships', row.key) + ': return ' + JSON.stringify(row.name) + ';');
    });
    lines.push('         default: return "";', '      }', '   }');
    lines.push('   private static final String[] SHIP_ICONS = {' + World.keys.ships.map(function(key) {
        return '"/data/ships/' + key + '.png"';
    }).join(',') + '};', '   public static String shipIconPath(int id) { return SHIP_ICONS[id]; }');
    // Stock text slots end just before the medal names. Never index past that boundary.
    lines.push('   public static String extraItemName(int id) {', '      switch (id) {');
    catalog.slice(fixedCounts.items).forEach(function(row) {
        lines.push('         case ' + row.itemId + ': return ' + JSON.stringify(row.name) + ';');
    });
    lines.push('         default: return "";', '      }', '   }');
    var indices = catalog.slice(0, fixedCounts.items).map(function(row) { return row.descriptionTextId; });
    lines.push('   private static final short[] DESCRIPTIONS = {' + indices.join(',') + '};',
               '   public static String description(int id, GameText text) {', '      switch (id) {');
    catalog.forEach(function(row) {
        if (row.description !== undefined) {
            lines.push('         case ' + row.itemId + ': return ' + JSON.stringify(row.description) + ';');
        }
    });
    lines.push('         default: return text.getText(DESCRIPTIONS[id]);', '      }', '   }');
    lines.push('   public static int weaponVisual(int id) {');
    catalog.forEach(function(row) {
        if (row.visualId !== undefined) lines.push('      if (id == ' + row.itemId + ') return ' + row.visualId + ';');
    });
    lines.push('      return id;', '   }');
    lines.push('   public static int blueprintPrice(int productId, int fallback) {',
               '      switch (productId) {');
    catalog.forEach(function(row) {
        if (row.blueprintPrice && row.itemId !== shieldId) {
            lines.push('         case ' + row.itemId + ': return ' + row.blueprintPrice + ';');
        }
    });
    lines.push('         case ItemIds.PARTICLE_SHIELD: return SHIELD_PLAN_PRICE;',
               '         default: return fallback;', '      }', '   }', '}', '');
    Files.write(path, new java.lang.String(lines.join('\n')).getBytes('UTF-8'));
}

if (arguments.length !== 11 || typeof validateContent !== 'function') {
    throw 'Usage: jjs tools/content.js tools/EnhancedData.js -- data.jar enhanced.jar content.json assets ModConfig.java items.json icons world models shipIcons missions';
}
World.configure(arguments[7]);
load(String(Paths.get(__DIR__, 'StoryDialogue.js')));
load(String(Paths.get(__DIR__, 'StoryEncounters.js')));
load(String(Paths.get(__DIR__, 'Story.js')));
load(String(Paths.get(__DIR__, 'ModelAssets.js')));
var models = ModelAssets.scan(Paths.get(arguments[8]));
var shipIcons = Paths.get(arguments[9]);
var iconRoot = Paths.get(arguments[6]);
var config = readContent(arguments[2]);
var catalog = readContent(arguments[5]), itemCount = catalog.length;
var edits = readContent(String(Paths.get(__DIR__, 'EnhancedData.json')));
enhance(Paths.get(arguments[0]).toAbsolutePath().normalize(), Paths.get(arguments[1]).toAbsolutePath().normalize(),
        config, Paths.get(arguments[3]), edits);
var storyKeys = Story.write(Paths.get(arguments[4]).getParent(), Paths.get(arguments[10]), catalog);
writeModConfig(Paths.get(arguments[4]), config);
