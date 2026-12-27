# Galaxy on Fire 2 Java ME 1.0.4 Enhanced Extended

**Languages** · English · [Русский](README.ru.md)

[Source code, 3D models and other assets](docs/sources.md)

Build **Mascot Capsule V3** from Java, 612 stock files, individual item icons and JSON tables. The default build includes the mod. Both variants compile from source without an original game JAR. Optional saves and KEmulator key bindings belong in [release packages](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases) only.

## Build on Windows

Use PowerShell 7, a full JDK 8 with Nashorn (`javac.exe` and `jjs.exe`) and the Java ME tools from [DeepOpen code/build](https://github.com/BaalNetbek/DeepOpen/tree/main/code/build). The build uses seven files under the SDK directory – `libs/cldc11.jar`, `libs/midp21.jar`, `libs/jsr135.jar`, `libs/mascotv3.jar`, `libs/nokiaui.jar`, `tools/preverify.exe`, `tools/preverify2.exe`. Keep the two executables together. No other game or DeepOpen subproject is required.

From a full checkout of this branch, replace the example paths and run the commands for the variants you need.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk8'
$env:GOF2_J2ME_SDK = 'C:\path\to\DeepOpen-main\code\build'
./Build.ps1
./Build.ps1 -Variant Stock
```

| Command | Output | Java classes |
| --- | --- | --- |
| `./Build.ps1` | `dist/GOF2-1.0.4-enhanced.jar` | 129 Java sources plus generated `ModConfig`, `ItemIds`, `ItemGroup`, `ItemType`, `ShipIds`, `SystemIds`, `StationIds` and `StoryStage` |
| `./Build.ps1 -Variant Stock` | `dist/GOF2-1.0.4-stock.jar` | 125 sources from the [clean V3 snapshot](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/696aac30a6c171221c1dfc1f1acd1716dfc7f191) |

**ZIP or shallow clone.** Enhanced works directly from the branch ZIP. Stock reads the original Java tree from local Git history using `git archive`. If that history is missing, unpack the [clean source ZIP](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/archive/696aac30a6c171221c1dfc1f1acd1716dfc7f191.zip) and pass its `src` directory to the current script.

```powershell
./Build.ps1 -Variant Stock -StockSource 'C:\path\to\clean\src'
```

Both variants use the current stock tables and assets. Keep those directories unchanged for a clean baseline. Use `-OutputJar` to choose another output path.

**Testing in KEmulator.** Give each variant a separate copy of the RMS directory. The MIDlet name and vendor match, so both games can see the same saves in a shared profile. Enhanced reads stock progress and appends the 14th blueprint and new recipe progress when saving. Stock cannot safely load an Enhanced save containing item 176.

## Gameplay changes

### Particle Shield and blueprint

- Mashon Redal sells the Particle Shield blueprint for 160,000 credits on K’ane in the Ni’mrrod system. He stays in the Space Lounge after the sale.
- The shield has 380 capacity and a recharge time of 55,000 ms. Crafting requires a Fluxed Matter Shield, 10 Pure Wueterion, 30 Nanotech, 20 Energy Cells and 25 Microchips.
- Stock equipment and missile blueprints use rounded PC Full HD prices. Primary weapon blueprints cost one quarter of their rounded PC Full HD prices, with Wolverine set to 30,000 credits. The Khador Drive remains a story reward. Prices are editable in `blueprintPrice` in the [item definition](data/items).

### Mining

- Drill Info shows **Core Yield**, the number of cores awarded on a successful core extraction, subject to free cargo space. Gunant’s Drill yields 3 cores. Other drills default to 1. Cores take priority and ordinary ore fills the remaining space.
- Ore cores and Void Essence use five times their stock price ranges.
- The ten ordinary cores are named **Pure Gold**, **Pure Titanium**, and so on. Their Info description covers both mining and refining. Void Essence keeps its name.
- Khador asks for 5 Void Essence from class A asteroids in Void space and credits it toward the Khador Drive recipe. The recipe also uses one unit each of Pure Hacekaite, Pure Wolperite and Pure Wueterion.
- The Shadow Ninja, Gunant’s Drill, T’yol, Fluxed Matter Shield and Rhoda Blackhole recipes use the updated mix of pure materials and components.
- In the Hangar, open **Refinery** between Shop and Blueprints. Ore uses the same icons as in Shop. Select an ore, choose **Refine**, pick the number of batches with left/right and confirm with Fire. Each batch turns 30 t of ore into 1 t of the matching Pure material, with no credit fee. Void Crystals and Void Essence are excluded.

### Cloaking

- Cloaks use the full-game durations. The J2ME cooldown combines the full-game activation charge time and the 7-second Normal cooldown, with U’tool set to 5 seconds. The cooldown starts when the cloak ends, including manual deactivation.
- Shadow Ninja’s configured item price range is 59,800 to 91,699 credits.

### Ships and pricing

- Phantom is always stocked at Ko-on. It uses standard ship pricing regardless of medals.
- Ship prices and trade-in values in the Hangar use the base price with a discount equal to the station’s tech level as a percentage. Phantom’s base price is 332,200 credits, giving a price of 315,590 at tech level 5 on Ko-on.

### Medals and rewards

- The mod removes 29 medals that rewarded grinding, trivial actions or redundant milestones. The eight remaining medals are **Veteran, Void Terror, Space Tourist, Explorer, Geologist, Adv. Geologist, Handyman and Engineer**.
- Gold Handyman requires owning all 14 blueprints. Gold Engineer requires completing all 14 distinct blueprints.
- Gold in all eight medals unlocks VoidX for purchase at Thynome and Keith’s golden portrait.

### Interface

- The menu omits the obsolete Online tab.
- Info uses **Recharge time** for weapons, boosters and cloaks. Positive percentage bonuses for boosters, steering nozzles and cargo compressors display a leading `+`.
- The Hangar and Info screens use 37 × 15 item cells. The Hangar groups items by type when buying and selling.
- Info shows shield recharge time and recovery rate, plus hull and armor repair rates for repair bots. The map uses a 512 × 512 background by default.

## Customize the build

Use this section to find the file to edit when making your own build. After editing, rerun [Build.ps1](Build.ps1).

| To change | Edit | Alternate input |
| --- | --- | --- |
| Items, stats, recipes and blueprint prices | [data/items](data/items) · [Format](docs/item-fields.md) | `-ItemDirectory` |
| Particle Shield seller, core price multiplier, medals, ship stock and cell width | [content.json](content.json) | `-ContentFile` |
| Khador dialogue | [tools/EnhancedData.json](tools/EnhancedData.json) | |
| Ships, systems and stations | [data/world](data/world) · [Editing guide](docs/world.md) | `-WorldDirectory` for Enhanced |
| Ship icons in Enhanced | [assets/ships](assets/ships) | `-ShipIconDirectory` |
| Extra Mascot models in Enhanced | `assets/models/` · [File formats](docs/world.md#custom-assemblies-and-models) | `-ModelDirectory` |
| Agents, stock assemblies and text | [tables/stock](tables/stock) · [Table guide](tables/README.md) | `-TableDirectory` |
| Stock images, sounds, textures, models and animations | [assets/stock](assets/stock) · [Asset guide](assets/README.md) | `-AssetDirectory` |
| Item icons by class, including Particle Shield | [assets/items](assets/items) · [Icon packaging](assets/README.md#item-icons) | `-IconDirectory` |
| Enhanced map background | [assets/fog-512.png](assets/fog-512.png) | |

Match the class folder and filename for each **37 × 15** PNG and its JSON. For example, [AB-3](data/items/tractor-beams/ab-3-kingfisher.json) uses [this icon](assets/items/tractor-beams/ab-3-kingfisher.png). The `enhanced` overrides apply only to the mod. Preserve IDs and recipe slot order for save compatibility.

### Item keys and Hangar order

- Use the filename stem as a stable key in recipes and `visualFrom`. The English name is independent. Add the key of a new item once at the end of [ids.json](data/items/ids.json). The build uses its position for binary tables and saves. Never reorder this file.
- Edit [order.json](data/items/order.json) to move a type within its group or an item within its type. New items default to the end of their type. Technology level has no effect on order. Display changes leave slot order, trading and saves intact.
- [Beam lasers](data/items/beam-lasers) group the Wulf, Cougar and Wolverine separately. Enhanced shows **Beam Laser** in Info. All three still use the V3 laser slot and their original combat visuals.

The [equipment icon guide](docs/icons/README.md) shows how the designs change across tiers and how to verify Particle Shield with a pixel overlay.

The four standalone PNGs for Polytron Boost, AB-4 Octopus, Ketar Repair Bot II and Rhoda Vortex are artwork for future items. Particle Shield is playable. Enhanced loads separate PNGs on first use and caches them across screens. Stock retains its atlas.

### Ships, systems, stations and story

The [base registry](tools/world-keys.json) fixes the slots of 37 ships, 22 systems, 100 stations and 46 campaign states. Keep this order for saves and dialogue. Each ship, system and station has its own JSON file. Edit `name` to change the displayed name. The filename is its permanent key.

| Change | Edit |
| --- | --- |
| Phantom's name, slots, price and preview | [phantom.json](data/world/ships/phantom.json) · [31 × 15 icon](assets/ships/phantom.png) |
| Ship availability at Ko-on | The `ship` and `station` keys under `shipStock` in [content.json](content.json) |
| K’ane's tech level and planet | [kane.json](data/world/stations/kane.json) |
| Orbits, neighbors, jumpgate and regional drink | [union.json](data/world/systems/union.json) |
| Void Essence delivery | `StoryStage.COLLECT_VOID_ESSENCE` in [Campaign.java](src/GoF2/Campaign.java) |

To add content to Enhanced, append a key to [data/world/ids.json](data/world/ids.json) and supply its definition and assets. The [world guide](docs/world.md) covers model reuse, new Mascot files, availability, routes, pricing and freelance jobs. Mashon's system comes from his station. Stock agents retain independent system and station references. Story transitions, scenes and radio messages remain in Java.

## Java source and compatibility

- [src/AE](src/AE) contains Mascot V3 rendering, input, audio and math.
- [src/GoF2](src/GoF2) contains the game state, combat, mining, missions and [save handling](src/GoF2/RecordHandler.java).
- [src/Main](src/Main) contains the MIDlet and screens, including the [Hangar](src/Main/HangarWindow.java) and [Space Lounge](src/Main/SpaceLounge.java).
- [tools/EnhancedData.js](tools/EnhancedData.js) applies the mod to the packed resources and generates Java constants in a temporary directory. The old [bytecode scripts](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/5b3abf5d3160523d0271565cb46fd8f1b4b5583d/patches) remain in Git history.

### Where to change game rules

- [catalog.json](tools/catalog.json) defines shared asset and table counts and stock table sizes for validation and code generation. [ItemDefinition](src/GoF2/ItemDefinition.java) stores shared attributes and recipes. Each item instance holds its own price and quantity.
- [Generator](src/GoF2/Generator.java) builds station inventories. [HangarTransactions](src/GoF2/HangarTransactions.java) handles prices, trades and refining. [HangarWindow](src/Main/HangarWindow.java) handles drawing and input.
- [Campaign](src/GoF2/Campaign.java) sets up story stages and grants rewards. [Status](src/GoF2/Status.java) tracks the current stage. [RecordHandler](src/GoF2/RecordHandler.java) keeps the RMS layout independent of catalog sizes and reads saves that predate the `RCP1` recipe progress block.
- Enhanced appends [optional records](docs/item-fields.md#save-compatibility) after `RCP1` for price histories from ID 176 onward and progress on additional blueprints.

Keep Particle Shield ID 176, seller ID 16 and the five blueprint slots stable. Recipe progress is stored by slot. Test recipe edits with a save where production has yet to start. World extensions use `SYS1` and `STN1` after the legacy RMS data. Older builds cannot load entities outside their own catalogs. Use separate test slots.

The Java sources were reconstructed from V3 1.0.4 with [DeepOpen naming information](https://github.com/BaalNetbek/DeepOpen/tree/main/Recaf/GoF2/V3_1.0.4) and Vineflower 1.11.2. Some variable names still come from the decompiler. The compiler targets Java 1.3 source and 1.1 class files with an empty application classpath. CLDC preverification and packaging produce a MIDP 2.0 JAR with fixed timestamps. For repeatable hashes use the same tool versions.

## Checks

Stock matches the prior build byte for byte. Headless checks with KEmulator nnx64 2.22.1 cover all 177 item icons, 37 ship icons, ship models, 22 local maps and the scenes at 100 stations. See the [world checks](docs/world.md#checks). The full campaign has yet to be played through.

To run [the tests](tests/CheckGame.js) without opening a window, build both variants with their default settings, then set the path to the emulator directory.

```powershell
$kem = 'C:\path\to\KEmulator'
foreach ($variant in 'stock', 'enhanced') {
    $cp = "dist/GOF2-1.0.4-$variant.jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar"
    & "$env:JAVA_HOME/bin/java.exe" -Xverify:all '-Djava.awt.headless=true' -cp $cp jdk.nashorn.tools.Shell tests/CheckGame.js -- $variant
    if ($LASTEXITCODE) { throw "Failed checks for $variant" }
}
```

For an in-memory save round trip, append the path to a **copy** of a stock `1.rms` record after `-- $variant` on the Java line. Use the actual slot data, separate from its preview. Without it only the save check is skipped. For Enhanced you can also supply a copy of a modded slot. Both builds check equipment stats and prices. Enhanced also checks station inventories, setup and rewards for story stages 0–45, partial recipe progress, refining, core priority with limited cargo, Khador's hand-in, Mashon's sale, Particle Shield production, blueprint medals, VoidX availability and Phantom pricing.
