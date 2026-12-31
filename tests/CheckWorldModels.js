load('tests/HeadlessImages.js');
// Run against the complete Enhanced JAR, including any added slots.
var FileRead = Java.type('GoF2.FileRead'), Globals = Java.type('GoF2.Globals');
var jar = new java.io.File(FileRead.class.getProtectionDomain().getCodeSource().getLocation().toURI());
Emulator.midletJarPath = jar.getAbsolutePath();
Emulator.midletJar = new (Java.type('org.apache.tools.zip.ZipFile'))(jar);
try {
    Globals.OnInitialize();
    Globals.buildResourceList();
    var manager = Java.type('AE.AEResourceManager');
    var cfg = Java.type('GoF2.ModConfig');
    for (var i = 0; i < cfg.SHIP_COUNT; i++) {
        if (!Globals.getShipGroup(i, 0).getEndNode()) throw 'Empty ship ' + i;
    }
    var systems = Java.type('GoF2.Galaxy').getSystems();
    var seen = {}, reader = new FileRead();
    for (var i = 0; i < cfg.STATION_COUNT; i++) {
        var station = reader.loadStation(i);
        var parts = FileRead.loadStationParts(i, systems[station.getSystemIndex()].getRace());
        if (!parts || !parts.length) throw 'Empty station ' + i;
        for (var p = 0; p < parts.length; p += 7) {
            var id = parts[p];
            if (seen[id]) continue;
            if (!manager.getGeometryResource(id)) throw 'Missing station part ' + id;
            seen[id] = true;
        }
    }
    var Status = Java.type('GoF2.Status'), GlobalStatus = Java.type('AE.GlobalStatus');
    GlobalStatus.random = new java.util.Random(1);
    GlobalStatus.screenWidth = 640;
    GlobalStatus.screenHeight = 320;
    GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
    GlobalStatus.gameText.setLanguage(6);
    Status.startNewGame();
    Status.setCurrentCampaignMission(32);
    GlobalStatus.graphics = Java.type('javax.microedition.lcdui.Image').createImage(640, 320).getGraphics();
    GlobalStatus.renderer = new (Java.type('AE.Renderer'))(null);
    var Font = Java.type('AE.PaintCanvas.Font');
    Font.setGraphics(GlobalStatus.graphics);
    Font.addCharMap('/data/interface/font_w.png', 0, 15, 16);
    Font.addCharMap('/data/interface/font_g.png', 1, 15, 16);
    var StarMap = Java.type('Main.StarMap'), map = null;
    var init = StarMap.class.getDeclaredMethod('initStarSysMap');
    init.setAccessible(true);
    function field(name) {
        var f = StarMap.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(map);
    }
    function checkMarker(name, id) {
        var stations = field('selectedSystemStations'), meshes = field('localStarAndPlanetsMeshes');
        var marker = field(name).getPostition();
        for (var k = 0; k < stations.length; k++) {
            var planet = meshes[k + 2].getPostition();
            if (planet.x === marker.x && planet.y === marker.y && planet.z === marker.z) {
                if (stations[k].getId() !== id) throw name + ' at ' + stations[k].getId() + ', expected ' + id;
                return;
            }
        }
        throw name + ' outside all orbits at ' + id;
    }
    var checked = 0, oldSystem = Status.wormholeSystem, oldStation = Status.wormholeStation;
    for (var i = 0; i < systems.length; i++) {
        var ids = Java.from(systems[i].getStations());
        var order = ids.slice();
        if (i < cfg.STOCK_SYSTEM_COUNT) order.sort(function(a,b) { return a-b; });
        for (var n = 0; n < ids.length; n++) {
            Status.setCurrentStation_andInitSystem_(reader.loadStation(ids[n]));
            Status.wormholeSystem = i;
            Status.wormholeStation = ids[(n + 1) % ids.length];
            if (map === null) map = new StarMap(false, null, false, -1);
            else map.init(false, null, false, -1);
            init.invoke(map);
            var shown = Java.from(field('selectedSystemStations')).map(function(s) { return s.getId(); });
            if (shown.join() !== order.join()) throw 'Orbit order changed in system ' + i;
            checkMarker('arrow', ids[n]);
            checkMarker('wormhole', Status.wormholeStation);
            checked++;
        }
    }
    Status.wormholeSystem = oldSystem;
    Status.wormholeStation = oldStation;
    if (arguments[0] === 'fixture' && (checked !== 103 || systems.length !== 23))
        throw 'Expected the orbit fixture with 103 stations in 23 systems';
    print('PASS: player and wormhole markers on ' + checked + ' orbits in ' + systems.length + ' local star maps');
    var Space = Java.type('GoF2.StarSystem'), Base = Java.type('GoF2.PlayerStation');
    for (var i = 0; i < cfg.STATION_COUNT; i++) {
        var station = reader.loadStation(i);
        Status.setCurrentStation_andInitSystem_(station);
        var space = new Space();
        new Base(station);
        if (space.getPlanetTargets().length !== Status.getSystem().getStations().length) throw 'Planets ' + i;
    }
    print('PASS: initialized ' + cfg.STATION_COUNT + ' planet and station scenes');
    print('PASS: KEmulator loaded ' + cfg.SHIP_COUNT + ' ship groups and models for ' + cfg.STATION_COUNT + ' stations');
} finally { Emulator.midletJar.close(); }
