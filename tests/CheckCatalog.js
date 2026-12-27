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
