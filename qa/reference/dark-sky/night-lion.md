# The night lion (placeholder name): pet silhouette spec

From a kid's description on 2026-12-24. There is no drawing. **It is a pet.** The pictures are an agent's drafts and nobody has approved them yet.

| Form | Picture | Size in the game |
|---|---|---|
| Cub, the one you tame | `draft/8-night-lion-cub.png` | 1.1 blocks tall, 1.7 long |
| Evolved | `draft/9-night-lion-evolved.png` | 1.7 blocks tall, 3.7 long |

`draft/10-night-lion-sizes.png` shows both next to a player.

## Sculpted version of the evolved form

The owner said the drafts were too blocky and not sculpted in Blockbench. He was right: they were typed in as boxes. The evolved form has been redone and is **waiting for his yes or no**. The cub has not been redone.

- Pictures: `draft/14-night-lion-sculpted.png`, and old against new in `draft/15-night-lion-before-after.png`.
- Made by `python tools/art/sculpt_night_lion.py`. Blockbench builds and exports it. Set `ASSET_PIPELINE` if the asset pipeline is not next to this repo. The `.bbmodel` is in `draft/creatures/sculpted/`.
- How it gets round: each body part is a row of ovals made of nested boxes, horns are short turned pieces along a curve, and the mane and ears are flat sheets with the outline cut out of the texture, like the Sunsteel armor.
- It has 525 boxes and sheets. The heaviest model in the mod today, the mech, has 211. Its effect on frame rate has not been measured.
- Blockbench reports 0 errors and 1,526 warnings, nearly all of them for parts that overlap, which this method does on purpose. A small speckled patch still shows beside the left eye in the preview.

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

`python tools/art/make_night_lion.py` rebuilds the models, textures, glow layers and pictures in `draft/`. No animations yet. Nothing is in the mod. The models are larger than the sizes above, so the renderer draws the cub at 0.8 and the evolved form at 0.6.
