# The item table owns the paths. The order of files on disk never assigns a slot.
function New-ItemAtlasPng([string]$Catalog, [string]$Icons) {
    Add-Type -AssemblyName System.Drawing
    $width = 31
    if ($Catalog) {
        $rows = Get-Content -LiteralPath $Catalog -Raw -Encoding UTF8 | ConvertFrom-Json
    } else {
        # Standalone stock export checks need only the slot IDs and PNG paths.
        $count = (Get-Content -LiteralPath (Join-Path $PSScriptRoot 'catalog.json') -Raw | ConvertFrom-Json).items
        $itemRoot = (Resolve-Path (Join-Path $PSScriptRoot '../data/items')).Path
        $keys = Get-Content -Raw -LiteralPath (Join-Path $itemRoot 'ids.json') | ConvertFrom-Json
        $rows = [object[]]::new($count)
        foreach ($file in Get-ChildItem -LiteralPath $itemRoot -Filter '*.json' -Recurse -File) {
            if ($file.Directory.FullName -eq $itemRoot) { continue }
            $id = [Array]::IndexOf($keys, $file.BaseName)
            if ($id -lt 0) { throw "Unregistered item $($file.BaseName)" }
            if ($id -ge $count) { continue }
            if ($rows[$id]) { throw "Duplicate item $id" }
            $rows[$id] = @{itemId=$id; icon="$($file.Directory.Name)/$($file.BaseName).png"}
        }
    }
    $count = $rows.Count
    $inset = (37 - $width) / 2
    $atlas = [Drawing.Bitmap]::new(($count * $width), 15)
    $stream = [IO.MemoryStream]::new()
    try {
        for ($i = 0; $i -lt $count; $i++) {
            if ($rows[$i].itemId -ne $i) { throw "Invalid item ID at slot $i" }
            $name = $rows[$i].icon
            if ($name -isnot [string] -or $name -cnotmatch '^[a-z0-9-]+/[a-z0-9-]+\.png$') {
                throw "Invalid or missing icon for item $i. Use class/item-name.png"
            }
            $file = Get-Item -LiteralPath (Join-Path $Icons $name) -ErrorAction Stop
            if ("$($file.Directory.Name)/$($file.Name)" -cne $name) { throw "Icon path case mismatch: $name" }
            $image = [Drawing.Bitmap]::new($file.FullName)
            try {
                if ($image.RawFormat.Guid -ne [Drawing.Imaging.ImageFormat]::Png.Guid -or
                    $image.Width -ne 37 -or $image.Height -ne 15) {
                    throw "Expected a 37 x 15 PNG for item $i ($name)"
                }
                $cropped = $false
                foreach ($y in 0..14) {
                    foreach ($x in 0..36) {
                        $pixel = $image.GetPixel($x, $y)
                        if ($x -lt $inset -or $x -ge 37 - $inset) {
                            if ($pixel.A) { $cropped = $true }
                        } else {
                            $atlas.SetPixel(($i * $width + $x - $inset), $y, $pixel)
                        }
                    }
                }
                if ($cropped) { Write-Warning "Stock clips outer pixels of $name to 31 x 15." }
            } finally { $image.Dispose() }
        }
        $atlas.Save($stream, [Drawing.Imaging.ImageFormat]::Png)
        Write-Host "Atlas: $($count) icons, $($atlas.Width) x 15"
        return ,$stream.ToArray()
    } finally {
        $stream.Dispose()
        $atlas.Dispose()
    }
}

# The original indexed PNG and a generated RGBA image can encode the same pixels.
function Test-SameAtlasPixels([byte[]]$Original, [byte[]]$Generated) {
    $left = [IO.MemoryStream]::new($Original)
    $right = [IO.MemoryStream]::new($Generated)
    try {
        $a = [Drawing.Bitmap]::new($left)
        $b = [Drawing.Bitmap]::new($right)
        if ($a.Width -ne $b.Width -or $a.Height -ne $b.Height) { return $false }
        for ($y = 0; $y -lt $a.Height; $y++) {
            for ($x = 0; $x -lt $a.Width; $x++) {
                if ($a.GetPixel($x, $y).ToArgb() -ne $b.GetPixel($x, $y).ToArgb()) { return $false }
            }
        }
        return $true
    } finally {
        if ($a) { $a.Dispose() }
        if ($b) { $b.Dispose() }
        $left.Dispose()
        $right.Dispose()
    }
}
