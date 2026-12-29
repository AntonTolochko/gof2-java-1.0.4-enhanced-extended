// JDK 8 from the repository root: jjs tools/ModelAssets.js tests/CheckModelAssets.js
(function() {
    var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
    function check(ok, label) { if (!ok) throw 'Model assets: ' + label; }
    function reject(fn, reason) {
        try { fn(); } catch (e) {
            if (String(e).indexOf(reason) >= 0) return;
            throw e;
        }
        throw 'Accepted invalid model: ' + reason;
    }
    var dir = Files.createTempDirectory(Paths.get('.'), 'models-test-');
    dir.toFile().deleteOnExit();
    function file(name) {
        var path = dir.resolve(name);
        path.toFile().deleteOnExit();
        return path;
    }
    function copy(from, to) {
        Files.copy(Paths.get('assets/stock/data', from), file(to));
    }
    check(ModelAssets.scan(dir).length === 0, 'empty model set');
    Files.createDirectory(file('ships'));
    Files.createDirectory(file('stations'));
    copy('v3d/ship_00_body.mtra', 'ships/hull.mtra');
    reject(function() { ModelAssets.scan(dir); }, 'Missing .mbac');
    copy('v3d/ship_00_body.mbac', 'ships/hull.mbac');
    copy('textures/space.bmp', 'ships/hull.bmp');
    copy('v3d/stat_arm1.mbac', 'stations/second.mbac');
    reject(function() { ModelAssets.scan(dir); }, 'Missing station collision');
    var box = file('stations/second.json');
    Files.write(box, new java.lang.String('[0,0,0,4,-5,6]').getBytes('UTF-8'));
    reject(function() { ModelAssets.scan(dir); }, 'Expected station collision');
    Files.write(box, new java.lang.String('[-1,2,3,4,5,6]').getBytes('UTF-8'));
    copy('v3d/stat_arm0.mbac', 'stations/first.mbac');
    Files.write(file('stations/first.json'), new java.lang.String('[7,8,9,10,11,12]').getBytes('UTF-8'));

    var models = ModelAssets.scan(dir);
    var station = {baseModel:'second', parts:[{model:'first'}]};
    var ship = {parts:[{model:'hull'}, {modelId:13001}]};
    ModelAssets.resolve(models, {shipparts:[ship], stationparts:[station]});
    check(station.parts[0].modelId === 16384 && station.baseModelId === 16385, 'stable station order');
    check(ship.parts[0].modelId === 16386 && ship.parts[1].modelId === 13001, 'ship and stock IDs');
    function rejectStation(row, reason) {
        reject(function() {
            ModelAssets.resolve(models, {shipparts:[], stationparts:[row]});
        }, reason);
    }
    rejectStation({baseModelId:13001, parts:[]}, 'stationparts[0].baseModelId = 13001');
    rejectStation({baseModelId:3313, parts:[{modelId:3301}, {modelId:13001}]},
                  'stationparts[0].parts[1].modelId = 13001');
    rejectStation({baseModelId:3336, parts:[]}, 'stationparts[0].baseModelId = 3336');
    rejectStation({baseModelId:3313, parts:[{modelId:3344}]}, 'stationparts[0].parts[0].modelId = 3344');
    rejectStation({baseModelId:3344, parts:[]}, 'stationparts[0].baseModelId = 3344');
    rejectStation({baseModel:'hull', parts:[]}, 'stationparts[0].baseModel: Unknown stations model: hull');
    function rejectPart(part, reason) {
        reject(function() {
            ModelAssets.resolve(models, {shipparts:[{parts:[part]}], stationparts:[]});
        }, reason);
    }
    rejectPart({model:'second'}, 'shipparts[0].parts[0].model: Unknown ships model: second');
    rejectPart({model:'hull', modelId:13001}, 'shipparts[0].parts[0].model: Specify only one');
    rejectPart({modelId:16384}, 'Use model');
    rejectPart({modelId:3301}, 'shipparts[0].parts[0].modelId = 3301');
    rejectPart({modelId:13066}, 'shipparts[0].parts[0].modelId = 13066');
    rejectPart({modelId:13069}, 'shipparts[0].parts[0].modelId = 13069');

    function stock(table) {
        var path = Paths.get('tables/stock/txt', table + '.json');
        return JSON.parse(String(new java.lang.String(Files.readAllBytes(path), 'UTF-8')));
    }
    var stations = stock('stationparts');
    stations.push({baseModelId:3337, parts:[]}); // Void station is registered outside the stock assemblies.
    ModelAssets.resolve([], {shipparts:stock('shipparts'), stationparts:stations});
    check(stations[0].baseModelId === 3344 && stations[0].parts[0].modelId === 3344, 'reserved V3 rows');

    var lines = [];
    ModelAssets.java(ModelAssets.scan(dir), lines);
    var code = lines.join('\n');
    check(code.indexOf('EXTRA_STATION_BOUNDS = {7,8,9,10,11,12,-1,2,3,4,5,6}') >= 0, 'collision indexing');
    check(code.indexOf('addGeometryResource(16384, "/data/models/16384", 15000, 0)') >= 0, 'shared texture');
    check(code.indexOf('addTextureResource(16386, "/data/models/16386")') >= 0 &&
          code.indexOf('addGeometryResource(16386, "/data/models/16386", 2000, 16386)') >= 0, 'custom texture');
    var path = file('packed.zip'), out = new java.util.zip.ZipOutputStream(Files.newOutputStream(path));
    try { ModelAssets.pack(models, out); } finally { out.close(); }
    var zip = new java.util.zip.ZipFile(path.toFile());
    try {
        check(zip.size() === 5, 'only geometry, actions and textures in JAR');
        models.forEach(function(model) {
            ['mbac','mtra','bmp'].forEach(function(ext) {
                if (!model.files[ext]) return;
                var input = new java.io.DataInputStream(zip.getInputStream(zip.getEntry(model.path + '.' + ext)));
                var bytes = Files.readAllBytes(model.files[ext]);
                var found = new (Java.type('byte[]'))(bytes.length);
                try { input.readFully(found); } finally { input.close(); }
                check(java.util.Arrays.equals(bytes, found), 'packed ' + ext);
            });
        });
    } finally { zip.close(); }
    print('PASS: V3 model keys, registration, station collisions, textures, animation and packed geometry');
})();
