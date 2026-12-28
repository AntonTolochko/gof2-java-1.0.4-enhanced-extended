# Working on Galaxy on Fire 2 Java ME

This is the entry point for human contributors and coding agents. It assumes no chat history. If your client does not load this file automatically, open it from the root of the branch you are changing.

The project targets **Galaxy on Fire 2 Java ME 1.0.4, Mascot Capsule V3**. Enhanced is the editable game. Stock is the clean comparison build. The long-term goal is to support content inspired by the full game's expansions while retaining V3 gameplay, physics and device constraints. Follow the owner's current request. Use the [roadmap](ROADMAP.md) for priorities. Keep changes within the agreed task.

## Start with the actual checkout

1. Read the task, including its target branch and any explicit limits such as deferred tests. Reply in the user's language. The owner normally works in Russian.
2. Run the read-only checks below from the repo root. If Git metadata is absent, record the supplied snapshot and use the [ZIP build instructions](README.md#build-on-windows).
3. When online, fetch the relevant remote, inspect current branches, open issues and related changes from other devices. Local tracking refs can be stale. Compare the intended base to your checkout before editing. If offline, say what you could verify locally.
4. Preserve dirty files, untracked work and existing stashes. Inspect overlap before switching branches. Use an isolated worktree when it helps. Local uncommitted changes and stashes do not travel with a branch push. Never discard changes to obtain a clean build.
5. Identify the observable behavior, affected saves and smallest useful test. Read the relevant source and guides before proposing a new abstraction.

```powershell
git status --short --branch
git remote -v
git branch -vv
git log -8 --oneline --decorate
git diff --stat
git diff --cached --stat
```

For example, after `git fetch origin`, `git rev-list --left-right --count origin/main...HEAD` reports commits unique to main, then commits unique to HEAD. A zero on the left means a fast-forward from main is possible. Check the actual target again before integration. During development the latest catalogs may be on a branch ahead of main.

## Find the right source

| Task | Start here |
| --- | --- |
| First look, prerequisites, build switches | [README](README.md) · [Русский](README.ru.md) · [source inventory](docs/sources.md) |
| Java behavior or refactoring | [Architecture and decisions](docs/architecture.md) |
| Equipment, recipes or icons | [Build inputs](README.md#customize-the-build) · [adding an item](docs/item-fields.md#adding-an-item) · [pixel guide](docs/icons/README.md) |
| Ships, systems, stations, agents | [World](docs/world.md) · [tables](tables/README.md) |
| Story missions and dialogue | [Campaign](docs/story.md) |
| Save formats, recovery or a migration | [Saves](docs/saves.md) |
| Checks and what they actually prove | [Test guide](tests/README.md) |

## Protect the player's environment

- Use an isolated emulator profile and copies of saves. Check where the emulator actually resolves its profile and private files. A second executable can still share a profile. Never use the player's slots or settings as a test destination.
- Prefer headless checks. Before bringing a window forward, sending desktop input or interrupting a running game, ask for explicit permission through an interactive question if available and wait for an answer. A progress message is insufficient. Consent for a previous run does not cover a new takeover.
- For manual checks use KEmulator nnx64 at **640 × 320** unless requested otherwise. Inspect the active key map. Do not rely on mouse input. Preserve custom controls and other emulator settings.
- Inspect the staged file list. Keep personal paths, credentials, profiles, saves, key maps, SDKs, built JARs and test output out of source control. Optional distributable saves and bindings belong only in an explicitly requested release.

## Work in reviewable steps

- Start a focused branch from the agreed base. Use one logical change per commit. Separate mechanical cleanup, behavior-preserving refactoring, bug fixes and content changes. Keep each requested stage independently buildable and tested.
- For a refactor, capture behavior on the current Enhanced base first. Preserve observable behavior, including integer rounding, random draws, identifiers, save semantics and the order of side effects. Record unexpected existing bugs separately. For a fix, reproduce the failure and add a focused regression check.
- Prefer an existing data definition or a small named operation. Keep working V3 engine code intact unless the task calls for changing it. Follow the [Java constraints](docs/architecture.md#code-conventions).
- Run the appropriate [checks](tests/README.md) after each step. If testing is deferred, keep an explicit list of pending cases. Never report a skipped test as passed.
- Review the full diff for behavior and compatibility, then review scope, duplication, documentation and staged artifacts. Use a fresh reviewer for risky changes when available. Run `git diff --cached --check` before committing.
- Follow the requested publication scope. A branch push, merge, issue closure and release are separate actions. Avoid rewriting shared history.

## Keep the next session independent

Update the guide that owns the changed behavior. Link to it from other pages instead of copying instructions. Keep English as the default README and the Russian language link at the top. Update both languages of paired guides together. Record lasting trade-offs in [architecture](docs/architecture.md), priorities in [ROADMAP](ROADMAP.md), and live status in the relevant issue or PR when authorized. Git retains the detailed change history.

End a session with a short handoff in the response or authorized work item. Omit empty fields. If interrupted, include uncommitted paths and the last known good check.

```text
Goal and scope
Branch, base, current commit and publication state
Changed behavior or invariants preserved
Checks run, results, environment and remaining gaps
Open question or next concrete action, with relevant issue links
```
