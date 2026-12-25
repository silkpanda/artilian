"""The mini-boss for the Dark Sky (Phase 11 Stage 3), built from a kid's own list. There is no drawing.

The Spindle (placeholder name): like the Warden, only bigger and scarier. Thin like Slender Man, brown and black, with an open chest of bare
ribs, a bare spine, four skinless arms, bent goat legs without fur, one red eye and two black ones ringed with yellow.

    python tools/art/make_dark_sky_spindle.py     # model, texture, glow layer and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/mini-boss.md.
"""

import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import EYES, close, draft, scenes  # noqa: E402
from creature_moves_picture import story  # noqa: E402
from creature_sculpt import Sculpt, hanging  # noqa: E402
from dark_sky_boss_moves import spindle_moves  # noqa: E402

BONE = art.BONE
BROWN = [(12, 9, 8), (21, 15, 12), (33, 24, 18), (48, 34, 25), (66, 47, 33), (87, 63, 43), (110, 82, 57)]
BLACK = [(7, 6, 6), (12, 10, 9), (19, 16, 14), (29, 23, 20), (42, 33, 27), (60, 47, 37)]
MEAT = [(36, 8, 9), (58, 13, 13), (84, 21, 18), (110, 32, 26), (136, 50, 40), (166, 82, 64)]
GORE = [(16, 6, 7), (26, 9, 9), (40, 13, 13), (56, 19, 17), (74, 27, 23)]
YELLOW = [(110, 80, 8), (150, 112, 12), (196, 152, 18), (230, 188, 30), (248, 216, 64), (255, 238, 136)]
BACK = ((44, 2.4), (50, 3.0), (56, 3.4), (62, 4.0), (68, 4.6), (74, 3.2), (78, .6), (84, -2.6))       # (height, how far back) down the spine


def spindle():
    m = Sculpt("spindle", 512)
    m.bone("root", None, (0, 0, 0))
    m.bone("hips", "root", (0, 44, 1))
    m.loft("hips", "y", [(40.6, 0, .6, 1.8, 1.8), (43.4, 0, .8, 3.7, 2.4), (46.4, 0, .9, 3, 2), (49, 0, 1.2, 2.2, 1.7)], BROWN, step=1.7)

    def leg(side, s):
        """Bent like a goat's, but bare skin: knee forward, hock back, up on a split hoof."""
        thigh, shin, foot = f"{side}_leg", f"{side}_shin", f"{side}_foot"
        m.bone(thigh, "hips", (2.8 * s, 43.4, .8))
        m.tube(thigh, ((2.6 * s, 43.8, .8), (6 * s, 38.4, -1.2), (4.8 * s, 29.6, -7.2)), (2, 2.4, 1.7, 1.25), BROWN, 6, detail=.9)
        m.bone(shin, thigh, (4.8 * s, 29.6, -7.2))
        m.puff(shin, 4.8 * s, 29.6, -7.4, 1.5, BROWN[1:], step=1.4)
        m.tube(shin, ((4.8 * s, 30, -7.2), (5.6 * s, 22.6, -3.4), (4.6 * s, 14.6, 6)), (1.25, 1.55, .85), [(.6, BROWN), (1.01, BLACK)], 6, detail=.9)
        m.puff(shin, 4.6 * s, 14.8, 6.2, 1.2, BLACK[1:], step=1.2)
        m.bone(foot, shin, (4.6 * s, 14.6, 6))
        m.tube(foot, ((4.6 * s, 15, 6.2), (4.9 * s, 8.6, 3.8), (4.6 * s, 2.6, .6)), (.95, .8, 1.05), BLACK, 5, light=.08)
        for k in (-1, 1): m.loft(foot, "y", [(0, (4.6 + 1.05 * k) * s, -1.2, 1, 2.3), (1.8, (4.6 + .85 * k) * s, -.5, .9, 1.8), (3.8, (4.6 + .5 * k) * s, .4, .75, 1.1)], BLACK, step=1.3, light=.14)
        m.feet[foot] = (4.6 * s, 0, 0)
    m.both(leg)

    # an open chest: skin on the back and the shoulders, nothing over the ribs
    m.bone("torso", "hips", (0, 48, 1.4), (-4, 0, 0))
    m.loft("torso", "y", [(47, 0, 1.2, 2.3, 1.8), (51, 0, 1.4, 1.9, 1.5), (55, 0, 1.6, 2.6, 1.8), (58, 0, 2, 4, 2)], BROWN, step=1.7)             # hardly any waist
    m.loft("torso", "y", [(56, 0, 2.2, 3.6, 1.6), (62, 0, 2.7, 5.4, 1.7), (69, 0, 3, 6.4, 1.8), (74, 0, 1.8, 6, 2.4)], BROWN, step=2.6)
    m.loft("torso", "y", [(56.6, 0, .9, 2.8, 1.2), (62, 0, 1.2, 4.4, 1.2), (68, 0, 1.4, 5.2, 1.3), (72.6, 0, .6, 4.6, 1.6)], GORE, step=2.6, light=-.05)       # the dark inside
    m.loft("torso", "y", [(72.4, 0, .4, 7.4, 2.4), (74.6, 0, .4, 8.8, 2.5), (76.6, 0, .2, 5.4, 2.2), (78.4, 0, -.2, 2.4, 1.8)], BROWN, step=1.4)       # the shoulders
    m.loft("torso", "y", [(60.6, 0, -5.4, .6, .5), (63, 0, -5.8, .95, .55), (70, 0, -5, 1.1, .6), (72.6, 0, -3.6, 1.3, .7)], BONE, step=1.7)               # breastbone

    def cage(side, s):
        for i, y in enumerate((71.2, 68.7, 66.2, 63.7, 61.2)):
            w = (5, 5.9, 6.3, 6.1, 5.5)[i]
            m.horn("torso", ((w * .8 * s, y + 2, 3.4), ((w + 3.4) * s, y + 1, -5.6), (.7 * s, y - 1.2, -5.5 + .3 * (i == 0))), .82, BONE, 1.05, 7)
        for y, w, far in ((58.8, 4.4, 1.9), (56.6, 3.4, 2.4)): m.horn("torso", ((w * .8 * s, y + 1.6, 3), ((w + 3) * s, y + .6, -3), (far * s, y - 1.2, -4.8)), .72, BONE, 1, 6)     # loose ones at the bottom
        m.tube("torso", ((.8 * s, 73, -3.4), (4.6 * s, 75.2, -4), (8.8 * s, 75, -.6)), (.6, .52, .7), BONE, 4)                               # collarbone
        for x, y, z, dx, dy in ((5.9, 58.6, 1, .8, 6), (6.9, 64, 1.4, .9, 5), (6.7, 73.4, -1.4, -.4, -4.4)): m.horn("torso", ((x * s, y, z), ((x + dx) * s, y + dy * .5, z - 1.6), ((x + dx * .4) * s, y + dy, z - 2)), .8, BROWN[::-1], .5, 3)     # the torn edge of the skin
    m.both(cage)

    for i, y in enumerate(np.linspace(45, 82, 15)):                                                    # the backbone, right out in the open
        z = float(np.interp(y, *zip(*BACK, strict=True))) + (1.4 if y < 78 else 1); long = 3 + 6.4 * np.sin(np.pi * min(1, (i + 1) / 13)) ** 1.5
        b = "hips" if y < 48 else "torso" if y < 78 else "neck"
        if b == "neck" and not any(g["name"] == "neck" for g in m.groups): m.bone("neck", "torso", (0, 77, -.4))
        m.loft(b, "y", [(y - .95, 0, z, 1, .9), (y, 0, z + .1, 1.25, 1.1), (y + .95, 0, z, 1, .9)], BONE[1:], step=1)
        m.horn(b, ((0, y, z + .5), (0, y - .3, z + long * .6), (0, y + long * .5, z + long)), .62, BONE, 1.3, 4)
        for s in (-1, 1) if b != "neck" else (): m.horn(b, ((.6 * s, y, z), (1.6 * s, y + .3, z + .3), (2.4 * s, y - .1, z + 1)), .42, BONE, 1, 2)

    def arm(side, s, n, shoulder, elbow, wrist, way, spread):
        """No skin from the shoulder to the wrist: bone down the middle and strings of raw muscle round it."""
        v = lambda *p: np.array((p[0] * s, p[1], p[2]), float)
        a, e, w, way = v(*shoulder), v(*elbow), v(*wrist), v(*way) / np.linalg.norm(way)
        out = v(*spread) / np.linalg.norm(spread); palm_side = np.cross(way, out)
        upper, fore, hand = f"{side}_{n}_arm", f"{side}_{n}_forearm", f"{side}_{n}_hand"
        def strings(bone, p, q, fat, ramps):
            along = (q - p) / np.linalg.norm(q - p); u = np.cross(along, (0, 0, 1.0)); u /= np.linalg.norm(u); k = np.cross(along, u)
            m.tube(bone, (p, (p + q) / 2, q), (.72, .55, .72), BONE, 3)
            for x, z, r in ((1, .25, 1), (-.75, .75, .85), (-.3, -1, .8)):
                belly = (u * x + k * z) * fat * 1.35
                m.tube(bone, (p + belly * .3 + along * .3, (p + q) / 2 + belly - along * .8, q + belly * .22 - along * .8), (.55, fat * r, .8 * fat * r, .34), ramps, 5, detail=1.5)
        m.bone(upper, "torso", a)
        m.puff(upper, a[0], a[1], a[2], 2.1, BROWN, step=1.4)
        for i, turn in enumerate(np.linspace(0, 360, 5)[:-1]):                                             # a ragged cuff where the skin stops
            r = v(np.cos(np.radians(turn)) * .4, np.sin(np.radians(turn)) * 1.1, np.cos(np.radians(turn)) * 1.4); d = (e - a) / np.linalg.norm(e - a)
            m.horn(upper, (a + r, a + r * 1.35 + d * 2.2, a + r * 1.2 + d * (3.6 + i % 2 * 1.4)), .62, BROWN[::-1], .7, 3)
        strings(upper, a, e, 1.05, MEAT)
        m.bone(fore, upper, e)
        m.puff(fore, e[0], e[1], e[2], 1.15, BONE[1:], step=1.1)
        strings(fore, e, w, .98, [(.86, MEAT), (1.01, BLACK)])
        m.bone(hand, fore, w)
        m.tube(hand, (w - way * 1.2, w + way * 1.2, w + way * 3.4), (.9, 1.3, 1.5), BLACK, 3, light=.1)
        for i, k in enumerate((-1.5, -.5, .5, 1.5)):                                                     # fingers much too long, brown at the knuckles
            base = w + way * 3 + out * k * .8; long = (6.4, 7.6, 7.4, 6)[i]
            knuckle = base + way * long * .5 + out * k * .7 + palm_side * .9; tip = base + way * long + out * k * .9 - palm_side * .4
            m.tube(hand, (base, knuckle, tip), (.6, .66, .5), [(.42, BLACK), (.64, BROWN[2:]), (1.01, BLACK)], 4, light=.1)
            m.horn(hand, (tip - way * .4, tip + way * 1.8 - palm_side * .2, tip + way * 3.4 - palm_side * 1.6), .5, BLACK[::-1], 1, 3)
        t = w + way * 1.4 - out * 1.2
        m.tube(hand, (t, t - out * 1.9 + way * 1.4, t - out * 2 + way * 4), (.6, .58, .42), BLACK, 3, light=.1)
    def arms(side, s):
        arm(side, s, "upper", (8.8, 75, .4), (19.4, 79.4, 4.4), (25.4, 62, -5.4), (-.05, -.86, -.5), (1, 0, 0))              # held up and folded, like a mantis
        arm(side, s, "lower", (6.8, 66.6, 2), (13.4, 50.6, 4.4), (14.6, 32.4, -3.2), (.05, -.97, -.22), (.5, 0, -1))              # hanging past the knees
    m.both(arms)

    m.tube("neck", ((0, 77, -.4), (0, 81.4, -1.4), (0, 86, -4.6)), (1.7, 1.15, 1.3), BROWN, 5)
    m.bone("head", "neck", (0, 85.4, -4.4), (4, 0, 11))
    def hollows(p):                                                                             # deep sockets, a hole for a nose, sunken temples
        x, y, front = np.abs(p[..., 0]), p[..., 1], p[..., 2] < -6
        dent = lambda cx, cy, rx, ry: np.exp(-(((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2))
        return front * (-.8 * dent(1.75, 90.4, 1.35, 1.4) - .8 * dent(.35, 87.9, .45, .8) - .45 * dent(0, 94.8, 1.3, 1.6)) - .3 * dent(3.6, 92, .8, 1.6)
    m.loft("head", "y", [(86.2, 0, -7, 2.3, 2.6), (88.4, 0, -6.6, 3, 3.3), (91.4, 0, -5.9, 3.5, 4), (95.2, 0, -5, 3.7, 4.3), (97.6, 0, -4.4, 2.8, 3.4), (98.9, 0, -4, 1.4, 1.9)], BROWN[:6], step=1.05, fine=True, detail=1.1, extra=hollows)
    m.loft("head", "y", [(77.6, 0, -5.2, 1.5, 1.3), (82, 0, -5.4, 2.1, 1.7), (87, 0, -6, 2.2, 2)], GORE, step=1.8, light=-.2)             # down its throat
    m.bone("jaw", "head", (0, 86.6, -4.4), (0, 0, -4))                                                        # hanging much too far open
    m.loft("jaw", "y", [(74.6, 0, -8.4, 1.1, 1.1), (76, 0, -7.8, 2, 2.2), (77.6, 0, -7.4, 2.5, 2.7), (78.6, 0, -7.2, 2.4, 2.5)], BROWN[:6], step=1, fine=True, detail=1.1)
    rng = np.random.default_rng(11)
    for i, turn in enumerate(np.linspace(-72, 72, 7)):                                                     # long uneven teeth
        x, d = np.sin(np.radians(turn)), np.cos(np.radians(turn))
        up, low = rng.uniform(2, 3.2) + (1 if i in (1, 5) else 0), rng.uniform(1.6, 2.8) + (.9 if i in (2, 6) else 0)
        m.horn("head", ((2.15 * x, 86.6, -7 - 2.3 * d), (2.2 * x, 86.4 - up * .5, -7.2 - 2.5 * d), (1.95 * x, 86.3 - up, -6.9 - 2.2 * d)), .36, BONE, 1.2, 3)
        m.horn("jaw", ((2.1 * x, 78.2, -7.2 - 2.2 * d), (2.15 * x, 78.6 + low * .5, -7.4 - 2.4 * d), (1.9 * x, 78.6 + low, -7.1 - 2.1 * d)), .34, BONE, 1.2, 3)
    m.orb("head", 0, 94.8, -9, 1.35, EYES, BLACK[0], slit=True, glint=False)                                                # the red one, in a split in the forehead
    for dx, dy, lx, ly in ((-1.5, 1.2, -.5, 2.6), (1.5, 1.1, .4, 2.4), (-1.4, -1.2, -.3, -2.4), (1.4, -1.2, .5, -2.2)): m.horn("head", ((dx, 94.8 + dy * .2, -8.9), (dx * .9, 94.8 + dy, -9.5), (lx, 94.8 + ly, -8.8)), .42, MEAT, 1, 3)
    def eye(side, s):
        m.orb("head", 1.75 * s, 90.3, -9.5, 1.25, YELLOW, BLACK[0], pupil=.68, glint=False)                                   # a black one, with yellow round it
        m.bone(f"{side}_brow", "head", (1.8 * s, 92, -9), (0, -10 * s, 17 * s))
        m.loft(f"{side}_brow", "z", [(-10.6, 1.7 * s, 92.1, 1.5, .4), (-9.4, 1.8 * s, 92.2, 2, .7), (-7, 2.2 * s, 92.2, 2, .9)], BROWN[:5], step=1.1, light=-.05)
        m.horn("head", ((3.2 * s, 89.4, -6.8), (3 * s, 88.4, -9.4), (1.2 * s, 87.2, -9.9)), .62, BROWN[1:], .8, 4)        # cheekbone
        for z, x, r in ((-6.6, 2.35, .4), (-8, 2.1, .3), (-5.2, 2.2, .45)): m.tube("head", ((x * s, 87.2, z), ((x + .35) * s, 83, z + .3), ((x - .1) * s, 78.4, z)), (r, r * .6, r), MEAT, 3)    # what is left of the cheeks
        for i, turn in enumerate((44, 72, 104, 142)):                                                       # wet black hair
            a = np.radians(turn); x, z = 3.5 * np.sin(a) * s, -4.7 - 3.9 * np.cos(a); long = (15, 23, 25, 20)[i]
            m.sheet_xy("head", x, 97.4 - long, z, 3.8 if i else 1.7, long, hanging(BLACK, 3 if i else 2, 70 + i * 2 + (s > 0), .12 * s), (0, -turn * s, 0), (x, 97.4, z))
    m.both(eye)
    m.sheet_xy("head", 0, 81, -.4, 4, 16.4, hanging(BLACK, 3, 91), (0, 180, 0), (0, 97, -.4))
    return m


if __name__ == "__main__":
    boss = spindle(); spindle_moves(boss)
    draft(28, "spindle", [(boss, .95, "Mini-boss")], [("Warden", .9, 2.9)])
    close("spindle", "30-spindle-close.png")
    n = "spindle"
    story([(n, "idle", 1, "Idle"), (n, "walk", 3, "Walking"), (n, "telegraph", 1, "Winding up"), (n, "attack", 1, "Attack"), (n, "idle", .3, "Idle")], scenes.DRAFT / "39-spindle-moves.gif", room=.62, up=3)
