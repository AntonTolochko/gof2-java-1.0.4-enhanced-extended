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
            tables[kind] = ordered(kind, tables[kind]);
        });
        tables.ships.forEach(function(row, i) {
            if (typeof row.name !== 'string' || !row.name.length) throw 'Missing ship name: ' + row.key;
            row.id = i;
            tables.ru[counts.firstShipName + i] = row.name;
        });
        tables.stations.forEach(function(row, i) { row.id = i; });
        var owners = [];
        tables.systems.forEach(function(system, i) {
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
    return {keys:keys, id:id, resolve:resolve};
})();
