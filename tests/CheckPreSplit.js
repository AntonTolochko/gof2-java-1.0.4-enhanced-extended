// Historical G2SV v3 inputs, read in a fresh desktop VM without a player profile.
var FileRead = Java.type('GoF2.FileRead'), Status = Java.type('GoF2.Status');
var Globals = Java.type('GoF2.Globals'), Galaxy = Java.type('GoF2.Galaxy');
var Items = Java.type('GoF2.ItemIds'), Stages = Java.type('GoF2.StoryStage');
var Stations = Java.type('GoF2.StationIds');
var loader = FileRead.class.getDeclaredField('varClass');
loader.setAccessible(true);
loader.set(null, FileRead.class);
Java.type('AE.GlobalStatus').random = new java.util.Random(1);
Globals.OnInitialize();

load('tests/SaveFixture.js');

function check(ok, label) { if (!ok) throw new Error(label); }
function plan(id) {
    for each (var p in Status.getBluePrints()) if (p.getIndex() === id) return p;
    throw new Error('Missing plan for item ' + id);
}

function fixture(name, hash, station, time, credits) {
    var path = java.nio.file.Paths.get('tests/fixtures', name + '.b64');
    var text = String(new java.lang.String(java.nio.file.Files.readAllBytes(path), 'US-ASCII'));
    var bytes = java.util.Base64.getDecoder().decode(text.replace(/[\r\n]/g, ''));
    var digest = java.security.MessageDigest.getInstance('SHA-256').digest(bytes);
    check(String(java.lang.String.format('%064x', new java.math.BigInteger(1, digest))) === hash, name + ' digest');
    var header = java.nio.ByteBuffer.wrap(bytes);
    check(header.getInt() === 0x47325356 && header.getInt() === 3, name + ' G2SV v3 header');

    Status.startNewGame();
    var summary = SaveFixture.preview(bytes);
    check(summary.stationName === Galaxy.getStation(station).getName() && Number(summary.playTime) === time,
          name + ' menu preview');
    SaveFixture.restore(bytes);
    var seller = Status.getSpecialAgents()[1];
    check(seller.getStationId() === Stations.TAYGETE && seller.getSystemId() === Java.type('GoF2.SystemIds').PAN &&
          seller.getSellBlueprintIndex() === Items.HNOOKK, name + ' Taygete seller system');
    check(Status.getStation().getId() === station && Status.getCredits() === credits &&
          Number(Status.getPlayingTime()) === time, name + ' player state');
    check(Status.getShip().getIndex() === Java.type('GoF2.ShipIds').PHANTOM, name + ' ship');
}

function checkDelivery(delivered) {
    var drive = plan(Items.KHADOR_DRIVE);
    check(drive.unlocked === delivered && drive.investedCredits === 0 && drive.timesProduced === 0 &&
          drive.getProductionStationId() === -1 && drive.getTotalAmount(Items.VOID_ESSENCE) === 5 &&
          drive.getCurrentAmount(Items.VOID_ESSENCE) === (delivered ? 5 : 0), 'Khador production credit');
    var cargo = Status.getShip().getCargo();
    function tons(id) {
        var count = 0;
        for each (var item in cargo) if (item && item.getIndex() === id) count += item.getAmount();
        return count;
    }
    check(tons(Items.VOID_CRYSTALS) === 50 && tons(Items.VOID_ESSENCE) === (delivered ? 0 : 4),
          'Khador cargo');
}

fixture('v3-khador', '0344b6c3691697425d6dfb12d3245242abddcaf1af5ef1b3835622cbb5e2c113',
        Stations.THYNOME, 123456, 234567);
check(!plan(Items.PARTICLE_SHIELD).unlocked && Status.getShip().getShield() === 0, 'Unacquired shield');
var mission = Status.getCampaignMission();
check(Status.getCurrentCampaignMission() === Stages.COLLECT_VOID_ESSENCE &&
      mission.getCommodityIndex() === Items.VOID_ESSENCE && mission.getCommodityAmount_() === 5,
      'Restored Khador objective');
check(Status.missionCompleted_(true, 0) === null, 'Four Void Essence accepted');
checkDelivery(false);
Status.getShip().addCargo(Globals.getItems()[Items.VOID_ESSENCE].makeItem(1));
check(Status.missionCompleted_(true, 0) === mission, 'Five Void Essence rejected');
Status.nextCampaignMission();
checkDelivery(true);
var next = Status.getCurrentCampaignMission();
check(next !== Stages.COLLECT_VOID_ESSENCE, 'Khador stage did not advance');
SaveFixture.reload();
check(Status.getCurrentCampaignMission() === next && Status.getCredits() === 234567, 'After delivery reload');
checkDelivery(true);
print('PASS: pre-split v3 Khador objective, five tons credited once, zero investment after reload');

fixture('v3-particle', 'caa19715866090746a1ba58308e0bd10714fac1102c17f05d2aa89c3e27f4103',
        Stations.KANE, 234567, 74567);
function checkParticle() {
    check(Status.getStation().getId() === Stations.KANE && Status.getCredits() === 74567, 'K\'ane balance');
    check(Status.getCurrentCampaignMission() === Stages.MEET_BRENT_AT_NEHMA, 'Post-Khador stage');
    checkDelivery(true);
    var shield = plan(Items.PARTICLE_SHIELD);
    check(shield.unlocked && shield.timesProduced === 1 && shield.getProductionStationId() === Stations.KANE &&
          shield.getCurrentAmount(Items.PURE_WUETERION) === 4 && shield.investedCredits === 7588,
          'Second Particle Shield production');
    var ship = Status.getShip();
    check(Java.from(ship.getEquipment()).some(function(item) { return item && item.getIndex() === Items.PARTICLE_SHIELD; }) &&
          ship.getShield() === 380 && ship.getShieldRegenTime() === 55000, 'Equipped Particle Shield');
}
checkParticle();
SaveFixture.reload();
checkParticle();
print('PASS: pre-split v3 Particle Shield equipment, production station and four supplied tons');
