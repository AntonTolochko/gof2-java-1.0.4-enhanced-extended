[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$BaseJar,
    [Parameter(Mandatory)][string]$OutputJar,
    [string]$Jjs = 'jjs.exe'
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem

$base = (Resolve-Path -LiteralPath $BaseJar).Path
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
if ($base -eq $output) { throw 'Choose an output path distinct from the input JAR.' }

function Invoke-JarPatch([string]$Name, [string[]]$Arguments) {
    $script = Join-Path $PSScriptRoot "patches/$Name.js"
    & $Jjs $script -- @Arguments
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

# All stages run in an isolated temporary directory. The supplied JAR is read-only.
$temp = Join-Path ([IO.Path]::GetTempPath()) ('gof2-java-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $temp | Out-Null
try {
    $hash = (Get-FileHash -LiteralPath $base).Hash
    $legacy = 'E7096ACCBAC735AE24540DEA0DE4387B2353ECB581FF95C8E8F4AA944FEA4E2B'
    $recovery = '6E977114C096AF18C0BD657BCFCE53BE1B9B4AAA79CCB8424FDC829D25310645'
    if ($hash -eq $legacy) {
        $old = Join-Path $temp 'particle.jar'
        $overlay = Join-Path $temp 'overlay'
        Invoke-JarPatch 'patch-particle' @($base, $overlay)
        Copy-Item -LiteralPath $base -Destination $old
        foreach ($file in (Get-ChildItem -LiteralPath $overlay -Recurse -File)) {
            $name = $file.FullName.Substring($overlay.Length + 1).Replace('\', '/')
            Set-JarEntry $old $name $file.FullName
        }
        $class = Join-Path $temp 'replacement.class'
        $atlas = Join-Path $temp 'items.png'
        Invoke-JarPatch 'patch-particle-info' @($old, $class)
        Set-JarEntry $old 'Main/b.class' $class
        Invoke-JarPatch 'install-approved-icon' @($old, $atlas, (Join-Path $PSScriptRoot 'assets/particle-shield.png'))
        Set-JarEntry $old 'data/interface/items.png' $atlas
        Invoke-JarPatch 'patch-hangar-sort' @($old, $class)
        Set-JarEntry $old 'Main/h.class' $class
        Invoke-JarPatch 'patch-recovery-info' @($old, $class)
        Set-JarEntry $old 'Main/b.class' $class
    }
    elseif ($hash -eq $recovery) { $old = $base }
    else { throw "Unsupported base JAR SHA-256: $hash" }

    $wide = Join-Path $temp 'wide.jar'
    $built = Join-Path $temp 'release.jar'
    Invoke-JarPatch 'widen-icons-37' @($old, $wide)
    Invoke-JarPatch 'particle-blueprint' @($wide, $built)
    Copy-Item -LiteralPath $built -Destination $output
}
finally {
    if ((Resolve-Path -LiteralPath $temp).Path -eq $temp) {
        Remove-Item -LiteralPath $temp -Recurse -Force
    }
}
