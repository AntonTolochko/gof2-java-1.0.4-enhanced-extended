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
            'availability','stats','recipe','blueprintPrice','enhanced','visualFrom','projectileModel',
            'visualVariant','core','asteroidFrame'], key);
        // Source types with more detail than the original V3 binary table.
        var subtype = item.type === 'beam-laser' ? 'laser' : item.type === 'drink' ? 'commodity' : item.type;
        var sort = types.indexOf(subtype);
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
        if (item.type === 'ore') {
            var core = byKey[item.core];
            if (!core || core.type !== 'ore-core') throw key + ': expected an ore-core key, got ' + item.core;
            if ((key === 'void-crystals') !== (item.core === 'void-essence'))
                throw key + ': Void Crystals must produce Void Essence';
            row.coreId = core.id;
            row.asteroidFrame = integer(item.asteroidFrame, 0, 10, key + '.asteroidFrame');
        } else if (item.core !== undefined || item.asteroidFrame !== undefined) {
            throw key + ': only ores have a core and asteroidFrame';
        }

        var weapon = schema.groups[group].name !== 'equipment' && schema.groups[group].name !== 'cargo';
        var stockWeapon = weapon && id < counts.items;
        if (stockWeapon && item.type !== 'beam-laser') {
            row.projectileModel = integer(item.projectileModel, 0, 32767, key + '.projectileModel');
        } else if (item.projectileModel !== undefined) throw key + ': unexpected projectileModel';
        if (stockWeapon && ['beam-laser','thermo','emp-bomb','nuke'].indexOf(item.type) >= 0) {
            row.visualVariant = integer(item.visualVariant, 0, 2, key + '.visualVariant');
        } else if (item.visualVariant !== undefined) throw key + ': unexpected visualVariant';
        if (weapon && !stockWeapon) {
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

    function load(directory) {
        var root = Paths.get(directory), records = [];
        var files = Files.walk(root, 2);
        try {
            var it = files.iterator();
            while (it.hasNext()) {
                var file = it.next(), relative = String(root.relativize(file)).replace(/\\/g, '/');
                if (relative === 'order.json' || !/\.json$/i.test(relative)) continue;
                if (!/^[a-z0-9-]+\/[a-z0-9-]+\.json$/.test(relative)) throw 'Invalid item path ' + relative;
                var entry;
                try { entry = read(file); } catch (e) { throw relative + ': ' + e; }
                if (entry.icon !== undefined || entry.key !== undefined || entry.id !== undefined)
                    throw relative + ': IDs are automatic. The key and icon come from the file path.';
                entry.key = relative.split('/')[1].slice(0, -5);
                entry.icon = relative.slice(0, -5) + '.png';
                records.push(entry);
            }
        } finally { files.close(); }
        return records;
    }
    function compile(records, enhanced, multiplier) {
        var source = Object.create(null), byKey = Object.create(null);
        var names = records.map(function(entry) {
            if (entry.id !== undefined) throw entry.key + ': IDs are automatic';
            source[entry.key] = entry;
            return entry.key;
        });
        var ordered = World.catalogKeys('items', names, !enhanced).map(function(key, id) {
            var item = variant(source[key], enhanced);
            item.id = id;
            byKey[key] = item;
            return item;
        });
        if (enhanced) {
            var shield = ordered[counts.items];
            if (shield.key !== 'particle-shield' || shield.type !== 'shield' || shield.blueprintPrice === undefined) {
                throw 'Keep Particle Shield and its blueprint at ID 176';
            }
        }
        // RMS and G2SV v1 store each collection as flags without item keys.
        // An earlier item entering a collection would shift every flag that follows.
        function checkLegacyFlags(type, first, last) {
            var start = byKey[first].id, end = byKey[last].id;
            for (var i = 0; i <= end; i++) {
                if ((ordered[i].type === type) !== (i >= start))
                    throw ordered[i].key + ': changing type would shift legacy ' + type + ' flags';
            }
        }
        checkLegacyFlags('drink', 'suteo-liqueur', 'nimrrod-muck');
        checkLegacyFlags('ore', 'gold', 'void-crystals');
        checkLegacyFlags('ore-core', 'pure-gold', 'void-essence');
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
        var cores = Object.create(null);
        var rows = ordered.map(function(entry) {
            var row = record(entry, byKey, multiplier);
            if (row.type === 'ore') {
                if (cores[entry.core]) throw entry.key + ': duplicate core ' + entry.core;
                cores[entry.core] = true;
            }
            if (entry.id <= counts.items && row.ingredientIds.length !== (slots[entry.key] || 0)) {
                throw entry.key + ': keep the original recipe slot count for save compatibility';
            }
            return row;
        });
        rows.forEach(function(row) {
            if (row.type === 'ore-core' && !cores[row.key]) throw row.key + ': no matching ore';
        });
        return rows;
    }

    // Build a display permutation only. Numeric references in items.bin never use it.
    function displayOrder(rows, order) {
        var pending = Object.create(null), seen = Object.create(null), ranks = [], next = 0;
        rows.forEach(function(row) { pending[row.key] = row; });
        order.forEach(function(section) {
            var type = section.type;
            if (seen[type] || (type !== 'beam-laser' && type !== 'drink' && types.indexOf(type) < 0))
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
