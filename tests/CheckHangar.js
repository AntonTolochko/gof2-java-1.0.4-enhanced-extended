// Enhanced Shop, driven through HangarWindow in a fresh headless JVM.
load('tests/HeadlessScreen.js');
var ItemIds = Java.type('GoF2.ItemIds');
var LEFT = 4, RIGHT = 32, DOWN = 64, FIRE = 256, BACK = 8192;

function saveBytes() {
    var serializer = java.lang.Class.forName('GoF2.SaveSerializer');
    var ctor = serializer.getDeclaredConstructor();
    var encode = serializer.getDeclaredMethod('encode');
    ctor.setAccessible(true);
    encode.setAccessible(true);
    return encode.invoke(ctor.newInstance());
}

function quantity(items, id) {
    var count = 0;
    if (items) {
        for each (var item in items) {
            if (item && item.getIndex() === id) count += item.getAmount();
        }
    }
    return count;
}

withGameScreen(function() {
    var gold = Globals.getItems()[ItemIds.GOLD], iron = Globals.getItems()[ItemIds.IRON];
    var station = Status.getStation(), ship = Status.getShip();
    // Different quantities expose a swapped field. Iron makes the load differ from the gold count.
    ship.setCargo(Java.to([gold.makeItem(3), iron.makeItem(4)], 'GoF2.Item[]'));
    station.setShopItems(Java.to([gold.makeItem(2)], 'GoF2.Item[]'));
    station.setShopShips(null);
    GlobalStatus.buyingHelpShown = true;

    // Keep an unrelated partially supplied plan in the save compared after each cancellation.
    var drive = Java.from(Status.getBluePrints()).filter(function(plan) {
        return plan.getIndex() === ItemIds.KHADOR_DRIVE;
    })[0];
    check(drive, 'Missing Khador Drive plan');
    drive.unlock();
    drive.startProduction(Globals.getItems()[ItemIds.VOID_ESSENCE].makeItem(), 1, station.getId());

    var hangar = new (Java.type('Main.HangarWindow'))();
    hangar.initialize();
    var list = read(hangar, 'list');
    check(hangar.getCurrentTab() === 1, 'Expected Shop on entry');
    if (list.getSelectedItem().getIndex() !== ItemIds.GOLD) hangar.handleKeyPressed(DOWN);
    // Nashorn resolves row.item to isItem(), so read the Item field explicitly.
    var tradeItem = read(list.getSelectedItem(), 'item');
    check(tradeItem && tradeItem.getIndex() === ItemIds.GOLD, 'Gold missing from Shop');
    var unitPrice = tradeItem.getSinglePrice();
    check(unitPrice > 0, 'Gold must have a positive price');
    Status.setCredits(3 * unitPrice);
    var before = saveBytes();

    // Net units bought since entering Shop quantity selection. Sales are negative.
    function checkState(step, bought, trading) {
        var item = read(list.getSelectedItem(), 'item');
        check(list.isTrading() === trading && !list.popupOpen, step + ' trading mode');
        check(hangar.getCurrentTab() === 1 && item && item.getIndex() === ItemIds.GOLD, step + ' selection');
        check(item.getStationAmount() === 2 - bought && item.getAmount() === 3 + bought, step + ' Shop quantities');
        check(item.getBlueprintAmount() === 0, step + ' pending transfer');
        check(Status.getCredits() === (3 - bought) * unitPrice, step + ' credits');
        check(read(list, 'shipLoad') === 7 + bought, step + ' displayed load');
        check(Status.getShip().getCurrentLoad() === 7 && quantity(Status.getShip().getCargo(), ItemIds.GOLD) === 3 &&
              quantity(Status.getShip().getCargo(), ItemIds.IRON) === 4, step + ' committed cargo');
        check(drive.getCurrentAmount(ItemIds.VOID_ESSENCE) === 1, step + ' production progress');
        check(quantity(Status.getStation().getShopItems(), ItemIds.GOLD) === 2, step + ' committed stock');
    }

    function cancelTrade(label, presses) {
        checkState(label + ' before', 0, false);
        hangar.handleKeyPressed(FIRE);
        checkState(label + ' entered', 0, true);
        presses.forEach(function(press, i) {
            hangar.handleKeyPressed(press[0]);
            checkState(label + ' press ' + (i + 1), press[1], true);
        });
        check(hangar.handleKeyPressed(BACK), label + ' Back left the Hangar');
        checkState(label + ' cancelled', 0, false);
        check(java.util.Arrays.equals(before, saveBytes()), label + ' changed the in-memory save');
    }

    // Each pair specifies the key and expected net purchase after that press.
    cancelTrade('buy', [[RIGHT, 1], [RIGHT, 2], [RIGHT, 2]]);
    cancelTrade('sell', [[LEFT, -1], [LEFT, -2], [LEFT, -3], [LEFT, -3]]);
    cancelTrade('reverse', [[RIGHT, 1], [LEFT, 0], [LEFT, -1]]);
    print('PASS: Shop purchase and sale previews, cancellation, production progress and identical save bytes');
});
