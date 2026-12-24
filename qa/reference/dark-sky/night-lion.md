# The night lion (placeholder name): pet silhouette spec

From a kid's description on 2026-12-24. There is no drawing. **It is a pet.** The pictures are an agent's drafts and nobody has approved them yet.

| Form | Picture | Size in the game |
|---|---|---|
| Cub, the one you tame | `draft/8-night-lion-cub.png` | 1.1 blocks tall, 1.7 long |
| Evolved | `draft/9-night-lion-evolved.png` | 1.7 blocks tall, 3.7 long |

`draft/10-night-lion-sizes.png` shows both next to a player.

## What the kid said

- Four legs, no arms.
- Three eyes.
- Spikes on his back.
- A thick, long, pointed tail.
- A carnivore with a feline-like head. Think lion.

Both forms have all five. Everything below was added by the agent and can change.

## Art brief

- **Cub:** huge head, big round pupils, baby fangs over the lip, a first fluff of mane, stubby legs, three small spikes in a row and two pairs at the sides.
- **Evolved:** a stalking big cat. Head low, shoulder blades above the back, a ragged mane like a dark sun, tall spikes, saber teeth, slit pupils, a tail as thick as the hips that tapers to a bone point.
- **Colors, both forms:** ash-black hide, an almost black mane, a paler muzzle, bone spikes and claws, amber eyes to match the Watcher Lantern. No red, because red belongs to the red rain.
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
