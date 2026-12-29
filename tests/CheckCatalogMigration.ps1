# From the repository root, build two temporary Enhanced catalogs. Requires PowerShell 7.
[CmdletBinding()]
param([Parameter(Mandatory)][string]$EmulatorDirectory)

$ErrorActionPreference = 'Stop'
$kem = (Resolve-Path -LiteralPath $EmulatorDirectory).Path
$libs = "$kem/KEmulator.jar;$kem/micro3d_sw.jar;$kem/swt-win32-x86_64.jar"
$temp = (Resolve-Path -LiteralPath ([IO.Path]::GetTempPath())).Path.TrimEnd('\','/')
$dir = Join-Path $temp ('gof2-catalog-' + [guid]::NewGuid().ToString('N'))

function Add-TestCatalog([string]$key) {
    $parts = @(
        @('ores/gold', 'ore'), @('pure-materials/pure-gold', 'core'),
        @('commodities/union-beer', 'drink'), @('lasers/nirai-impulse-ex-1', 'laser')
    )
    foreach ($pair in $parts) {
        $template, $kind = $pair
        $target = (Split-Path $template -Parent) + "/$key-$kind"
        $item = Get-Content "$dir/items/$template.json" -Raw | ConvertFrom-Json -AsHashtable
        $item.Remove('enhanced')
        $item.name = "$key $kind"
        $item.description = 'Catalog migration test'
        if ($kind -eq 'ore') { $item.core = "$key-core" }
        if ($kind -eq 'laser') {
            $item.Remove('projectileModel')
            $item.visualFrom = 'nirai-impulse-ex-1'
            $item.recipe = @(@{item="$key-core"; quantity=7}, @{item="$key-drink"; quantity=2})
        }
        $item | ConvertTo-Json -Depth 10 | Set-Content "$dir/items/$target.json" -Encoding utf8NoBOM
        Copy-Item "$dir/icons/$template.png" "$dir/icons/$target.png"
    }
    foreach ($kind in 'ships','stations','systems') {
        $template = @{ships='phantom'; stations='kappa'; systems='union'}[$kind]
        $row = Get-Content "$dir/world/$kind/$template.json" -Raw | ConvertFrom-Json -AsHashtable
        $row.name = "$key $kind"
        if ($kind -eq 'systems') {
            $row.stations = @($key)
            $row.jumpgate = $key
            $row.connections = @('union')
            $row.drink = "$key-drink"
            $row.visibleByDefault = $false
        }
        $row | ConvertTo-Json -Depth 10 | Set-Content "$dir/world/$kind/$key.json" -Encoding utf8NoBOM
    }
    Copy-Item "$dir/ships/phantom.png" "$dir/ships/$key.png"
}

try {
    [void](New-Item $dir -ItemType Directory)
    Copy-Item data/items "$dir/items" -Recurse
    Copy-Item data/world "$dir/world" -Recurse
    Copy-Item assets/items "$dir/icons" -Recurse
    Copy-Item assets/ships "$dir/ships" -Recurse
    foreach ($mode in 'write','read') {
        # The second set sorts before the first in every catalog.
        if ($mode -eq 'write') {
            Add-TestCatalog 'z-test'
        } else {
            Add-TestCatalog 'a-test'
            $path = "$dir/items/lasers/z-test-laser.json"
            $item = Get-Content $path -Raw | ConvertFrom-Json -AsHashtable
            [array]::Reverse($item.recipe)
            $item | ConvertTo-Json -Depth 10 | Set-Content $path -Encoding utf8NoBOM
        }
        $jar = "$dir/$mode.jar"
        ./Build.ps1 -ItemDirectory "$dir/items" -IconDirectory "$dir/icons" `
            -WorldDirectory "$dir/world" -ShipIconDirectory "$dir/ships" -OutputJar $jar
        & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -cp "$jar;$libs" -d $dir tests/CheckCatalogMigration.java
        if ($LASTEXITCODE) { throw 'Catalog migration test compilation failed' }
        & "$env:JAVA_HOME/bin/java.exe" -Xverify:all '-Djava.awt.headless=true' -cp "$dir;$jar;$libs" `
            GoF2.CheckCatalogMigration $mode "$dir/test.sav"
        if ($LASTEXITCODE) { throw "Catalog migration failed during $mode" }
    }
} finally {
    $target = [IO.Path]::GetFullPath((Resolve-Path -LiteralPath $dir).Path)
    if ($target -eq $dir -and (Split-Path $target -Parent) -eq $temp -and
            (Split-Path $target -Leaf) -match '^gof2-catalog-[0-9a-f]{32}$') {
        Remove-Item -LiteralPath $dir -Force -Recurse
    }
}
