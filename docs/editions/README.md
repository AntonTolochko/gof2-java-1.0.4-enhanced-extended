# Enhanced Classic and Enhanced Extended

[Русский](README.ru.md) · [Player guide](../../README.md) · [All guides](../README.md) · [Roadmap](../../ROADMAP.md#stabilize-enhanced)

**Enhanced Classic** applies all Enhanced fixes, interface changes and balance updates to the original V3 content. **Enhanced Extended** uses the same rules and adds playable content.

**Build status.** [Build.ps1](../../Build.ps1) currently builds Enhanced (the starting point for Extended) and Stock (the V3 reference). A separate Classic build is planned. The [Enhanced tests](../../tests/README.md#enhanced-baseline) record shared behavior and check Particle Shield separately. [Two-edition checks](../../tests/README.md#edition-acceptance-checks) still require Classic.

## What both editions keep

- The revised [interface](../interface/README.md) keeps **Status → Medals → Statistics** and removes obsolete tabs such as Online. Hangar groups items by type. Hangar and Info use 37 × 15 cells. Both editions keep the Beam Laser label, Recharge time, signed bonuses and shield recharge and repair rates. Info uses the active edition’s values.
- The map defaults to a 512 × 512 background. An explicitly replaced background takes precedence. Vibration stays removed. Invert Y-axis defaults to off for a new profile and retains a saved preference.
- Phantom is always for sale at Ko-on for **315,590 credits** (332,200 less 5%). The price stays the same after earning all five medals.
- Only five [gold medals](../medals/README.md) remain. Veteran marks a new game, Geologist requires drilling every core type, Explorer requires docking at every station, Engineer requires crafting from every available blueprint and Void Terror marks campaign completion. Bronze, silver and the discarded medals stay removed.
- **Void Terror** gives Keith black sunglasses and makes wingmen pay the player when hired, even at zero credits. **All five gold medals** replace the black sunglasses with gold ones and unlock the VoidX offer at Thynome. The game announces each benefit once.

Both editions keep the following fixes and safeguards.

- The local map places the player and wormhole markers on the correct orbits. Remote freelance jobs use reachable destinations.
- Space Lounge buyers request **cargo only**. All equipment and weapons are excluded, including Particle Shield. The item, quantity and payment stay fixed across conversations and reloads until station stock changes.
- Blueprint sellers cannot charge the player for an invalid offer or a plan already owned.
- [File saves](../saves/README.md#edition-compatibility-plan) keep recovery files after an interrupted write, report autosave failures and block overwriting incompatible or unreadable slots. Both editions support importing original RMS saves.

## Shared balance

Both editions use the [current Enhanced rules](../../README.md#gameplay-changes) for the original items, ships and missions.

- **Mining and refining.** Gunant’s Drill yields up to three cores per extraction, other drills one. Cores take priority over ore in the hold. Info shows Core Yield. Ordinary cores keep their Pure names. Both editions use **Ship → Shop → Refinery → Blueprints**. Refining 30 t of ordinary ore produces 1 t of its Pure material for free. Void materials are excluded. Only drilling counts toward Geologist.
- **Prices.** Both price bounds for cores, including Void Essence, are five times their V3 values. The new prices apply to all 12 original plans sold by agents. The Wolverine plan costs 30,000 credits.
- **Recipes and story.** Both editions use the revised T’yol, Rhoda Blackhole, Gunant’s Drill, Fluxed Matter Shield, Shadow Ninja and Khador Drive recipes. Khador grants the drive blueprint for 5 Void Essence. The delivery counts toward production exactly once.

## Where the editions differ

Classic keeps the original set of items, ships, destinations and missions. Extended adds items, ships, blueprints, agents, missions, systems, planets and stations as they become available. The only playable addition so far is Particle Shield with its blueprint and seller.

| Initial content | Enhanced Classic | Enhanced Extended |
| --- | --- | --- |
| Items and blueprints | 176 items and 13 plans | 177 items and 14 plans, including Particle Shield |
| K’ane Space Lounge | Original agents | Mashon Redal also sells the Particle Shield plan for 160,000 credits and stays after the sale. |
| Engineer | Craft all 13 original products. | Craft the same 13 products and Particle Shield. |

Both editions count only active content for collection medals. Every reward must be attainable within its own edition.

## Cloaking

Select an installed cloak in the action menu to hide from enemy fighters. Select it again to switch off early. The ship can still take damage. Both editions use the same [device settings](../../data/items/cloaking-devices).

| Device | Duration (s) | Recharge (s) |
| --- | ---: | ---: |
| Sight Suppressor II | 20 | 13.5 |
| U’tool | 10 | 5 |
| Yin Co. Shadow Ninja | 40 | 14.5 |

[Recharge](../../src/GoF2/PlayerEgo.java) starts from zero after either manual shutdown or expiry. Switching off Shadow Ninja after 10 seconds still requires a full 14.5-second recharge in both editions.

Shadow Ninja’s base price range shifts from 59,800–71,699 credits in Stock to 79,800–91,699 in both Enhanced editions. Each bound rises by 20,000 credits. [Station prices](../../src/GoF2/HangarTransactions.java) can vary by up to 5% above or below the local base price. The blueprint still costs 50,000 credits and the revised recipe includes 5 t of Pure Uranium.

## How to classify a change

Changes to the interface, mechanics and balance of existing content belong to Enhanced. A new item or mission goes to Extended together with its own price, recipe, dialogue, art and any features needed only for that addition. For example, changing the Khador objective is shared. Adding a separate mission for a new station belongs to Extended.

Some [planned additions](../../ROADMAP.md#expand-content) already have artwork. Count an item as available only when the player can obtain and use it. Document any change to this boundary here and update the [acceptance checks](../../tests/README.md#edition-acceptance-checks) with it.

See the [build design](../architecture/README.md#edition-build-design) and [save compatibility plan](../saves/README.md#edition-compatibility-plan) before changing catalogs, missions or import rules.
