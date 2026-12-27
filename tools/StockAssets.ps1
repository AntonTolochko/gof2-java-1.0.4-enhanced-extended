[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateSet('Export', 'Verify', 'Repack', 'Create')][string]$Mode,
    [string]$BaseJar,
    [string]$AssetDirectory = (Join-Path $PSScriptRoot '../assets/stock'),
    [string]$ItemCatalog,
    [string]$IconDirectory = (Join-Path $PSScriptRoot '../assets/items'),
    [string]$EnhancedContent,
    [string]$OutputJar
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$root = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($AssetDirectory)
. (Join-Path $PSScriptRoot 'ItemAtlas.ps1')
$atlasName = 'data/interface/items.png'
$pngSignature = '89-50-4E-47-0D-0A-1A-0A'

function Test-Png([byte[]]$Bytes) {
    return $Bytes.Length -ge 8 -and [BitConverter]::ToString($Bytes, 0, 8) -eq $pngSignature
}

function Swap-ImageEdges([byte[]]$Bytes) {
    $size = $Bytes.Length
    $edge = switch ($size) {
        { $_ -lt 100 } { 10 + $size % 10; break }
        { $_ -lt 200 } { 50 + $size % 20; break }
        { $_ -lt 300 } { 80 + $size % 20; break }
        default { 100 + $size % 50 }
    }
    for ($i = 0; $i -lt $edge; $i++) {
        $opposite = $size - 1 - $i
        $value = $Bytes[$i]
        $Bytes[$i] = $Bytes[$opposite]
        $Bytes[$opposite] = $value
    }
}

function New-StockArchive([string]$Directory, [string]$Destination) {
    # These are read directly by MIDP. The game unpacks the other interface PNGs.
    $plain = @('data/interface/font_g.png', 'data/interface/font_r.png',
               'data/interface/font_void.png', 'data/interface/font_w.png', 'data/interface/icon.png')
    $prefix = (Get-Item -LiteralPath $Directory).FullName.TrimEnd('/','\') + [IO.Path]::DirectorySeparatorChar
    [string[]]$names = foreach ($file in Get-ChildItem -LiteralPath (Join-Path $prefix 'data') -Recurse -File) {
        $name = $file.FullName.Substring($prefix.Length).Replace('\', '/')
        if ($name -cmatch '^data/(interface/.+\.png|sound/.+\.(mid|wav)|textures/.+\.bmp|v3d/.+\.(mbac|mtra))$') {
            if ($file.FullName -eq $Destination) { throw 'Output JAR would overwrite a source asset.' }
            $name
        }
    }
    if ($names -ccontains $atlasName) { throw "Remove the old $atlasName from the stock directory. Build uses individual icons." }
    $shared = (Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'catalog.json') | ConvertFrom-Json).sharedAssets
    if ($names.Count -ne $shared) { throw "Expected $shared shared assets, found $($names.Count) under $Directory." }
    if (!$EnhancedContent) { $names += $atlasName }
    foreach ($name in $plain) {
        if ($names -cnotcontains $name) { throw "Missing plain PNG: $name" }
    }
    [Array]::Sort($names, [StringComparer]::Ordinal)
    $timestamp = [DateTimeOffset]::new(2000, 1, 1, 0, 0, 0, [TimeSpan]::Zero)
    $packed = 0
    $buffer = [IO.MemoryStream]::new()
    try {
        $archive = [IO.Compression.ZipArchive]::new($buffer, [IO.Compression.ZipArchiveMode]::Create, $true)
        try {
            foreach ($name in $names) {
                if ($name -ceq $atlasName) {
                    $bytes = New-ItemAtlasPng $ItemCatalog $IconDirectory
                } else {
                    $bytes = [IO.File]::ReadAllBytes((Join-Path $prefix $name))
                }
                if ($name.EndsWith('.png', [StringComparison]::Ordinal)) {
                    if (!(Test-Png $bytes)) { throw "Expected an unpacked PNG: $name" }
                    if ($plain -cnotcontains $name) {
                        Swap-ImageEdges $bytes
                        $packed++
                    }
                }
                $entry = $archive.CreateEntry($name)
                $entry.LastWriteTime = $timestamp
                $stream = $entry.Open()
                try { $stream.Write($bytes, 0, $bytes.Length) }
                finally { $stream.Dispose() }
            }
        }
        finally { $archive.Dispose() }
        [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($Destination))
        [IO.File]::WriteAllBytes($Destination, $buffer.ToArray())
    }
    finally { $buffer.Dispose() }
    Write-Host "Create: $($names.Count) stock assets ($packed packed PNGs)."
}

if ($Mode -eq 'Create') {
    if ($BaseJar -or !$OutputJar) { throw 'Create requires -OutputJar and no -BaseJar.' }
    $output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
    New-StockArchive $root $output
    return
}
if (!$BaseJar) { throw "$Mode requires -BaseJar." }
$base = (Resolve-Path -LiteralPath $BaseJar).Path
$changes = [ordered]@{}
$count = 0
$encodedPngs = 0
$archive = [IO.Compression.ZipFile]::OpenRead($base)
try {
    foreach ($entry in $archive.Entries) {
        $name = $entry.FullName
        if (!$entry.Name -or $name -cnotmatch '^data/(interface|sound|textures|v3d)/[\w./-]+$') { continue }
        if ($name.Split('/') -contains '..') { throw "Invalid asset path: $name" }
        $file = Join-Path $root $name
        $stream = $entry.Open()
        $buffer = [IO.MemoryStream]::new()
        try {
            $stream.CopyTo($buffer)
            $original = $buffer.ToArray()
        }
        finally {
            $stream.Dispose()
            $buffer.Dispose()
        }

        $isPng = $name.EndsWith('.png', [StringComparison]::Ordinal)
        $encoded = $isPng -and !(Test-Png $original)
        if ($encoded) { $encodedPngs++ }
        $count++
        if ($Mode -eq 'Export') {
            if ($encoded) { Swap-ImageEdges $original }
            if ($isPng -and !(Test-Png $original)) { throw "Invalid stock PNG: $name" }
            [void][IO.Directory]::CreateDirectory((Split-Path -Parent $file))
            [IO.File]::WriteAllBytes($file, $original)
            continue
        }

        if ($name -ceq $atlasName -and !(Test-Path -LiteralPath $file)) {
            $bytes = New-ItemAtlasPng $ItemCatalog $IconDirectory
            $decoded = $original.Clone()
            if ($encoded) { Swap-ImageEdges $decoded }
            if (Test-SameAtlasPixels $decoded $bytes) { continue }
        } else {
            $bytes = [IO.File]::ReadAllBytes($file)
        }
        if ($isPng -and !(Test-Png $bytes)) { throw "Expected an unpacked PNG: $file" }
        if ($encoded) { Swap-ImageEdges $bytes }
        if (![Collections.StructuralComparisons]::StructuralEqualityComparer.Equals($original, $bytes)) {
            if ($Mode -eq 'Verify') { throw "Asset round-trip differs: $name" }
            $changes[$name] = $bytes
        }
    }
}
finally { $archive.Dispose() }

if ($count -eq 0) { throw 'No Mascot V3 assets found.' }
Write-Host ("${Mode}: $count stock assets ($encodedPngs packed PNGs).")
if ($Mode -eq 'Repack') {
    if (!$OutputJar) { throw 'Repack requires -OutputJar.' }
    $output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
    if ($base -eq $output) { throw 'Choose an output path distinct from the input JAR.' }
    Copy-Item -LiteralPath $base -Destination $output
    if ($changes.Count -gt 0) {
        $archive = [IO.Compression.ZipFile]::Open($output, [IO.Compression.ZipArchiveMode]::Update)
        try {
            foreach ($name in $changes.Keys) {
                $entry = $archive.GetEntry($name)
                $timestamp = $entry.LastWriteTime
                $entry.Delete()
                $entry = $archive.CreateEntry($name)
                $entry.LastWriteTime = $timestamp
                $stream = $entry.Open()
                try { $stream.Write($changes[$name], 0, $changes[$name].Length) }
                finally { $stream.Dispose() }
            }
        }
        finally { $archive.Dispose() }
    }
    Write-Host "Stock asset replacements: $($changes.Count)."
    $changes.Keys | Write-Output
}
