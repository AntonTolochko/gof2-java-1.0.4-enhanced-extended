// Shared screen setup for one Enhanced test per headless JVM. No MIDlet or RMS store.
load('tests/HeadlessImages.js');
var GlobalStatus = Java.type('AE.GlobalStatus'), Globals = Java.type('GoF2.Globals');
var Status = Java.type('GoF2.Status'), Font = Java.type('AE.PaintCanvas.Font');

function check(ok, label) { if (!ok) throw new Error(label); }
function field(object, name) {
    var f = object.getClass().getDeclaredField(name);
    f.setAccessible(true);
    return f;
}
function read(object, name) { return field(object, name).get(object); }

// Render both states of each label independently of the game's tab order.
// At 640 x 320 the selected label sits on the striped window background.
function tabRowCheck(screen, names, centers) {
    var Layout = Java.type('GoF2.Layout'), Ints = Java.type('int[]');
    function pixels(x) {
        var rgb = new Ints(96 * 11);
        screen.getRGB(rgb, 0, 96, x - 48, 17, 96, 11);
        return rgb;
    }
    function labels(font) {
        return names.map(function(name, i) {
            Font.drawString(name, centers[i], 16, font, 24);
            return pixels(centers[i]);
        });
    }
    Layout.drawFilledTitleBarWindow(null, 1, 1, 637, 302);
    var selected = labels(2);
    GlobalStatus.graphics.setColor(Layout.uiInactiveInnerLabelColor);
    GlobalStatus.graphics.fillRect(1, 15, 637, 14);
    var inactive = labels(1);
    return function(active) {
        names.forEach(function(name, i) {
            var expected = i === active ? selected[i] : inactive[i];
            check(java.util.Arrays.equals(pixels(centers[i]), expected),
                  'Tab label ' + name + ' at position ' + i + ' with ' + names[active] + ' selected');
        });
    };
}

function withGameScreen(run) {
    var jar = new java.io.File(Globals.class.getProtectionDomain().getCodeSource().getLocation().toURI());
    Emulator.midletJarPath = jar.getAbsolutePath();
    Emulator.midletJar = new (Java.type('org.apache.tools.zip.ZipFile'))(jar);
    try {
        GlobalStatus.random = new java.util.Random(1);
        GlobalStatus.screenWidth = 640;
        GlobalStatus.screenHeight = 320;
        GlobalStatus.gameText = new (Java.type('GoF2.GameText'))();
        GlobalStatus.gameText.setLanguage(6);
        var screen = Java.type('javax.microedition.lcdui.Image').createImage(640, 320);
        GlobalStatus.graphics = screen.getGraphics();
        Font.setGraphics(GlobalStatus.graphics);
        ['w', 'g', 'r'].forEach(function (file, id) {
            Font.addCharMap('/data/interface/font_' + file + '.png', id, 15, 16);
            Font.setSymMapSpacing(0, id);
            Font.setSpacingY(11, id);
            Font.setSymMapSetOffsetY(-2, id);
        });
        Java.type('GoF2.Layout').OnInitialize();
        Globals.OnInitialize();
        Status.startNewGame();
        run(screen);
    } finally {
        Emulator.midletJar.close();
    }
}
