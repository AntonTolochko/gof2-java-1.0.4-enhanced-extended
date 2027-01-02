// Stable V3 slots. Names are editable and are never used as references.
var World = (function() {
    var Files = Java.type('java.nio.file.Files'), Paths = Java.type('java.nio.file.Paths');
    function read(path) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    var counts = read(Paths.get(__DIR__, 'catalog.json'));
    // A single, immutable layout is shared with the Stock tables and numeric saves.
    // Hash the normalized keys so a formatting change cannot break a build.
    var legacy = read(Paths.get(__DIR__, 'legacy-slots.json'));
    var layout = Object.keys(legacy).sort().map(function(kind) {
        return kind + ':' + legacy[kind].join(',');
    }).join('\n');
    var digest = java.security.MessageDigest.getInstance('SHA-256')
        .digest(new java.lang.String(layout).getBytes('UTF-8'));
    if (String(new java.math.BigInteger(1, digest).toString(16)) !==
        '2d927552d199f5e8701347b4920a88d241c9226316d24ca659808028f2d272f6') throw 'Legacy V3 slots changed. Add new definitions in data instead.';

    var kinds = ['ships', 'stations', 'systems'];
    var keys = {stages:legacy.stages};
    kinds.forEach(function(kind) { keys[kind] = legacy[kind]; });

    // Filesystem order and the UI order have no say in runtime IDs.
    function catalogKeys(kind, names, stockOnly) {
        var prefix = legacy[kind].slice(0, stockOnly ? counts[kind] : legacy[kind].length);
        var found = Object.create(null);
        names.forEach(function(name) {
            if (found[name]) throw 'Duplicate ' + kind + ' key: ' + name;
            found[name] = true;
        });
        prefix.forEach(function(key, slot) {
            if (!found[key]) throw kind + ' slot ' + slot + ': expected ' + key + ', got <missing>';
            delete found[key];
        });
        return stockOnly ? prefix : prefix.concat(Object.keys(found).sort());
    }

    var extra = {ships:[], stations:[], systems:[]};
    var root = Paths.get(__DIR__, '../data/world');
    function definition(kind, key) {
        var path = root.resolve(kind).resolve(key + '.json');
        if (!Files.isRegularFile(path)) throw kind + ' slot ' + keys[kind].indexOf(key) +
            ': expected ' + key + ', got <missing> (' + path + ')';
        var row = read(path);
        if (row.key !== undefined || row.id !== undefined) throw 'Use the filename as the key: ' + key;
        row.key = key;
        return row;
    }
    function base(kind) {
        return keys[kind].slice(0, counts[kind]).map(function(key) { return definition(kind, key); });
    }
    function configure(dir) {
        root = Paths.get(String(dir));
        kinds.forEach(function(kind) {
            var files = Files.list(root.resolve(kind)), names = [];
            try {
                var it = files.iterator();
                while (it.hasNext()) {
                    var path = it.next(), name = String(path.getFileName());
                    if (!/\.json$/i.test(name)) continue;
                    if (!/^[a-z][a-z0-9-]*\.json$/.test(name) || !Files.isRegularFile(path))
                        throw 'Invalid ' + kind + ' definition: ' + path;
                    names.push(name.slice(0, -5));
                }
            } finally { files.close(); }
            keys[kind] = catalogKeys(kind, names, false);
            extra[kind] = keys[kind].slice(counts[kind]).map(function(key) { return definition(kind, key); });
        });
        // Runtime price history uses signed bytes. V3 station references use signed shorts.
        if (keys.systems.length > 128 || keys.stations.length > 32768) throw 'World exceeds runtime catalog limits';
    }

    function id(kind, key) {
        var list = keys[kind];
        var index = list.indexOf(key);
        if (index < 0) throw 'Unknown ' + kind + ' reference: ' + key;
        return index;
    }

    function ordered(kind, rows) {
        var result = [], unknown = [];
        rows.forEach(function(row) {
            var slot = keys[kind].indexOf(row.key);
            if (slot < 0) {
                unknown.push(row.key);
                return;
            }
            if (result[slot]) throw 'Duplicate ' + kind + ' key: ' + row.key;
            result[slot] = row;
        });
        keys[kind].forEach(function(key, slot) {
            if (!result[slot]) throw kind + ' slot ' + slot + ': expected ' + key +
                ', got ' + (unknown.length ? unknown.join(', ') : '<missing>');
        });
        if (unknown.length) throw 'Unknown ' + kind + ' keys: ' + unknown.join(', ');
        return result;
    }

    // Only custom assemblies consume a physical V3 group. Aliases cost no groups.
    function modelSlots(kind, rows, groups) {
        var ships = kind === 'ships', first = ships ? counts.ships : counts.stations + 2;
        var next = first;
        return rows.map(function(row) {
            var model = row.model;
            if (typeof model === 'string') {
                if (!ships && model === 'vossk') return counts.stations;
                var slot = id(kind, model);
                if (slot >= counts[kind]) throw 'Expected a base model: ' + model;
                return slot;
            }
            if (!model || !Array.isArray(model.parts) || (ships && !model.parts.length) || model.parts.length > 127)
                throw 'Invalid model parts: ' + row.key;
            if (++next > 127) throw 'Out of V3 model groups: ' + kind;
            if (groups) {
                model.modelGroupId = next;
                groups.push(model);
            }
            return next - 1;
        });
    }

    function integer(n, low, high, field) {
        if (typeof n !== 'number' || Math.floor(n) !== n || n < low || n > high)
            throw 'Invalid ' + field + ': ' + n;
    }

    function validateShips(rows) {
        var npc = 0, shop = 0;
        rows.forEach(function(row) {
            integer(row.previewDistance, 1, 32767, 'previewDistance');
            integer(row.hangarOffset, -32768, 32767, 'hangarOffset');
            integer(row.primarySlots, 0, 4, 'primarySlots');
            integer(row.secondarySlots, 0, 4, 'secondarySlots');
            integer(row.turretSlots, 0, 1, 'turretSlots');
            integer(row.equipmentSlots, 0, 15, 'equipmentSlots');
            if (row.guaranteedStation !== undefined) id('stations', row.guaranteedStation);
            if (typeof row.randomNpc !== 'boolean' || typeof row.randomShop !== 'boolean')
                throw 'Expected randomNpc and randomShop flags: ' + row.key;
            if (row.randomNpc) npc++;
            if (row.randomShop) shop++;
        });
        // V3 draws up to five different ships per store.
        if (!npc || shop < 5) throw 'Too few ships for random selection';
    }

    function systemFields(row) {
        integer(row.safety, 0, 3, 'safety');
        integer(row.starTexture, 0, 9, 'starTexture');
        if (typeof row.visibleByDefault !== 'boolean') throw 'Expected visibleByDefault: ' + row.key;
        if (!Array.isArray(row.position) || row.position.length !== 3 ||
            !Array.isArray(row.starRGB) || row.starRGB.length !== 3) throw 'Expected XYZ and RGB: ' + row.key;
        row.position.forEach(function(n) { integer(n, 0, 100, 'position'); });
        row.starRGB.forEach(function(n) { integer(n, 0, 255, 'starRGB'); });
        row.race = ['terran','vossk','nivelian','midorian'].indexOf(row.race);
        if (row.race < 0) throw 'Unknown race: ' + row.key;
        row.field1 = row.safety;
        row.flag2 = row.visibleByDefault ? 1 : 0;
        row.field4 = row.position[0];
        row.field5 = row.position[1];
        row.field6 = row.position[2];
        row.field8 = row.starTexture;
        row.coordinates = row.starRGB;
        row.field12 = [0,1,2]; // Unused V3 trailer.
    }

    function resolve(tables, enhancedWorld) {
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
        validateShips(tables.ships);
        tables.stations.forEach(function(row, i) {
            row.id = i;
            integer(row.techLevel, 1, 10, 'techLevel');
            integer(row.planetTexture, 0, 19, 'planetTexture');
            row.field4 = row.planetTexture;
            // Attach a new orbit without putting an Enhanced-only key in a stock definition.
            if (i >= counts.stations && row.system !== undefined)
                tables.systems[id('systems', row.system)].stations.push(row.key);
        });
        var owners = [];
        tables.systems.forEach(function(system, i) {
            systemFields(system);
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
            system.connectedSystemIds = system.connections.map(function(key, j) {
                var target = id('systems', key);
                if (target === i || system.connections.indexOf(key) !== j) throw 'Invalid connection: ' + key;
                return target;
            });
        });
        tables.systems.forEach(function(system, i) {
            system.connectedSystemIds.forEach(function(j) {
                var other = tables.systems[j];
                if (system.jumpgateStationId < 0 || other.jumpgateStationId < 0)
                    throw 'Missing jumpgate: ' + system.key + ' / ' + other.key;
                if (other.connectedSystemIds.indexOf(i) < 0) {
                    if (i < counts.systems && j < counts.systems) throw 'Missing return route: ' + other.key;
                    other.connectedSystemIds.push(i);
                }
            });
        });
        tables.stations.forEach(function(row, i) {
            if (owners[i] === undefined) throw 'Unassigned station: ' + row.key;
            row.systemId = owners[i];
        });
        var itemKeys = tables.items.map(function(item) { return item.key; });
        tables.agents.forEach(function(row) {
            row.stationId = id('stations', row.station);
            // Validate the V3 key in both builds. Only Stock keeps Taygete's old Behen mismatch.
            var stockSystem = id('systems', row.system);
            row.systemId = enhancedWorld ? owners[row.stationId] : stockSystem;
            row.coordinatesSystemId = row.coordinatesSystem === null ? -1 : id('systems', row.coordinatesSystem);
            row.blueprintItemId = -1;
            if (row.blueprint !== null) {
                var product = itemKeys.indexOf(row.blueprint);
                if (product < 0) throw 'Agent ' + row.id + ': unknown blueprint product ' + row.blueprint;
                if (!tables.items[product].ingredientIds.length) throw 'Agent ' + row.id + ': no recipe for ' + row.blueprint;
                row.blueprintItemId = product;
            }
        });
        tables.shipparts.forEach(function(row) { row.modelGroupId = id('ships', row.ship) + 1; });
        modelSlots('ships', tables.ships, tables.shipparts);
        tables.stationparts.forEach(function(row) {
            if (row.station !== undefined) row.modelGroupId = id('stations', row.station) + 1;
        });
        var stationModels = modelSlots('stations', tables.stations, tables.stationparts);
        var available = {};
        tables.stationparts.forEach(function(row) { available[row.modelGroupId] = true; });
        stationModels.forEach(function(slot, i) {
            if (!available[slot + 1]) throw 'Missing station model: ' + tables.stations[i].model;
        });
    }
    return {keys:keys, catalogKeys:catalogKeys, id:id, resolve:resolve, configure:configure, extra:extra, base:base, modelSlots:modelSlots};
})();
