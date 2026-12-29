// JDK 8 Nashorn. Keep source-only fields out of the three V3 integer arrays.
if (typeof World === 'undefined') load(String(java.nio.file.Paths.get(__DIR__, 'World.js')));
var ItemCatalog = (function() {
    var Files = Java.type('java.nio.file.Files'), Paths = Java.type('java.nio.file.Paths');
    function read(path) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    var schema = read(Paths.get(__DIR__, 'item-fields.json'));
    var types = [], groupOf = [];
    schema.groups.forEach(function(group, index) {
        group.types.forEach(function(type) {
            if (types.indexOf(type) !== -1) throw 'Duplicate item type: ' + type;
            types.push(type);
            groupOf.push(index);
        });
    });
    var counts = read(Paths.get(__DIR__, 'catalog.json'));

    function integer(value, low, high, where) {
        if (typeof value !== 'number' || value !== Math.floor(value) || value < low || value > high) {
            throw where + ' must be an integer from ' + low + ' to ' + high;
        }
        return value;
    }
    function flag(value, where) {
        if (typeof value !== 'boolean') throw where + ' must be true or false';
        return value ? 1 : 0;
    }
    function fields(obj, allowed, where) {
        if (!obj || typeof obj !== 'object' || Array.isArray(obj)) throw where + ' must be an object';
        Object.keys(obj).forEach(function(key) {
            if (allowed.indexOf(key) < 0) throw where + ': unknown field ' + key;
        });
    }
    function variant(item, enhanced) {
        var result = {};
        Object.keys(item).forEach(function(key) { result[key] = item[key]; });
        if (item.enhanced) {
            fields(item.enhanced, ['name','description','price','stats','recipe','availability','techLevel'], item.key + '.enhanced');
            if (enhanced) Object.keys(item.enhanced).forEach(function(key) {
                var value = item.enhanced[key];
                if (['price','stats','availability'].indexOf(key) >= 0) {
                    var merged = {};
                    Object.keys(item[key]).forEach(function(k) { merged[k] = item[key][k]; });
                    Object.keys(value).forEach(function(k) { merged[k] = value[k]; });
                    value = merged;
                }
                result[key] = value;
            });
        }
        return result;
    }

    function record(item, byKey, multiplier) {
        var id = item.id, key = item.key, p = item.price, shop = item.availability, stats = item.stats;
        fields(item, ['key','icon','id','type','name','descriptionTextId','description','techLevel','price',
            'availability','stats','recipe','blueprintPrice','enhanced','visualFrom'], key);
        // M6 beams share the serialized laser slot with projectile lasers.
        var sort = types.indexOf(item.type === 'beam-laser' ? 'laser' : item.type);
        if (id < counts.items && (item.type === 'beam-laser') !==
            (['m6-a1-wulf','m6-a2-cougar','m6-a3-wolverine'].indexOf(key) >= 0))
            throw key + ': keep the original V3 beam family';
        if (sort < 0) throw key + ': unknown type ' + item.type;
        var group = groupOf[sort];
        if (typeof item.name !== 'string' || !item.name.length || item.name.length > 64) throw key + ': invalid name';
        if (id < counts.items) integer(item.descriptionTextId, 0, 1197, key + '.descriptionTextId');
        if (id >= counts.items || item.description !== undefined) {
            if (typeof item.description !== 'string' || !item.description.length || item.description.length > 250) {
                throw key + ': missing or invalid description';
            }
        }
        fields(p, ['min','max','minSystem','maxSystem'], key + '.price');
        fields(shop, ['chance','raceRestricted','guaranteedStation'], key + '.availability');
        var factor = item.type === 'ore-core' ? multiplier : 1;
        var attributes = [];
        function add(index, value) { attributes.push({id:index, value:value}); }
        add(0, id);
        add(1, group);
        add(2, sort);
        add(3, integer(item.techLevel, 1, 11, key + '.techLevel'));
        add(4, World.id('systems', p.minSystem));
        add(5, World.id('systems', p.maxSystem));
        add(6, integer(shop.chance, 0, 100, key + '.chance'));
        add(7, integer(p.min, 0, 10000000, key + '.min') * factor);
        // Original Void Crystals use reversed price anchors.
        add(8, integer(p.max, key === 'void-crystals' ? 0 : p.min, 10000000, key + '.max') * factor);
        var keys = schema.stats[sort];
        fields(stats, keys.map(function(n) { return schema.fields[n]; }), key + '.stats');
        keys.forEach(function(n) {
            var name = schema.fields[n], value = stats[name];
            if (n === 37 || (value === undefined && ((n === 10 && item.type !== 'emp-bomb') || n === 38 || n === 39))) return;
            var at = key + '.stats.' + name;
            if (n === 21 || n === 28 || n === 29) add(n, flag(value, at));
            else add(n, integer(value, /Ms$/.test(name) ? 1 : 0, 1000000, at));
        });
        add(35, flag(shop.raceRestricted, key + '.raceRestricted'));
        if (shop.guaranteedStation !== undefined) add(36, World.id('stations', shop.guaranteedStation));
        if (stats.coreYield !== undefined) add(37, integer(stats.coreYield, 1, 100, key + '.coreYield'));

        var row = {key:key, type:item.type, itemId:id, icon:item.icon, name:item.name, descriptionTextId:item.descriptionTextId,
            description:item.description, attributes:attributes, ingredientIds:[], ingredientQuantities:[]};
        if (item.recipe !== undefined) {
            if (!Array.isArray(item.recipe) || !item.recipe.length) throw key + ': expected ordered recipe slots';
            item.recipe.forEach(function(part) {
                fields(part, ['item','quantity'], key + '.recipe');
                var source = byKey[part.item];
                if (!source || source.id === id || row.ingredientIds.indexOf(source.id) >= 0) {
                    throw key + ': unknown, duplicate or recursive ingredient ' + part.item;
                }
                row.ingredientIds.push(source.id);
                row.ingredientQuantities.push(integer(part.quantity, 1, 1000000, key + '.quantity'));
            });
        }
        if (item.blueprintPrice !== undefined) {
            if (!item.recipe) throw key + ': a blueprint price requires a recipe';
            row.blueprintPrice = integer(item.blueprintPrice, 1, 10000000, key + '.blueprintPrice');
        }
        if (id > counts.items && schema.groups[group].name !== 'equipment' && schema.groups[group].name !== 'cargo') {
            var base = byKey[item.visualFrom];
            if (!base || base.id >= counts.items || base.type !== item.type) {
                throw key + ': visualFrom must name an original weapon of the same subtype';
            }
            row.visualId = base.id;
        } else if (item.visualFrom !== undefined) {
            throw key + ': visualFrom is only for additional weapons and turrets';
        }
        if (id >= counts.items && (!/^[ -~]+$/.test(item.name) || !/^[ -~]+$/.test(item.description))) {
            throw key + ': use printable ASCII for additional items';
        }
        return row;
    }

    function load(directory, enhanced) {
        var root = Paths.get(directory), records = [], registry = root.resolve('ids.json');
        // Existing custom trees may still carry the ID in each definition.
        var ids = Files.exists(registry) ? read(registry) : null;
        var index = Object.create(null);
        if (ids !== null) {
            if (!Array.isArray(ids)) throw 'ids.json must be an ordered array of item keys';
            World.checkSlots('items', ids, !enhanced);
            ids.forEach(function(key, id) {
                if (typeof key !== 'string' || !/^[a-z0-9-]+$/.test(key) || index[key] !== undefined)
                    throw 'Invalid or duplicate key in ids.json: ' + key;
                index[key] = id;
            });
        }
        var files = Files.walk(root, 2);
        try {
            var it = files.iterator();
            while (it.hasNext()) {
                var file = it.next(), relative = String(root.relativize(file)).replace(/\\/g, '/');
                if (relative === 'ids.json' || relative === 'order.json' || !/\.json$/i.test(relative)) continue;
                if (!/^[a-z0-9-]+\/[a-z0-9-]+\.json$/.test(relative)) throw 'Invalid item path ' + relative;
                var entry;
                try { entry = read(file); } catch (e) { throw relative + ': ' + e; }
                if (entry.icon !== undefined || entry.key !== undefined) throw relative + ': key and icon come from the file path';
                entry.key = relative.split('/')[1].slice(0, -5);
                entry.icon = relative.slice(0, -5) + '.png';
                if (ids) {
                    if (entry.id !== undefined) throw relative + ': IDs belong in ids.json';
                    if (index[entry.key] === undefined) throw 'Append ' + entry.key + ' to ids.json';
                    entry.id = index[entry.key];
                    delete index[entry.key];
                }
                records.push(entry);
            }
        } finally { files.close(); }
        var missing = Object.keys(index)[0];
        if (missing !== undefined) throw 'items slot ' + index[missing] +
            ': expected ' + missing + ', got <missing> (definition)';
        return records;
    }
    function compile(records, enhanced, multiplier) {
        // Older custom directories assign IDs inside the definitions.
        var keys = [];
        records.forEach(function(entry) { if (keys[entry.id] === undefined) keys[entry.id] = entry.key; });
        World.checkSlots('items', keys, !enhanced);
        var byKey = Object.create(null), ordered = [];
        records.forEach(function(entry) {
            var id = integer(entry.id, 0, records.length - 1, entry.key + '.id');
            if (!enhanced && id >= counts.items) return;
            if (ordered[id] || byKey[entry.key]) throw 'Duplicate ID or key: ' + id + ', ' + entry.key;
            ordered[id] = byKey[entry.key] = variant(entry, enhanced);
        });
        if (ordered.length < counts.items + (enhanced ? 1 : 0)) throw 'Incomplete item catalog';
        for (var i = 0; i < ordered.length; i++) if (!ordered[i]) throw 'Missing item ID ' + i;
        if (enhanced) {
            var shield = ordered[counts.items];
            if (shield.key !== 'particle-shield' || shield.type !== 'shield' || shield.blueprintPrice === undefined) {
                throw 'Keep Particle Shield and its blueprint at ID 176';
            }
        }
        // Only the original fourteen plans have fixed positions in existing saves.
        var slots = {
            'm6-a3-wolverine': 6,
            'hnookk': 6,
            '128mj-railgun': 5,
            'mass-driver-md-10': 5,
            'amour-rocket': 3,
            'intelli-jet': 4,
            'amr-extinctor': 6,
            'fluxed-matter-shield': 5,
            'tyol': 5,
            'rhoda-blackhole': enhanced ? 5 : 4,
            'khador-drive': 8,
            'gunants-drill': enhanced ? 4 : 5,
            'yin-co-shadow-ninja': enhanced ? 7 : 6,
            'particle-shield': 5
        };
        return ordered.map(function(entry) {
            var row = record(entry, byKey, multiplier);
            if (entry.id <= counts.items && row.ingredientIds.length !== (slots[entry.key] || 0)) {
                throw entry.key + ': keep the original recipe slot count for save compatibility';
            }
            return row;
        });
    }

    // Build a display permutation only. Numeric references in items.bin never use it.
    function displayOrder(rows, order) {
        var pending = Object.create(null), seen = Object.create(null), ranks = [], next = 0;
        rows.forEach(function(row) { pending[row.key] = row; });
        order.forEach(function(section) {
            var type = section.type;
            if (seen[type] || (type !== 'beam-laser' && types.indexOf(type) < 0))
                throw 'Duplicate or unknown display type: ' + type;
            seen[type] = true;
            section.items.forEach(function(key) {
                var row = pending[key];
                if (!row || row.type !== type) throw 'Duplicate, unknown or misplaced display key: ' + key;
                ranks[row.itemId] = next++;
                delete pending[key];
            });
            // New items default to the end of their type until explicitly positioned.
            rows.forEach(function(row) {
                if (row.type === type && pending[row.key]) {
                    ranks[row.itemId] = next++;
                    delete pending[row.key];
                }
            });
        });
        if (next !== rows.length) throw 'Missing display types for: ' + Object.keys(pending).join(', ');
        return ranks;
    }
    return {read:read, load:load, compile:compile, record:record, variant:variant, displayOrder:displayOrder};
})();
