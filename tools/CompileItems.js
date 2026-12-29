// Emit one temporary catalog for the icons, binary encoder and Java generator.
if (arguments.length < 2 || arguments.length > 4) throw 'Expected ItemDirectory Output.json [EnhancedContent [WorldDirectory]]';
var enhanced = arguments.length >= 3;
if (arguments.length === 4) World.configure(arguments[3]);
var config = enhanced ? ItemCatalog.read(java.nio.file.Paths.get(arguments[2])) : {};
var multiplier = config.mining ? config.mining.corePriceMultiplier : 1;
if (typeof multiplier !== 'number' || multiplier !== Math.floor(multiplier) || multiplier < 1 || multiplier > 100) {
    throw 'corePriceMultiplier must be an integer from 1 to 100';
}
var items = ItemCatalog.compile(ItemCatalog.load(arguments[0], enhanced), enhanced, multiplier);
if (enhanced) {
    var orderPath = java.nio.file.Paths.get(arguments[0], 'order.json');
    if (java.nio.file.Files.exists(orderPath)) {
        var ranks = ItemCatalog.displayOrder(items, ItemCatalog.read(orderPath));
        items.forEach(function(row) { row.displayRank = ranks[row.itemId]; });
    }
}
java.nio.file.Files.write(java.nio.file.Paths.get(arguments[1]), new java.lang.String(JSON.stringify(items)).getBytes('UTF-8'));
