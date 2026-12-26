# Mascot V3 assets

**Equipment icon guide** · [English](../docs/icons/README.md) · [Русский](../docs/icons/README.ru.md)

[Build.ps1](../Build.ps1) reads 612 files from [stock/data](stock/data) for both Stock and Enhanced. The source build needs no original game JAR. All 292 interface PNGs open in standard editors. BMP textures, WAV and MIDI audio, and native Mascot V3 model and animation files retain their original bytes.

Replace a file at its existing path, keeping its format, dimensions and layout. [StockAssets.ps1](../tools/StockAssets.ps1) packs 288 PNGs for the game loader and leaves the four fonts and MIDlet icon in standard PNG format. To use a separate copy of the tree, pass `-AssetDirectory` to `Build.ps1` with the directory containing `data/`. The build also reads [21 data tables](../tables/README.md).

## Item icons

Edit a **37 × 15** PNG in [items/](items/). Use a transparent background and the full English item name in kebab-case. The 25 stock classes come from attribute 2. Rhoda Vortex has a separate [time-extenders](items/time-extenders) folder.

- [items.json](../tables/stock/txt/items.json) maps each stock ID to a relative `icon` path. [content.json](../content.json) sets `particleShield.icon` for slot 176.
- [ItemAtlas.ps1](../tools/ItemAtlas.ps1) generates `data/interface/items.png` in ID order. Stock takes columns 3–33 of 176 images (5456 × 15). Enhanced keeps all 37 columns of 177 images (6549 × 15). No resampling occurs. Keep the outer three columns transparent for art shared with Stock to avoid clipping.
- To use a different tree, pass `-IconDirectory` pointing to the folder containing the class directories. Adding a file alone leaves the game unchanged. Keep the generated atlas out of `stock/data/interface/`.
- To check every slot after building both variants with the defaults, run `jjs.exe tests/CheckItemAtlas.js -- dist/GOF2-1.0.4-stock.jar dist/GOF2-1.0.4-enhanced.jar` from the repository root.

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
