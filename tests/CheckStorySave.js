// Enhanced, in a fresh VM with the CheckGame.js classpath. No RMS store is opened.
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
    check(java.nio.ByteBuffer.wrap(bytes).getInt(4) === 2, 'expected G2SV v2');
    digest.update(bytes);
    var record = read.invoke(handler, bytes);
    check(record.currentCampaignMissionIndex === id && record.currentStation, 'restore');
    check(fields(record.storyMission) === fields(Status.getCampaignMission()), 'campaign payload');
    check(fields(record.freelanceMission) === fields(Status.getFreelanceMission()), 'freelance payload');

    // Replay the mission restoration calls from OptionsWindow, then advance from that save.
    Status.setCurrentCampaignMission(record.currentCampaignMissionIndex);
    Status.setFreelanceMission(record.freelanceMission);
    Status.startStoryMission(record.storyMission);
    check(java.util.Arrays.equals(bytes, write.invoke(handler)), 'round trip');
    if (id === 45) break;
    if (id === 9) Status.getShip().setEquipment(Globals.getItems()[90].makeItem(), 0);
    if (id === 24) Status.getShip().addCargo(Globals.getItems()[131].makeItem(1));
    if (id === 32) Status.getShip().addCargo(Globals.getItems()[175].makeItem(5));
    Status.nextCampaignMission();
}
check(legacy === 46, 'missing released stages');
var hash = String(new java.math.BigInteger(1, digest.digest()).toString(16));
// Golden digest of all 46 in-memory G2SV v2 saves on catalog-fixes 2cfa9e6.
if (!added) check(hash === 'f41907a9fe552135ae0b929907669cd5573cb224fd1ff481282c5a6449811160',
                  'G2SV v2 serialized bytes changed');
print('PASS: G2SV v2 stage keys and both mission slots for ' + legacy + ' V3 stages and ' + added + ' additions');
