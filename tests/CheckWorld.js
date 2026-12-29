// JDK 8 from the repository root: jjs tools/World.js tests/CheckWorld.js
load('tools/ItemCatalog.js');
(function() {
    var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
    function read(file) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(Paths.get(file)), 'UTF-8')));
    }
    function check(ok, label) { if (!ok) throw 'World: ' + label; }
    var keys = World.keys;
    var stable = keys.ships.concat(keys.systems, keys.stations, keys.stages.slice(0, 46));
    var digest = java.security.MessageDigest.getInstance('SHA-256').digest(new java.lang.String(stable.join('\n')).getBytes('UTF-8'));
    check(String(new java.math.BigInteger(1, digest).toString(16)) ===
        'f2495b3def6819a4f0bfedd64030e0cf942cbf0a44570bb44cc6a656da5e1f93', 'released slot order');
    ['ships','systems','stations','stages'].forEach(function(kind) {
        var changed = keys[kind].slice();
        changed[0] = 'replacement';
        try { World.checkSlots(kind, changed, true); } catch (e) {
            if (String(e).indexOf(kind + ' slot 0: expected ' + keys[kind][0] + ', got replacement') >= 0) return;
            throw e;
        }
        throw 'Accepted replacement ' + kind;
    });
    // Model a later release without editing the project's own snapshot or catalogs.
    var dir = Files.createTempDirectory('gof2-slots-');
    dir.toFile().deleteOnExit();
    function fixture(name) {
        var path = dir.resolve(name);
        path.toFile().deleteOnExit();
        return path;
    }
    function write(name, data) {
        Files.write(fixture(name), new java.lang.String(JSON.stringify(data)).getBytes('UTF-8'));
    }
    ['World.js','catalog.json','world-keys.json'].forEach(function(name) {
        Files.copy(Paths.get('tools', name), fixture(name));
    });
    var released = read('tools/released-ids.json'), offset = keys.systems.length;
    released.ships = keys.ships;
    released.stations = keys.stations;
    released.systems = keys.systems.concat('outpost-a', 'outpost-b');
    write('released-ids.json', released);
    write('ids.json', {ships:[], stations:[], systems:['outpost-b','outpost-a']});
    var future = loadWithNewGlobal({name:'future-world', script:'load(arguments[0]); World;'},
                                   String(dir.resolve('World.js')));
    var changedSlot = 'systems slot ' + offset + ': expected outpost-a, got outpost-b';
    var rejected = false;
    try { future.configure(String(dir)); } catch (e) {
        if (String(e).indexOf(changedSlot) < 0) throw e;
        rejected = true;
    }
    check(rejected, 'accepted reordered released systems');
    Files.createDirectory(fixture('systems'));
    var additions = ['outpost-a', 'outpost-b', 'new-system'];
    additions.forEach(function(key) { write('systems/' + key + '.json', {name:'Renamed'}); });
    write('ids.json', {ships:[], stations:[], systems:additions});
    future.configure(String(dir));
    check(future.id('systems', 'new-system') === offset + 2, 'new slot after published systems');
    print('PASS: released world and story slots, including appended systems');
    var source = {ru:read('tables/stock/lang/ru/ru.json')};
    ['ships','systems','stations','agents','shipparts','stationparts'].forEach(function(kind) {
        source[kind] = keys[kind] ? World.base(kind) : read('tables/stock/txt/' + kind + '.json');
    });
    var records = ItemCatalog.load('data/items');
    var stock = ItemCatalog.compile(records, false, 1);
    function resolve(change) {
        var tables = JSON.parse(JSON.stringify(source));
        tables.items = stock;
        if (change) change(tables);
        World.resolve(tables);
        return tables;
    }
    function reject(change, reason) {
        try { resolve(change); } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Accepted invalid world: ' + reason;
    }
    var tables = resolve();
    check(tables.stations[14].systemId === 21 && tables.stations[41].systemId === 8, 'station ownership');
    check(tables.agents[1].systemId === 2 && tables.stations[tables.agents[1].stationId].systemId === 1,
          'original Tulant Kheont system');
    check(tables.systems[15].jumpgateStationId === -1 && tables.systems[6].jumpgateStationId === 10, 'jumpgates');
    check(JSON.stringify(tables) === JSON.stringify(resolve(function(t) {
        t.ships.reverse(); t.stations.reverse(); t.systems.reverse();
    })), 'file order must not assign IDs');
    var renamed = resolve(function(t) {
        t.ships.filter(function(s) { return s.key === 'phantom'; })[0].name = 'Test';
    });
    check(renamed.ru[542] === 'Test' && renamed.ships[10].id === 10, 'ship name independent of slot');
    reject(function(t) { t.ships[0].key = t.ships[1].key; }, 'Duplicate ships');
    reject(function(t) { t.ships.shift(); }, 'ships slot 0: expected betty, got <missing>');
    reject(function(t) { t.stations[0].key = 'new'; }, 'stations slot 0: expected ' + keys.stations[0] + ', got new');
    reject(function(t) { t.systems[0].stations.pop(); }, 'Unassigned station');
    reject(function(t) { t.systems[0].stations.push(t.systems[1].stations[0]); }, 'Station assigned twice');
    reject(function(t) { t.systems[0].jumpgate = t.systems[1].stations[0]; }, 'Jumpgate outside');
    reject(function(t) { t.systems[0].connections.push('missing'); }, 'Unknown systems');
    check(tables.agents[0].blueprintItemId === 11 && tables.agents[12].blueprintItemId === -1,
          'stock blueprint and coordinate seller');
    reject(function(t) { t.agents[0].blueprint = 'gold'; }, 'Agent 0: no recipe for gold');
    reject(function(t) { t.agents[0].blueprint = 'missing'; }, 'Agent 0: unknown blueprint product missing');
    reject(function(t) { t.agents[1].blueprint = 'particle-shield'; }, 'Agent 1: unknown blueprint product particle-shield');
    var enhanced = resolve(function(t) {
        t.items = ItemCatalog.compile(records, true, 1);
        t.agents[1].blueprint = 'particle-shield';
    });
    check(enhanced.agents[1].blueprintItemId === 176, 'Enhanced-only blueprint');
    reject(function(t) { t.systems[0].stations = []; }, '1 to 10 orbits');
    reject(function(t) { t.ships[0].model = 'absent'; }, 'Unknown ships');
    reject(function(t) { t.ships[0].previewDistance = -1; }, 'previewDistance');
    reject(function(t) { t.ships.forEach(function(s) { s.randomShop = false; }); }, 'Too few ships');
    check(World.modelSlots('ships', [{model:'phantom'}])[0] === 10, 'reused ship model');
    reject(function(t) { t.systems[1].race = 'unknown'; }, 'Unknown race');
    reject(function(t) { t.systems[1].connections.push(t.systems[1].key); }, 'Invalid connection');
    reject(function(t) { t.stations[0].model = t.systems[3].stations[0]; }, 'Missing station model');
    reject(function(t) { t.stations[0].planetTexture = 20; }, 'planetTexture');
    check(tables.systems[0].race === 2 && tables.systems[0].flag2 === 0 &&
          tables.systems[0].field5 === 55 && tables.stations[0].field4 === 0, 'V3 fields');
    // Simulate appended keys without shipping extra definitions.
    var firstItem = source.ru[569];
    ['ships','systems','stations'].forEach(function(kind) {
        var row = JSON.parse(JSON.stringify(source[kind][0]));
        row.key = 'temporary-' + kind;
        if (kind === 'systems') {
            row.stations = ['temporary-stations'];
            row.jumpgate = 'temporary-stations';
            row.connections = [keys.systems[0]];
        }
        keys[kind].push(row.key);
        World.extra[kind].push(row);
    });
    var expanded = resolve();
    check(expanded.ships[37].id === 37 && expanded.ru[569] === firstItem, 'ship text boundary');
    check(expanded.stations[100].systemId === 22 && expanded.systems[22].jumpgateStationId === 100,
          'appended world references');
    check(expanded.systems[0].connectedSystemIds.indexOf(22) >= 0, 'return route');
    print('PASS: stable world slots, shuffled rows, original links and invalid references');
})();
