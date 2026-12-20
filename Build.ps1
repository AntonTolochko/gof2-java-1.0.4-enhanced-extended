[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$BaseJar,
    [Parameter(Mandatory)][string]$OutputJar,
    [string]$Jjs = 'jjs.exe',
    [string]$ContentFile = (Join-Path $PSScriptRoot 'content.json'),
    [string]$TableDirectory = (Join-Path $PSScriptRoot 'tables/stock'),
    [string]$AssetDirectory = (Join-Path $PSScriptRoot 'assets/stock')
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$base = (Resolve-Path -LiteralPath $BaseJar).Path
$content = (Resolve-Path -LiteralPath $ContentFile).Path
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
if ($base -eq $output) { throw 'Choose an output path distinct from the input JAR.' }
$expected = 'CA819F67A135A321CDC60B35D4F0474B3DBCD28AB5C0329327FE0D008563E4C4'
$hash = (Get-FileHash -LiteralPath $base).Hash
if ($hash -ne $expected) { throw "Expected the original Mascot V3 1.0.4 JAR ($expected). Got $hash." }

function Invoke-JarPatch([string]$Name, [string[]]$Arguments) {
    $helpers = Join-Path $PSScriptRoot 'patches/content.js'
    $script = Join-Path $PSScriptRoot "patches/$Name.js"
    & $Jjs '-J-Duser.timezone=UTC' $helpers $script -- @Arguments
    if ($LASTEXITCODE -ne 0) { throw "Patch failed: $Name" }
}

function Set-JarEntry([string]$Jar, [string]$Name, [string]$File) {
    $archive = [IO.Compression.ZipFile]::Open($Jar, [IO.Compression.ZipArchiveMode]::Update)
    try {
        $entry = $archive.GetEntry($Name)
        if ($entry) { $entry.Delete() }
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive, $File, $Name)
    }
    finally { $archive.Dispose() }
}

if (!(Test-Path -LiteralPath $TableDirectory -PathType Container)) { throw 'Stock table directory not found.' }
$tables = (Resolve-Path -LiteralPath $TableDirectory).Path
$temp = (New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ('gof2-java-' + [Guid]::NewGuid().ToString('N')))).FullName
try {
    $foundation = Join-Path $temp 'foundation.jar'
    $withAssets = Join-Path $temp 'assets.jar'
    $replacedAssets = & (Join-Path $PSScriptRoot 'tools/StockAssets.ps1') -Mode Repack -BaseJar $base -AssetDirectory $AssetDirectory -OutputJar $withAssets
    $class = Join-Path $temp 'replacement.class'
    $tableTool = Join-Path $PSScriptRoot 'tools/tables.js'
    & $Jjs '-J-Duser.timezone=UTC' $tableTool -- repack $withAssets $tables $foundation
    if ($LASTEXITCODE -ne 0) { throw 'Stock table repack failed.' }
    Invoke-JarPatch 'validate-content' @($foundation, $content)

    Invoke-JarPatch 'patch-ship-stock' @($foundation, $class, $content)
    Set-JarEntry $foundation 'be.class' $class

    Invoke-JarPatch 'remove-phantom-discount' @($foundation, $class)
    Set-JarEntry $foundation 'ch.class' $class

    if ($replacedAssets -cnotcontains 'data/interface/fog.png') {
        $fog = Join-Path $temp 'fog.bin'
        Invoke-JarPatch 'pack-fog' @((Join-Path $PSScriptRoot 'assets/fog-512.png'), $fog)
        Set-JarEntry $foundation 'data/interface/fog.png' $fog
    }

    $overlay = Join-Path $temp 'overlay'
    Invoke-JarPatch 'patch-particle' @($foundation, $overlay, $content)
    foreach ($file in (Get-ChildItem -LiteralPath $overlay -Recurse -File | Sort-Object FullName)) {
        $name = $file.FullName.Substring($overlay.Length + 1).Replace('\', '/')
        Set-JarEntry $foundation $name $file.FullName
    }

    Invoke-JarPatch 'patch-particle-info' @($foundation, $class, $content)
    Set-JarEntry $foundation 'Main/b.class' $class

    $atlas = Join-Path $temp 'items.png'
    Invoke-JarPatch 'install-approved-icon' @($foundation, $atlas, (Join-Path $PSScriptRoot 'assets/particle-shield.png'))
    Set-JarEntry $foundation 'data/interface/items.png' $atlas

    Invoke-JarPatch 'patch-hangar-sort' @($foundation, $class)
    Set-JarEntry $foundation 'Main/h.class' $class

    Invoke-JarPatch 'patch-recovery-info' @($foundation, $class)
    Set-JarEntry $foundation 'Main/b.class' $class

    $wide = Join-Path $temp 'wide.jar'
    $blueprints = Join-Path $temp 'blueprints.jar'
    $built = Join-Path $temp 'release.jar'
    Invoke-JarPatch 'widen-icons' @($foundation, $wide, $content)
    Invoke-JarPatch 'particle-blueprint' @($wide, $blueprints, $content)
    Invoke-JarPatch 'trim-medals' @($blueprints, $built)

    $parent = Split-Path -Parent $output
    if (!(Test-Path -LiteralPath $parent -PathType Container)) { New-Item -ItemType Directory -Path $parent | Out-Null }
    Copy-Item -LiteralPath $built -Destination $output
}
finally {
    if ((Resolve-Path -LiteralPath $temp).Path -eq $temp) {
        Remove-Item -LiteralPath $temp -Recurse -Force
    }
}

