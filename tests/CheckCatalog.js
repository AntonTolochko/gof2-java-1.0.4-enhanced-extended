// jjs tools/ItemCatalog.js tests/CheckCatalog.js
(function() {
    var sample = {id:70, key:'ab-3-kingfisher', icon:'tractor-beams/ab-3-kingfisher.png',
        type:'tractor-beam', name:'AB-3 "Kingfisher"', descriptionTextId:356, techLevel:7,
        price:{min:52700, max:61948, minSystem:'aquila', maxSystem:'suteo'},
        availability:{chance:20, raceRestricted:false, guaranteedStation:'taygete'},
        stats:{automatic:true, scanTimeMs:2000}};
    function check(ok, label) { if (!ok) throw 'Catalog: ' + label; }
    var row = ItemCatalog.record(sample, {}, 1);
    check(row.attributes.map(function(a) { return a.id + '=' + a.value; }).join(',') ===
        '0=70,1=3,2=13,3=7,4=7,5=0,6=20,7=52700,8=61948,21=1,22=2000,35=0,36=8', 'AB-3 field order');
    function reject(edit) {
        var copy = JSON.parse(JSON.stringify(sample));
        edit(copy);
        try { ItemCatalog.record(copy, {}, 1); } catch (e) { return; }
        throw 'Invalid catalog input accepted';
    }
    reject(function(i) { i.type = 'unknown'; });
    reject(function(i) { i.stats.scanMs = 10; });
    reject(function(i) { i.stats.scanTimeMs = 0; });
    reject(function(i) { i.stats.automatic = 1; });
    reject(function(i) { i.price.min = i.price.max + 1; });
    reject(function(i) { i.availability.guaranteedStation = 8; });
    reject(function(i) { i.price.minSystem = 7; });
    reject(function(i) { i.core = 'pure-gold'; });
    reject(function(i) { i.recipe = [{item:'missing',quantity:1}]; });
    sample.enhanced = {stats:{scanTimeMs:1234}};
    check(ItemCatalog.variant(sample, true).stats.scanTimeMs === 1234 &&
          ItemCatalog.variant(sample, false).stats.scanTimeMs === 2000, 'variant isolation');
    print('PASS: named item fields, validation and variant isolation');
})();

function checkItemTable(path, enhanced) {
    var config = ItemCatalog.read(java.nio.file.Paths.get('content.json'));
    var entries = ItemCatalog.load('data/items');
    var rows = ItemCatalog.compile(entries.reverse(), enhanced, enhanced ? config.mining.corePriceMultiplier : 1);
    var jar = new java.util.jar.JarFile(String(path));
    try {
        var input = new java.io.DataInputStream(jar.getInputStream(jar.getJarEntry('data/txt/items.bin')));
        function array(values, label) {
            if (input.readInt() !== values.length) throw label + ' length mismatch';
            values.forEach(function(value, i) {
                if (input.readInt() !== value) throw label + ' mismatch at offset ' + i;
            });
        }
        rows.forEach(function(row) {
            if (!java.nio.file.Files.isRegularFile(java.nio.file.Paths.get('assets/items', row.icon))) throw 'Missing ' + row.icon;
            array(row.ingredientIds, row.name + ' ingredients');
            array(row.ingredientQuantities, row.name + ' quantities');
            var pairs = [];
            row.attributes.forEach(function(a) { pairs.push(a.id, a.value); });
            array(pairs, row.name + ' attributes');
        });
        if (input.read() !== -1) throw 'Extra data after catalog';
        print('PASS: all ' + rows.length + ' records match items.bin in ' + jar.getName());
        return rows;
    } finally { jar.close(); }
}

if (arguments.length === 2) {
    var stockRows = checkItemTable(arguments[0], false);
    var enhancedRows = checkItemTable(arguments[1], true);
    var cores = stockRows.filter(function(row) { return row.type === 'ore-core'; });
    if (cores.length !== 11) throw 'Expected 11 Stock cores';
    cores.forEach(function(core) {
        var item = enhancedRows.filter(function(row) { return row.key === core.key; })[0];
        // The first nine attributes have fixed positions, including price bounds 7 and 8.
        if (!item || item.type !== 'ore-core' || item.attributes[7].value !== 5 * core.attributes[7].value ||
            item.attributes[8].value !== 5 * core.attributes[8].value) throw core.key + ': expected fivefold core prices';
    });
    print('PASS: both Enhanced price bounds for all 11 cores are five times Stock');
}

// No input list can assign IDs. Compile the same records in different orders.
(function() {
    var entries = ItemCatalog.load('data/items');
    var catalog = ItemCatalog.compile(entries, true, 5);
    var keys = catalog.slice(0,177).map(function(e) { return e.key; });
    var digest = java.security.MessageDigest.getInstance('SHA-256').digest(new java.lang.String(keys.join('\n')).getBytes('UTF-8'));
    if (String(new java.math.BigInteger(1, digest).toString(16)) !== '9966bb331ee6114ed0d8f76287f15c034b318a18cb8b2768851e97e4a14e0636')
        throw 'Released item keys changed order';
    var order = ItemCatalog.read(java.nio.file.Paths.get('data/items/order.json'));
    var original = JSON.stringify(catalog);
    function expectSlotFailure(rows, enhanced, message) {
        try { ItemCatalog.compile(rows, enhanced, 1); } catch (e) {
            if (String(e).indexOf(message) >= 0) return;
            throw e;
        }
        throw 'Accepted changed ID: ' + message;
    }
    var shuffled = entries.slice().reverse();
    if (JSON.stringify(ItemCatalog.compile(shuffled, true, 5)) !== original) throw 'File order changed IDs';
    var manual = copy('nirai-impulse-ex-1');
    manual.id = 1;
    var missing = entries.filter(function(row) { return row.key !== 'nirai-impulse-ex-2'; });
    [false, true].forEach(function(enhanced) {
        expectSlotFailure(entries.concat(manual), enhanced, 'IDs are automatic');
        expectSlotFailure(missing, enhanced, 'items slot 1: expected nirai-impulse-ex-2, got <missing>');
        expectSlotFailure(entries.concat(copy('gold')), enhanced, 'Duplicate items key: gold');
    });
    // Numeric saves store the collection flags in the original type order.
    function retype(key, type) {
        return entries.map(function(row) {
            if (row.key !== key) return row;
            var changed = copy(key);
            changed.type = type;
            return changed;
        });
    }
    expectSlotFailure(retype('drinking-water', 'drink'), true, 'legacy drink flags');
    expectSlotFailure(retype('union-beer', 'commodity'), true, 'legacy drink flags');
    expectSlotFailure(retype('gold', 'commodity'), true, 'legacy ore flags');
    expectSlotFailure(retype('void-essence', 'commodity'), true, 'legacy ore-core flags');
    var stock = entries.filter(function(e) { return e.key !== 'particle-shield'; });
    ItemCatalog.compile(stock, false, 1);
    expectSlotFailure(stock, true, 'items slot 176: expected particle-shield, got <missing>');
    var renamed = JSON.parse(JSON.stringify(entries));
    renamed.forEach(function(e) { if (e.key === keys[0]) e.name = 'Renamed'; });
    if (ItemCatalog.compile(renamed, true, 5)[0].name !== 'Renamed') throw 'Display name is bound to the ID';
    print('PASS: automatic slots, shuffled definitions, missing/duplicate keys and editable names');
    var ranks = ItemCatalog.displayOrder(catalog, order);
    var first = order[0].items;
    var a = first[0], b = first[1];
    first[0] = b;
    first[1] = a;
    var changed = ItemCatalog.displayOrder(catalog, order);
    if (changed[0] !== ranks[1] || changed[1] !== ranks[0] || JSON.stringify(catalog) !== original)
        throw 'Display edits changed catalog data or failed to move the two items';
    first.push(b);
    var rejected = false;
    try { ItemCatalog.displayOrder(catalog, order); } catch (e) { rejected = true; }
    if (!rejected) throw 'Duplicate display key accepted';
    print('PASS: independent display order and duplicate checks');
    function copy(key) { return JSON.parse(JSON.stringify(entries.filter(function(e) { return e.key === key; })[0])); }
    function extra(key, template) {
        var item = copy(template);
        item.key = key;
        item.description = 'Extension fixture';
        return item;
    }
    function find(rows, key) { return rows.filter(function(row) { return row.key === key; })[0]; }

    var ninja = find(entries, 'yin-co-shadow-ninja');
    var basePrice = ItemCatalog.variant(ninja, false).price;
    var enhancedNinja = ItemCatalog.variant(ninja, true);
    if (enhancedNinja.price.min !== basePrice.min + 20000 || enhancedNinja.price.max !== basePrice.max + 20000)
        throw 'Shadow Ninja must add 20000 credits to both Stock price bounds';
    if (enhancedNinja.stats.durationMs !== 40000 || enhancedNinja.stats.cooldownMs !== 14500)
        throw 'Unexpected Enhanced Shadow Ninja duration or recharge time';
    print('PASS: Shadow Ninja price bounds, duration and recharge time');

    var weapon = extra('temporary-weapon', 'nirai-impulse-ex-1');
    delete weapon.projectileModel;
    weapon.visualFrom = 'ab-3-kingfisher';
    expectSlotFailure(entries.concat(weapon), true, 'visualFrom');
    weapon.visualFrom = 'nirai-impulse-ex-1';
    if (find(ItemCatalog.compile(entries.concat(weapon), true, 1), weapon.key).visualId !== 0)
        throw 'Visual ID 0 not resolved';
    weapon.type = 'beam-laser';
    expectSlotFailure(entries.concat(weapon), true, 'visualFrom');
    weapon.visualFrom = 'm6-a1-wulf';
    var ore = extra('a-ore', 'gold'), core = extra('z-core', 'pure-gold');
    var middle = extra('mid-drink', 'union-beer');
    ore.core = core.key;
    weapon.recipe = [{item:core.key, quantity:7}];
    var all = entries.concat([core, weapon, middle, ore]);
    var added = ItemCatalog.compile(all, true, 5);
    if (JSON.stringify(added) !== JSON.stringify(ItemCatalog.compile(all.reverse(), true, 5)))
        throw 'Extension slots depend on file order';
    if (ItemCatalog.compile(all, false, 1).length !== 176) throw 'Extension leaked into stock';
    var product = find(added, core.key).itemId, raw = find(added, ore.key);
    if (product <= raw.itemId + 1 || raw.coreId !== product || raw.asteroidFrame !== 0 ||
        find(added, weapon.key).ingredientIds[0] !== product || find(added, weapon.key).visualId !== 9 ||
        find(added, middle.key).type !== 'drink') throw 'Named extension references changed';
    ore.core = 'missing';
    expectSlotFailure(all, true, 'expected an ore-core key');
    ore.core = 'iron';
    expectSlotFailure(all, true, 'expected an ore-core key');
    ore.core = 'pure-gold';
    expectSlotFailure(all, true, 'duplicate core');
    ore.core = core.key;
    ore.asteroidFrame = 11;
    expectSlotFailure(all, true, 'asteroidFrame');
    expectSlotFailure(entries.concat(core), true, 'no matching ore');
    print('PASS: sorted extensions, stock isolation, non-adjacent cores, recipes and weapon visuals');
})();
