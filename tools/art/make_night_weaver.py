"""The night weaver pet for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

A person from the waist up, a spider from the waist down. Two forms, like every other pet. Both are sculpted from rounded forms and built in
Blockbench.

    python tools/art/make_night_weaver.py     # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/night-weaver.md.
"""

import math
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import BAND, SHELL, draft  # noqa: E402
from creature_sculpt import Sculpt, locks  # noqa: E402
from night_weaver_moves import hatchling_moves, weaver_moves  # noqa: E402

EYE = art.BOLT[1:6]
BONE = art.BONE


def legs(m, hip, spread, turns, knee, foot, thick):
    """Four legs a side. knee and foot are (how far out, how high); the thigh arches up to the knee and the shin curves down to a bone point."""
    x, y = hip
    def leg(side, s):
        for i, turn in enumerate(turns, 1):
            z, c, d = (i - 2.5) * spread, math.cos(math.radians(turn)), math.sin(math.radians(turn))
            at = lambda out, high, z=z, c=c, d=d: ((x + out * c) * s, high, z + out * d)
            upper, lower = f"{side}_leg_{i}", f"{side}_shin_{i}"
            (ko, ky), fo = knee, foot
            m.bone(upper, "root", at(0, y))
            m.tube(upper, (at(-1, y), at(ko * .45, ky * .98), at(ko, ky)), (thick * .95, thick * 1.2, thick * .8), [(.12, BAND), (.86, SHELL), (1.01, BAND)], 4)
            m.bone(lower, upper, at(ko, ky))
            m.tube(lower, (at(ko - thick * .2, ky + thick * .3), at(fo * 1.06, ky * .72), at(fo, ky * .17)), (thick * .85, thick * 1.05, thick * .75, thick * .55), [(.12, BAND), (.74, SHELL), (1.01, BAND)], 4)
            m.horn(lower, (at(fo + .02, ky * .22), at(fo * 1.02, ky * .1), at(fo * .97, 0)), thick * .55, BONE, 1, 2)
            m.feet[lower] = at(fo * .97, 0)
    m.both(leg)


def night_weaver_hatchling():
    """About a block tall. Mostly head and eyes, arms up to be carried."""
    m = Sculpt("night_weaver_hatchling", 256)
    m.bone("root", None, (0, 0, 0))
    m.loft("root", "z", [(-3.4, 0, 5.6, 1.9, 1.2), (-1, 0, 5.6, 3, 1.9), (2, 0, 5.7, 3, 1.9), (4.6, 0, 5.8, 1.7, 1.2)], SHELL, step=2)
    legs(m, (2.6, 5.6), 1.7, (-52, -18, 18, 52), (4.2, 8.6), 6.4, .8)
    m.bone("torso", "root", (0, 7, 0))
    m.loft("torso", "y", [(6, 0, 0, 2.2, 1.7), (8, 0, 0, 2, 1.5), (11, 0, -.1, 3.3, 2.3), (13, 0, 0, 2.9, 2), (15, 0, 0, 1.6, 1.4)], SHELL, step=1.6)
    m.loft("torso", "y", [(9.6, 0, -1.7, 1.5, .7), (11.2, 0, -1.8, 2.3, .9), (13, 0, -1.4, 1.6, .7)], BAND, step=1.2, light=.05)
    m.bone("spikes", "torso", (0, 12, 2))
    for y, tall in ((13, 5), (10.6, 5), (8.2, 3.5)): m.horn("spikes", ((0, y - .3, 1), (0, y + tall * .15, 1.5 + tall * .6), (0, y + tall * .6, 1.8 + tall * .95)), .7, BONE, parts=4)
    for s in (-1, 1): m.horn("spikes", ((2.2 * s, 12.2, 1), (3.2 * s, 12.6, 3), (4.4 * s, 14.2, 4.4)), .6, BONE, parts=3)

    def arm(side, s):
        m.bone(f"{side}_arm", "torso", (3 * s, 13, 0))
        m.tube(f"{side}_arm", ((2.7 * s, 13, 0), (5.2 * s, 12.6, -.2), (6.4 * s, 10.4, -1)), (1.2, 1, .9), SHELL, 3)
        m.bone(f"{side}_forearm", f"{side}_arm", (6.4 * s, 10.4, -1))
        m.tube(f"{side}_forearm", ((6.3 * s, 10.2, -.8), (7.4 * s, 11, -3), (7.2 * s, 13.2, -4.2)), (.95, 1.15, 1.1), [(.25, BAND), (1.01, SHELL)], 3)
        for k in (-1, 0, 1): m.horn(f"{side}_forearm", (((7.2 + k * .75) * s, 13.2, -4.3), ((7.3 + k * 1.1) * s, 14.6, -4.7), ((7.2 + k * 1.2) * s, 15.2, -5.7)), .38, BONE, 1, 2)
    m.both(arm)

    m.bone("head", "torso", (0, 14, 0))
    m.loft("head", "z", [(-7, 0, 18.5, 3.6, 3.1), (-5.8, 0, 18.7, 5, 4.2), (-2.5, 0, 19, 5.9, 4.9), (1.5, 0, 19, 5.3, 4.6), (4.6, 0, 18.6, 3, 2.9)], SHELL, step=1.9, fine=True)

    def face(side, s):
        m.orb("head", 2.5 * s, 18, -6.7, 2, EYE, SHELL[0], pupil=.55)                                                     # eight eyes: two big, six small
        m.orb("head", 1.5 * s, 21.5, -7.1, .9, EYE, SHELL[0])
        m.orb("head", 4 * s, 21, -6.4, .9, EYE, SHELL[0])
        m.orb("head", 5 * s, 18.7, -5.8, 1, EYE, SHELL[0])
        m.loft("head", "y", [(13.4, .95 * s, -6.6, .7, .8), (14.6, 1 * s, -6.7, .95, 1.1), (16.2, 1 * s, -6, .9, 1)], BAND, step=1)       # the jaws the fangs hang from
        m.horn("head", ((1 * s, 13.8, -6.9), (1.3 * s, 12.5, -7.5), (.8 * s, 11.6, -6.8)), .42, BONE, parts=3)
    m.both(face)
    return m


def night_weaver_evolved():
    m = Sculpt("night_weaver_evolved")
    m.bone("root", None, (0, 0, 0))
    m.loft("root", "z", [(-6, 0, 16.4, 3, 2), (-2.5, 0, 16.5, 5, 3.2), (3, 0, 16.6, 5.2, 3.4), (7, 0, 16.8, 3.6, 2.5), (9.5, 0, 17, 1.6, 1.2)], SHELL)
    m.horn("root", ((0, 17.5, 7), (0, 19, 11.5), (0, 22.5, 13.5)), 1.1, BONE, 1.3, 4)
    legs(m, (4.4, 16.4), 3, (-58, -20, 18, 54), (11.5, 26.5), 17, 1.75)
    m.bone("torso", "root", (0, 19, 0), (-3, 0, 0))
    m.loft("torso", "y", [(17, 0, 0, 4.1, 3), (21, 0, 0, 3.3, 2.5), (25, 0, -.2, 4.8, 3.3), (30, 0, -.2, 6.8, 4.3), (33.5, 0, 0, 6, 3.7), (36.5, 0, -.3, 2.8, 2.5)], SHELL, step=2.4)

    def chest(side, s):
        m.loft("torso", "y", [(26.6, 2.5 * s, -2.8, 1.7, 1), (29, 2.9 * s, -3.4, 2.7, 1.5), (31.4, 3.1 * s, -3.2, 2.7, 1.3), (33, 3 * s, -2.6, 1.9, .9)], BAND, step=1.4, light=.02)
        for y in (18.6, 20.9, 23.2, 25.4): m.loft("torso", "y", [(y - .9, 1.35 * s, -2.2 - (y > 25) * .5, .9, .7), (y, 1.4 * s, -2.4 - (y > 25) * .5, 1.25, .9), (y + .9, 1.35 * s, -2.2 - (y > 25) * .5, .9, .7)], BAND, step=1, light=-.08)
    m.both(chest)
    m.bone("spikes", "torso", (0, 30, 4))
    for y, tall in ((34.5, 14), (30.5, 16), (26, 12), (22, 8)):
        z = 2.4 if y > 24 else 1.6
        m.horn("spikes", ((0, y - 1, z), (0, y + tall * .1, z + tall * .62), (0, y + tall * .72, z + tall * .92)), 1.5 if tall > 10 else 1.1, BONE, 1.3)
    for y, tall in ((33, 11), (28, 9)):
        for s in (-1, 1): m.horn("spikes", ((4 * s, y - .5, 2), ((4 + tall * .3) * s, y + tall * .1, 2 + tall * .55), ((4 + tall * .62) * s, y + tall * .62, 2 + tall * .8)), 1.15, BONE, 1.2, 4)

    def arm(side, s):
        upper, fore = f"{side}_arm", f"{side}_forearm"
        m.bone(upper, "torso", (7.6 * s, 32.5, 0))
        m.loft(upper, "y", [(28.8, 8.4 * s, 0, 2, 2.4), (31.5, 8.4 * s, 0, 3.3, 3.6), (34, 7.8 * s, 0, 2.9, 3.2), (36, 6.8 * s, 0, 1.5, 1.8)], SHELL, step=1.9, light=.05)
        m.loft(upper, "y", [(33.6, 8 * s, 0, 3.2, 3.4), (35.2, 7.6 * s, 0, 2.6, 2.8), (36.6, 7 * s, 0, 1.3, 1.5)], BAND, step=1.5, light=-.05)
        m.horn(upper, ((8 * s, 35, 0), (10 * s, 38, .5), (12.6 * s, 40, 2.4)), 1.05, BONE, 1.2, 4)
        m.tube(upper, ((8.6 * s, 31, 0), (11 * s, 28, 1.2), (12.4 * s, 23.6, .6)), (2, 2.3, 1.6), SHELL, 3)
        m.bone(fore, upper, (12.4 * s, 23.6, .6))
        m.tube(fore, ((12.4 * s, 23.2, 1.2), (13.8 * s, 22.8, -4.5), (12.6 * s, 26, -9.5)), (1.7, 2.5, 2.2, 1.5), [(.18, BAND), (.88, SHELL), (1.01, BAND)], 4)
        m.horn(fore, ((12.8 * s, 22.4, 0), (13.8 * s, 20.6, 4.5), (14 * s, 23.4, 9)), .8, BONE, 1.6, 4)                          # blade off the elbow
        m.tube(fore, ((12.6 * s, 26, -9.4), (12.4 * s, 27.2, -11), (12 * s, 28.6, -12)), (1.7, 2.1, 1.7), SHELL, 2)                    # hand
        for k in (-1, 0, 1): m.horn(fore, (((12 + k * 1.4) * s, 28.6, -12), ((12 + k * 2.2) * s, 31.6, -13.4), ((12 + k * 2.1) * s, 32, -17)), .72, BONE, 1.1, 4)
        m.horn(fore, ((10.8 * s, 26.6, -11), (8.8 * s, 27.6, -13), (9 * s, 29.4, -15)), .65, BONE, 1.1, 3)
    m.both(arm)

    m.bone("neck", "torso", (0, 34, -1))
    m.loft("neck", "y", [(34, 0, -.6, 2.8, 2.6), (39.5, 0, -2, 2.5, 2.4)], SHELL, light=-.1)
    m.bone("head", "neck", (0, 39, -2), (3, 0, 0))
    m.loft("head", "z", [(-13, 0, 41, 3.5, 3.4), (-11.4, 0, 41.5, 5.3, 4.8), (-7, 0, 42.4, 6.4, 5.7), (-1.5, 0, 42.8, 6, 5.4), (4, 0, 42.4, 3.4, 3.4)], SHELL, step=2.1, fine=True)
    for i, (x, z) in enumerate(((-4, 1), (-2, 2.4), (0, 3), (2, 2.4), (4, 1))): m.sheet_xy("head", x, 44, z, 4, 5.5, locks(SHELL[1:], 4, 60 + i, .1 * (i - 2)), (58, 0, -12 * (i - 2)), (x, 44, z))      # bristles down the back of the head

    def face(side, s):
        m.orb("head", 2.5 * s, 40.5, -12.9, 2.05, EYE, SHELL[0], pupil=.4)                                                  # eight eyes
        m.orb("head", 1.5 * s, 45.5, -13.4, 1, EYE, SHELL[0], pupil=.4)
        m.orb("head", 4.1 * s, 45, -12.4, 1.1, EYE, SHELL[0], pupil=.4)
        m.orb("head", 5.8 * s, 41.7, -10.9, 1.3, EYE, SHELL[0], pupil=.4)
        m.bone(f"{side}_brow", "head", (.6 * s, 42.6, -13), (0, 0, 13 * s))
        m.loft(f"{side}_brow", "z", [(-14.8, 2.6 * s, 42.7, 2, .4), (-13.4, 2.7 * s, 42.7, 2.5, .6), (-10.5, 2.9 * s, 42.7, 2.5, .7)], SHELL, step=1.4, light=.12)       # angry ridge between the rows
    m.both(face)
    m.bone("jaws", "head", (0, 38, -11))

    def jaw(side, s):
        m.loft("jaws", "y", [(33.4, 1.6 * s, -13.2, 1, 1.1), (35.4, 1.7 * s, -13.3, 1.55, 1.7), (38.4, 1.6 * s, -12, 1.5, 1.8)], BAND, step=1.3)
        m.horn("jaws", ((1.7 * s, 34.2, -13.6), (3 * s, 31, -15.8), (1.1 * s, 28.2, -13)), .85, BONE, 1.15)                       # fang
        m.tube("jaws", ((4 * s, 38, -10.5), (6.2 * s, 36.4, -14), (5 * s, 32.6, -15.4)), (1, .95, .6), [(.3, SHELL), (.45, BAND), (.8, SHELL), (1.01, BAND)], 4)      # feeler
    m.both(jaw)
    return m


if __name__ == "__main__":
    small, big = night_weaver_hatchling(), night_weaver_evolved()
    hatchling_moves(small); weaver_moves(big)
    draft(11, "night-weaver", [(small, .8, "Hatchling"), (big, .62, "Evolved")])
