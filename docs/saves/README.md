# Enhanced saves

[Русский](README.ru.md) · [Build](../../README.md) · [All guides](../README.md)

The paths, commands and v3 format below apply to the current Enhanced build. See the [edition compatibility plan](#edition-compatibility-plan) for the future split.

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

Enhanced reads and writes **G2SV v3**. Current saves open directly. Incompatible slots show **Unsupported** and are protected against manual saves and autosave.

The converter accepts RMS from original 1.0.4 and [v1.0.4-particle.1](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases/tag/v1.0.4-particle.1). The latter appends Particle Shield progress. Delivered Pure Wueterion counts toward the new recipe. Supplying 4 of the old 15 tons leaves 6 of the new 10 outstanding.

### Converter support policy

Keep support for original RMS. For Enhanced, retain only formats written by a game build published on [GitHub Releases](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases). Development builds, branches and tags alone do not qualify.

Before a release, verify what the JAR writes. A bundled save can be older. When the format changes, test direct migration from each previously shipped format on copies and update the list above. Reuse one reader for releases that share a layout.

### Use the Windows package

Close the game. With Java 8 installed, place the whole `GOF2-Save-Converter` folder next to `KEmulator.jar` or set `GOF2_KEMULATOR` to the emulator directory. Drop the main `1.rms` file on [Convert.cmd](../../tools/Convert.cmd). The new file appears beside the launcher with `.v3.sav` appended to the original name. Copy it to a free manual slot under that slot’s filename. Running the converter again leaves an existing output intact. Keep both bundled JARs together. The game JAR supplies the matching catalogs. The package needs no compiler.

### Run from source

Close the game. Run the [converter](../../tools/ImportSaves.ps1) from the repository root in PowerShell 7 with JDK 8 and the KEmulator nnx64 2.22.1 libraries. Build Enhanced from the same checkout first or pass its JAR with `-Jar`. The converter uses that build’s catalogs.

To build the Windows package, choose a new directory.

```powershell
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -PackageDirectory './dist/GOF2-Save-Converter'
```

### Convert one file

Use a copy of the main `1.rms` record from the slot store. Preview records are unsupported.

```powershell
./tools/ImportSaves.ps1 -EmulatorDirectory 'C:\Games\KEmulator' -InputFile 'C:\Saves\1.rms' -OutputFile 'C:\Saves\converted.sav'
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

The [importer](../../tools/ImportSaves.java) reads the profile’s `rms` directory. For a custom location, set `-RmsDirectory` to the RMS root or game subdirectory. It checks `GOF2_0` through `GOF2_3` and `GOF2_Options`. It ignores previews, preserves originals and skips occupied slots, including pending `.tmp` or `.bak` files. Running the importer again can refill empty slots from RMS.

## Format and recovery

[SaveSerializer](../../src/GoF2/SaveSerializer.java) writes the magic `G2SV`, version 3 and total length, followed by sections with a four-byte tag and byte length. A final CRC32 covers all preceding bytes. Integers are big endian. Each of the ten required sections appears once. Readers skip unknown extra sections.

| Section | Contents |
| --- | --- |
| `META` | Elapsed play time in milliseconds (8 bytes) and station key (modified UTF-8 with a two-byte length) |
| `PLYR` | Credits, rating, reputation, wingmen and passengers |
| `SHIP`, `CARG` | Equipped ship and cargo |
| `WRLD`, `ECON` | Discovery and visibility flags, wormholes, price history and station inventories |
| `MISS`, `PLAN` | Missions, agents, blueprint progress and pending goods |
| `ACHV`, `HINT` | Statistics, medals and help flags |

[SaveFields](../../src/GoF2/SaveFields.java) uses `writeUTF` for item, ship, system, station, campaign stage and medal keys. An empty key marks an absent optional reference. Display names and catalog positions can change. A missing referenced key, duplicate entry in a keyed set or incompatible recipe stops loading before live state changes.

The game tracks collected ores, cores and drinks by item key. [The converter](../../tools/LegacySaveReader.java) reads exactly 11 ore, 11 core and 22 drink flags from numeric saves. Additional types start uncollected. The compiler rejects changes to original item types that would shift those flags.

The [campaign](../story/README.md) stores the current stage key and both mission payloads. Only the original Khador objective in numeric saves changes from 50 Void Crystals to 5 Void Essence. Other deliveries of 50 crystals keep their objective. Extra missions inherit the last V3 milestone for unlocks. Keep published keys and the meaning of active objectives stable.

Older saves store Behén as the system for Tulant Kheont, the H'nookk blueprint seller on Taygete. When loading G2SV or importing RMS, Enhanced looks up [Taygete’s system](../../data/world/systems/pan.json) and corrects the seller’s records to Pan, including copies in station bars. A purchased plan remains unlocked.

Price history omits empty entries. Untouched blueprints use catalog defaults. For saved plans, each ingredient key carries the tons already supplied. Reordering the ingredients preserves progress. If a quantity changes, the remaining requirement is the new total minus supplied tons, floored at zero.

### Medals and progress

The end of `ACHV` holds a 32-bit count of earned gold medals followed by their distinct [keys](../../data/medals.json) written with `writeUTF`.

G2SV v3 rejects unknown or duplicate medal keys before recalculation. RMS imports ignore old medal grades. The flags in `HINT` record whether the player has seen the wingman and VoidX notices. The game [recalculates rewards](../medals/README.md#rewards-and-reloads) from restored progress.

### Slot validation and recovery

The menu verifies the checksum of the entire v3 file and decodes only `META`. It looks up the station name in the catalog. Only `PLYR` stores the balance. The game applies a selected save after decoding and validating it.

[FileStorage](../../src/GoF2/FileStorage.java) verifies a staged `.tmp`, moves the old file to `.bak`, installs the new file and checks it again. If interrupted with no primary, the reader uses `.bak`. Successful saves remove the backup. If only a `.tmp` remains or the main file fails its checksum, the game marks the slot **Unreadable** and blocks writes. If the primary is corrupt, copy all files for the slot before attempting manual recovery.

## Edition compatibility plan

The [editions](../editions/README.md) share recipes and objectives for the original content. Extended saves can also refer to items, blueprints, agents, locations and missions absent from Classic. Keep saves separate so those references and their progress cannot be lost. These rules apply when the two builds become available.

Keep the current private paths for Extended. Give Classic its own `classic/saves/` and `classic/settings.dat` under the private directory. Use the same layout in [FileStorage](../../src/GoF2/FileStorage.java) and [ImportSaves](../../tools/ImportSaves.java), including autosave, `.tmp` and `.bak`. Verify the resolved paths with both JARs in one isolated KEmulator profile. Different JAR names alone provide no isolation.

Write **G2SV v4** with a required edition key (`classic` or `extended`) in `META`. A v3 reader skips unknown sections, so an optional extra section would allow old builds to miss the restriction. Check the version and edition on preview, recovery, load and before any overwrite. Protect incompatible slots as **Unsupported**, including during autosave. Never discard unknown gear, plans or active missions to make a save fit.

| Input | Classic | Extended |
| --- | --- | --- |
| Original 1.0.4 RMS | Apply the Enhanced recipe migration to the 13 original plans. Change only Khador’s objective from 50 Void Crystals to 5 Void Essence. | Use the same migration. Additional plans start with no progress. |
| Published `v1.0.4-particle.1` RMS | Reject the whole record. | Preserve the shield plan, delivered materials and production count. |
| Current unmarked G2SV v3 | Reject. | Read compatible slots directly. Write v4 on the next save. |
| G2SV v4 | Accept only `classic`. | Accept only `extended`. |

Use both [synthetic v3 samples](../../tests/README.md#pre-split-v3-samples) to check the split. Even the record from before acquiring Particle Shield must remain protected in Classic. Extended must preserve Khador’s production credit and the equipped shield in the later record.

Use the [desktop converter](../../tools/LegacySaveReader.java) for RMS only. Require a matching target JAR, label outputs by edition and preserve originals. Keep the [published-format policy](#converter-support-policy). No automatic transfer between editions is planned. Retain a copy before upgrading because the current v3 game cannot open v4.

## Checks

After building, run this command in PowerShell 7 with JDK 8 and KEmulator nnx64 2.22.1.

```powershell
./tests/CheckSaves.ps1 -EmulatorDirectory 'C:\path\to\KEmulator'
```

The tests use a temporary profile to check migration, independence from RMS, four slots, settings, campaign stages, catalog permutations, missing keys, corrupt data and interrupted replacement. Use `-Jar` for a different build and `-LegacySave` for a copy of the main `1.rms` record. The test converts the copy, checks that its hash did not change and loads the output in a fresh JVM.
