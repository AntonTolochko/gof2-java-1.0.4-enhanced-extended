// Invoke the package-private Enhanced codec without opening a slot or an RMS store.
var SaveFixture = (function() {
    var type = java.lang.Class.forName('GoF2.SaveSerializer');
    var bytes = Java.type('byte[]').class;
    var ctor = type.getDeclaredConstructor();
    var encode = type.getDeclaredMethod('encode');
    var decode = type.getDeclaredMethod('decode', bytes);
    var summary = type.getDeclaredMethod('summary', bytes);
    [ctor, encode, decode, summary].forEach(function(m) { m.setAccessible(true); });
    var codec = ctor.newInstance();
    return {
        save: function() { return encode.invoke(codec); },
        preview: function(data) { return summary.invoke(null, data); },
        restore: function(data) { decode.invoke(codec, data).restore(); },
        reload: function() {
            var data = this.save();
            Java.type('GoF2.Status').startNewGame();
            this.restore(data);
        }
    };
})();
