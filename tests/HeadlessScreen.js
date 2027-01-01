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
