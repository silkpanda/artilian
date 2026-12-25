"""The third enemy for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

The Seraph (placeholder name): think of a biblically accurate angel. A person with four legs, eight arms and ten eyes: one in every palm and two in
its face. The arms fan out the way wings would.

    python tools/art/make_dark_sky_seraph.py     # model, texture, glow layer and pictures, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/enemies.md.
"""

import math
import sys
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
from creature_draft import close, draft, scenes  # noqa: E402
from creature_moves_picture import story  # noqa: E402
from creature_sculpt import Sculpt, hand, hanging  # noqa: E402
from dark_sky_enemy_moves import seraph_moves  # noqa: E402

STONE = [(74, 74, 80), (104, 104, 109), (134, 134, 137), (163, 162, 162), (190, 188, 184), (212, 209, 202), (228, 225, 217)]
HOLY = (201, 138, 34), (242, 190, 74), (255, 240, 176)                          # the wheels: dark, main, edge. Never darker than the first: brown reads as brass, not light
HOLIER = (222, 168, 66), (255, 217, 120), (255, 246, 206)
HALO = (0, 46, 10)                                                               # far enough back that the leaning wheel never touches the skull
VOID = [(4, 4, 6), (8, 8, 10), (14, 13, 16), (22, 20, 24)]
EYE = art.BOLT[1:6]


def seraph():
    m = Sculpt("seraph", 512)
    m.bone("root", None, (0, 0, 0))
    m.bone("hips", "root", (0, 22, 1))
    m.loft("hips", "y", [(18.6, 0, 1, 1.6, 2.4), (20.6, 0, 1, 2.8, 3.8), (23, 0, .8, 2.6, 3), (25.4, 0, .4, 1.9, 1.7)], STONE, step=1.4, detail=.5)

    def legs(side, s):
        for n, hip, knee, foot in (("front", (1.7, 20.6, -1), (4.6, 12.4, -5.4), (4, 1.6, -3.6)), ("back", (1.8, 20.6, 3), (5.4, 12.8, 7.6), (5, 1.6, 6.4))):
            v = lambda p, y=0.0: (p[0] * s, p[1] + y, p[2])
            upper, lower = f"{side}_{n}_leg", f"{side}_{n}_shin"
            m.bone(upper, "hips", v(hip))
            m.tube(upper, (v(hip), ((hip[0] + knee[0]) / 2 * s + .7 * s, 17.4, (hip[2] + knee[2]) / 2), v(knee)), (1.35, 1.35, .85), STONE, 4, detail=.4)
            m.bone(lower, upper, v(knee))
            m.tube(lower, (v(knee, .3), ((knee[0] + foot[0]) / 2 * s, 7.4, (knee[2] + foot[2]) / 2 + 1), v(foot)), (.85, 1, .55), STONE, 4, detail=.4)
            m.horn(lower, (v(foot, .5), (foot[0] * s, 1, foot[2] - 1), (foot[0] * s, 0, foot[2] - 1.9)), .72, STONE[2:], 1, 3)               # up on its toes
            m.feet[lower] = (foot[0] * s, 0, foot[2] - 1.9)
    m.both(legs)
    for i, (x, z, turn) in enumerate(((-2, -1.9, 8), (1.2, -2.3, -4), (2.9, .6, -70), (-3, .8, 70), (0, 4.4, 180), (2.3, 3.6, -140), (-2.3, 3.6, 140))): m.sheet_xy("hips", x, 9 + i % 3, z, 4.6, 14.6 - i % 3, hanging(STONE[1:], 3, 20 + i), (5, turn, 0), (x, 23.6, z))    # a torn robe

    m.bone("torso", "hips", (0, 25, .4))
    ribs = lambda p: -.24 * (np.sin(p[..., 1] * 3.4 + np.abs(p[..., 0]) * .9) > .35) * (p[..., 2] < 0) * (p[..., 1] < 33.4) * (np.abs(p[..., 0]) > .5)
    m.loft("torso", "y", [(24.6, 0, .4, 1.8, 1.6), (27, 0, .3, 2, 1.7), (30.4, 0, 0, 3.2, 2.3), (34, 0, .2, 3.7, 2.3), (36.6, 0, .4, 2.5, 1.8), (38, 0, .2, 1.2, 1.2)], STONE, step=1.3, fine=True, detail=.4, extra=ribs)

    way = lambda deg, s: np.array((math.sin(math.radians(deg)) * s, math.cos(math.radians(deg)), 0))
    def arms(side, s):
        for i, deg in enumerate((20, 55, 90, 126)):
            start = np.array(((1.6 + .6 * min(i, 2)) * s, 35.4 - i * 1.5, 1.7 + i * .25))
            elbow, wrist = start + way(deg - 20, s) * 9.4 + (0, 0, 1.8), start + way(deg, s) * 18 - (0, 0, .6)
            upper, fore, palm = f"{side}_arm_{i + 1}", f"{side}_forearm_{i + 1}", f"{side}_hand_{i + 1}"
            m.bone(upper, "torso", start)
            m.tube(upper, (start, (start + elbow) / 2 + way(deg - 110, s) * .5, elbow), (1.15, 1.1, .8), STONE, 3, detail=.4)
            m.bone(fore, upper, elbow)
            m.tube(fore, (elbow, (elbow + wrist) / 2 + way(deg - 110, s) * .4, wrist), (.85, 1, .6), STONE, 3, detail=.4)
            for b, p, q, long in ((upper, start, elbow, 6), (fore, elbow, wrist, 5)):                             # feathers down the trailing edge, so the arms read as wings
                mid = (p + q) / 2 + (0, 0, .5); run = q - p; down = math.degrees(math.atan2(run[1], run[0])) + (180 if s < 0 else 0)
                m.sheet_xy(b, mid[0], mid[1] - long, mid[2], float(np.linalg.norm(run)), long, hanging(STONE[1:], 6, 40 + i * 2 + (s > 0), .1 * s), (0, 0, down), mid)
            m.bone(palm, fore, wrist)
            hand(m, palm, wrist, way(deg + 6, s), (0, 0, -1), .92, STONE[1:], STONE[::-1], long=4.4, curl=.8, thumb=-s, spread=.75)
            c = wrist + way(deg + 6, s) * 1.9
            m.orb(palm, c[0], c[1], c[2] - 1.3, 1.2, EYE, STONE[0], pupil=.36, glint=False)                          # eight of the ten eyes
    m.both(arms)

    m.bone("neck", "torso", (0, 37.4, .2))
    m.tube("neck", ((0, 37.4, .2), (0, 39.4, -.2), (0, 41.6, -.8)), (1.1, .85, 1), STONE, 3, light=-.08, detail=.4)
    m.bone("head", "neck", (0, 41.4, -.8), (0, 0, -7))
    cracks = lambda p: -.7 * ((np.abs(p[..., 0] - .5 * np.sin(p[..., 1] * 2.1) + .9 - (p[..., 1] - 46) * .22) < .17) | ((np.abs(p[..., 0] - 1.6 + .4 * np.sin(p[..., 1] * 2.7)) < .15) & (p[..., 1] < 45.6))) * (p[..., 2] < -2) - 1.1 * (np.hypot((np.abs(p[..., 0]) - 1.35) / 1.25, (p[..., 1] - 46.4) / 1.25) < 1) * (p[..., 2] < -2.4) - 1.2 * ((np.abs(np.abs(p[..., 0]) - 1.4) < .3) & (p[..., 1] < 46) & (p[..., 1] > 41.6 + 1.3 * (p[..., 0] > 0))) * (p[..., 2] < -2)      # sockets, and black tears
    m.loft("head", "y", [(39.2, 0, -1.9, 1.2, 1.8), (41, 0, -1.6, 2, 2.6), (45, 0, -1.1, 2.7, 3), (48, 0, -.8, 2.7, 3), (50.2, 0, -.5, 1.5, 1.8)], STONE, step=1, fine=True, detail=.35, extra=cracks)
    m.loft("head", "z", [(-4.5, 0, 42.3, .85, 1.7), (-3, 0, 42.3, 1, 1.9)], VOID, step=1.6, light=-.2)             # singing, or screaming
    m.both(lambda side, s: m.orb("head", 1.5 * s, 46.4, -4.1, 1.2, EYE, STONE[1], pupil=.36, glint=False))                    # the other two

    m.both(lambda side, s: m.horn("head", ((1.5 * s, 45.4, -4.4), (1.6 * s, 43.6, -4.3), (1.5 * s, 41.4 - .8 * s, -3.9)), .36, VOID, 1, 3))      # black tears

    def ring(bone, r, thick, colors, count, blades=0):
        """A wheel standing behind the head. All of it glows. The outer edge is the brightest."""
        dark, main, edge = (np.array(c, np.uint8) for c in colors)
        def paint(p, face, mid=0.0):
            out = np.full((*p.shape[:-1], 4), 255, np.uint8); out[..., :3] = main
            if face in ("north", "south"): out[p[..., 1] > mid, :3] = edge
            if face == "down": out[..., :3] = dark
            return out, np.ones(p.shape[:-1], bool)
        for i in range(count):
            a = math.tau * i / count; long = math.tan(math.pi / count) * r * 1.06; deep = .55 - .04 * (i % 2)                  # every other piece a hair thinner, so they never flicker
            mid = np.array((math.sin(a) * r, HALO[1] + math.cos(a) * r, HALO[2])); spin = (0, 0, -math.degrees(a))
            m.box(bone, mid - (long, thick, deep), mid + (long, thick, deep), lambda p, face, y=mid[1]: paint(p, face, y), spin, mid)
            if blades and i % (count // blades) == 0:                                                # a stepped blade, wide at the rim
                for (lo, hi), wide, d in (((.6, 2.4), 1.5, .44), ((2.2, 4.2), .95, .38), ((4, 5.8), .4, .32)):
                    m.box(bone, mid + (-wide, lo, -d), mid + (wide, hi, d), lambda p, face, x=mid[0], w=wide: paint(np.stack((p[..., 0], np.abs(p[..., 0] - x), p[..., 2]), -1), face, w * .45), spin, mid)
    m.bone("wheel", "neck", HALO); ring("wheel", 14.5, 1, HOLY, 18, 6)
    m.bone("inner_wheel", "neck", HALO, (24, 26, 0)); ring("inner_wheel", 7.5, .75, HOLIER, 16)                  # a wheel inside a wheel, leaning about 35 degrees
    return m


if __name__ == "__main__":
    angel = seraph(); seraph_moves(angel)
    draft(31, "seraph", [(angel, .72, "Enemy")])
    close("seraph", "33-seraph-close.png", 14, -4, (0, 0, 1, .66))
    n = "seraph"
    story([(n, "idle", 1, "Idle"), (n, "walk", 1.25, "Chasing"), (n, "attack", 1, "Attack"), (n, "idle", .2, "Idle"), (n, "attack", 1, "Attack")], scenes.DRAFT / "40-seraph-moves.gif", room=.6, up=1)
