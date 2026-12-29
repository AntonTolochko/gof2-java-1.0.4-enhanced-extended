// Run in a fresh headless JDK 8 VM with the Enhanced classpath from CheckGame.js.
var FileRead = Java.type('GoF2.FileRead'), Globals = Java.type('GoF2.Globals');
var Galaxy = Java.type('GoF2.Galaxy'), Status = Java.type('GoF2.Status');
var GlobalStatus = Java.type('AE.GlobalStatus'), Generator = Java.type('GoF2.Generator');
var Agent = Java.type('GoF2.Agent');
function expect(condition, message) { if (!condition) throw new Error(message); }
var resourceClass = FileRead.class.getDeclaredField('varClass');
resourceClass.setAccessible(true);
resourceClass.set(null, FileRead.class);
GlobalStatus.random = new java.util.Random(1);
Globals.OnInitialize();
Status.startNewGame();
function jobs(stationId, stage) {
    var station = Galaxy.getStation(stationId);
    Status.setCurrentCampaignMission(stage);
    Status.setCurrentStation_andInitSystem_(station);
    var system = Status.getSystem();
    var agent = new Agent(-1, 'Test', stationId, system.getId(), system.getRace(), true, -1, -1, -1);
    var jobs = [], generator = new Generator();
    GlobalStatus.random.setSeed(431);
    for (var i = 0; i < 10; i++) {
        var job = generator.createFreelanceMission(agent);
        jobs.push(job.getType() + '/' + job.getTargetStation() + '/' + job.getReward());
    }
    return jobs.join(',');
}

var systems = Galaxy.getSystems();
if (systems.length === 22 && Galaxy.getVisitedStations().length === 100) {
    var drinks = Java.type('GoF2.ModConfig').class.getDeclaredField('SYSTEM_DRINK');
    drinks.setAccessible(true);
    var stock = drinks.get(null);
    for (var i = 0; i < systems.length; i++) {
        expect(stock[i] === Java.type('GoF2.ModConfig').DRINK_IDS[i] &&
               Java.type('GoF2.Item').isDrink(stock[i]), 'Regional drink ' + i);
    }
    // Recorded with the original generator using the same seed. No extra
    // random draws are allowed on either side of the opening campaign.
    expect(jobs(78, 4) === '0/75/2250,7/75/1600,11/77/2150,12/78/2800,11/76/3350,4/77/2800,4/76/2250,0/77/2250,7/78/1600,4/77/2250',
           'Mido job sequence changed');
    expect(jobs(41, 32) === '9/40/5300,2/41/6100,4/44/3350,6/41/3900,12/41/2800,7/41/1600,11/42/3350,7/43/4650,1/36/5050,10/42/5550',
           'Ordinary job sequence changed');
}

// Exercise the real departure code with an already visited station. A new
// inventory would reseed the random number generator with the current time.
Status.setPlayingTime(1);
Status.setCurrentCampaignMission(32);
var cached = Galaxy.getStation(41);
Status.setLastVisitedStations(Java.to([cached, null, null], 'GoF2.Station[]'));
function moveWormhole() {
    Status.wormHoleTick = 10;
    Status.departStation(cached);
    expect(Status.wormHoleTick === 0, 'Wormhole update skipped');
    return Status.wormholeSystem + '/' + Status.wormholeStation;
}
if (systems.length === 22 && Galaxy.getVisitedStations().length === 100) {
    GlobalStatus.random.setSeed(431);
    var moves = [];
    for (var i = 0; i < 10; i++) moves.push(moveWormhole());
    expect(moves.join(',') === '19/95,20/58,4/22,3/19,11/55,4/24,8/42,17/86,11/56,2/32' &&
           GlobalStatus.random.nextInt() === -582756809, 'Wormhole sequence changed');

    // Aquila and Union have a gate to each other, but neither can be reached from Y'mirr.
    var visible = Status.getVisibleSystems();
    java.util.Arrays.fill(visible, false);
    visible[10] = true;
    var local = jobs(51, 32);
    expect(local.indexOf('/50/') >= 0, 'Isolated systems must keep local destinations');
    visible[7] = visible[11] = true;
    expect(jobs(51, 32) === local, 'Disconnected pair changed local jobs');

    // Buntta -> Behen -> Weymire -> Union -> Aquila. Seed 431 selects station 36 in Aquila.
    visible[8] = visible[2] = true;
    expect(jobs(41, 32).indexOf('/36/') < 0, 'Job route crossed hidden Weymire');
    Status.setSystemVisibility(9, true);
    expect(jobs(41, 32).indexOf('/36/') >= 0, 'Job route missing after discovering Weymire');
}

// In-memory edge cases only. The test never opens an RMS store.
java.util.Arrays.fill(Status.getVisibleSystems(), false);
Status.getVisibleSystems()[10] = Status.getVisibleSystems()[15] = true;
Status.wormholeSystem = 8;
Status.wormholeStation = 41;
expect(moveWormhole() === '8/41', 'Wormhole moved with only Ymirr and Mido visible');
Status.getVisibleSystems()[6] = true;
Status.setFreelanceMission(new (Java.type('GoF2.Mission'))(4, 0, 41));
expect(moveWormhole() === '8/41', 'Active mission must retain its wormhole');
Status.getVisibleSystems()[10] = Status.getVisibleSystems()[15] = false;
for each (var job in jobs(10, 4).split(',')) {
    expect(job.indexOf('12/10/') === 0, 'No valid station should produce a local job');
}

// Exhaust the normal planet band around a central star. The remaining
// planets of a ten-station system must fit outside the band.
var sector = Java.type('GoF2.StarSystem').class.getDeclaredMethod('distantPlanetSector',
             Java.type('boolean[]').class, java.lang.Integer.TYPE);
sector.setAccessible(true);
for (var sun = 0; sun < 24; sun++) {
    var occupied = new (Java.type('boolean[]'))(24);
    occupied[sun] = true;
    for (var n = 0; n < 10; n++) {
        var slot = sector.invoke(null, occupied, java.lang.Integer.valueOf(sun));
        expect(!occupied[slot] && Math.abs(slot - sun) > 2, 'Invalid planet sector');
        expect(n >= 6 || (slot >= 7 && slot <= 17), 'Left original band too soon');
        occupied[slot] = true;
    }
}

var SolarSystem = Java.type('GoF2.SolarSystem');
function at(id, x, y) {
    return new SolarSystem(id, 'Test', 1, true, 0, x, y, 0, -1, 0, Java.to([1,1,1], 'int[]'),
                           systems[id].getStations(), null, null);
}
var here = Status.getStation().getSystemIndex();
for (var i = 0; i < systems.length; i++) systems[i] = at(i, 100, 100);
systems[here] = at(here, 0, 0);
var ore = Galaxy.getAsteroidProbabilities(Status.getStation());
expect(ore[1] === 50 && ore[3] === 0, 'Remote system needs one mineable ore');
print('PASS: freelance jobs, wormholes, planet sectors and remote asteroid fields');
