// Enhanced, in memory. Use the CheckGame classpath with a fresh headless JVM.
load('tests/HeadlessImages.js');
var GlobalStatus = Java.type('AE.GlobalStatus'), Globals = Java.type('GoF2.Globals');
var Status = Java.type('GoF2.Status'), Font = Java.type('AE.PaintCanvas.Font');
var MedalIds = Java.type('GoF2.MedalIds'), Achievements = Java.type('GoF2.Achievements');
var jar = new java.io.File(Globals.class.getProtectionDomain().getCodeSource().getLocation().toURI());
Emulator.midletJarPath = jar.getAbsolutePath();
Emulator.midletJar = new (Java.type('org.apache.tools.zip.ZipFile'))(jar);

function check(ok, label) { if (!ok) throw new Error(label); }
function field(object, name) {
    var f = object.getClass().getDeclaredField(name);
    f.setAccessible(true);
    return f;
}
function read(object, name) { return field(object, name).get(object); }

// Compare the Status portrait with Keith and the expected overlay on the same background.
function checkPortrait(glasses) {
    var factory = Java.type('AE.PaintCanvas.ImageFactory');
    var w = factory.faceWidth, h = factory.faceHeight;
    var x = read(panel, 'posX'), y = read(panel, 'scrollPos') + 22;
    var Ints = Java.type('int[]'), actual = new Ints(w * h), reference = new Ints(w * h);
    panel.init();
    Java.type('GoF2.Layout').drawBG();
    list.draw();
    factory.drawChar(factory.faceFromByteArray(Globals.CHAR_KEITH), x, y, 20);
    if (glasses) {
        var path = '/data/interface/faces/Brille_' + glasses + '.png';
        GlobalStatus.graphics.drawImage(Java.type('AE.AEFile').loadImage(path, true), x + 1, y + 1, 20);
    }
    screen.getRGB(reference, 0, w, x, y, w, h);
    panel.draw(0, 16);
    screen.getRGB(actual, 0, w, x, y, w, h);
    check(java.util.Arrays.equals(actual, reference), 'Status portrait with ' + (glasses || 'no glasses'));
}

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

    var panel = new (Java.type('Main.StatusPanel'))(), list = read(panel, 'statusWindows');
    checkPortrait(null);
    var station = new (Java.type('Main.ModStation'))();
    field(station, 'loaded').setBoolean(station, true);
    field(station, 'loadingTick').setLong(station, 6001);
    field(station, 'statusOpen').setBoolean(station, true);
    field(station, 'statusPanel').set(station, panel);
    station.handleKeystate(32);
    check(list.getCurrentTab() === 1 && read(station, 'helpMsgOpen'), 'first visit help');
    panel.draw(0, 16);
    read(station, 'help').drawInterupring_();
    station.handleKeystate(256);
    check(!read(station, 'helpMsgOpen') && !read(panel, 'infoMedal'), 'dismiss help only');

    station.handleKeystate(32);
    check(list.getCurrentTab() === 2 && !read(station, 'helpMsgOpen'), 'Medals to Statistics');
    panel.handleKeyPress(32);
    panel.handleKeyPress(256);
    panel.draw(0, 16);
    check(list.getCurrentTab() === 2 && !read(panel, 'infoMedal'), 'Statistics is last and has no medal Info');
    check(read(panel, 'scrollThumbSize') === 0, 'Statistics fits at 640 x 320');
    var labels = Java.from(read(panel, 'statsLeftColumn'));
    check(labels[0] == 'Level' && labels[1] == 'Playing time' && labels.join('|').indexOf('Stations visited') < 0,
          'Statistics starts with level and time, visits belong to Explorer');
    var elapsed = Status.getPlayingTime();
    Status.incPlayingTime(1000);
    panel.draw(0, 16);
    check(String(read(panel, 'statsRightColumn')[1]) === String(Java.type('AE.Time').timeToHMS(elapsed + 1000)), 'live clock');
    Status.setPlayingTime(elapsed);
    panel.handleKeyPress(4);
    check(list.getCurrentTab() === 1, 'Statistics to Medals');
    print('PASS: Status, Medals and Statistics navigation and live clock');

    var popup = new (Java.type('Main.NewMedalPopup'))(), names = Java.from(MedalIds.names);
    check(names.length === 5 && !Achievements.getMedals()[names.indexOf('Engineer')], 'new game medals');
    names.forEach(function (name, id) {
        check(String(list.getSelectedItem().label) === name, 'medal order ' + id);
        panel.handleKeyPress(id % 2 ? 256 : 16384);
        panel.draw(0, 16);
        var box = read(panel, 'infoMedal');
        check(box && String(read(box, 'rawText')) === String(Achievements.details(id)), 'Info ' + name);
        if (name === 'Engineer') {
            // Simulate more plans than fit at 640 x 320, without changing the catalog.
            box.setText(new Array(80).join('Another product\n') + 'Last product');
            var bottom = read(box, 'height') - Font.getTotalSpacingY(read(box, 'rows'));
            check(bottom < 0 && read(box, 'verticalBar'), 'scrollbar');
            panel.handleKeyPress(64);
            check(read(box, 'topPadding') === -Font.getFontSpacingY(), 'one line per tap');
            panel.draw(64, 50000);
            check(read(box, 'topPadding') === bottom, 'last product visible');
            panel.draw(2, 50000);
            check(read(box, 'topPadding') === 0, 'top bound');
            for (var i = 0; i < 5; i++) panel.draw(64, 2);
            check(read(box, 'topPadding') === -1, 'fast frames');
            panel.handleKeyPress(4);
            check(list.getCurrentTab() === 1 && String(list.getSelectedItem().label) === name, 'modal navigation');
            check(panel.handleKeyPress(8192) && !read(panel, 'infoMedal'), 'Back closes only Info');
            panel.handleKeyPress(256);
            check(read(read(panel, 'infoMedal'), 'topPadding') === 0, 'reset scroll');
        }
        check(panel.handleKeyPress(id % 2 ? 16384 : 256) && !read(panel, 'infoMedal'), 'close ' + name);
        popup.set(id);
        popup.draw();
        check(read(popup, 'medalImg').getFrame() === 1, 'gold icon');
        check(Java.from(read(popup, 'name')).join('').trim() === name, 'award ' + name);
        check(Java.from(read(popup, 'description')).join('').trim() === String(MedalIds.descriptions[id]), 'description ' + name);
        panel.handleKeyPress(64);
    });
    check(String(list.getSelectedItem().label) === names[0] && !panel.handleKeyPress(8192), 'wrap and exit');
    print('PASS: medal help, locked and earned Info, bounded scrolling and gold notifications at 640 x 320');

    station.handleKeystate(8192);
    panel.handleKeyPress(4);
    var notify = station.getClass().getDeclaredMethod('showMedalNotice');
    notify.setAccessible(true);
    Status.setCurrentCampaignMission(Java.type('GoF2.StoryStage').EPILOGUE);
    Status.nextCampaignMission();
    checkPortrait('schwarz');
    notify.invoke(station);
    check(read(station, 'medalMsgOpen') && !GlobalStatus.fanWingmenNoticeShown, 'Void Terror medal first');
    station.handleKeystate(256);
    notify.invoke(station);
    check(read(station, 'helpMsgOpen') && GlobalStatus.fanWingmenNoticeShown && !GlobalStatus.voidxNoticeShown,
          'Wingman hint after Void Terror alone');
    station.handleKeystate(256);
    notify.invoke(station);
    check(!read(station, 'helpMsgOpen') && !GlobalStatus.voidxNoticeShown, 'No repeat or early VoidX hint');
    // Simulate the remaining medals already awarded and their popups dismissed.
    java.util.Arrays.fill(Achievements.getMedals(), true);
    checkPortrait('golden');
    notify.invoke(station);
    check(read(station, 'helpMsgOpen') && GlobalStatus.voidxNoticeShown, 'VoidX hint after all gold medals');
    print('PASS: separate wingman and VoidX hints');
    // A changed catalog can make a collection incomplete again.
    Achievements.getMedals()[MedalIds.EXPLORER] = false;
    checkPortrait('schwarz');
    Status.startNewGame();
    checkPortrait(null);
    print('PASS: plain, black and gold Status portraits and new game reset');
} finally {
    Emulator.midletJar.close();
}
