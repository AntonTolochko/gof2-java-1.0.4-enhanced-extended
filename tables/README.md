# Stock Mascot V3 data tables

[Build.ps1](../Build.ps1) reads 20 JSON tables in [stock/](stock/) and generates the item table from [data/items](../data/items) for both Stock and Enhanced. The source build needs no original game JAR. To use a separate copy, pass `-TableDirectory` with the directory containing `txt/` and `lang/`.

| Files under `stock/` | Rows or contents |
| --- | --- |
| Generated `items.bin` | 176 stock records or the Enhanced catalog, ordered by permanent ID |
| `txt/ships.json`, `txt/shipparts.json` | 37 ships and 37 groups of model parts. |
| `txt/systems.json`, `txt/stations.json`, `txt/stationparts.json` | 22 systems, 100 stations and 82 groups of model parts. |
| `txt/agents.json` | 16 fixed agents, including blueprint and system coordinate sellers. |
| `txt/names_*.json` | 13 name dictionaries for randomly generated characters. |
| `lang/ru/ru.json` | 1,198 strings, including menus, item and ship names, and story dialogue. The path is named `ru` in this JAR and its strings are in English. |

In a string table the array index is the text ID. In the stock language table, ship names start at 532 and item names at 569. In the item table, attribute IDs 3, 7 and 8 are tech level, minimum price and maximum price. For shields, 16 and 17 are capacity and recharge time in milliseconds. Other attribute values depend on item type. Fields such as `field4` retain their position and signed value where the codec does not assign a gameplay meaning.

The null entries at text IDs 569–744 reserve space for names supplied by the [item catalog](../data/items). Preserve the placeholders. See the [field guide](../docs/item-fields.md) for the item format.

Keep record order, IDs and fixed table sizes. A stock recipe must retain its existing number of ingredient slots because save files store progress by slot. Name dictionaries can grow. Adding ships, systems or stations requires changes to [the table encoder](../tools/tables.js) and game code, and may require [save migration](../src/GoF2/RecordHandler.java). [Campaign.java](../src/GoF2/Campaign.java) sets up story stages and rewards. [Mission.java](../src/GoF2/Mission.java) holds individual mission data and behavior. There is no standalone mission table.

## Enhanced overrides

The [item compiler](../tools/ItemCatalog.js) resolves names, variants, attributes and ordered ingredients before packing. [content.json](../content.json) controls the core price multiplier and seller. [EnhancedData.json](../tools/EnhancedData.json) overrides dialogue. A raw export contains a numeric `txt/items.json` for comparison and repacking. Playable builds resolve the source catalog through [ids.json](../data/items/ids.json). Changing [order.json](../data/items/order.json) only affects Enhanced display ranks.

## Optional resource checks

Run these commands from the repository root in PowerShell with JDK 8's `jjs.exe` on PATH. The source build uses `create` to combine [612 shared assets](../assets/README.md) with 21 serialized tables. Stock includes one atlas (634 resources total). Enhanced adds 177 individual PNGs during packaging (810 resources total). Use `Build.ps1` for a playable game.

```powershell
./tools/StockAssets.ps1 -Mode Create -OutputJar ./assets-only.jar
jjs.exe -J-Duser.timezone=UTC ./tools/tables.js -- create ./assets-only.jar ./tables/stock ./data-only.jar
```

For comparison with an existing [Mascot V3 1.0.4 JAR](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar), set `$base` to its path. Export into a separate directory to preserve local edits.

    jjs.exe .\tools\tables.js -- export $base .\exported-tables
    jjs.exe .\tools\tables.js -- verify $base .\tables\stock
    jjs.exe .\tools\tables.js -- repack $base .\exported-tables .\stock-repacked.jar

`verify` serializes every JSON table and checks the resulting bytes against the original entry. `repack` replaces tables in a copy of the supplied JAR without compiling Java or applying the mod. With unchanged tables it copies the original JAR byte for byte. Text uses Java's modified UTF-8 format in the JAR and ordinary UTF-8 in the JSON.
