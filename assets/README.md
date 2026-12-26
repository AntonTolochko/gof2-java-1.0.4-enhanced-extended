# Stock Mascot V3 assets

**Equipment icon guide** · [English](../docs/icons/README.md) · [Русский](../docs/icons/README.ru.md)

[Build.ps1](../Build.ps1) reads 613 files from [stock/data](stock/data) for both Stock and Enhanced. The source build needs no original game JAR. All 293 interface PNGs open in standard editors. BMP textures, WAV and MIDI audio, and native Mascot V3 model and animation files retain their original bytes.

Replace a file at its existing path, keeping its format, dimensions and layout. [StockAssets.ps1](../tools/StockAssets.ps1) packs 288 PNGs for the game loader and leaves the four fonts and MIDlet icon in standard PNG format. To use a separate copy of the tree, pass `-AssetDirectory` to `Build.ps1` with the directory containing `data/`. The build also reads [21 data tables](../tables/README.md).

## Enhanced artwork

[EnhancedData.js](../tools/EnhancedData.js) reads these additions from `assets/` even when you change `-AssetDirectory`.

- Keep all 176 sprites in `data/interface/items.png` at 31 × 15 pixels. The build appends [particle-shield.png](particle-shield.png) as a transparent 31 × 15 sprite at index 176.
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

`Verify` compares the repacked bytes of every asset with its original JAR entry. `Repack` produces an exact copy of the original JAR when all stock files match. Both commands accept `-AssetDirectory`.
