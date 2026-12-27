// Stable V3 slots. Names are editable and are never used as references.
var World = (function() {
    var Files = Java.type('java.nio.file.Files'), Paths = Java.type('java.nio.file.Paths');
    function read(path) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    var keys = read(Paths.get(__DIR__, 'world-keys.json'));
    var counts = read(Paths.get(__DIR__, 'catalog.json'));
    Object.keys(keys).forEach(function(kind) {
        var list = keys[kind];
        if (counts[kind] && list.length !== counts[kind]) throw 'Unexpected slot count for ' + kind;
        list.forEach(function(key, i) {
            if (!/^[a-z][a-z0-9-]*$/.test(key) || list.indexOf(key) !== i) throw 'Bad ' + kind + ' key: ' + key;
        });
    });

    var kinds = ['ships', 'stations', 'systems'];
    var extra = {ships:[], stations:[], systems:[]};
    var root = Paths.get(__DIR__, '../data/world');
    function definition(kind, key) {
        var row = read(root.resolve(kind).resolve(key + '.json'));
        if (row.key !== undefined) throw 'Key is the filename: ' + key;
        row.key = key;
        return row;
    }
    function base(kind) {
        return keys[kind].slice(0, counts[kind]).map(function(key) { return definition(kind, key); });
    }
    function configure(dir) {
        root = Paths.get(String(dir));
        var additions = read(root.resolve('ids.json'));
        Object.keys(additions).forEach(function(kind) {
            if (kinds.indexOf(kind) < 0) throw 'Unknown world catalog: ' + kind;
        });
        kinds.forEach(function(kind) {
            if (!Array.isArray(additions[kind])) throw 'Expected an array: ' + kind;
            extra[kind] = additions[kind].map(function(key) {
                if (typeof key !== 'string' || !/^[a-z][a-z0-9-]*$/.test(key) || keys[kind].indexOf(key) >= 0)
                    throw 'Invalid or duplicate ' + kind + ' key: ' + key;
                keys[kind].push(key);
                return definition(kind, key);
            });
        });
        // Price history stores signed bytes, station references use signed shorts.
        if (keys.systems.length > 128 || keys.stations.length > 32768) throw 'World exceeds RMS limits';
    }

    function id(kind, key) {
        var list = keys[kind];
        // Numeric references remain valid for older custom inputs.
        var index = typeof key === 'number' ? key : list.indexOf(key);
        if (index < 0 || index >= list.length || index !== Math.floor(index)) throw 'Unknown ' + kind + ' reference: ' + key;
        return index;
    }

    function ordered(kind, rows) {
        var result = [];
        rows.forEach(function(row) {
            if (typeof row.key !== 'string') throw 'Expected a ' + kind + ' key';
            var slot = id(kind, row.key);
            if (result[slot]) throw 'Duplicate ' + kind + ' key: ' + row.key;
            result[slot] = row;
        });
        if (rows.length !== keys[kind].length) throw 'Incomplete ' + kind + ' table';
        return result;
    }

    function resolve(tables, items) {
        // Raw V3 exports already contain the binary fields.
        if (tables.ships[0].key === undefined) return;
        ['ships', 'stations', 'systems'].forEach(function(kind) {
            tables[kind] = ordered(kind, tables[kind].concat(extra[kind]));
        });
        tables.ships.forEach(function(row, i) {
            if (typeof row.name !== 'string' || !row.name.length) throw 'Missing ship name: ' + row.key;
            row.id = i;
            if (i < counts.ships) tables.ru[counts.firstShipName + i] = row.name;
        });
        tables.stations.forEach(function(row, i) { row.id = i; });
        var owners = [];
        tables.systems.forEach(function(system, i) {
            if (!system.stations.length || system.stations.length > 10) throw 'Expected 1 to 10 orbits: ' + system.key;
            system.stationIds = system.stations.map(function(key) {
                var slot = id('stations', key);
                if (owners[slot] !== undefined) throw 'Station assigned twice: ' + key;
                owners[slot] = i;
                return slot;
            });
            system.jumpgateStationId = system.jumpgate === null ? -1 : id('stations', system.jumpgate);
            if (system.jumpgateStationId >= 0 && system.stationIds.indexOf(system.jumpgateStationId) < 0)
                throw 'Jumpgate outside ' + system.key;
            system.connectedSystemIds = system.connections.map(function(key) { return id('systems', key); });
        });
        tables.stations.forEach(function(row, i) {
            if (owners[i] === undefined) throw 'Unassigned station: ' + row.key;
            row.systemId = owners[i];
        });
        tables.agents.forEach(function(row) {
            row.stationId = id('stations', row.station);
            // Agent 1 has a different system from its station in the original V3 data.
            row.systemId = id('systems', row.system);
            row.coordinatesSystemId = row.coordinatesSystem === null ? -1 : id('systems', row.coordinatesSystem);
            row.blueprintItemId = row.blueprint === null ? -1 : items.indexOf(row.blueprint);
            if (row.blueprintItemId < 0 && row.blueprint !== null) throw 'Unknown blueprint: ' + row.blueprint;
        });
        tables.shipparts.forEach(function(row) { row.modelGroupId = id('ships', row.ship) + 1; });
        tables.stationparts.forEach(function(row) {
            if (row.station !== undefined) row.modelGroupId = id('stations', row.station) + 1;
        });
    }
    return {keys:keys, id:id, resolve:resolve, configure:configure, extra:extra, base:base};
})();
