# Offline migration for KEmulator nnx64 on Windows. Close the game first.
[CmdletBinding(DefaultParameterSetName='Profile')]
param(
    [Parameter(Mandatory)][string]$EmulatorDirectory,
    [Parameter(ParameterSetName='Profile')][string]$ProfileDirectory = $EmulatorDirectory,
    [Parameter(ParameterSetName='Profile')][string]$RmsDirectory = (Join-Path $ProfileDirectory 'rms'),
    [Parameter(Mandatory, ParameterSetName='File')][string]$InputFile,
    [Parameter(Mandatory, ParameterSetName='File')][string]$OutputFile,
    [string]$Jar = (Join-Path $PSScriptRoot '../dist/GOF2-1.0.4-enhanced.jar'),
    [string]$JavaHome = $env:JAVA_HOME
)
$ErrorActionPreference = 'Stop'
$kem = (Resolve-Path -LiteralPath $EmulatorDirectory).Path
$game = (Resolve-Path -LiteralPath $Jar).Path
if ($PSCmdlet.ParameterSetName -eq 'File') {
    $source = (Resolve-Path -LiteralPath $InputFile).Path
    $destination = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputFile)
    $arguments = @('--file', $source, $destination)
} else {
    $profile = (Resolve-Path -LiteralPath $ProfileDirectory).Path
    $rms = (Resolve-Path -LiteralPath $RmsDirectory).Path
    $arguments = @($profile, $rms)
}
$temp = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path.TrimEnd('\','/')
$classes = Join-Path $temp ('gof2-import-' + [Guid]::NewGuid().ToString('N'))
$cp = "$classes;$game;$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
[void](New-Item -ItemType Directory -Path $classes)
try {
    & "$JavaHome/bin/javac.exe" -encoding UTF-8 -cp $cp -d $classes `
        "$PSScriptRoot/LegacySaveFields.java" "$PSScriptRoot/LegacySaveReader.java" "$PSScriptRoot/ImportSaves.java"
    if ($LASTEXITCODE) { throw 'Importer compilation failed.' }
    & "$JavaHome/bin/java.exe" '-Djava.awt.headless=true' -cp $cp GoF2.ImportSaves @arguments
    if ($LASTEXITCODE) { throw 'Some records could not be imported. See the messages above.' }
} finally {
    $target = [IO.Path]::GetFullPath((Resolve-Path -LiteralPath $classes).Path)
    if ($target -eq $classes -and (Split-Path $target -Parent) -eq $temp -and
            (Split-Path $target -Leaf) -match '^gof2-import-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $target -Force -Recurse
    }
}
