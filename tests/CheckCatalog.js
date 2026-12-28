// jjs tools/ItemCatalog.js tests/CheckCatalog.js
(function() {
    var sample = {id:70, key:'ab-3-kingfisher', icon:'tractor-beams/ab-3-kingfisher.png',
        type:'tractor-beam', name:'AB-3 "Kingfisher"', descriptionTextId:356, techLevel:7,
        price:{min:52700, max:61948, minSystem:7, maxSystem:0},
        availability:{chance:20, raceRestricted:false, guaranteedStation:8},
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
    reject(function(i) { i.availability.guaranteedStation = 100; });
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
    } finally { jar.close(); }
}

if (arguments.length === 2) {
    checkItemTable(arguments[0], false);
    checkItemTable(arguments[1], true);
}

// Prove that extensions are append-only and never enter Stock. No new files or game items.
(function() {
    var entries = ItemCatalog.load('data/items');
    // Freeze the released prefix independently of filesystem enumeration and future additions.
    var keys = entries.slice().sort(function(a,b) { return a.id - b.id; }).slice(0,177).map(function(e) { return e.key; });
    var digest = java.security.MessageDigest.getInstance('SHA-256').digest(new java.lang.String(keys.join('\n')).getBytes('UTF-8'));
    if (String(new java.math.BigInteger(1, digest).toString(16)) !== '9966bb331ee6114ed0d8f76287f15c034b318a18cb8b2768851e97e4a14e0636')
        throw 'Released item keys changed order';
    var order = ItemCatalog.read(java.nio.file.Paths.get('data/items/order.json'));
    var catalog = ItemCatalog.compile(entries, true, 5);
    var original = JSON.stringify(catalog);
    function expectSlotFailure(rows, enhanced, message) {
        try { ItemCatalog.compile(rows, enhanced, 1); } catch (e) {
            if (String(e).indexOf(message) >= 0) return;
            throw e;
        }
        throw 'Accepted changed ID: ' + message;
    }
    var swapped = JSON.parse(JSON.stringify(entries));
    swapped.forEach(function(entry) { if (entry.id < 2) entry.id = 1 - entry.id; });
    [false, true].forEach(function(enhanced) {
        expectSlotFailure(swapped, enhanced, 'items slot 0: expected nirai-impulse-ex-1, got nirai-impulse-ex-2');
        expectSlotFailure(entries.filter(function(e) { return e.id !== 1; }), enhanced,
                          'items slot 1: expected nirai-impulse-ex-2, got <missing>');
    });
    var stock = entries.filter(function(e) { return e.id < 176; });
    ItemCatalog.compile(stock, false, 1);
    expectSlotFailure(stock, true, 'items slot 176: expected particle-shield, got <missing>');
    var renamed = JSON.parse(JSON.stringify(entries));
    renamed.forEach(function(e) { if (e.id === 0) e.name = 'Renamed'; });
    if (ItemCatalog.compile(renamed, true, 5)[0].name !== 'Renamed') throw 'Display name is bound to the ID';
    print('PASS: item swaps, missing keys, variant-specific IDs and editable names');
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
    function copy(id) { return JSON.parse(JSON.stringify(entries.filter(function(e) { return e.id === id; })[0])); }
    var next = entries.length;
    var fixture = copy(70);
    fixture.key = 'temporary-item';
    fixture.id = next;
    fixture.description = 'In-memory test';
    function run() { return ItemCatalog.compile(entries.concat(fixture), true, 5); }
    function invalid(reason) {
        try { run(); } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Expected failure: ' + reason;
    }
    if (run()[next].name !== fixture.name || ItemCatalog.compile(entries.concat(fixture), false, 1).length !== 176) {
        throw 'Extension leaked into stock or failed to compile';
    }
    fixture.id++;
    invalid('temporary-item.id');
    fixture.id = 70;
    invalid('Duplicate ID');
    fixture = copy(0);
    fixture.id = next;
    fixture.key = 'temporary-weapon';
    fixture.description = 'Visual check';
    fixture.visualFrom = copy(70).key;
    invalid('visualFrom');
    fixture.visualFrom = copy(0).key;
    if (run()[next].visualId !== 0) throw 'Visual ID 0 not resolved';
    fixture.type = 'beam-laser';
    invalid('visualFrom');
    fixture.visualFrom = copy(9).key;
    if (run()[next].visualId !== 9) throw 'Beam template mismatch';
    print('PASS: released IDs, append-only slots, stock isolation and weapon templates');
})();
