# Editing the Enhanced world

[Русский](README.ru.md) · [Build guide](../../README.md) · [Binary tables](../../tables/README.md) · [All guides](../README.md)

The current Enhanced catalogs contain 37 ships, 22 systems and 100 stations. In the [edition plan](../editions/README.md), Classic keeps this set. New ships, systems, planets, stations and their routes belong to Extended. Stock uses the same base definitions, its original ship atlas and the original table sizes.

## Keys and saves

1. Copy a definition in [data/world](../../data/world) into the same folder (`ships`, `systems` or `stations`). The filename without `.json` is the key. Start with a lowercase ASCII letter and use only lowercase letters, digits and hyphens.
2. Edit the definition and its references. Omit `id` and `key`. To rename an object in the game, change `name` and keep the filename.
3. Build with `./Build.ps1`. For an isolated experiment, copy the complete world folder and pass `-WorldDirectory`. The equivalents for ship icons and extra models are `-ShipIconDirectory` and `-ModelDirectory`.

[World.js](../../tools/World.js) discovers the JSON files automatically. Within each catalog, Enhanced sorts extra keys and assigns them slots after the fixed entries in [legacy-slots.json](../../tools/legacy-slots.json). Leave that file unchanged for V3 compatibility. Adding a file can shift other extra slots.

[G2SV v3](../saves/README.md) stores visited stations and system discovery and visibility by key. New systems use their configured initial visibility. Keep equipment slot counts stable on released hulls. Before importing a custom numeric save, [check the original slot order](../saves/README.md#migrate-older-saves).

## Ships

Use [Phantom](../../data/world/ships/phantom.json) as a template. Supply a transparent **31 × 15** PNG at `assets/ships/<key>.png`. The four race backgrounds are shared. Enhanced loads each icon on demand and caches it. Stock retains [ships.png](../../assets/stock/data/interface/ships.png).

| Field | Effect |
| --- | --- |
| `model` | A base ship key reuses its assembly. A custom object defines a separate group of parts. |
| `previewDistance`, `hangarOffset` | Camera distance in Info and longitudinal offset for the model. Start with the values from the donor hull. |
| `randomShop`, `randomNpc` | Independent eligibility for ordinary inventory and generic fighters. Keep at least five shop candidates and one NPC. |
| `guaranteedStation` | Optional station key. Adds an offer only when random selection skipped that hull. The existing `shipStock` entry in [content.json](../../content.json) takes precedence for its hull. |

Java controls Vossk and Void fighters and scripted spawns. Keep special ships out of ordinary pools. When the hangar opens at Thynome, [Generator.refreshVoidXOffer](../../src/GoF2/Generator.java) checks all gold medals and updates the VoidX offer without rerolling other ships. The current slot limits are four primary, four secondary, one turret and fifteen equipment slots.

## Systems and stations

- Start with [Union](../../data/world/systems/union.json) and [Kappa](../../data/world/stations/kappa.json). Use `terran`, `vossk`, `nivelian` or `midorian` for `race`. Set `safety` to 0–3, `position` to three coordinates in 0–100, `starTexture` to 0–9 and `starRGB` to three color components. Stations use `techLevel` 1–10 and `planetTexture` 0–19. A station and its planet share an orbit.
- For a new system, list 1–10 station keys in `stations`. For one new orbit in an existing system, set `system` in the added station instead. Each station needs exactly one owner. New systems use the listed orbit order. V3 keeps its original station file order on the map.
- Set `jumpgate` to a member station and list neighbors under `connections`. A link involving a new system gets a return route at build time. Both ends need gates. For an isolated system use `null` and `[]`. Give the player a way in. A visible system with a connection to a visible neighbor is the simplest test. A hidden system needs a source of coordinates or a story event.
- A station can reuse a model group from [stationparts.json](../../tables/stock/txt/stationparts.json). Vossk systems use the shared `vossk` group. The system’s optional `drink` field takes the key of an item with `"type": "drink"`, such as [union-beer](../../data/items/commodities/union-beer.json). The station tech level, race, item availability and distance from price origins still determine trade. A remote system outside all ore ranges gets the nearest ore at the existing cutoff.
- Ordinary freelance missions can target added stations. A destination in another system requires a gate route through visible systems. Isolated systems keep their local destinations. Without an eligible destination the generator offers a job at the current station. See the [campaign guide](../story/README.md) for story stages, dialogue and encounters.
- Test docking at every new station, including those in hidden systems, for [Explorer](../medals/README.md#where-progress-comes-from).

The in-memory price history uses signed bytes and supports **128 systems** including V3. The ten-orbit limit keeps placement within the local map's ten sectors.

## Custom assemblies and models

An inline ship `model` object contains `parts` in the [ship part format](../../tables/stock/txt/shipparts.json). An inline station `model` contains `baseModelId` and `parts` in the [station format](../../tables/stock/txt/stationparts.json). Copy the transforms from an existing group. Use either a numeric stock `modelId` or a named `model` for each part. A named base uses `baseModel`. The compiler assigns group numbers. The V3 signed byte allows 90 extra ship groups and 25 extra station groups, with at most 127 parts each. Reusing an original group costs no additional slot.

Numeric IDs must identify [registered geometry](../../src/GoF2/Globals.java) of the matching kind. Station bases and parts also need [collision bounds](../../src/GoF2/PlayerStation.java). Skip the unused group 102 when copying stock examples. Its `3344` placeholders have no registered mesh.

Place compatible files under `assets/models/ships/` or `assets/models/stations/`. Each stem starts with a lowercase letter and may include lowercase letters, digits, underscores and hyphens.

| File | Purpose |
| --- | --- |
| `<key>.mbac` | Required compiled Mascot V3 geometry |
| `<key>.mtra` | Optional matching action table |
| `<key>.bmp` | Optional texture. Defaults to `space.bmp` |
| `<key>.json` | Required for each new station mesh. An array of six integers gives collision bounds as `[x, y, z, width, height, depth]` before the game's padding. |

[ModelAssets.js](../../tools/ModelAssets.js) registers meshes in deterministic order. The generated resource numbers are internal to the JAR. The build checks file headers, named references and collision bounds. Verify numeric IDs against the stock parts for the same kind of model. Check UVs, animation frames, collisions and engine effects in game. New behaviors and conversion from 3D editor projects are outside the packer.

## Checks

From the repository root with JDK 8 and the default Enhanced JAR, set `$kem` to the KEmulator nnx64 directory.

```powershell
$jjs = "$env:JAVA_HOME/bin/jjs.exe"
& $jjs tools/World.js tests/CheckWorld.js
if ($LASTEXITCODE) { throw 'World catalog' }
& $jjs tools/ModelAssets.js tests/CheckModelAssets.js
if ($LASTEXITCODE) { throw 'Model assets' }
$cp = "dist/GOF2-1.0.4-enhanced.jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
foreach ($test in 'CheckItemIcons','CheckWorldRuntime','CheckWorldModels') {
    & "$env:JAVA_HOME/bin/java.exe" -Xverify:all '-Djava.awt.headless=true' -cp $cp jdk.nashorn.tools.Shell "tests/$test.js"
    if ($LASTEXITCODE) { throw $test }
}
```

[CheckWorldModels](../../tests/CheckWorldModels.js) initializes ship groups, local maps and station scenes. It matches both the player arrow and wormhole position to the station displayed on each planet. Base maps retain V3 file order, including K'ontrr. Added systems use their declared orbit order.

The [regression suite](../../tests/README.md#run-the-suite) also runs the [orbit fixture](../../tests/OrbitFixture.js) against the reference world. To reproduce it separately, use the same setup with the default world. The `fixture` argument requires 103 orbits in 23 systems so passing the ordinary JAR fails.

```powershell
$fixture = Join-Path $env:TEMP ('orbits-' + [guid]::NewGuid())
& $jjs tools/World.js tests/OrbitFixture.js -- $fixture
if ($LASTEXITCODE) { throw 'Orbit fixture' }
./Build.ps1 -WorldDirectory $fixture -OutputJar "$fixture/test.jar"
$cp = "$fixture/test.jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
& "$env:JAVA_HOME/bin/java.exe" -Xverify:all '-Djava.awt.headless=true' -cp $cp jdk.nashorn.tools.Shell tests/CheckWorldModels.js -- fixture
if ($LASTEXITCODE) { throw 'Orbit markers' }
```
[Game and save checks](../../tests/README.md) cover save round trips, combat stats, shops, medals and campaign stages.
