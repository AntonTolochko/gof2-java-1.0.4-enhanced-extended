// Enhanced, in a fresh VM with the CheckGame.js classpath. No RMS store is opened.
var mode = arguments.length ? arguments[0] : 'base';
if (['base', 'fixture', 'current'].indexOf(mode) < 0 || arguments.length > (mode === 'current' ? 2 : 1))
    throw 'Expected base, fixture or current [mission-directory]';
var FileRead = Java.type('GoF2.FileRead'), Status = Java.type('GoF2.Status');
var Globals = Java.type('GoF2.Globals'), Mission = Java.type('GoF2.Mission');
var serializer = java.lang.Class.forName('GoF2.SaveSerializer');
var ctor = serializer.getDeclaredConstructor();
ctor.setAccessible(true);
var handler = ctor.newInstance();
var loader = FileRead.class.getDeclaredField('varClass');
loader.setAccessible(true);
loader.set(null, FileRead.class);
Java.type('AE.GlobalStatus').random = new java.util.Random(1);
Globals.OnInitialize();
Status.startNewGame();
Status.setMissionCount(5);
Status.setLastVisitedStations(new (Java.type('GoF2.Station[]'))(3));
Status.setFreelanceMission(new Mission(11, 'Client', null, 2, 932, 41, 5));

var write = serializer.getDeclaredMethod('encode');
var read = serializer.getDeclaredMethod('decode', Java.type('byte[]').class);
write.setAccessible(true);
read.setAccessible(true);
var digest = java.security.MessageDigest.getInstance('SHA-256');
var seen = [], legacy = 0, added = 0;
if (mode === 'base') {
    // Reproduce the original 46 v3 inputs alongside new games with the corrected seller.
    var oldDigest = java.security.MessageDigest.getInstance('SHA-256');
    var oldSeller = FileRead.loadAgents()[1];
    var oldSystem = oldSeller.getClass().getDeclaredField('systemId');
    oldSystem.setAccessible(true);
    oldSystem.setInt(oldSeller, Java.type('GoF2.SystemIds').BEHEN);
}

function check(ok, label) { if (!ok) throw new Error('Stage ' + id + ': ' + label); }
function fields(m) {
    return [m.getType(), m.getTargetStation(), m.getReward(), m.getBonus(), m.getCommodityIndex(),
            m.getCommodityAmount_(), m.getStatusValue_(), m.isVisible(), m.isCampaignMission()].join('/');
}
for (;;) {
    var id = Status.getCurrentCampaignMission();
    check(id >= 0 && id !== 127 && !seen[id], 'invalid or repeated ID');
    seen[id] = true;
    if (id <= 45) check(legacy++ === id, 'V3 order');
    else added++;
    check(Status.getStoryProgress() === legacy - 1, 'wrong unlock milestone');
    check(Status.gameWon() === (id === 45), 'completion flag');
    var mission = Status.getCampaignMission();
    if (id > 45 && [15,18,22,24].indexOf(mission.getType()) >= 0)
        check(!mission.blocksDocking(), 'objective prevents docking');
    var bytes = write.invoke(handler);
    check(java.nio.ByteBuffer.wrap(bytes).getInt(4) === 3, 'expected G2SV v3');
    digest.update(bytes);
    if (mode === 'base') {
        var agents = Status.getSpecialAgents(), seller = agents[1];
        agents[1] = oldSeller;
        var oldBytes = write.invoke(handler);
        oldDigest.update(oldBytes);
        agents[1] = read.invoke(handler, oldBytes).specialAgents[1];
        check(java.util.Arrays.equals(bytes, write.invoke(handler)), 'Taygete seller migration');
        agents[1] = seller;
    }
    var record = read.invoke(handler, bytes);
    check(record.currentCampaignMissionIndex === id && record.currentStation, 'restore');
    check(fields(record.storyMission) === fields(Status.getCampaignMission()), 'campaign payload');
    check(fields(record.freelanceMission) === fields(Status.getFreelanceMission()), 'freelance payload');

    // Replay the mission restoration calls from OptionsWindow, then advance from that save.
    Status.setCurrentCampaignMission(record.currentCampaignMissionIndex);
    Status.setFreelanceMission(record.freelanceMission);
    Status.startStoryMission(record.storyMission);
    check(java.util.Arrays.equals(bytes, write.invoke(handler)), 'round trip');
    if (id === 45) {
        // A second advance after restoring the final stage must not pay the ending bonus again.
        Status.nextCampaignMission();
        check(Status.getCurrentCampaignMission() === id && Status.getCredits() === record.credits,
              'repeated terminal advance changed stage or credits');
        break;
    }
    if (id === 9) Status.getShip().setEquipment(Globals.getItems()[90].makeItem(), 0);
    if (id === 24) Status.getShip().addCargo(Globals.getItems()[131].makeItem(1));
    if (id === 32) Status.getShip().addCargo(Globals.getItems()[175].makeItem(5));
    Status.nextCampaignMission();
}
check(legacy === 46, 'missing released stages');
if (mode === 'current') {
    var file = java.nio.file.Paths.get(arguments[1] || 'data/missions', 'ids.json');
    var extras = JSON.parse(String(new java.lang.String(java.nio.file.Files.readAllBytes(file), 'UTF-8')));
    check(Array.isArray(extras) && added === extras.length, 'stage count differs from ids.json');
    var keys = Java.type('GoF2.StoryStage').class.getDeclaredField('keys');
    keys.setAccessible(true);
    check(Java.from(keys.get(null)).slice(legacy).join(',') === extras.join(','), 'extra stage keys differ from ids.json');
} else if (mode === 'fixture') {
    check(added === 4, 'expected four temporary stages');
} else {
    // Golden digest of all 46 in-memory G2SV v3 saves with keyed medals.
    check(added === 0, 'expected the unextended V3 route');
    var hash = String(new java.math.BigInteger(1, digest.digest()).toString(16));
    check(hash === 'dffbca4f728a924bbbcc7566d848a110fa0dc1860070dae1a7085ba6aaa16ba2',
          'G2SV v3 serialized bytes changed');
    var oldHash = String(new java.math.BigInteger(1, oldDigest.digest()).toString(16));
    check(oldHash === '3ae8248f32aad9051de1e8e6e22633eb91eff9fa7fd6eda84ca3edd1ec11f18f',
          'Original G2SV v3 serialized bytes changed');
}
print('PASS: G2SV v3 stage keys and both mission slots for ' + legacy + ' V3 stages and ' + added + ' additions');
