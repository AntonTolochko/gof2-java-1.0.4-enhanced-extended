// In-memory ModStation and Dialogue events. No screen, MIDlet or RecordStore.
load('tests/HeadlessImages.js');
var GlobalStatus = Java.type('AE.GlobalStatus'), Globals = Java.type('GoF2.Globals');
var Galaxy = Java.type('GoF2.Galaxy'), Status = Java.type('GoF2.Status');
var Font = Java.type('AE.PaintCanvas.Font'), Dialogue = Java.type('GoF2.Dialogue');
GlobalStatus.random = new java.util.Random(1);
GlobalStatus.screenWidth = 640;
GlobalStatus.screenHeight = 320;
GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
GlobalStatus.gameText.setLanguage(6);
GlobalStatus.soundManager = new (Java.type('AE.SoundManager'))();
GlobalStatus.sfxOn = false;
GlobalStatus.graphics = Java.type('javax.microedition.lcdui.Image').createImage(640, 320).getGraphics();
Font.setGraphics(GlobalStatus.graphics);
Font.addCharMap('/data/interface/font_w.png', 0, 15, 16);
Font.addCharMap('/data/interface/font_g.png', 1, 15, 16);
Globals.OnInitialize();
Status.startNewGame();
var station = new (Java.type('Main.ModStation'))();
function field(name) {
    var f = station.getClass().getDeclaredField(name);
    f.setAccessible(true);
    return f;
}
field('loaded').setBoolean(station, true);
field('loadingTick').setLong(station, 6001);
function check(ok, label) { if (!ok) throw new Error(label); }
function finish(id) {
    check(Status.getCurrentCampaignMission() === id, 'wrong stage ' + id);
    var mission = Status.getCampaignMission();
    check(Status.missionCompleted_(true, 0) === mission, 'objective ' + id);
    var credits = Status.getCredits();
    field('activeMission__').set(station, mission);
    field('dialogue').set(station, new Dialogue(mission, null, 1));
    var open = field('missionMsgOpen');
    open.setBoolean(station, true);
    for (var n = 0; open.getBoolean(station) && n < 100; n++) station.handleKeystate(16384);
    check(!open.getBoolean(station) && Status.getCurrentCampaignMission() !== id, 'advance ' + id);
    check(Status.getCredits() === credits + mission.getReward(), 'reward ' + id);
}
Status.setCurrentCampaignMission(22);
Status.nextCampaignMission();
Status.setCurrentStation_andInitSystem_(Galaxy.getStation(10));
finish(23);
check(Status.getCurrentCampaignMission() === 24 && Status.getCredits() === 20000, 'Thynome');
Status.setCurrentCampaignMission(30);
Status.nextCampaignMission();
Status.setCurrentStation_andInitSystem_(Galaxy.getStation(98));
finish(31);
check(Status.getCredits() === 50000, 'Alioth');
if (arguments[0] === 'fixture') {
    Status.setCurrentStation_andInitSystem_(Galaxy.getStation(55));
    finish(48);
    var cargo = Status.getShip();
    cargo.addCargo(Globals.getItems()[164].makeItem(49));
    check(!Status.missionCompleted_(true, 0), 'early delivery');
    cargo.addCargo(Globals.getItems()[164].makeItem(1));
    check(!Status.getBluePrints()[13].unlocked, 'early blueprint');
    finish(47);
    check(Status.getBluePrints()[13].unlocked && !cargo.getCurrentLoad() && Status.getCredits() === 51276, 'delivery and rewards');
    Status.incMissionCount();
    check(!Status.missionCompleted_(true, 0), 'early jobs');
    Status.incMissionCount();
    finish(46);
    check(Status.getCurrentCampaignMission() === 49, 'fight');
    print('PASS: extra dock, delivery (49/50 crystals), blueprint, two jobs, ' + Status.getCredits());
    // Battle completion is exercised by CheckStoryEncounters.
    Status.nextCampaignMission();
}
Status.setCurrentStation_andInitSystem_(Galaxy.getStation(10));
finish(32);
var cargo = Status.getShip();
cargo.addCargo(Globals.getItems()[175].makeItem(4));
check(!Status.missionCompleted_(true, 0), 'early turn-in');
cargo.addCargo(Globals.getItems()[175].makeItem(1));
finish(33);
check(Status.getCurrentCampaignMission() === 34 && Status.getBluePrints()[10].unlocked &&
      Status.getBluePrints()[10].getTotalAmount(175) === 5 && !cargo.getCurrentLoad(), 'Khador hand-in');
print('PASS: ModStation success pages, 20000 + 30000 credits and exact Khador hand-in');
