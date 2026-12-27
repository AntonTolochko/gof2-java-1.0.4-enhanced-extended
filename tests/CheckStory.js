// jjs tools/World.js tools/Story.js tests/CheckStory.js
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
    reject(function(r) { r[5].next = 'missing'; }, 'Invalid next');
    reject(function(r) { r[5].next = r[2].key; }, 'cycle');
    reject(function(r) { r[5].next = r[7].key; }, 'V3 sequence');
    reject(function(r) { r.push({key:'unused', next:'complete'}); }, 'Unreachable');
    reject(function(r) { r[45].next = 'intro'; }, 'Invalid next');
    // IDs 47 and 46 play in reverse registry order. Neither unlocks the galaxy map early.
    rows.push({key:'second', next:rows[16].key}, {key:'first', next:'second'});
    rows[15].next = 'first';
    route = Story.route(rows);
    check(route.next[15] === 47 && route.next[47] === 46 && route.next[46] === 16, 'next links');
    check(route.progress[47] === 15 && route.progress[46] === 15 && route.progress[16] === 16, 'milestones');
    print('PASS: story IDs, route validation, reverse insertions, milestone gates and ending');
})();
