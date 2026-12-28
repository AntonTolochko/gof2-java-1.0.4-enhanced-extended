# Mascot V3 item fields

The [field map](../tools/item-fields.json) lists the 25 subtypes and the attribute IDs each one accepts. Group indices and subtype indices across the flattened groups are V3 IDs. Preserve their order. Read each record as three length-prefixed arrays of 32-bit integers. The first two contain ingredient IDs and quantities in matching slot order. The third contains alternating attribute IDs and values. The first nine pairs must remain in order.

| ID | Meaning |
| --- | --- |
| 0 | Permanent item ID, also the inventory reference and (Stock only) atlas slot |
| 1 | Group. Primary 0, secondary 1, turret 2, equipment 3, goods 4 |
| 2 | Subtype, from laser 0 to ore core 24. In-game type label at text ID 98 + subtype |
| 3 | Technology level |
| 4, 5 | Systems for the low and high price anchors |
| 6 | Shop appearance chance in percent, subject to station and recipe filters |
| 7, 8 | Low and high price anchors in credits. Preserve the reversed stock pair 400 and 200 on Void Crystals (164) |
| 9, 10 | Damage and optional EMP damage |
| 11 | Weapon recharge interval in ms |
| 12, 13 | Projectile lifetime in ms and speed in engine units. Info derives range using both and displays speed × 250 |
| 14, 15 | Explosion magnitude for bombs and nukes, turret rotation speed for turrets |
| 16, 17 | Shield capacity and recharge time in ms |
| 18, 19 | Armor points and EMP defense percent. EMP defense is displayed in Info. No separate combat use was found in this build |
| 20 | Cargo capacity bonus in percent |
| 21, 22 | Automatic tractor beam flag and lock time in ms |
| 23, 24, 25 | Booster percentage, recharge interval and duration in ms |
| 26 | Steering bonus in percent |
| 27, 28, 29 | Scanner lock time in ms and flags for class A asteroids and cargo |
| 30, 31 | Mining control and yield in percent. Control affects drift and handling. Yield affects mining speed |
| 32 | Passenger seats |
| 33, 34 | Cloak duration and cooldown in ms |
| 35 | Restrict ordinary sale to systems with race ID 1 |
| 36 | Optional guaranteed station ID, bypasses the ordinary filters. Zero is a valid station |
| 37 | Enhanced drill core yield, default 1. Stored after the stock pairs |
| 38, 39 | Optional Enhanced repair bot intervals `hullRepairMs` and `armorRepairMs`. The original bot omits both and keeps the 600 ms and 1,000 ms intervals |

Names use text IDs 569–744 for stock items. Keep these positions fixed. Recipe slot order, stock item IDs and the first thirteen blueprint positions are part of the original RMS format.

## Beyond the attributes

[TractorBeam](../src/GoF2/TractorBeam.java) draws a strip with texture 0 and UV bounds (16,13) through (47,19) for all three models. [Radar](../src/GoF2/Radar.java) uses fields 21–22 for acquisition. [Level](../src/GoF2/Level.java) selects gun visuals, [LaserGun](../src/GoF2/LaserGun.java) selects the flash and beam UVs, and [PlayerEgo](../src/GoF2/PlayerEgo.java) positions turret parts and handles repair ticks. Active devices, mining and jump travel have their own input and simulation code. An icon alone does not provide a new ability.

## Editing the catalog

Each [definition](../data/items) has a matching 37 × 15 PNG at the same relative path under [assets/items](../assets/items). The unique filename stem serves as the recipe key. For example, [Particle Shield](../data/items/shields/particle-shield.json) references `fluxed-matter-shield`. The JDK 8 compiler resolves keys before writing the binary table. Definition files have no numeric ID field.

### Identity and display

| File | Purpose | Editing rule |
| --- | --- | --- |
| [ids.json](../data/items/ids.json) | Index of each filename key in the binary catalog | Register each key once. Keep the first 177 entries in place. |
| [order.json](../data/items/order.json) | Enhanced Shop and equipment selection from cargo | Move a section within a group or a key within its type. Unlisted keys follow their peers in registration order. |
| [item-fields.json](../tools/item-fields.json) | V3 groups, subtypes and accepted attributes | Preserve serialized indices. Use the display file for sorting. |

The default order matches the original group, subtype and ID sequence. For example, move `particle-shield` within the `shield` section to change its displayed position. Its save key remains `particle-shield`. Technology level, recipe slots, installed equipment and transaction order are independent of this setting.

The compiler generates `ItemIds.GOLD`, `ItemGroup.EQUIPMENT`, `ItemType.SHIELD` and other constants from the catalog. In V3 Java, `getType()` returns the group and `getSort()` returns the subtype. Attribute constants live in [Item.java](../src/GoF2/Item.java). The original RMS block lengths are fixed in [LegacySaveReader.java](../tools/LegacySaveReader.java).

The source type `beam-laser` has its own [folder](../data/items/beam-lasers), display section and Info label. It compiles to the original laser subtype. A new beam must reference an M6 template such as `m6-a1-wulf` through `visualFrom`. Projectile lasers use `laser`.

### Adding an item

- Keep IDs 0–175 for Stock and 176 for Particle Shield. Append new keys to the registry for Enhanced. Never reuse a published key for a different item. Enhanced resolves the PNG from the JSON path at build time. Its catalog size is independent of the width of a single image. Device memory and Java ME class limits still apply.
- Set `type` from the [field map](../tools/item-fields.json). Each subtype selects its group and allowed stats. Clone an existing definition of that subtype. Keep the class folder and use a unique lowercase kebab-case filename. The name shown in the game can change independently.
- For additional equipment give a printable English `name` and `description`. Original descriptions use `descriptionTextId` to share existing strings. Extra names and descriptions are generated in ModConfig and never displace the medal text. Use `visualFrom` for additional weapons or turrets, pointing to an original weapon key of the same subtype.
- `price.minSystem` and `price.maxSystem` take system keys. `availability.guaranteedStation` takes a station key. See the [base registry](../tools/world-keys.json) and [world additions](world.md). The Enhanced core multiplier is still in [content.json](../content.json). `availability.chance` is a percentage. Omit `guaranteedStation` for ordinary random stock.
- A per-item `enhanced` block overrides just the supplied fields of `stats`, `price` and `availability`. A recipe override replaces the entire ordered array. Every ingredient has an `item` key and `quantity`. Keep original slot order for RMS imports. A blueprint and a seller are separate concepts. Recipes do not create NPCs or mission rewards.
- For a different catalog, pass `-ItemDirectory` and `-IconDirectory` to Build.ps1. Run `jjs.exe tools/ItemCatalog.js tests/CheckCatalog.js -- dist/GOF2-1.0.4-stock.jar dist/GOF2-1.0.4-enhanced.jar` to compare the default catalog against the two finished tables.

## Save compatibility

[G2SV v2](saves.md) associates price history with item and system keys. It matches each saved blueprint by product key and each delivered quantity by ingredient key. Keep the ingredient set of a published recipe intact. Adding a product or changing the order of its ingredients no longer moves existing progress.

### Legacy RMS import

The reader accepts Stock and older Enhanced records with or without RCP1. The original price histories (0–175), the first 13 plans, the Particle Shield plan and the RCP1 recipe counters have fixed positions.

Previous Enhanced builds could append records after RCP1. Each begins with a four-byte tag and a big-endian byte length. Empty extensions write nothing.

| Tag | Payload |
| --- | --- |
| PRC1 | Item ID from 176 onward, high and low prices and their system IDs |
| BPL1 | Additional product ID, ordered ingredient IDs and blueprint progress |
| SYS1 | System ID from 22 onward, visited and visible flags (6 bytes) |
| STN1 | Visited station ID from 100 onward and visited flag (5 bytes) |

Unknown tags and unknown optional IDs are skipped. A truncated tail leaves the last complete record intact. A plan with a mismatched ingredient list is ignored. Extra records are not retained by older writers. Use separate RMS copies for Stock and Enhanced. Old builds cannot safely read inventory containing an ID outside their own catalog.
