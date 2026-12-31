# Enhanced Classic and Enhanced Extended

[Русский](README.ru.md) · [Player guide](../../README.md) · [All guides](../README.md) · [Roadmap](../../ROADMAP.md#stabilize-enhanced)

**Status.** This is the agreed scope for the first two editions. Today [Build.ps1](../../Build.ps1) builds Enhanced (the starting point for Extended) and Stock (the V3 reference). Classic is still planned. Stock lacks the shared Enhanced improvements.

## What both editions keep

- The revised [interface](../interface/README.md) keeps **Status → Medals → Statistics** and removes obsolete tabs such as Online. Hangar groups items by type. Hangar and Info use 37 × 15 cells. Both editions keep the Beam Laser label, Recharge time, signed bonuses and shield recharge and repair rates. Info uses the active edition’s values.
- The map defaults to a 512 × 512 background. An explicitly replaced background takes precedence. Vibration stays removed. Invert Y-axis defaults to off for a new profile and retains a saved preference.
- Phantom is always for sale at Ko-on for **315,590 credits** (332,200 less 5%). The V3 medal discount to 50,000 stays removed, even after earning all five medals. This exception also applies to Classic.
- Only five [gold medals](../medals/README.md) remain. Veteran marks a new game, Geologist requires drilling every core type, Explorer requires docking at every station, Engineer requires crafting from every available blueprint and Void Terror marks campaign completion. Bronze, silver and the discarded medals stay removed.
- **Void Terror** gives Keith black sunglasses and makes wingmen pay the player when hired, even at zero credits. **All five gold medals** replace the black sunglasses with gold ones and unlock the VoidX offer at Thynome. The game announces each benefit once.

Both editions keep the following fixes and safeguards.

- The local map places the player and wormhole markers on the correct orbits. Remote freelance jobs use reachable destinations.
- Space Lounge buyers request **cargo only**. All equipment and weapons are excluded, including Particle Shield. The item, quantity and payment stay fixed across conversations and reloads until station stock changes.
- Blueprint sellers cannot charge the player for an invalid offer or a plan already owned.
- [File saves](../saves/README.md#edition-compatibility-plan) keep recovery files after an interrupted write, report autosave failures and block overwriting incompatible or unreadable slots. Both editions support importing original RMS saves.

## Where the editions differ

Classic uses the original Java ME 1.0.4 V3 rules for mining, item and blueprint prices, recipes and cloaking. Extended keeps the current [Enhanced balance](../../README.md#gameplay-changes) and adds content. The counts below describe the initial catalogs.

| Feature | Enhanced Classic | Enhanced Extended |
| --- | --- | --- |
| Equipment and blueprints | 176 original items and 13 plans. No Particle Shield or extra seller. | 177 items and 14 plans. Mashon Redal sells the Particle Shield plan for 160,000 credits at K’ane and stays after the sale. |
| Hangar | Ship → Shop → Blueprints | Ship → Shop → Refinery → Blueprints. Refine 30 t of ordinary ore into 1 t of the corresponding Pure material. Void materials are excluded. |
| Mining | One core per successful extraction with any drill, subject to cargo space. Original core names. | Up to three with Gunant’s Drill, one with other drills. Info shows Core Yield. Ordinary cores use Pure names. |
| Prices | V3 item ranges and original sellers’ blueprint prices. The Wolverine plan costs 5,200. | Both price bounds for cores including Void Essence rise fivefold. Plan price overrides apply. The Wolverine plan costs 30,000. |
| Recipes and Khador | Original components and amounts. Deliver 50 Void Crystals for the Khador Drive. | Revised recipes. Deliver 5 Void Essence for the Khador Drive. |
| Cloaking | Original durations, recharge times and prices. Switching off early retains elapsed time toward recharge. | Revised timings and Shadow Ninja price range. Switching off early starts a full recharge. |
| Engineer | Produce all 13 originals. | Produce all 13 originals and Particle Shield. |

Both editions load mined cores before ore and credit Khador’s delivery toward production exactly once. Buying or refining a core never counts as drilling. Engineer follows the active plans, so a Classic player can earn all five medals without any Extended item.

Extended revises six original recipes for T’yol, Rhoda Blackhole, Gunant’s Drill, Fluxed Matter Shield, Shadow Ninja and Khador Drive. Its price overrides apply to all 12 original plans sold by agents. Khador Drive remains a story reward in both editions.

## Cloaking

Select an installed cloak in the action menu to hide from enemy fighters. Select it again to switch off early. The ship can still take damage. The [device settings](../../data/items/cloaking-devices) below are in seconds. After automatic shutdown both editions require the full recharge time.

| Device | Classic duration | Classic recharge | Extended duration | Extended recharge |
| --- | ---: | ---: | ---: | ---: |
| Sight Suppressor II | 15 | 18 | 20 | 13.5 |
| U’tool | 28 | 32 | 10 | 5 |
| Yin Co. Shadow Ninja | 46 | 40 | 40 | 10.5 |

**Manual shutdown.** Classic follows V3 and counts the time spent cloaked toward recharge. [Extended](../../src/GoF2/PlayerEgo.java) restarts the timer at zero. Switch off Shadow Ninja after 10 seconds and the remaining wait is about 30 seconds in Classic and 10.5 seconds in Extended. In Classic, switching it off after 41 seconds makes it ready on the next update. Letting it expire at 46 seconds starts the full 40-second wait.

Shadow Ninja costs 59,800–71,699 credits in Classic and 59,800–91,699 in Extended. Its blueprint costs 9,000 and 50,000 respectively. Extended adds 5 t of Pure Uranium to the recipe. Prices for the other two cloaks stay unchanged.

## How to classify a change

Fixes and improvements to existing screens belong in the shared game. New playable content, new mechanics and deliberate balance changes go to Extended by default. UI specific to an addition belongs with that addition. For example, both editions improve Info, while only Extended needs refinery instructions.

Particle Shield, its plan and its seller are the only new equipment package so far. The [planned additions](../../ROADMAP.md#expand-content) include items whose artwork already exists. Count an item as available only when the player can obtain and use it. Document any change to this boundary here and update the [acceptance checks](../../tests/README.md#edition-acceptance-checks) with it.

See the [build design](../architecture/README.md#edition-build-design) and [save compatibility plan](../saves/README.md#edition-compatibility-plan) before changing catalogs, missions or import rules.
