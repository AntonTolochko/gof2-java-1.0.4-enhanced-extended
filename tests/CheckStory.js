// jjs tools/World.js tools/Story.js tests/CheckStory.js
load('tools/ItemCatalog.js');
(function() {
    var rows = Story.load(java.nio.file.Paths.get('data/missions'));
    function check(ok, label) { if (!ok) throw 'Story: ' + label; }
    function reject(edit, reason) {
        var copy = JSON.parse(JSON.stringify(rows));
        edit(copy);
        try { Story.route(copy); } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Accepted invalid campaign: ' + reason;
    }
    var route = Story.route(rows);
    check(rows.length === 46 && route.next[45] === -1, 'terminal stage');
    rows.forEach(function(row, id) {
        check(row.key === World.keys.stages[id] && route.progress[id] === id, 'V3 identity ' + id);
    });
    reject(function(r) { r.pop(); }, 'Invalid V3 stage at slot 45');
    reject(function(r) { r[5].key = 'replacement'; }, 'Invalid V3 stage at slot 5');
    reject(function(r) { r[5].next = 'missing'; }, 'Invalid next');
    reject(function(r) { r[5].next = r[2].key; }, 'cycle');
    reject(function(r) { r[5].next = r[7].key; }, 'V3 sequence');
    reject(function(r) { r.push({key:'unused', next:'complete'}); }, 'Unreachable');
    reject(function(r) { r[45].next = 'intro'; }, 'Invalid next');
    reject(function(r) {
        r.push({key:'interrupt', next:r[41].key});
        r[40].next = 'interrupt';
    }, 'scripted transition');
    var config = ItemCatalog.read(java.nio.file.Paths.get('content.json'));
    var items = ItemCatalog.compile(ItemCatalog.load('data/items'), true,
                                    config.mining ? config.mining.corePriceMultiplier : 1);
    rows.forEach(function(r) { Story.compile(r, items); });
    var khador = Story.compile(rows[33], items);
    check(items[khador.item].key === 'void-essence' && khador.goal === 5 &&
          items[khador.blueprint].key === 'khador-drive', 'Khador objective and reward');
    var extra = Story.compile({type:'equip-item', target:'kappa', description:375,
        objective:{item:'ab-3-kingfisher'}, reward:{blueprint:'particle-shield'}}, items);
    check(items[extra.item].key === 'ab-3-kingfisher' && items[extra.blueprint].key === 'particle-shield',
          'Enhanced equipment and blueprint');
    function invalid(stage, field, value, reason) {
        var row = JSON.parse(JSON.stringify(rows[stage]));
        row[field] = value;
        try { Story.compile(row, items); } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Accepted invalid ' + field;
    }
    invalid(1, 'target', 'missing', 'Unknown stations');
    invalid(1, 'type', 'missing', 'type');
    invalid(1, 'description', 1198, 'description');
    invalid(1, 'reward', {credits:-1}, 'reward.credits');
    invalid(1, 'reward', {blueprint:'void-essence'}, 'reward.blueprint');
    invalid(1, 'reward', {blueprint:'missing'}, 'reward.blueprint');
    invalid(1, 'rewards', {credits:1000}, 'rewards');
    invalid(20, 'objective', {subtype:'missing'}, 'subtype');
    invalid(33, 'objective', {item:'void-essence', quantity:0}, 'quantity');
    invalid(33, 'objective', {item:'missing', quantity:5}, 'item');
    invalid(20, 'objective', {subtype:'ore'}, 'subtype');
    try {
        Story.compile({type:'equip-item',target:'kappa',description:375,objective:{item:'void-crystals'}}, items);
        throw 'Accepted unequippable cargo';
    } catch (e) { if (String(e).indexOf('Invalid item') < 0) throw e; }
    // IDs 47 and 46 play in reverse registry order. Neither unlocks the galaxy map early.
    rows.push({key:'second', next:rows[16].key}, {key:'first', next:'second'});
    rows[15].next = 'first';
    route = Story.route(rows);
    check(route.next[15] === 47 && route.next[47] === 46 && route.next[46] === 16, 'next links');
    check(route.progress[47] === 15 && route.progress[46] === 15 && route.progress[16] === 16, 'milestones');
    print('PASS: story IDs, route validation, reverse insertions, milestone gates and ending');
})();
