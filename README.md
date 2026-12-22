# Galaxy on Fire 2 Java ME 1.0.4 Enhanced Extended

**Languages** · English · [Русский](README.ru.md)

A mod for the **Mascot Capsule V3** build of Galaxy on Fire 2 Java ME. For packaged builds, the optional save and the optional KEmulator keyboard preset, see [Releases](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/releases).

## Gameplay changes

### Particle Shield and blueprint

- Mashon Redal sells the Particle Shield blueprint for 60,000 credits on K’ane in the Ni’mrrod system. He stays in the Space Lounge after the sale.
- The shield has 380 capacity and a recharge time of 55,000 ms. The recipe and shield stats are defined in [content.json](content.json).

### Ships and pricing

- Phantom is always stocked at Ko-on. It uses standard ship pricing regardless of medals.
- Ship prices and trade-in values in the Hangar use the base price with a discount equal to the station’s tech level as a percentage. Phantom’s base price is 332,200 credits, giving a price of 315,590 at tech level 5 on Ko-on.

### Medals and rewards

- The mod removes 28 medals that rewarded grinding, trivial actions or redundant milestones. The nine remaining medals are **Veteran, Void Terror, Space Tourist, Explorer, Geologist, Adv. Geologist, Handyman, Engineer and Barkeeper**.
- Gold Handyman requires owning all 14 blueprints. Gold Engineer requires completing all 14 distinct blueprints.
- Gold in all nine medals unlocks VoidX for purchase at Thynome and Keith’s golden portrait.

### Interface

- The Hangar and Info screens use 37 × 15 item cells. The Hangar groups items by type when buying and selling.
- Info shows shield recharge time and recovery rate, plus hull and armor repair rates for repair bots. The map uses a 512 × 512 background by default.

## Build

Use PowerShell, Java 8 with Nashorn (`jjs.exe`) and the [original GoF2 V3 1.0.4 JAR from DeepOpen](https://github.com/BaalNetbek/DeepOpen/blob/main/Recaf/GoF2/V3_1.0.4/GoF2_V3_1.0.4.jar). The build checks the input’s SHA-256 against `CA819F67A135A321CDC60B35D4F0474B3DBCD28AB5C0329327FE0D008563E4C4`.

    .\Build.ps1 -BaseJar 'C:\path\to\GoF2_V3_1.0.4.jar' -OutputJar 'dist\Galaxy_On_Fire_2_Extended.jar' -Jjs 'C:\path\to\Java8\bin\jjs.exe'

Repeated builds with the same inputs and Java version produce the same SHA-256. Test the output in a separate KEmulator installation. Saves and emulator settings are optional downloads for playing.

## Customize the build

Use this section to find the file to edit when making your own build. After editing, rerun [Build.ps1](Build.ps1).

| To change | Edit | Alternate input |
| --- | --- | --- |
| Particle Shield stats, blueprint and seller, gold requirements for Handyman and Engineer, guaranteed ship stock or item cell width | [content.json](content.json) | `-ContentFile` |
| Existing ships, items, stations, systems, agents and game text | [tables/stock](tables/stock) · [Table guide](tables/README.md) | `-TableDirectory` |
| Stock images, sounds, textures, models and animations | [assets/stock](assets/stock) · [Asset guide](assets/README.md) | `-AssetDirectory` |
| The mod’s Particle Shield icon or default map background | [assets/particle-shield.png](assets/particle-shield.png) or [assets/fog-512.png](assets/fog-512.png) | |

The [equipment icon guide](docs/icons/README.md) shows how the designs change across tiers and how to verify Particle Shield with a pixel overlay.

The stock guides cover export, verification and repacking. They document the 21 external data tables and 613 stock assets read by the build.

Particle Shield ID 176, seller ID 16 and the five recipe slots are fixed for save compatibility. When changing the recipe, use a save where that production has yet to start. Adding a ship, system, station or mission requires extending the build patches and may require a save format change.
