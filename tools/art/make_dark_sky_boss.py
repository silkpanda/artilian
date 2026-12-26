"""The final boss of the Dark Sky (Phase 11 Stage 4), from the kids' description. There is no drawing.

The Blackout (placeholder name): black, two legs, five long arms. The fifth arm comes over from behind and holds a hand across its face. The storm
is inside it, and shows through the cracks.

    python tools/art/make_dark_sky_boss.py     # models, textures, glow layers and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/final-boss.md.
"""

import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import close, draft, scenes  # noqa: E402
from creature_moves_picture import story  # noqa: E402
from creature_sculpt import Sculpt, hand, hanging  # noqa: E402
from dark_sky_boss_moves import blackout_moves  # noqa: E402

BOLT = art.BOLT
INK = [(4, 4, 6), (8, 8, 11), (13, 14, 18), (20, 21, 27), (29, 31, 39), (42, 45, 56), (60, 64, 78)]
CLAW = [(16, 17, 22), (28, 30, 37), (46, 49, 59), (72, 76, 88), (106, 111, 124)]


def blackout(name="blackout", bare=False):
    m = Sculpt(name, 1024)
    m.bone("root", None, (0, 0, 0))
    m.bone("hips", "root", (0, 46, 2))
    m.loft("hips", "y", [(38.6, 0, 2, 4.4, 3.8), (43, 0, 2, 7.4, 5.4), (48, 0, 1.8, 6.8, 5), (52, 0, 1.4, 5.6, 4.4)], INK, step=2.7)

    def leg(side, s):
        thigh, shin = f"{side}_leg", f"{side}_shin"
        m.bone(thigh, "hips", (5.4 * s, 44, 1.6))
        m.tube(thigh, ((5 * s, 45, 1.6), (12 * s, 37, -5), (9.6 * s, 24.4, -7)), (4.8, 5, 3.1), INK, 5)
        m.bone(shin, thigh, (9.6 * s, 24.4, -7))
        m.horn(shin, ((9.6 * s, 24, -8.6), (9.8 * s, 27, -12), (9.9 * s, 31, -12.6)), 1.5, CLAW, 1, 4)
        m.tube(shin, ((9.6 * s, 25.4, -7), (11.4 * s, 15, 2.4), (10 * s, 4, 2)), (3.1, 3.6, 2.1), INK, 5)
        foot = f"{side}_foot"
        m.bone(foot, shin, (10 * s, 4, 2))
        m.loft(foot, "z", [(-5.4, 10.4 * s, 1.8, 3.2, 1.5), (-1, 10.2 * s, 2.5, 3.6, 2.4), (4.4, 10 * s, 2.2, 2.6, 2)], INK, step=2.6)
        for k in (-1, 0, 1): m.horn(foot, (((10.4 + 2.1 * k) * s, 1.9, -5), ((10.5 + 2.6 * k) * s, 2.3, -8), ((10.5 + 2.9 * k) * s, .3, -10.4)), 1, CLAW, 1, 3)
        m.feet[foot] = (10 * s, 0, 0)
    m.both(leg)

    m.bone("torso", "hips", (0, 50, 1.6))
    m.loft("torso", "y", [(49, 0, 1.6, 5.4, 4.2), (56, 0, 1.2, 5.6, 4.4), (64, 0, 0, 9, 6), (74, 0, -1.8, 13.4, 7.6), (82, 0, -3.4, 14, 8), (89, 0, -4.6, 9, 6.6), (93, 0, -6, 4.4, 4.4)], INK, step=2.8)
    front = lambda y: float(np.interp(y, (49, 56, 64, 74, 82, 89), (-2.8, -3.4, -6.2, -9.7, -11.7, -11.4))) - .3
    crack = lambda pts, w: m.bolt("torso", [(x, y, front(y) + abs(x) ** 2 * .035) for x, y in pts], w, BOLT)            # the storm, showing through
    crack([(.6, 87), (-1.8, 82), (1.4, 79.6), (-1.2, 73), (1.6, 70.6), (-.4, 63.6), (1.2, 61.4), (.2, 54)], (1, .9, 1.05, .85, .8, .6, .5))
    crack([(-1.4, 81), (-5, 82.6), (-5.8, 79), (-9.4, 80.4)], (.7, .55, .4)); crack([(1.4, 79), (4.6, 76.4), (6, 78.4), (9.4, 74.2)], (.7, .55, .4))
    crack([(-1, 72.4), (-4.2, 69), (-5.6, 70.6), (-7.6, 66)], (.6, .5, .35)); crack([(1.4, 70), (4, 66), (5.4, 66.8), (6.4, 62.4)], (.55, .45, .35))
    def rib(side, s):
        for i, y in enumerate((79.6, 74.6, 69.8, 65.2)): m.horn("torso", (((12.4 - i * 1.5) * s, y + 2.4, -4.4 + i * .8), ((12 - i * 1.4) * s, y + 1.6, front(y) - 2.2), ((3 + .5 * i) * s, y - 1.6, front(y) - .5)), 1.25, INK[2:], 1, 5)
    m.both(rib)
    for i, y in enumerate((54, 60, 66, 72, 78, 84)): m.horn("torso", ((0, y, float(np.interp(y, (54, 64, 82, 88), (5.4, 5.8, 4.4, 2)))), (0, y + 1, 10.6 + i * .5), (0, y + 6, 13.6 + i * .5)), 1.5, CLAW, 1.2, 4)
    for i, (x, z, turn) in enumerate(((-4.6, -3, 16), (0, -4, 0), (4.8, -2.8, -16), (7.6, 1.6, -80), (-7.6, 1.6, 80), (4, 6.8, -160), (-4, 6.8, 160))): m.sheet_xy("hips", x, 21 + i % 3 * 3, z, 7.6, 29 - i % 3 * 3, hanging(INK[:6], 4, 50 + i, .08), (4, turn, 0), (x, 50, z))     # rags of dark

    def limb(n, start, bow1, elbow, bow2, wrist, way, face, thumb, thick=1.0, lift=(0, 0, 0)):
        upper, fore, palm = f"{n}_arm", f"{n}_forearm", f"{n}_hand"
        m.bone(upper, "torso", start)
        m.tube(upper, (start, bow1, elbow), (3.9 * thick, 3.4 * thick, 2.3 * thick), INK, 6)
        m.bone(fore, upper, elbow, lift)
        e = np.array(elbow, float); back = e - (np.array(start, float) + np.array(wrist, float)) / 2; back /= np.linalg.norm(back)
        m.horn(fore, (e, e + back * 3.4, e + back * 7 + (0, 1.6, 0)), 1.7 * thick, CLAW, 1, 4)
        m.tube(fore, (elbow, bow2, wrist), (2.3 * thick, 3.1 * thick, 1.7 * thick), INK, 6)
        m.bone(palm, fore, wrist)
        hand(m, palm, wrist, way, face, 2.15 * thick, INK, CLAW, long=6.2, curl=.9, thumb=thumb, spread=.55)
        w = np.array(wrist, float); c = (e * .3 + w * .7)
        return e, w, c
    def arms(side, s):
        v = lambda *p: (p[0] * s, p[1], p[2])
        m.puff("torso", 14.6 * s, 84, -2.4, 6, INK, step=2.4)
        for x, y, z in ((15, 88, -1), (18.6, 85.6, 1)): m.horn("torso", (v(x, y, z), v(x + 2, y + 4, z + 2), v(x + 6, y + 8.6, z + 4)), 1.6, CLAW, 1, 4)
        limb(f"{side}_upper", v(15.4, 84, -2.4), v(24, 93, 2), v(34, 88, 6), v(42, 74, 1), v(42, 56, -13), v(-.06, -.9, -.44), v(-.3, .3, -1), -s)
        limb(f"{side}_lower", v(11.6, 70, 0), v(20, 66, 6), v(24.6, 52, 9), v(27.6, 40, 2), v(24.6, 28, -11), v(0, -.96, -.28), v(-.4, .2, -1), -s, .9)
        m.sheet_xy(f"{side}_upper_arm", 25 * s, 74, 2.6, 13, 15, hanging(INK[:6], 5, 70 + (s > 0), .1 * s), None, None)
        m.sheet_xy(f"{side}_upper_forearm", 40.4 * s, 58, 2.4, 7, 18, hanging(INK[:6], 3, 74 + (s > 0), .1 * s), None, None)
    m.both(arms)

    m.bone("neck", "torso", (0, 89, -6))
    m.tube("neck", ((0, 88, -5), (0, 92, -8), (0, 93, -13)), (4.6, 3.8, 4), INK, 3)
    m.bone("head", "neck", (0, 92, -11), (6, 0, 0))
    m.loft("head", "y", [(80.4, 0, -16, 2.6, 2.8), (83, 0, -15.6, 4.8, 5), (88, 0, -15, 6.2, 6.4), (94, 0, -14, 6.4, 6.8), (99.4, 0, -12.8, 5, 5.8), (102.6, 0, -11.6, 2.4, 3)], INK, step=1.8, fine=True)
    skin = lambda x, y, r, deep, z: z - deep * np.sqrt(max(0, 1 - (x / r) ** 2)) - .5                             # how far out the face is
    grin = [(x, 84.9 + .16 * x ** 2, skin(x, 86, 6, 6.2, -15.2)) for x in np.linspace(-5.4, 5.4, 10)]
    m.bolt("head", grin, (.8, 1.2, 1.5, 1.7, 1.8, 1.7, 1.5, 1.2, .8), BOLT)                                              # it grins, ear to ear
    for i, x in enumerate(np.linspace(-4.9, 4.9, 10)):
        y, z, long = 84.9 + .16 * x ** 2, skin(x, 86, 6, 6.2, -15.2) - .8, 2.5 - .22 * abs(x)
        m.horn("head", ((x, y + long, z + .9), (x, y + long * .4, z), (x * .98, y - long * .75, z + .1)), .66, INK[1:4], 1.1, 3)
        if i < 9: m.horn("head", ((x + .54, y - long, z + .9), (x + .54, y - long * .4, z), (x + .54, y + long * .55, z + .1)), .56, INK[1:4], 1.1, 3)
    def eye(side, s):                                                                                      # two slashes of light, no pupils
        m.bolt("head", [(x * s, y, skin(x, y, 6.6, 6.8, -14.1)) for x, y in ((5.3, 96), (4, 94.4), (2.6, 93), (1.2, 92.3))], (.55, 1, .6), BOLT)
    m.both(eye)
    def brow(side, s):
        m.horn("head", ((6.2 * s, 98.6, -16.4), (3.6 * s, 97, -20.8), (.5 * s, 94, -21.6)), 1.2, INK[1:], 1, 4)
        for x, y, z, dx, dy in ((4.6, 99, -11, 5, 11), (2.4, 101.4, -11, 2.4, 13)): m.horn("head", ((x * s, y, z), ((x + dx * .8) * s, y + dy * .4, z + 2), ((x + dx) * s, y + dy, z + 5)), 1.3, CLAW, 1, 5)
    m.both(brow)
    limb("fifth", (0, 85, 3), (0, 100, 18), (0, 117, 10), (0, 122, -8), (0, 106, -23.4), (0, -1, .06), (0, 0, 1), 1, .95, (58, 0, 10) if bare else (0, 0, 0))              # and hides its face
    return m


if __name__ == "__main__":
    boss = blackout(); blackout_moves(boss)
    draft(34, "blackout", [(boss, 1.2, "Covered"), (blackout("blackout_bare", True), 1.2, "Uncovered")], [("Warden", .9, 2.9)])
    close("blackout", "37-blackout-close.png", 24, -2, (0, 0, 1, .6))
    close("blackout_bare", "38-blackout-close-uncovered.png", 24, -2, (0, 0, 1, .62))
    n = "blackout"
    story([(n, "idle", 1, "Idle"), (n, "walk", 3, "Walking"), (n, "telegraph", 1, "Winding up"), (n, "attack", 1, "Attack"), (n, "idle", .3, "Idle")], scenes.DRAFT / "41-blackout-moves.gif", room=.6, up=4)
