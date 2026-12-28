# Development plan

[Working instructions](AGENTS.md) · [Current architecture](docs/architecture.md) · [Issues](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues)

The goal is to extend the Mascot V3 game with equipment, ships, destinations and missions inspired by Valkyrie and Supernova. Preserve existing gameplay and saves during cleanup. Changes to balance or mechanics need their own scope. Replacing the engine, rebuilding physics and recreating production art or audio sources are outside this plan.

## Starting point for the catalog integration

The last gameplay commit at the time of this handoff was [18b2c1f](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/commit/18b2c1f2b9f7940aa2c562b4db2bf543c2c4b877). Its history already includes the item, world, save-storage, catalog-fixes and story changes. Check whether the current target contains that commit with `git branch -a --contains 18b2c1f`. Review the integration checks below before adding more content. Remove this checkpoint once the integration is complete.

## Suggested order

Use the first applicable step for the requested task. The rows describe milestones and evidence of completion. Check Git and the linked issues for current status before starting work.

| Step | Work | Evidence to move on |
| --- | --- | --- |
| 1. Stabilize the baseline | Integrate the catalog and storage work with its history intact. Resolve the relevant [verification tasks](#integration-checks) in focused changes. | A known-good revision builds both variants, passes the relevant tests and records outstanding manual checks. Verify ancestry before any authorized merge or branch cleanup. |
| 2. Make regression checks repeatable | Consolidate the [existing commands](tests/README.md) behind a single test entry point. Separate frozen reference cases, current-catalog checks and temporary extension fixtures. | A clean checkout reports passes, failures and skipped prerequisites. Adding an item can be tested without erasing reference coverage. |
| 3. Refactor one workflow at a time | Start with buying, selling, blueprints and equipment. Then consider persistent state, world generation, navigation and campaign interactions. Trace the code before choosing class boundaries. | A before-and-after test shows the same results, including errors and restored state. Each extraction has one clear owner. Style cleanup stays reviewable on its own. |
| 4. Prove the extension path | Try one existing equipment type with a temporary definition and icon. Use the same approach for a ship, a destination and a mission. Repeat as each subsystem changes. | A second record using the same mechanics requires only data and compatible art. Verify save/load and unaffected existing content. |
| 5. Expand deliberately | Add approved content in small playable groups. Separate genuinely new capabilities, such as time extension, from individual products and balance decisions. | Each group has a working acquisition path, effect, presentation, persistence and documented differences from the reference game. |

## Integration checks

These are starting references for the catalog work. Read the issue and inspect the target commit first. A closed issue can have a fix on another branch. An open issue can be awaiting verification only.

- [#1 Save replacement](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/1) and [#2 Catalog identity](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/2) cover failure recovery and compatible identifiers. Verify the integrated build, including manual and automatic saves on an isolated profile.
- [#6 Orbit markers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/6) and [#5 Job destinations](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/5) cover displayed planet identity and reachable routes.
- [#3 Station geometry](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/3) and [#4 Blueprint offers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/4) cover invalid additions and protecting the player from an invalid transaction.

## Release review

Before a release, verify the path from a clean checkout to a playable build, test a copy of a previous-version save and list unverified scenarios. Update the roadmap when priorities or completion criteria change.
