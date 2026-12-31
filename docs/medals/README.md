# Enhanced medals

[Русский](README.ru.md) · [Player guide](../../README.md#medals-and-rewards) · [Save format](../saves/README.md#medals-and-progress) · [Tests](../../tests/README.md#medals) · [All guides](../README.md)

Stock keeps the [37 original medals](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/blob/696aac30a6c171221c1dfc1f1acd1716dfc7f191/src/GoF2/Achievements.java). Enhanced keeps five gold awards for campaign milestones, exploration, mining and crafting. The other 32 included repetitive quotas, incidental actions and a medal for collecting medals. Removing them keeps the final rewards tied to completing distinct parts of the game.

## Where progress comes from

All five medals and their rewards are shared in the [edition plan](../editions/README.md). Engineer and its Info list must use only the active plans. The first Classic catalog requires 13 completed products. Extended requires 14, including Particle Shield.

[Achievements](../../src/GoF2/Achievements.java) uses the same collection counts and completion checks for awards and Info. Each successful event checks the affected medal. [ModStation](../../src/Main/ModStation.java) drains the pending notifications one at a time at the station.

| Medal and key | Trigger | Evidence used by the game |
| --- | --- | --- |
| Veteran (`veteran`) | [Status](../../src/GoF2/Status.java) initializes a new game | `Achievements.init()` grants it immediately, without a pending notification. |
| Geologist (`geologist`) | [PlayerEgo](../../src/GoF2/PlayerEgo.java) puts an extracted core into free cargo space | Each entry in `Status.minedCoreTypes` corresponds to a core in `ModConfig.CORE_IDS`. Buying or refining material does not set the flag. |
| Explorer (`explorer`) | [Station.visit()](../../src/GoF2/Station.java) records the first docking | `Galaxy.getVisitedStations()` tracks individual stations, including those in hidden systems. Opening the map does not count. |
| Engineer (`engineer`) | [BluePrint.finishProduction()](../../src/GoF2/BluePrint.java) increments `timesProduced` | Every plan must have a positive production count. Unlocking a plan or owning its product alone leaves it incomplete. |
| Void Terror (`void-terror`) | [Status.nextCampaignMission()](../../src/GoF2/Status.java) advances the campaign | `Status.gameWon()` tests the V3 completion milestone. Extra stage indices do not determine victory. |

## Rewards and reloads

[StatusPanel](../../src/Main/StatusPanel.java) gives the full set’s gold sunglasses priority over the black pair from Void Terror. [SpaceLounge](../../src/Main/SpaceLounge.java) uses `wingmenPayPlayer()` for offer text, affordability and payment direction. [Generator](../../src/GoF2/Generator.java) refreshes the VoidX offer at Thynome when the hangar opens, preserving the other ships in stock.

[GameRecord](../../src/GoF2/GameRecord.java) calls `Achievements.restore()` after restoring progress. It recalculates awards against the current catalogs. A new station can suspend Explorer, the gold portrait and the VoidX offer until the player docks there. Existing visits and an owned ship remain intact. Adding a plan or core has the same effect on its collection. See [save compatibility](../saves/README.md#medals-and-progress) for key validation and import behavior.

## Editing the catalog

1. Edit [data/medals.json](../../data/medals.json) for display order, `name` (1–32 printable ASCII characters) or `description` (1–250). Rename a medal through `name`. Changing or removing a published `key` prevents loading saves that contain it. [EnhancedData.js](../../tools/EnhancedData.js) checks that each rule has exactly one entry and generates `MedalIds`. Stock keeps its original text slots.
2. For a new medal, add its key to the build’s `rules` list and the JSON. Implement the persistent progress check in `Achievements`, update `details()` and call `check()` on success. Verify that `restore()` can reconstruct it. Every new medal also affects `gotAllMedals()`.
3. For an existing collection, verify that players can [unlock each new plan, build the product and mine each new core](../item-fields/README.md#adding-an-item). Confirm that each [new station](../world/README.md#systems-and-stations) can be reached. A larger catalog changes requirements automatically.
4. Run the [game and medal UI checks](../../tests/README.md#medals) and [catalog migration test](../../tests/README.md#catalog-migration). Check the last missing entry, a repeat action, reload, notifications and rewards. Update both player guides when requirements change.
