// JDK 8 Nashorn. Keep source-only fields out of the three V3 integer arrays.
var ItemCatalog = (function() {
    var Files = Java.type('java.nio.file.Files'), Paths = Java.type('java.nio.file.Paths');
    function read(path) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    var schema = read(Paths.get(__DIR__, 'item-fields.json'));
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
        var sort = schema.types.indexOf(item.type);
        if (sort < 0) throw key + ': unknown type ' + item.type;
        var group = sort < 4 ? 0 : sort < 8 ? 1 : sort === 8 ? 2 : sort < 22 ? 3 : 4;
        if (typeof item.name !== 'string' || !item.name.length || item.name.length > 64) throw key + ': invalid name';
        if (id < counts.items) integer(item.descriptionTextId, 0, 1197, key + '.descriptionTextId');
        if (id >= counts.items || item.description !== undefined) {
            if (typeof item.description !== 'string' || !item.description.length || item.description.length > 250) {
                throw key + ': missing or invalid description';
            }
        }
        fields(p, ['min','max','minSystem','maxSystem'], key + '.price');
        fields(shop, ['chance','raceRestricted','guaranteedStation'], key + '.availability');
        var factor = sort === 24 ? multiplier : 1;
        var attributes = [];
        function add(index, value) { attributes.push({id:index, value:value}); }
        add(0, id);
        add(1, group);
        add(2, sort);
        add(3, integer(item.techLevel, 1, 11, key + '.techLevel'));
        add(4, integer(p.minSystem, 0, counts.systems - 1, key + '.minSystem'));
        add(5, integer(p.maxSystem, 0, counts.systems - 1, key + '.maxSystem'));
        add(6, integer(shop.chance, 0, 100, key + '.chance'));
        add(7, integer(p.min, 0, 10000000, key + '.min') * factor);
        // Original Void Crystals use reversed price anchors.
        add(8, integer(p.max, id === 164 ? 0 : p.min, 10000000, key + '.max') * factor);
        var keys = schema.stats[sort];
        fields(stats, keys.map(function(n) { return schema.fields[n]; }), key + '.stats');
        keys.forEach(function(n) {
            var name = schema.fields[n], value = stats[name];
            if (n === 37 || (value === undefined && ((n === 10 && sort !== 6) || n === 38 || n === 39))) return;
            var at = key + '.stats.' + name;
            if (n === 21 || n === 28 || n === 29) add(n, flag(value, at));
            else add(n, integer(value, /Ms$/.test(name) ? 1 : 0, 1000000, at));
        });
        add(35, flag(shop.raceRestricted, key + '.raceRestricted'));
        if (shop.guaranteedStation !== undefined) add(36, integer(shop.guaranteedStation, 0, counts.stations - 1, key + '.guaranteedStation'));
        if (stats.coreYield !== undefined) add(37, integer(stats.coreYield, 1, 100, key + '.coreYield'));

        var row = {itemId:id, icon:item.icon, name:item.name, descriptionTextId:item.descriptionTextId,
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
        if (id > counts.items && group <= 2) {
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
        var root = Paths.get(directory), records = [], files = Files.walk(root, 2);
        try {
            var it = files.iterator();
            while (it.hasNext()) {
                var file = it.next(), relative = String(root.relativize(file)).replace(/\\/g, '/');
                if (!/\.json$/i.test(relative)) continue;
                if (!/^[a-z0-9-]+\/[a-z0-9-]+\.json$/.test(relative)) throw 'Invalid item path ' + relative;
                var entry;
                try { entry = read(file); } catch (e) { throw relative + ': ' + e; }
                if (entry.icon !== undefined || entry.key !== undefined) throw relative + ': key and icon come from the file path';
                entry.key = relative.split('/')[1].slice(0, -5);
                entry.icon = relative.slice(0, -5) + '.png';
                records.push(entry);
            }
        } finally { files.close(); }
        return records;
    }
    function compile(records, enhanced, multiplier) {
        var byKey = Object.create(null), ordered = [];
        records.forEach(function(entry) {
            var id = integer(entry.id, 0, Math.floor(65535 / 37) - 1, entry.key + '.id');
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
        var slots = {11:6, 15:6, 25:5, 27:5, 33:3, 37:4, 46:6, 54:5, 59:5,
                     67:enhanced ? 5 : 4, 85:8, 90:enhanced ? 4 : 5, 96:enhanced ? 7 : 6, 176:5};
        return ordered.map(function(entry) {
            var row = record(entry, byKey, multiplier);
            if (entry.id <= counts.items && row.ingredientIds.length !== (slots[entry.id] || 0)) {
                throw entry.key + ': keep the original recipe slot count for save compatibility';
            }
            return row;
        });
    }
    return {read:read, load:load, compile:compile, record:record, variant:variant};
})();
