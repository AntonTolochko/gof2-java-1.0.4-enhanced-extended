# Development plan

[Working instructions](AGENTS.md) · [Current architecture](docs/architecture.md) · [Issues](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues)

## Project goals

**Now.** Make the reconstructed sources readable and the existing game reliable on **KEmulator on modern PCs**. Refactor one workflow at a time. Preserve original V3 gameplay, physics and save compatibility, including the [intentional differences in Enhanced](README.md#gameplay-changes). Reproduce bugs and fix them separately from refactoring. The current JAR must work with the Java ME toolchain and KEmulator. Supporting old phones is outside the project scope.

**Later.** Plan new content once the existing game has been refactored and tested. Valkyrie and Supernova are possible sources of inspiration. The selection, balance and order of additions remain open. A standalone **Windows port** that runs without KEmulator is a long-term goal.

## Next steps

For the catalog integration, start with the [handoff in PR #7](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/7). Check the current head, its base and the last tested revision. The catalog changes build on the [storage and campaign work through 18b2c1f](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/commit/18b2c1f2b9f7940aa2c562b4db2bf543c2c4b877). Earlier test reports cover only the revisions they name.

| Step | Work | Evidence to move on |
| --- | --- | --- |
| 1. Stabilize the baseline | Check the story compiler against catalog discovery, then verify the combined catalog, campaign and save changes. Handle the [integration checks](#integration-checks) in focused changes. | Stock and Enhanced build from the same revision. Check the original 46 stages, four temporary stages and older saves. Record results and outstanding manual checks. Verify ancestry before integration. |
| 2. Make regression checks repeatable | Consolidate the [existing commands](tests/README.md) behind a single test entry point. Separate frozen reference cases, current-catalog checks and temporary extension fixtures. | A clean checkout reports passes, failures and skipped prerequisites. Adding an item can be tested without erasing reference coverage. |
| 3. Refactor one workflow at a time | Start with buying, selling, blueprints and equipment. Then consider persistent state, world generation, navigation and campaign interactions. Trace the code before choosing class boundaries. | A before-and-after test shows the same results, including errors and restored state. Each extraction has one clear owner. Style cleanup stays reviewable on its own. |

Use temporary catalog entries to check that a save still restores the same equipment, cargo, recipes, locations and missions after indices move. Keep these test cases separate from the playable catalog.

## Integration checks

These are starting references for the catalog work. Read the issue and inspect the target commit first. A closed issue can have a fix on another branch. An open issue can be awaiting verification only.

- [#1 Save replacement](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/1) and [#2 Catalog identity](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/2) cover failure recovery and compatible identifiers. Verify the integrated build, including manual and automatic saves on an isolated profile.
- [#6 Orbit markers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/6) and [#5 Job destinations](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/5) cover displayed planet identity and reachable routes.
- [#3 Station geometry](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/3) and [#4 Blueprint offers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/4) cover invalid additions and protecting the player from an invalid transaction.

## Release review

Before a release, verify the path from a clean checkout to a playable build, test a copy of a previous-version save and list unverified scenarios. Update the roadmap when priorities or completion criteria change.
