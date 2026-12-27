// Run in a fresh headless JDK 8 VM with Enhanced, KEmulator nnx64 and SWT on the classpath.
// Supply the emulator's image factory without opening a display.
var Frontend = Java.type('emulator.ui.IEmulatorFrontend');
var Awt = Java.type('emulator.graphics2D.awt.ImageAWT');
var Emulator = Java.type('emulator.Emulator');
var frontend = new Frontend({
    newFont: function() { return new (Java.type('emulator.graphics2D.awt.FontAWT'))('Dialog', 0, 12, false); },
    newImage: function(w, h, alpha, color) {
        return h === undefined ? new Awt(w) : new Awt(w, h, alpha, color || 0);
    }
});
Java.from(Emulator.class.getDeclaredFields()).forEach(function(f) {
    if (f.getType() === Frontend.class) {
        f.setAccessible(true);
        f.set(null, frontend);
    }
});
var icons = Java.type('AE.PaintCanvas.ItemIcons');
var config = Java.type('GoF2.ModConfig');
var Image = Java.type('javax.microedition.lcdui.Image');
var factory = Java.type('AE.PaintCanvas.ImageFactory');
var status = Java.type('AE.GlobalStatus');
var cache = icons.class.getDeclaredField('cache');
cache.setAccessible(true);
var slots = cache.get(null);
var arrays = Java.type('java.util.Arrays');
var ints = Java.type('int[]');
var before = Image.createImage(100, 40), after = Image.createImage(100, 40);
var a = new ints(4000), b = new ints(4000);
var frames = Java.type('AE.AEFile').loadImage('/data/interface/item_types.png', true);
status.graphics = after.getGraphics();
var g = before.getGraphics();
function compare(id, anchor) {
    before.getRGB(a, 0, 100, 0, 0, 100, 40);
    after.getRGB(b, 0, 100, 0, 0, 100, 40);
    if (!arrays.equals(a, b)) throw 'Rendering mismatch: ' + id + ', anchor ' + anchor;
}
load('tools/ItemCatalog.js');
var rows = ItemCatalog.compile(ItemCatalog.load('data/items'), true, 1);
rows.forEach(function(row, id) {
    if (slots[id] !== null) throw 'Eager load: ' + id;
    if (String(config.itemIconPath(id)) !== '/data/items/' + row.icon) throw 'Wrong icon: ' + id;
    var icon = icons.get(id);
    if (icons.get(id) !== icon || icon.getWidth() !== 37 || icon.getHeight() !== 15) throw 'Cache: ' + id;
    [36, 40, 3, 24].forEach(function(anchor) {
        g.fillRect(0, 0, 100, 40);
        status.graphics.fillRect(0, 0, 100, 40);
        var offset = (anchor & 4) ? -3 : (anchor & 8) ? 3 : 0;
        g.drawRegion(icon, 0, 0, 37, 15, 0, 50 + offset, 20, anchor);
        factory.drawItemFrameless(id, 50, 20, anchor);
        compare(id, anchor);
    });
    g.drawRegion(frames, 0, 0, 37, 15, 0, 10, 20, 6);
    g.drawRegion(icon, 0, 0, 37, 15, 0, 10, 20, 6);
    factory.drawWideItem(id, 0, frames, 10, 20, 6);
    compare(id, 6);
});
print('PASS: lazy loading, reuse and five draw positions for ' + rows.length + ' Enhanced icons');

var sprite = javax.imageio.ImageIO.read(new java.io.File('assets/stock/data/interface/ships.png'));
var shipFrames = Java.type('AE.AEFile').loadImage('/data/interface/ships_color.png', true);
World.keys.ships.forEach(function(key, id) {
    var icon = icons.ship(id);
    if (icons.ship(id) !== icon || String(config.shipIconPath(id)) !== '/data/ships/' + key + '.png')
        throw 'Ship cache or key: ' + key;
    var rgb = sprite.getRGB(id * 31, 0, 31, 15, null, 0, 31);
    var original = Image.createRGBImage(rgb, 31, 15, true);
    [0,2,1,8].forEach(function(race, frame) {
        g.fillRect(0, 0, 100, 40);
        status.graphics.fillRect(0, 0, 100, 40);
        g.drawRegion(shipFrames, frame * 31, 0, 31, 15, 0, 10, 20, 6);
        g.drawImage(original, 10, 20, 6);
        factory.drawShip(id, race, shipFrames, 10, 20);
        compare(key, 6);
    });
});
print('PASS: cached ship icons match all 37 atlas regions on all four frames');
