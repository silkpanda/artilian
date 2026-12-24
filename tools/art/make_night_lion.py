"""Drafts of the three-eyed night lion pet for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

Two forms, like every other pet: the cub you tame, and the lion it evolves into.

    python tools/art/make_night_lion.py       # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/night-lion.md.
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
from creature_draft import Model, draft  # noqa: E402


def night_lion_cub():
    """About a block tall. Huge head, stubby legs, spikes and tail still too big for it."""
    m = Model("night_lion_cub")
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 8, 1))
    m.cube("body", "hide", (-3.5, 5, -4), (7, 7, 10))
    m.bone("spikes", "body", (0, 12, 1))
    for z, tall in ((-1, 4), (2, 5), (5, 4)):
        for w, lo, hi in ((2, -1, tall // 2), (1, tall // 2, tall)): m.cube("spikes", "bone", (-w / 2, 12 + lo, z - w / 2), (w, hi - lo, w), (-20, 0, 0), (0, 12, z))
    for z in (0, 4):
        for way in (-1, 1): m.cube("spikes", "bone", (3 * way - .5, 11, z), (1, 3, 1), (-20, 0, 45 * way), (3 * way, 11, z))
    m.bone("neck", "body", (0, 10, -4))
    m.bone("mane", "neck", (0, 13, -5))
    m.cube("mane", "mane", (-5.5, 7.5, -6), (11, 11, 3))
    for i in range(12): m.cube("mane", "mane", (-1.5, 17.5, -6), (3, 3 + i % 2, 2), (-14, 0, i * 30), (0, 13, -6))       # first fluff of a mane
    m.bone("head", "neck", (0, 11, -5))
    m.cube("head", "hide", (-5, 8, -12), (10, 10, 7))
    m.cube("head", "muzzle", (-2.5, 8, -14), (5, 4, 2))
    m.cube("head", "nose", (-1, 11, -14.4), (2, 1, 1))
    m.both("head", "cub eye", (.7, 11.6, -12.4), (4, 4, 1))
    m.cube("head", "cub eye", (-1.5, 15.8, -12.4), (3, 3, 1))
    m.both("head", "bone", (1.2, 6.7, -14.3), (1, 2, 1))                               # two little fangs over the lip
    m.both("head", "hide", (2.5, 16.5, -10), (4, 4, 2), (0, 0, -14))
    m.both("head", "mouth", (3.4, 17, -10.3), (2, 2, 1), (0, 0, -14), (4.5, 18.5, -9))
    m.bone("jaw", "head", (0, 8, -11), (8, 0, 0))
    m.cube("jaw", "muzzle", (-2, 7, -13), (4, 1, 3))
    for side, s in (("left", 1), ("right", -1)):
        for end, z in (("front", -3), ("back", 3)):
            m.bone(f"{side}_{end}_leg", "body", (2.5 * s, 6, z + 1))
            m.cube(f"{side}_{end}_leg", "hide", (2.5 * s - 1.5, 1, z), (3, 6, 3))
            m.cube(f"{side}_{end}_leg", "hide", (2.5 * s - 2, 0, z - 2), (4, 2, 5))
            for i in range(3): m.cube(f"{side}_{end}_leg", "bone", (2.5 * s - 1.8 + i * 1.3, .05, z - 2.6), (1, 1, 1))
    parent, z = "body", 5
    for i, (size, length, bend) in enumerate(((5, 4, -14), (4, 4, 22), (3, 4, 26), (2, 3, 20)), 1):
        m.bone(f"tail_{i}", parent, (0, 9, z), (bend, 0, 0))
        m.cube(f"tail_{i}", "hide" if i < 4 else "bone", (-size / 2, 9 - size / 2, z - 1), (size, size, length + 1))
        parent, z = f"tail_{i}", z + length
    m.cube("tail_4", "bone", (-.5, 8.5, z), (1, 1, 2))
    return m


def night_lion_evolved():
    m = Model("night_lion_evolved")
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 22, 2))
    m.cube("body", "hide", (-7, 15, -13), (14, 14, 13))                              # deep chest, narrow waist, strong hips
    m.cube("body", "ribs", (-5, 18, 0), (10, 9, 10))
    m.cube("body", "hide", (-6, 16, 9), (12, 12, 10))
    m.both("body", "hide", (4, 21, -12), (4, 10, 8), (0, 0, 8))                      # shoulder blades stand above the back, like a stalking cat
    m.bone("spikes", "body", (0, 28, 0))
    for z, y, tall in ((-10, 28, 13), (-3, 27, 18), (4, 26, 17), (11, 27, 13), (17, 27, 9)): m.spike("spikes", (0, y, z), tall, 22)
    for z, y, tall in ((-6, 27, 10), (1, 25, 10), (8, 25, 9), (14, 26, 7)):
        for way in (-1, 1): m.spike("spikes", (5 * way, y, z), tall, 22, 52 * way)

    m.bone("neck", "body", (0, 24, -11), (6, 0, 0))
    m.cube("neck", "hide", (-5, 18, -20), (10, 12, 9))
    m.bone("mane", "neck", (0, 24, -15))
    m.cube("mane", "mane", (-8, 15, -19), (16, 19, 4))
    m.cube("mane", "mane", (-9, 14, -15), (18, 18, 5))
    for ring, (z, reach, lean, turn) in enumerate(((-20, 7, 12, 0), (-17, 9, 32, 15), (-13, 8, 50, 0))):   # three ragged rings of tufts
        for i in range(12):
            tall = 6 + (i * 5 + ring * 3) % 4 + (2 if 4 <= i <= 8 else 0)
            m.cube("mane", "mane", (-2.5, 24 + reach - 2, z), (5, tall, 2), (-lean, 0, i * 30 + turn), (0, 24, z))

    m.bone("head", "neck", (0, 25, -20), (4, 0, 0))
    m.cube("head", "hide", (-6, 20, -28), (12, 12, 8))
    m.cube("head", "muzzle", (-4, 20, -33), (8, 5, 5))
    m.cube("head", "hide", (-2, 23, -33), (4, 3, 6), (18, 0, 0), (0, 25, -28))       # nose bridge
    m.cube("head", "nose", (-2, 23, -34), (4, 2, 1))
    m.both("head", "muzzle", (4, 19, -29), (3, 6, 6), (0, 0, 10))                    # cheekbones
    m.both("head", "eye", (1.5, 25.2, -28.6), (4, 3, 1))
    m.both("head", "hide", (1, 28, -29.5), (6, 2, 3), (0, 0, -20), (1, 28, -28))     # heavy, angry brows
    m.cube("head", "eye", (-1.5, 29.5, -28.8), (3, 5, 1))                            # the third eye, standing upright
    m.both("head", "bone", (1.5, 29, -29.2), (1, 6, 2), (0, 0, -8))
    m.both("head", "bone", (2.4, 15.5, -32.6), (1, 5, 1))                            # saber teeth
    m.both("head", "bone", (1, 18.5, -32.8), (1, 2, 1))
    m.both("head", "hide", (4.5, 30, -25), (5, 5, 2), (0, 0, -18))
    m.both("head", "mouth", (5.5, 31, -25.3), (3, 3, 1), (0, 0, -18), (7, 32.5, -24))
    m.bone("jaw", "head", (0, 20, -26), (24, 0, 0))
    m.cube("jaw", "muzzle", (-3, 17, -32), (6, 2, 8))
    m.cube("jaw", "mouth", (-2, 18.6, -31), (4, 1, 7))
    m.both("jaw", "bone", (1.7, 19, -31.6), (1, 2, 1))
    m.cube("jaw", "mane", (-2, 13, -31), (4, 4, 3), (-10, 0, 0))                     # beard

    for side, s in (("left", 1), ("right", -1)):
        def part(bone, mat, x, y, z, w, h, d, s=s): m.cube(bone, mat, (x if s > 0 else -x - w, y, z), (w, h, d))
        m.bone(f"{side}_front_leg", "body", (6 * s, 22, -8), (-6 * s, 0, 0))
        part(f"{side}_front_leg", "hide", 3.5, 11, -11, 5, 13, 7)
        m.bone(f"{side}_front_shin", f"{side}_front_leg", (6 * s, 12, -8), (0, 0, 0))
        part(f"{side}_front_shin", "hide", 4, 2, -10, 4, 10, 5)
        m.bone(f"{side}_back_leg", "body", (6 * s, 22, 14), (7 * s, 0, 0))
        part(f"{side}_back_leg", "hide", 3, 12, 9, 5, 13, 10)
        m.bone(f"{side}_back_shin", f"{side}_back_leg", (6 * s, 13, 17), (0, 0, 0))
        part(f"{side}_back_shin", "hide", 3.5, 2, 14, 4, 12, 5)
        for bone, z in ((f"{side}_front_shin", -13), (f"{side}_back_shin", 11)):
            part(bone, "hide", 3, 0, z, 6, 3, 8)
            for i in range(3): part(bone, "bone", 3.5 + i * 2, 0, z - 2, 1, 2, 3)

    parent, z = "body", 18                                                          # thick tail, thinner at every joint, ending in a bone point
    for i, (size, length, bend) in enumerate(((10, 9, -34), (9, 10, 4), (7, 10, 22), (5, 9, 22), (3, 8, 12)), 1):
        m.bone(f"tail_{i}", parent, (0, 24, z), (bend, 0, 0))
        m.cube(f"tail_{i}", "hide" if i < 5 else "bone", (-size / 2, 24 - size / 2, z - 1), (size, size, length + 1))
        if i in (2, 3, 4): m.spike(f"tail_{i}", (0, 24 + size / 2 - 1, z + length / 2), 7 - i, 40)
        parent, z = f"tail_{i}", z + length
    m.cube("tail_5", "bone", (-.5, 23.5, z - 1), (1, 1, 6))
    return m


if __name__ == "__main__":
    draft(8, "night-lion", [(night_lion_cub(), .8, "Cub"), (night_lion_evolved(), .6, "Evolved")])
