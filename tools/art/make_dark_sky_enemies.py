"""Two enemies for the Dark Sky (Phase 11 Stage 3), from the kids' descriptions. There are no drawings.

The Thunderbolt: a storm cloud with lightning bolts for hands and a face like the Mothman.
The screamer (placeholder name): a nice little fellow with no legs who screams and turns into something else. One character, two models.

    python tools/art/make_dark_sky_enemies.py     # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/enemies.md.
"""

import math
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import EYES, HIDE, MANE, MOUTH, MUZZLE, draft  # noqa: E402
from creature_moves_picture import story  # noqa: E402
from creature_sculpt import Sculpt, locks  # noqa: E402
from dark_sky_enemy_moves import mad_moves, nice_moves, thunderbolt_moves  # noqa: E402
from dark_sky_scenes import DRAFT  # noqa: E402

BONE, BOLT = art.BONE, art.BOLT
CLOUD = [(20, 22, 27), (30, 33, 39), (43, 47, 55), (59, 64, 73), (78, 84, 94), (101, 107, 117), (128, 134, 143), (156, 161, 168)]
NICE = [(122, 112, 100), (148, 137, 122), (173, 161, 144), (195, 183, 165), (213, 202, 184), (228, 219, 203)]
MAD = [(44, 43, 45), (62, 60, 61), (84, 81, 80), (108, 104, 101), (134, 129, 123), (160, 154, 146)]
LAMP = [(92, 58, 22), (140, 90, 36), (186, 126, 54), (220, 164, 84), (240, 198, 124), (252, 226, 170)]


def flat(color):
    """One plain color with a little grain."""
    def paint(p, face):
        out = np.full((*p.shape[:-1], 4), 255, np.uint8)
        out[..., :3] = np.clip(np.array(color) + ((np.floor(p[..., 0] * 2) + np.floor(p[..., 1] * 2)) % 2)[..., None] * 5, 0, 255)
        return out
    return paint


def thunderbolt():
    m = Sculpt("thunderbolt", 512)
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 22, 0))
    deep = lambda p: (p[..., 1] - 25) * .016                                                    # dark underneath, like a cloud about to open
    for x, y, z, r in ((0, 24, 0, 8.6), (-7.5, 27.5, .5, 6.4), (7.5, 27.5, .5, 6.4), (0, 30, 2, 7.4), (-4.4, 26.5, -5, 5), (4.6, 25.2, -5.2, 4.8), (-6.6, 21.4, -1, 5), (6.4, 21, -.6, 5.2), (0, 20.6, -4, 4.6), (0, 27, 6.6, 6), (-5.6, 24, 5, 5), (5.6, 23.4, 5, 5)):
        m.puff("body", x, y, z, r, CLOUD, extra=deep, detail=.5, soft=.4)
    m.bolt("body", ((-5.6, 24.4, -9.6), (-2.8, 22, -10.2), (-3.4, 20.6, -9.6), (-.6, 17.4, -8.8)), (.55, .5, .4), BOLT)                      # lightning breaking through
    m.bolt("body", ((6.8, 28.6, -8.8), (4.4, 25.8, -10.4), (5.6, 24.8, -10.2), (3.6, 21.4, -9.6)), (.55, .5, .4), BOLT)

    up, last = "body", (0, 18, 0)                                                              # a funnel cloud, where legs would be
    for i, rows in enumerate(([(11, 1.2, .4, 4.2, 4), (14, .6, .2, 5.6, 5.2), (19, 0, 0, 7.6, 7)], [(5, .2, 1.4, 2.4, 2.3), (8, 1.4, 1, 3.1, 3), (11.8, 1.2, .5, 4.3, 4.1)], [(0, -1.6, 1.2, .7, .7), (2.6, -.9, 1.6, 1.4, 1.4), (5.8, .3, 1.4, 2.5, 2.4)]), 1):
        m.bone(f"funnel_{i}", up, last)
        m.loft(f"funnel_{i}", "y", rows, CLOUD, step=1.5, extra=lambda p: .16 * np.sin(np.arctan2(p[..., 2], p[..., 0]) + p[..., 1] * 1.5) - .16)
        up, last = f"funnel_{i}", (rows[0][1], rows[0][0] + .5, rows[0][2])

    def arm(side, s):
        m.bone(f"{side}_arm", "body", (11 * s, 28.5, 0))
        for x, y, z, r in ((12.4, 28.4, 0, 5), (15.2, 24.6, -.6, 3.9)): m.puff(f"{side}_arm", x * s, y, z, r, CLOUD, extra=deep, step=2.3, detail=.5, soft=.4)
        m.bone(f"{side}_forearm", f"{side}_arm", (16 * s, 22.6, -1))
        for x, y, z, r in ((17, 21.4, -2.6, 3.5), (17.8, 19.2, -5.6, 3.9)): m.puff(f"{side}_forearm", x * s, y, z, r, CLOUD, extra=deep, step=2.1, detail=.5, soft=.4)
        m.bone(f"{side}_hand", f"{side}_forearm", (18 * s, 17.8, -7))
        m.bolt(f"{side}_hand", ((17.8 * s, 19, -6.4), (20.8 * s, 13, -8.4), (17 * s, 12, -9), (19.6 * s, 5.6, -11), (17.2 * s, 5, -11.4), (18 * s, -.6, -13)), (1.9, 1.5, 1.55, 1.05, .75), BOLT)       # the hand is the bolt
        m.bolt(f"{side}_hand", ((17 * s, 17, -7.6), (14 * s, 14, -9.6), (15 * s, 12.8, -10.2), (12.8 * s, 9.4, -12)), (.8, .65, .45), BOLT)                                                 # and a fork for a thumb
    m.both(arm)

    m.bone("head", "body", (0, 33, 0))
    m.loft("head", "y", [(32, 0, -1, 6, 5), (35.5, 0, -2, 7.2, 6), (39.5, 0, -2.2, 7, 5.8), (43, 0, -1.6, 4.8, 4.2), (45, 0, -1, 2, 2)], HIDE, step=1.9, fine=True)
    for i, a in enumerate(range(-150, 180, 30)):                                                # moth fluff, round the neck
        x, z = 6.6 * math.sin(math.radians(a)), -1.4 - 5.6 * math.cos(math.radians(a))
        m.sheet_xy("head", x, 31, z, 6, 6, locks(MUZZLE, 4, 80 + i), (26, a * -1 if abs(a) < 180 else 180, 0), (x, 31, z))

    def face(side, s):
        m.orb("head", 3.5 * s, 38, -7, 3.1, EYES, MANE[1], pupil=0)                              # huge, round and blank: the Mothman's whole face
        m.loft("head", "z", [(-8.6, 3.6 * s, 42.2, 2.4, .5), (-5.4, 3.7 * s, 42.2, 3, 1)], MANE, step=1.3, light=.1)
        m.tube("head", ((1.1 * s, 34.6, -7), (1.7 * s, 33, -8.4), (.8 * s, 31.2, -8.2)), (.7, .7, .45), MUZZLE, 2)
        m.bone(f"{side}_antenna", "head", (2.6 * s, 43.5, -3))
        m.tube(f"{side}_antenna", ((2.6 * s, 43, -3), (4.6 * s, 49.5, -4.4), (10.5 * s, 52.6, -3)), (.55, .5, .4), MUZZLE, 5)
        for k in np.linspace(.22, .96, 7):                                                     # feathered, like a moth's
            x, y, z = (a * (1 - k) ** 2 + 2 * b * k * (1 - k) + c * k * k for a, b, c in ((2.6, 4.6, 10.5), (43, 49.5, 52.6), (-3, -4.4, -3)))
            long = 3.4 * math.sin(math.pi * (.18 + .74 * k))
            for turn in (-1, 1): m.horn(f"{side}_antenna", ((x * s, y, z), ((x + (.3 + turn) * long * .4) * s, y + long * (.35 - .45 * turn), z), ((x + (.6 + turn) * long * .55) * s, y + long * (.7 - .75 * turn), z)), .32, MUZZLE, 1, 2)
    m.both(face)
    return m


def hat(m, x, y, z, r, tall, tip, dent=0.0):
    """A little top hat with an amber band."""
    m.bone("hat", "head", (x, y, z), tip)
    m.loft("hat", "y", [(y - .5, x, z, r * 1.65, r * 1.55), (y + .5, x, z, r * 1.65, r * 1.55)], MANE, step=1, soft=.2, light=.2)
    m.loft("hat", "y", [(y + .4, x, z, r, r), (y + tall * .5, x + dent * .4, z, r * (.98 - dent * .12), r * .96), (y + tall, x + dent, z, r * 1.12, r * 1.08)], MANE, step=1.6, soft=.2, light=.12)
    m.loft("hat", "y", [(y + .5, x, z, r * 1.08, r * 1.08), (y + 1.9, x, z, r * 1.08, r * 1.08)], LAMP[:4], step=1.4, soft=.2)


def screamer_nice():
    """The one you would walk up to."""
    m = Sculpt("screamer_nice", 256)
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 8, 0))
    m.loft("body", "y", [(5, 0, 0, 2.9, 2.6), (7.6, 0, 0, 3.8, 3.3), (10.6, 0, 0, 3, 2.7), (12, 0, 0, 2.2, 2)], NICE, step=1.4)
    m.bone("tail", "body", (0, 5.4, 0))
    m.loft("tail", "y", [(0, 1.7, 1.6, .6, .6), (1.6, 1.5, 1.4, 1.1, 1.1), (3.6, .5, .6, 2, 1.9), (5.6, 0, 0, 3, 2.7)], NICE, step=1.1, light=-.04)

    def side_parts(side, s):
        m.bone(f"{side}_arm", "body", (2.8 * s, 10, 0))
        m.tube(f"{side}_arm", ((2.6 * s, 10.2, 0), (5 * s, 9.4, -.6), (5.6 * s, 7.2, -2)), (.95, 1, 1.05), NICE, 3)
        m.puff(f"{side}_arm", 5.6 * s, 6.8, -2.2, 1.35, NICE, step=1.3)
        m.horn("body", ((2.7 * s, 9.9, -3.7), (1.5 * s, 9.9, -4), (.1 * s, 9.9, -4)), 1.35, LAMP[1:5], .5, 3)                      # bow tie
    m.both(side_parts)
    m.puff("body", 0, 9.9, -4, .7, LAMP[:4], step=1)
    m.bone("head", "body", (0, 12, 0))
    m.loft("head", "y", [(11.4, 0, -.2, 2.8, 2.6), (13, 0, -.3, 5.1, 4.5), (16, 0, -.4, 6.2, 5.4), (19, 0, -.2, 5.5, 4.9), (21.6, 0, 0, 3, 2.8)], NICE, step=1.2, fine=True, detail=.4)

    def face(side, s):
        m.orb("head", 2.6 * s, 16.8, -5.3, 1.95, LAMP, (96, 80, 62), pupil=.74)
        for x0, x1, y in ((0, 1, 12.9), (1, 2, 13.3), (2, 2.5, 13.8)):                            # a small smile
            lo, hi = sorted((x0 * s, x1 * s)); m.box("head", (lo, y, -5.9 + x1 * .1), (hi, y + .6, -4), flat((58, 38, 32)))
        m.box("head", (4.1 * s - .8, 13.6, -5), (4.1 * s + .8, 14.5, -3), flat((206, 160, 118)))                              # warm cheeks
    m.both(face)
    hat(m, 1.4, 21.4, 0, 2.3, 4.6, (0, 0, -10))
    return m


def screamer_mad():
    """The same fellow, mid-scream."""
    m = Sculpt("screamer_mad", 512)
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 12, 0), (6, 0, 0))
    m.loft("body", "y", [(8, 0, .4, 2.2, 1.9), (11, 0, .2, 2.7, 2.2), (15, 0, .2, 4.4, 3.2), (17.6, 0, .2, 4, 2.9), (20, 0, 0, 2, 1.9)], MAD, step=1.5)
    for y in (11.6, 13.4, 15.2):                                                              # ribs
        for s in (-1, 1): m.horn("body", ((.3 * s, y, -2.6 - (y - 11) * .2), (2.4 * s, y + .3, -3.2 - (y - 11) * .2), (3.6 * s, y + 1.4, -1.2)), .5, MAD[2:], 1, 3)
    m.bone("tail", "body", (0, 8.6, .4))
    m.loft("tail", "y", [(2.4, 1.4, 2.4, .9, .9), (5, .8, 1.4, 1.5, 1.4), (8.8, 0, .4, 2.3, 2)], MAD, step=1.2, light=-.06)
    for x, z, dx, dz, low in ((0, 1.4, -2.4, .4, 1.4), (1.4, 2.4, 1.2, 1.8, -1.6), (.8, 2, -.6, 3.4, 0), (1.6, 1.4, 3, -.4, 2)):       # torn into strips
        m.horn("tail", ((x, 5.4, z), (x + dx * .3, 3, z + dz * .4), (x + dx, low, z + dz)), .95, MAD[::-1], .7, 4)

    def arm(side, s):
        m.bone(f"{side}_arm", "body", (3.8 * s, 17.4, 0))
        m.tube(f"{side}_arm", ((3.4 * s, 17.4, 0), (8 * s, 18.4, .6), (10.6 * s, 14.4, 0)), (1.25, 1, .85), MAD, 4)
        m.bone(f"{side}_forearm", f"{side}_arm", (10.6 * s, 14.4, 0))
        m.tube(f"{side}_forearm", ((10.6 * s, 14.2, .2), (12.6 * s, 14.4, -4), (12.4 * s, 18.6, -6.4)), (.85, 1.1, 1), MAD, 4)
        m.puff(f"{side}_forearm", 12.4 * s, 19.4, -6.8, 1.6, MAD, step=1.3)
        for k in (-1.5, -.5, .5, 1.5): m.horn(f"{side}_forearm", (((12.4 + k * .75) * s, 20, -6.9), ((12.4 + k * 1.7) * s, 23.4, -7.4), ((12.4 + k * 1.8) * s, 25, -10.4)), .55, BONE, 1, 4)
    m.both(arm)
    m.horn("body", ((-2.9, 15, -3.9), (-1.6, 16.2, -4.2), (.1, 16.4, -4)), 1.3, LAMP[:4], .6, 2)                                             # the bow tie, hanging off
    m.horn("body", ((1.8, 12.6, -4), (1.6, 15.4, -4.4), (.1, 16.4, -4)), 1.2, LAMP[:4], .6, 2)

    m.bone("head", "body", (0, 20, 0), (-8, 0, 7))
    streaks = lambda p: -.5 * ((np.abs(np.abs(p[..., 0]) - 2.7 - .3 * np.sin(p[..., 1] * 2)) < .75) & (p[..., 1] < 32) & (p[..., 2] < -2))         # black tears
    m.loft("head", "y", [(28.4, 0, -.6, 5.7, 4.6), (30.6, 0, -.8, 6.5, 5.6), (33.4, 0, -.6, 6.3, 5.5), (36, 0, -.2, 5, 4.4), (38, 0, 0, 2.6, 2.4)], MAD, step=1.2, fine=True, light=.1, detail=.6, extra=streaks)
    m.loft("head", "y", [(20, 0, .4, 2.8, 1.8), (24, 0, .5, 4.3, 2.2), (29.4, 0, .2, 4.7, 2.6)], MOUTH[:4], step=2.4, light=-.12)        # the dark inside, back of the throat
    m.loft("head", "y", [(18.4, 0, 1.8, 2.6, 2), (21, 0, 2.2, 4, 2.4), (25, 0, 2.3, 5.1, 2.7), (29.6, 0, 1.6, 5.7, 3.4)], MAD, step=1.7)      # the back of the head
    for s in (-1, 1): m.tube("head", ((5.3 * s, 29.6, -1.4), (5.7 * s, 25.4, -1.6), (4.2 * s, 21, -1.8)), (.9, .55, .8), MAD, 4, light=-.08)      # skin stretched at the corners
    m.bone("jaw", "head", (0, 22, 1.4))
    m.loft("jaw", "y", [(17.4, 0, -2.4, 2.6, 2), (18.8, 0, -2, 4.2, 3.6), (20.4, 0, -1.6, 4.7, 4), (21.2, 0, -1.4, 4.3, 3.6)], MAD, step=1.2, light=.02)
    m.loft("jaw", "z", [(-5.4, .3, 21.4, 1, .4), (-2.6, .2, 21.9, 1.7, .7), (1, 0, 21.8, 1.9, .9)], [(58, 40, 42), (78, 54, 54), (98, 70, 68), (116, 86, 82)], step=1.4)            # tongue
    rng = np.random.default_rng(6)
    for i, a in enumerate(np.linspace(-72, 72, 9)):                                             # too many teeth
        c, d = math.sin(math.radians(a)), -math.cos(math.radians(a))
        x, z, tall = 5.2 * c, -.9 + 4.5 * d, rng.uniform(1.6, 2.8) + (1.2 if i in (2, 6) else 0)
        m.horn("head", ((x, 28.9, z), (x * 1.04, 28.6 - tall * .5, z - .2), (x * .9, 28.6 - tall, z + .5)), .62, BONE, 1, 3)
        x, z, tall = 4 * c, -1.6 + 3.5 * d, rng.uniform(1.3, 2.3) + (1 if i in (1, 7) else 0)
        m.horn("jaw", ((x, 20.8, z), (x * 1.05, 21.2 + tall * .5, z - .2), (x * .95, 21.2 + tall, z + .4)), .58, BONE, 1, 3)
    m.orb("head", 2.7, 32.4, -5.9, 2.25, BOLT[1:6], (16, 14, 16), pupil=.2)                                                     # one eye blown wide, one squeezed small
    m.orb("head", -2.7, 32.9, -5.9, 1.5, BOLT[1:6], (16, 14, 16), pupil=.27)
    m.loft("head", "z", [(-7.6, -2.8, 35.1, 1.9, .4), (-5, -2.9, 35, 2.2, .7)], MAD, step=1.2, light=-.14)
    hat(m, 2.6, 37.4, 0, 2.6, 5, (0, 0, -27), 1.1)
    return m


if __name__ == "__main__":
    bolt, nice, mad = thunderbolt(), screamer_nice(), screamer_mad()
    thunderbolt_moves(bolt); nice_moves(nice); mad_moves(mad)
    draft(18, "thunderbolt", [(bolt, .72, "Thunderbolt")])
    draft(20, "screamer", [(nice, .6, "Nice"), (mad, .6, "Screaming")])
    a, b, c = "thunderbolt", "screamer_nice", "screamer_mad"
    story([(a, "idle", 1, "Idle"), (a, "walk", 3, "Chasing"), (a, "attack", 1, "Attack"), (a, "idle", .25, "Idle"), (a, "attack", 1, "Attack")], DRAFT / "23-thunderbolt-moves.gif", room=.62, up=6)
    story([(b, "idle", 1, "Hello!"), (b, "walk", 3, "Coming to say hi"), (b, "change", 1, "Uh oh"), (c, "scream", 1, "SCREAM"), (c, "idle", 1, "Not nice"), (c, "walk", 4, "Chasing"), (c, "attack", 1, "Attack"), (c, "idle", .3, "Not nice"), (c, "attack", 1, "Attack")], DRAFT / "24-screamer-moves.gif", room=.62, up=7)
