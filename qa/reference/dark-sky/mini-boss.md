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
| hang_left, hang_right | 6.0, loops | Upside down on the back of the trunk. Hands, then the face, and then the head turns right way up while the body stays where it is |
| wave_left, wave_right | 6.0, loops | One long hand comes out and waves, much too slowly. It stops, and an eye comes out to look |
| rise | 6.0, loops | On all fours behind something low. Fingers hook over the top, then three eyes come up over the edge |
| hide_, hang_hide_ and wave_hide_ (each left and right), rise_hide | 0.5 | The quick way out of each one. The face is gone at once, and the fingers go after it |

**How it hunts, a kid's idea:** it hides at the edges of your view, peeks out from behind things, and disappears if you look at it too long. It never just stands in the open. The kid also asked for more than one way to hide, so there are four. `draft/43-spindle-hiding-places.gif` shows them side by side, and `draft/42-spindle-stalking.gif` shows two of them through the player's eyes, zooming in for a better look. These are drawings: none of this is in the game yet, and it needs Java.

**Numbers to start from, proposed by the agent:**

- **Where:** it picks something to hide behind that is 35 to 50 degrees to the side of where you are looking, about 13 blocks away the first time. With nothing to hide behind, it does not show up.
- **Which way it hides** depends on the cover, and it does not use the same one twice in a row:
  - peek and wave: at least one block wide and 6 tall, with open air on the side it leans out of. The realm's tree trunks are 5 to 8 tall, so most will do. House corners and crypt walls count too.
  - hang: the same, but 7 tall.
  - rise: 2 blocks tall and at least 3 wide, such as a low wall or a step in the ground. A lone gravestone is too small.
- **Where it stands for rise:** 4 blocks behind the middle of the wall, because it is lying down with its head toward you.
- **How it stands for the others:** crouched, facing you, 1.35 blocks behind the middle of the trunk, on the straight line from you through the trunk. From there one block hides all of it, apart from a few pixels of elbow. When you see the trunk corner on, it is wider, so it steps about 0.15 blocks toward the side it leans out of.
- **Leaving:** "looking at it" means it is within 12 degrees of the crosshair with the face showing. After 1.5 seconds it hides, and when the hide move ends it is really gone, so walking round the tree finds nobody. If you look away sooner, it stays.
- **Coming back:** 2 seconds later, behind something on your other side, about 3 blocks closer.
- **Two players:** either one looking counts, and it hides from the nearest. The other may see it from the side.
- **No boss bar** while it hides, because the bar would give it away.

**How the fight starts, agreed with the family on 2026-12-24:** the third time it vanishes, it stops hiding, steps out, screams (the telegraph clip) and the fight begins. From then on looking at it is safe.

This replaces the agent's earlier idea that it hunts by sound.

**Its name:** the kids pick it.

## The Hollow (placeholder name): an earlier idea, kept as it was

`draft/25-hollow-closed.png`, `draft/26-hollow-open.png`, `draft/27-hollow-sizes.png`. The agent's own take on "like the Warden, only bigger and scarier", made before the rest of the list arrived: a hulk with a blank face that splits open and a lit hallway behind its ribs. It does not follow the kid's list. The owner asked for a fresh start rather than changes to this one. It could still be used for something else, or dropped.

## Files

`python tools/art/make_dark_sky_spindle.py` and `python tools/art/make_dark_sky_miniboss.py` (the Hollow) rebuild the models, textures, glow layers and pictures in `draft/`. `python tools/art/dark_sky_stalking_picture.py` redraws the stalking picture. The renderer draws the Spindle at 0.95.
