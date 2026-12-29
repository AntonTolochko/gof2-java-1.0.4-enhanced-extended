load('tests/HeadlessImages.js');
// Use the Enhanced classpath from CheckWorldModels.js. No MIDlet, input or RMS.
var FileRead = Java.type('GoF2.FileRead'), Globals = Java.type('GoF2.Globals');
var jar = new java.io.File(FileRead.class.getProtectionDomain().getCodeSource().getLocation().toURI());
Emulator.midletJarPath = jar.getAbsolutePath();
Emulator.midletJar = new (Java.type('org.apache.tools.zip.ZipFile'))(jar);
try {
    Globals.OnInitialize();
    Globals.buildResourceList();
    var Status = Java.type('GoF2.Status'), GlobalStatus = Java.type('AE.GlobalStatus');
    GlobalStatus.random = new java.util.Random(1);
    GlobalStatus.screenWidth = 640;
    GlobalStatus.screenHeight = 320;
    GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
    GlobalStatus.gameText.setLanguage(6);
    Status.startNewGame();

    var Level = Java.type('GoF2.Level'), Player = Java.type('GoF2.Player'), Ego = Java.type('GoF2.PlayerEgo');
    var setup = Level.class.getDeclaredMethod('createCampaignMission');
    var egoField = Level.class.getDeclaredField('ego');
    setup.setAccessible(true);
    egoField.setAccessible(true);
    var Game = Java.type('Main.MGame');
    GlobalStatus.musicOn = GlobalStatus.sfxOn = false;
    GlobalStatus.soundManager = new (Java.type('AE.SoundManager'))();
    GlobalStatus.graphics = Java.type('javax.microedition.lcdui.Image').createImage(640, 320).getGraphics();
    GlobalStatus.renderer = new (Java.type('AE.Renderer'))(null);
    var Font = Java.type('AE.PaintCanvas.Font');
    Font.setGraphics(GlobalStatus.graphics);
    Font.addCharMap('/data/interface/font_w.png', 0, 15, 16);
    Font.addCharMap('/data/interface/font_g.png', 1, 15, 16);
    var fixture = arguments[0] === 'fixture';
    function finish(stage, level, pilot) {
        var camera = Java.type('AE.Camera').create(640, 320, 750, 500, 32000);
        GlobalStatus.renderer.setActiveCamera(camera);
        var target = new (Java.type('AE.TargetFollowCamera'))(pilot.shipGrandGroup_, camera);
        var look = new (Java.type('AE.LookAtCamera'))(pilot.shipGrandGroup_, camera);
        var script = new (Java.type('GoF2.LevelScript'))(target, look, level, null, null);
        var game = new Game();
        function field(name) {
            var f = Game.class.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        }
        field('level').set(game, level);
        field('levelScript').set(game, script);
        field('playerEgo').set(game, pilot);
        field('loaded').setBoolean(game, true);
        field('fiveSecTick').setLong(game, 6000);
        var success = Game.class.getDeclaredMethod('successCheck_');
        success.setAccessible(true);
        if (!success.invoke(game) || !field('dialogueOpen_').getBoolean(game)) throw 'No success dialogue';
        // In-memory MIDlet events only. No desktop keyboard or display.
        for (var i = 0; i < 50 && field('dialogueOpen_').getBoolean(game); i++) game.handleKeystate(16384);
        if (Status.getCurrentCampaignMission() !== (stage === 49 ? 32 : stage + 1) || !Status.getMission().isEmpty()) throw 'No progression';
        print('PASS: MGame success ' + stage + ' to ' + Status.getCurrentCampaignMission());
    }
    function run(stage, station, enemies, expected, nextRandom) {
        Status.setCurrentCampaignMission(stage === 49 ? 46 : stage - 1);
        Status.nextCampaignMission();
        Status.setMission(Status.getCampaignMission());
        Status.setCurrentStation_andInitSystem_(Java.type('GoF2.Galaxy').getStation(station));
        var level = new Level(), pilot = new Ego(new Player(1200, 100, 0, 0, 0));
        pilot.setShip(10, 0);
        pilot.setPosition_(120, 35, 16200);
        egoField.set(level, pilot);
        GlobalStatus.random = new java.util.Random(47);
        setup.invoke(level);
        var ships = level.getEnemies();
        var rows = Java.from(ships).map(function(ship) {
            var p = ship.geometry;
            return [ship.getMeshId(), ship.player.getHitpoints(), +ship.player.isAlwaysFriend(), +ship.player.isAlwaysEnemy(),
                    p.getPosX(), p.getPosY(), p.getPosZ()].join('/');
        });
        if (stage === 49) {
            if (rows.length !== 3 || !ships[2].player.isAlwaysFriend() || ships[2].player.getHitpoints() !== 600)
                throw 'Expected two opponents and a 600 HP escort';
        } else if (rows.join(',') !== expected || GlobalStatus.random.nextInt() !== nextRandom)
            throw 'Fighter layout, HP, allegiance or RNG changed at ' + stage;
        for (var i = 0; i < enemies; i++) {
            if (level.checkObjective(0)) throw 'Early victory ' + i;
            ships[i].setDead();
        }
        if (!level.checkObjective(0)) throw 'No victory ' + stage;
        finish(stage, level, pilot);
        return level.getMessages();
    }
    // Captured from world-catalog with seed 47. Validate every XYZ and the next random draw.
    var pages = run(16, 98, 4,
        '8/99/0/0/9258/555/146693,8/99/0/0/1861/-19039/110429,8/99/0/0/14868/-9800/144522,' +
        '8/99/0/0/-13793/18288/130128,1/600/1/0/-369/57/17904,1/600/1/0/-54/657/19096,1/600/1/0/-1577/676/17338',
        -1004355271);
    var radio = new (Java.type('GoF2.Radio'))();
    radio.setMessages(pages);
    if (pages.length !== 2 || pages[0].getImageID() !== 19 || pages[0].getTextID() !== 983 ||
        pages[1].getImageID() !== 0 || pages[1].getTextID() !== 984 || pages[0].triggered(5999, null) ||
        pages[1].triggered(5999, null) || !pages[0].triggered(6000, null) || !pages[1].triggered(6000, null))
        throw 'Alioth radio sequence';
    if (run(26, 48, 2, '8/139/0/0/681/96/18200,8/139/0/0/342/-658/18200', 1150476577) !== null)
        throw 'Unexpected Sahi radio';
    print('PASS: V3 formations, HP, objectives, RNG and radio sequence');
    if (fixture) {
        var credits = Status.getCredits();
        var extra = run(49, 55, 2);
        if (Status.getCredits() !== credits + 777 || extra[0].getTextID() !== 984)
            throw 'Unexpected battle reward or radio line';
        print('PASS: inserted battle, two enemies, one escort, radio and exactly 777 credits');
    }
} finally { Emulator.midletJar.close(); }

load('tools/World.js');
load('tools/StoryDialogue.js');
load('tools/StoryEncounters.js');
function compile(change, reason) {
    var rows = new Array(World.keys.stages.length);
    var row = {key:'test', type:'combat', radio:[{speaker:'keith',text:984}], encounter:[
        {ship:'teneta',race:'terran',relation:'ally',count:1},
        {ship:'phantom',race:'midorian',relation:'enemy',count:2,formation:'ambush'}
    ]};
    change(row);
    rows.push(row);
    var lines = [];
    try { StoryEncounters.emit(rows, lines); } catch (e) {
        if (reason && String(e).indexOf(reason) >= 0) return;
        throw e;
    }
    if (reason) throw 'Accepted invalid encounter: ' + reason;
    if (lines.join('\n').indexOf('level.startBattle(3, 2)') < 0 ||
        lines.join('\n').indexOf('level.addFighters(0, 2, 3, 10, Level.AMBUSH') < 0) throw 'Enemy target range';
}
compile(function() {});
compile(function(t) { t.encounter.pop(); }, 'at least one enemy');
compile(function(t) { t.encounter[0].ship = 'absent'; }, 'Unknown ships');
compile(function(t) { t.encounter[1].count = 0; }, 'count');
compile(function(t) { t.encounter[1].race = 'absent'; }, 'race');
compile(function(t) { t.encounter[1].formation = 'absent'; }, 'formation');
compile(function(t) { t.radio[0].text = 1198; }, 'radio.text');
print('PASS: added battle groups and invalid references');
