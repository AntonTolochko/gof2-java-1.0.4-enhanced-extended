[CmdletBinding()]
param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$SdkDirectory = $env:GOF2_J2ME_SDK,
    [string]$OutputJar = (Join-Path $PSScriptRoot 'dist/GOF2-1.0.4-stock.jar'),
    [string]$TableDirectory = (Join-Path $PSScriptRoot 'tables/stock'),
    [string]$AssetDirectory = (Join-Path $PSScriptRoot 'assets/stock')
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

if (!$JavaHome) {
    $cmd = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($cmd) { $JavaHome = Split-Path -Parent (Split-Path -Parent $cmd.Source) }
}
if (!$JavaHome) { throw 'Set -JavaHome to a full JDK 8 installation.' }
if (!$SdkDirectory) { $SdkDirectory = Join-Path $HOME 'Downloads/DeepOpen-main/code/build' }
$javac = (Resolve-Path -LiteralPath (Join-Path $JavaHome 'bin/javac.exe')).Path
$jjs = (Resolve-Path -LiteralPath (Join-Path $JavaHome 'bin/jjs.exe')).Path
$sdk = (Resolve-Path -LiteralPath $SdkDirectory).Path
$preverify = (Resolve-Path -LiteralPath (Join-Path $sdk 'tools/preverify.exe')).Path
$tables = (Resolve-Path -LiteralPath $TableDirectory).Path
$assets = (Resolve-Path -LiteralPath $AssetDirectory).Path
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
if ([IO.Path]::GetExtension($output) -ine '.jar') { throw 'The output must be a .jar file.' }

# Only API stubs are on the boot class path. No game classes are on either path.
$api = 'cldc11.jar', 'midp21.jar', 'jsr135.jar', 'mascotv3.jar', 'nokiaui.jar'
$libs = foreach ($name in $api) { (Resolve-Path -LiteralPath (Join-Path $sdk "libs/$name")).Path }
$boot = $libs -join ';'
$work = Join-Path ([IO.Path]::GetTempPath()) ('gof2-src-' + [Guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($work)
$classes = Join-Path $work 'classes'
$verified = Join-Path $work 'verified'
$empty = Join-Path $work 'empty'
$files = Join-Path $work 'sources.txt'
$assetJar = Join-Path $work 'assets.jar'
$dataJar = Join-Path $work 'data.jar'
$binary = Join-Path $work 'game.jar'

function Write-GameEntry([IO.Compression.ZipArchive]$Archive, [string]$Name, [byte[]]$Bytes) {
    $entry = $Archive.CreateEntry($Name)
    $entry.LastWriteTime = [DateTimeOffset]::new(2000,1,1,0,0,0,[TimeSpan]::Zero)
    $stream = $entry.Open()
    try { $stream.Write($Bytes, 0, $Bytes.Length) }
    finally { $stream.Dispose() }
}

function New-GameJar([string]$Data, [string]$ClassRoot, [string]$Destination) {
    $manifest = [IO.File]::ReadAllText((Join-Path $PSScriptRoot 'MANIFEST.MF'))
    $manifest = ($manifest.TrimEnd() -replace '\r?\n', "`r`n") + "`r`n`r`n"
    $archive = [IO.Compression.ZipFile]::Open($Destination, [IO.Compression.ZipArchiveMode]::Create)
    try {
        Write-GameEntry $archive 'META-INF/MANIFEST.MF' ([Text.Encoding]::UTF8.GetBytes($manifest))
        $prefix = $ClassRoot.Length + 1
        [string[]]$names = @(Get-ChildItem -LiteralPath $ClassRoot -Recurse -File -Filter '*.class' | ForEach-Object {
            $_.FullName.Substring($prefix).Replace('\','/')
        })
        [Array]::Sort($names, [StringComparer]::Ordinal)
        if ($names -cnotcontains 'Main/GOF2MIDlet.class') { throw 'Missing MIDlet entry point.' }
        foreach ($name in $names) {
            Write-GameEntry $archive $name ([IO.File]::ReadAllBytes((Join-Path $ClassRoot $name)))
        }
        $resources = [IO.Compression.ZipFile]::OpenRead($Data)
        try {
            if ($resources.Entries.Count -ne 634) { throw 'Incomplete resource archive.' }
            foreach ($entry in $resources.Entries) {
                if (!$entry.FullName.StartsWith('data/')) { throw "Unexpected resource: $($entry.FullName)" }
                $inputStream = $entry.Open()
                $buffer = [IO.MemoryStream]::new()
                try {
                    $inputStream.CopyTo($buffer)
                    Write-GameEntry $archive $entry.FullName $buffer.ToArray()
                } finally {
                    $buffer.Dispose()
                    $inputStream.Dispose()
                }
            }
        } finally { $resources.Dispose() }
        Write-Host "Packed $($names.Count) verified classes and 634 resources."
    } finally { $archive.Dispose() }
}

try {
    foreach ($path in $classes, $verified, $empty) { [void][IO.Directory]::CreateDirectory($path) }
    $source = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot 'src')).Path
    [string[]]$sources = @(Get-ChildItem -LiteralPath $source -Recurse -Filter '*.java' -File | ForEach-Object {
        $_.FullName.Substring($source.Length + 1).Replace('\','/')
    })
    [Array]::Sort($sources, [StringComparer]::Ordinal)
    [IO.File]::WriteAllLines($files, $sources, [Text.Encoding]::ASCII)
    Push-Location -LiteralPath $source
    try {
        & $javac -proc:none -source 1.3 -target 1.1 -g:none -encoding UTF-8 -Xlint:-options -bootclasspath $boot -classpath $empty -d $classes "@$files"
        if ($LASTEXITCODE) { throw 'Java ME compilation failed.' }
    } finally { Pop-Location }

    # Use relative paths for the legacy preverifier, including on non-ASCII Windows profiles.
    foreach ($lib in $libs) { Copy-Item -LiteralPath $lib -Destination $work }
    Push-Location -LiteralPath $work
    try {
        & $preverify -classpath (($api -join ';') + ';classes') -nofinalize -nonative -d verified classes
        if ($LASTEXITCODE) { throw 'CLDC 1.1 preverification failed.' }
    } finally { Pop-Location }
    $rawCount = @(Get-ChildItem -LiteralPath $classes -Recurse -File -Filter '*.class').Count
    $finalCount = @(Get-ChildItem -LiteralPath $verified -Recurse -File -Filter '*.class').Count
    if ($rawCount -ne $finalCount) { throw "Preverification lost classes ($rawCount vs $finalCount)." }

    & (Join-Path $PSScriptRoot 'tools/StockAssets.ps1') -Mode Create -AssetDirectory $assets -OutputJar $assetJar
    & $jjs '-J-Duser.timezone=UTC' (Join-Path $PSScriptRoot 'tools/tables.js') -- create $assetJar $tables $dataJar
    if ($LASTEXITCODE) { throw 'Table encoding failed.' }
    New-GameJar $dataJar $verified $binary
    [void][IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($output))
    Copy-Item -LiteralPath $binary -Destination $output
    Write-Host "Built $output"
    Write-Host "SHA-256 $((Get-FileHash -LiteralPath $output).Hash)"
} finally {
    if ((Split-Path -Leaf $work) -match '^gof2-src-[0-9a-f]{32}$' -and [IO.Directory]::Exists($work)) {
        Remove-Item -LiteralPath $work -Recurse -Force
    }
}
