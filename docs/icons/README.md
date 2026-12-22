# Drawing equipment icons for GOF2 Java ME

**Languages** · English · [Русский](README.ru.md)

[Asset directory](../../assets/) · [Stock atlas](../../assets/stock/data/interface/items.png)

Start with the Java ME sprite closest to the new item. Overlay the two pixel grids, identify what stays put and change one feature at a time. The measurements below describe the approved art. For another tier, measure its family first.

![Java ME boosters, tractor beams, repair bots and Rhoda Vortex at 1:1 and 4×. New equipment has turquoise labels.](equipment.png)

## Coordinates and source files

Coordinates start at **(0, 0) in the top left**. X increases rightwards and Y downwards. Both ends of a range are included. Visible bounds include the dark outline and exclude transparent margins. Beam sizes count only the bright signal. All dimensions below are in pixels.

| File in `assets/` | Canvas | Visible X | Visible Y | Visible size |
| --- | --- | --- | --- | --- |
| [Polytron Boost](../../assets/polytron-boost.png) | 37 × 15 | 3–34 | 0–14 | 32 × 15 |
| [AB-4 Octopus](../../assets/ab-4-octopus.png) | 37 × 15 | 3–34 | 1–13 | 32 × 13 |
| [Ketar Repair Bot II](../../assets/ketar-repair-bot-ii.png) | 37 × 15 | 6–30 | 3–12 | 25 × 10 |
| [Rhoda Vortex](../../assets/rhoda-vortex.png) | 37 × 15 | 6–30 | 0–14 | 25 × 15 |
| [Particle Shield](../../assets/particle-shield.png) | 31 × 15 | 0–30 | 1–13 | 31 × 13 |

The stock atlas is a single row of **31 × 15** cells. For zero-based index `i`, read `atlas[31*i + x, y]`. The [renderer patch](../../patches/widen-icons.js) widens the Hangar and Info cells to **37 × 15** at the default setting. It centers the stock sprite with a three-pixel inset. Add 3 to stock X when comparing with a 37-wide PNG. Keep Y unchanged. Use native coordinates for comparisons between two 31-wide sprites.

The [shield installer](../../patches/install-approved-icon.js) reads a 31 × 15 PNG into slot 176. The other four PNGs are approved artwork. Adding them to `assets/` alone does not register game items. Preserve their full width when integrating them. A centered 31-pixel crop would cut the right edge off Polytron and Octopus.

## How to compare a design

1. Read each sprite as an RGBA grid. Keep transparent margins. Record occupied spans per row, the outline, highlights and openings. Use the same origin for both sprites.
2. Check the family at 1:1. Identify fixed features such as the nozzle, center line or arm reach. Compare the spacing and size of repeated parts across tiers. Use the HD model to identify the object, colors and parts. Draw it straight on in the Java projection, with no camera tilt.
3. At 4× or 8× use nearest-neighbor scaling. Use a one-pixel dark outline, usually `#0A131C`, solid color steps and connected highlights. Preserve deliberate transparent gaps. The approved PNGs use alpha 0 or 255. Avoid blurred edges, scattered light pixels and smooth shading across the entire object.
4. Compare the same `(x, y)` in both grids. Separate additions, removals, color changes and unchanged pixels. Check unchanged parts exactly. For a requested one-pixel tweak, show the original and the change at 1:1 and 4× with the same alignment. Keep labels and backdrops in the preview only.

## Polytron Boost

| Stock index | Model | Visible size | Top and bottom flame rails, Y | Right edge at Y = 5, 7, 9 |
| --- | --- | --- | --- | --- |
| 71 | Linear Boost | 19 × 11 | 4, 10 | 24, 22, 24 |
| 72 | Cyclotron Boost | 24 × 11 | 4, 10 | 26, 24, 26 |
| 73 | Synchrotron Boost | 25 × 13 | 4, 10 | 27, 24, 27 |
| 74 | Me'al | 27 × 15 | 3, 11 | 27, 27, 27 |
| — | Polytron Boost | 32 × 15 | 3, 11 | 34, 30, 34 |

- The exhaust points left. Its silhouette mirrors across Y = 7. The coloring can vary above and below that line. Start the horizontal rails a few pixels in from the tip. On Polytron they run along X = 8–15. The dark nozzle divider is at X = 15, Y = 4–10.
- Keep the pale triangular core inside the blue exhaust. Lengthen and deepen it with the outer plume. On Polytron the bright spans on rows 5–9 are **1, 2, 4, 2, 1** pixels wide, ending at X = 14. The tip points left and the broad side meets the nozzle. Use stepped blues and pale cyan for the white-hot area.
- Linear, Cyclotron and Synchrotron have two rounded lobes on the right, with a notch between them. Me'al is a separate design with twin green modules and a flat end. Polytron uses the taller plume and restores the paired lobes with a four-pixel notch. A turquoise band, a dark seam and short silver highlights separate the parts at 1:1.

## AB-4 Octopus

| Stock index | Model | Housing incl. outline | Colored rings | Top span of last ring | Signal color |
| --- | --- | --- | --- | --- | --- |
| 68 | AB-1 Retractor | 13 × 7 | 14 × 5 | 1 | `#FEF402` |
| 69 | AB-2 Glue Gun | 13 × 7 | 14 × 7 | 1 | `#05FD10` |
| 70 | AB-3 Kingfisher | 13 × 11 | 14 × 9 | 3 | `#FE0004` |
| — | AB-4 Octopus | 15 × 11 | 15 × 11 | 4 | `#B51EFF` |

**Geometry.** The emitter points right along Y = 7. Draw four overlapping rings in profile. Only the left arcs facing the emitter are visible on the first three. Close the fourth one. Use straight top and bottom spans and stepped shoulders. The stock signal keeps a width of 14 as its height grows by two per tier. AB-1 and AB-2 share a housing height. AB-3 and AB-4 share the taller height. The approved Octopus housing is two pixels longer than the stock bodies.

**Spacing.** On the stock center row the outlet is at X = 13 and the bright ring crossings are at X = 15, 18, 21, 24, 28. On Octopus the outlet is at X = 17 and the crossings are at X = 19, 22, 25, 28, 33. In all four models the first four crossings are the left edges of the rings. The fifth is the right edge of the closed ring. The first edge is two pixels from the outlet (one intervening pixel). The left edges are three pixels apart. To change the pitch, keep the first edge fixed and move the subsequent rings. The final change widened only the last ring to 6 × 11 by extending its right side one pixel. Its bright top and bottom run from X = 29 to 32 at Y = 2 and 12. The transparent gaps at X = 21, 24, 27 on rows 4–10 help separate the rings.

**Lighting.** Keep the housing glossy black. Two solid `#636363` highlight strips on Y = 5 span X = 5–7 and 10–15. The corresponding shadow on Y = 9 is `#191919`. Deep `#0B0C0D` seams preserve contrast. The red 3 × 3 indicator on AB-3 becomes a violet 4 × 3 oval on AB-4, at X = 10–13 and Y = 6–8. Read the following rows from top to bottom.

```text
DBBD
BKKB
DBBD
```

`D` = `#67079B`, `B` = `#C637FF`, `K` = `#000000`. The dark corners and black center keep the oval legible against the housing. The ring color stays uniform. Reserve the brighter violet for the indicator.

## Ketar Repair Bot II

Use the original Ketar Repair Bot (index 75) as a size template. Both silhouettes occupy **25 × 10**. On a 37 × 15 canvas the two bounding boxes coincide at X = 6–30, Y = 3–12. The second model has 152 opaque pixels against the original 145. Its identity comes from a different dome and tools within the same reach.

- Keep the straight-on view. The flat top narrows from eleven pixels to five at X = 16–20, Y = 3. Build the green dome around the pale `#C9EBCC` point at (18, 6). Place silver four-pixel shoulder strips `#D4D4D4` at X = 9–12 and 24–27 on that row.
- Mirror the upper assembly across X = 18 through Y = 8. The widest row moves down from 7 to 8. Leave open space between the two manipulators. Their tips differ, with a single warm `#F3BC38` pixel at (17, 11) on the left tool. At this size the dome, shoulders and pincers carry the design. Extra markings from the HD model obscure them.

## Rhoda Vortex

Use the HD Vortex as the shape reference. This design has no stock Java tier sequence. Project its trapezoidal housing straight on. Keep its narrow horizontal cap, **two sloping supports** and wide base. The slopes belong to the object itself. Keep both sides level and mirror every pixel, including highlights, across X = 18.

- The 15 occupied row widths, from top to bottom, are `11 13 13 15 15 17 17 19 19 21 21 23 25 25 23`. The sides generally move outward by one pixel every two rows. The solid silhouette has no fully transparent holes.
- On the main slopes, read from outside inwards as `#0A131C`, `#647379`, `#16232E`, `#0A131C`. Keep the space behind the yellow field dark. Run a fine vertical connection from the cap into the flared yellow core. Its brightest point is `#FFFFEA` at (18, 7), with a 3 × 2 block of `#FFFF7E` immediately below.

## Particle Shield by coordinate overlay

![Six shield tiers, then Fluxed Matter Shield and Particle Shield enlarged 8× and a pixel difference map.](shield-overlay.png)

Read the stock shields from index 50 to 54. Targe Shield, Riot Shield, H'Belam, Beamshield II and Fluxed Matter Shield have visible sizes of **11 × 9, 15 × 13, 19 × 13, 23 × 13 and 27 × 13**. One new layer on each side brings Particle Shield to **31 × 13**. Width grows by four at each step. Height stays at 13 from Riot Shield onward. Particle Shield uses the full width of its atlas cell. Another pair of side layers would require more room in the atlas.

### Recreate the approved sprite

1. **Keep the origin fixed.** Copy the full 31 × 15 Fluxed Matter Shield cell at index 54, atlas X = 1674–1704. Its visible X = 2–28 leaves two transparent columns per side. Keep the center at (15, 7). Never crop to the visible box or scale the artwork.
2. **Recolor in place.** For each opaque pixel use its original RGB to look up one replacement below. The blue shades shift by approximately −35° in HSV toward turquoise. Use the exact table to retain each shade and the isolated accent at (14, 12). Leave all other pixels unchanged, including 202 outline and divider pixels in `#09101D` and eight center highlights in `#B3CDEB`, `#A5ABD7` and `#6D83E5`.

| Fluxed Matter | Particle | Pixels |
| --- | --- | --- |
| `#1B3666` | `#1B6266` | 29 |
| `#23378F` | `#23768F` | 3 |
| `#243D75` | `#246C75` | 5 |
| `#25457D` | `#25787D` | 14 |
| `#2E4F94` | `#2E8B94` | 22 |
| `#3075A4` | `#30A48F` | 1 |
| `#3156A8` | `#319BA8` | 20 |
| `#3A6AC5` | `#3ABBC5` | 31 |

3. **Draw only in the spare columns.** Fill X = 0 and 30 on Y = 1–13 with `#09101D`. At X = 1 and 29 use the same color for Y = 1 and 13, then `#083837` for Y = 2–12. The old outer lines at X = 2 and 28 now separate layers. Retain the transparent notches at their ends and keep rows 0 and 14 clear.
4. **Overlay and count.** The diagram uses slate for 210 unchanged opaque pixels, turquoise for 125 recolored pixels and amber for 52 additions (30 outline and 22 fill). The remaining 78 are transparent. No original opaque pixel disappears. All **465 coordinates** must match the approved file after applying the recipe.

### Repeat the check

From the repository root in Windows PowerShell, run the [read-only example](Check-ParticleShield.ps1). It derives each expected pixel from the stock atlas and the rules above before reading the matching pixel in the approved PNG. It reports coordinates and expected and actual ARGB values on a mismatch. Different PNG encodings can represent the same pixels.

```powershell
./docs/icons/Check-ParticleShield.ps1
```

For another design, replace the reference index, color table and allowed edits. Record which pixels must stay fixed before drawing. Use the same overlay to catch one-pixel shifts, lost cutouts and unintended changes to the light pattern.
