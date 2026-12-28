// jjs tools/World.js tests/StoryFixture.js -- path/to/a/new/mission-directory
// Only the test JAR receives these stages. Their slots deliberately differ from play order.
var Files = java.nio.file.Files, Paths = java.nio.file.Paths;
if (arguments.length !== 1) throw 'Specify a new directory';
var root = Files.createDirectory(Paths.get(arguments[0]));
var dir = Files.createDirectory(root.resolve('campaign'));
var added = {
    'check-jobs': {type: 'complete-jobs',
        objective: {quantity: 2}, visible: false,
        description: 'Finish two jobs.',
        next: 'check-fight'},
    'check-delivery': {type: 'deliver-goods', target: 'kappa',
        objective: {item: 'void-crystals', quantity: 50},
        description: 'Deliver the cargo to #.',
        next: 'check-jobs',
        reward: {credits: 42, blueprint: 'particle-shield'}},
    'check-dock': {type: 'dock', target: 'kappa',
        description: 'Go to #.',
        next: 'check-delivery',
        reward: {credits: 1234}, success: [{speaker: 'keith', text: 'Good landing.'}]},
    'check-fight': {type: 'combat', target: 'kappa',
        description: 375,
        next: 'return-to-thynome',
        encounter: [{ship: 'voidx', race: 'void', relation: 'enemy', count: 2, formation: 'ambush'},
                    {ship: 'teneta', race: 'terran', relation: 'ally', count: 1, hp: 600}],
        radio: [{speaker: 'keith', text: 984, delay: 5000}],
        briefing: [{speaker: 'keith', text: 'Prepare for action.'}],
        reward: {credits: 777}}
};
function write(path, value) {
    Files.write(path, new java.lang.String(JSON.stringify(value)).getBytes('UTF-8'));
}
write(root.resolve('ids.json'), Object.keys(added));
Object.keys(added).forEach(function(key) { write(dir.resolve(key + '.json'), added[key]); });
World.keys.stages.forEach(function(key) {
    var source = Paths.get('data/missions/campaign', key + '.json');
    var dest = dir.resolve(key + '.json');
    if (key === 'report-to-alioth') {
        var row = JSON.parse(String(new java.lang.String(Files.readAllBytes(source), 'UTF-8')));
        row.next = 'check-dock';
        write(dest, row);
    } else Files.copy(source, dest);
});
