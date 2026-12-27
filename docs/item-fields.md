# Mascot V3 item fields

The [field map](../tools/item-fields.json) lists the 25 subtypes and the attribute IDs each one accepts. The index in each array is its V3 ID. Read each record as three length-prefixed arrays of 32-bit integers. The first two contain ingredient IDs and quantities in matching slot order. The third contains alternating attribute IDs and values. The first nine pairs must remain in order.

| ID | Meaning |
| --- | --- |
| 0 | Permanent item ID, also the inventory reference and atlas slot |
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

Names use text IDs 569–744 for stock items. Keep these positions fixed. Recipe slot order, stock item IDs and the first thirteen blueprint positions are part of the save format.

## Beyond the attributes

[TractorBeam](../src/GoF2/TractorBeam.java) draws a strip with texture 0 and UV bounds (16,13) through (47,19) for all three models. [Radar](../src/GoF2/Radar.java) uses fields 21–22 for acquisition. [Level](../src/GoF2/Level.java) selects gun visuals, [LaserGun](../src/GoF2/LaserGun.java) selects the flash and beam UVs, and [PlayerEgo](../src/GoF2/PlayerEgo.java) positions turret parts and handles repair ticks. Active devices, mining and jump travel have their own input and simulation code. An icon alone does not provide a new ability.
