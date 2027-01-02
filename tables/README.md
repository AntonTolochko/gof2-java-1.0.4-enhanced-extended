# Stock Mascot V3 data tables

[Build.ps1](../Build.ps1) reads 17 JSON tables in [stock/](stock/), definitions from [data/world](../data/world) and items from [data/items](../data/items). Both variants produce 21 serialized tables without an original JAR. Use `-TableDirectory` for a copy of the `txt/` and `lang/` tree. Use `-WorldDirectory` for a separate Enhanced world.

| Table source | Rows or contents |
| --- | --- |
| Generated `items.bin` | 176 stock records or the Enhanced catalog, in compiled slot order |
| [Ship definitions](../data/world/ships), `txt/shipparts.json` | 37 original ships and 37 base assemblies. |
| [Systems](../data/world/systems), [stations](../data/world/stations), `txt/stationparts.json` | 22 original systems, 100 stations and 82 groups of model parts. |
| `txt/agents.json` | 16 fixed agents, including blueprint and system coordinate sellers. |
| `txt/names_*.json` | 13 name dictionaries for randomly generated characters. |
| `lang/ru/ru.json` | 1,198 strings, including menus, item and ship names, and story dialogue. The path is named `ru` in this JAR and its strings are in English. |

In a string table the array index is the text ID. In the stock language table, ship names start at 532 and item names at 569. In the item table, attribute IDs 3, 7 and 8 are tech level, minimum price and maximum price. For shields, 16 and 17 are capacity and recharge time in milliseconds. Other attribute values depend on item type. Fields such as `field4` retain their position and signed value where the codec does not assign a gameplay meaning.

The null entries at 532–568 and 569–744 reserve space for names from [ship files](../data/world/ships) and the [item catalog](../data/items). Preserve the placeholders. Additional names use generated lookups. See the [field guide](../docs/item-fields/README.md) for the item format.

Stock uses IDs 745–781 for its 37 medal names and 782–818 for their descriptions. Keep the shared language table in its original order. Enhanced gets its medal names and descriptions from [data/medals.json](../data/medals.json). See [catalog keys and text IDs](../docs/architecture/README.md#catalog-keys-and-text-ids) for how these values reach Java and saves.

## World keys

[World.js](../tools/World.js) preserves the original zero-based slots in [legacy-slots.json](../tools/legacy-slots.json). Leave this file unchanged. Enhanced discovers additional ship, system and station definitions by filename and appends them in sorted key order within each catalog. Numeric positions of additions can change between builds. Use keys in definitions and G2SV v3 saves. In Java, use generated constants such as `ShipIds.PHANTOM` and `StationIds.KANE`.

- Keep each filename key stable and edit the display name independently. The three unnamed NPC hulls use internal keys based on the V3 model families VT, TB and TT. Their displayed names stay unchanged.
- Each station belongs to one system. An added station can name its parent via `system` or be listed in a new system's `stations` array. Use a member station for `jumpgate` or `null` for no gate. Preserve stock orbit and connection order.
- Ship and station parts use the corresponding key. The encoder converts it to a one-based model group. Special groups 101 and 102 retain the original numbers and positions.
- Keep both `station` and `system` for original agents. Stock preserves the V3 pair for Tulant Kheont (Taygete, Behén). Enhanced derives each fixed agent’s system from the station, placing Tulant on Taygete in Pan. Changing `station` in a custom table also changes the system in Enhanced. Mashon’s system also follows his station. The separate `coordinatesSystem` identifies the coordinates for sale. Use `null` for absent coordinate or blueprint offers.
- Set an agent's `blueprint` to a product key with a recipe in the selected build. For example, `m6-a3-wolverine` works in both variants and `particle-shield` only in Enhanced. The Enhanced lounge skips offers for missing or already unlocked plans, including offers restored from saves.
- Slots 0–45 identify the original campaign milestones. List additional stage keys in [data/missions/ids.json](../data/missions/ids.json). [Enhanced campaign files](../data/missions/campaign) define play order through `next`. See the [campaign guide](../docs/story/README.md) for additional stages, dialogue, encounters and G2SV keys.

Run `jjs.exe tools/World.js tests/CheckWorld.js` at the repository root. This checks fixed slots, automatic discovery, shuffled rows, names, station membership and invalid links. Raw exports keep the numeric V3 format for round-trip checks.

Keep the base part and agent records in their original order. Keep the ingredient slot count of stock recipes for legacy saves. G2SV v3 tracks supplied materials by key. Name dictionaries can grow. See [extending the world](../docs/world/README.md) for ships, systems, stations, resources and freelance jobs. [Campaign.java](../src/GoF2/Campaign.java) sets up story stages and rewards. [Mission.java](../src/GoF2/Mission.java) holds individual mission data and behavior. Special scenes remain in Java.

## Enhanced overrides

The [item compiler](../tools/ItemCatalog.js) resolves names, variants, attributes and ordered ingredients before packing. [content.json](../content.json) controls the core price multiplier and seller. [EnhancedData.json](../tools/EnhancedData.json) overrides dialogue and settings labels. A raw export contains a numeric `txt/items.json` for comparison and repacking. Playable builds discover [item definitions](../data/items) by filename. Enhanced appends new keys after Particle Shield in sorted order. Changing [order.json](../data/items/order.json) only affects Enhanced display ranks.

## Optional resource checks

Run these commands from the repository root in PowerShell with JDK 8's `jjs.exe` on PATH. The source build combines [612 stock assets](../assets/README.md) with 21 serialized tables. Stock adds the item atlas (634 resources total). Enhanced omits the stock ship atlas and packs 177 item PNGs and 37 ship PNGs (846 resources total before additions). Use `Build.ps1` for a playable game.

```powershell
./tools/StockAssets.ps1 -Mode Create -OutputJar ./assets-only.jar
jjs.exe -J-Duser.timezone=UTC ./tools/tables.js -- create ./assets-only.jar ./tables/stock ./data-only.jar
```

For comparison with an existing [Mascot V3 1.0.4 JAR](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar), set `$base` to its path. Export into a separate directory to preserve local edits.

    jjs.exe .\tools\tables.js -- export $base .\exported-tables
    jjs.exe .\tools\tables.js -- verify $base .\tables\stock
    jjs.exe .\tools\tables.js -- repack $base .\exported-tables .\stock-repacked.jar

`verify` serializes every JSON table and checks the resulting bytes against the original entry. `repack` replaces tables in a copy of the supplied JAR without compiling Java or applying the mod. With unchanged tables it copies the original JAR byte for byte. Text uses Java's modified UTF-8 format in the JAR and ordinary UTF-8 in the JSON.
