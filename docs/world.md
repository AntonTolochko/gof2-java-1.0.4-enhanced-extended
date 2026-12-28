# Editing the Enhanced world

[Русский](world.ru.md) · [Build guide](../README.md) · [Binary tables](../tables/README.md)

The default catalogs still contain 37 ships, 22 systems and 100 stations. The changes below are supported in Enhanced. Stock uses the same base definitions, its original ship atlas and the original table sizes.

## Keys and saves

1. Copy a definition in [data/world](../data/world) into the same subfolder. Use a unique lowercase filename starting with a letter. Digits and hyphens are allowed. The filename without `.json` is the key.
2. Append the key to the matching array in [ids.json](../data/world/ids.json). All three arrays start empty. The [base registry](../tools/world-keys.json) already reserves all V3 slots. Keep every published key in its current position. Change `name` for display.
3. Build with `./Build.ps1`. For an isolated experiment, copy the complete world folder and pass `-WorldDirectory`. The equivalents for ship icons and extra models are `-ShipIconDirectory` and `-ModelDirectory`.

Before publishing new IDs, append their keys to [released-ids.json](../tools/released-ids.json) in the same slot order. Keep the existing prefix intact. Normal builds check this independent snapshot against item, ship, station, system and story keys, including custom catalog directories. Stock checks only its own slots.

[G2SV saves](saves.md) store visited station, visited system and system visibility flags with counts in `WRLD`. Appended systems start with their configured visibility. The legacy RMS importer reads the original 100 stations and 22 systems plus optional `SYS1` and `STN1` records. Test new catalogs on a copy. Keep equipment slot counts stable on released hulls.

## Ships

Use [Phantom](../data/world/ships/phantom.json) as a template. Supply a transparent **31 × 15** PNG at `assets/ships/<key>.png`. The four race backgrounds are shared. Enhanced loads each icon on demand and caches it. Stock retains [ships.png](../assets/stock/data/interface/ships.png).

| Field | Effect |
| --- | --- |
| `model` | A base ship key reuses its assembly. A custom object defines a separate group of parts. |
| `previewDistance`, `hangarOffset` | Camera distance in Info and longitudinal offset for the model. Start with the values from the donor hull. |
| `randomShop`, `randomNpc` | Independent eligibility for ordinary inventory and generic fighters. Keep at least five shop candidates and one NPC. |
| `guaranteedStation` | Optional station key. Adds an offer only when random selection skipped that hull. The existing `shipStock` entry in [content.json](../content.json) takes precedence for its hull. |

The Vossk and Void fighter rules, campaign spawns and the gold medal check for VoidX remain in Java. Keep those special ships out of ordinary pools. The current slot limits are four primary, four secondary, one turret and fifteen equipment slots.

## Systems and stations

- Start with [Union](../data/world/systems/union.json) and [Kappa](../data/world/stations/kappa.json). Use `terran`, `vossk`, `nivelian` or `midorian` for `race`. Set `safety` to 0–3, `position` to three coordinates in 0–100, `starTexture` to 0–9 and `starRGB` to three color components. Stations use `techLevel` 1–10 and `planetTexture` 0–19. A station and its planet share an orbit.
- For a new system, list 1–10 station keys in `stations`. For one new orbit in an existing system, set `system` in the added station instead. Each station needs exactly one owner. New systems use the listed orbit order. V3 keeps its original station file order on the map.
- Set `jumpgate` to a member station and list neighbors under `connections`. A link involving a new system gets a return route at build time. Both ends need gates. For an isolated system use `null` and `[]`. Give the player a way in. A visible system with a connection to a visible neighbor is the simplest test. A hidden system needs a source of coordinates or a story event.
- A station can reuse a key with a group in [stationparts.json](../tables/stock/txt/stationparts.json). Vossk systems use the shared `vossk` group. A new system can select a regional `drink` by existing drink key or omit it. The station tech level, race, item availability and distance from price origins still determine trade. A remote system outside all ore ranges gets the nearest ore at the existing cutoff.
- The generator uses the expanded tables for ordinary freelance missions. Without an eligible destination it offers a local job. Story stages, dialogue triggers and scripted encounters stay in Java. The original achievement thresholds are unchanged.

The save price history supports **128 systems** including V3. The ten-orbit limit keeps placement within the local map's ten sectors. These are format and layout limits. Memory on a particular device can impose smaller limits.

## Custom assemblies and models

An inline ship `model` object contains `parts` in the [ship part format](../tables/stock/txt/shipparts.json). An inline station `model` contains `baseModelId` and `parts` in the [station format](../tables/stock/txt/stationparts.json). Copy the transforms from an existing group. Use either a numeric stock `modelId` or a named `model` for each part. A named base uses `baseModel`. The compiler assigns group numbers. The V3 signed byte allows 90 extra ship groups and 25 extra station groups, with at most 127 parts each. Reusing an original group costs no additional slot.

Place compatible files under `assets/models/ships/` or `assets/models/stations/`. Each stem starts with a lowercase letter and may include lowercase letters, digits, underscores and hyphens.

| File | Purpose |
| --- | --- |
| `<key>.mbac` | Required compiled Mascot V3 geometry |
| `<key>.mtra` | Optional matching action table |
| `<key>.bmp` | Optional texture. Defaults to `space.bmp` |
| `<key>.json` | Required for each new station mesh. An array of six integers gives collision bounds as `[x, y, z, width, height, depth]` before the game's padding. |

[ModelAssets.js](../tools/ModelAssets.js) registers meshes in deterministic order. The generated resource numbers are internal to the JAR. File headers, references and bounds are checked during the build. Check UVs, animation frames, collisions and engine effects in game. New behaviors and conversion from 3D editor projects are outside the packer.

## Checks

From the repository root with JDK 8 and the default Enhanced JAR, set `$kem` to the KEmulator nnx64 directory.

```powershell
jjs tools/World.js tests/CheckWorld.js
jjs tools/ModelAssets.js tests/CheckModelAssets.js
$cp = "dist/GOF2-1.0.4-enhanced.jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
foreach ($test in 'CheckItemIcons','CheckWorldRuntime','CheckWorldModels') {
    java -Xverify:all '-Djava.awt.headless=true' -cp $cp jdk.nashorn.tools.Shell "tests/$test.js"
    if ($LASTEXITCODE) { throw $test }
}
```

[CheckWorldModels](../tests/CheckWorldModels.js) also accepts an expanded JAR on the classpath. It initializes the ship groups, local maps and station scenes without opening a window. The [main checks](../README.md) cover save round trips, combat stats, shops, medals and campaign stages.
