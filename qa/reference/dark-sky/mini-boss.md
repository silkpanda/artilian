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
| peek_left, peek_right | 6.0, loops | Starts hidden. Long fingers come round the trunk one hand at a time, then an eye, then the whole face, and the head slowly tips over. Then it slips back |
| hide_left, hide_right | 0.5 | The face is gone at once, and the fingers go after it |

**How it hunts, a kid's idea:** it hides at the edges of your view, peeks out from behind things, and disappears if you look at it too long. It never just stands in the open. `draft/42-spindle-stalking.gif` shows the idea through the player's eyes, zooming in for a better look. It is a drawing: none of this is in the game yet, and it needs Java.

**Numbers to start from, proposed by the agent:**

- **Where:** it picks something to hide behind that is 35 to 50 degrees to the side of where you are looking, about 13 blocks away the first time. With nothing to hide behind, it does not show up.
- **What counts as cover:** at least one block wide and 6 tall, with open air on the side it leans out of. The realm's tree trunks are 5 to 8 tall, so most will do. House corners and crypt walls count too.
- **How it stands:** crouched, facing you, 1.35 blocks behind the middle of the trunk, on the straight line from you through the trunk. From there one block hides all of it, apart from a few pixels of elbow. When you see the trunk corner on, it is wider, so it steps about 0.15 blocks toward the side it leans out of.
- **Leaving:** "looking at it" means it is within 12 degrees of the crosshair with the face showing. After 1.5 seconds it hides, and when the hide move ends it is really gone, so walking round the tree finds nobody. If you look away sooner, it stays.
- **Coming back:** 2 seconds later, behind something on your other side, about 3 blocks closer.
- **Two players:** either one looking counts, and it hides from the nearest. The other may see it from the side.
- **No boss bar** while it hides, because the bar would give it away.

**Still open, for the kid to decide:** how you ever get to fight something that vanishes when you look at it. The agent's pick: after the third time it vanishes it stops hiding, steps out, screams, and the fight starts. From then on looking at it is safe.

This replaces the agent's earlier idea that it hunts by sound.

**Its name:** the kids pick it.

## The Hollow (placeholder name): an earlier idea, kept as it was

`draft/25-hollow-closed.png`, `draft/26-hollow-open.png`, `draft/27-hollow-sizes.png`. The agent's own take on "like the Warden, only bigger and scarier", made before the rest of the list arrived: a hulk with a blank face that splits open and a lit hallway behind its ribs. It does not follow the kid's list. The owner asked for a fresh start rather than changes to this one. It could still be used for something else, or dropped.

## Files

`python tools/art/make_dark_sky_spindle.py` and `python tools/art/make_dark_sky_miniboss.py` (the Hollow) rebuild the models, textures, glow layers and pictures in `draft/`. `python tools/art/dark_sky_stalking_picture.py` redraws the stalking picture. The renderer draws the Spindle at 0.95.
