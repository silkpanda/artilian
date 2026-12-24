# The night weaver (placeholder name): pet silhouette spec

From a kid's description on 2026-12-24. There is no drawing. **It is a pet.** The pictures are an agent's drafts and nobody has approved them yet.

| Form | Picture | Size in the game |
|---|---|---|
| Hatchling, the one you tame | `draft/11-night-weaver-hatchling.png` | 1.2 blocks tall |
| Evolved | `draft/12-night-weaver-evolved.png` | 1.9 blocks tall |

`draft/13-night-weaver-sizes.png` shows both next to a player.

## How it is made

Both forms were sculpted again in Blockbench on 2026-12-24, the same way as the night lion (see `night-lion.md`). Nobody has said yes or no to them yet. The hatchling has 278 boxes and sheets, the evolved form 510. The effect on frame rate has not been measured. Blockbench reports 0 errors on both; its warnings are nearly all for parts that overlap on purpose.

## What the kid said

- Eight legs and two arms.
- A humanoid body.
- Spikes on his back.
- A spider-like head with eight eyes and fangs.

Both forms have all of it. Everything below was added by the agent and can change.

## Art brief

- **Silhouette:** a person from the waist up, a spider from the waist down. Eight high-kneed legs fan out from the hips. There is no big round spider belly, because the kid asked for a humanoid body.
- **Hatchling:** big head, big round pupils, short arms held up, small spikes and fangs.
- **Evolved:** broad chest and shoulders, plated belly, clawed hands, a bone blade along each forearm, long fangs, an angry ridge over the main eyes, a fan of tall spikes down the spine.
- **Eyes, both forms:** two large ones in front, four small ones in a row above, one on each side of the head.
- **Colors, both forms:** blue-black shell, ash-brown bands at the joints, bone spikes, fangs and claws, cold white eyes like the lightning. The night lion's eyes are red, so the two pets look different in the dark. No red, because red belongs to the red rain.
- **Glow, both forms:** the eight eyes.

## Proposed, not decided

- **Evolving:** the same rule as every other pet: level 10, friendship 50, an Evolution Stone.
- **Special move:** a web that holds an enemy still for a moment. It never catches players or pets.
- **Its name, and the evolved name:** the kid picks them.

It faints and never dies, like every pet.

## Files

`python tools/art/make_night_weaver.py` rebuilds the models, textures, glow layers and pictures in `draft/`. The code it shares with the night lion is in `tools/art/creature_sculpt.py` and `tools/art/creature_draft.py`. No animations yet. Nothing is in the mod. The models are larger than the sizes above, so the renderer draws the hatchling at 0.8 and the evolved form at 0.62.
