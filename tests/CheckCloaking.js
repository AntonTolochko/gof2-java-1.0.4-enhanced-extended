// Enhanced flight timers and Info in a fresh headless JVM. No MIDlet, input or RMS.
load('tests/HeadlessScreen.js');
var Item = Java.type('GoF2.Item'), ItemIds = Java.type('GoF2.ItemIds');

function checkInfo(cloak, durationMs, rechargeMs, name) {
    var info = new (Java.type('Main.ListItemWindow'))();
    info.setup(new (Java.type('GoF2.ListItem'))(cloak), null, null, false);
    var labels = String(read(read(info, 'textBox'), 'rawText')).split('\n');
    var values = String(read(read(info, 'highlightedText'), 'rawText')).split('\n');
    check(values[labels.indexOf('Effect')] === durationMs + 'ms' &&
          values[labels.indexOf('Recharge time')] === rechargeMs + 'ms',
          name + ' Info: ' + labels + ' / ' + values);
}

function equip(cloak) {
    var ship = Globals.getShips()[Java.type('GoF2.ShipIds').PHANTOM].cloneBase();
    ship.setEquipment(cloak, 0);
    Status.setShip(ship);
    var player = new (Java.type('GoF2.Player'))(1200, 100, 0, 0, 0);
    var pilot = new (Java.type('GoF2.PlayerEgo'))(player);
    pilot.setShip(ship.getIndex(), ship.getRace());
    pilot.setCollide(false);
    var camera = Java.type('AE.Camera').create(640, 320, 750, 500, 32000);
    GlobalStatus.renderer.setActiveCamera(camera);
    pilot.setCamControllers(new (Java.type('AE.TargetFollowCamera'))(pilot.shipGrandGroup_, camera), null);
    return pilot;
}

function advance(pilot, elapsedMs) {
    // Use ordinary flight frames and land exactly on the requested boundary.
    while (elapsedMs > 0) {
        var frameMs = Math.min(20, elapsedMs);
        pilot.update(frameMs, null, null, null, 0);
        elapsedMs -= frameMs;
    }
}

function checkDevice(id, durationMs, rechargeMs) {
    var name = String(Globals.getItemName(id));
    var cloak = Globals.getItems()[id].makeItem();
    check(cloak.getAttribute(Item.ATTR_CLOAK_DURATION_MS) === durationMs &&
          cloak.getAttribute(Item.ATTR_CLOAK_RECHARGE_MS) === rechargeMs, name + ' attributes');
    checkInfo(cloak, durationMs, rechargeMs, name);
    var pilot = equip(cloak);
    check(pilot.isCloakPresent() && pilot.isCloakReady(), name + ' equipped');

    function state(label, active, ready) {
        check(pilot.isCloaked() === active && pilot.player.hidden === active &&
              pilot.isCloakReady() === ready, name + ' ' + label);
    }

    function recharge(path) {
        state(path + ' shutdown', false, false);
        check(!pilot.toggleCloaking_(), name + ' reactivated immediately after ' + path);
        advance(pilot, rechargeMs - 1);
        state(path + ' before recharge limit', false, false);
        advance(pilot, 1);
        state(path + ' at recharge limit', false, false);
        check(!pilot.toggleCloaking_(), name + ' reactivated at recharge limit after ' + path);
        advance(pilot, 1);
        state(path + ' past recharge limit', false, true);
        check(pilot.toggleCloaking_(), name + ' failed to reactivate after ' + path);
        state(path + ' reactivated', true, false);
    }

    check(pilot.toggleCloaking_(), name + ' initial activation');
    // Quarter duration is 10 seconds for Shadow Ninja. Early shutdown still needs a full recharge.
    advance(pilot, durationMs / 4);
    state('before manual shutdown', true, false);
    check(!pilot.toggleCloaking_(), name + ' manual shutdown');
    recharge('manual');

    advance(pilot, durationMs - 1);
    state('before duration limit', true, false);
    advance(pilot, 1);
    state('at duration limit', true, false);
    advance(pilot, 1);
    recharge('automatic');
    print('PASS: ' + name + ' Info and flight, ' + durationMs + ' ms duration, ' +
          rechargeMs + ' ms recharge after manual shutdown and expiry');
}

withGameScreen(function() {
    Globals.buildResourceList();
    GlobalStatus.renderer = new (Java.type('AE.Renderer'))(null);
    checkDevice(ItemIds.SIGHT_SUPPRESSOR_II, 20000, 13500);
    checkDevice(ItemIds.UTOOL, 10000, 5000);
    checkDevice(ItemIds.YIN_CO_SHADOW_NINJA, 40000, 14500);
});
