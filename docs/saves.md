# Enhanced saves

[Русский](saves.ru.md) · [Build](../README.md)

## Locate and transfer a slot

In KEmulator nnx64 2.22.1, open the emulator profile. Portable installs normally use the emulator directory. Installed Windows builds use `%APPDATA%\KEmulator`. Look for `file/root/private_Main_GOF2MIDlet/` under that profile. The emulator supplies the private directory through `fileconn.dir.private`.

| Path relative to the private directory | Contents |
| --- | --- |
| `saves/slot_1.sav`, `saves/slot_2.sav`, `saves/slot_3.sav` | Manual slots 1–3 |
| `saves/autosave.sav` | Autosave on arrival at a station |
| `settings.dat` | Shared sound, vibration and control preferences |

Close the game and copy the desired `.sav` to the same directory on the other computer. Back up an existing destination first. The slot number comes from the filename, so you can rename the copy to use another manual slot.

## Migrate from a previous build

1. Back up the old RMS profile. Run Enhanced using a profile that contains the Stock or earlier Enhanced slot.
2. Load it and save to a manual slot. Opening the menu leaves the slot unchanged. Conversion happens on the next save to the chosen destination.
3. Restart to check that the new slot loads. Enhanced leaves the old RMS record and any old preview in place. Import requires only the main record.

The default build with `libs/jsr75_file.jar` uses files when JSR-75 and a private directory are available. Without these, or with `./Build.ps1 -SaveStorage Rms`, the game uses RMS. The emulator controls RMS directory names. Stock continues using its original format.

[RecordHandler](../src/GoF2/RecordHandler.java) looks for a file first, then `G2_Save_0` through `G2_Save_3`, then the corresponding legacy `GOF2_0` through `GOF2_3`. Settings follow the same order with `settings.dat`, `G2_Settings` and `GOF2_Options`. RMS mode skips files. Stores do not synchronize. Removing a file can reveal an older RMS slot. Only a missing slot permits fallback. Read failures, denied file access and unsupported versions are reported as unreadable.

## Format and recovery

[SaveSerializer](../src/GoF2/SaveSerializer.java) writes the magic `G2SV`, version 1 and total length, followed by sections with a four-byte tag and byte length. A final CRC32 covers all preceding bytes. Integers are big endian. Each of the ten required sections appears once. Readers skip unknown extra sections.

| Section | Contents |
| --- | --- |
| `META` | Elapsed play time in milliseconds (8 bytes) and station ID (4 bytes) |
| `PLYR` | Credits, rating, reputation, wingmen and passengers |
| `SHIP`, `CARG` | Equipped ship and cargo |
| `WRLD`, `ECON` | Discovery and visibility flags, wormholes, price history and station inventories |
| `MISS`, `PLAN` | Missions, agents, blueprint progress and pending goods |
| `ACHV`, `HINT` | Statistics, medals and help flags |

The menu checks the entire file checksum and decodes only `META`. It looks up the station name in the catalog. Only `PLYR` stores the balance. [LegacySaveReader](../src/GoF2/LegacySaveReader.java) handles older records without a header. The game applies a selected save after decoding and validating it.

[FileStorage](../src/GoF2/FileStorage.java) verifies a staged `.tmp`, moves the old file to `.bak`, installs the new file and checks it again. If interrupted with no primary, the reader uses `.bak`. Successful saves remove the backup. If the primary is corrupt, copy all files for the slot before attempting manual recovery. [RmsStorage](../src/GoF2/RmsStorage.java) appends and checks the new record before retiring its predecessor.

## Checks

After building, run this command in PowerShell 7 with JDK 8 and KEmulator nnx64 2.22.1.

```powershell
./tests/CheckSaves.ps1 -EmulatorDirectory 'C:\path\to\KEmulator'
```

The test uses temporary profiles. Pass `-Jar` to select another build and `-RmsOnly` for builds without JSR-75. To test an additional import, pass `-LegacySave` with the path to a copy of the main `1.rms` record. Checks cover all four slots, settings, missing previews, campaign stages, corruption, failed RMS writes and interrupted file replacement.
