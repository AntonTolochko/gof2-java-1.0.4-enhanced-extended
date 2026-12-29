// jjs tools/World.js tests/OrbitFixture.js -- path/to/a/new/world-directory
// Copy the baseline world and add a deliberately non-numeric orbit list.
var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
if (arguments.length !== 1) throw 'Specify a new directory';
var root = Files.createDirectory(Paths.get(arguments[0]));
function write(file, value) {
    Files.write(root.resolve(file), new java.lang.String(JSON.stringify(value)).getBytes('UTF-8'));
}
['ships','stations','systems'].forEach(function(kind) {
    var dir = Files.createDirectory(root.resolve(kind));
    World.keys[kind].forEach(function(key) {
        Files.copy(Paths.get('data/world', kind, key + '.json'), dir.resolve(key + '.json'));
    });
});
var stations = ['orbit-a', 'orbit-b', 'orbit-c'];
write('ids.json', {ships:[], systems:['orbit-test'], stations:stations});
stations.forEach(function(key, i) {
    write('stations/' + key + '.json', {name:key, techLevel:5, planetTexture:i, model:'kappa'});
});
write('systems/orbit-test.json', {
    name:'Orbit test', safety:2, visibleByDefault:true, race:'terran', position:[15,28,69],
    starTexture:3, starRGB:[20,10,11], jumpgate:null, connections:[], drink:null,
    stations:['orbit-c','orbit-a','orbit-b']
});
