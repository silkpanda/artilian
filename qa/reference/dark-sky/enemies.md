# Dark Sky enemies: silhouette specs

From the kids' descriptions on 2026-12-24. There are no drawings. The pictures are an agent's drafts. The kids like both looks. The owner has not approved shipping them, and nothing is in the mod.

| Enemy | Picture | Size in the game | Boxes and sheets |
|---|---|---|---|
| The Thunderbolt (the kids' name) | `draft/18-thunderbolt-thunderbolt.png` | 2.5 blocks tall with antennae | 356 |
| The screamer (placeholder name), nice | `draft/20-screamer-nice.png` | 1.0 block tall | 109 |
| The screamer, screaming | `draft/21-screamer-screaming.png` | 1.7 blocks tall | 300 |

`draft/19-thunderbolt-sizes.png` and `draft/22-screamer-sizes.png` show them next to a player. Blockbench reports 0 errors on all three; its warnings have not been gone through, and the parts overlap on purpose. Frame rate has not been measured, and it matters more here than for the pets, because enemies come in groups.

## How they move

Written in `tools/art/dark_sky_enemy_moves.py`, keyed and exported by Blockbench into `draft/creatures/*.animation.json`, and drawn from those files into `draft/23-thunderbolt-moves.gif` and `draft/24-screamer-moves.gif`. Every loop closes. Blockbench's animation checks report 0 errors and one warning: the screamer's hat leaves his head, which is on purpose. **Not yet seen in Minecraft.** The clips hold both enemies off the ground, so the hitbox has to allow for it.

- **The Thunderbolt** (`animation.thunderbolt.`): `idle` stares, then snaps its head round while its hands spark; `walk` leans in with the funnel streaming behind; `attack` swells up with both bolts overhead, then hurls them forward.
- **The screamer, nice** (`animation.screamer.`): `idle` bobs and waves; `walk` bounces over; `change` stops, grabs his head, shakes harder and harder, and crushes down.
- **The screamer, screaming** (`animation.screamer.`): `scream` bursts up from the crushed shape and throws his head back, and his hat pops off and lands again; `idle` heaves and twitches; `walk` claws the air; `attack` lunges and bites.

The game swaps the models when `change` ends (1.6 seconds), and `scream` starts at once. Both models are squashed at that moment. There is no clip for changing back yet.

## The Thunderbolt

**What the kids said:** it is called a Thunderbolt. It has thunderbolt hands, a body that looks kind of like a storm cloud, and a face that looks kind of like the Mothman.

**Added by the agent, can change:**

- It floats. A funnel cloud hangs where legs would be.
- Each hand is one big lightning bolt with a small fork for a thumb. Two more bolts break through the chest.
- The face is dark and nearly blank, with two huge red eyes, feathered moth antennae and a ruff of moth fluff. The eyes are red because the Mothman's are; otherwise red belongs to the red rain and the night lion.
- **Glow:** the eyes and every bolt.

**Proposed, not decided:** it throws lightning from its hands, and hits harder in the rain.

## The screamer

**What the kids said:** a small guy that looks nice, then screams and turns crazy, a Jekyll and Hyde type thing, with no legs.

**Added by the agent, can change:**

- One character, two models. Both float, and both wear the same top hat and bow tie, so you can tell it is him.
- **Nice:** cream colored, big shiny amber eyes, a small smile, pink cheeks, a little curled tail.
- **Screaming:** grey and stretched, jaw hanging open, too many teeth, one eye wide and one squeezed, black tears, long clawed hands up, the tail torn to strips, the bow tie coming undone.
- **Glow:** the eyes. Warm lamp color when nice, cold white when screaming.

**Proposed, not decided:** he drifts up to a player, smiling. When the player gets close or hits him, he shakes, screams and changes. If the player gets away he calms down and changes back.

**Its name:** the kids pick it.

## Files

`python tools/art/make_dark_sky_enemies.py` rebuilds the models, textures, glow layers and pictures in `draft/`. The renderer draws the Thunderbolt at 0.72 and the screamer at 0.6.
