# Enhanced campaign

[Русский](README.ru.md) · [README](../../README.md) · [Saves](../saves/README.md) · [All guides](../README.md)

## Insert a mission

These steps apply to today's Enhanced build. In the [edition design](../architecture/README.md#edition-build-design), the extra stage and the change to the preceding stage’s `next` link belong together in Extended. Classic keeps the original route.

1. Add `kappa-delivery` to [data/missions/ids.json](../../data/missions/ids.json). This array lists extra stages only. Use lowercase letters, digits and hyphens, starting with a letter.
2. In [report-to-alioth.json](../../data/missions/campaign/report-to-alioth.json), change `next` to `kappa-delivery`. Put the former destination in the new file.
3. Create `data/missions/campaign/kappa-delivery.json` with the following content and run `./Build.ps1`. Test from a save before the transition. A save already past the insertion keeps its current stage.

```json
{
  "type": "deliver-goods",
  "target": "kappa",
  "objective": { "item": "void-crystals", "quantity": 5 },
  "description": "Deliver 5 t of Void Crystals to #.",
  "success": [{ "speaker": "keith", "text": "Cargo delivered." }],
  "reward": { "credits": 2500 },
  "next": "return-to-thynome"
}
```

[Story.js](../../tools/Story.js) compiles the JSON to temporary Java arrays and methods in `StoryData`. The shipped campaign contains the 46 original stages. Stock uses its own Java sources. To try a separate copy of the mission directory, pass `-MissionDirectory` and a separate `-OutputJar`.

## Objective fields

All added stages need a description and a station key in `target`, except that `complete-jobs` omits the station. A description accepts an existing [text ID](../architecture/README.md#catalog-keys-and-text-ids) (1–1197) or up to 1024 ASCII characters. The mission list replaces `#` with the station name. Set `visible` to false to hide the map marker. Verify that the player can reach the station and obtain the cargo or equipment at that point in the campaign. The build checks keys, while actual access depends on gates, the story and the ship.

| `type` | Completion rule |
| --- | --- |
| `dock` | Dock at the target. |
| `deliver-goods` | Dock with `objective.item` and `objective.quantity` in cargo. The hand-in consumes that quantity. |
| `complete-jobs` | Finish `objective.quantity` additional jobs. Hidden by default. Insert after the bar opens. |
| `equip-item` / `equip-subtype` | Install the exact item key or any matching `objective.subtype` from [item-fields.json](../../tools/item-fields.json). Subtype checks run at stations. |
| `equip-weapon-and-armor` | Install a primary weapon and armor. |
| `fill-cargo` | Carry at least `objective.quantity` tons. |
| `wait-in-orbit` | Spend over ten seconds in the target orbit. |
| `dock-or-leave` | Dock or spend over ten seconds in another orbit. |
| `combat` | Destroy all enemies in the encounter. Escorts do not count as targets. |

## Dialogue, combat and rewards

- `briefing` and `success` are ordered arrays of pages. Choose a speaker from [StoryDialogue.js](../../tools/StoryDialogue.js) and use a text ID or a printable ASCII line of 1–1024 characters. A briefing plays when V3 activates a visible orbital mission. Use `description` for station deliveries and job counters. Ordinary missions receive an Info success page if omitted.
- Copy [defend-alioth](../../data/missions/campaign/defend-alioth.json) for a battle with escorts or [return-to-sahi](../../data/missions/campaign/return-to-sahi.json) for an ambush. Each group needs `ship`, `race`, `relation` (`enemy` or `ally`) and positive `count`. Optional `hp` overrides hull strength. Enemies use `approach` by default or `ambush`. The engine places allies near the player.
- `radio` uses speaker keys and numeric text IDs. A `delay` is measured in milliseconds from level start. Without a delay the first message starts immediately and each later one follows its predecessor. [StoryEncounters.js](../../tools/StoryEncounters.js) lists races and validates groups and radio.
- `reward.credits` pays on completion. The terminal bonus pays once on entering `complete`. `reward.blueprint` takes the product key of a real recipe. Unlocking an owned plan leaves its progress intact. In both editions [Khador](../../data/missions/campaign/collect-void-essence.json) takes 5 Void Essence and applies them to Khador Drive production exactly once.

## Compatibility and limits

[legacy-slots.json](../../tools/legacy-slots.json) fixes the original V3 stage keys at slots 0–45. The compiler reads extra stages explicitly from [data/missions/ids.json](../../data/missions/ids.json). Their array order assigns slots 46–126. V3 reserves 127. The `next` links determine play order.

[G2SV v3](../saves/README.md) saves the stage key and snapshots of both the campaign and freelance missions. Preserve published keys and the meaning of active objectives. The current build supplies dialogue, blueprint rewards and the next transition.

The single route must visit every stage once in V3 milestone order and end at `complete` with `next: null`. Extra stages inherit the previous milestone for unlocks and difficulty. The compiler rejects breaks in linked camera and wormhole sequences. Keep tutorial and finale sequences together. Special missions such as the Bakka contest, scripted fleets, camera moves, wormholes and the mothership still use [Campaign](../../src/GoF2/Campaign.java), [Level](../../src/GoF2/Level.java), [LevelScript](../../src/GoF2/LevelScript.java) and [MGame](../../src/Main/MGame.java). New objective mechanics require Java.

## Checks

The [regression suite](../../tests/README.md#run-the-suite) checks the current route and saved stage keys separately from the fixed V3 cases. For a focused check of an expanded campaign, pass `-- current` to `CheckStory.js` and `CheckStorySave.js`. The latter needs an Enhanced JAR built with the same mission directory.

To reproduce the reference checks manually, start with the unextended campaign. Build the default Enhanced JAR with the [README setup](../../README.md) and set `$kem` to the KEmulator nnx64 directory. The baseline checks cover the 46 stage saves, station hand-ins, 307 dialogue pages, two battles and their random draws. The second JAR adds four temporary stages with a delivery, job counter, rewards and combat. These manual commands leave the temporary directory available for inspection.

```powershell
$jjs = "$env:JAVA_HOME/bin/jjs.exe"
& $jjs tools/World.js tools/Story.js tests/CheckStory.js
if ($LASTEXITCODE) { throw 'Campaign' }
& $jjs tools/World.js tools/StoryDialogue.js tests/CheckStoryDialogue.js
if ($LASTEXITCODE) { throw 'Dialogue' }
function Test-StoryJar($jar, $mode) {
    $cp = "$jar;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
    foreach ($test in 'CheckStorySave','CheckStationStory','CheckStoryEncounters') {
        & "$env:JAVA_HOME/bin/java.exe" -Xverify:all '-Djava.awt.headless=true' -cp $cp jdk.nashorn.tools.Shell "tests/$test.js" -- $mode
        if ($LASTEXITCODE) { throw $test }
    }
}
Test-StoryJar 'dist/GOF2-1.0.4-enhanced.jar' 'base'
$fixture = Join-Path $env:TEMP ('story-' + [guid]::NewGuid())
& $jjs tools/World.js tests/StoryFixture.js -- $fixture
if ($LASTEXITCODE) { throw 'Fixture' }
$jar = Join-Path $fixture 'test.jar'
./Build.ps1 -MissionDirectory $fixture -OutputJar $jar
Test-StoryJar $jar 'fixture'
```
