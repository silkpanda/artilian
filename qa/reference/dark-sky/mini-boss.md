# The Dark Sky mini-boss: silhouette spec

From the kids' descriptions on 2026-12-24. There is no drawing. The pictures are an agent's drafts. **The kids like the look, new face included. It is animated; nobody has judged the moves yet. Nothing is in the mod.**

## The Spindle (placeholder name): the one to judge

`draft/28-spindle-mini-boss.png`, `draft/30-spindle-close.png` (the face), and `draft/29-spindle-sizes.png` next to a player and a Warden. 6.0 blocks tall; a Warden is 2.9.

**What the kids said:**

- Like the Warden, only bigger and scarier. Think SCPs and the Backrooms.
- The body is brown and black, and so are the hands.
- Three eyes: one red, and two black ones at the sides with yellow around them.
- Thin and spindly, like Slender Man.
- An open chest with bones and ribs, and a bare spine down the back.
- Four arms, with no skin on them, or open wounds.
- Legs with a goat's bent joint, but not furry.

All of it is in the model. The kids' first look at it: the face was too alien and not scary enough. The face is new since then, and they said yes to it: a long dead face with sunken eyes, a jaw hanging much too far open, long teeth, torn cheeks and wet black hair.

**Added by the agent, can change:** everything about the face except the three eyes, a slit pupil in the red eye, spines standing out from the backbone, split hooves, very long fingers, the upper arms held folded like a mantis's.

- **Red:** the arms and the red eye are red because the kid asked. Otherwise red belongs to the red rain.
- **Glow:** the red eye, and the yellow of the other two.
- **Weight:** 1011 boxes and sheets, the heaviest model so far (the mech is 211). Only one is ever out at a time, but frame rate has not been measured. Trim hidden pieces first if it drags. Blockbench reports 0 errors.

**The moves** (`draft/39-spindle-moves.gif`, code in `tools/art/dark_sky_boss_moves.py`):

| Clip | Seconds | What happens |
|---|---|---|
| idle | 4.0, loops | Rattling breaths. The head drops over to the other shoulder, too fast, and stays there a while |
| walk | 1.6, loops | Long slow strides, bent forward, head held level |
| attack | 1.0 | The top claws come down from over its head, landing at 0.56, and the bottom pair grabs |
| telegraph | 2.0 | Curls up with its face in its hands and shakes, then opens out to its full height and screams |

**Proposed, not decided:** it hunts by sound, like the Warden.

**Its name:** the kids pick it.

## The Hollow (placeholder name): an earlier idea, kept as it was

`draft/25-hollow-closed.png`, `draft/26-hollow-open.png`, `draft/27-hollow-sizes.png`. The agent's own take on "like the Warden, only bigger and scarier", made before the rest of the list arrived: a hulk with a blank face that splits open and a lit hallway behind its ribs. It does not follow the kid's list. The owner asked for a fresh start rather than changes to this one. It could still be used for something else, or dropped.

## Files

`python tools/art/make_dark_sky_spindle.py` and `python tools/art/make_dark_sky_miniboss.py` (the Hollow) rebuild the models, textures, glow layers and pictures in `draft/`. The renderer draws the Spindle at 0.95.
