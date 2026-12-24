# Dark Sky: every asset the third dimension needs

Alex and Steve picked **dark sky** on 2026-12-24. The owner's answer on what it looks like: a storm-dark sky, with black thunderclouds, lightning and glowing rain over jagged peaks.

Colors: blue-black stone, white-gold lightning, blue glowing rain, dark teal grass. No magenta or purple, which belong to the Eye Realm. The gold and blue are the storm dragons' own, so they look at home here.

All names are placeholders until the kids name things. The dimension's id stays `third_realm`.

**Nothing here is approved yet.** The pictures in `draft/` are proposals. No texture is in the mod.

## 1.5.2: the world (20 assets, 24 texture files)

| Pipeline brief | Assets | Draft picture |
|---|---|---|
| `storm-ground` | Storm Turf, Thunderstone, Charged Thunderstone (animated, gives light), Thundercloud (soft to land on), Stormglass | `draft/1-blocks.png` |
| `boltwood` | Boltwood Log, Planks, Leaves, Sapling | `draft/1-blocks.png` |
| `storm-lantern` | Storm Lantern | `draft/1-blocks.png` |
| `storm-plants` | Spark Bloom (gives light), Rain Reed | `draft/1-blocks.png` |
| `storm-portal` | New look for the Third Realm portal, replacing the placeholder | `draft/1-blocks.png` |
| `storm-particles` | Rain Splash, Charge Spark | `draft/1-blocks.png` |
| `storm-sky` | Cloud layers, four lightning bolts, glowing rain | `draft/5-sky.png` |
| `thunderspire` | Thunderspire, a lightning-rod tower, 15 x 31 x 15 | `draft/3-thunderspire.png` |
| `raincatcher` | Raincatcher, a ruined shrine holding a thundercloud, 15 x 15 x 15 | `draft/4-raincatcher.png` |

`draft/2-terrain-and-sky.png` shows the ground, trees and sky together.

Shapes that reuse a texture above, so they need no art: Thunderstone stairs, slab and wall; Charged Thunderstone wall; Boltwood stairs and slab; Stormglass pane.

Sounds, made with `tools/audio` and not the asset pipeline: rain loop, far thunder, the lantern's hum.

## 1.5.3: creatures (waiting for the kids' drawings)

| Asset | Drawing from |
|---|---|
| Three enemies | Alex and Steve |
| Two pets, one each | Alex and Steve |
| One mini-boss | Alex or Steve |
| Two evolved pets | Built from the finished pets, no drawing needed |
| Mini-boss summon item and trophy | No drawing needed |

Each creature is a model, animations, a texture and a glow layer. The counts follow the Eye Realm (three enemies) and can change with whatever the kids draw.

## 1.5.4: the finale (waiting for a drawing of the boss)

| Asset | Drawing from |
|---|---|
| The final boss | Alex and Steve |
| Boss summon item and trophy | No drawing needed |
| Mythic gear that unites all three realms | Not designed yet |

So the kids owe seven drawings: three enemies, two pets, a mini-boss and a boss. Photos go in `qa/reference/dark-sky/`.

## Rebuilding the drafts

    python tools/art/make_dark_sky_art.py       # textures, into draft/textures
    python tools/art/dark_sky_scenes.py         # pictures
    python tools/art/lint_blocks.py --draft     # checks

`make_dark_sky_art.py --ship` writes the textures into the mod. Run it only after the owner says yes.
