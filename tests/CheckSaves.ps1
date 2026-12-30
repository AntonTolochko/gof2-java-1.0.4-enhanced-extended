# Run the Enhanced save checks with JDK 8 and KEmulator nnmod 2.22.1 (Windows x64).
[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$EmulatorDirectory,
    [string]$Jar = (Join-Path $PSScriptRoot '../dist/GOF2-1.0.4-enhanced.jar'),
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$LegacySave
)
$ErrorActionPreference = 'Stop'
$kem = (Resolve-Path -LiteralPath $EmulatorDirectory).Path
$game = (Resolve-Path -LiteralPath $Jar).Path
$java = (Resolve-Path -LiteralPath (Join-Path $JavaHome 'bin/java.exe')).Path
$javac = Join-Path $JavaHome 'bin/javac.exe'
$vm = '-Xverify:all', '-Djava.awt.headless=true'

$temp = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path.TrimEnd('\','/')
$scratch = Join-Path $temp ('gof2-test-' + [Guid]::NewGuid().ToString('N'))
$paths = "$scratch;$game;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
[void](New-Item -ItemType Directory -Path $scratch)
try {
    & $javac -encoding UTF-8 -cp $paths -d $scratch "$PSScriptRoot/CheckSaves.java" "$PSScriptRoot/LegacyWriter.java" `
        "$PSScriptRoot/../tools/LegacySaveV2.java" "$PSScriptRoot/../tools/LegacySaveFields.java" `
        "$PSScriptRoot/../tools/LegacySaveReader.java" "$PSScriptRoot/../tools/ImportSaves.java"
    if ($LASTEXITCODE) { throw 'Save test compilation failed.' }

    $fixture = @()
    if ($LegacySave) {
        $source = (Resolve-Path -LiteralPath $LegacySave).Path
        $before = (Get-FileHash -LiteralPath $source).Hash
        $converted = Join-Path $scratch 'converted.sav'
        & $java @vm -cp $paths GoF2.ImportSaves --file $source $converted
        if ($LASTEXITCODE -or (Get-FileHash -LiteralPath $source).Hash -ne $before) {
            throw 'Legacy conversion failed or modified its input.'
        }
        $fixture = @($converted)
    }
    & $java @vm '-Dgof2.checkLegacy=true' -cp $paths jdk.nashorn.tools.Shell "$PSScriptRoot/CheckGame.js" -- enhanced @fixture
    if ($LASTEXITCODE) { throw 'Save compatibility check failed.' }

    $profile = Join-Path $scratch 'gof2-test-files'
    [void](New-Item -ItemType Directory -Path $profile)
    Copy-Item -LiteralPath "$kem/KEmulator.jar" -Destination $profile
    Push-Location -LiteralPath $profile
    try {
        & $java @vm -cp $paths GoF2.CheckSaves
        if ($LASTEXITCODE) { throw 'Save checks failed.' }
    } finally {
        Pop-Location
    }
} finally {
    $target = [IO.Path]::GetFullPath((Resolve-Path -LiteralPath $scratch).Path)
    if ($target -eq $scratch -and (Split-Path $target -Parent) -eq $temp -and
            (Split-Path $target -Leaf) -match '^gof2-test-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $target -Force -Recurse
    }
}
