// Enhanced only. Mesh IDs are local to the JAR, never part of a save.
var ModelAssets = (function() {
    var Files = Java.type('java.nio.file.Files');
    var first = 16384; // Above the stock registry, within the signed V3 short.

    function bounds(file) {
        if (!Files.isRegularFile(file)) throw 'Missing station collision bounds: ' + file;
        var box = JSON.parse(String(new java.lang.String(Files.readAllBytes(file), 'UTF-8')));
        if (!Array.isArray(box) || box.length !== 6 || !box.every(function(n, i) {
            return typeof n === 'number' && n === Math.floor(n) &&
                n >= (i < 3 ? -2147483648 : 0) && n <= 2147483647 - 5000;
        })) throw 'Expected station collision [x,y,z,width,height,depth]: ' + file;
        return box;
    }

    function scan(root) {
        var models = [];
        // Station IDs must come first: PlayerStation indexes one six-int box per model.
        ['stations', 'ships'].forEach(function(kind) {
            var dir = root.resolve(kind);
            if (!Files.exists(dir)) return;
            var names = dir.toFile().list();
            if (!names) throw 'Cannot list models in ' + dir;
            var files = Object.create(null);
            Java.from(names).sort().forEach(function(name) {
                var match = /^([a-z][a-z0-9_-]*)\.(mbac|mtra|bmp|json)$/.exec(String(name));
                if (!match || (kind === 'ships' && match[2] === 'json'))
                    throw 'Invalid model file: ' + dir.resolve(name);
                var key = match[1];
                if (!files[key]) files[key] = {};
                files[key][match[2]] = dir.resolve(name);
            });
            Object.keys(files).sort().forEach(function(key) {
                var group = files[key], id = first + models.length;
                if (!group.mbac) throw 'Missing .mbac for ' + kind + '/' + key;
                if (id > 32767) throw 'Too many V3 models';
                var box = kind === 'stations' ? bounds(dir.resolve(key + '.json')) : null;
                models.push({kind:kind, key:key, id:id, path:'data/models/' + id, files:group, box:box});
            });
        });
        return models;
    }

    // Globals.buildResourceList registers ship parts (including boosters) and station meshes
    // in disjoint runs. The station runs also have six-int boxes in PlayerStation.partsCollisions.
    function stockModel(kind, id) {
        if (typeof id !== 'number' || id !== Math.floor(id)) return false;
        if (kind === 'stations') return (id >= 3301 && id <= 3335) || (id >= 3337 && id <= 3343);
        return (id >= 13001 && id <= 13065) || (id >= 13067 && id <= 13068) ||
               (id >= 13070 && id <= 13098);
    }

    function resolve(models, source) {
        var ids = {ships:Object.create(null), stations:Object.create(null)};
        models.forEach(function(model) { ids[model.kind][model.key] = model.id; });
        function assign(kind, row, field, path, group) {
            var key = row[field], numeric = field + 'Id', id = row[numeric];
            if (key === undefined) {
                if (stockModel(kind, id)) return;
                // V3 preserves eight unused rows in group 102. Their placeholder is not a mesh.
                if (kind === 'stations' && group === 102 && id === 3344) return;
                var location = path + '.' + numeric + ' = ' + id +
                    (group === undefined ? '' : ' (group ' + group + ')') + ': ';
                if (id >= first) throw location + 'Use ' + field + ' for an extra model';
                throw location + (kind === 'stations' ? 'Expected registered station geometry with collision bounds' :
                                                        'Expected registered ship geometry');
            }
            if (id !== undefined) throw path + '.' + field + ': Specify only one of ' + field + ' or ' + numeric;
            if (typeof key !== 'string' || ids[kind][key] === undefined)
                throw path + '.' + field + ': Unknown ' + kind + ' model: ' + key;
            row[numeric] = ids[kind][key];
        }
        ['ships', 'stations'].forEach(function(kind) {
            var table = kind === 'ships' ? 'shipparts' : 'stationparts';
            source[table].forEach(function(row, i) {
                var path = table + '[' + i + ']';
                if (kind === 'stations') assign(kind, row, 'baseModel', path, row.modelGroupId);
                row.parts.forEach(function(part, j) {
                    assign(kind, part, 'model', path + '.parts[' + j + ']', row.modelGroupId);
                });
            });
        });
    }

    function pack(models, output) {
        var signatures = {mbac:'MB', mtra:'MT', bmp:'BM'};
        models.forEach(function(model) {
            Object.keys(signatures).forEach(function(ext) {
                var file = model.files[ext];
                if (!file) return;
                var bytes = Files.readAllBytes(file);
                if (bytes.length < 8 || String.fromCharCode(bytes[0], bytes[1]) !== signatures[ext])
                    throw 'Invalid model resource header: ' + file;
                var entry = new java.util.zip.ZipEntry(model.path + '.' + ext);
                entry.setTime(946684800000);
                output.putNextEntry(entry);
                output.write(bytes);
                output.closeEntry();
            });
        });
    }

    function emit(models, lines) {
        var boxes = [];
        lines.push('   static final int EXTRA_MODEL_START = ' + first + ';',
                   '   static void registerModels() {');
        models.forEach(function(model) {
            var path = '"/' + model.path + '"', texture = model.files.bmp ? model.id : 0;
            if (model.box) boxes = boxes.concat(model.box);
            if (texture) lines.push('      AE.AEResourceManager.addTextureResource(' + texture + ', ' + path + ');');
            lines.push('      AE.AEResourceManager.addGeometryResource(' + model.id + ', ' + path +
                       ', ' + (model.box ? 15000 : 2000) + ', ' + texture + ');');
        });
        lines.push('   }', '   static final int[] EXTRA_STATION_BOUNDS = {' + boxes.join(',') + '};');
    }
    return {scan:scan, resolve:resolve, pack:pack, java:emit};
})();
