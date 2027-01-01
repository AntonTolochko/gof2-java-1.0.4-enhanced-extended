# Development roadmap

[Agent instructions](AGENTS.md) · [Architecture](docs/architecture/README.md) · [Tests](tests/README.md) · [Open PRs](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pulls) · [Issues](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues)

## How to continue

1. When asked to continue the roadmap, refresh `origin/main` and take the **first unchecked task** in the [ordered queue](#ordered-queue). Check open PRs and issues for that task. If a PR is still open, check its head and handoff before resuming that task.
2. Follow the [branch workflow](AGENTS.md#branch-lifecycle). Refer to the task by number and title in the PR. Use the [PR template](.github/pull_request_template.md) to report the tested revision, results and skips in the PR description. For partial work, leave the box open and record the next concrete action and any blocker.
3. Once the acceptance checks pass, change `[ ]` to `[x]` in the PR that finishes the task. Advance to the next task only after the completed task reaches `main`. Keep the task in place and preserve its number. If prior work already meets a task, verify it and cite the evidence instead of repeating it.

## Product direction

Build [Enhanced Classic and Enhanced Extended](docs/editions/README.md) from [one Java tree](docs/architecture/README.md#edition-build-design). Both keep the revised interface, fixes, five gold medals, Void Terror rewards and Phantom at Ko-on for 315,590 credits. Both use the full Enhanced balance, including mining, the refinery, prices, recipes, Khador’s objective and cloaking.

Classic keeps the V3 content set. Extended adds playable content, starting with Particle Shield, its plan and its seller. New items, ships, agents, missions, systems, planets and stations belong to Extended along with their own balance and supporting assets. Changes to the balance of existing content apply to both editions. Stock remains the V3 reference. Today’s Enhanced build contains the first Extended addition. Classic is planned.

## Completed milestones

These milestones are in `main` as of `122d838`. See [gameplay changes](README.md#gameplay-changes) for current balance and rewards.

- [x] Reconstruct [Stock 1.0.4](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/commit/696aac30a6c171221c1dfc1f1acd1716dfc7f191) and [port Enhanced](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/commit/5b3abf5d3160523d0271565cb46fd8f1b4b5583d) to Java sources. Both builds use editable tables and packaged [assets](docs/sources/README.md) without the original JAR.
- [x] Complete the [first core refactor](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/compare/5b3abf5d3160523d0271565cb46fd8f1b4b5583d...c31554c8ab0eff4bb5d10463b90527aa5e405f27). Share item definitions, separate station pricing and ship exchange, centralize campaign setup and retire the bytecode patcher.
- [x] Implement the existing Enhanced changes including Phantom at Ko-on, Particle Shield and its seller, mining yields, the 30:1 refinery, recipe and cloak changes, and Hangar and Info improvements.
- [x] Split item art into named 37 × 15 PNGs. Cache individual icons in Enhanced and rebuild the Stock atlas. Document the [pixel patterns](docs/icons/README.md) and prepare [four DLC icons](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/commit/8361c262622fca3dc90edfdadcdceb062aea5065). Tasks 7–8 cover the four items themselves.
- [x] Integrate [catalog discovery and stable keys](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/7) for items, ships, systems and stations. Separate display order from identity and support additional models and routes.
- [x] Move [V3 campaign stages](docs/story/README.md), objectives, dialogue, encounters and rewards into data. Preserve scripted transitions and unlock milestones on the single campaign route.
- [x] [Stabilize integration](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/12) and add regression coverage for save recovery, catalog identity, geometry, blueprint sales, job routes and orbit markers.
- [x] Adopt [five gold medals and G2SV v3](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/14). Restore progress by key and update Keith’s portrait, wingman payments and VoidX availability.
- [x] Move legacy imports into the [desktop converter](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/13) and [limit support](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/15) to [original RMS and published formats](docs/saves/README.md#converter-support-policy).
- [x] Document the [agent handoff](AGENTS.md#start-without-chat-history), [main protection](docs/branch-protection/README.md) and [temporary branch lifecycle](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/pull/16).

## Ordered queue

### Stabilize Enhanced

Preserve V3 physics and each edition’s defined behavior and save compatibility. In tasks 2–6, give the code you touch meaningful names while its purpose is clear. Keep renames, structural changes, fixes and balance adjustments in separate commits. Keep test content out of the shipped catalogs.

Lettered tasks run in the order shown. Start with the rules needed for the Hangar refactor, then update the [English](docs/README.md) and [Russian](docs/README.ru.md) guides as each subsystem changes.

- [x] **1. Unify regression checks.** [Test.ps1](Test.ps1) builds [Stock and Enhanced](README.md#build-on-windows) and runs the [regression suite](tests/README.md#run-the-suite) on frozen inputs, current catalogs and temporary extensions. [CheckGame.js](tests/CheckGame.js) and [CheckStory.js](tests/CheckStory.js) keep reference counts separate from checks that scale.
  **Done when** a clean checkout reports passes, failures and skipped prerequisites, failures return a nonzero exit code and an extra item passes without weakening reference coverage.
- [x] **1a. Define a shared coding standard.** Extend the [code conventions](docs/architecture/README.md#code-conventions) with examples of formatting, naming, method boundaries and comments. Distinguish Java ME constraints from conventions for desktop tests and build tools.
  **Done when** a contributor can use the examples to review a Hangar change, identify rules suitable for automation and explain exceptions for legacy interfaces.
- [x] **1b. Build a [gameplay glossary and naming guide](docs/architecture/README.md#gameplay-glossary-and-naming-guide).** Map English and Russian game terms to preferred identifiers and explain legacy aliases. Start with trading, cargo, equipment, blueprints and missions.
  **Done when** examples distinguish station stock, cargo quantity, hold capacity and current load, and explain how to name prices, rates and durations without changing published keys.
- [x] **1c. List [critical gameplay invariants](docs/architecture/README.md#gameplay-invariants).** Extend [decisions to preserve](docs/architecture/README.md#decisions-to-preserve) with observable rules for cancelling trades, granting rewards once, preserving random draw order and restoring progress by key.
  **Done when** each rule links to the code that enforces it and a [regression check](tests/README.md) or an explicit test gap. Include the state to compare before and after cancelling a Hangar trade.
- [x] **1d. Capture shared Enhanced behavior before refactoring.** Use current Enhanced for the [shared balance](docs/editions/README.md#shared-balance) and separate checks for [additional content](docs/editions/README.md#where-the-editions-differ). Keep Stock as an independent V3 comparison.
  **Done when** [fixtures](tests/README.md#enhanced-baseline) cover prices, mining, recipes, Khador’s hand-in, both cloak shutdown paths, tab order, offers and medals. Record pre-split v3 save samples using synthetic data. Report which [edition checks](tests/README.md#edition-acceptance-checks) still need Classic.
- [ ] **2. Separate Hangar operations from input.** Test confirmation and cancellation through [HangarList](src/Main/HangarList.java) before moving shared operations into [HangarTransactions](src/GoF2/HangarTransactions.java), [Ship](src/GoF2/Ship.java) or [BluePrint](src/GoF2/BluePrint.java).
  Make [StatusWindow](src/Main/StatusWindow.java) and HangarList direct subclasses of [TabbedWindow_](src/Main/TabbedWindow_.java). Share tab drawing in the base class and keep trading logic in the Hangar. Test the same drawing and navigation order in both editions, including Refinery between Shop and Blueprints. The number of tabs must not determine which screen is open.
  **Done when** buying, selling, full holds, insufficient funds and partial ingredient transfers give identical credits, stock, cargo, load and production progress before and after the refactor, including reload. Verify tab switching and scrolling in both screens, including medal details and the absence of trade columns in Status.
- [ ] **2a. Map subsystem dependencies.** Extend the [architecture walkthrough](docs/architecture/README.md#follow-one-behavior-end-to-end) with the direction of calls and ownership of mutable state across screens, game rules, generated catalogs and persistence.
  **Done when** the map traces a confirmed trade and a mission reward from input to saved state and back to the UI after reload, with links to the responsible classes and tests.
- [ ] **2b. Track unresolved decompiler names.** Start a register in the architecture guide with ambiguous symbols found during task 2. Add entries as later refactors uncover them and use the register in task 6a.
  **Done when** each entry identifies the symbol, known callers, evidence for its meaning and the check needed to confirm a rename. Distinguish unresolved names from names retained for compatibility.
- [ ] **3. Make NPC offers editable.** Trace [stock agents](tables/stock/txt/agents.json), [Mashon’s settings](content.json) and [SpaceLounge](src/Main/SpaceLounge.java). Move Mashon to a reusable seller definition.
  **Done when** an empty list leaves the original offers intact, a second test seller needs only data and invalid offers cannot charge the player. Mashon keeps his appearance, dialogue and station, stays after purchase and never sells the same plan twice, including after reload.
- [ ] **3a. Check documentation links automatically.** Add a local check for relative paths, filename case and heading anchors in Markdown, including links between languages.
  **Done when** the repository passes and temporary examples with a missing file, wrong case or broken anchor fail with the source file, line and target.
- [ ] **3b. Automate code style checks.** Apply the mechanical rules from task 1a to changed code. Keep generated files and unrelated legacy formatting out of the review.
  **Done when** a documented local command accepts valid Java ME code, reports a deliberate violation with its file, line and rule, and leaves the working tree unchanged.
- [ ] **3c. Run regression tests in GitHub Actions.** Run the link and style checks and [Test.ps1](Test.ps1) on pull requests. Use full history and JDK 8 with Nashorn. Document which checks need the Java ME SDK or KEmulator and use synthetic fixtures in CI.
  **Done when** a clean PR passes, a deliberate regression fails, and the summary distinguishes executed checks from skips. Fail the job if a required check did not run. Keep personal profiles and saves out of CI.
- [ ] **3d. Resolve the two catalogs at build time.** Implement the [edition selection](docs/architecture/README.md#edition-build-design) inside the generators first. Apply Enhanced overrides to shared records in both editions. Select additional items, sellers, ships, locations and missions together with their dependencies. Remove mandatory Particle Shield references from shared code and tools.
  **Done when** isolated build tests compile 176 items and 13 plans for Classic and 177 and 14 for Extended. Check stable IDs, icons, display order, names, prices, recipes, sellers and delivery pools. Broken references fail the build. Stock and the public Enhanced build still pass.
- [ ] **3e. Verify the shared balance in both editions.** Run the task 1d cases against both catalogs. Compare common item stats, prices, recipes, mining, refining, Info, cloak timers, the Khador objective, dialogue and production credit. Exercise shared fixes, Phantom, medals and rewards.
  **Done when** both editions agree on shared rules and pass their content checks. Classic can finish the campaign, earn Engineer and unlock VoidX without any Extended addition. Extended also requires Particle Shield for Engineer.
- [ ] **3f. Isolate saves and imports.** Implement [edition storage and G2SV v4](docs/saves/README.md#edition-compatibility-plan) for both builds and the converter. Apply the same Enhanced recipe and Khador migration to original RMS saves in both editions. Preserve Extended access to compatible v3 slots.
  **Done when** both editions coexist in one test profile, every supported import retains progress, and a copied incompatible slot survives preview, recovery, load and attempted writes unchanged. Test interrupted saves and settings independently.
- [ ] **3g. Expose both builds and verify them together.** Enable the planned edition switch, identify each MIDlet and converter package, and update the English and Russian player instructions. Extend [Test.ps1](Test.ps1) and CI to report Stock, Classic and Extended separately.
  **Done when** a clean checkout produces distinct playable JARs, the default command keeps its existing path and Extended rules, and the [edition checks](tests/README.md#edition-acceptance-checks) pass. Verify both in an isolated KEmulator profile before offering Classic to players.
- [ ] **4. Audit and simplify equipment effects.** Trace [fields](docs/item-fields/README.md) through Ship, [PlayerEgo](src/GoF2/PlayerEgo.java), [Radar](src/GoF2/Radar.java) and [Info](src/Main/ListItemWindow.java). Extract shared calculations where the same rule is repeated.
  **Done when** tests capture boost rounding, beam targeting and repair ticks, displayed rates are compared with actual behavior, and discrepancies are recorded separately from behavior-preserving cleanup.
- [ ] **4a. Document units and formulas.** Use the task 4 audit to connect [item fields](docs/item-fields/README.md) to runtime calculations and Info values. Cover boost, beam lock and repair intervals alongside station pricing and refinery yields.
  **Done when** each worked example identifies the source fields, units, conversions, rounding or timing boundaries and a matching test. Record any difference between displayed and measured values.
- [ ] **5. Consolidate content availability rules.** Trace [Generator](src/GoF2/Generator.java), sellers, campaign rewards and [Achievements](src/GoF2/Achievements.java). Group shop, delivery and reward eligibility rules without changing random draw order. Check static references at build time and test acquisition in game.
  **Done when** tests flag a plan with no unlock path, an unreachable station and an unobtainable core. Both editions allow all five medals, gold sunglasses and the VoidX offer using only their active catalogs.
- [ ] **6. Prove the extension workflow.** Extend the [catalog migration](tests/CheckCatalogMigration.ps1) and [story fixtures](tests/StoryFixture.js). Add temporary equipment with an icon, a ship, a destination and a mission using existing mechanics.
  **Done when** data and compatible art suffice to acquire and use the gear, fly the ship, dock and complete the mission in Extended. Verify progress after reload and catalog reordering. Confirm that Classic and Stock exclude the additions and recheck all three builds without test content.
- [ ] **6a. Remove decompiler artifacts and clarify names before expanding content.** Use the coverage from tasks 1–6 to review [Main](src/Main) and [GoF2](src/GoF2) one subsystem at a time. Trace callers, generated code and reflective lookups before renaming fields, methods, parameters and locals. Replace placeholders such as `var1` and misleading names with terms that describe the operation, value and units.
  Remove proven dead code, redundant assignments and decompiler noise. Extract clearly named operations from long methods where responsibilities differ. Follow the [code conventions](docs/architecture/README.md#code-conventions) and preserve external names, resource paths, catalog keys and save formats.
  **Done when** each subsystem has been reviewed, remaining ambiguous names or compatibility exceptions are explained, and tests and both language guides use the new names. Run the [regression suite](tests/README.md#run-the-suite) and repeat the task 6 scenarios to verify unchanged gameplay and saved progress.

### Expand content

Tasks 7–10 target **Enhanced Extended**. Plan Valkyrie and Supernova additions in small playable groups. Use the approved scope and balance for each addition. Keep new mechanics separate from individual products. Document gameplay changes and verify that Classic stays unchanged.

- [ ] **7. Add Polytron Boost, AB-4 Octopus and Ketar Repair Bot II.** Use the [existing PNGs](assets/items) and [item catalog](docs/item-fields/README.md#adding-an-item).
  **Done when** each can be acquired, inspected, equipped, used in flight and restored from a save. Verify actual speed, targeting and repair rates.
- [ ] **8. Implement Rhoda Vortex.** Define the time extender’s affected timers, controls, duration and cooldown before implementing it.
  **Done when** activation, expiry, equipment removal and reload restore correct timing without changing ordinary flight.
- [ ] **9. Expand ships and destinations.** Select the first group with ready [world assets](docs/world/README.md).
  **Done when** its ships, models, stations, routes, map markers, jobs and collection progress work in game and survive reload.
- [ ] **10. Support separate DLC campaigns.** Start with [story routing](tools/Story.js) and [saved progress](docs/saves/README.md). Define campaign entry and completion independently of the original finale.
  **Done when** a test campaign can start, resume and finish from a completed V3 save without losing Void Terror, replaying rewards or overwriting freelance progress.

### Rebalance progression

- [ ] **11. Remove player levels and rebalance progression in both Enhanced editions.** Trace [level progression](src/GoF2/Status.java), [job payouts](src/GoF2/Generator.java), [encounter difficulty](src/GoF2/Level.java) and [saved level and XP fields](src/GoF2/SaveFields.java). Compare early, midgame and post-campaign scenarios before choosing new reward and difficulty rules.
  **Done when** neither edition awards, displays or uses player levels, shared combat and payout rules have been playtested in both editions, and existing saves retain their ship, credits, medals and mission progress. Test additional Extended encounters separately.

Keep the Java ME engine and physics intact. The current target is KEmulator on modern PCs. A standalone Windows port remains a long-term goal.

## Integration checks

Use the [test guide](tests/README.md) for commands and fixtures. The issues below describe regressions that the checks should catch.

- [#1 Save replacement](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/1) and [#2 Catalog identity](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/2) cover failure recovery and compatible identifiers. After a failed overwrite, restart the isolated emulator and load the old slot through the menu. Repeat for autosave.
- [#6 Orbit markers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/6) and [#5 Job destinations](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/5) cover displayed planet identity and reachable routes.
- [#3 Station geometry](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/3) and [#4 Blueprint offers](https://github.com/AntonTolochko/gof2-java-1.0.4-enhanced-extended/issues/4) cover invalid additions and protecting the player from an invalid transaction.

Repeat the [catalog migration test](tests/README.md#catalog-migration) when changing how the build assigns slots or how saves refer to catalog entries.

## Release review

Before a release, verify the path from a clean checkout to a playable build, test a copy of a previous-version save and list unverified scenarios. Update the roadmap when priorities or completion criteria change.
