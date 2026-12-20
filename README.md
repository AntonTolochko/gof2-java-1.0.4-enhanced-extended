# Galaxy on Fire 2 Java ME 1.0.4 Enhanced Extended

A mod for the **Mascot Capsule V3** build. Mashon Redal sells the Particle Shield blueprint on K’ane in the Ni’mrrod system and stays in the Space Lounge after the sale. The gold Handyman and Engineer medals require 14 owned and 14 distinct completed blueprints respectively. The Hangar and Info screens use 37 × 15 item cells.

The mod removes 28 medals that mostly rewarded grinding, trivial actions or redundant milestones. The nine remaining medals are **Veteran, Void Terror, Space Tourist, Explorer, Geologist, Adv. Geologist, Handyman, Engineer and Barkeeper**. Earn gold in all nine to unlock VoidX at Thynome and Keith's golden portrait.

Phantom is stocked at Ko-on and uses standard ship pricing regardless of medals.

The playable JAR, optional save and optional keyboard preset are separate downloads in [Releases](../../releases). The build uses no save or emulator settings.

## Build

Start with the [original GoF2 V3 1.0.4 JAR from DeepOpen](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar). The script checks its SHA-256 against `CA819F67A135A321CDC60B35D4F0474B3DBCD28AB5C0329327FE0D008563E4C4`. Use PowerShell and Java 8 with Nashorn (`jjs.exe`).

    .\Build.ps1 -BaseJar 'C:\path\to\GoF2_V3_1.0.4.jar' -OutputJar 'dist\Galaxy_On_Fire_2_Extended.jar' -Jjs 'C:\path\to\Java8\bin\jjs.exe'

Repeated builds with the same inputs and Java version produce the same SHA-256. The script patches classes and resources in a temporary directory. To test the result, open it in a separate KEmulator installation.

## Stock game tables

[tables/stock](tables/stock) contains all 21 external data tables from the original Mascot V3 JAR. [Table tools and format guide](tables/README.md) shows how to export, verify and rebuild the tables. The normal build reads those JSON files before applying the mod patches. Use `-TableDirectory` to build with an alternate copy.

## Edit content

Use [content.json](content.json) for mod settings, [tables/stock](tables/stock) for the original game tables and [assets/stock](assets/stock) for the original images, audio and Mascot V3 models and animations. Replace assets at their existing paths and rebuild. See the [asset guide](assets/README.md) for export, verification and the spritesheets the build extends.

Edit [content.json](content.json) and rebuild. Pass `-ContentFile` to use a different JSON file. The build checks ranges, unique ingredient IDs and the seller’s station/system pairing.

| Field | Editable data |
| --- | --- |
| `particleShield` | Name, description, capacity, recharge time in milliseconds, price range and tech level. |
| `blueprint` | Price, seller name, race and location, offer text, ingredient IDs and quantities. Ingredient labels are editor notes. The game uses each item’s in-game name. |
| `medals` | Gold requirements for Handyman and Engineer, from 7 to 14. |
| `shipStock` | An existing ship guaranteed to appear at a selected existing station. |
| `interface` | An odd item cell width from 31 to 41 pixels. |
| `assets/` | The 31 × 15 Particle Shield sprite and the mod’s default 512 × 512 map background. |
| `assets/stock/` | Original images, sounds, textures, models and animations. Use `-AssetDirectory` for an alternate copy. |

Particle Shield ID 176, seller ID 16 and the five recipe positions are fixed for save compatibility. When changing the recipe, use a save where that production has yet to start. Adding a new ship, system, station or mission requires extending the patches and game data tables, and may require a save format change. The stock configuration currently references existing ships and stations.

[Русская документация](README.ru.md)

