# Mascot V3 assets

**Equipment icon guide** · [English](../docs/icons/README.md) · [Русский](../docs/icons/README.ru.md)

[Build.ps1](../Build.ps1) reads 612 files from [stock/data](stock/data) for both Stock and Enhanced. The source build needs no original game JAR. All 292 interface PNGs open in standard editors. BMP textures, WAV and MIDI audio, and native Mascot V3 model and animation files retain their original bytes.

Replace a file at its existing path, keeping its format, dimensions and layout. [StockAssets.ps1](../tools/StockAssets.ps1) packs 287 shared PNGs plus the Stock atlas when applicable for the game loader and leaves the four fonts and MIDlet icon in standard PNG format. To use a separate copy of the tree, pass `-AssetDirectory` to `Build.ps1` with the directory containing `data/`. The build also reads [data tables](../tables/README.md).

## Status portrait

[StatusPanel](../src/Main/StatusPanel.java) draws one of two stock overlays on Keith’s portrait for the [medal rewards](../README.md#medals-and-rewards). Keep [Brille_schwarz.png](stock/data/interface/faces/Brille_schwarz.png) and [Brille_golden.png](stock/data/interface/faces/Brille_golden.png) at 40 × 50 with their transparent margins. The gold overlay also changes Keith’s jacket.

## Ship icons and models

Enhanced reads **31 × 15** transparent icons from [ships/](ships/) on demand. Each filename matches a [ship definition](../data/world/ships). The stock `ships_color.png` supplies the background. Stock uses the original [ship atlas](stock/data/interface/ships.png). [CheckItemIcons.js](../tests/CheckItemIcons.js) compares all 37 ships on four frames against the original atlas.

The optional `models/ships/` and `models/stations/` folders accept additional compiled Mascot files for Enhanced. Keep them separate from the 612 stock files. See [custom assemblies and models](../docs/world/README.md#custom-assemblies-and-models) for naming, textures, animation and station bounds.

## Item icons

Edit a **37 × 15** PNG in [items/](items/). Use a transparent background. Match the definition’s folder and filename stem exactly, even if the display name changes.

- The [item compiler](../docs/item-fields/README.md#editing-the-catalog) discovers JSON files and derives their PNG paths automatically. For example, [M6 A1](../data/items/beam-lasers/m6-a1-wulf.json) uses [beam-lasers/m6-a1-wulf.png](items/beam-lasers/m6-a1-wulf.png).
- **Enhanced** packages each referenced image unchanged at `data/items/<class>/<key>.png` (177 in the default catalog). [EnhancedData.js](../tools/EnhancedData.js) generates the path lookup in ModConfig. [ItemIcons](../src/AE/PaintCanvas/ItemIcons.java) decodes each PNG once on demand and retains it for the life of the game. Hangar, Info, Refinery, lounge, HUD, radar and mining share the cache.
- **Stock** only — [ItemAtlas.ps1](../tools/ItemAtlas.ps1) generates `data/interface/items.png` in ID order. Stock takes columns 3–33 of 176 images (5456 × 15). No resampling occurs. Keep the outer three columns transparent for art shared with Stock to avoid clipping.
- To use a different tree, pass `-IconDirectory` pointing to the folder containing the class directories. A PNG without a definition stays out of the game. Keep the generated atlas out of `stock/data/interface/`.
- To check the Stock pixels and exact Enhanced PNG bytes after building both variants with the defaults, run `jjs.exe tests/CheckItemAtlas.js -- dist/GOF2-1.0.4-stock.jar dist/GOF2-1.0.4-enhanced.jar` from the repository root.

To test lazy loading and pixel placement with KEmulator nnx64 2.22.1, set `$kem` to its directory and run from the project root using JDK 8 and the default Enhanced build. The test uses an in-memory AWT image surface.

```powershell
java -Xverify:all '-Djava.awt.headless=true' -cp "dist/GOF2-1.0.4-enhanced.jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar" jdk.nashorn.tools.Shell tests/CheckItemIcons.js
```

## Enhanced artwork

[EnhancedData.js](../tools/EnhancedData.js) reads these additions from `assets/` even when you change `-AssetDirectory`.

- Keep the five backgrounds in `item_types.png` and the selected background in `item_types_sel.png` at 31 × 15. The build extends their center columns to the width in [content.json](../content.json) (`interface.itemCellWidth`, 37 by default). This changes the display cell width while preserving each sprite.
- Enhanced uses [fog-512.png](fog-512.png) when the stock `data/interface/fog.png` is unchanged. A replacement in the stock tree takes precedence. Use 512 × 512 for the enhanced map.
- The standalone Polytron Boost, AB-4 Octopus, Ketar Repair Bot II and Rhoda Vortex PNGs are design assets. The build does not add these items to the game.

## Optional resource checks

To check packing alone, run the same `Create` step as the source build from the repository root. The resulting archive contains only assets. Use `Build.ps1` for a playable game.

```powershell
./tools/StockAssets.ps1 -Mode Create -OutputJar ./assets-only.jar
```

For comparison with an existing [Mascot V3 1.0.4 JAR](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar), set `$base` to its path. Export into a separate directory to preserve local edits.

```powershell
./tools/StockAssets.ps1 -Mode Export -BaseJar $base -AssetDirectory ./exported-assets
./tools/StockAssets.ps1 -Mode Verify -BaseJar $base
./tools/StockAssets.ps1 -Mode Repack -BaseJar $base -OutputJar ./stock-assets.jar
```

`Verify` compares generated atlas pixels and checks the other assets byte for byte. `Export` preserves the original monolithic atlas in the separate export folder. `Repack` produces an exact copy of the original JAR when all stock files match. Both commands accept `-AssetDirectory`.
