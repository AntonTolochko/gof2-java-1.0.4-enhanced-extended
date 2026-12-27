// JDK 8 from the repository root. Read both finished JARs independently of the packer.
// jjs tests/CheckItemAtlas.js -- stock.jar enhanced.jar
var ImageIO = Java.type('javax.imageio.ImageIO');
var Files = Java.type('java.nio.file.Files');
var Paths = Java.type('java.nio.file.Paths');

load(String(Paths.get(__DIR__, '../tools/ItemCatalog.js')));

function readAtlas(path) {
    var jar = new java.util.jar.JarFile(String(path));
    try {
        var entry = jar.getJarEntry('data/interface/items.png');
        var bytes = new (Java.type('byte[]'))(entry.getSize());
        var stream = new java.io.DataInputStream(jar.getInputStream(entry));
        try { stream.readFully(bytes); } finally { stream.close(); }
        // AEFile.loadImage swaps the ends of packed PNGs over 300 bytes.
        for (var i = 0; i < 100 + bytes.length % 50; i++) {
            var j = bytes.length - 1 - i, tmp = bytes[i];
            bytes[i] = bytes[j];
            bytes[j] = tmp;
        }
        return ImageIO.read(new java.io.ByteArrayInputStream(bytes));
    } finally { jar.close(); }
}

function check(path, rows, width) {
    var atlas = readAtlas(path), offset = (37 - width) / 2;
    if (!atlas || atlas.getWidth() !== width * rows.length || atlas.getHeight() !== 15) {
        throw 'Invalid item atlas size in ' + path;
    }
    rows.forEach(function(row, id) {
        var icon = ImageIO.read(Paths.get('assets/items', row.icon).toFile());
        if (!icon || icon.getWidth() !== 37 || icon.getHeight() !== 15) throw 'Invalid icon: ' + row.icon;
        for (var y = 0; y < 15; y++) for (var x = 0; x < width; x++) {
            if (atlas.getRGB(id * width + x, y) !== icon.getRGB(x + offset, y)) {
                throw path + ' item ' + id + ' (' + row.icon + ') at ' + x + ',' + y;
            }
        }
    });
    print('PASS: ' + path + ' matches all ' + rows.length + ' sprites, ' + atlas.getWidth() * 15 + ' pixels');
}

if (arguments.length !== 2) throw 'Supply Stock and Enhanced JAR paths in that order';
var entries = ItemCatalog.load('data/items');
check(arguments[0], ItemCatalog.compile(entries, false, 1), 31);
var jar = new java.util.jar.JarFile(String(arguments[1]));
try {
    if (jar.getJarEntry('data/interface/items.png')) throw 'Unexpected Enhanced atlas';
    var rows = ItemCatalog.compile(entries, true, 1), count = 0, files = jar.entries();
    while (files.hasMoreElements()) {
        if (String(files.nextElement().getName()).indexOf('data/items/') === 0) count++;
    }
    if (count !== rows.length) throw 'Unexpected icon count: ' + count;
    rows.forEach(function(row) {
        var entry = jar.getJarEntry('data/items/' + row.icon);
        if (!entry) throw 'Missing icon: ' + row.icon;
        var source = Files.readAllBytes(Paths.get('assets/items', row.icon));
        var bytes = new (Java.type('byte[]'))(entry.getSize());
        var stream = new java.io.DataInputStream(jar.getInputStream(entry));
        try { stream.readFully(bytes); } finally { stream.close(); }
        if (!java.util.Arrays.equals(bytes, source)) throw 'Changed icon: ' + row.icon;
    });
    print('PASS: Enhanced includes ' + count + ' unmodified individual PNGs and no atlas');
} finally { jar.close(); }
