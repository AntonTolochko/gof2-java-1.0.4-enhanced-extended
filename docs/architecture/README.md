# How Enhanced fits together

[Русский](README.ru.md) · [Agent instructions](../../AGENTS.md) · [Source inventory](../sources/README.md) · [Test guide](../../tests/README.md) · [All guides](../README.md)

This page maps the Enhanced source tree. See the [roadmap](../../ROADMAP.md) for proposed changes. Public names inherited from decompilation can be misleading. Verify what callers read or mutate before renaming a field.

## From the checkout to KEmulator

1. [Build.ps1](../../Build.ps1) chooses the source tree. Enhanced compiles [src](../../src). Stock extracts only the clean Java tree from the snapshot documented in the [build guide](../../README.md#build-on-windows). Both builds consume current shared inputs. A change to a base table, sprite or packing tool can affect Stock even when Stock Java is untouched.
2. JDK 8 Nashorn runs [CompileItems](../../tools/CompileItems.js) and [ItemCatalog](../../tools/ItemCatalog.js). They resolve the selected variant’s item records. [World](../../tools/World.js) resolves world references. [tables.js](../../tools/tables.js) writes the binary tables. [StockAssets](../../tools/StockAssets.ps1) packages the shared resources.
3. Enhanced additionally runs [EnhancedData](../../tools/EnhancedData.js). It applies configuration and resource edits and generates Java mappings including `ModConfig`, `MedalIds` and `StoryData` in a temporary directory. Change the inputs or generators. Generated files disappear after the build.
4. The build compiles, preverifies and packages the MIDlet. At runtime [GOF2MIDlet](../../src/Main/GOF2MIDlet.java) creates [GOF2Canvas](../../src/Main/GOF2Canvas.java). The canvas drives [ApplicationManager](../../src/GoF2/ApplicationManager.java) and the active screen. [AE](../../src/AE) supplies engine support. KEmulator provides the Mascot implementation on the PC.

Use the current Enhanced commit to establish behavior before a refactor. The clean V3 snapshot is useful for distinguishing a reconstructed behavior from an intentional Enhanced change. DeepOpen names and the PC remake can help interpretation. Verify any proposed backport against the J2ME implementation.

## Edition build design

**Decision for the [two editions](../editions/README.md).** Compile the same Enhanced Java tree twice. Select one edition at build time and bind each save to its edition. Across releases of that edition, restore progress by stable key and check recipe and objective compatibility. Keep one main branch and one set of definitions for shared content. Stock continues to use the clean V3 Java snapshot for comparison.

The following build contract is planned. [Build.ps1](../../Build.ps1) does not accept `-Edition` yet.

| Selection | Intended result |
| --- | --- |
| Enhanced with `-Edition Classic` | `dist/GOF2-1.0.4-enhanced-classic.jar` |
| Enhanced with `-Edition Extended` or no edition specified | Keep `dist/GOF2-1.0.4-enhanced.jar` for existing scripts. The default build stays on the current gameplay rules. |
| Stock | Keep `-Variant Stock` independent. Reject an explicit edition with Stock. |

Show the full edition name in the MIDlet label and release package. Keep generated sources, tables and packaged assets separate per invocation. Resolve the edition once and give the game, tests and [save converter](../saves/README.md#edition-compatibility-plan) the same compiled catalog.

1. **Separate content selection from balance.** Use the same [Enhanced settings](../../content.json), `enhanced` item overrides, `blueprintPrice` values and recipe validation in both editions. [ItemCatalog](../../tools/ItemCatalog.js) currently uses the same flag for item overrides and inclusion of Particle Shield. Separate these choices. Make the extra seller optional in [content.js](../../tools/content.js) and [EnhancedData](../../tools/EnhancedData.js). The [RMS reader](../../tools/LegacySaveReader.java) must be able to migrate the original plans without a generated shield ID.
2. **Validate the active catalog before generating Java.** In [CompileItems](../../tools/CompileItems.js) and [ItemCatalog](../../tools/ItemCatalog.js), select items and [display order](../../data/items/order.json) together. For Classic, use the [V3 count](../../tools/catalog.json) to take slots 0–175 and all 13 original plans. The immutable [legacy list](../../tools/legacy-slots.json) also includes Particle Shield at 176 for published saves. Keep that item and plan index 13 in Extended only. Newly discovered keys go to Extended by default. Omit inactive records and icons. Reject dangling references in recipes, shops, offers, rewards and deliveries. Never fill gaps with dummy items or silently drop a misspelled key.
3. **Keep optional content out of shared Java references.** Generate offers and dialogue from active records. Replace direct Particle Shield assumptions in [SpaceLounge](../../src/Main/SpaceLounge.java) and [GameText](../../src/GoF2/GameText.java). An empty list of extra sellers is valid. [Generator](../../src/GoF2/Generator.java) selects buyer requests from `ItemGroup.CARGO` only. Keep the existing price and restricted goods checks. Equipment has no exceptions. [Achievements](../../src/GoF2/Achievements.java) and Info must see the same active plans.
4. **Share the game rules.** Mining yields, core prices, the 30:1 refinery, equipment stats and full recharge after manual cloak shutdown follow the same code and settings in both editions. Use one Hangar tab order for drawing and navigation. The edition selects content at build time. Keep edition checks out of these calculations and screens.
5. **Keep the base campaign and world connected.** Both editions use [`collect-void-essence`](../../data/missions/campaign/collect-void-essence.json), the 5 Void Essence objective, description 382, dialogue and revised drive recipe. [Campaign](../../src/GoF2/Campaign.java) credits the delivery once. In [World](../../tools/World.js) and [Story](../../tools/Story.js), include new records together with their orbit, route and `next` links only in Extended. Validate each resulting world and campaign separately. A shared record must never depend on an Extended-only key.

## Catalog keys and text IDs

| Identifier | Example | Where it belongs |
| --- | --- | --- |
| Catalog key | `khador-drive` | JSON references and [G2SV v3 saves](../saves/README.md). Keep the key stable across releases. A filename supplies the key for an item, ship, system, station or stage. A medal has an explicit `key`. |
| Runtime index | `ItemIds.KHADOR_DRIVE` | Java code and arrays for the current build. Generated `keys` arrays let [SaveFields](../../src/GoF2/SaveFields.java) map each index to its key and back. Reordering additions can change indices. |
| Text ID | `382` | A zero-based position in the [English strings](../../tables/stock/lang/ru/ru.json) read by [GameText.getText](../../src/GoF2/GameText.java). Keep the original 1,198 positions fixed. |

The [Khador mission](../../data/missions/campaign/collect-void-essence.json) illustrates all three. The key `collect-void-essence` identifies the stage in the save. The build resolves its blueprint reward `khador-drive` to an item index. Its description points to text ID 382. [EnhancedData.json](../../tools/EnhancedData.json) overrides the English wording at that position for Enhanced. The JAR keeps the original path `data/lang/ru/ru.lang`. The [table guide](../../tables/README.md) explains which name slots the build fills from the catalogs.

The [medal guide](../medals/README.md) traces the path from catalog keys to progress checks, notifications and rewards.

## Follow one behavior end to end

| Starting question | Trace through the code | What can go wrong |
| --- | --- | --- |
| How does a trade change inventory? | [Generator](../../src/GoF2/Generator.java) creates stock. [HangarWindow](../../src/Main/HangarWindow.java) routes input to [HangarList](../../src/Main/HangarList.java). [Item.transaction](../../src/GoF2/Item.java) adjusts quantities and returns the signed price. | Left and right actions change credits and the displayed load before confirmation. Trace both `selectItem()` and `cancelTransaction()`. Cancellation must restore quantities, load and credits. |
| Where do station prices come from? | [HangarTransactions](../../src/GoF2/HangarTransactions.java) calculates prices, exchanges ships and refines ore. | Price calculations reseed the random generator. Preserve rounding, seed changes and the order of inventory generation. |
| Where does an equipment stat take effect? | Follow the [item fields](../item-fields/README.md) into [ItemDefinition](../../src/GoF2/ItemDefinition.java), [Item](../../src/GoF2/Item.java), [Ship](../../src/GoF2/Ship.java) and the relevant consumer such as [PlayerEgo](../../src/GoF2/PlayerEgo.java) or [TractorBeam](../../src/GoF2/TractorBeam.java). | Shared definition changes affect every instance. Verify the in-flight effect, units and rounding separately from Info text. |
| Who sells or grants a plan? | Compare [agent offers](../../tables/stock/txt/agents.json), [SpaceLounge](../../src/Main/SpaceLounge.java), [Campaign](../../src/GoF2/Campaign.java) and [BluePrint.forItems](../../src/GoF2/BluePrint.java). Mashon has a dedicated seller path. | A valid item key can lack a recipe. Check the actual plan, money and accepted state before and after the interaction, including a restored offer. |
| Why is a destination available? | Compare [Galaxy](../../src/GoF2/Galaxy.java), [FileRead](../../src/GoF2/FileRead.java), [SystemPathFinder](../../src/GoF2/SystemPathFinder.java), Generator and [StarMap](../../src/Main/StarMap.java). | Visibility, gate reachability, station identity and displayed orbit position are distinct. Test a disconnected system and a non-numeric orbit order. |
| What advances a mission? | [Story](../../tools/Story.js) compiles the route. [Status](../../src/GoF2/Status.java) tracks missions. Campaign sets up objectives. [ModStation](../../src/Main/ModStation.java) and [MGame](../../src/Main/MGame.java) handle completion. [Level](../../src/GoF2/Level.java) and [LevelScript](../../src/GoF2/LevelScript.java) own special scenes. | Calling `nextCampaignMission()` directly skips completion checks. Exercise the station or flight path and verify one reward, item consumption and the independent freelance slot. |
| What persists after restart? | [RecordHandler](../../src/GoF2/RecordHandler.java) coordinates slots. [SaveSerializer](../../src/GoF2/SaveSerializer.java) and [SaveFields](../../src/GoF2/SaveFields.java) encode and decode. [FileStorage](../../src/GoF2/FileStorage.java) accesses files. [OptionsWindow](../../src/Main/OptionsWindow.java) handles manual saves. | A successful in-memory round trip leaves overwrite recovery, settings and import untested. Follow the [save guide](../saves/README.md). |

## Decisions to preserve

| Choice | Reason and boundary |
| --- | --- |
| Build-time JSON and compact runtime data | The build resolves references and generates binary tables and Java constants. The MIDlet uses those outputs directly. A new mechanic needs Java code and tests. |
| Automatic catalog discovery | [ItemCatalog](../../tools/ItemCatalog.js) and [World](../../tools/World.js) discover items, ships, systems and stations by filename. Enhanced sorts extra keys within each category after the fixed slots. The [Hangar order](../../data/items/order.json) controls presentation only. |
| Stable keys plus legacy slots | [Legacy slots](../../tools/legacy-slots.json) preserve the numeric layout for Stock and released RMS saves. Keep this file unchanged. Extra indices can shift between builds. [G2SV v3](../saves/README.md) stores stable keys for catalog references, collected ores, cores, drinks and earned medals. |
| Separate story identity and progress | The [mission list](../../data/missions/ids.json) sets the slot order for extra stages. The current key selects the scene. Named `next` links set play order. The last V3 milestone controls difficulty and unlocks. Keep hand-offs protected by [route validation](../story/README.md#compatibility-and-limits) intact. |
| Per-item images in Enhanced | Cached PNGs let an item bring its own art. Stock still derives the atlas from the same sources. See the [pixel rules](../icons/README.md) before changing the canvas, crop or alpha. |
| Save recovery and compatibility | Enhanced currently uses G2SV v3. Keep RMS readers in the [desktop converter](../../tools/ImportSaves.ps1) with the matching game JAR. Preserve file recovery and protect incompatible slots from manual and automatic writes during the [edition split](../saves/README.md#edition-compatibility-plan). |

## Code conventions

- Runtime Java targets source 1.3 and class files 1.1 with the CLDC/MIDP boot classpath. Desktop tests and tools have a separate JDK 8 environment. Avoid Java SE-only APIs, generics, annotations, enhanced for-loops and autoboxing in the MIDlet.
- Follow the local layout. In game Java use three-space indentation, same-line opening braces, `UpperCamelCase` for classes, `lowerCamelCase` for members and `UPPER_SNAKE_CASE` for constants. Keep existing external names, resource paths and serialized contracts stable.
- Rename decompiler temporaries only after checking use sites, including reflection in tests and symbols emitted by tools. Keep mechanical edits distinct from changes to control flow.
- Before extracting a helper, identify the single rule it owns and the mutation order its callers rely on. Keep UI input, transactions and persistence distinguishable. A new content row alone rarely calls for a new class.
- Preserve integer widths, signed byte and short limits, fixed-point math, random draw order and timing. Avoid allocations in per-frame loops. Measure before optimizing. Document the reason for an unusual constraint next to the code that enforces it.
