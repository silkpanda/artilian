"""The mini-boss for the Dark Sky (Phase 11 Stage 3), from the kids' description. There is no drawing.

The Hollow (placeholder name): like the Warden, only bigger and scarier. It has no eyes. Its face is blank until it splits open, and behind its
ribs is a lit hallway that goes back much too far.

    python tools/art/make_dark_sky_miniboss.py     # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/mini-boss.md.
"""

import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import HIDE, MANE, MOUTH, draft  # noqa: E402
from creature_sculpt import Sculpt, locks  # noqa: E402

BONE = art.BONE
SKIN = [(15, 15, 18), (22, 22, 26), (31, 31, 36), (42, 42, 48), (55, 54, 60), (70, 68, 73), (88, 85, 88)]
FACE = [(92, 88, 83), (118, 113, 106), (144, 138, 129), (167, 160, 149), (187, 180, 168), (204, 197, 185)]
WALL = [(66, 44, 14), (104, 72, 24), (146, 104, 38), (184, 138, 56), (214, 170, 78), (238, 202, 112), (255, 236, 170)]


def hallway(w, h):
    """A yellow corridor running away from you, with a door at the end and somebody in it. All of it glows."""
    out = np.full((h, w, 4), 255, np.uint8)
    wall = np.array(WALL, float)
    for y in range(h):
        for x in range(w):
            a, b = (x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1
            far = max(abs(a), abs(b * .92 + .06))                                              # 1 at the opening, 0 at the vanishing point
            deep = 1 / max(far, .16)
            if abs(b * .92 + .06) >= abs(a): v = (4.6 if b > 0 else 5.2) - deep * .5 - (1.4 if b > 0 else 0) + (1.4 if b < 0 and abs(a) < far * .4 and int(deep * 2.2) % 2 else 0)
            else: v = 4.4 - deep * .45 - (.8 if int(deep * 5) % 2 else 0)                                         # stripes on the wallpaper
            if far < .3: v = 6                                                                  # the light at the end
            out[y, x, :3] = wall[int(np.clip(v, 0, 6))]
    cx, cy = w // 2, round(h * .47)
    out[cy - 2:cy + 4, cx - 1:cx + 1, :3] = out[cy - 1:cy + 2, cx - 2:cx + 2, :3] = (6, 5, 5)          # somebody is standing there
    return out, np.ones((h, w), bool)


def lit(p, face):
    """The hallway's light on the inside of the chest: brightest at the back."""
    v = np.clip(.95 - (p[..., 2] * -1 - 5) / 8, 0, 1) - .14 * (np.floor(p[..., 1] * 1.0) % 2)
    out = np.full((*v.shape, 4), 255, np.uint8)
    out[..., :3] = np.array(WALL, np.uint8)[np.clip((v * 6).astype(int), 0, 5)]
    return out, np.ones(v.shape, bool)


def hollow(name="hollow", opened=False):
    m = Sculpt(name, 512)
    m.bone("root", None, (0, 0, 0))
    m.bone("hips", "root", (0, 27, 1))
    m.loft("hips", "y", [(22, 0, 1.4, 4.5, 3.8), (26, 0, 1.4, 7, 5), (31, 0, 1, 6.6, 4.8)], SKIN, step=2.6)

    def leg(side, s):
        upper, lower = f"{side}_leg", f"{side}_shin"
        m.bone(upper, "hips", (5 * s, 26, 1))
        m.tube(upper, ((4.6 * s, 26.5, 1), (9.6 * s, 22, -4.5), (8.4 * s, 13.4, -3.4)), (4, 4.3, 3.1), SKIN, 4)
        m.bone(lower, upper, (8.4 * s, 13.4, -3.4))
        m.tube(lower, ((8.4 * s, 14.4, -3.6), (8.8 * s, 8, 1.4), (8.2 * s, 2.4, .4)), (3, 3.1, 2.3), SKIN, 4)
        m.loft(lower, "z", [(-5, 8.6 * s, 1.5, 3, 1.4), (-1, 8.4 * s, 2, 3.3, 2), (3, 8.2 * s, 1.8, 2.3, 1.7)], SKIN, step=2.6)
        for k in (-1, 0, 1): m.horn(lower, (((8.6 + 1.9 * k) * s, 1.7, -4.4), ((8.7 + 2.2 * k) * s, 1.9, -7), ((8.7 + 2.4 * k) * s, .3, -8.6)), .8, BONE, 1, 3)
        m.feet[lower] = (8.4 * s, 0, 0)
    m.both(leg)

    # the chest is built round a hole: a back wall, two flanks, a collar and a belly
    m.bone("torso", "hips", (0, 30, 1))
    m.loft("torso", "y", [(28, 0, 1.4, 6.6, 4.8), (36, 0, 2.4, 9.5, 5), (46, 0, 3.4, 13, 6), (54, 0, 2.4, 13.4, 6.6), (60, 0, -1.4, 7.4, 5.4)], SKIN, step=3.2)
    m.loft("torso", "y", [(28, 0, .6, 6, 4.8), (31.5, 0, -1.6, 6.6, 5.4), (34.4, 0, -3, 6.8, 5.4)], SKIN, step=2.2)
    m.loft("torso", "y", [(51.4, 0, -4.4, 9.4, 6), (54.4, 0, -3.8, 12, 6.8), (57.5, 0, -3.6, 9.6, 5.8), (61, 0, -4.6, 4.6, 4.2)], SKIN, step=2.4)

    def flank(side, s):
        m.loft("torso", "y", [(31, 7 * s, -1.6, 2.6, 4), (37, 8.4 * s, -3.4, 3.7, 6.4), (45, 9.2 * s, -4, 4.4, 7), (52.5, 9 * s, -3.4, 4.6, 6.4)], SKIN, step=2.7)
        lo, hi = sorted((4.7 * s, 5.4 * s)); m.box("torso", (lo, 34, -10), (hi, 50.4, -4), lit)
        for i, y in enumerate((36.4, 40.2, 44, 47.8)):                                         # ribs, like fingers over the opening
            m.horn("torso", ((7.4 * s, y + .8, -9.6), (6 * s, y + 1, -14.6), ((1.2 + .5 * (i % 2)) * s, y - 1.6, -12.4)), 1.15, BONE, 1.15, 5)
    m.both(flank)
    m.box("torso", (-5, 33.4, -9.8), (5, 34.2, -4), lit); m.box("torso", (-5, 50.2, -10), (5, 51, -4), lit)
    m.sheet_xy("torso", 0, 34, -5.2, 10, 16.5, hallway)
    for s, y, tall in ((1, 36, 1), (-1, 45, -1)):                                               # small hands holding on, from the inside
        m.bone(f"inside_{'left' if s > 0 else 'right'}", "torso", (3 * s, y, -4))
        b = f"inside_{'left' if s > 0 else 'right'}"
        m.tube(b, ((2 * s, y - 3 * tall, -3.8), (2.4 * s, y - .6 * tall, -7.4), (3.9 * s, y, -9.6)), (.62, .6, .7), MANE, 4)
        for k in (-1, 0, 1): m.horn(b, ((3.8 * s, y + k * .75, -9.6), (4.9 * s, y + k * 1.1, -11.4), (6.8 * s, y + k * 1.3, -10.9)), .36, MANE, 1, 3)
    for i, y in enumerate(np.linspace(33, 58, 8)): m.puff("torso", 0, y, 6.6 + 2.4 * np.sin(i / 7 * 2.6) - max(0, y - 52) * .5, 1.5, SKIN[2:], step=1.6)             # knuckles of the spine
    for i, x in enumerate((-5.4, -2, 2.2, 5.6)): m.sheet_xy("hips", x, 14.5, -2.6 - (i % 2), 4.6, 12.5, lambda w, h, i=i: locks(SKIN[:5], 3, 30 + i)(w, h)[::-1], (4, 0, 0), (x, 27, -2))      # rags of skin

    def arm(side, s):
        upper, fore, hand = f"{side}_arm", f"{side}_forearm", f"{side}_hand"
        m.bone(upper, "torso", (13 * s, 54, -2))
        m.loft(upper, "y", [(47.5, 15.6 * s, -1.4, 3.6, 4), (52, 15.4 * s, -1.6, 5.2, 5.4), (56.6, 13.6 * s, -1.6, 4.4, 4.6), (59.4, 11.6 * s, -1.6, 2.2, 2.6)], SKIN, step=2.5)
        m.tube(upper, ((15.8 * s, 50, -1.4), (21.6 * s, 43, 3), (21.4 * s, 34, 1.6)), (3.9, 3.5, 2.7), SKIN, 5)
        m.bone(fore, upper, (21.4 * s, 34, 1.6))
        m.tube(fore, ((21.4 * s, 35, 1.8), (24 * s, 25, .6), (20.6 * s, 14.4, -6.6)), (2.8, 4.1, 3.6, 2.4), SKIN, 6)
        for i, y in enumerate((20, 24.5)): m.sheet_xy(fore, (22 + i) * s, y - 9.5, -.6 + i * 2.4, 4, 10, lambda w, h, i=i: locks(SKIN[:5], 3, 40 + i)(w, h)[::-1], (6, 30 * s, 0), (22 * s, y, 0))
        m.bone(hand, fore, (20.6 * s, 14.4, -6.6))
        m.loft(hand, "y", [(8.4, 20 * s, -8.6, 3.2, 1.8), (11.4, 20.2 * s, -7.8, 3.4, 2.3), (15, 20.6 * s, -6.4, 2.3, 2.2)], SKIN, step=2)
        for k in range(4):                                                                     # fingers down to the floor
            x = 17.3 + k * 1.9
            m.tube(hand, ((x * s, 9, -8.8), ((x + (k - 1.5) * .7) * s, 6.8, -11.4), ((x + (k - 1.5) * .9) * s, 3.8, -10.8)), (.95, .85, .75), SKIN, 3)
            m.horn(hand, (((x + (k - 1.5) * .9) * s, 4.2, -10.9), ((x + (k - 1.5) * 1.1) * s, 2, -10.8), ((x + (k - 1.5) * 1.1) * s, .2, -9.4)), .68, BONE, 1, 3)
        m.tube(hand, ((17.6 * s, 11.6, -8), (14.8 * s, 9.6, -10), (14.6 * s, 6.6, -10.4)), (1, .9, .8), SKIN, 3)
        m.horn(hand, ((14.6 * s, 7, -10.4), (14.7 * s, 5, -10.4), (15.2 * s, 3.4, -9.4)), .65, BONE, 1, 3)
    m.both(arm)

    m.bone("neck", "torso", (0, 58, -5))
    m.loft("neck", "z", [(-17, 0, 61.4, 3.1, 3.4), (-11, 0, 60.4, 3.5, 3.8), (-5, 0, 58, 5, 4.6)], SKIN, step=2.4)
    m.bone("head", "neck", (0, 61.5, -15), (0, 0, 9))
    m.loft("head", "y", [(52, 0, -17.6, 2.6, 2), (56, 0, -17.4, 4.6, 3.4), (62, 0, -17, 5.8, 4.4), (68, 0, -17, 5.2, 4.2), (71.6, 0, -17, 2.6, 2.4)], MOUTH[:4], step=2.6, light=-.1)     # what is behind the face
    m.loft("head", "y", [(57, 0, -14.8, 4.4, 3), (63, 0, -14.4, 6.2, 4), (69, 0, -14.8, 5.4, 3.8), (72.4, 0, -15.6, 2.6, 2.6)], HIDE, step=2.4)
    if opened: m.loft("head", "y", [(58, 0, -20.6, .7, .6), (62, 0, -21, 1.5, .8), (66, 0, -20.8, .8, .6)], WALL[2:], step=1.4, light=.2)
    dents = lambda p: -.55 * np.exp(-(((np.abs(p[..., 0]) - 3) / 1.5) ** 2 + ((p[..., 1] - 65) / 1.9) ** 2)) * (p[..., 2] < -19)          # sunken skin, where eyes would be

    def half(side, s):
        b = f"{side}_face"
        m.bone(b, "head", (5.6 * s, 62, -16.4), (0, -58 * s, 6 * s) if opened else (0, 0, 0))
        m.loft(b, "y", [(50.6, 1.3 * s, -19.4, 1.2, 1.5), (54, 2.2 * s, -19.6, 2.2, 2.6), (60, 3.1 * s, -19.4, 3.1, 3.6), (66, 3.2 * s, -19.2, 3.2, 3.7), (70.4, 2.6 * s, -18.8, 2.6, 3), (73, 1.3 * s, -18, 1.3, 1.9)], FACE, step=1.5, fine=True, detail=.45, soft=.3, extra=dents)
        for i, y in enumerate(np.arange(53.6, 71, 2.1) + (.5 if s > 0 else 1.5)):                # teeth down the seam
            front = -np.interp(y, (50, 54, 60, 66, 70.4, 73), (20.4, 21.7, 22.6, 22.5, 21.4, 19.6))
            long = 2.3 if opened else 1.5
            m.horn(b, ((.5 * s, y, front + .3), (-.3 * s * long, y - .2, front - .5), (-.75 * s * long, y - .5, front + .1)), .42, BONE, 1, 2)
        a = f"{side}_antler"
        m.bone(a, "head", (4.4 * s, 69, -15))                                                    # dead branches it listens with
        m.tube(a, ((4 * s, 69, -15), (11 * s, 71, -14), (13.4 * s, 80, -13)), (1.5, 1.2, .8), MANE[1:], 5)
        for (x, y, z), (dx, dy, dz), w in (((8, 71, -14.4), (3.4, -3.4, -2.4), .75), ((10.6, 73.4, -14), (6.6, 2.6, -1), .9), ((12.4, 76.6, -13.6), (-3.6, 5.6, -1.4), .8), ((13.3, 79.6, -13), (2.6, 6.4, 1), .8)):
            m.horn(a, ((x * s, y, z), ((x + dx * .7) * s, y + dy * .35, z + dz * .5), ((x + dx) * s, y + dy, z + dz)), w, MANE[::-1], 1, 4)
    m.both(half)
    return m


if __name__ == "__main__":
    draft(25, "hollow", [(hollow(), 1.0, "Closed"), (hollow("hollow_open", True), 1.0, "Open")], [("Warden", .9, 2.9)])
