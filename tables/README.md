# Stock Mascot V3 data tables

This directory contains editable JSON for every standalone binary table and language table in the original 1.0.4 V3 JAR. The build applies these tables before the mod patches.

| Files under `stock/` | Rows or contents |
| --- | --- |
| `txt/items.json` | 176 stock items and their recipes. Attribute records contain an ID and a value in on-disk order. |
| `txt/ships.json`, `txt/shipparts.json` | 37 ships and 37 groups of model parts. |
| `txt/systems.json`, `txt/stations.json`, `txt/stationparts.json` | 22 systems, 100 stations and 82 groups of model parts. |
| `txt/agents.json` | 16 fixed agents, including blueprint and system coordinate sellers. |
| `txt/names_*.json` | 13 name dictionaries for randomly generated characters. |
| `lang/ru/ru.json` | 1,198 strings, including menus, item and ship names, and story dialogue. The path is named `ru` in this JAR and its strings are in English. |

In a string table the array index is the text ID. In the stock language table, ship names start at 532 and item names at 569. In the item table, attribute IDs 3, 7 and 8 are tech level, minimum price and maximum price. For shields, 16 and 17 are capacity and recharge time in milliseconds. Other attribute values depend on item type. Fields such as `field4` retain their position and signed value where the codec does not assign a gameplay meaning.

Keep record order, IDs and fixed table sizes. A stock recipe must retain its existing number of ingredient slots because save files store progress by slot. Edit existing records or add entries to name dictionaries. Creating items, ships, systems or stations requires game code changes for the additional records and may require save migration. The exporter excludes images and models, and does not lift rules or tables embedded in class files. There is no standalone mission table in this JAR.

## Commands

From the repository root in PowerShell, with Java 8's `jjs.exe` on PATH and `$base` pointing to the [original Mascot V3 JAR](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar):

    jjs.exe .\tools\tables.js -- export $base .\exported-tables
    jjs.exe .\tools\tables.js -- verify $base .\tables\stock
    jjs.exe .\tools\tables.js -- repack $base .\exported-tables .\stock-repacked.jar

`verify` serializes every JSON table and checks the resulting bytes against the original entry. `repack` uses the serialized data to build a standalone JAR without applying the mod. With unchanged tables it copies the original JAR byte for byte. Text uses Java's modified UTF-8 format on disk and ordinary UTF-8 in the JSON.

To apply the mod on top of a modified export, run `Build.ps1` with `-TableDirectory .\exported-tables`. Existing mod fields are still controlled by `content.json`.
