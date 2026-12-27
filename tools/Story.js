// The index in the registry is the RMS ID. Only next links define play order.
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
        World.checkSlots('stages', keys);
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
                if (id !== last + 1 || keys[id] !== base[id]) throw 'Broken V3 sequence at ' + keys[id];
                last = id;
            }
            progress[id] = last;
        }
        rows.forEach(function(row, id) {
            if (progress[id] === undefined) throw 'Unreachable stage: ' + row.key;
        });
        return {next:next, progress:progress};
    }

    function write(directory, root) {
        var rows = loadRows(root), path = route(rows);
        var lines = ['package GoF2;', '', 'final class StoryData {', '   private StoryData() {}',
            '   static final byte[] NEXT = {' + path.next.join(',') + '};',
            '   static final byte[] PROGRESS = {' + path.progress.join(',') + '};'];
        lines.push('}', '');
        Files.write(directory.resolve('StoryData.java'), new java.lang.String(lines.join('\n')).getBytes('UTF-8'));
        return rows.map(function(row) { return row.key; });
    }
    return {load:loadRows, route:route, write:write};
})();
