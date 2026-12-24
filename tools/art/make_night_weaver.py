"""Drafts of the night weaver pet for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

A person from the waist up, a spider from the waist down. Two forms, like every other pet.

    python tools/art/make_night_weaver.py     # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/night-weaver.md.
"""

import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from creature_draft import Model, draft  # noqa: E402

THIN = ((2, 3, -1, .4), (2, 2, .4, .72), (1, 1, .72, 1))
SMALL = ((2, 2, -1, .5), (1, 1, .5, 1))         # a spike in two steps, for the little one


def legs(m, x, y, spread, thigh, up, thick, turns):
    """Four legs a side: a thigh that rises to a high knee, and a shin that comes down to a bone point on the ground."""
    knee = y + thigh * math.sin(math.radians(up))
    shin = round(knee / math.sin(math.radians(78)))
    for side, s in (("left", 1), ("right", -1)):
        for i, turn in enumerate(turns, 1):
            z = (i - 2.5) * spread
            def part(bone, mat, start, length, w, s=s, z=z): m.cube(bone, mat, (start if s > 0 else -start - length, y - w / 2, z - w / 2), (length, w, w))
            hip, low = f"{side}_leg_{i}", f"{side}_shin_{i}"
            m.bone(f"{hip}_turn", "root", (x * s, y, z), (0, turn * s, 0))
            m.bone(hip, f"{hip}_turn", (x * s, y, z), (0, 0, -up * s))
            part(hip, "shell", x - 1, thigh + 1, thick)
            m.bone(low, hip, ((x + thigh) * s, y, z), (0, 0, (up + 78) * s))
            part(low, "band", x + thigh - thick / 2, thick, thick + 1)                      # pale knee
            part(low, "shell", x + thigh, round(shin * .55), thick)
            part(low, "band", x + thigh + round(shin * .55), shin - round(shin * .55) - 3, max(1, thick - 1))
            part(low, "bone", x + thigh + shin - 3, 3, 1)


def night_weaver_hatchling():
    """About a block tall. Mostly head and eyes, arms up to be carried."""
    m = Model("night_weaver_hatchling")
    m.bone("root", None, (0, 0, 0))
    m.cube("root", "shell", (-3, 4, -3), (6, 3, 7))
    legs(m, 3, 5.5, 1.8, 5, 32, 1, (-48, -16, 16, 48))
    m.bone("torso", "root", (0, 7, 0))
    m.cube("torso", "shell", (-2, 6, -1.5), (4, 4, 3))                                 # a person's waist, chest and arms
    m.cube("torso", "shell", (-3.5, 9.5, -2), (7, 5, 4))
    m.cube("torso", "band", (-2.5, 10.5, -2.5), (5, 3, 1))
    m.cube("torso", "band", (-1.5, 7.5, -2), (3, 1, 1))
    m.bone("spikes", "torso", (0, 12, 2))
    for y, tall, lean in ((13, 6, 48), (10.5, 6, 64), (8, 4, 80)): m.spike("spikes", (0, y, 1.5), tall, lean, 0, SMALL)
    for way in (-1, 1): m.spike("spikes", (2.8 * way, 12, 1.5), 4, 55, 40 * way, SMALL)
    for side, s in (("left", 1), ("right", -1)):
        def part(bone, mat, x, y, z, w, h, d, s=s): m.cube(bone, mat, (x if s > 0 else -x - w, y, z), (w, h, d))
        m.bone(f"{side}_arm", "torso", (4 * s, 13.5, 0), (-20, 0, -48 * s))
        part(f"{side}_arm", "shell", 3.2, 8.5, -1, 2, 6, 2)
        m.bone(f"{side}_forearm", f"{side}_arm", (4.2 * s, 9, 0), (-95, 0, 0))
        part(f"{side}_forearm", "band", 3, 7.6, -1.3, 3, 1, 3)
        part(f"{side}_forearm", "shell", 3.2, 4.5, -1, 2, 4, 2)
        for i in range(3): part(f"{side}_forearm", "bone", 2.7 + i * 1.1, 2.8, -.5, 1, 2, 1)
    m.bone("head", "torso", (0, 14, 0))
    m.cube("head", "shell", (-5.5, 14.5, -5.5), (11, 8, 8))
    m.cube("head", "shell", (-4.5, 15.5, 1.5), (9, 6, 3))
    m.both("head", "spider eye", (.7, 15.6, -6), (4, 4, 1))                            # eight eyes: two big, six small
    m.both("head", "spider eye", (5, 17.6, -5.2), (1, 2, 2))
    m.both("head", "spider eye", (.4, 20.2, -5.9), (2, 2, 1))
    m.both("head", "spider eye", (3, 20.4, -5.8), (2, 2, 1))
    m.both("head", "band", (.2, 13.2, -6.6), (2, 3, 2))                                # the jaws the fangs hang from
    m.both("head", "bone", (.8, 11.6, -6.4), (1, 2, 1))
    return m


def night_weaver_evolved():
    m = Model("night_weaver_evolved")
    m.bone("root", None, (0, 0, 0))
    m.cube("root", "shell", (-5, 14, -5), (10, 5, 11))
    m.cube("root", "shell", (-4, 15, 5), (8, 5, 4))
    m.spike("root", (0, 19, 7), 7, 60)
    legs(m, 5, 16, 3, 13, 42, 3, (-58, -20, 17, 50))
    m.bone("torso", "root", (0, 19, 0), (3, 0, 0))
    m.cube("torso", "shell", (-3.5, 18, -2.5), (7, 7, 5))
    for i in range(2): m.cube("torso", "band", (-2.5, 19.5 + i * 2.7, -3), (5, 2, 1))
    m.cube("torso", "shell", (-6.5, 25, -4), (13, 9, 8))
    m.both("torso", "band", (.5, 28, -4.9), (5, 5, 2), (0, 0, 6))                      # chest plates
    m.both("torso", "band", (1, 25.4, -4.5), (4, 2, 1))
    m.bone("spikes", "torso", (0, 30, 4))
    for y, tall, lean in ((34, 15, 32), (29.5, 17, 52), (24.5, 13, 68), (20, 8, 82)): m.spike("spikes", (0, y, 3 if y > 24 else 1.5), tall, lean, 0, THIN)
    for y, tall, lean in ((32, 11, 44), (26.5, 9, 66)):
        for way in (-1, 1): m.spike("spikes", (5 * way, y, 3), tall, lean, 45 * way, THIN)
    for side, s in (("left", 1), ("right", -1)):
        def part(bone, mat, x, y, z, w, h, d, s=s): m.cube(bone, mat, (x if s > 0 else -x - w, y, z), (w, h, d))
        arm, fore = f"{side}_arm", f"{side}_forearm"
        m.bone(arm, "torso", (8 * s, 32, 0), (-22, 0, -40 * s))
        part(arm, "shell", 5.5, 29.5, -3.5, 6, 6, 7)
        part(arm, "band", 6, 34.5, -3, 5, 2, 6)
        m.spike(arm, (9 * s, 35.5, 0), 6, 20, 40 * s, ((2, 3, -1, .5), (1, 1, .5, 1)))
        part(arm, "shell", 6.5, 21, -2, 4, 10, 4)
        m.bone(fore, arm, (8.5 * s, 22, 0), (-92, 0, 30 * s))
        part(fore, "band", 6, 20, -2.5, 5, 3, 5)
        part(fore, "shell", 6, 11, -2.5, 5, 10, 5)
        part(fore, "bone", 8, 13, 2, 1, 7, 3)                                         # blade along the forearm
        part(fore, "shell", 5.5, 8, -2, 6, 4, 4)
        for i in range(3): part(fore, "bone", 5.6 + i * 2.1, 4, -1.5, 1, 5, 2)
        part(fore, "bone", 4.6, 7, -2.5, 1, 4, 1)
    m.bone("neck", "torso", (0, 34, -1))
    m.cube("neck", "shell", (-2.5, 33, -3.5), (5, 6, 5))
    m.bone("head", "neck", (0, 39, -2), (3, 0, 0))
    m.cube("head", "shell", (-6.5, 37, -11), (13, 10, 10))
    m.cube("head", "shell", (-5.5, 39, -2), (11, 9, 5))
    m.cube("head", "band", (-1, 46.5, -10), (2, 1, 11))                               # ridge over the skull
    m.both("head", "spider eye", (.8, 38.4, -11.6), (4, 4, 1))                         # eight eyes
    m.both("head", "spider eye", (5.4, 40, -10.8), (2, 3, 2))
    m.both("head", "spider eye", (.6, 44.2, -11.4), (2, 2, 1))
    m.both("head", "spider eye", (3.6, 44.4, -11.3), (2, 2, 1))
    m.both("head", "shell", (.4, 42.4, -12.4), (6, 1, 3), (0, 0, -14), (0, 42.4, -11)) # angry ridge between the rows
    m.bone("jaws", "head", (0, 38, -10), (-6, 0, 0))
    m.both("jaws", "band", (.3, 34.5, -12.6), (3, 4, 3))
    m.both("jaws", "bone", (.9, 31.5, -12.2), (2, 3, 2), (0, 0, 8))
    m.both("jaws", "bone", (1.2, 29, -11.8), (1, 3, 1), (0, 0, 8), (1.9, 33, -11.2))
    m.both("jaws", "shell", (4.2, 34, -12), (2, 4, 2), (-20, 0, -14))                  # feelers either side of the mouth
    return m


if __name__ == "__main__":
    draft(11, "night-weaver", [(night_weaver_hatchling(), .8, "Hatchling"), (night_weaver_evolved(), .62, "Evolved")])
