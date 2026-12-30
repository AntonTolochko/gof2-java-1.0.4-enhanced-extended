# How Enhanced fits together

[Agent instructions](../AGENTS.md) · [Source inventory](sources.md) · [Test guide](../tests/README.md)

This page maps the Enhanced source tree. See the [roadmap](../ROADMAP.md) for proposed changes. Public names inherited from decompilation can be misleading. Verify what callers read or mutate before renaming a field.

## From the checkout to KEmulator

1. [Build.ps1](../Build.ps1) chooses the source tree. Enhanced compiles [src](../src). Stock extracts only the clean Java tree from the snapshot documented in the [build guide](../README.md#build-on-windows). Both builds consume current shared inputs. A change to a base table, sprite or packing tool can affect Stock even when Stock Java is untouched.
2. JDK 8 Nashorn runs [CompileItems](../tools/CompileItems.js) and [ItemCatalog](../tools/ItemCatalog.js). They resolve the selected variant’s item records. [World](../tools/World.js) resolves world references. [tables.js](../tools/tables.js) writes the binary tables. [StockAssets](../tools/StockAssets.ps1) packages the shared resources.
3. Enhanced additionally runs [EnhancedData](../tools/EnhancedData.js). It applies configuration and resource edits and generates Java mappings including `ModConfig`, `MedalIds` and `StoryData` in a temporary directory. Change the inputs or generators. Generated files disappear after the build.
4. The build compiles, preverifies and packages the MIDlet. At runtime [GOF2MIDlet](../src/Main/GOF2MIDlet.java) creates [GOF2Canvas](../src/Main/GOF2Canvas.java). The canvas drives [ApplicationManager](../src/GoF2/ApplicationManager.java) and the active screen. [AE](../src/AE) supplies engine support. KEmulator provides the Mascot implementation on the PC.

Use the current Enhanced commit to establish behavior before a refactor. The clean V3 snapshot is useful for distinguishing a reconstructed behavior from an intentional Enhanced change. DeepOpen names and the PC remake can help interpretation. Verify any proposed backport against the J2ME implementation.

## Catalog keys and text IDs

| Identifier | Example | Where it belongs |
| --- | --- | --- |
| Catalog key | `khador-drive` | JSON references and [G2SV v3 saves](saves.md). Keep the key stable across releases. A filename supplies the key for an item, ship, system, station or stage. A medal has an explicit `key`. |
| Runtime index | `ItemIds.KHADOR_DRIVE` | Java code and arrays for the current build. Generated `keys` arrays let [SaveFields](../src/GoF2/SaveFields.java) map each index to its key and back. Reordering additions can change indices. |
| Text ID | `382` | A zero-based position in the [English strings](../tables/stock/lang/ru/ru.json) read by [GameText.getText](../src/GoF2/GameText.java). Keep the original 1,198 positions fixed. |

The [Khador mission](../data/missions/campaign/collect-void-essence.json) illustrates all three. The key `collect-void-essence` identifies the stage in the save. The build resolves its blueprint reward `khador-drive` to an item index. Its description points to text ID 382. [EnhancedData.json](../tools/EnhancedData.json) overrides the English wording at that position for Enhanced. The JAR keeps the original path `data/lang/ru/ru.lang`. The [table guide](../tables/README.md) explains which name slots the build fills from the catalogs.

### Medal definitions

[data/medals.json](../data/medals.json) contains an ordered array of records. Each supplies a stable lowercase `key` such as `void-terror`, an English `name` and an English `description`. The build generates `MedalIds` with local indices, keys and text in display order. To rename a medal, edit `name` and keep its key. Reorder rows to change the display order. Stock retains its original language slots. Enhanced reads medal names and descriptions from `MedalIds`.

[Achievements](../src/GoF2/Achievements.java) implements the [award conditions](../README.md#medals-and-rewards). To add a medal, register its key in the rule list in [EnhancedData.js](../tools/EnhancedData.js), add its JSON row and implement the condition in Java. Use a progress source that survives saving. Run the check when the event succeeds. The game queues a single notification for the station menu. When adding [plans or cores](item-fields.md#adding-an-item) or [stations](world.md#systems-and-stations), check that each new requirement is reachable.

[StatusPanel](../src/Main/StatusPanel.java) selects the portrait overlay from the current medals. The full set takes precedence over Void Terror. [SpaceLounge](../src/Main/SpaceLounge.java) uses `wingmenPayPlayer()` for the offer, balance check and payment. Refreshing a saved offer keeps its wording in sync with the [restored medals](saves.md#medals-and-progress).

## Follow one behavior end to end

| Starting question | Trace through the code | What can go wrong |
| --- | --- | --- |
| How does a trade change inventory? | [Generator](../src/GoF2/Generator.java) creates stock. [HangarWindow](../src/Main/HangarWindow.java) routes input to [HangarList](../src/Main/HangarList.java). [Item.transaction](../src/GoF2/Item.java) adjusts quantities and returns the signed price. | Left and right actions change credits and the displayed load before confirmation. Trace both `selectItem()` and `cancelTransaction()`. Cancellation must restore quantities, load and credits. |
| Where do station prices come from? | [HangarTransactions](../src/GoF2/HangarTransactions.java) calculates prices, exchanges ships and refines ore. | Price calculations reseed the random generator. Preserve rounding, seed changes and the order of inventory generation. |
| Where does an equipment stat take effect? | Follow the [item fields](item-fields.md) into [ItemDefinition](../src/GoF2/ItemDefinition.java), [Item](../src/GoF2/Item.java), [Ship](../src/GoF2/Ship.java) and the relevant consumer such as [PlayerEgo](../src/GoF2/PlayerEgo.java) or [TractorBeam](../src/GoF2/TractorBeam.java). | Shared definition changes affect every instance. Verify the in-flight effect, units and rounding separately from Info text. |
| Who sells or grants a plan? | Compare [agent offers](../tables/stock/txt/agents.json), [SpaceLounge](../src/Main/SpaceLounge.java), [Campaign](../src/GoF2/Campaign.java) and [BluePrint.forItems](../src/GoF2/BluePrint.java). Mashon has a dedicated seller path. | A valid item key can lack a recipe. Check the actual plan, money and accepted state before and after the interaction, including a restored offer. |
| Why is a destination available? | Compare [Galaxy](../src/GoF2/Galaxy.java), [FileRead](../src/GoF2/FileRead.java), [SystemPathFinder](../src/GoF2/SystemPathFinder.java), Generator and [StarMap](../src/Main/StarMap.java). | Visibility, gate reachability, station identity and displayed orbit position are distinct. Test a disconnected system and a non-numeric orbit order. |
| What advances a mission? | [Story](../tools/Story.js) compiles the route. [Status](../src/GoF2/Status.java) tracks missions. Campaign sets up objectives. [ModStation](../src/Main/ModStation.java) and [MGame](../src/Main/MGame.java) handle completion. [Level](../src/GoF2/Level.java) and [LevelScript](../src/GoF2/LevelScript.java) own special scenes. | Calling `nextCampaignMission()` directly skips completion checks. Exercise the station or flight path and verify one reward, item consumption and the independent freelance slot. |
| What persists after restart? | [RecordHandler](../src/GoF2/RecordHandler.java) coordinates slots. [SaveSerializer](../src/GoF2/SaveSerializer.java) and [SaveFields](../src/GoF2/SaveFields.java) encode and decode. [FileStorage](../src/GoF2/FileStorage.java) accesses files. [OptionsWindow](../src/Main/OptionsWindow.java) handles manual saves. | A successful in-memory round trip leaves overwrite recovery, settings and import untested. Follow the [save guide](saves.md). |

## Decisions to preserve

| Choice | Reason and boundary |
| --- | --- |
| Build-time JSON and compact runtime data | The build resolves references and generates binary tables and Java constants. The MIDlet uses those outputs directly. A new mechanic needs Java code and tests. |
| Automatic catalog discovery | [ItemCatalog](../tools/ItemCatalog.js) and [World](../tools/World.js) discover items, ships, systems and stations by filename. Enhanced sorts extra keys within each category after the fixed slots. The [Hangar order](../data/items/order.json) controls presentation only. |
| Stable keys plus legacy slots | [Legacy slots](../tools/legacy-slots.json) preserve the numeric layout for Stock, RMS and G2SV v1. Keep this file unchanged. Extra indices can shift between builds. [G2SV v3](saves.md) stores stable keys for catalog references, collected ores, cores, drinks and earned medals. |
| Separate story identity and progress | The [mission list](../data/missions/ids.json) sets the slot order for extra stages. The current key selects the scene. Named `next` links set play order. The last V3 milestone controls difficulty and unlocks. Keep hand-offs protected by [route validation](story.md#compatibility-and-limits) intact. |
| Per-item images in Enhanced | Cached PNGs let an item bring its own art. Stock still derives the atlas from the same sources. See the [pixel rules](icons/README.md) before changing the canvas, crop or alpha. |
| G2SV v3 only in Enhanced | The [desktop converter](../tools/ImportSaves.ps1) migrates RMS and G2SV v1 or v2 with a matching game JAR. It validates and copies existing v3 files. Legacy readers stay outside the game. Preserve file recovery and protect incompatible slots from manual and automatic writes. |

## Code conventions

- Runtime Java targets source 1.3 and class files 1.1 with the CLDC/MIDP boot classpath. Desktop tests and tools have a separate JDK 8 environment. Avoid Java SE-only APIs, generics, annotations, enhanced for-loops and autoboxing in the MIDlet.
- Follow the local layout. In game Java use three-space indentation, same-line opening braces, `UpperCamelCase` for classes, `lowerCamelCase` for members and `UPPER_SNAKE_CASE` for constants. Keep existing external names, resource paths and serialized contracts stable.
- Rename decompiler temporaries only after checking use sites, including reflection in tests and symbols emitted by tools. Keep mechanical edits distinct from changes to control flow.
- Before extracting a helper, identify the single rule it owns and the mutation order its callers rely on. Keep UI input, transactions and persistence distinguishable. A new content row alone rarely calls for a new class.
- Preserve integer widths, signed byte and short limits, fixed-point math, random draw order and timing. Avoid allocations in per-frame loops. Measure before optimizing. Document the reason for an unusual constraint next to the code that enforces it.
