# Galaxy on Fire 2 Java ME — Particle Shield

Patch sources for the local Galaxy on Fire 2 1.0.4 Mascot V3 build for KEmulator. Mashon Redal sells the Particle Shield blueprint on K’ane in the Ni’mrrod system for 60,000 credits. He stays in the Space Lounge after the sale. The gold Handyman and Engineer medals require 14 owned and 14 distinct completed blueprints respectively.

The Hangar and Info screens use 37 × 15 cells with 31 × 15 sprites. Optional save and keyboard bindings are available as separate release downloads.

[DeepOpen](https://github.com/BaalNetbek/DeepOpen) is the upstream decompilation and deobfuscation reference for the Java ME game. This release was built by applying the patches in this repository to the 1.0.4 JAR. The build below uses that JAR directly.

## Build

Run the following command in PowerShell with a Java 8 installation that includes Nashorn (`jjs.exe`).

    .\Build.ps1 -BaseJar 'C:\path\to\base.jar' -OutputJar 'C:\path\to\ParticleShield.jar' -Jjs 'C:\path\to\Java8\bin\jjs.exe'

Supported inputs, by SHA-256:

- Local 1.0.4 build before Particle Shield — `E7096ACCBAC735AE24540DEA0DE4387B2353ECB581FF95C8E8F4AA944FEA4E2B`.
- Intermediate Particle Shield build with recovery rates in Info — `6E977114C096AF18C0BD657BCFCE53BE1B9B4AAA79CCB8424FDC829D25310645`.

[Русская документация](README.md)
