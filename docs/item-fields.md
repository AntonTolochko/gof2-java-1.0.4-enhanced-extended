# Mascot V3 item fields

The [field map](../tools/item-fields.json) lists the 25 subtypes and the attribute IDs each one accepts. Group indices and subtype indices across the flattened groups are V3 IDs. Preserve their order. Read each record as three length-prefixed arrays of 32-bit integers. The first two contain ingredient IDs and quantities in matching slot order. The third contains alternating attribute IDs and values. The first nine pairs must remain in order.

| ID | Meaning |
| --- | --- |
| 0 | Item index in this build, used for inventory and the Stock atlas |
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

[ItemCatalog.js](../tools/ItemCatalog.js) discovers `data/items/<class>/<key>.json` and expects a matching 37 × 15 PNG at `assets/items/<class>/<key>.png`. The filename stem must be unique across classes. Omit `id`, `key` and `icon` from the JSON. For example, [Particle Shield](../data/items/shields/particle-shield.json) uses [this icon](../assets/items/shields/particle-shield.png) and names `fluxed-matter-shield` as an ingredient.

### Identity and display

| File | Purpose | Editing rule |
| --- | --- | --- |
| [legacy-slots.json](../tools/legacy-slots.json) | Fixed positions for Stock, RMS and G2SV v1 | Leave unchanged. Stock uses items 0–175. Enhanced keeps Particle Shield at 176 and appends additional definitions sorted by key. |
| [order.json](../data/items/order.json) | Enhanced Shop and equipment selection from cargo | Move a section within a group or a key within its type. Unlisted items follow their peers in compiled order. |
| [item-fields.json](../tools/item-fields.json) | V3 groups, subtypes and accepted attributes | Preserve serialized indices. Use the display file for sorting. |

Adding a key that sorts earlier can shift other extension indices. Keep published keys stable for recipes and G2SV v3 saves. Edit `name` to change the label or move `particle-shield` within the `shield` section to change its display rank. Neither edit changes the item key.

The compiler generates `ItemIds.GOLD`, `ItemGroup.EQUIPMENT`, `ItemType.SHIELD` and other constants from the catalog. In V3 Java, `getType()` returns the group and `getSort()` returns the subtype. Attribute constants live in [Item.java](../src/GoF2/Item.java). The original RMS block lengths are fixed in [LegacySaveReader.java](../tools/LegacySaveReader.java).

### Adding an item

- Copy a definition of the same type and its icon under a new lowercase kebab-case key. Supply printable ASCII `name` (1–64 characters) and `description` (1–250). Stock definitions use `descriptionTextId`. Enhanced generates lookups for extra text in `ModConfig`.
- Use the [field map](../tools/item-fields.json) for the stats allowed by each subtype. The source types `beam-laser` and `drink` have their own display sections. In the V3 table they compile to `laser` and `commodity`, respectively.
- `price.minSystem` and `price.maxSystem` take [system keys](../data/world/systems). `availability.chance` is a percentage. Omit `availability.guaranteedStation` for random stock or supply a [station key](../data/world/stations).
- A per-item `enhanced` block overrides just the supplied fields of `stats`, `price` and `availability`. A recipe override replaces the entire ordered array. Every ingredient has an `item` key and `quantity`. Keep original slot order for RMS imports. A blueprint and a seller are separate concepts. Recipes do not create NPCs or mission rewards.
- For a different catalog, pass `-ItemDirectory` and `-IconDirectory` to Build.ps1. Run `jjs.exe tools/ItemCatalog.js tests/CheckCatalog.js -- dist/GOF2-1.0.4-stock.jar dist/GOF2-1.0.4-enhanced.jar` to compare the default catalog against the two finished tables.

### Type-specific fields

These fields belong at the top level of the definition, outside `stats`.

- **Ores.** Each `ore` needs a unique `ore-core` key in `core` and an `asteroidFrame` from 0 to 10. Every core must have one matching ore. Mining and refining use this link, as in [Gold](../data/items/ores/gold.json). Void Crystals yield Void Essence only through mining. The Enhanced core price multiplier is in [content.json](../content.json).
- **Drinks.** Give a regional drink the type `drink`. Set the system’s `drink` field to its key, as in [Union](../data/world/systems/union.json) and [Union Beer](../data/items/commodities/union-beer.json). The key also tracks collection progress.
- **Weapon visuals.** Original weapons and turrets use `projectileModel` except for beam lasers. Original `beam-laser`, `thermo`, `emp-bomb` and `nuke` definitions select a `visualVariant` (0–2). For an additional weapon or turret, remove both fields and set `visualFrom` to an original weapon key of the same source type. For example, a new beam laser can use [m6-a1-wulf](../data/items/beam-lasers/m6-a1-wulf.json).

## Save compatibility

[G2SV v3](saves.md) associates price history with item and system keys. It matches each saved blueprint by product key and each delivered quantity by ingredient key. Keep the ingredient set of a published recipe intact. Adding a product or changing the order of its ingredients no longer moves existing progress.

[Engineer and Geologist](../README.md#medals-and-rewards) cover all blueprints and core types in the current build. When adding a recipe, give the player a way to unlock it. When adding a core, make sure its ore can appear in class A asteroids. Refining ore in the hangar leaves the mining flag unchanged.

### Legacy RMS import

The reader accepts Stock and older Enhanced records with or without RCP1. The original price histories (0–175), the first 13 plans, the Particle Shield plan and the RCP1 recipe counters have fixed positions.

Previous Enhanced builds could append records after RCP1. Each begins with a four-byte tag and a big-endian byte length. Empty extensions write nothing.

| Tag | Payload |
| --- | --- |
| PRC1 | Item ID from 176 onward, high and low prices and their system IDs |
| BPL1 | Additional product ID, ordered ingredient IDs and blueprint progress |
| SYS1 | System ID from 22 onward, visited and visible flags (6 bytes) |
| STN1 | Visited station ID from 100 onward and visited flag (5 bytes) |

Unknown tags and unknown optional IDs are skipped. A truncated tail leaves the last complete record intact. A plan with a mismatched ingredient list is ignored. Extra records are not retained by older writers. Stock uses RMS. For Enhanced, follow the [offline migration steps](saves.md) with a copy and the original catalog order. Old builds cannot safely read inventory containing an ID outside their own catalog.
