# Development plan

[Working instructions](AGENTS.md) · [Current architecture](docs/architecture.md) · [Issues](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues)

The current priority is to fix defects and refactor the reconstructed game for **KEmulator on modern PCs**. Preserve V3 gameplay, physics, save compatibility and the [intentional changes in Enhanced](README.md#gameplay-changes). The JAR still targets Java ME. Support for legacy phones is outside the project scope.

After stabilization, consider new equipment, ships, destinations and missions inspired by Valkyrie and Supernova. The selection and order remain open. Changes to balance or mechanics need their own scope. A standalone Windows port is a long-term goal. Replacing the engine, rebuilding physics and recreating production art or audio sources are outside this plan.

## Suggested order

Use the first applicable step for the requested task. The rows describe milestones and evidence of completion. Check Git and the linked issues for current status before starting work.

| Step | Work | Evidence to move on |
| --- | --- | --- |
| 1. Verify the baseline | Build Stock and Enhanced from the target commit. Repeat the relevant [integration checks](#integration-checks) when a change touches these areas. | Both variants build, the checks pass and any gaps in manual coverage are recorded. Verify ancestry before merging shared branches. |
| 2. Make regression checks repeatable | Consolidate the [existing commands](tests/README.md) behind a single test entry point. Separate frozen reference cases, current-catalog checks and temporary extension fixtures. | A clean checkout reports passes, failures and skipped prerequisites. Adding an item can be tested without erasing reference coverage. |
| 3. Refactor one workflow at a time | Start with buying, selling, blueprints and equipment. Then consider persistent state, world generation, navigation and campaign interactions. Trace the code before choosing class boundaries. | A before-and-after test shows the same results, including errors and restored state. Each extraction has one clear owner. Style cleanup stays reviewable on its own. |
| 4. Prove the extension path | Try one existing equipment type with a temporary definition and icon. Use the same approach for a ship, a destination and a mission. Repeat as each subsystem changes. | A second record using the same mechanics requires only data and compatible art. Verify save/load and unaffected existing content. |
| 5. Expand deliberately | Add approved content in small playable groups. Separate genuinely new capabilities, such as time extension, from individual products and balance decisions. | Each group has a working acquisition path, effect, presentation, persistence and documented differences from the reference game. |

## Integration checks

Use the [test guide](tests/README.md) for commands and fixtures. The issues below describe regressions that the checks should catch.

- [#1 Save replacement](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/1) and [#2 Catalog identity](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/2) cover failure recovery and compatible identifiers. After a failed overwrite, restart the isolated emulator and load the old slot through the menu. Repeat for autosave.
- [#6 Orbit markers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/6) and [#5 Job destinations](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/5) cover displayed planet identity and reachable routes.
- [#3 Station geometry](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/3) and [#4 Blueprint offers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/4) cover invalid additions and protecting the player from an invalid transaction.

Use temporary catalog entries to check that a save restores equipment, cargo, recipes, locations and missions after indices move. Keep these cases separate from the playable catalog.

## Release review

Before a release, verify the path from a clean checkout to a playable build, test a copy of a previous-version save and list unverified scenarios. Update the roadmap when priorities or completion criteria change.
