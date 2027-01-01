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

### Gameplay invariants

Compare the same build inputs and initial state before and after a refactor. The checks below cover Enhanced. Use the [test guide](../../tests/README.md#run-the-suite) to distinguish the working catalog, frozen inputs and temporary extensions.

**Cancelling a Shop trade.** [HangarWindow.handleKeyPressed](../../src/Main/HangarWindow.java) routes Fire, Left, Right and Back to [HangarList](../../src/Main/HangarList.java). [Item.transaction](../../src/GoF2/Item.java) changes a combined row and returns a signed credit change. For an ordinary tradeable item with a positive price, compare three points in the same visit.

1. Before Fire, record the selected item, station and ship quantities, actual and displayed load, balance and production progress. Keep the first-use hint dismissed so it cannot change the saved state.
2. During quantity selection, each successful step moves one unit between the two columns. Buying raises the displayed load by one ton and deducts one unit price. Selling reverses both changes. A rejected step leaves the values alone. The station inventory, ship cargo, actual load and blueprint progress stay unchanged.
3. Back calls `cancelTransaction(false)`. Stay on the same Shop row, leave trading mode and restore every recorded value. [CheckHangar.js](../../tests/CheckHangar.js) also compares the in-memory save bytes. See the [remaining coverage gaps](../../tests/README.md#hangar-cancellation) before moving this code.

| Rule | Where it is enforced | How to detect a regression |
| --- | --- | --- |
| Pay each completed mission once | [ModStation](../../src/Main/ModStation.java) and [MGame](../../src/Main/MGame.java) pay the completed mission. [Status.nextCampaignMission](../../src/GoF2/Status.java) follows `NEXT`. [Campaign](../../src/GoF2/Campaign.java) consumes the delivery on exit and grants the ending bonus on entry to `COMPLETE`. A terminal stage has no successor. | [CheckStationStory](../../tests/CheckStationStory.js) checks payouts of 20,000 and 30,000 credits and the five-unit Khador hand-in. [CheckStoryEncounters](../../tests/CheckStoryEncounters.js) checks a battle payout. [CheckStorySave](../../tests/CheckStorySave.js) restores mission fields and advances again at the end. Stage and credits must stay fixed. Replaying a station confirmation after a full reload remains untested. |
| Notify once per newly earned medal | [Achievements](../../src/GoF2/Achievements.java) separates earned and pending flags. Taking a notice clears its pending flag. On restore, queue only newly satisfied medals missing from the save, excluding Veteran. | In [CheckGame](../../tests/CheckGame.js), `checkCollections` visits the last station twice. `checkBlueprintsAndMedals` drains the new notices after restore. A further `takeNewMedal()` must return `-1`. |
| Keep random draws in order | [Generator.chooseDeliveryItem](../../src/GoF2/Generator.java) samples cargo before rejecting restricted or zero-price goods. [Globals.randomFighter](../../src/GoF2/Globals.java) samples until allowed. Races 1 and 9 use fixed ships without drawing. | [CheckGame](../../tests/CheckGame.js) uses seed 47 for each sequence. Compare 512 delivery choices and 500 fighter choices with independent draws, then compare the next random value in each case. |
| Restore progress by key | [SaveFields](../../src/GoF2/SaveFields.java) rejects unknown keys. [SaveSerializer](../../src/GoF2/SaveSerializer.java) matches supplied materials by product and ingredient key, then computes remaining tons from the current recipe. | [CheckCatalogMigration](../../tests/CheckCatalogMigration.java) compares two builds with shifted IDs and reordered ingredients. Cargo and production must follow their keys. New entries start without inherited progress. [CheckSaves](../../tests/CheckSaves.java) exercises missing and duplicate keys. |

## Code conventions

Apply these rules to new and changed code. Keep renames, structural changes and gameplay fixes in separate commits. Leave unrelated legacy formatting alone.

### Choose the execution environment

| Where the code runs | Rules and examples |
| --- | --- |
| Java ME game | For Enhanced, [Build.ps1](../../Build.ps1) uses JDK 8 to compile `src` and generated Java with `-source 1.3 -target 1.1`, the SDK boot classpath and CLDC preverification. Use the supplied APIs for [CLDC 1.1 and MIDP 2.0](../../MANIFEST.MF). Keep generics, annotations, enhanced `for`, autoboxing and Java SE-only libraries out of the MIDlet. |
| Desktop Java | JDK 8 features such as lambdas and `java.nio.file` are fine in [CheckSaves.java](../../tests/CheckSaves.java), even though it shares the game's `GoF2` package. Use the same Java layout. |
| JavaScript and PowerShell | Use four spaces per block. Follow JDK 8 Nashorn in [CheckGame.js](../../tests/CheckGame.js) and [ItemCatalog.js](../../tools/ItemCatalog.js) with `var`, `function` and `Java.type`. In PowerShell 7 use verb-noun functions and check native exit codes before continuing, as in [Invoke-GameTest](../../Test.ps1). |

### Review a Hangar change

Use three spaces per Java block, spaces around binary operators and after commas, and braces on the opening line of each method and control block. Give each statement its own line. Use English names in `UpperCamelCase` for types, `lowerCamelCase` for methods, fields, parameters and locals, and `UPPER_SNAKE_CASE` for constants.

**Separate a query from a change.** In [HangarTransactions](../../src/GoF2/HangarTransactions.java), `availableBatches` counts complete batches. Integer division gives zero for 29 t of ordinary ore and one for 30 t.

```java
   public static int availableBatches(int oreId) {
      Item ore = oreInCargo(oreId);
      return ore == null ? 0 : ore.getAmount() / TONS_PER_BATCH;
   }
```

Keep one rule per helper. `refineCargo` checks the requested count before removing ore and adding the product. [HangarWindow](../../src/Main/HangarWindow.java) owns the keys, dialog and list refresh. Keep persistence outside both operations. A new catalog entry rarely needs a new class.

**Name the effect and preserve its order.** This example rewrites the Shop purchase step inside [HangarList.rightAction](../../src/Main/HangarList.java). Keep the existing tab and popup checks before it and the scroll update after it.

```java
   ListItem row = (ListItem)this.perTabEntries[this.selectedTab][this.selectedEntry];
   // The preview already changes quantities. A second call would try to buy another unit.
   int creditDelta = row.item.transaction(true);
   if (creditDelta < 0) {
      this.shipLoad++;
   }
   Status.changeCredits(creditDelta);
```

[Item.transaction](../../src/GoF2/Item.java) returns a signed change. Buying one unit for 100 credits returns `-100`. If funds fall short, `rightAction` still passes zero to `changeCredits`. Explain the reason for a constraint next to the affected line. Omit comments like `// Increment shipLoad`.

### What to check

- **Mechanical checks.** Run `git diff --cached --check` on staged changes and use the build for language and API compatibility. The [planned style check](../../ROADMAP.md#ordered-queue) can check tabs in indentation, block depth, brace placement and naming patterns for new declarations. Treat wrapped expressions separately from nested blocks. Exclude generated output and untouched lines.
- **Compatibility.** Keep [ModStation.OnRelease](../../src/Main/ModStation.java) capitalized to implement [IApplicationModule](../../src/AE/IApplicationModule.java). Trace callers, generators and reflective lookups before renaming. Even private `HangarList.sortedItems(Item[], boolean)` is looked up by name and signature in `checkItemOrder` in CheckGame.js. Update that lookup with any rename. Preserve external names, resource paths, catalog keys and save formats.
- **Behavior.** Review meaning and side effects by hand. Preserve integer widths and signed ranges, fixed-point math, rounding, random draws and timing. Avoid allocations per frame and measure before optimizing. [Game checks](../../tests/README.md#environment-and-game-smoke-checks) cover refinery boundaries and direct trades. Before moving the Shop code, exercise confirmation and cancellation through the screen and compare credits, stock, cargo and load. For example, with 200 credits and two units in stock at 100 each, one right press during trading should leave 100 credits and one unit in stock. Cancel should restore all four values.

## Gameplay glossary and naming guide

Use the middle column for new Java names. The last column explains existing names you will encounter when tracing a value. Before renaming an alias, follow the [compatibility checks](#what-to-check). Keep published [catalog keys](#catalog-keys-and-text-ids) unchanged.

### Trading and cargo

First identify the owner of the [Item](../../src/GoF2/Item.java). In the station and ship arrays, each entry uses `getAmount()` for its own quantity. `Item.combineItems` copies both sides into Shop rows. Below, `tradeItem` is one combined `Item` from [`HangarList.stationItems`](../../src/Main/HangarList.java). The [purchase example](#review-a-hangar-change) accesses it as `row.item`.

| English / Русский | Preferred identifier | Meaning in Shop |
| --- | --- | --- |
| Station stock / Запас станции | `stationStock` | `tradeItem.getStationAmount()` counts units of this item for sale. |
| Cargo quantity / Количество товара в трюме | `cargoQuantity` | `tradeItem.getAmount()` counts units of this item on board. |
| Base and total hold capacity / Базовая и полная вместимость трюма | `baseCapacityTons`, `holdCapacityTons` | [`Ship.getBaseLoad()`](../../src/GoF2/Ship.java) gives base capacity. `getCargoPlus()` includes the compressor bonus. |
| Current and preview load / Текущая и предварительная загрузка | `currentLoadTons`, `previewLoadTons` | `Ship.getCurrentLoad()` returns the sum computed when cargo was set. `HangarList.shipLoad` tracks the displayed value while trading. |
| Free space / Свободное место | `freeSpaceTons` | `Ship.getFreeCargo()` subtracts current load from capacity. A negative value indicates overload. |
| Unit price and cargo value / Цена единицы и стоимость партии в трюме | `unitPriceCredits`, `cargoValueCredits` | `tradeItem.getSinglePrice()` prices one unit. `tradeItem.getTotalPrice()` multiplies by `cargoQuantity`. |
| Sale restriction / Запрет продажи | `isUnsaleable` | `Item.setUnsaleable()` reads the flag. The overload with a `boolean` argument writes it. |
| Change in credits / Изменение баланса | `creditDelta` | For a positive unit price, `transaction(true)` buys one unit and returns a negative change. `transaction(false)` sells one and returns a positive change. Rejection returns zero. |

**One right press in Shop.** A 10 t hold contains 2 t of gold ore and 5 t of iron ore. The station offers another 2 t of gold ore at 100 credits per ton. Follow the gold row while selecting a quantity. `Ship.getCurrentLoad()` still reports 7 t until confirmation.

| Action | Station stock (t) | Gold on board in Shop (t) | Displayed load (t) | Credits |
| --- | ---: | ---: | ---: | ---: |
| Enter quantity selection | 2 | 2 | 7 | 200 |
| Press Right once | 1 | 3 | 8 | 100 |
| Cancel | 2 | 2 | 7 | 200 |

### Equipment and units

| English / Русский | Preferred identifier | Read the value from |
| --- | --- | --- |
| Item group and subtype / Группа и подтип предмета | `itemGroup`, `itemSubtype` | `Item.getType()` returns the group, e.g. `ItemGroup.EQUIPMENT`. `getSort()` returns the subtype, e.g. `ItemType.REPAIR_BOT`. See [item fields](../item-fields/README.md). |
| Equipped module and slot / Установленный модуль и ячейка | `equippedModule`, `slotIndex` | `Ship.getEquipment()[slotIndex]` may be empty. A module carried in `getCargo()` still occupies hold space. |
| Boost duration and recharge / Действие и перезарядка ускорителя | `boostDurationMs`, `boostRechargeMs` | `Ship.getBoostDuration()` and `getBoostDelay()` both return milliseconds. For a percentage use `boostPercent`. |
| Repair interval and rate / Интервал и скорость ремонта | `hullRepairIntervalMs`, `hullPointsPerSecond` | For the original Ketar bot, `Item.getHullRepairMs()` returns 600. [Info](../../src/Main/ListItemWindow.java) displays `1.67 /s`. [PlayerEgo](../../src/GoF2/PlayerEgo.java) checks elapsed time with `>`, so keep the displayed rate separate from the flight timer. |

### Blueprints and missions

| English / Русский | Preferred identifier | Legacy names and meaning |
| --- | --- | --- |
| Blueprint and product / Чертёж и изделие | `planIndex`, `productId` | `planIndex` selects a slot in `Status.getBluePrints()`. [`BluePrint.getIndex()`](../../src/GoF2/BluePrint.java) and [`Agent.getSellBlueprintIndex()`](../../src/GoF2/Agent.java) both return the product's item ID. |
| Pending transfer / Выбрано для передачи | `pendingTons` | `Item.getBlueprintAmount()` holds the selection before `startProduction` credits the ingredient. |
| Required, supplied and remaining material / Нужно, сдано и осталось сдать | `requiredTons`, `suppliedTons`, `remainingTons` | Given an ingredient ID, use `getTotalAmount`, `getCurrentAmount` and `getRemainingAmount` respectively. [SaveSerializer](../../src/GoF2/SaveSerializer.java) stores supplied tons by product and ingredient key. |
| Production progress / Прогресс производства | `completionFraction`, `hasNoInvestedCredits` | `getCompletionRate()` averages the fraction supplied for each ingredient with equal weight. `isStarted()` tests only `investedCredits == 0`. |
| Campaign stage and milestone / Этап и сюжетная веха | `stageId`, `storyProgress` | [`Status.getCurrentCampaignMission()`](../../src/GoF2/Status.java) returns a stage ID. `getStoryProgress()` gives the V3 milestone used for difficulty and unlocks. |
| Story mission and freelance job / Сюжетное задание и подработка | `storyMission`, `freelanceMission` | `Status.getCampaignMission()` and `getFreelanceMission()` return missions from two independent slots. |
| Delivery objective / Цель доставки | `itemId`, `requiredQuantity` | [`Mission.getCommodityIndex()`](../../src/GoF2/Mission.java) identifies the requested item. `getCommodityAmount_()` gives the quantity required. |

**Khador's hand-in.** In [collect-void-essence](../../data/missions/campaign/collect-void-essence.json), the `stageKey` is `collect-void-essence`, the `ingredientKey` is `void-essence` and the `productKey` is `khador-drive`. [Campaign](../../src/GoF2/Campaign.java) credits all 5 t and resets invested credits to zero. If the player supplied nothing earlier, this completes one of the eight ingredients in the [Enhanced recipe](../../data/items/jump-drives/khador-drive.json). Progress rises from 0 to 0.125 (12.5%). `isStarted()` returns `true` both before and after the hand-in. Keep those three keys stable when renaming Java variables.
