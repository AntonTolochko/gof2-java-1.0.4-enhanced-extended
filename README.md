# Galaxy on Fire 2 Java ME 1.0.4 · Mascot V3

**Languages** · English · [Русский](README.ru.md)

This revision builds the stock MIDlet from 125 reconstructed Java files, a MIDlet manifest, 613 editable assets and 21 JSON tables. The compiler has an empty application classpath. Neither an original game JAR nor a decompiler is needed.

## Build from a clean checkout

On Windows use PowerShell 7, a full JDK 8 with Nashorn and the Java ME SDK files under [DeepOpen code/build](https://github.com/BaalNetbek/DeepOpen/tree/main/code/build). Only `tools/preverify.exe` and five API libraries under `libs/` are used (`cldc11`, `midp21`, `jsr135`, `mascotv3`, `nokiaui`). The SDK is a build dependency and is not included in the game.

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk8'
$env:GOF2_J2ME_SDK = 'C:\path\to\DeepOpen-main\code\build'
./Build.ps1
```

Open `dist/GOF2-1.0.4-stock.jar` in KEmulator. Keep a separate RMS folder for tests. The MIDlet name and vendor match the original, so the emulator can see existing saves if you reuse a profile.

## Source layout

- [src/AE](src/AE) contains the engine, Mascot V3 rendering, math, input and sound.
- [src/GoF2](src/GoF2) contains the game state, items, combat, campaign and save format.
- [src/Main](src/Main) contains the MIDlet, screens, Hangar and bar.
- [Stock assets](assets/stock/data/) and [tables](tables/stock/) contain game resources. [Equipment icon guide](docs/icons/README.md) explains the pixel art. Material for the enhanced edition is not applied in this revision.

The Java was reconstructed from the supplied V3 1.0.4 binaries and [DeepOpen](https://github.com/BaalNetbek/DeepOpen/tree/main/Recaf/GoF2/V3_1.0.4) names using Vineflower 1.11.2. Class names, compiler optimizations and the ZIP container differ from the original. Some local names still reflect decompilation. The build targets CLDC 1.1 and MIDP 2.0. It compiles Java 1.3 to class format 1.1, preverifies the classes, serializes the resources and writes a new JAR with fixed entry timestamps. Rebuilds can be compared using the same JDK and PowerShell version.
