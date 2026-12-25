# The Dark Sky final boss: silhouette spec

From the kids' description on 2026-12-24. There is no drawing. The pictures are an agent's drafts. **The kids like the look. It is animated; nobody has judged the moves yet. Nothing is in the mod.**

## The Blackout (placeholder name)

`draft/34-blackout-covered.png` and `draft/35-blackout-uncovered.png`, close up in `draft/37` and `draft/38`, and `draft/36-blackout-sizes.png` next to a player and a Warden. 9.3 blocks tall with the fifth arm over its face, 10.7 with it raised. A Warden is 2.9 and the mini-boss is 6.0.

**What the kids said:** super scary, five long arms, two legs, black.

**Added by the agent, can change:**

- The fifth arm grows from its back, reaches over its head and holds a hand across its face.
- Under the hand: two slashes of white light for eyes and a wide grin of black teeth.
- The storm is inside it, and lightning shows through cracks in its chest.
- Horns, spines, claws, and rags of dark hanging from the arms and hips.
- **Glow:** the eyes, the grin and the cracks.

**The moves** (`draft/41-blackout-moves.gif`, code in `tools/art/dark_sky_boss_moves.py`):

| Clip | Seconds | What happens |
|---|---|---|
| idle | 5.0, loops | Slow breathing. Once a loop the hand slides up and it looks at you |
| walk | 2.0, loops | Heavy steps, and it never takes the hand off its face |
| attack | 1.2 | Both top fists come down on the ground at 0.66, then the fifth arm strikes over the top like a scorpion's tail at 0.74 |
| telegraph | 2.0 | The hand peels off its face, then all five arms go up and it shakes |

**Proposed, not decided:** the hand stays off its face for the second half of the fight. That would need a second idle and walk.

**Weight:** 803 boxes and sheets on a 1024 texture. Frame rate has not been measured. Blockbench reports 0 errors.

**Its name:** the kids pick it.

## Files

`python tools/art/make_dark_sky_boss.py` rebuilds both poses, the textures, glow layers and pictures in `draft/`, drawn at 1.2. The uncovered model is only for the pictures: in the game it is the same model with the arm moved.
