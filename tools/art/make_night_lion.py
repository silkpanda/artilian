"""The three-eyed night lion pet for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

Two forms, like every other pet: the cub you tame, and the lion it evolves into. Both are sculpted from rounded forms and built in Blockbench.

    python tools/art/make_night_lion.py       # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/night-lion.md.
"""

import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import EYES, MANE, MOUTH, MUZZLE, draft  # noqa: E402
from creature_sculpt import PX, Sculpt, locks  # noqa: E402
from night_lion_moves import cub_moves, lion_moves  # noqa: E402

COAT = [(20, 20, 24), (28, 28, 33), (37, 37, 43), (48, 48, 54), (60, 60, 66), (75, 74, 79), (92, 90, 93), (112, 109, 109)]
RUFF = [(8, 8, 10), (14, 13, 16), (22, 21, 24), (32, 30, 33), (45, 42, 43), (62, 57, 55), (84, 77, 71)]


def eye(m, bone, x, y, z, w, h, upright=False):
    """An almond eye with a slit pupil. Its corners are cut away, so it is not a square."""
    def draw(cols, rows):
        yy, xx = np.mgrid[:rows, :cols]
        a, b = (xx + .5 - cols / 2) / (cols / 2), (yy + .5 - rows / 2) / (rows / 2)
        shape = (np.abs(a) ** 1.6 + np.abs(b) ** 2.2 if not upright else np.abs(a) ** 2.2 + np.abs(b) ** 1.6) <= 1.02
        colors = np.array(EYES, np.uint8)
        out = np.zeros((rows, cols, 4), np.uint8)
        out[..., :3] = colors[np.clip(((.92 - .32 * (b + 1) - .12 * a * a) * 6).astype(int), 1, 5)]
        out[..., 3] = shape * 255
        pupil = (np.abs(xx + .5 - cols / 2) < 1) & (np.abs(b) < .82)
        out[pupil & shape, :3] = (6, 5, 5)
        out[rows // 4, cols // 4, :3] = (255, 255, 246)
        return out, shape & ~pupil
    cols, rows = round(w * PX), round(h * PX)
    pic = draw(cols, rows)
    m.box(bone, (x - w / 2, y - h / 2, z), (x + w / 2, y + h / 2, z), pic, skip=("east", "west", "up", "down", "south"))


def ear(cols, rows):
    yy, xx = np.mgrid[:rows, :cols]
    a, b = (xx + .5 - cols / 2) / (cols / 2), 1 - (yy + .5) / rows
    r = np.hypot(a, np.maximum(0, b - .45) / .55)
    out = np.zeros((rows, cols, 4), np.uint8)
    out[..., :3] = np.array(COAT, np.uint8)[np.clip((3 + 3 * r - 2 * (b < .3)).astype(int), 0, 7)]
    inner = r < .58
    out[inner, :3] = np.array(MOUTH, np.uint8)[np.clip((b[inner] * 5).astype(int), 0, 5)]
    out[..., 3] = (r <= 1) * 255
    return out


def night_lion_cub():
    """About a block tall. Huge head, stubby legs, spikes and tail still too big for it."""
    m = Sculpt("night_lion_cub", 256)
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 8, 1))
    m.loft("body", "z", [(-5, 0, 8.6, 2.6, 2.8), (-2.5, 0, 8.6, 3.7, 3.7), (1, 0, 8.7, 3.6, 3.6), (4, 0, 8.8, 3.6, 3.7), (6.5, 0, 9, 2.4, 2.6)], COAT, step=2.2)
    m.bone("spikes", "body", (0, 12, 1))
    for z, tall in ((-1.5, 4.5), (1.5, 5.5), (4.5, 4)): m.horn("spikes", ((0, 11.3, z), (0, 12 + tall * .6, z), (0, 12 + tall, z + 2.4)), .95, art.BONE, parts=4)
    for z in (0, 3.6):
        for s in (-1, 1): m.horn("spikes", ((2.2 * s, 11, z), (3.6 * s, 13, z), (4.6 * s, 14, z + 2)), .65, art.BONE, parts=3)
    m.bone("neck", "body", (0, 10, -4))
    m.bone("mane", "neck", (0, 13, -5))
    m.loft("mane", "z", [(-6.5, 0, 13, 4.6, 4.6), (-3, 0, 12, 4.2, 4.2)], RUFF, light=-.12)
    for ring, (z, start, long, lean, count) in enumerate(((-6.6, 4.2, 3.6, 12, 12), (-5, 4.2, 4.2, 38, 11))):                    # first fluff of a mane
        for i in range(count): m.sheet_xy("mane", 0, 13 + start, z, 4, long, locks(RUFF[ring % 2:], 3, ring * 50 + i, .3 * (-1) ** i), (lean, 0, (i + ring / 2) * 360 / count), (0, 13, z))
    m.bone("head", "neck", (0, 11, -5))
    m.loft("head", "z", [(-13, 0, 13, 3.9, 3.7), (-12, 0, 13.1, 4.9, 4.6), (-9, 0, 13.3, 5.7, 5.3), (-5, 0, 13, 4.8, 4.6)], COAT, step=1.5, light=.04, fine=True)
    m.loft("head", "z", [(-15.4, 0, 10, 1.6, 1.1), (-14, 0, 10, 2.4, 1.8), (-11, 0, 10.2, 2.9, 2.2)], MUZZLE, step=1.1, detail=.7, light=.05)
    m.loft("head", "z", [(-15.8, 0, 11.1, .8, .5), (-14.6, 0, 11.1, 1.1, .7)], MANE, step=.6, light=.1)

    def face(side, s):
        m.orb("head", 2.5 * s, 13.5, -12.9, 2, EYES, COAT[0], pupil=.56)                                                # big round pupils: it likes you
        m.loft("head", "z", [(-13, 3.7 * s, 10.4, 1, 1.2), (-10.5, 3.9 * s, 10.6, 1.7, 1.9), (-8, 3.6 * s, 11, 1.4, 1.9)], COAT, step=1.6, light=.1)     # chubby cheek
        m.horn("head", ((1.3 * s, 9.2, -14.6), (1.4 * s, 7.8, -15), (1.2 * s, 6.8, -14.5)), .42, art.BONE, parts=3)
        m.bone(f"{side}_ear", "head", (3.6 * s, 16.5, -9), (6, 10 * s, -20 * s))
        for k, dz in enumerate((-.5, 0, .5)): m.sheet_xy(f"{side}_ear", 3.8 * s, 16, -9 + dz, 5 - .5 * (k != 1), 5 - .5 * (k != 1), ear)
    m.both(face)
    m.orb("head", 0, 17, -13.1, 1.25, EYES, COAT[0], pupil=.5)
    m.bone("jaw", "head", (0, 8.6, -11), (6, 0, 0))
    m.loft("jaw", "z", [(-14.4, 0, 8.1, 1.2, .5), (-11, 0, 8.4, 1.9, .8)], MUZZLE, step=1.4, detail=.7, light=-.06)

    def limbs(side, s):
        for end, z in (("front", -2), ("back", 4)):
            leg = f"{side}_{end}_leg"
            m.bone(leg, "body", (2.4 * s, 6.5, z))
            m.loft(leg, "y", [(1.5, 2.5 * s, z, 1.5, 1.5), (4, 2.5 * s, z, 1.8, 2), (7.5, 2.2 * s, z, 1.8, 2.5)], COAT, step=2, light=.03)
            paw = f"{side}_{end}_paw"
            m.bone(paw, leg, (2.6 * s, 1.5, z)); m.feet[paw] = (2.6 * s, 1.5, z)
            m.loft(paw, "z", [(z - 3, 2.6 * s, 1, 1.5, .9), (z - 1.5, 2.6 * s, 1.2, 2, 1.2), (z + 1.6, 2.6 * s, 1.1, 1.6, 1.1)], COAT, step=1.5, light=.1)
            for k in (-1, 0, 1): m.loft(paw, "z", [(z - 3.7, (2.6 + k * 1.05) * s, .5, .25, .25), (z - 2.4, (2.6 + k * 1.05) * s, .7, .4, .45)], art.BONE, step=1.3)
    m.both(limbs)
    parent, z = "body", 5.5
    for i, ((r0, r1), long, bend) in enumerate(zip(((2.7, 2.3), (2.3, 1.9), (1.9, 1.2), (1.2, .3)), (4, 4, 4, 5), (14, -22, -26, -18), strict=True), 1):
        m.bone(f"tail_{i}", parent, (0, 9.2, z), (bend, 0, 0))
        m.loft(f"tail_{i}", "z", [(z - 1, 0, 9.2, r0 * .94, r0 * .94), (z + .5, 0, 9.2, r0, r0), (z + long, 0, 9.2, r1, r1)], COAT if i < 4 else art.BONE, step=1.6, soft=.34 if i < 4 else .45)
        parent, z = f"tail_{i}", z + long
    return m


def night_lion_evolved():
    m = Sculpt("night_lion_evolved")
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 22, 2))
    ribs = lambda p: -.16 * ((p[..., 2] % 3 < 1) & (p[..., 2] > -3) & (p[..., 2] < 9) & (p[..., 1] < 25) & (p[..., 1] > 18))
    m.loft("body", "z", [(-15, 0, 23, 4.5, 5.5), (-11, 0, 22, 6.6, 7.8), (-6, 0, 21.6, 6.9, 7.8), (0, 0, 22.2, 5.8, 6.2), (5, 0, 23, 4.8, 4.8),
                         (10, 0, 23, 5.4, 5.6), (15, 0, 23, 5.6, 5.9), (19, 0, 23.6, 4.2, 4.6)], COAT, step=3, extra=ribs)

    def limbs(side, s):
        m.loft("body", "y", [(14, 5.6 * s, -8, 2, 3.6), (19, 6 * s, -8, 3.2, 5.2), (25, 5.2 * s, -7.4, 3, 4.8), (30, 3.6 * s, -6.6, 1.6, 2.8)], COAT, light=.05)   # shoulder
        m.bone(f"{side}_front_leg", "body", (6 * s, 21, -8), (-5, 0, 0))
        m.loft(f"{side}_front_leg", "y", [(11, 6.2 * s, -8, 2.2, 2.5), (15, 6.2 * s, -8, 2.8, 3.5), (20, 6 * s, -8, 2.8, 4.2)], COAT)
        m.bone(f"{side}_front_shin", f"{side}_front_leg", (6.2 * s, 12, -8), (5, 0, 0))
        m.loft(f"{side}_front_shin", "y", [(2, 6.2 * s, -9, 2, 2.3), (6, 6.2 * s, -8.6, 1.8, 2), (12, 6.2 * s, -8, 2.2, 2.6)], COAT)
        m.bone(f"{side}_back_leg", "body", (5.6 * s, 22, 14), (6, 0, 0))
        m.loft(f"{side}_back_leg", "y", [(10.5, 5.8 * s, 14, 1.9, 2.6), (15, 5.8 * s, 13.4, 3, 4.8), (20, 5.4 * s, 13.6, 3.4, 6), (26, 4.2 * s, 14, 2.4, 4)], COAT, light=.04)
        m.bone(f"{side}_back_shin", f"{side}_back_leg", (5.8 * s, 12, 15), (-6, 0, 0))
        m.loft(f"{side}_back_shin", "y", [(2, 5.8 * s, 15.6, 1.8, 2.2), (6, 5.8 * s, 17, 1.6, 2), (9, 5.8 * s, 16.8, 1.8, 2.6), (13, 5.8 * s, 14.4, 2.1, 3)], COAT)
        for bone, z, x in ((f"{side}_front_shin", -9, 6.2 * s), (f"{side}_back_shin", 14.6, 5.8 * s)):
            paw = bone.replace("shin", "paw")
            m.bone(paw, bone, (x, 2.5, z)); m.feet[paw] = (x, 2.5, z); bone = paw
            m.loft(bone, "z", [(z - 4.5, x, 1.3, 2.4, 1.3), (z - 2, x, 1.8, 2.9, 1.8), (z + 2.5, x, 1.5, 2.2, 1.5)], COAT, step=2.3, light=.06)
            for k in (-1, 0, 1):
                tx, tz = x + k * 1.9, z - 5 - .5 * (k == 0)
                m.loft(bone, "z", [(tz - 1.5, tx, 1, .7, .8), (tz, tx, 1.2, 1, 1.2), (tz + 1.5, tx, 1.2, 1, 1.1)], COAT, step=1.5, light=.12)
                m.loft(bone, "z", [(tz - 3.5, tx, .4, .3, .3), (tz - 1, tx, 1, .5, .6)], art.BONE, step=1.2)
    m.both(limbs)

    m.bone("spikes", "body", (0, 28, 0))
    for z, y, tall, wide in ((-9, 28, 10, 1.5), (-3, 27, 15, 1.9), (3.5, 27, 15, 1.9), (10, 27.5, 11, 1.6), (16, 28, 7, 1.2)): m.horn("spikes", ((0, y - 2, z), (0, y + tall * .6, z + tall * .05), (0, y + tall, z + tall * .65)), wide, art.BONE, 1.5)
    for z, y, tall in ((-5, 27, 7), (1, 26, 7), (7, 26, 6), (13, 27, 5)):
        for s in (-1, 1): m.horn("spikes", ((3 * s, y - 1.5, z), (5.5 * s, y + tall * .5, z + .5), (7 * s, y + tall * .9, z + 4)), 1.1, art.BONE, parts=4)

    m.bone("neck", "body", (0, 24, -11))
    m.loft("neck", "z", [(-21, 0, 25, 5.8, 6), (-17, 0, 24.5, 7.4, 8), (-12, 0, 23.5, 7.6, 8.6), (-8, 0, 23.5, 6.4, 7.4)], RUFF, light=-.12)
    m.bone("mane", "neck", (0, 25, -15))
    for ring, (z, start, long, lean, count) in enumerate(((-21.4, 4.6, 7.5, 8, 14), (-19, 5.6, 9.5, 24, 14), (-15.5, 6.4, 11, 42, 13), (-11.5, 6.2, 11, 60, 12))):
        for i in range(count):
            deg = (i + ring % 2 / 2) * 360 / count
            more = 1 + .28 * max(0, -np.cos(np.radians(deg)))                                      # longer under the chin
            m.sheet_xy("mane", 0, 25 + start, z, 6.5 + ring * .6, long * more, locks(RUFF[ring % 2:], 3, ring * 50 + i, .3 * (-1) ** i), (lean, 0, deg), (0, 25, z))

    m.bone("head", "neck", (0, 25, -20), (-4, 0, 0))
    m.loft("head", "z", [(-30, 0, 26, 3.6, 3.8), (-28.5, 0, 26.2, 5, 5.2), (-25.5, 0, 26.6, 6, 6.2), (-20, 0, 26, 5.8, 5.8)], COAT, step=1.6, light=.04)
    m.loft("head", "z", [(-35.5, 0, 22.8, 2.2, 1.6), (-34, 0, 22.7, 3.3, 2.5), (-31, 0, 22.9, 3.8, 2.9), (-28, 0, 23.4, 4, 3.4)], MUZZLE, step=1.4, detail=.7)
    m.loft("head", "z", [(-35, 0, 24.6, 1.5, .8), (-32, 0, 25.6, 1.8, 1.3), (-28.5, 0, 27.4, 2.2, 1.6)], COAT, step=1.3, light=.12)
    m.loft("head", "z", [(-36, 0, 24.5, 1.3, .7), (-34.8, 0, 24.5, 1.7, 1)], MANE, step=.7, light=.1)

    def face(side, s):
        m.loft("head", "z", [(-31, 4 * s, 22.6, 1.4, 1.8), (-28.5, 4.6 * s, 22.8, 2.2, 2.7), (-24, 5 * s, 23.4, 1.9, 3)], COAT, step=1.6, light=.08)          # cheek
        m.loft("head", "z", [(-34.6, 1.7 * s, 21.9, 1.3, 1.2), (-33, 2 * s, 21.8, 1.7, 1.5), (-31, 2.2 * s, 21.9, 1.6, 1.5)], MUZZLE, step=1.2, light=.1)   # whisker pad
        m.bone(f"{side}_brow", "head", (1 * s, 28, -30), (0, 0, 22 * s))
        m.loft(f"{side}_brow", "z", [(-31.4, 3.4 * s, 28.4, 2.6, .6), (-30, 3.4 * s, 28.6, 3.1, 1), (-27.5, 3.6 * s, 29, 2.6, 1)], COAT, step=1.3, light=.14)
        eye(m, "head", 3.1 * s, 26.2, -30.6, 3.5, 2.5)
        m.horn("head", ((2.3 * s, 22, -33.6), (2.4 * s, 18, -35), (2 * s, 14, -32.4)), .85, art.BONE, 1.2)     # saber
        m.bone(f"{side}_ear", "head", (4.4 * s, 30, -24), (8, 14 * s, -20 * s))
        for k, dz in enumerate((-.5, 0, .5)): m.sheet_xy(f"{side}_ear", 4.8 * s, 29.5, -24 + dz, 5 - .5 * (k != 1), 5.5 - .5 * (k != 1), ear)
    m.both(face)
    eye(m, "head", 0, 30.6, -30.4, 2.5, 4.5, upright=True)
    for s in (-1, 1): m.loft("head", "y", [(28.4, 1 * s, -29.6, .5, 1), (30.6, 1.9 * s, -29.4, .6, 1.2), (33, .9 * s, -29, .4, 1)], art.BONE, step=.9, light=-.08, detail=.5)
    m.bone("jaw", "head", (0, 21, -26), (-22, 0, 0))
    m.loft("jaw", "z", [(-34, 0, 19.3, 1.6, .7), (-32, 0, 19.2, 2.5, 1.1), (-26, 0, 20, 3.2, 1.7)], MUZZLE, step=1.5, detail=.7, light=-.06)
    m.loft("jaw", "z", [(-32.8, 0, 20.1, 1.4, .5), (-26, 0, 21, 2.4, .9)], MOUTH, step=2.2)
    for s in (-1, 1): m.loft("jaw", "y", [(19.6, 1.5 * s, -32.8, .6, .6), (22.4, 1.5 * s, -33, .3, .3)], art.BONE, step=1)
    m.sheet_xy("jaw", 0, 14.5, -31, 5, 5.5, lambda w, h: locks(RUFF, 3, 7)(w, h)[::-1])                    # beard

    parent, z = "body", 17.5
    sizes = ((5, 4.2), (4.2, 3.6), (3.6, 2.8), (2.8, 1.9), (1.8, .4))
    for i, ((r0, r1), long, bend) in enumerate(zip(sizes, (9, 10, 10, 9, 10), (32, -4, -20, -22, -14), strict=True), 1):
        m.bone(f"tail_{i}", parent, (0, 24, z), (bend, 0, 0))
        m.loft(f"tail_{i}", "z", [(z - 1.5, 0, 24, r0 * .94, r0 * .94), (z + 1, 0, 24, r0, r0), (z + long, 0, 24, r1, r1)], COAT if i < 5 else art.BONE, step=2.6, light=.02, soft=.34 if i < 5 else .45)
        if i in (2, 3, 4): m.horn(f"tail_{i}", ((0, 23.5 + r1, z + long / 2), (0, 27 + r1, z + long / 2), (0, 29.5 + r1 - i * .5, z + long / 2 + 4)), .95, art.BONE, parts=3)
        parent, z = f"tail_{i}", z + long
    return m


if __name__ == "__main__":
    cub, lion = night_lion_cub(), night_lion_evolved()
    cub_moves(cub); lion_moves(lion)
    draft(8, "night-lion", [(cub, .8, "Cub"), (lion, .6, "Evolved")])
