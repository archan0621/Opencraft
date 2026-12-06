# OpenCraft terrain textures

OpenCraft’s woodland set pairs a close-cropped sage meadow with fine brown soil, cool grey fieldstone, deeper green oak leaves, and mineral-blue river water. The grass side uses the same soil and greens as its adjoining faces.

The built-in ImageGen tool drew the sixteen materials on 2026-12-06. The first sheet was generated from text. A second pass used only that sheet as its input, then a separately generated water tile replaced its river cell. A final close-range pass supplied the three earth-bearing tiles after the single-player preview. The layout and material IDs follow the renderer’s existing atlas contract. The October set and vegetation edit are documented in Git history.

The [before and after captures](terrain-comparison.jpg) show a single-player view with its hotbar above a fixed-camera valley render. Both comparisons use seed 12345.

## Visual references

The references informed how a bank, canopy and open meadow separate at a distance. All shipped pixels come from the newly generated material sheets.

- A village beside a river shows how a continuous band of water can stay legible against dense foliage and a grassy bank. [Minecraft river screenshot, GamesRadar+](https://cdn.mos.cms.futurecdn.net/gVTq3ygXyNsCmq6FwrrWyG-1920-80.jpg)
- Screenshots of open grassland and exposed stone provided additional landscape references. [Minecraft plains](https://www.minecraft.net/en-us/article/around-block--plains) · [Minecraft windswept hills](https://www.minecraft.net/ko-kr/article/around-block--windswept-hills)

## Packing

`earthbound-source.png` is the combined 4 × 4 source sheet. `earthbound-preview.png` shows the actual 32 × 32 game tiles enlarged in source order. Both `src/main/resources/texture/block.png` (multiplayer) and `block-trees.png` (single-player and hotbar) contain the same 512 × 512 RGBA atlas. The game supplies water transparency through its material. All tile pixels are opaque.

Source slots are zero-based in row-major order. Round each grid boundary to the nearest even integer on ties using `round(index * dimension / 4)`, inset the crop by two source pixels on all sides to exclude neighboring colors, and resize each tile to 32 × 32 with a box filter. Place the tiles at the indices below, then fill unused cells with fieldstone. The preview enlarges the packed tiles with nearest-neighbor sampling.

| Source slots, left to right | Atlas indices | Materials |
| --- | --- | --- |
| 0–3 | 0, 1, 2, 3 | Fieldstone, granite, soil, grass top |
| 4–7 | 4, 5, 6, 7 | Sandy earth, grass side, river water, dark basalt |
| 8–11 | 20, 21, 22, 23 | Oak bark, oak end grain, oak leaves, mossy fieldstone |
| 12–15 | 17, 18, 19, 16 | Bedrock, granite variation, soil variation, grass variation |

## Initial material sheet

```text
Use case: stylized-concept. Production asset for OpenCraft: a new, original, opaque, square 4 by 4 contact sheet of sixteen perfectly edge-to-edge terrain texture swatches, ordered below. Full bleed, no gutters or labels, flat orthographic material texture samples. Each swatch occupies exactly one quarter of the sheet on each axis. The result is a texture sheet to actually put on small 3D cubes, not concept illustration. Invent the pixel arrangements from scratch. Absolute consistency of pixel size across all materials: each tile should look hand-pixelled on a logical 32x32 pixel grid, clean hard-edged clusters. Aim for beautiful handcrafted woodland pixel art, a fresh early-summer temperate riverbank with silvery fieldstone, hazel bark, muted clover/sage meadows and blue-green water. Restrained but alive, with open quiet midtones and short broken forms. Every tile must hold up repeated side by side across a whole valley, no hero mark, bevel, frame, pillow shading, hotspots, dark outlines, single-pixel confetti, broad directional stripes or a vignette. Flat diffuse albedo, uniform brightness to the edges, 4-6 related tones per tile. Clear material silhouettes without making the ground busy.
Rows left to right:
1. Soft blue-grey FIELDSTONE, small broken cool facets and a few fine disconnected flat ledges, like weatherworn rock, no cracks spanning cell or diagonal stripes. Warm grey GRANITE, low-contrast muted rosy-grey interlocking mineral grains, no black/white dots. Fine LOAM, quiet cocoa and walnut medium brown (#79614e), shallow soft-edged angular crumbs in 3 neighboring browns with a few dark umber slivers, earth without stones, orange, or bright flecks. MEADOW TOP, recognizably green mid-value clover/sage green (#79935f) with scattered short small overlapping grass tufts adjoining the base in close greens (avoid yellow-lime, vertical hatch, star motifs, and big patchwork blobs); keep this field calm at distance, organic close up.
2. Fine buff SAND, tiny pale dune scuffs. MEADOW SIDE, upper fifth same living green as meadow top; gently varying shallow tufts on a soft muted olive-root transition into the exact same low-contrast cocoa loam for the remaining 75%; crisp but irregular and shallow boundary. Calm RIVER WATER, middle-value soft mineral petrol-blue with a teal undertone; shallow overlapping broad irregular broken ripple areas only a few values apart, no white/cyan strokes, no linear dashes, diamonds, or continuous waves. Dark BASALT, muted blue-black granular faces.
3. HAZEL OAK BARK, brown-grey warm bark with quiet interrupted narrow vertical fissures and restful broad areas, no regular columns, stripes or planks. CUT LOG END, honey smoke-ochre wood with a few fine imperfect eccentric organic growth rings, no target icon, no rectangular spiral; very thin surrounding bark. OAK FOLIAGE, deeper and cooler forest green than grass, many overlapping small lobed paired leaf shapes gathered into 2-5 pixel clusters, dappled subdued midtones, fully opaque, no black holes or bright tips. MOSSY FIELDSTONE, quiet cool grey stone with scattered muted green lichen patches.
4. BEDROCK, dark blue charcoal with quiet shallow irregular fissures and compact interlocking plates. WARM GRANITE variant, a different soft mineral grain pattern. FINE EARTH variant, a second variant of the same subdued cocoa loam. MEADOW TOP variant, same fresh green meadow but different arrangement of tiny bent grass tufts.
Use the entire canvas; no type or symbols, props, shadows or 3D blocks. Accurate square grid, evenly tileable game art.
```

## Revision after the first valley render

```text
Use case: precise-object-edit. Image 1 is OpenCraft's own first draft 4x4 original material sheet. Turn it into the final production sheet in exactly the same sixteen positions; preserve exact edge-to-edge equal square grid. Redraw the motifs for the actual use case of covering hundreds of adjacent cubes. Design at a coarse, authentic 24 to 32 pixels per tile. Cut distracting busy contrast especially on outer faces, while retaining material identity. Distinct, sophisticated 2D pixel detailing, clean hard clusters, soft heather-and-alder woodland palette. Use the starting picture ONLY for positions and subject labels:
ROW 1 #1 currently looks like separate round cobbles: instead draw a single continuous surface of SHEARED BLUE-GREY STONE with a few quiet fine interrupted THIN ledges, tiny narrow crevices and irregular fractured planes. Background takes 70 percent of the surface. No separate large light stones, dark outlines, diagonal ribbons or continuous stripes. #2 read as uniform warm-grey mottle/granite; tone down pink contrast. #3 Keep the muted brown earth; square fine-grained irregular loam; fewer dents and NO directional grain of any sort. #4 entirely redesign the grass tile: it should feel like closely cropped, fine groundcover, cool soft meadow greens #788d65 dominant, #728760 secondary, #80956a highlights. Coverage mostly dominant. NO silhouettes of clover, grass tufts, V shapes, crosses, dabs or stamps, no flowers, no recognizable emblem or pattern that repeats across the entire hill. Delicate small and medium broken patches with little difference in lightness so it looks calm from a few metres away. Keep it visibly pixel drawn, actual square pixels.
ROW 2 #1 buff sand. #2 grass side, SAME grass and SAME earth as revised row1, upper green turf about 1/5 height, understated sage-olive soil transition with shallow asymmetric scallops, no roots sticking far down. #3 watercolor-blue mineral river rendered in hard pixels: almost-solid subdued blue teal with very gentle little patches suggesting irregular overlapping ripples, no diagonal striations, glints or bands. #4 dense dark basalt.
ROW 3 #1 oak bark: broken, shallow midbrown-grey elongated fissures, natural downwards, reduce light-dark range in half. #2 Keep the cut oak end cross section, tidy narrow outer ring matches bark. #3 oak leaves: a cool deep and slightly desaturated woodland green canopy, small overlapping soft-edged pixel leaf clusters in 3-4 near greens, reduce light-dark contrast by at least half, remove the big, bright, repeated maple icons. Still enough leafy edges to read as foliage up close. #4 pale lichen on stone.
ROW 4 #1 dark bedrock, irregular compressed plates, not diagonally stacked scales. #2 second granite, #3 second earth, #4 second quiet meadow, same family as row1.
Wrap-friendly TILE edges; no frames, vignettes, shadows or baking of lighting. Original invented material arrangements. Crisp no antialiasing, no checker noise. Flat orthographic face textures only, completely opaque to every edge, no dividers/margins/text/perspective.
```

## Final river tile

```text
Use case: stylized-concept. Produce exactly one seamless river water surface tile for the original OpenCraft woodland voxel art set. Square, precisely orthographic diffuse color map from directly overhead, full bleed; a single simple hand-pixelled 32 by 32 logical pixel sprite enlarged to fill the canvas with razor-sharp square pixels. Water from a shaded, deep freshwater bend. Predominantly deep mineral blue #345f82, a restrained blue-green #386784 and a few adjoining pixels in #3b6c88. Make it distinct from blue-gray rock and rich enough under a translucent game material. Hand-place irregular small shallow ripple shapes as offset connected steps, varying length/height, with generous quiet water between. Horizontally biased but no striped lanes or lines spanning the tile. Edge-matching on all four sides for tiling a broad river. Keep total contrast subtle; calm at a distance, readable pixel detail underfoot. Original opaque albedo, timeless restrained pixel art; no specular glints, white tips, dashes, caustics, pattern of scallops, vignettes, diagonals, reflections of objects, shores, vegetation, objects, border, typography or transparency. One flat tile covering every pixel.
```

## Final soil pass

```text
Use case: precise-object-edit. Attachment is our own original OpenCraft woodland atlas. The in-game screenshot shows that tiling at distance is now restrained but from one foot away the LOAM has become smooth, blurry and almost featureless. FINAL focused art pass: in THREE loam-bearing cells only, hand-pixel cohesive fine earth grain so the player's shovel target feels earthy and tangible. These are row 1 column 3 (loam), the brown lower part of row 2 column 2 (grass side) and row 4 column 3 (alternate loam). Keep the dominant warm cocoa hue and lightness seen in this sheet; use 5 clear flat colors of dry fine humus, around #604c41, #6c5446, #795f4c, #826852, #89715b. Most of the surface in the 3 middle shades. A scattering of small, irregularly spaced, compact earthy crumbs and a few short thin root-like contours composed of clusters of TWO to THREE logical square pixels per mark. Chip varied shapes into their edges. Details distributed across tile and crossing edges, no hero stamp, no hatching or columns, no white/grey/orange pebbles, no isolated high-contrast speckles. At close range the facets must be distinct with crisp pixel steps and moderate local contrast, halfway between speckled and smooth. No Gaussian blending or cloudy blurs. Side must match loam top: preserve the green strip at the top of that cell. Exactly the same 4x4 full-bleed structure. Preserve remaining 13 cell designs: we will extract only the 3 edited cells. Pixel artwork, flat face textures, opaque, no outlines or captions.
```
