# Enhanced saves

[Русский](saves.ru.md) · [Build](../README.md)

## Locate and transfer a slot

In KEmulator nnx64 2.22.1, open the emulator profile. Portable installs normally use the emulator directory. Installed Windows builds use `%APPDATA%\KEmulator`. Look for `file/root/private_Main_GOF2MIDlet/` under that profile. The emulator supplies the private directory through `fileconn.dir.private`.

| Path relative to the private directory | Contents |
| --- | --- |
| `saves/slot_1.sav`, `saves/slot_2.sav`, `saves/slot_3.sav` | Manual slots 1–3 |
| `saves/autosave.sav` | Autosave on arrival at a station |
| `settings.dat` | Shared audio settings and vertical inversion |

**Invert Y-axis** defaults to Off for new profiles. Existing 12-byte settings retain their audio and inversion values. Saving the options or importing RMS writes 11 bytes and drops the obsolete vibration flag.

Close the game and copy the desired `.sav` to the same directory on the other computer. Back up an existing destination first. The slot number comes from the filename, so you can rename the copy to use another manual slot.

## Migrate older saves

Enhanced reads and writes only **G2SV v3** via JSR-75. Stock still uses RMS. The game marks v1 and v2 slots **Convert save** and leaves them untouched during manual saves and autosave. Close the game and keep the originals.

| Input | How the desktop converter handles it |
| --- | --- |
| RMS or G2SV v1 | Resolves numeric references against the matching catalogs and writes v3. |
| G2SV v2 | Reads catalog keys, recalculates medals from progress and saves the result in v3. |
| G2SV v3 | Validates the file and copies it byte for byte, including optional sections. |

Use [single-file conversion](#convert-one-file) for a `.sav` or the main `1.rms` record. [RMS profile import](#import-an-rms-profile) scans the emulator’s RMS stores only. When upgrading to v3, the converter reads known sections and skips unknown extensions.

**Custom catalogs.** G2SV v1 and RMS store numeric references. Automatic discovery can change the order of extensions. Check the original item and world slots and recipes before converting.

If the order differs, use an isolated profile and a copy of the save. [Revision 18b2c1f](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/18b2c1f2b9f7940aa2c562b4db2bf543c2c4b877) still accepts the original ordered catalogs and limits the crystal conversion to Khador’s mission. The earlier `2cfa9e6` can also change an unrelated 50-crystal delivery. Build the intermediate version with the original catalogs and recipes, then import the RMS copy or load and save the v1 copy. Run the current converter on the resulting v2 file. Check inventory, missions and blueprint progress in the v3 copy before resuming play.

### Use the Windows package

Close the game. With Java 8 installed, place the whole `GOF2-Save-Converter` folder next to `KEmulator.jar` or set `GOF2_KEMULATOR` to the emulator directory. Drop one `.sav` or main `1.rms` file on [Convert.cmd](../tools/Convert.cmd). The new file appears beside the launcher with `.v3.sav` appended to the original name. Copy it to a free manual slot under that slot’s filename. Running the converter again leaves an existing output intact. Keep both bundled JARs together. The game JAR supplies the matching catalogs. The package needs no compiler.

### Run from source

Close the game. Run the [converter](../tools/ImportSaves.ps1) from the repository root in PowerShell 7 with JDK 8 and the KEmulator nnx64 2.22.1 libraries. Build Enhanced from the same checkout first or pass its JAR with `-Jar`. The converter uses that build’s catalogs.

To build the Windows package, choose a new directory.

```powershell
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -PackageDirectory './dist/GOF2-Save-Converter'
```

### Convert one file

Use a copy of the input. The converter detects the format from the file contents.

```powershell
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -InputFile 'C:\Saves\old.sav' -OutputFile 'C:\Saves\converted.sav'
```

Choose a new `.sav` path. The converter refuses an existing output or a matching `.bak` or `.tmp`. Copy the result to a free manual slot such as `saves/slot_2.sav` and check it in the game. To reuse an old slot, including `autosave.sav`, move its original and any recovery files outside the profile first.

### Import an RMS profile

Choose the command for your profile to import all available RMS slots and settings. This mode leaves existing `.sav` files alone.

```powershell
# Portable emulator
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator'
# Installed emulator
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -ProfileDirectory "$env:APPDATA\KEmulator"
```

The [importer](../tools/ImportSaves.java) reads the profile’s `rms` directory. For a custom location, set `-RmsDirectory` to the RMS root or game subdirectory. It checks `G2_Save_0` through `G2_Save_3` and `G2_Settings` first, then looks for missing entries in `GOF2_0` through `GOF2_3` and `GOF2_Options`. It ignores previews, preserves originals and skips occupied slots, including pending `.tmp` or `.bak` files. Running the importer again can refill empty slots from RMS.

## Format and recovery

[SaveSerializer](../src/GoF2/SaveSerializer.java) writes the magic `G2SV`, version 3 and total length, followed by sections with a four-byte tag and byte length. A final CRC32 covers all preceding bytes. Integers are big endian. Each of the ten required sections appears once. Readers skip unknown extra sections.

| Section | Contents |
| --- | --- |
| `META` | Elapsed play time in milliseconds (8 bytes) and station key (modified UTF-8 with a two-byte length) |
| `PLYR` | Credits, rating, reputation, wingmen and passengers |
| `SHIP`, `CARG` | Equipped ship and cargo |
| `WRLD`, `ECON` | Discovery and visibility flags, wormholes, price history and station inventories |
| `MISS`, `PLAN` | Missions, agents, blueprint progress and pending goods |
| `ACHV`, `HINT` | Statistics, medals and help flags |

[SaveFields](../src/GoF2/SaveFields.java) uses `writeUTF` for item, ship, system, station, campaign stage and medal keys. An empty key marks an absent optional reference. Display names and catalog positions can change. A missing referenced key, duplicate entry in a keyed set or incompatible recipe stops loading before live state changes.

The game tracks collected ores, cores and drinks by item key. [The converter](../tools/LegacySaveFields.java) reads exactly 11 ore, 11 core and 22 drink flags from numeric saves. Additional types start uncollected. The compiler rejects changes to original item types that would shift those flags.

The [campaign](story.md) stores the current stage key and both mission payloads. Only the original Khador objective in numeric saves changes from 50 Void Crystals to 5 Void Essence. Other deliveries of 50 crystals keep their objective. Extra missions inherit the last V3 milestone for unlocks. Keep published keys and the meaning of active objectives stable.

Price history omits empty entries. Untouched blueprints use catalog defaults. For saved plans, each ingredient key carries the tons already supplied. Reordering the ingredients preserves progress. If a quantity changes, the remaining requirement is the new total minus supplied tons, floored at zero.

### Medals and progress

The only section layout that changed from v2 is `ACHV`. Its final field used to hold a count and 37 numeric grades. In v3 it holds a 32-bit count followed by that many distinct [medal keys](../data/medals.json) written with `writeUTF`. Only earned medals appear. Each has a single gold grade.

[Achievements](../src/GoF2/Achievements.java) recalculates medals from the player’s progress when the converter migrates RMS, v1 or v2 and whenever the game loads v3. Old grades have no effect. A v3 file with an unknown or duplicate medal key fails validation before this calculation.

| Medal | Required progress |
| --- | --- |
| Veteran | Awarded at the start. |
| Void Terror | Complete the campaign. |
| Engineer | Finish production at least once for every blueprint, including story rewards. |
| Explorer | Dock at every station. The game checks each station’s visit flag. |
| Geologist | Mine every type of core from class A asteroids, including Void Essence. |

Each collection uses the current catalog. If the game adds a station, a player who already earned Explorer needs to dock there to regain the medal. All previous visits still count.

### Slot validation and recovery

The menu verifies the checksum of the entire v3 file and decodes only `META`. It looks up the station name in the catalog. Only `PLYR` stores the balance. The game applies a selected save after decoding and validating it. The desktop converter uses [LegacySaveReader](../tools/LegacySaveReader.java) for RMS and v1 and [LegacySaveV2](../tools/LegacySaveV2.java) for v2.

[FileStorage](../src/GoF2/FileStorage.java) verifies a staged `.tmp`, moves the old file to `.bak`, installs the new file and checks it again. If interrupted with no primary, the reader uses `.bak`. Successful saves remove the backup. If only a `.tmp` remains or the main file fails its checksum, the game marks the slot **Unreadable** and blocks writes. If the primary is corrupt, copy all files for the slot before attempting manual recovery.

## Checks

After building, run this command in PowerShell 7 with JDK 8 and KEmulator nnx64 2.22.1.

```powershell
./tests/CheckSaves.ps1 -EmulatorDirectory 'C:\path\to\KEmulator'
```

The tests use a temporary profile to check migration, independence from RMS, four slots, settings, campaign stages, catalog permutations, missing keys, corrupt data and interrupted replacement. Use `-Jar` for a different build and `-LegacySave` for a copy of the main `1.rms` record or an older G2SV file (v1 or v2). The test converts the copy, checks that its hash did not change and loads the output in a fresh JVM.
