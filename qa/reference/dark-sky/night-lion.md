# The night lion (placeholder name): pet silhouette spec

From a kid's description on 2026-12-24. There is no drawing. **It is a pet.** The pictures are an agent's drafts. The kid likes the evolved form's look; the owner has not approved shipping either form.

| Form | Picture | Size in the game |
|---|---|---|
| Cub, the one you tame | `draft/8-night-lion-cub.png` | 1.1 blocks tall, 1.8 long |
| Evolved | `draft/9-night-lion-evolved.png` | 1.6 blocks tall, 3.7 long |

`draft/10-night-lion-sizes.png` shows both next to a player.

## How it is made

The first drafts were typed in as boxes. The owner found them too blocky, so the evolved form was sculpted again in Blockbench, and on 2026-12-24 the kid who asked for this pet chose the rounded one. The cub now matches it; nobody has said yes or no to the cub yet.

- Each body part is a row of ovals made of nested boxes, horns are short turned pieces along a curve, and the mane and ears are flat sheets with the outline cut out of the texture, like the Sunsteel armor.
- The cub has 221 boxes and sheets, the evolved form 525. The heaviest model in the mod today, the mech, has 211. The effect on frame rate has not been measured.
- Blockbench reports 0 errors on both. Its warnings are nearly all for parts that overlap, which this method does on purpose.

## How it moves

Each form has the four clips every pet in the mod plays, under the same names for both forms: `animation.night_lion.idle`, `.walk`, `.sit` and `.attack`. They are written in `tools/art/night_lion_moves.py`, keyed and exported by Blockbench into `draft/creatures/*.animation.json`, and drawn from those files into `draft/14-night-lion-cub-moves.gif` and `draft/15-night-lion-evolved-moves.gif`. Planted feet are solved, so they do not skate or sink. Blockbench's animation checks report 0 errors and 0 warnings. **Not yet seen in Minecraft.** Walking speed has to be matched to the walk clip there.

- **Cub:** tilts its head and wags its tail; trots with flapping ears; plops down with its back legs out; hops and chomps.
- **Evolved:** looks slowly from side to side; stalks one paw at a time; sits like a cat with its tail curled; drops back and strikes with the right paw.

## What the kid said

- Four legs, no arms.
- Three eyes.
- Spikes on his back.
- A thick, long, pointed tail.
- A carnivore with a feline-like head. Think lion.
- Red eyes (added later the same day).

Both forms have all six. Everything below was added by the agent and can change.

## Art brief

- **Cub:** huge head, big round pupils, baby fangs over the lip, a first fluff of mane, stubby legs, three small spikes in a row and two pairs at the sides.
- **Evolved:** a stalking big cat. Head low, shoulder blades above the back, a ragged mane like a dark sun, tall spikes, saber teeth, slit pupils, a tail as thick as the hips that tapers to a bone point.
- **Colors, both forms:** ash-black hide, an almost black mane, a paler muzzle, bone spikes and claws, **red eyes, as the kid asked**. No other red, because red belongs to the red rain.
- **Glow, both forms:** the three eyes.

## Proposed, not decided

- **Evolving:** the same rule as every other pet: level 10, friendship 50, an Evolution Stone.
- **The third eye:** half shut when calm, wide open and brighter when it uses its special move.
- **Food:** meat only.
- **Riding:** not planned. Only the dragons can be ridden today.
- **Its name, and the evolved name:** the kid picks them.

It faints and never dies, like every pet.

## Files

`python tools/art/make_night_lion.py` rebuilds the models, textures, glow layers and pictures in `draft/`, through Blockbench. The `.bbmodel` files are in `draft/creatures/`. Set `ASSET_PIPELINE` if the asset pipeline is not next to this repo. Nothing is in the mod. The models are larger than the sizes above, so the renderer draws the cub at 0.8 and the evolved form at 0.6.
