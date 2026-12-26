# Dark Sky: every asset the third dimension needs

Alex and Steve picked **dark sky** on 2026-12-24: a storm-dark sky over jagged peaks, with a red rain now and then that looks like blood, and scary like a horror movie.

**The color rule:** black, ash and bone, cold white lightning, and one dim amber lamp color. Red belongs to the red rain and the pools it turns, so it stays a shock. Creatures follow the rule too, unless a kid says otherwise: the night lion has red eyes.

All names are placeholders until the kids name things. The dimension's id stays `third_realm`.

**The 1.5.2 world is in the mod.** The owner said "Everything in 1.5 is good to go" on 2026-12-25. Many textures were changed after that because of the art critic (the list is in `PLAN.md`, Phase 11 Stage 2), and the pictures in `draft/` show the new versions.

## 1.5.2: the world (27 assets, 34 texture files)

| Pipeline brief | Assets | Draft picture |
|---|---|---|
| `storm-ground` | Dead Turf, Thunderstone, Charged Thunderstone (animated, gives light), Thundercloud (soft to land on), Haunted Glass | `draft/1-blocks.png` |
| `boltwood` | Dead Log, Screaming Log, Rotten Planks, Tattered Leaves, Dead Sapling | `draft/1-blocks.png` |
| `storm-lantern` | Watcher Lantern | `draft/1-blocks.png` |
| `gravestone` | Gravestone | `draft/1-blocks.png` |
| `storm-plants` | Bone Bloom (glows faintly), Rain Reed | `draft/1-blocks.png` |
| `storm-portal` | New look for the Third Realm portal, replacing the placeholder | `draft/1-blocks.png` |
| `storm-particles` | Rain Splash, Charge Spark | `draft/1-blocks.png` |
| `storm-sky` | Cloud layers, four lightning bolts, the face in the clouds, gray rain | `draft/5-sky.png` |
| `red-rain` | Red Rain, Red Splash | `draft/6-red-rain.png` |
| `pools` | Black Pool, and the Blood Pool it turns into while the red rain falls (both animated) | `draft/6-red-rain.png`, `draft/7-blood-pools.png` |
| `hollow-house` | Hollow House, a haunted house with a crooked tower, 15 x 24 x 15 | `draft/3-hollow-house.png` |
| `graveyard` | Graveyard with an open crypt, 15 x 14 x 15 | `draft/4-graveyard.png` |

`draft/2-terrain-and-sky.png` shows the ground, trees and sky together. The texture files keep neutral names such as `storm_turf` and `boltwood_log`, so a new display name never means renaming files.

Shapes that reuse a texture above, so they need no art: Thunderstone stairs, slab and wall; Charged Thunderstone wall; Rotten Plank stairs and slab; a fence with the Dead Log texture, which is also the trees' branches; Dead Turf slab; Haunted Glass pane.

Black pools lie in dips one block deep, and one floods the open grave in the graveyard. The red rain only changes how they look: it places no blocks, so it can never flood something a player built.

Fog needs no texture. It is the biome's fog color.

Sounds, made with `tools/audio` and not the asset pipeline: rain loop, a different loop for the red rain, far thunder, a creaking house, a whisper near the Screaming Log.

## 1.5.3: creatures (every creature drafted)

**Drafted from the kids' descriptions, not approved:**

- The night lion (placeholder name), a pet, as a cub and evolved. Spec in `night-lion.md`, pictures in `draft/8` to `draft/10`.
- The night weaver (placeholder name), a pet, as a hatchling and evolved. Spec in `night-weaver.md`, pictures in `draft/11` to `draft/13`.
- The Thunderbolt and the screamer (placeholder name), two enemies. Specs in `enemies.md`, pictures in `draft/18` to `draft/22`, moving pictures in `draft/23` and `draft/24`.
- The mini-boss, the Seraph and the final boss: moving pictures in `draft/39` to `draft/41`. `draft/42` shows how the mini-boss stalks you, and `draft/43` its four ways to hide.

| Asset | Drawing from |
|---|---|
| Three enemies | All drafted: the Thunderbolt, the screamer and the Seraph (`draft/31` to `draft/33`), specs in `enemies.md` |
| Two pets | Both drafted: the night lion and the night weaver |
| One mini-boss | Drafted: the Spindle, spec in `mini-boss.md`, pictures in `draft/28` to `draft/30` |
| Two evolved pets | Built from the finished pets, no drawing needed |
| Mini-boss summon item and trophy | No drawing needed |

Each creature is a model, animations, a texture and a glow layer. The counts follow the Eye Realm (three enemies) and can change with whatever the kids draw.

## 1.5.4: the finale (boss drafted)

| Asset | Drawing from |
|---|---|
| The final boss | Drafted: the Blackout, spec in `final-boss.md`, pictures in `draft/34` to `draft/38` |
| Boss summon item and trophy | No drawing needed |
| Mythic gear that unites all three realms | Not designed yet |

The kids have described every creature. What is left from them is yes or no on the looks, and names. Photos of any drawings go in `qa/reference/dark-sky/`.

## Rebuilding the drafts

    python tools/art/make_dark_sky_art.py       # textures, into draft/textures
    python tools/art/dark_sky_scenes.py         # pictures
    python tools/art/lint_blocks.py --draft     # checks
    python tools/art/make_night_lion.py         # the night lion
    python tools/art/make_night_weaver.py       # the night weaver
    python tools/art/make_dark_sky_enemies.py   # the Thunderbolt and the screamer
    python tools/art/make_dark_sky_spindle.py   # the mini-boss
    python tools/art/make_dark_sky_seraph.py    # the third enemy
    python tools/art/make_dark_sky_boss.py      # the final boss

`make_dark_sky_art.py --ship` writes the textures into the mod. Run it only after the owner says yes. `dark_sky_scenes.py --export` writes the landmarks for the mod; run `./gradlew runData` after it.
