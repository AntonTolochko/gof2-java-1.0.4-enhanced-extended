#Requires -Version 7.0
# Run from a checkout with the same JAVA_HOME and GOF2_J2ME_SDK as Build.ps1.
[CmdletBinding()]
param(
    [string]$EmulatorDirectory = $env:GOF2_KEMULATOR,
    [string]$LegacySave,
    [string]$StockSource
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false # Test-Snapshot handles missing Git objects explicitly.
$reference = 'f447ef55f6d0a9693140aa0fa11f7fa0c8c9b69b'
$stockCommit = '696aac30a6c171221c1dfc1f1acd1716dfc7f191'
$temp = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path.TrimEnd('\','/')
$run = Join-Path $temp ('gof2-regression-' + [guid]::NewGuid().ToString('N'))
$results = @{ PASS = @(); FAIL = @(); SKIP = @() }
$blocked = @{}

# Record failures independently. Only the checks that need the missing output are skipped.
function Invoke-Check([string]$Name, [scriptblock]$RunCheck, [string[]]$Needs) {
    foreach ($dependency in $Needs) {
        if ($blocked[$dependency]) {
            $results.SKIP += $Name
            $blocked[$Name] = $blocked[$dependency]
            Write-Host "[SKIP] $Name - $($blocked[$Name])"
            return
        }
    }
    Write-Host ">>> $Name"
    try {
        & $RunCheck
        $results.PASS += $Name
        Write-Host "[PASS] $Name"
    } catch {
        $results.FAIL += $Name
        $blocked[$Name] = "$Name failed"
        Write-Host "[FAIL] $Name - $_"
    }
}

function Invoke-Jjs {
    & $jjs '-J-Djava.awt.headless=true' @args
    if ($LASTEXITCODE) { throw "jjs exited with $LASTEXITCODE" }
}

function Invoke-GameTest([string]$Jar, [string]$Test) {
    & $java -Xverify:all '-Djava.awt.headless=true' -cp "$Jar;$libs" jdk.nashorn.tools.Shell "tests/$Test.js" -- @args
    if ($LASTEXITCODE) { throw "$Test exited with $LASTEXITCODE" }
}

function Test-Snapshot([string]$Commit) {
    if (!(Test-Path -LiteralPath .git) -or !(Get-Command git -ErrorAction SilentlyContinue)) { return $false }
    & git cat-file -e "$Commit^{commit}" 2>$null
    return $LASTEXITCODE -eq 0
}

function Invoke-StoryTests([string]$Jar, [string]$Mode, [string]$Build) {
    foreach ($test in 'CheckStorySave','CheckStationStory','CheckStoryEncounters') {
        Invoke-Check "$Mode $test" { Invoke-GameTest $Jar $test $Mode } $Build,'KEmulator'
    }
}

function Invoke-CurrentChecks {
    $stock = "$run/stock.jar"
    $enhanced = "$run/enhanced.jar"
    Invoke-Check 'Stock build' { ./Build.ps1 -Variant Stock -StockSource $StockSource -OutputJar $stock } 'SDK','Stock source'
    Invoke-Check 'Enhanced build' { ./Build.ps1 -OutputJar $enhanced } 'SDK'
    Invoke-Check 'Stock game' { Invoke-GameTest $stock CheckGame stock @rms } 'Stock build','KEmulator'
    Invoke-Check 'Current game' { Invoke-GameTest $enhanced CheckGame current } 'Enhanced build','KEmulator'
    if ($blocked['Stock build'] -or $blocked['Enhanced build']) {
        # The same script can still validate definitions without either finished JAR.
        Invoke-Check 'Item definitions' { Invoke-Jjs tools/ItemCatalog.js tests/CheckCatalog.js }
    }
    Invoke-Check 'Item tables' { Invoke-Jjs tools/ItemCatalog.js tests/CheckCatalog.js '--' $stock $enhanced } 'Stock build','Enhanced build'
    Invoke-Check 'Item images' { Invoke-Jjs tests/CheckItemAtlas.js '--' $stock $enhanced } 'Stock build','Enhanced build'
    Invoke-Check 'World' { Invoke-Jjs tools/World.js tests/CheckWorld.js }
    Invoke-Check 'Models' { Invoke-Jjs tools/ModelAssets.js tests/CheckModelAssets.js }
    Invoke-Check 'Current story' { Invoke-Jjs tools/World.js tools/Story.js tests/CheckStory.js '--' current }
    Invoke-Check 'Current stage saves' { Invoke-GameTest $enhanced CheckStorySave current } 'Enhanced build','KEmulator'
    foreach ($test in 'CheckEnhancedBalance','CheckCloaking','CheckPreSplit',
                       'CheckHangar','CheckMedalUI','CheckItemIcons','CheckWorldModels') {
        Invoke-Check $test { Invoke-GameTest $enhanced $test } 'Enhanced build','KEmulator'
    }
    Invoke-Check 'Extra item build' {
        Copy-Item data/items "$run/items" -Recurse
        Copy-Item assets/items "$run/icons" -Recurse
        $template = 'tractor-beams/ab-3-kingfisher'
        $item = Get-Content -Raw -LiteralPath "$run/items/$template.json" | ConvertFrom-Json -AsHashtable
        $item.Remove('descriptionTextId')
        $item.Remove('enhanced')
        $item.name = 'Test tractor beam'
        $item.description = 'Temporary catalog entry'
        $item | ConvertTo-Json -Depth 10 | Out-File -LiteralPath "$run/items/tractor-beams/test-beam.json" -Encoding utf8NoBOM -NoClobber
        Copy-Item -LiteralPath "$run/icons/$template.png" -Destination "$run/icons/tractor-beams/test-beam.png"
        ./Build.ps1 -ItemDirectory "$run/items" -IconDirectory "$run/icons" -OutputJar "$run/item.jar"
    } 'SDK'
    Invoke-Check 'Extra item and reload' {
        Invoke-GameTest "$run/item.jar" CheckGame current '--item' test-beam
    } 'Extra item build','KEmulator'
    Invoke-Check 'Catalog migration' { ./tests/CheckCatalogMigration.ps1 -EmulatorDirectory $kem } 'SDK','KEmulator'
}

function Invoke-ReferenceChecks {
    $jar = "$run/reference.jar"
    Invoke-Check 'Reference build' { ./Build.ps1 -OutputJar $jar } 'SDK'
    Invoke-Check 'Reference story' { Invoke-Jjs tools/World.js tools/Story.js tests/CheckStory.js '--' reference }
    Invoke-Check 'Dialogue' { Invoke-Jjs tools/World.js tools/StoryDialogue.js tests/CheckStoryDialogue.js }
    Invoke-Check 'Reference world' { Invoke-GameTest $jar CheckWorldRuntime } 'Reference build','KEmulator'
    if ($LegacySave) {
        # With an import, CheckSaves passes the converted record instead of testing a fresh game.
        Invoke-Check 'Fresh reference game' { Invoke-GameTest $jar CheckGame enhanced } 'Reference build','KEmulator'
    }
    Invoke-Check 'Reference game and saves' {
        # CheckSaves runs the full Enhanced game check before testing storage in an isolated profile.
        ./tests/CheckSaves.ps1 -EmulatorDirectory $kem -Jar $jar -LegacySave $LegacySave
    } 'Reference build','KEmulator'
    Invoke-StoryTests $jar base 'Reference build'

    $missions = "$run/missions"
    Invoke-Check 'Four extra stages' {
        Invoke-Jjs tools/World.js tests/StoryFixture.js '--' $missions
        Invoke-Jjs tools/World.js tools/Story.js tests/CheckStory.js '--' current $missions
    }
    Invoke-Check 'Story build' { ./Build.ps1 -MissionDirectory $missions -OutputJar "$run/story.jar" } 'Four extra stages','SDK'
    Invoke-StoryTests "$run/story.jar" fixture 'Story build'
    Invoke-Check 'Orbit build' {
        Invoke-Jjs tools/World.js tests/OrbitFixture.js '--' "$run/world"
        ./Build.ps1 -WorldDirectory "$run/world" -OutputJar "$run/orbits.jar"
    } 'SDK'
    Invoke-Check 'Extra orbits' { Invoke-GameTest "$run/orbits.jar" CheckWorldModels fixture } 'Orbit build','KEmulator'
}

$java = "$env:JAVA_HOME/bin/java.exe"
$jjs = "$env:JAVA_HOME/bin/jjs.exe"
if (!$env:JAVA_HOME -or !(Test-Path -LiteralPath $jjs) -or !(Test-Path -LiteralPath $java) -or
        !(Test-Path -LiteralPath "$env:JAVA_HOME/bin/javac.exe")) {
    Write-Host '[SKIP] All checks require JAVA_HOME pointing to JDK 8 with Nashorn.'
    Write-Host 'Summary: 0 passed, 0 failed, 1 skipped'
    exit 2
}
$sdk = $env:GOF2_J2ME_SDK ? $env:GOF2_J2ME_SDK : "$HOME/Downloads/DeepOpen-main/code/build"
if (!(Test-Path -LiteralPath $sdk -PathType Container)) { $blocked.SDK = 'Set GOF2_J2ME_SDK to the Java ME SDK' }
if ($StockSource) { $StockSource = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($StockSource) }
$rms = @()
if ($LegacySave) {
    $LegacySave = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($LegacySave)
    if (Test-Path -LiteralPath $LegacySave -PathType Leaf) {
        $rms += $LegacySave
    } else {
        Invoke-Check 'Historical RMS' { throw 'Cannot find the Stock record supplied with -LegacySave' }
        $LegacySave = $null
    }
} else {
    $results.SKIP += 'Historical RMS'
    Write-Host '[SKIP] Historical RMS - supply a Stock record copy with -LegacySave for load and conversion'
}
if ($EmulatorDirectory) {
    $kem = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($EmulatorDirectory)
    $libraries = 'KEmulator.jar','micro3d_sw.jar','swt-win32-x86_64.jar'
    Invoke-Check 'KEmulator' {
        foreach ($library in $libraries) {
            if (!(Test-Path -LiteralPath "$kem/$library" -PathType Leaf)) { throw "Missing $library in -EmulatorDirectory" }
        }
    }
    $libs = ($libraries | ForEach-Object { "$kem/$_" }) -join ';'
} else {
    $blocked.KEmulator = 'Supply -EmulatorDirectory or set GOF2_KEMULATOR'
}

[void](New-Item -ItemType Directory -Path $run)
Push-Location -LiteralPath $PSScriptRoot
try {
    if (!$StockSource -and !(Test-Snapshot $stockCommit)) { $blocked['Stock source'] = 'Need full history or -StockSource' }
    Invoke-CurrentChecks

    # Freeze inputs only. Exercise the exact same working Java, tools and tests, including uncommitted edits.
    if (!(Test-Snapshot $reference)) { $blocked.History = 'Need local Git history with f447ef5 for the reference suite' }
    $frozen = "$run/reference"
    Invoke-Check 'Reference inputs' {
        & git archive --format=zip -o "$run/inputs.zip" $reference -- data assets tables content.json
        if ($LASTEXITCODE) { throw 'Cannot export reference inputs' }
        [IO.Compression.ZipFile]::ExtractToDirectory("$run/inputs.zip", $frozen)
        Copy-Item -LiteralPath src,tools,tests,Build.ps1,MANIFEST.MF -Destination $frozen -Recurse
    } 'History'
    if (!$blocked['Reference inputs']) {
        Push-Location -LiteralPath $frozen
        try { Invoke-ReferenceChecks } finally { Pop-Location }
    }
} finally {
    Pop-Location
    $target = (Resolve-Path -LiteralPath $run).Path
    if ($target -eq $run -and (Split-Path $target -Parent) -eq $temp -and
            (Split-Path $target -Leaf) -match '^gof2-regression-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $target -Recurse -Force
    }
}
Write-Host "Summary: $($results.PASS.Count) passed, $($results.FAIL.Count) failed, $($results.SKIP.Count) skipped"
if ($results.SKIP.Count) { Write-Host "Skipped: $($results.SKIP -join ', ')" }
if ($results.FAIL.Count) {
    Write-Host "Failed: $($results.FAIL -join ', ')"
    exit 1
}
exit 0
