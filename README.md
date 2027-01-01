# Galaxy on Fire 2 Java ME 1.0.4 Enhanced

**Languages** · English · [Русский](README.ru.md) · [Continue development](AGENTS.md#start-without-chat-history) · [Open pull requests](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pulls)

We target **KEmulator on modern PCs**. Support for legacy phones is out of scope. We are refactoring the reconstructed source and fixing bugs while preserving original V3 gameplay and the [intentional changes in Enhanced](#gameplay-changes). Content expansion comes after this work. A standalone Windows port is a long-term goal.

We plan [two editions of Enhanced](docs/editions/README.md). Both keep the revised interface, bug fixes, Phantom at Ko-on and five gold medals, including the black sunglasses and wingman payments for Void Terror.

- **Enhanced Classic** keeps the original V3 content with the full Enhanced balance, including mining, refining, prices, recipes and cloaking.
- **Enhanced Extended** adds content to Classic. The first addition is Particle Shield, its blueprint and its seller.

**Available today.** The default Enhanced build is the starting point for Extended. Classic is still planned. Stock is the clean **Mascot Capsule V3** comparison build. Enhanced and Stock use Java sources, 612 stock files, individual item icons and JSON tables. Neither requires the original game JAR. Optional saves and KEmulator key bindings belong in [release packages](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases) only.

[**Guides**](docs/README.md) · [Sources and assets](docs/sources/README.md) · [Roadmap](ROADMAP.md) · [Architecture](docs/architecture/README.md) · [Tests](tests/README.md)

## Build on Windows

Use PowerShell 7, a full JDK 8 with Nashorn (`javac.exe` and `jjs.exe`) and the Java ME tools from [DeepOpen code/build](https://github.com/BaalNetbek/DeepOpen/tree/main/code/build). Both variants need `libs/cldc11.jar`, `libs/midp21.jar`, `libs/jsr135.jar`, `libs/mascotv3.jar`, `libs/nokiaui.jar`, `tools/preverify.exe` and `tools/preverify2.exe`. Keep the two executables together. Enhanced also requires `libs/jsr75_file.jar` from the same SDK.

From a full checkout, replace the example paths and run the commands for the variants you need. The [regression suite](#checks) builds its own temporary JARs.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk8'
$env:GOF2_J2ME_SDK = 'C:\path\to\DeepOpen-main\code\build'
./Build.ps1
./Build.ps1 -Variant Stock
```

| Command | Output | Java classes |
| --- | --- | --- |
| `./Build.ps1` | `dist/GOF2-1.0.4-enhanced.jar` | 135 Java sources plus generated `ModConfig`, `ItemIds`, `ItemGroup`, `ItemType`, `ShipIds`, `SystemIds`, `StationIds`, `MedalIds`, `StoryStage` and `StoryData` |
| `./Build.ps1 -Variant Stock` | `dist/GOF2-1.0.4-stock.jar` | 125 sources from the [clean V3 snapshot](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/696aac30a6c171221c1dfc1f1acd1716dfc7f191) |

**ZIP or shallow clone.** Enhanced uses the files in the branch ZIP. Stock reads the original Java tree from local Git history using `git archive`. If that history is missing, unpack the [clean source ZIP](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/archive/696aac30a6c171221c1dfc1f1acd1716dfc7f191.zip) and pass its `src` directory to the current script.

```powershell
./Build.ps1 -Variant Stock -StockSource 'C:\path\to\clean\src'
```

Both variants use the current base definitions in `data/items` and `data/world`, tables and assets. Keep these shared inputs unchanged for a clean Stock comparison. Use `-OutputJar` to choose another output path.

**[Saves in KEmulator](docs/saves/README.md).** Enhanced uses G2SV v3. Close the game and use the [converter](tools/ImportSaves.ps1) to import RMS saves.

## Gameplay changes

The following details describe the current Enhanced build. The [edition comparison](docs/editions/README.md#where-the-editions-differ) lists which content is exclusive to Extended.

### Particle Shield and blueprint

- Mashon Redal sells the Particle Shield blueprint for 160,000 credits on K’ane in the Ni’mrrod system. He stays in the Space Lounge after the sale.
- The shield has 380 capacity and a recharge time of 55,000 ms. Crafting requires a Fluxed Matter Shield, 10 Pure Wueterion, 30 Nanotech, 20 Energy Cells and 25 Microchips.
- Stock equipment and missile blueprints use rounded PC Full HD prices. Primary weapon blueprints cost one quarter of their rounded PC Full HD prices, with Wolverine set to 30,000 credits. The Khador Drive remains a story reward. Prices are editable in `blueprintPrice` in the [item definition](data/items).

### Mining

- Drill Info shows **Core Yield**, the number of cores awarded on a successful core extraction, subject to free cargo space. Gunant’s Drill yields 3 cores. Other drills default to 1. Cores take priority and ordinary ore fills the remaining space.
- Ore cores and Void Essence use five times their stock price ranges.
- The ten ordinary ore names end in **Ore**, as in **Gold Ore** and **Titan Ore**. Their cores are named **Pure Gold**, **Pure Titanium** and so on. Info shows the type **Pure Material** and explains mining and refining. **Void Crystals** and **Void Essence** keep their names.
- Khador asks for 5 Void Essence from class A asteroids in Void space and credits it toward the Khador Drive recipe. The recipe also uses one unit each of Pure Hacekaite, Pure Wolperite and Pure Wueterion.
- The Shadow Ninja, Gunant’s Drill, T’yol, Fluxed Matter Shield and Rhoda Blackhole recipes use the updated mix of pure materials and components.
- In the Hangar, open **Refinery** between Shop and Blueprints. Ore uses the same icons as in Shop. Select an ore, choose **Refine**, pick the number of batches with left/right and confirm with Fire. Each batch turns 30 t of ore into 1 t of the matching Pure material, with no credit fee. Void Crystals and Void Essence are excluded.

### Cloaking

- Shadow Ninja cloaks the ship for up to 40 seconds and recharges in 14.5 seconds. Sight Suppressor II recharges in 13.5 seconds and U’tool in 5 seconds. Each device starts a full recharge when the cloak ends, including manual deactivation.
- Shadow Ninja’s base price ranges from 79,800 to 91,699 credits before station adjustments.

See [cloaking in both editions](docs/editions/README.md#cloaking) for the shared timings and an example of manual shutdown.

### Ships and pricing

- Phantom is always stocked at Ko-on. It uses standard ship pricing regardless of medals.
- Ship prices and trade-in values in the Hangar use the base price with a discount equal to the station’s tech level as a percentage. Phantom’s base price is 332,200 credits, giving a price of 315,590 at tech level 5 on Ko-on.

### Space Lounge buyers

Buyers request cargo only. They never ask for weapons or equipment, including Particle Shield. Their terms stay the same across conversations and reloads until the station refreshes its stock.

### Medals and rewards

Enhanced has five gold medals. Open **Status → Medals**, select any medal and press **Info** to see its requirements from the start. Use Up and Down to scroll long lists. [Collection progress](docs/medals/README.md#rewards-and-reloads) follows the catalogs in the current build.

| Medal | Requirement | Info |
| --- | --- | --- |
| Veteran | Start the game | Description |
| Geologist | Drill all 11 types of cores from class A asteroids, including Void Essence | Count and missing cores. Refining ore does not count. |
| Explorer | Dock at all 100 stations across 22 systems | Count only. Use the map to find unvisited stations. |
| Engineer | Build each of the 14 blueprint products at least once. The campaign grants the Khador Drive blueprint. | Count and missing products. Each `???` becomes a product name when you obtain its blueprint. The entry disappears after the first build. |
| Void Terror | Complete the campaign | Description |

- **Void Terror** gives Keith black sunglasses on the Status screen. Wingmen in Space Lounges now pay you to join your squad, even at zero credits.
- **All five gold medals** replace the black sunglasses with gold ones and unlock the VoidX for purchase at Thynome.

### Interface

- The menu omits the obsolete Online tab.
- **Status** shows Keith’s ship, credits, fire power, defense and reputation. Press Right for **Medals** and Right again for **Statistics**, where level and playing time appear first. Check **Medals → Explorer → Info** for station visits.
- Info uses **Recharge time** for weapons, boosters and cloaks. Positive percentage bonuses for boosters, steering nozzles and cargo compressors display a leading `+`.
- The [Hangar](docs/interface/README.md) and Info screens use 37 × 15 item cells. The Hangar groups items by type when buying and selling.
- Info shows shield recharge time and recovery rate, plus hull and armor repair rates for repair bots. The map uses a 512 × 512 background by default.

## Customize the build

Use this section to find the file to edit when making your own build. After editing, rerun [Build.ps1](Build.ps1).

| To change | Edit | Alternate input |
| --- | --- | --- |
| Items, stats, recipes and blueprint prices | [data/items](data/items) · [Format](docs/item-fields/README.md) | `-ItemDirectory` |
| Particle Shield seller, core price multiplier, ship stock and cell width | [content.json](content.json) | `-ContentFile` |
| Medal order and English text | [data/medals.json](data/medals.json) · [Rules and keys](docs/medals/README.md#editing-the-catalog) | |
| Khador and wingman dialogue, hints and settings labels | [tools/EnhancedData.json](tools/EnhancedData.json) | |
| Ships, systems and stations | [data/world](data/world) · [Editing guide](docs/world/README.md) | `-WorldDirectory` for Enhanced |
| Story missions, dialogue and rewards | [data/missions](data/missions) · [Campaign guide](docs/story/README.md) | `-MissionDirectory` for Enhanced |
| Ship icons in Enhanced | [assets/ships](assets/ships) | `-ShipIconDirectory` |
| Extra Mascot models in Enhanced | `assets/models/` · [File formats](docs/world/README.md#custom-assemblies-and-models) | `-ModelDirectory` |
| Agents, stock assemblies and text | [tables/stock](tables/stock) · [Table guide](tables/README.md) | `-TableDirectory` |
| Stock images, sounds, textures, models and animations | [assets/stock](assets/stock) · [Asset guide](assets/README.md) | `-AssetDirectory` |
| Item icons by class, including Particle Shield | [assets/items](assets/items) · [Icon packaging](assets/README.md#item-icons) | `-IconDirectory` |
| Enhanced map background | [assets/fog-512.png](assets/fog-512.png) | |

Match the class folder and filename for each **37 × 15** PNG and its JSON. For example, [AB-3](data/items/tractor-beams/ab-3-kingfisher.json) uses [this icon](assets/items/tractor-beams/ab-3-kingfisher.png). The `enhanced` overrides apply only to the mod. Preserve the original slots for legacy imports.

### Item keys and Hangar order

- Enhanced discovers item definitions by filename and sorts extra keys after the [fixed slots](tools/legacy-slots.json). Keep the file stem stable for recipes, `visualFrom` and saves. Change `name` to edit the label.
- Edit [order.json](data/items/order.json) to move a type within its group or an item within its type. New items default to the end of their type. Technology level has no effect on order. Display changes leave slot order, trading and saves intact.
- [Beam lasers](data/items/beam-lasers) group the Wulf, Cougar and Wolverine separately. Enhanced shows **Beam Laser** in Info. All three still use the V3 laser slot and their original combat visuals.

The [equipment icon guide](docs/icons/README.md) shows how the designs change across tiers and how to verify Particle Shield with a pixel overlay.

Polytron Boost, AB-4 Octopus, Ketar Repair Bot II and Rhoda Vortex have concept icons only. Particle Shield is playable. Enhanced caches individual PNGs on first use. Stock retains its atlas.

### Ships, systems, stations and story

The [legacy layout](tools/legacy-slots.json) fixes the slots of 37 ships, 22 systems, 100 stations and 46 campaign stages. Leave it unchanged. For ships, systems and stations, the JSON filename supplies the permanent key. Edit `name` to change the displayed name.

| Change | Edit |
| --- | --- |
| Phantom's name, slots, price and preview | [phantom.json](data/world/ships/phantom.json) · [31 × 15 icon](assets/ships/phantom.png) |
| Ship availability at Ko-on | The `ship` and `station` keys under `shipStock` in [content.json](content.json) |
| K’ane's tech level and planet | [kane.json](data/world/stations/kane.json) |
| Orbits, neighbors, jumpgate and regional drink | [union.json](data/world/systems/union.json) |
| Void Essence delivery | [collect-void-essence.json](data/missions/campaign/collect-void-essence.json) |

Enhanced discovers ships, systems and stations in [data/world](data/world) automatically. Extra keys are sorted within each catalog. The [world guide](docs/world/README.md) covers models, availability, routes, pricing and freelance jobs. Mashon’s system comes from his station. Stock agents retain independent system and station references.

### Story missions

All 46 original stages have [individual JSON files](data/missions/campaign). For [additional missions](docs/story/README.md), the compiler reads stage keys from [data/missions/ids.json](data/missions/ids.json). Their order in that list sets their numeric slots. The `next` links control play order. Saves use stable stage keys. Stock keeps its original campaign.

## Java source and compatibility

- [src/AE](src/AE) contains Mascot V3 rendering, input, audio and math.
- [src/GoF2](src/GoF2) contains the game state, combat, mining, missions and [save handling](src/GoF2/RecordHandler.java).
- [src/Main](src/Main) contains the MIDlet and screens, including the [Hangar](src/Main/HangarWindow.java) and [Space Lounge](src/Main/SpaceLounge.java).
- [tools/EnhancedData.js](tools/EnhancedData.js) applies the mod to the packed resources and generates Java constants in a temporary directory. The old [bytecode scripts](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/5b3abf5d3160523d0271565cb46fd8f1b4b5583d/patches) remain in Git history.

### Where to change game rules

- [catalog.json](tools/catalog.json) defines shared asset and table counts and stock table sizes for validation and code generation. [ItemDefinition](src/GoF2/ItemDefinition.java) stores shared attributes and recipes. Each item instance holds its own price and quantity.
- [Generator](src/GoF2/Generator.java) builds station inventories. For buying and selling items, follow [HangarList](src/Main/HangarList.java) and [Item.transaction](src/GoF2/Item.java). [HangarTransactions](src/GoF2/HangarTransactions.java) handles pricing, ship exchange and refining.
- [Campaign](src/GoF2/Campaign.java) applies objectives and rewards from `StoryData`. [Status](src/GoF2/Status.java) tracks the current stage and the last V3 milestone.
- [RecordHandler](src/GoF2/RecordHandler.java) manages slots. [SaveSerializer](src/GoF2/SaveSerializer.java) defines G2SV and [FileStorage](src/GoF2/FileStorage.java) handles JSR-75 file access.

The original Particle Shield and seller slots remain fixed for legacy data. [G2SV v3](docs/saves/README.md) tracks production by product and ingredient keys. Test recipe edits with a copy of a slot containing work in progress.

The Java sources were reconstructed from V3 1.0.4 with [DeepOpen naming information](https://github.com/BaalNetbek/DeepOpen/tree/main/Recaf/GoF2/V3_1.0.4) and Vineflower 1.11.2. Some variable names still come from the decompiler. The compiler targets Java 1.3 source and 1.1 class files with an empty application classpath. CLDC preverification and packaging produce a MIDP 2.0 JAR with fixed timestamps. For repeatable hashes use the same tool versions.

## Checks

After setting `JAVA_HOME` and `GOF2_J2ME_SDK`, run the [regression suite](tests/README.md#run-the-suite) with KEmulator nnx64 2.22.1. It compares current code against fixed inputs, checks the working catalogs and tests temporary additions without opening the emulator window.

```powershell
./Test.ps1 -EmulatorDirectory 'C:\path\to\KEmulator'
```

Add `-LegacySave` with a disposable copy of a Stock `1.rms` record to check loading and conversion. Read the skipped checks in the summary.

Additional checks cover [save migration and recovery](docs/saves/README.md#checks), [world and icons](docs/world/README.md#checks) and the [campaign with temporary missions](docs/story/README.md#checks). The headless tests exercise specific scenarios. A complete playthrough remains unverified.
