# Enhanced Classic and Enhanced Extended

[Русский](README.ru.md) · [Player guide](../../README.md) · [All guides](../README.md) · [Roadmap](../../ROADMAP.md#stabilize-enhanced)

**Status.** This is the agreed scope for the first two editions. Today [Build.ps1](../../Build.ps1) builds Enhanced (the starting point for Extended) and Stock (the V3 reference). Classic is still planned. Stock lacks the shared Enhanced improvements.

## What both editions keep

- Bug fixes, the revised [interface](../interface/README.md), improved Hangar and Info screens and the shorter **Status → Medals → Statistics** sequence. Obsolete tabs such as Online stay removed.
- Phantom is always for sale at Ko-on at the usual station price, regardless of medals.
- Only five [gold medals](../medals/README.md) remain. Veteran marks a new game, Geologist requires drilling every core type, Explorer requires docking at every station, Engineer requires crafting from every available blueprint and Void Terror marks campaign completion. Bronze, silver and the discarded medals stay removed.
- **Void Terror** gives Keith black sunglasses and makes wingmen pay the player when hired, even at zero credits. **All five gold medals** replace the black sunglasses with gold ones and unlock the VoidX offer at Thynome.

## Where the editions differ

Classic uses the original Java ME 1.0.4 V3 rules for mining, prices, recipes and cloaking. Extended keeps the current [Enhanced balance](../../README.md#gameplay-changes) and adds content. The counts below describe the initial catalogs.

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

## How to classify a change

Fixes and improvements to existing screens belong in the shared game. New playable content, new mechanics and deliberate balance changes go to Extended by default. UI specific to an addition belongs with that addition. For example, both editions improve Info, while only Extended needs refinery instructions.

Particle Shield, its plan and its seller are the only new equipment package so far. The [planned additions](../../ROADMAP.md#expand-content) include items whose artwork already exists. Count an item as available only when the player can obtain and use it. Document any change to this boundary here and update the [acceptance checks](../../tests/README.md#edition-acceptance-checks) with it.

See the [build design](../architecture/README.md#edition-build-design) and [save compatibility plan](../saves/README.md#edition-compatibility-plan) before changing catalogs, missions or import rules.
