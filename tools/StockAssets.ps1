[CmdletBinding()]
param(
    [Parameter(Mandatory)][ValidateSet('Export', 'Verify', 'Repack')][string]$Mode,
    [Parameter(Mandatory)][string]$BaseJar,
    [string]$AssetDirectory = (Join-Path $PSScriptRoot '../assets/stock'),
    [string]$OutputJar
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$base = (Resolve-Path -LiteralPath $BaseJar).Path
$root = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($AssetDirectory)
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

        $bytes = [IO.File]::ReadAllBytes($file)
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
