# Source and asset inventory for Mascot V3 1.0.4

[Русский](sources.ru.md) · [English README](../README.md)

**Both variants build without an original game JAR.** The repository contains reconstructed Java code, editable game data and runtime assets. Changing the shape of a 3D model requires external tools. The original scenes and a Mascot exporter are absent.

## Editable source

**Yes** means this component can be rebuilt from source in the project. **No** means only the finished asset is available. You can replace it or edit PNG and BMP pixels directly.

| Component | Full control | Location | What you can change |
| --- | :---: | --- | --- |
| Enhanced | ✅ Yes | [src](../src) | 135 Java files including JSR-75 storage. [GoF2](../src/GoF2) covers gameplay, the campaign and saves. [Main](../src/Main) contains the MIDlet, menus and screens. [AE](../src/AE) handles graphics, input and audio. The code was reconstructed from V3 with Vineflower and names from DeepOpen. Some names still come from the decompiler. |
| Stock | ✅ Yes | [Source snapshot 696aac3](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/696aac30a6c171221c1dfc1f1acd1716dfc7f191/src) | 125 Java files from Git history or the directory supplied via `-StockSource`. The build reads data and assets from the current checkout. |
| Items | ✅ Yes | [data/items](../data/items) · [Field guide](item-fields.md) | 176 stock definitions and Particle Shield. JSON controls stats, prices, recipes and Enhanced overrides. Relative paths match items to their icons. |
| World and text | ✅ Yes | [data/world](../data/world) · [tables/stock](../tables/stock) · [Guide](world.md) | Individual ship, system and station definitions plus 17 tables for agents, parts, names and text. |
| Campaign | ✅ Yes | [data/missions](../data/missions) · [Guide](story.md) | JSON defines transitions, goals, rewards, dialogue and standard encounters. Java implements scene scripts and special effects. |
| Enhanced medals | ✅ Yes | [data/medals.json](../data/medals.json) · [Achievements](../src/GoF2/Achievements.java) | JSON sets display order, stable keys, names and descriptions. Java checks [award conditions](saves.md#medals-and-progress). |
| Build and checks | ✅ Yes | [Build.ps1](../Build.ps1) · [tools](../tools) · [tests](../tests) | Source for the build, packers and tests. [content.json](../content.json) holds general mod settings and [EnhancedData.json](../tools/EnhancedData.json) holds dialogue and settings label overrides. |
| Desktop save converter | ✅ Yes | [ImportSaves.ps1](../tools/ImportSaves.ps1) · [Migration guide](saves.md#migrate-older-saves) | Converts RMS and G2SV v1 or v2 using the catalogs in the matching Enhanced JAR. |

## Runtime assets and available artwork

| Asset | Full control | Files in the repository | Editing limits |
| --- | :---: | --- | --- |
| [Geometry and animation](../assets/stock/data/v3d) | ❌ No | 221 Mascot Capsule V3 figures (`.mbac`) and 78 action tables (`.mtra`) | You can substitute compatible V3 files. Editing vertices or keyframes requires external import and export tools. The original 3D scenes, rig projects and export scripts are absent. |
| [Textures](../assets/stock/data/textures) | ❌ No | Two BMPs, `space.bmp` and `spec.bmp` | Edit pixels directly. Preserve the dimensions and layout referenced by model texture coordinates. |
| [Interface](../assets/stock/data/interface) and [mod map](../assets/fog-512.png) | ❌ No | 292 stock PNGs including bitmap fonts and sprite sheets, plus the Enhanced map background | Edit PNGs directly. The repository has no layered art or font design projects. |
| [Ship icons](../assets/ships) | ✅ Yes | 37 individual 31 × 15 PNGs | Enhanced loads individual icons. Stock keeps its original atlas. |
| [Item icons](../assets/items) | ✅ Yes | 181 individual 37 × 15 PNGs | Enhanced reads individual PNGs. Stock builds an atlas. See [icon packaging](../assets/README.md#item-icons). Four drawings have no item definition yet — Polytron Boost, AB-4 Octopus, Ketar Repair Bot II and Rhoda Vortex. |
| [Sound and music](../assets/stock/data/sound) | ❌ No | 14 WAV files and 5 MIDI files | The game uses finished effects and MIDI sequences. Recording sessions and separate audio stems are absent. |

### Tracing a ship body

1. The `betty` entry (group 1) in [shipparts.json](../tables/stock/txt/shipparts.json) includes a part with `modelId: 13002`. Edit its position and rotation here. [Station assemblies](../tables/stock/txt/stationparts.json) follow the same principle.
2. [Globals.java](../src/GoF2/Globals.java) maps 13002 to `ship_00_body`. Its geometry lives in [ship_00_body.mbac](../assets/stock/data/v3d/ship_00_body.mbac). A single ship can use several model files.
3. [V3Mesh.java](../src/AE/V3Mesh.java) loads the figure and looks for an animation file with the same base name. Static parts can omit it. [PlayerStation.java](../src/GoF2/PlayerStation.java) loads a shared `stat_all.mtra` animation for some station parts.

Moving the body takes a JSON edit. Changing its silhouette requires new geometry. The [Enhanced model packer](world.md#custom-assemblies-and-models) registers additional compatible files. Some effects are procedural. For example, [TractorBeam.java](../src/GoF2/TractorBeam.java) builds the beam from a polygon strip at runtime.

## Generated files and external dependencies

The build generates `items.bin`, the Stock-only `items.png` atlas, the other binary tables, class files and the final JAR. Enhanced also generates `ModConfig`, `ItemIds`, `ItemGroup`, `ItemType`, `ShipIds`, `SystemIds`, `StationIds`, `MedalIds`, `StoryStage` and `StoryData` in the `GoF2` package. Edit the inputs above and rebuild.

[Catalog keys and text IDs](architecture.md#catalog-keys-and-text-ids) have separate roles. The game saves an object’s stable key and uses a numeric index for the current build. A text ID selects a string by position in [ru.json](../tables/stock/lang/ru/ru.json), which contains English text. For example, [EnhancedData.json](../tools/EnhancedData.json) replaces the description of Khador’s mission at ID 382. Enhanced reads medal names and descriptions directly from the generated `MedalIds`.

The [build instructions](../README.md) list external requirements including PowerShell 7, JDK 8, Java ME libraries and CLDC tools. The Java code calls the Mascot V3 API. The runtime supplies the implementation of the 3D engine. The repository contains neither that library's source nor KEmulator's source. Saves and custom key bindings are separate from the build.
