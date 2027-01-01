# Testing Mascot V3 changes

[Agent entry point](../AGENTS.md) · [Build requirements](../README.md#build-on-windows) · [Save formats](../docs/saves/README.md)

Use PowerShell 7 from the repository root. Set `JAVA_HOME` and `GOF2_J2ME_SDK` to absolute paths as in the [build guide](../README.md#build-on-windows).

## Run the suite

Start with a full Git checkout and the KEmulator nnx64 2.22.1 directory. [Test.ps1](../Test.ps1) builds fresh JARs in a temporary directory, runs each game check in a separate headless JVM and removes the temporary files. It leaves `dist`, the catalogs and the player's profile alone.

```powershell
$kem = 'C:\path\to\KEmulator'
./Test.ps1 -EmulatorDirectory $kem
# To include historical Stock loading and conversion, pass a disposable copy.
./Test.ps1 -EmulatorDirectory $kem -LegacySave 'C:\fixtures\stock\1.rms'
```

| Inputs | What runs |
| --- | --- |
| Working checkout | Stock and Enhanced builds, item tables and sprites, world, models, Hangar cancellation, Status and medals. `CheckGame.js -- current` follows the Enhanced catalog sizes, recipes and display order. `CheckStory.js -- current` follows the route and compiles every objective. `CheckStorySave.js -- current` compares the extra stage keys and their order with `data/missions/ids.json`. |
| Fixed [f447ef5 inputs](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/f447ef55f6d0a9693140aa0fa11f7fa0c8c9b69b) | Git supplies only `data`, `assets`, `tables` and `content.json`. The current sources, build tools and tests run against these inputs. The strict Enhanced checks retain 177 items, 14 plans, 46 stages, price and inventory signatures, seeded draws, dialogue and the G2SV digest. Storage and conversion run in an isolated profile. |
| Temporary additions | A copy of the working catalog gets a tractor beam. `current --item test-beam` checks its new key, text, 37 × 15 PNG and cargo after reload. [Catalog migration](#catalog-migration) exercises two more builds. The fixed inputs also get separate runs with four extra stages and three out-of-order orbits. |

Read the final counts and the reason on each `[SKIP]` line. The counts refer to steps, including builds. A step can run many assertions. Exit code `0` means every executed step passed, possibly with skips. Code `1` means a failure. Code `2` means the JDK tools were unavailable and nothing ran.

- Set `GOF2_KEMULATOR` instead of passing `-EmulatorDirectory` if convenient. Omitting both skips runtime checks. An explicitly supplied directory with missing libraries fails validation. Omitting `-LegacySave` skips the historical record only. Synthetic save tests still run with KEmulator.
- Without the SDK directory, source checks still run. A ZIP or shallow clone can use [`-StockSource`](../README.md#build-on-windows) for Stock. The fixed suite needs the local `f447ef5` commit. The runner reports missing history and never fetches it.
- To debug one check, use the commands below. Build the default JARs in this checkout first. The individual commands read `dist` and can pick up files from another branch.

For changes to the converter, follow the [release policy](../docs/saves/README.md#converter-support-policy). Test a Stock record and a save written by the Particle Shield release. Check the delivered ingredients and completed production count for the 14th blueprint.

## Choose a check

| Change | Evidence to collect |
| --- | --- |
| Documentation | Check paths, anchors, options and examples against the checkout. Execute changed commands where possible. |
| Hangar or Status interface | Follow the [layout and navigation checks](../docs/interface/README.md#checks). Run the [Hangar](#hangar-cancellation) or [Status](#medals) check for the affected screen and both for shared changes. |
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
foreach ($mode in 'stock', 'current') {
    $jar = if ($mode -eq 'stock') { $stock } else { $enhanced }
    & $java -Xverify:all '-Djava.awt.headless=true' -cp "$jar;$libs" jdk.nashorn.tools.Shell tests/CheckGame.js -- $mode
    if ($LASTEXITCODE) { throw "CheckGame failed for $mode" }
}
```

[CheckGame.js](CheckGame.js) exercises data loading, equipment and prices. Enhanced also exercises trading, refining, mining, the campaign, Mashon's sale, Space Lounge buyer requests before first chat and after reload (including missing requests in older saves), crafting, medals and a fresh in-memory save. For cancellation through the screen, run the [Hangar check](#hangar-cancellation). Stock prints a save skip unless given a fixture. Read all PASS and SKIP lines. Headless checks cover specific screen states. Actual controller behavior and a full playthrough still require manual testing.

Space Lounge buyers can request only cargo. The fixed catalog has 79 cargo candidates (IDs 97–175) before price and restricted goods checks. The regression test compares 512 seeded choices and the next random value. It also reproduces a buyer at Var Hastra who used to request seven Particle Shields. New equipment must stay outside the pool regardless of its catalog position.

Use `-- current` for the working Enhanced build. Append `--item <key>` to require one specific extension. The [suite](#run-the-suite) reserves `-- enhanced` for the frozen catalog, whose price signature predates the Shadow Ninja price change.

### Hangar cancellation

[CheckHangar.js](CheckHangar.js) opens Shop with first-use help dismissed and sends Fire, Left, Right and Back through `HangarWindow.handleKeyPressed`. It tries to buy past the station's stock limit, sell more than the ship carries and reverse direction during a trade. After each key it compares the [Shop and ship state](../docs/architecture/README.md#gameplay-invariants), including an unrelated partially supplied plan. Each cancellation must also reproduce the same in-memory G2SV bytes.

Run in a fresh JVM with the [environment above](#environment-and-game-smoke-checks).

```powershell
& $java -Xverify:all '-Djava.awt.headless=true' -cp "$enhanced;$libs" jdk.nashorn.tools.Shell tests/CheckHangar.js
if ($LASTEXITCODE) { throw 'Hangar cancellation' }
```

**Still open for [task 2](../ROADMAP.md#stabilize-enhanced).** Exercise confirmation, full holds, insufficient funds and partial ingredient transfers through the screen. Check both confirmed and cancelled outcomes after a real reload. The byte comparison exercises encoding only.

### Medals

See the [medal guide](../docs/medals/README.md) for rule ownership and progress sources.

The Enhanced game check covers the five medal keys, the missing lists at zero progress, the final docking, successful core extraction, VoidX stock and the campaign ending. For Engineer it checks one `???` per locked blueprint, the Khador Drive story unlock and the Particle Shield name between purchase and first production. It checks the wingman fee before Void Terror and the payment to the player after earning it, including a previously declined offer restored from a save and accepted with zero credits.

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

## Edition acceptance checks

These are planned checks for [roadmap tasks 1d and 3d–3g](../ROADMAP.md#stabilize-enhanced). The [current suite](#run-the-suite) runs Stock and Enhanced. Use the existing Enhanced expectations for shared rules in both editions. Keep separate assertions for added content and for Stock. Retain a v3 read fixture with the old digest and record v4 write expectations separately.

| Area | Evidence required for the first two editions |
| --- | --- |
| Build and catalogs | Build Classic and Extended in both orders from the same checkout. Check labels, outputs, packaged icons, display order and stable keys. Expect [176 items and 13 plans versus 177 and 14](../docs/editions/README.md#where-the-editions-differ). Reject Stock with an edition, an unknown edition and an active recipe referencing an excluded item. Recheck Stock unchanged. |
| Shared interface and rewards | Navigate Hangar and Status in both directions. Check Info, scrolling, map markers, inversion preferences and removal of obsolete tabs. Check the Phantom offer at Ko-on for 315,590 before and after earning all five medals. Run the [medal checks](#medals) with the active plans. Verify black sunglasses and payment to the player at zero credits after Void Terror, then gold sunglasses and VoidX after all five. Reload and verify each notice appears only once. |
| Jobs and buyers | Check remote job destinations for reachable routes. In both editions verify that buyers request only cargo, excluding all weapons and equipment. Talk to a Space Lounge buyer twice and reload before station stock changes. Verify that the item, quantity and payment stay fixed. |
| Shield and seller | In Classic, check the catalog, shops, K’ane lounge, dialogue, jobs and Engineer list for any trace of the shield or its seller. In Extended buy once for 160,000, revisit Mashon, craft, equip and reload. In both editions try paying twice for an original plan and check the balance. Completing only the 13 original plans earns Engineer in Classic and leaves one outstanding in Extended. |
| Ore and prices | In both editions drill with Gunant’s Drill at zero, one and three free tons. Expect 0/1/3 cores before ore. Verify Core Yield, fivefold price bounds for all cores including Void Essence, and the 30,000-credit Wolverine plan. Check Refinery navigation, 29 t, 30 t, cancellation, Void exclusion and no Geologist credit from refining. |
| Recipes and campaign | Compare all 13 shared plans by product key, ingredient and quantity. In both editions save before and after the Khador hand-in. Verify that four units are insufficient and five Void Essence are consumed and credited exactly once, with `investedCredits == 0`. Keep the unrelated crystal delivery in [StoryFixture](StoryFixture.js) intact. |
| Cloaking | Compare Info and flight timers against [all three devices](../docs/editions/README.md#cloaking). Check automatic expiry and manual shutdown at the first update past each time limit. Shadow Ninja lasts up to 40 seconds. After either expiry or manual shutdown at 10 seconds, expect 14.5 seconds of recharge in both editions. [CheckCatalog.js](CheckCatalog.js) verifies the timers and the 20,000-credit increase to both Stock price bounds. Verify the blueprint price and Pure Uranium requirement in both editions. |
| Additional content | Add temporary items, ships, a station, routes and stages in Extended. Verify that Classic retains its original world and campaign links and can earn all collection medals. Check both editions for dangling references and missing assets. |
| Saves | Exercise every [compatibility case](../docs/saves/README.md#edition-compatibility-plan) with copies. Import the same Stock RMS in each edition and compare shared recipe progress and the Khador objective. Alternate games in the same disposable profile. Check manual slots, autosave, settings and interrupted writes. Copy a foreign slot into the other game, including a backup-only case. Check rejection without state changes or file replacement, even before acquiring the shield. |

## Baselines and reports

- Use the pre-change Enhanced commit as the reference for a refactor. Compare serialized fields, prices, state changes and the next random draw when relevant. Use Stock to investigate original V3 behavior. Verify both hashes with `Get-FileHash -Algorithm SHA256` when claiming byte identity. The build prints hashes without comparing them.
- Keep reference counts and signatures fixed when adding content. Run the [suite](#run-the-suite) and add assertions for the new entries. Only update a reference when a reviewed change explicitly changes the expected behavior. Record the reason and the old and new results.
- Report the base and candidate commits, variants, tool versions, fixture origin without personal paths, outcomes and skips. Separate tested observations from conclusions based on reading code. Keep detailed logs and temporary profiles outside Git.
