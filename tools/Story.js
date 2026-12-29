// G2SV v2 saves the key. V3 slots remain fixed. Only next links define play order.
var Story = (function() {
    var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
    var base = World.keys.stages;
    function read(path) {
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    function loadRows(root) {
        var ids = read(root.resolve('ids.json'));
        if (!Array.isArray(ids)) throw 'Expected an array of extra story keys';
        return base.concat(ids).map(function(key, i, keys) {
            if (typeof key !== 'string' || !/^[a-z][a-z0-9-]*$/.test(key) || keys.indexOf(key) !== i)
                throw 'Invalid or duplicate stage: ' + key;
            var row = read(root.resolve('campaign').resolve(key + '.json'));
            if (row.key !== undefined) throw 'The story key is the filename: ' + key;
            row.key = key;
            return row;
        });
    }

    function route(rows) {
        var keys = rows.map(function(row) { return row.key; });
        // V3 uses 127 for a separate auto-advance path in MGame.
        if (keys.length > 127) throw 'Story ID 127 is reserved by V3';
        // Only the V3 prefix is fixed. Extra slots follow the mission list.
        base.forEach(function(key, id) {
            if (keys[id] !== key) throw 'Invalid V3 stage at slot ' + id + ': expected ' + key;
        });
        var next = rows.map(function(row) {
            if (row.key === 'complete' && row.next === null) return -1;
            var target = keys.indexOf(row.next);
            if (target < 0 || row.key === 'complete') throw 'Invalid next stage at ' + row.key;
            return target;
        });
        var progress = [], last = -1;
        for (var id = 0; id >= 0; id = next[id]) {
            if (progress[id] !== undefined) throw 'Story cycle at ' + keys[id];
            if (id < base.length) {
                if (id !== last + 1) throw 'Broken V3 sequence at ' + keys[id];
                last = id;
            }
            progress[id] = last;
        }
        rows.forEach(function(row, id) {
            if (progress[id] === undefined) throw 'Unreachable stage: ' + row.key;
        });
        // These hand-offs change the active level, orbit or camera in Java.
        ['intro', 'dock-var-hastra', 'meet-terran-convoy', 'rescue-boyle',
         'salvage-at-sahi', 'wait-in-void', 'enter-dima-wormhole', 'survive-void-scan',
         'find-wormhole', 'attack-mothership', 'escape-void'].forEach(function(key) {
            var id = base.indexOf(key);
            if (next[id] !== id + 1) throw 'Cannot split scripted transition: ' + key + ' -> ' + base[id + 1];
        });
        return {next:next, progress:progress};
    }

    // V3 serializes the objective type separately from the story ID.
    var kinds = {'combat':4, 'deliver-goods':8, 'dock':11, 'kill-contest':12,
        'complete-jobs':13, 'equip-item':15, 'fill-cargo':18, 'wait-in-orbit':20,
        'equip-weapon-and-armor':22, 'equip-subtype':23, 'dock-or-leave':24,
        'find-wormhole':25, 'complete':-1};
    var subtypes = [];
    read(Paths.get(__DIR__, 'item-fields.json')).groups.forEach(function(group) {
        if (group.name !== 'cargo') subtypes = subtypes.concat(group.types);
    });

    function compile(row, catalog) {
        var items = catalog.map(function(item) { return item.key; });
        var type = kinds[row.type], objective = row.objective === undefined ? {} : row.objective;
        if (!objective || typeof objective !== 'object' || Array.isArray(objective)) fail('objective');
        var fields = ['key','type','target','objective','description','visible','next',
                      'briefing','success','radio','encounter','reward'];
        Object.keys(row).forEach(function(k) { if (fields.indexOf(k) < 0) fail(k); });
        var reward = row.reward === undefined ? {} : row.reward;
        if (!reward || typeof reward !== 'object' || Array.isArray(reward)) fail('reward');
        Object.keys(reward).forEach(function(k) { if (k !== 'credits' && k !== 'blueprint') fail('reward.' + k); });
        var credits = reward.credits === undefined ? 0 : reward.credits, blueprint = -1;
        if (typeof credits !== 'number' || credits !== Math.floor(credits) || credits < 0 || credits > 2147483647)
            fail('reward.credits');
        if (reward.blueprint !== undefined) {
            blueprint = items.indexOf(reward.blueprint);
            if (blueprint < 0 || !catalog[blueprint].ingredientIds.length) fail('reward.blueprint');
        }
        function fail(field) { throw 'Invalid ' + field + ' at ' + row.key; }
        if (typeof type !== 'number' || (row.key === 'complete') !== (type === -1)) fail('type');
        var extra = base.indexOf(row.key) < 0;
        if (extra && (type === 12 || type === 25)) fail('scripted type');
        var target = -1, item = -1, goal = 0;
        var valid = [];
        if (type === 13) {
            if (row.target != null) fail('job target');
            target = 0; // Historical placeholder in saved job counters.
        } else if (row.target != null) {
            target = World.id('stations', row.target);
        } else if (type !== -1 && type !== 25 && (extra || [4,20,24].indexOf(type) < 0)) fail('target');
        if (type === 8 || type === 15) {
            valid.push('item');
            item = items.indexOf(objective.item);
            if (item < 0 || (type === 15 && subtypes.indexOf(catalog[item].type) < 0)) fail('item');
        }
        if (type === 8 || type === 13 || type === 18) {
            valid.push('quantity');
            goal = objective.quantity;
            if (typeof goal !== 'number' || goal !== Math.floor(goal) || goal <= 0 || goal > 2147483647)
                fail('quantity');
        }
        if (type === 23) {
            valid.push('subtype');
            goal = subtypes.indexOf(objective.subtype);
            if (goal < 0) fail('subtype');
        }
        Object.keys(objective).forEach(function(k) { if (valid.indexOf(k) < 0) fail('objective.' + k); });
        if (row.visible !== undefined && typeof row.visible !== 'boolean') fail('visibility');
        var desc = row.description;
        if (type !== -1 && !(typeof desc === 'number' && desc === Math.floor(desc) && desc > 0 && desc < 1198) &&
                !(typeof desc === 'string' && /^[ -~\n]{1,1024}$/.test(desc))) fail('description');
        return {type:type, target:target, goal:goal, item:item, credits:credits, blueprint:blueprint,
                visible:row.visible === undefined ? type !== 13 : row.visible, description:desc || 0};
    }

    function write(directory, root, catalog) {
        var rows = loadRows(root), path = route(rows);
        var stages = rows.map(function(row) { return compile(row, catalog); });
        var lines = ['package GoF2;', '', 'final class StoryData {', '   private StoryData() {}',
            '   static final byte[] NEXT = {' + path.next.join(',') + '};',
            '   static final byte[] PROGRESS = {' + path.progress.join(',') + '};'];
        function column(type, name) {
            var values = stages.map(function(s) { return s[name]; });
            lines.push('   static final ' + type + '[] ' + name.toUpperCase() + ' = {' + values.join(',') + '};');
        }
        column('byte', 'type');
        column('short', 'target');
        column('int', 'goal');
        column('int', 'item');
        column('boolean', 'visible');
        column('int', 'credits');
        column('int', 'blueprint');
        var ids = stages.map(function(s) { return typeof s.description === 'number' ? s.description : 0; });
        lines.push('   private static final short[] DESCRIPTIONS = {' + ids.join(',') + '};',
                   '   static String description(GameText text, int id) {');
        stages.forEach(function(s, id) {
            if (typeof s.description === 'string')
                lines.push('      if (id == ' + id + ') return ' + JSON.stringify(s.description) + ';');
        });
        lines.push('      return text.getText(DESCRIPTIONS[id]);', '   }');
        StoryDialogue.emit(rows, lines);
        StoryEncounters.emit(rows, lines);
        lines.push('}', '');
        Files.write(directory.resolve('StoryData.java'), new java.lang.String(lines.join('\n')).getBytes('UTF-8'));
        return rows.map(function(row) { return row.key; });
    }
    return {load:loadRows, route:route, compile:compile, write:write};
})();
