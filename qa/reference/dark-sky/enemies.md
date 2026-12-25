# Dark Sky enemies: silhouette specs

From the kids' descriptions on 2026-12-24. There are no drawings. The pictures are an agent's drafts. **Nobody has said yes or no to them yet, and nothing is in the mod.** They have no animations yet.

| Enemy | Picture | Size in the game | Boxes and sheets |
|---|---|---|---|
| The Thunderbolt (the kids' name) | `draft/18-thunderbolt-thunderbolt.png` | 2.5 blocks tall with antennae | 356 |
| The screamer (placeholder name), nice | `draft/20-screamer-nice.png` | 1.0 block tall | 109 |
| The screamer, screaming | `draft/21-screamer-screaming.png` | 1.7 blocks tall | 300 |

`draft/19-thunderbolt-sizes.png` and `draft/22-screamer-sizes.png` show them next to a player. Blockbench reports 0 errors on all three; its warnings have not been gone through, and the parts overlap on purpose. Frame rate has not been measured, and it matters more here than for the pets, because enemies come in groups.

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
