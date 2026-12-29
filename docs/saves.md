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

Enhanced reads and writes only G2SV v2 files via JSR-75. Stock still uses RMS. A v1 slot shows **Convert save**. Manual saves and autosave leave incompatible files in place. Keep your originals for older builds.

**Custom catalogs.** G2SV v1 and RMS store numeric references. Automatic discovery can change the order of extensions. Check the original item and world slots and recipes before converting.

If the order differs, use an isolated profile and a copy of the save. [Revision 18b2c1f](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/tree/18b2c1f2b9f7940aa2c562b4db2bf543c2c4b877) still accepts the original ordered catalogs and limits the crystal conversion to Khador’s mission. The earlier `2cfa9e6` can also change an unrelated 50-crystal delivery. Build the intermediate version with the original catalogs and recipes, then import the RMS copy or load and save the v1 copy. Keep the originals and verify inventory, missions and blueprint progress in the current build before using the v2 file.

### Use the Windows package

Close the game. With Java 8 installed, place the whole `GOF2-Save-Converter` folder next to `KEmulator.jar` or set `GOF2_KEMULATOR` to the emulator directory. Drop one `.sav` or main `1.rms` file on [Convert.cmd](../tools/Convert.cmd). The new file appears beside the launcher with `.v2.sav` appended to the original name. Copy it to a free manual slot under that slot’s filename. Running the converter again leaves an existing output intact. Keep both bundled JARs together. The game JAR supplies the matching catalogs. The package needs no compiler.

### Run from source

Close the game. Run the [converter](../tools/ImportSaves.ps1) from the repository root in PowerShell 7 with JDK 8 and the KEmulator nnx64 2.22.1 libraries. Build Enhanced from the same checkout first or pass its JAR with `-Jar`. The converter uses that build’s catalogs.

To build the Windows package, choose a new directory.

```powershell
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -PackageDirectory './dist/GOF2-Save-Converter'
```

### Convert one file

Use a copy of a G2SV v1 file or the main `1.rms` record. The converter detects the format from the data. A valid v2 input is copied byte for byte.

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

[SaveSerializer](../src/GoF2/SaveSerializer.java) writes the magic `G2SV`, version 2 and total length, followed by sections with a four-byte tag and byte length. A final CRC32 covers all preceding bytes. Integers are big endian. Each of the ten required sections appears once. Readers skip unknown extra sections.

| Section | Contents |
| --- | --- |
| `META` | Elapsed play time in milliseconds (8 bytes) and station key (modified UTF-8 with a two-byte length) |
| `PLYR` | Credits, rating, reputation, wingmen and passengers |
| `SHIP`, `CARG` | Equipped ship and cargo |
| `WRLD`, `ECON` | Discovery and visibility flags, wormholes, price history and station inventories |
| `MISS`, `PLAN` | Missions, agents, blueprint progress and pending goods |
| `ACHV`, `HINT` | Statistics, medals and help flags |

V2 stores item, ship, system, station and campaign stage keys with `writeUTF`. An empty key marks an absent optional reference. Display names and catalog positions can change. A missing referenced key, duplicate entry in a keyed set or incompatible recipe stops loading before live state changes.

V2 tracks collected ores, cores and drinks by item key. [The converter](../tools/LegacySaveFields.java) reads exactly 11 ore, 11 core and 22 drink flags from numeric saves. Additional types start uncollected. The compiler rejects changes to original item types that would shift those flags.

The [campaign](story.md) stores the current stage key and both mission payloads. Only the original Khador objective in numeric saves changes from 50 Void Crystals to 5 Void Essence. Other deliveries of 50 crystals keep their objective. Extra missions inherit the last V3 milestone for unlocks. Keep published keys and the meaning of active objectives stable.

Price history omits empty entries. Untouched blueprints use catalog defaults. For saved plans, each ingredient key carries the tons already supplied. Reordering the ingredients preserves progress. If a quantity changes, the remaining requirement is the new total minus supplied tons, floored at zero.

The menu checks the entire file checksum and decodes only `META`. It looks up the station name in the catalog. Only `PLYR` stores the balance. Only the desktop [LegacySaveReader](../tools/LegacySaveReader.java) decodes v1 and raw RMS. The game applies a selected save after decoding and validating it.

[FileStorage](../src/GoF2/FileStorage.java) verifies a staged `.tmp`, moves the old file to `.bak`, installs the new file and checks it again. If interrupted with no primary, the reader uses `.bak`. Successful saves remove the backup. If only a `.tmp` remains or the main file fails its checksum, the game marks the slot **Unreadable** and blocks writes. If the primary is corrupt, copy all files for the slot before attempting manual recovery.

## Checks

After building, run this command in PowerShell 7 with JDK 8 and KEmulator nnx64 2.22.1.

```powershell
./tests/CheckSaves.ps1 -EmulatorDirectory 'C:\path\to\KEmulator'
```

The tests use a temporary profile to check migration, independence from RMS, four slots, settings, campaign stages, catalog permutations, missing keys, corrupt data and interrupted replacement. Use `-Jar` for a different build and `-LegacySave` for a copy of the main `1.rms` record or a G2SV v1 file. The test converts the copy, checks that its hash did not change and loads the output in a fresh JVM.
