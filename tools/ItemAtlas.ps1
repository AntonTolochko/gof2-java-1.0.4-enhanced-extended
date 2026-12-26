# The item table owns the paths. The order of files on disk never assigns a slot.
function New-ItemAtlasPng([string]$Tables, [string]$Icons, [string]$EnhancedContent) {
    Add-Type -AssemblyName System.Drawing
    $rows = Get-Content -LiteralPath (Join-Path $Tables 'txt/items.json') -Raw -Encoding UTF8 | ConvertFrom-Json
    $count = (Get-Content -LiteralPath (Join-Path $PSScriptRoot 'catalog.json') -Raw | ConvertFrom-Json).items
    if ($rows.Count -ne $count) { throw "Expected $count stock items." }
    $paths = [string[]]::new($count)
    for ($i = 0; $i -lt $count; $i++) { $paths[$i] = $rows[$i].icon }
    $width = 31
    if ($EnhancedContent) {
        $mod = Get-Content -LiteralPath $EnhancedContent -Raw -Encoding UTF8 | ConvertFrom-Json
        $paths += [string]$mod.particleShield.icon
        $width = 37
    }
    $inset = (37 - $width) / 2
    $atlas = [Drawing.Bitmap]::new(($paths.Count * $width), 15)
    $stream = [IO.MemoryStream]::new()
    try {
        for ($i = 0; $i -lt $paths.Count; $i++) {
            if ($i -lt $count -and $rows[$i].itemId -ne $i) { throw "Invalid item ID at slot $i" }
            $name = $paths[$i]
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
        Write-Host "Atlas: $($paths.Count) icons, $($atlas.Width) x 15"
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
