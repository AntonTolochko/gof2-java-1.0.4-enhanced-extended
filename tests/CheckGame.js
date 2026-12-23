// JDK 8, run in a fresh VM for each build:
// java -Xverify:all -Djava.awt.headless=true -cp "game.jar;KEmulator.jar;micro3d_sw.jar" jdk.nashorn.tools.Shell tests/CheckGame.js -- stock path/to/1.rms
// Use "enhanced" for the 177-item build. The emulator and renderer supply the API classes only.
if (arguments.length !== 2 || !/^(stock|enhanced)$/.test(arguments[0])) {
    throw new Error('Expected stock or enhanced followed by the path to a V3 1.0.4 RMS record');
}
var enhanced = arguments[0] === 'enhanced';
var savePath = new java.io.File(arguments[1]).toPath();
var FileRead = Java.type('GoF2.FileRead');
var Globals = Java.type('GoF2.Globals');
var Status = Java.type('GoF2.Status');
var GlobalStatus = Java.type('AE.GlobalStatus');
var RecordHandler = Java.type('GoF2.RecordHandler');
var Galaxy = Java.type('GoF2.Galaxy');
var Achievements = Java.type('GoF2.Achievements');
var Arrays = Java.type('java.util.Arrays');

function expect(condition, message) {
    if (!condition) throw new Error(message);
}

function checkClasses() {
    var file = new java.io.File(FileRead.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    var jar = new java.util.jar.JarFile(file);
    var count = 0;
    try {
        var entries = jar.entries();
        while (entries.hasMoreElements()) {
            var name = String(entries.nextElement().getName());
            if (!/\.class$/.test(name)) continue;
            var className = name.slice(0, -6).replace(/\//g, '.');
            var type = java.lang.Class.forName(className, false, FileRead.class.getClassLoader());
            type.getDeclaredMethods();
            type.getDeclaredConstructors();
            type.getDeclaredFields();
            count++;
        }
    } finally {
        jar.close();
    }
    expect(count >= 125, 'Incomplete game classes: ' + count);
    print('PASS: verified ' + count + ' classes in ' + file.getName());
}

// Read each packed record independently. Model IDs are one-based and not
// ordered by ship/station ID. The first occurrence wins for duplicate IDs.
function checkParts(stations) {
    var table = stations ? 'stationparts' : 'shipparts';
    var input = new java.io.DataInputStream(FileRead.class.getResourceAsStream('/data/txt/' + table + '.bin'));
    var seen = {};
    var width = stations ? 7 : 10;
    var rows = 0;
    var parts = 0;
    try {
        while (input.available() > 0) {
            var id = input.readUnsignedByte();
            var expected = stations ? [input.readShort(), 0, 0, 0, 0, 2048, 0] : [];
            var count = input.readUnsignedByte();
            for (var i = 0; i < count; i++) {
                expected.push(input.readShort(), input.readInt(), input.readInt(), input.readInt());
                for (var j = 4; j < width; j++) expected.push(input.readShort());
            }
            rows++;
            parts += count;
            if (seen[id]) continue;
            seen[id] = true;
            var actual = stations ? FileRead.loadStationParts(id - 1, 0) : FileRead.loadShipParts(id - 1);
            expect(actual !== null && Arrays.equals(actual, Java.to(expected, 'int[]')), table + ' model ' + id);
        }
    } finally {
        input.close();
    }
    expect(rows === (stations ? 82 : 37), table + ' record count: ' + rows);
    print('PASS: ' + table + ', ' + rows + ' records, ' + parts + ' parts, ' + Object.keys(seen).length + ' distinct IDs');
}

function checkTables() {
    var items = Globals.getItems();
    var ships = Globals.getShips();
    expect(items.length === (enhanced ? 177 : 176), 'Item count: ' + items.length);
    expect(ships.length === 37, 'Ship count: ' + ships.length);
    for (var i = 0; i < items.length; i++) {
        expect(items[i].getIndex() === i, 'Item ID ' + i);
    }
    for (var ship = 0; ship < ships.length; ship++) {
        expect(ships[ship].getIndex() === ship, 'Ship ID ' + ship);
    }
    checkParts(false);
    checkParts(true);
    var systems = FileRead.loadSystemsBinary();
    expect(systems.length === 22, 'System count: ' + systems.length);
    var visited = {};
    for (var systemId = 0; systemId < systems.length; systemId++) {
        var system = systems[systemId];
        expect(system.getId() === systemId, 'System ID ' + systemId);
        var stations = FileRead.loadStationsBinary(system);
        expect(stations.length === system.getStations().length, 'Station count for system ' + systemId);
        for each (var station in stations) {
            var id = station.getId();
            expect(!visited[id] && system.stationIsInSystem(id), 'Station membership ' + id);
            visited[id] = true;
            var single = Galaxy.getStation(id);
            expect(single.getId() === id && single.getSystemIndex() === systemId &&
                   single.getName() === station.getName(), 'Station lookup ' + id);
            var model = FileRead.loadStationParts(id, system.getRace());
            expect(model !== null && model.length >= 7, 'Missing station model ' + id);
        }
    }
    expect(Object.keys(visited).length === 100, 'Incomplete station coverage');
    print('PASS: ' + items.length + ' items, 37 ships, 22 systems, 100 stations');
}

// Restore the model fields used by OptionsWindow.loadGameRecord without
// creating a MIDlet, entering a scene, or opening an emulator record store.
function restore(record) {
    Status.startNewGame();
    Galaxy.setVisitedStations(record.visitedStations);
    Status.setCredits(record.credits);
    Status.setRating(record.rating);
    Status.setPlayingTime(record.playTime);
    Status.setKills(record.kills);
    Status.setMissionCount(record.missionCount);
    Status.setLevel(record.level);
    Status.setLastXP(record.lastWorth);
    Status.setGoodsProduced(record.goodsProduced);
    Status.setPirateKills(record.pirateKills);
    Status.setJumpgateUsed(record.jumpGateUses);
    Status.setCargoSalvaged(record.cargoSalvaged);
    Status.getUnusedVar(record.unused__);
    Status.setStationsVisited(record.stationsVisited);
    Status.setCurrentCampaignMission(record.currentCampaignMissionIndex);
    Status.setFreelanceMission(record.freelanceMission);
    Status.startStoryMission(record.storyMission);
    Status.setLastVisitedStations(record.lastVisitedStations);
    Achievements.setMedals(record.achievements);
    Status.setShip(record.egoShip);
    Status.loadingTime = record.timeSpentLoading;
    GlobalStatus.somehelpShown_unused_ = record.unused12121_;
    for each (var target in [Status.class, GlobalStatus.class]) {
        for each (var field in target.getFields()) {
            var name = String(field.getName());
            if (name in record) field.set(null, record.getClass().getField(name).get(record));
        }
    }
    Status.setCurrentStation_andInitSystem_(record.currentStation);
}

function checkSave() {
    var data = java.nio.file.Files.readAllBytes(savePath);
    var handler = new RecordHandler();
    var read = RecordHandler.class.getDeclaredMethod('readRecordFromByteArray', Java.type('byte[]').class);
    var write = RecordHandler.class.getDeclaredMethod('recordStoreToByteArray');
    read.setAccessible(true);
    write.setAccessible(true);
    var blueprintCount = enhanced ? 14 : 13;
    Status.startNewGame();
    var record = read.invoke(handler, data);
    expect(record.currentStation && record.egoShip && record.specialAgents, 'Incomplete RMS load');
    expect(record.blueprints.length === blueprintCount, 'Restored blueprint count');
    expect(record.achievements.length === 37, 'Legacy medal array');
    restore(record);
    var bytes = write.invoke(handler);
    var restored = read.invoke(handler, bytes);
    expect(restored.currentStation.getId() === record.currentStation.getId(), 'Station changed');
    expect(restored.egoShip.getIndex() === record.egoShip.getIndex(), 'Player ship changed');
    expect(restored.credits === record.credits, 'Balance changed from ' + record.credits + ' to ' + restored.credits);
    // Nashorn can wrap Java longs as distinct objects. Compare their exact decimal values.
    expect(String(restored.playTime) === String(record.playTime), 'Play time changed from ' + record.playTime + ' to ' + restored.playTime);
    expect(restored.blueprints.length === blueprintCount, 'Round-trip blueprint count');
    restore(restored);
    expect(Arrays.equals(bytes, write.invoke(handler)), 'RMS serialization is unstable');
    print('PASS: RMS loaded and reserialized in memory, ' + data.length + ' -> ' + bytes.length +
          ' bytes, ' + blueprintCount + ' blueprints, identical to input: ' + Arrays.equals(data, bytes));
}

checkClasses();
// On a desktop JVM, java.lang.Class is loaded by the bootstrap loader.
// Resolve game resources through the same loader as the tested JAR.
var resourceClass = FileRead.class.getDeclaredField('varClass');
resourceClass.setAccessible(true);
resourceClass.set(null, FileRead.class);
GlobalStatus.random = new java.util.Random(1);
Globals.OnInitialize();
checkTables();
checkSave();
