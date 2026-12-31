# Testing Mascot V3 changes

[Agent entry point](../AGENTS.md) · [Build requirements](../README.md#build-on-windows) · [Save formats](../docs/saves/README.md)

Use PowerShell 7 from the repository root. Start in a clean checkout or choose fresh output paths. The commands below target the two default JARs. Build them in this checkout first. A JAR left over from another branch can pass unrelated tests.

For changes to the converter, follow the [release policy](../docs/saves/README.md#converter-support-policy). Test a Stock record and a save written by the Particle Shield release. Check the delivered ingredients and completed production count for the 14th blueprint.

## Choose a check

| Change | Evidence to collect |
| --- | --- |
| Documentation | Check paths, anchors, options and examples against the checkout. Execute changed commands where possible. |
| Hangar or Status interface | Follow the [layout and navigation checks](../docs/interface/README.md#checks). Run [CheckMedalUI.js](#medals) for Status or shared tab changes. |
| Items, tables, graphics or build tools | Both builds, catalog and packaging checks, game smoke checks. For icons also run the image cache check and inspect the actual screens. |
| Economy, inventory or NPCs | Game checks and a focused transaction test. Compare credits, cargo, stock and unlocks after confirming, cancelling and repeating a purchase. |
| World, models, generators or navigation | World checks plus a fixture for the affected route or model. Check seeded outcomes and the map in the emulator when relevant. |
| Campaign, dialogue, combat or rewards | Game checks and both [story runs](../docs/story/README.md#checks). Compare entry, completion, transitions, failure paths and rewards. |
| Storage or persistent identifiers | [Save checks](#saves-and-migration), previous-version fixtures and the relevant gameplay checks. |
| Cross-cutting refactor or integration | All applicable rows. Compare a clean baseline and candidate using the same inputs and tool versions. |

## Environment and game smoke checks

Follow the [setup](../README.md#build-on-windows) for `JAVA_HOME`, `GOF2_J2ME_SDK` and both builds. Set `$kem` to a KEmulator nnx64 2.22.1 directory with its runtime libraries. Use a fresh JVM and one game JAR per invocation. These tests run without desktop input.

```powershell
$ErrorActionPreference = 'Stop'
$jjs = "$env:JAVA_HOME/bin/jjs.exe"
$java = "$env:JAVA_HOME/bin/java.exe"
$stock = 'dist/GOF2-1.0.4-stock.jar'
$enhanced = 'dist/GOF2-1.0.4-enhanced.jar'
$libs = "$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
foreach ($variant in 'stock', 'enhanced') {
    $jar = if ($variant -eq 'stock') { $stock } else { $enhanced }
    & $java -Xverify:all '-Djava.awt.headless=true' -cp "$jar;$libs" jdk.nashorn.tools.Shell tests/CheckGame.js -- $variant
    if ($LASTEXITCODE) { throw "CheckGame failed for $variant" }
}
```

[CheckGame.js](CheckGame.js) exercises data loading, equipment and prices. Enhanced also exercises trading, refining, mining, the campaign, Mashon's sale, Space Lounge buyer requests before first chat and after reload (including missing requests in older saves), crafting, medals and a fresh in-memory save. The direct `Item.transaction` checks leave confirmation and cancellation in `HangarList` untested. Stock prints a save skip unless given a fixture. Read all PASS and SKIP lines. Headless checks cover specific screen states. Actual controller behavior and a full playthrough still require manual testing.

### Medals

See the [medal guide](../docs/medals/README.md) for rule ownership and progress sources.

The Enhanced game check covers the five medal keys, the full list at zero progress, the final docking, successful core extraction, blueprint purchase and production, VoidX stock and the campaign ending. It checks the wingman fee before Void Terror and the payment to the player after earning it, including a previously declined offer restored from a save and accepted with zero credits.

[CheckMedalUI.js](CheckMedalUI.js) renders Status offscreen at 640 × 320. It checks navigation through all three tabs and the live clock in Statistics. It opens Info for locked and earned medals, scrolls an oversized list to both limits and checks the separate wingman and VoidX notices. It compares Keith’s portrait pixel by pixel before and after Void Terror, with all medals, after a collection becomes incomplete and on starting a new game.

```powershell
& $java -Xverify:all '-Djava.awt.headless=true' -cp "$enhanced;$libs" jdk.nashorn.tools.Shell tests/CheckMedalUI.js
if ($LASTEXITCODE) { throw 'Medal UI' }
```

## Catalog and packaging

Run after the environment block. Both commands take the Stock JAR first. Omitting the pair from `CheckCatalog.js` skips comparison with the packaged item tables.

```powershell
& $jjs tools/ItemCatalog.js tests/CheckCatalog.js -- $stock $enhanced
if ($LASTEXITCODE) { throw 'Item catalog' }
& $jjs '-J-Djava.awt.headless=true' tests/CheckItemAtlas.js -- $stock $enhanced
if ($LASTEXITCODE) { throw 'Icon packaging' }
```

[CheckItemAtlas.js](CheckItemAtlas.js) checks Stock sprite pixels and the individual Enhanced PNGs for catalog entries. [CheckItemIcons.js](CheckItemIcons.js) checks runtime loading and reuse via the [world commands](../docs/world/README.md#checks). Standalone PNGs without matching JSON definitions stay outside the game. For the Particle Shield pattern also run the [pixel overlay](../docs/icons/README.md). For UI changes compare hangar and Info at native resolution. Keep approved artwork and generated test output separate.

## World and campaign

- The [world commands](../docs/world/README.md#checks) exercise automatic discovery, fixed slots, assemblies, map and station initialization, generator, wormholes and icon caches. A scene that loads can still have a misplaced marker. Compare station identities and positions when changing orbit order.
- The [campaign commands](../docs/story/README.md#checks) first use the default JAR, then generate a temporary mission tree and a second JAR. Use a new directory and pass `-- fixture` to enable the extra station and combat paths. Check the stage totals in the output. The reference campaign has 46 V3 stages and zero additions. The fixture adds four. Save round trips alone do not exercise objective completion.

## Saves and migration

Run the environment block first. Use a disposable copy of the main Stock `1.rms` record outside the repository. Assign its path to `$rmsCopy`. With no copy available, skip the Stock command and run `./tests/CheckSaves.ps1 -EmulatorDirectory $kem -Jar $enhanced`. Record the missing historical fixture in your report.

```powershell
& $java -Xverify:all '-Djava.awt.headless=true' -cp "$stock;$libs" jdk.nashorn.tools.Shell tests/CheckGame.js -- stock $rmsCopy
if ($LASTEXITCODE) { throw 'Stock RMS' }
./tests/CheckSaves.ps1 -EmulatorDirectory $kem -Jar $enhanced -LegacySave $rmsCopy
```

- [CheckSaves.ps1](CheckSaves.ps1) compiles the desktop converter, runs Enhanced checks and creates a temporary profile for four slots, interrupted writes, options, keyed references and recovery. If it refuses a shared profile, preserve the guard and verify the actual temporary and profile directories before retrying.
- [CheckSaves.java](CheckSaves.java) blocks each tested slot’s `.tmp` path with a nonempty directory. It confirms a manual overwrite and triggers station autosave, checks the popup text and offscreen station banner, then retries both writes. It compares the original files after failure and reloads credits and cargo after each attempt in the same JVM. It skips the 3D cutscene.
- Use `-LegacySave` with a copy of a supported main RMS record. The helper converts it offline, checks the input hash and reloads the v3 output in a new JVM. The Enhanced game check after `-- enhanced` accepts v3 only. The suite also checks invalid inputs, occupied outputs, incompatibility notices in both menus and protection of incompatible slots and recovery files.
- For manual failure testing, use a throwaway profile. Save A, change credits and cargo, simulate an unsuccessful replacement there, check the failure notification and reload A after restarting. Repeat for autosave. Observe the [desktop permission rule](../AGENTS.md#protect-the-players-environment).

### Catalog migration

Run [CheckCatalogMigration.ps1](CheckCatalogMigration.ps1) from the repository root with the build environment above. The script creates two temporary Enhanced builds, writes a synthetic G2SV v3 file with the first and opens it in a fresh JVM with the second. It adds earlier keys and reverses the order of recipe ingredients. [The test](CheckCatalogMigration.java) checks equipment, cargo, recipe progress, collection flags, prices, locations, both missions and a second save after loading. It checks that newly added stations, cores and plans require fresh progress for the three collection medals. It needs no player files.

```powershell
./tests/CheckCatalogMigration.ps1 -EmulatorDirectory $kem
```

## Baselines and reports

- Use the pre-change Enhanced commit as the reference for a refactor. Compare serialized fields, prices, state changes and the next random draw when relevant. Use Stock to investigate original V3 behavior. Verify both hashes with `Get-FileHash -Algorithm SHA256` when claiming byte identity. The build prints hashes without comparing them.
- [CheckGame.js](CheckGame.js), [CheckStory.js](CheckStory.js) and some golden checks assume specific content counts or bytes. Run them on the known baseline. For an intentional expansion, keep checks for published identities and original cases, add assertions for the new entries and explain any expected fixture change. Some world checks are conditional on catalog size.
- Report the base and candidate commits, variants, tool versions, fixture origin without personal paths, outcomes and skips. Separate tested observations from conclusions based on reading code. Keep detailed logs and temporary profiles outside Git.
