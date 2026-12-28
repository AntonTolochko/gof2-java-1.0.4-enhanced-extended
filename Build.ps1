[CmdletBinding()]
param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string]$SdkDirectory = $env:GOF2_J2ME_SDK,
    [ValidateSet('Stock','Enhanced')][string]$Variant = 'Enhanced',
    [ValidateSet('Auto','Rms')][string]$SaveStorage = 'Auto',
    [string]$OutputJar,
    [string]$ContentFile = (Join-Path $PSScriptRoot 'content.json'),
    [string]$StockSource,
    [string]$ItemDirectory = (Join-Path $PSScriptRoot 'data/items'),
    [string]$IconDirectory = (Join-Path $PSScriptRoot 'assets/items'),
    [string]$ModelDirectory = (Join-Path $PSScriptRoot 'assets/models'),
    [string]$ShipIconDirectory = (Join-Path $PSScriptRoot 'assets/ships'),
    [string]$WorldDirectory = (Join-Path $PSScriptRoot 'data/world'),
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
# DeepOpen's Windows launcher delegates to the second executable in this folder.
if (!(Test-Path -LiteralPath (Join-Path $sdk 'tools/preverify2.exe') -PathType Leaf)) {
    throw 'Missing tools/preverify2.exe. Keep both Windows preverifier files together.'
}
$tables = (Resolve-Path -LiteralPath $TableDirectory).Path
$assets = (Resolve-Path -LiteralPath $AssetDirectory).Path
if (!$OutputJar) { $OutputJar = Join-Path $PSScriptRoot ("dist/GOF2-1.0.4-" + $Variant.ToLowerInvariant() + ".jar") }
$output = $ExecutionContext.SessionState.Path.GetUnresolvedProviderPathFromPSPath($OutputJar)
if ([IO.Path]::GetExtension($output) -ine '.jar') { throw 'The output must be a .jar file.' }

# Only API stubs are on the boot class path. No game classes are on either path.
$api = 'cldc11.jar', 'midp21.jar', 'jsr135.jar', 'mascotv3.jar', 'nokiaui.jar'
$fileSaves = $Variant -eq 'Enhanced' -and $SaveStorage -eq 'Auto' -and
    (Test-Path -LiteralPath (Join-Path $sdk 'libs/jsr75_file.jar') -PathType Leaf)
if ($fileSaves) { $api += 'jsr75_file.jar' }
elseif ($Variant -eq 'Enhanced' -and $SaveStorage -eq 'Auto') {
    Write-Warning 'Missing libs/jsr75_file.jar. Building Enhanced with RMS storage only.'
}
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
    if ($fileSaves) {
        $manifest = $manifest.TrimEnd() + "`r`nMIDlet-Permissions-Opt: javax.microedition.io.Connector.file.read," +
            "`r`n javax.microedition.io.Connector.file.write"
    }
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
            $resourceCount = $resources.Entries.Count
            $counts = Get-Content -Raw -LiteralPath (Join-Path $PSScriptRoot 'tools/catalog.json') | ConvertFrom-Json
            $iconFiles = if ($Variant -eq 'Stock') { 1 } else { (Get-Content -Raw -LiteralPath $catalog | ConvertFrom-Json).Count }
            $expected = $counts.sharedAssets + $counts.tables + $iconFiles
            if ($Variant -eq 'Enhanced') {
                $ids = Get-Content -Raw -LiteralPath (Join-Path $WorldDirectory 'ids.json') | ConvertFrom-Json
                $expected += $counts.ships + $ids.ships.Count - 1
                foreach ($kind in 'ships','stations') {
                    $dir = Join-Path $ModelDirectory $kind
                    if (Test-Path -LiteralPath $dir) {
                        $expected += @(Get-ChildItem -LiteralPath $dir -File | Where-Object Extension -In '.mbac','.mtra','.bmp').Count
                    }
                }
            }
            if ($resourceCount -ne $expected) { throw 'Incomplete resource archive.' }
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
        Write-Host "Packed $($names.Count) verified classes and $resourceCount resources."
    } finally { $archive.Dispose() }
}

try {
    foreach ($path in $classes, $verified, $empty) { [void][IO.Directory]::CreateDirectory($path) }
    $config = if ($Variant -eq 'Enhanced') { (Resolve-Path -LiteralPath $ContentFile).Path }
    $catalog = Join-Path $work 'items.json'
    $options = @()
    $world = @()
    if ($config) {
        $world += (Resolve-Path -LiteralPath $WorldDirectory).Path
        $options += $config
        $options += $world
    }
    & $jjs (Join-Path $PSScriptRoot 'tools/ItemCatalog.js') (Join-Path $PSScriptRoot 'tools/CompileItems.js') -- $ItemDirectory $catalog @options
    if ($LASTEXITCODE) { throw 'Item compilation failed.' }
    & (Join-Path $PSScriptRoot 'tools/StockAssets.ps1') -Mode Create -AssetDirectory $assets -OutputJar $assetJar `
        -ItemCatalog $catalog -IconDirectory $IconDirectory -EnhancedContent $config
    if ($config) { $world += $ModelDirectory }
    & $jjs '-J-Duser.timezone=UTC' (Join-Path $PSScriptRoot 'tools/tables.js') -- create $assetJar $tables $dataJar $catalog @world
    if ($LASTEXITCODE) { throw 'Table encoding failed.' }

    $source = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot 'src')).Path
    $generated = @()
    if ($Variant -eq 'Enhanced') {
        $code = Join-Path $work 'ModConfig.java'
        $enhanced = Join-Path $work 'enhanced.jar'
        $validate = Join-Path $PSScriptRoot 'tools/content.js'
        $pack = Join-Path $PSScriptRoot 'tools/EnhancedData.js'
        $art = Join-Path $PSScriptRoot 'assets'
        $useFiles = if ($fileSaves) { 'true' } else { 'false' }
        & $jjs "-J-Dgof2.fileSaves=$useFiles" '-J-Duser.timezone=UTC' '-J-Djava.awt.headless=true' $validate $pack -- $dataJar $enhanced $config $art $code $catalog $IconDirectory @world $ShipIconDirectory
        if ($LASTEXITCODE) { throw 'Enhanced data generation failed.' }
        $generated = @($code)
        foreach ($name in 'ItemIds','ItemType','ItemGroup','ShipIds','StationIds','SystemIds','StoryStage') {
            $generated += Join-Path $work "$name.java"
        }
        $dataJar = $enhanced
    } elseif ($StockSource) {
        $source = (Resolve-Path -LiteralPath $StockSource).Path
    } else {
        # The clean snapshot is an ancestor on this branch. Read only its Java files.
        # This leaves edits in the enhanced worktree untouched and never fetches a game JAR.
        $base = '696aac30a6c171221c1dfc1f1acd1716dfc7f191'
        $sourcesZip = Join-Path $work 'stock-src.zip'
        if (!(Get-Command git -ErrorAction SilentlyContinue) -or !(Test-Path -LiteralPath (Join-Path $PSScriptRoot '.git'))) {
            throw 'Stock needs the full Git history or -StockSource pointing to the clean src folder.'
        }
        & git -C $PSScriptRoot archive --format=zip -o $sourcesZip $base -- src
        if ($LASTEXITCODE) { throw 'Stock needs the full Git history or -StockSource pointing to the clean src folder.' }
        [IO.Compression.ZipFile]::ExtractToDirectory($sourcesZip, $work)
        $source = Join-Path $work 'src'
    }
    [string[]]$sources = @(Get-ChildItem -LiteralPath $source -Recurse -Filter '*.java' -File | ForEach-Object {
        if ($fileSaves -or $_.Name -ne 'FileStorage.java') {
            $_.FullName.Substring($source.Length + 1).Replace('\','/')
        }
    })
    [Array]::Sort($sources, [StringComparer]::Ordinal)
    [IO.File]::WriteAllLines($files, $sources, [Text.Encoding]::ASCII)
    Push-Location -LiteralPath $source
    try {
        & $javac -proc:none -source 1.3 -target 1.1 -g:none -encoding UTF-8 -Xlint:-options -bootclasspath $boot -classpath $empty -d $classes "@$files" @generated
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
