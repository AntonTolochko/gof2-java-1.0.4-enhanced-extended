# Read-only pixel overlay for the two 31 x 15 sprites. Run in Windows PowerShell.
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$assets = Join-Path $PSScriptRoot '../../assets'
$colors = @{
    '1B3666' = '1B6266'
    '23378F' = '23768F'
    '243D75' = '246C75'
    '25457D' = '25787D'
    '2E4F94' = '2E8B94'
    '3075A4' = '30A48F'
    '3156A8' = '319BA8'
    '3A6AC5' = '3ABBC5'
}

$stock = [Drawing.Bitmap]::new((Join-Path $assets 'stock/data/interface/items.png'))
try {
    $shield = [Drawing.Bitmap]::new((Join-Path $assets 'particle-shield.png'))
    try {
        if ($shield.Width -ne 31 -or $shield.Height -ne 15) {
            throw 'Particle Shield must be 31 x 15.'
        }
        $differences = 0
        foreach ($y in 0..14) {
            foreach ($x in 0..30) {
                # Read only the original atlas to calculate the expected pixel.
                $source = $stock.GetPixel((54 * 31 + $x), $y)
                $expected = $source
                $rgb = $source.ToArgb().ToString('X8').Substring(2)
                if ($source.A -eq 255 -and $colors.ContainsKey($rgb)) {
                    $expected = [Drawing.ColorTranslator]::FromHtml('#' + $colors[$rgb])
                }
                if ($x -in 0,1,29,30 -and $y -in 1..13) {
                    $frame = $x -in 0,30 -or $y -in 1,13
                    $expected = if ($frame) {
                        [Drawing.ColorTranslator]::FromHtml('#09101D')
                    } else {
                        [Drawing.ColorTranslator]::FromHtml('#083837')
                    }
                }
                $actual = $shield.GetPixel($x, $y)
                if ($expected.ToArgb() -ne $actual.ToArgb()) {
                    $differences++
                    '({0},{1}) expected #{2:X8}, got #{3:X8} (AARRGGBB)' -f $x, $y, $expected.ToArgb(), $actual.ToArgb()
                }
            }
        }
        if ($differences) { throw "$differences of 465 pixels differ." }
        'Particle Shield matches at all 465 coordinates.'
    } finally {
        $shield.Dispose()
    }
} finally {
    $stock.Dispose()
}
