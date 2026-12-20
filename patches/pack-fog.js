var Files = Java.type('java.nio.file.Files'), Paths = Java.type('java.nio.file.Paths');
var texture = Files.readAllBytes(Paths.get(arguments[0]));
var edge = 100 + texture.length % 50;
for (var i = 0; i < edge; i++) {
    var opposite = texture.length - 1 - i, value = texture[i];
    texture[i] = texture[opposite];
    texture[opposite] = value;
}
Files.write(Paths.get(arguments[1]), texture);
