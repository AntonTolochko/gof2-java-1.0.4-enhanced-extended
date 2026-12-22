# Stock Mascot V3 assets

**Equipment icon guide** · [English](../docs/icons/README.md) · [Русский](../docs/icons/README.ru.md)

`stock/` mirrors the paths in the original JAR for 613 assets across `data/interface`, `data/sound`, `data/textures` and `data/v3d`. All 293 PNGs open in standard editors. BMP, WAV, MIDI and native Mascot V3 model and animation files retain their original bytes.

Replace a file at its existing path with the same format, keeping the dimensions and layout expected by the game. The build reads this tree before the mod patches, packs PNGs in the format expected by their original loaders and overlays changed assets. To build from a separate copy of the complete tree, pass `-AssetDirectory` to `Build.ps1`. External data tables are in [tables/stock](../tables/stock).

- Keep the stock layout of `items.png`, `item_types.png` and `item_types_sel.png`. The build extends these atlases for the mod. Edit `particle-shield.png` in this directory to change the mod's added shield icon.
- The default build uses `fog-512.png` in this directory. Changing `stock/data/interface/fog.png` takes precedence over that default. Keep the 512 × 512 dimensions for replacements.

## Export, verify and repack

Run these commands from the repository root with the original Mascot V3 1.0.4 JAR. Export into a separate directory to preserve local edits.

```powershell
./tools/StockAssets.ps1 -Mode Export -BaseJar $base -AssetDirectory ./exported-assets
./tools/StockAssets.ps1 -Mode Verify -BaseJar $base
./tools/StockAssets.ps1 -Mode Repack -BaseJar $base -OutputJar ./stock-assets.jar
```

`Verify` compares the repacked bytes of every asset with its original JAR entry. `Repack` produces an exact copy of the original JAR when all stock files match. Both commands accept `-AssetDirectory`.
