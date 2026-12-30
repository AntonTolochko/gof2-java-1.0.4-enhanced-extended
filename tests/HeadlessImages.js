// Run in a fresh headless JDK 8 VM with Enhanced, KEmulator nnx64 and SWT on the classpath.
// Supply the emulator's image factory without opening a display.
var Frontend = Java.type('emulator.ui.IEmulatorFrontend');
var Awt = Java.type('emulator.graphics2D.awt.ImageAWT');
var Emulator = Java.type('emulator.Emulator');
// drawRGB uses the screen size when allocating its offscreen buffer.
var headlessScreen = new (Java.type('emulator.ui.IScreen'))({
    getWidth: function() { return Java.type('AE.GlobalStatus').screenWidth; },
    getHeight: function() { return Java.type('AE.GlobalStatus').screenHeight; }
});
var frontend = new Frontend({
    getScreen: function() { return headlessScreen; },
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
