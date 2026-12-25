"""Generate the Dark Sky textures (Phase 11 Stage 2): blocks, plants, sky and particles.

    python tools/art/make_dark_sky_art.py            # drafts, into qa/reference/dark-sky/draft/textures
    python tools/art/make_dark_sky_art.py --ship     # into the mod's assets. Only after the owner approved the drafts.

The look is a horror movie: black, ash and bone, cold white lightning, one dim amber lamp color.
Red is saved for the red rain and the pools it turns. Nothing else here may use it, or the red rain stops being a shock.
"""

import argparse
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
DRAFT = ROOT / "qa/reference/dark-sky/draft/textures"
SHIP = ROOT / "src/main/resources/assets/artilian/textures"

STONE = [(9, 10, 13), (15, 17, 21), (22, 25, 30), (31, 34, 41), (42, 46, 54), (57, 62, 71), (76, 81, 91)]
TURF = [(18, 19, 18), (28, 30, 27), (40, 42, 37), (55, 56, 48), (74, 73, 62), (102, 98, 84)]
BARK = [(10, 9, 10), (18, 16, 17), (28, 25, 26), (40, 36, 36), (54, 49, 48), (72, 66, 63)]
PLANK = [(30, 28, 27), (44, 41, 39), (58, 54, 51), (72, 68, 63), (88, 83, 77), (108, 102, 94)]
LEAF = [(20, 21, 22), (30, 32, 32), (42, 44, 43), (57, 59, 56), (76, 77, 72), (98, 98, 90)]
CLOUD = [(16, 17, 20), (24, 26, 30), (34, 37, 42), (47, 50, 56), (63, 66, 73), (82, 86, 93), (106, 110, 117)]
BONE = [(70, 64, 54), (110, 102, 86), (150, 141, 120), (188, 178, 154), (218, 209, 186), (240, 234, 216)]
BOLT = [(34, 40, 52), (58, 68, 86), (100, 114, 138), (160, 176, 198), (204, 216, 230), (234, 241, 248), (255, 255, 255)]
LAMP = [(58, 34, 10), (98, 60, 16), (146, 94, 26), (186, 128, 42), (212, 154, 58), (222, 172, 82)]
BLOOD = [(52, 4, 10), (92, 8, 16), (138, 12, 22), (166, 18, 28), (190, 26, 36), (212, 42, 42)]       # the red rain, and the pools it turns
RAIN = [(34, 40, 50), (54, 64, 78), (80, 94, 112), (112, 128, 148), (150, 166, 184), (196, 208, 220)]


def noise(size, seed, blur=1, stretch=(1, 1)):
    """Smooth noise from 0 to 1 that repeats without a seam. stretch smears it along y or x."""
    n = np.random.default_rng(seed).random((size, size))
    for _ in range(blur):
        for axis, times in enumerate(stretch):
            for _ in range(times):
                n = (np.roll(n, 1, axis) + 2 * n + np.roll(n, -1, axis)) / 4
    ranks = n.ravel().argsort().argsort().reshape(n.shape)      # even spread, so every color of the ramp is used
    return ranks / (n.size - 1)


def ramp(values, colors):
    """Pick one color per pixel. No blending: Minecraft textures are hard-edged."""
    index = np.clip((values * len(colors)).astype(int), 0, len(colors) - 1)
    out = np.zeros((*values.shape, 4), np.uint8)
    out[..., :3] = np.array(colors, np.uint8)[index]
    out[..., 3] = 255
    return out


def dot(a, x, y, color, alpha=255):
    a[y % a.shape[0], x % a.shape[1]] = (*color, alpha)


VEIN = [(7, 0), (7, 1), (6, 2), (6, 3), (5, 4), (6, 5), (7, 6), (8, 6), (9, 7), (9, 8), (8, 9), (7, 10), (7, 11), (8, 12), (8, 13), (7, 14), (7, 15)]
FORK = [(10, 9), (11, 9), (12, 10), (12, 11), (13, 12)]          # a dead end, so a floor of these is not a net


def thunderstone():
    """Layered blue-black rock with chipped ledges."""
    y = np.arange(16)[:, None]
    v = noise(16, 11, 1, (0, 2)) * 0.62 + 0.12 + 0.13 * np.sin(y / 16 * math.tau * 2)
    a = ramp(np.clip(v, 0, 0.84), STONE)
    for row, start, length in ((3, 1, 6), (3, 10, 4), (7, 5, 7), (11, 0, 5), (11, 9, 6), (15, 3, 8)):
        for i in range(length):
            dot(a, start + i, row, STONE[0])
            dot(a, start + i, row + 1, STONE[5] if i % 3 else STONE[6])
    return a


def charged_thunderstone():
    """The same rock with a lightning vein. Four frames: a pulse runs down the vein."""
    frames = []
    for f in range(4):
        a = thunderstone()
        for path, shift in ((VEIN, 0), (FORK, 2)):
            for i, (x, y) in enumerate(path):
                heat = 0.5 + 0.5 * math.cos((i / 16 - (f + shift) / 4) * math.tau)
                dot(a, x, y, BOLT[3 + round(3 * heat)])
                for dx in (-1, 1):
                    if (x + dx, y) not in VEIN + FORK:
                        dot(a, x + dx, y, BOLT[round(1.4 * heat)])
        frames.append(a)
    return np.concatenate(frames)


def storm_turf_top():
    a = ramp(noise(16, 21, 1, (1, 1)), [*TURF[:4], (64, 64, 55), (76, 74, 63)])
    for x, y in ((3, 2), (11, 5), (6, 9), (14, 12), (2, 13)):       # dead stalks
        dot(a, x, y, TURF[5])
        dot(a, x + 1, y + 1, TURF[4])
    return a


def storm_turf_side():
    a, turf = thunderstone(), ramp(noise(16, 22, 1, (1, 0)), TURF)
    for x, depth in enumerate((4, 5, 3, 4, 6, 4, 3, 5, 7, 4, 3, 4, 5, 6, 4, 3)):
        a[:depth, x] = turf[:depth, x]
        dot(a, x, depth, STONE[0])
        dot(a, x, 0, TURF[4] if x % 3 else TURF[5])
    dot(a, 4, 6, BONE[2])
    dot(a, 5, 7, BONE[1])
    for x, y, c in ((10, 11, 2), (11, 11, 3), (12, 11, 3), (13, 11, 2), (10, 12, 1), (13, 12, 1), (14, 12, 2)): dot(a, x, y, BONE[c])
    return a


def thundercloud():
    """Fat, soft puffs lit from above. Soft to land on, so nothing in it is black or sharp."""
    v, (yy, xx) = np.full((16, 16), 0.2), np.mgrid[:16, :16]
    for cx, cy, r in ((14, 1, 5.5), (5, 3, 5.8), (11, 8, 5.6), (2, 11, 5.4), (8, 14, 4.6)):        # each puff sits in front of the last
        dx, dy = (xx - cx + 8) % 16 - 8, (yy - cy + 8) % 16 - 8
        inside = np.hypot(dx, dy) < r
        v[inside] = (0.52 - 0.40 * dy / r - 0.16 * dx / r + (noise(16, 31, 1, (1, 1)) - 0.5) * 0.12)[inside]
    return ramp(np.clip(v, 0, 0.99), [(46, 50, 56), (54, 58, 65), (64, 68, 75), (76, 80, 87), (90, 94, 101), (106, 110, 117)])


def stormglass():
    """A filthy, cracked window with a handprint on the inside."""
    a = ramp(noise(16, 41, 1, (1, 1)), RAIN[:3])
    a[..., 3] = 105
    for i in range(16):
        for x, y in ((i, 0), (0, i), (i, 15), (15, i)): dot(a, x, y, PLANK[1] if x == 0 or y == 0 else PLANK[0])
    for x, y in ((14, 1), (13, 2), (12, 3), (11, 3), (10, 4), (11, 5), (12, 6), (12, 7), (13, 8), (14, 9)): dot(a, x, y, RAIN[5], 220)
    palm = [(x, y) for x in range(5, 10) for y in range(9, 13)]
    fingers = [(4, 7), (4, 6), (5, 8), (6, 8), (6, 6), (6, 5), (6, 7), (8, 8), (8, 7), (8, 6), (8, 5), (9, 8), (10, 7), (10, 6), (11, 11), (12, 10), (10, 11)]
    for x, y in palm + fingers: dot(a, x, y, BONE[4], 160)
    for x, y in ((6, 13), (6, 14), (9, 13), (7, 10), (8, 11)): dot(a, x, y, BONE[2], 105)       # smeared downward
    return a


def boltwood_log():
    a = ramp(noise(16, 51, 1, (4, 0)) * 0.86, BARK)
    for x in (2, 6, 11, 14):
        for y in range(16):
            if (y + x) % 7:
                dot(a, x, y, BARK[0])
    for x, y in ((8, 3), (9, 4), (9, 5), (8, 6), (4, 10), (4, 11), (5, 12), (13, 8), (13, 9)): dot(a, x, y, BARK[5])
    return a


def boltwood_log_face():
    """The bark has grown around a face. One side of one log in each tree."""
    a, bare = boltwood_log(), [(62, 56, 52), (70, 63, 58), (78, 71, 65)]
    for y in range(1, 16):                                                          # pale bare wood, so the holes show from far off
        for x in range(1, 15):
            if y < 9 or 3 < x < 12: dot(a, x, y, bare[(x * 5 + y * 3) % 7 // 3])
    for left in (2, 10):
        for y in range(3, 7):
            for x in range(left, left + 4):
                if (x, y) not in ((left, 3), (left + 3, 3), (left if left > 8 else left + 3, 6)): dot(a, x, y, (0, 0, 0))
        for x in range(left, left + 4): dot(a, x, 2, PLANK[5])
    for y in range(8, 16):
        half = (1, 2, 3, 3, 3, 3, 2, 1)[y - 8]
        for x in range(8 - half, 8 + half): dot(a, x, y, (0, 0, 0))
    for x, y in ((6, 10), (9, 11), (7, 14)): dot(a, x, y, BARK[2])                  # strands across the mouth
    for y in (7, 8, 9): dot(a, 3, y, BARK[0]); dot(a, 12, y, BARK[0])               # it has been crying
    return a


def boltwood_log_top():
    yy, xx = np.mgrid[:16, :16]
    d = np.maximum(abs(xx - 7.5), abs(yy - 7.5)) * 0.6 + np.hypot(xx - 7.5, yy - 7.5) * 0.4
    a = ramp(np.clip(0.5 + 0.26 * np.sin(d * 2.5) + (noise(16, 52) - 0.5) * 0.22, 0, 0.99), PLANK)
    edge = (np.minimum(np.minimum(xx, 15 - xx), np.minimum(yy, 15 - yy)) == 0)
    a[edge] = ramp(noise(16, 53) * 0.7, BARK)[edge]
    for x, y in [(x, y) for x in range(5, 9) for y in range(7, 10)] + [(6, 6), (7, 6), (9, 8), (9, 9), (7, 10), (8, 10)]: dot(a, x, y, (4, 3, 4))          # rotten hollow
    for x, y in ((8, 6), (4, 8), (6, 10)): dot(a, x, y, BARK[1])
    return a


def boltwood_planks():
    a = ramp(noise(16, 54, 1, (0, 4)) * 0.8 + 0.18, PLANK)
    for board, joint in enumerate((11, 4, 14, 7)):
        y = board * 4
        for x in range(16):
            dot(a, x, y + 3, BARK[2])
            if x % 5:
                dot(a, x, y, PLANK[5])
        for dy in range(3):
            dot(a, joint, y + dy, BARK[2])
        dot(a, joint + 2, y + 1, BARK[3])
    return a


def boltwood_leaves():
    """Rags of dead leaves and web, hanging down."""
    a = ramp(noise(16, 56, 1, (3, 0)), LEAF)
    a[noise(16, 55, 1, (4, 0)) < 0.5] = 0
    for x, top, length in ((1, 2, 7), (5, 8, 6), (9, 0, 7), (13, 6, 7)):             # the longest rags
        for i in range(length):
            for d in (0, 1):
                if d == 0 or i < length - 2: dot(a, x + d, top + i, LEAF[4 - (i > 3) - d])
    for x, y in ((3, 4), (4, 5), (11, 3), (12, 2)): dot(a, x, y, LEAF[5])
    return a


def boltwood_sapling():
    """A bare twig, bent like a hand coming up."""
    a = np.zeros((16, 16, 4), np.uint8)
    for path in ([(7, 15), (7, 14), (7, 13), (8, 12), (8, 11), (8, 10)], [(7, 10), (6, 9), (5, 8), (5, 7), (4, 6), (4, 5), (5, 4)],
                 [(8, 9), (8, 8), (7, 7), (7, 6), (7, 5), (7, 4), (8, 3), (8, 2)], [(9, 9), (10, 8), (10, 7), (11, 6), (11, 5), (10, 4), (10, 3)],
                 [(9, 11), (10, 11), (11, 10), (12, 9), (13, 9), (13, 8)]):
        for i, (x, y) in enumerate(path): dot(a, x, y, PLANK[4] if i > 4 else BARK[3 + i % 3])
        dot(a, *path[-1], (125, 114, 100))                                          # pale fingertips
    for x, y in ((8, 15), (8, 14), (8, 13), (9, 12), (9, 10)): dot(a, x, y, BARK[1])
    return a


def bone_bloom():
    """A flower that is a skeleton's hand, reaching up. Glows faintly."""
    a = np.zeros((16, 16, 4), np.uint8)
    for y in range(11, 16): dot(a, 7, y, BONE[2 - (y > 13)]); dot(a, 8, y, BONE[1 - (y > 13)])
    for x in range(5, 11):
        for y in range(8, 11): dot(a, x, y, BONE[4 if y == 8 else 3 if x % 2 else 1])
    for path in ([(5, 7), (4, 6), (4, 5), (3, 4), (3, 3)], [(6, 7), (6, 6), (6, 5), (6, 4), (6, 3), (6, 2), (6, 1)], [(8, 7), (8, 6), (8, 5), (8, 4), (8, 3), (8, 2), (9, 1)],
                 [(10, 7), (10, 6), (11, 6), (11, 5), (11, 4), (11, 3), (12, 2)], [(11, 9), (12, 8), (13, 8), (14, 7)]):
        for i, (x, y) in enumerate(path): dot(a, x, y, BONE[2 if i % 3 == 2 else 5 if i % 3 else 4])
    for x, y in ((5, 15), (6, 15), (6, 14), (9, 14), (9, 15), (10, 15)): dot(a, x, y, TURF[4])
    return a


def rain_reed():
    """Tall black reeds, bent over, with something pale on the tips."""
    a = np.zeros((16, 16, 4), np.uint8)
    for base, top, lean in ((4, 6, -1), (6, 1, -1), (9, 3, 1), (12, 7, 1)):
        for y in range(top, 16):
            x = base + (lean if y < top + 3 else 0)
            dot(a, x, y, TURF[4 if y % 5 == 0 else 3 if y < top + 5 else 2])
            if y > top + 5: dot(a, x + 1, y, TURF[0])
        for i, c in enumerate((3, 4, 3, 2)): dot(a, base + lean * 2, top + i, BONE[c])          # the tip hangs down
    return a


def gravestone_side():
    """The same weathered stone with nobody's marks on it: the back, the edges and the top."""
    a = ramp(np.clip(noise(16, 65, 1, (1, 1)) * .7 + .28, 0, .99), [(62, 66, 70), (74, 78, 82), (88, 92, 95), (104, 108, 110), (122, 125, 125), (140, 142, 139)])
    for x, y in ((9, 5), (9, 6), (8, 7), (8, 8), (7, 9)): dot(a, x, y, (48, 51, 55))
    return grass(a)


def grass(a):
    """Dead grass at the foot, in uneven blades."""
    for x in range(16):
        for y in range(15 - (0, 2, 0, 1, 3, 0, 1, 0, 2, 0, 1, 3, 0, 2, 0, 1)[x], 16): dot(a, x, y, TURF[2 + (x + y) % 3])
    return a


def gravestone():
    """Weathered and cracked. Somebody scratched marks into it, counting."""
    a, cut, edge = gravestone_side(), (30, 33, 36), (150, 152, 148)
    a[:, :] = np.where((a[..., :3].sum(-1) == 48 + 51 + 55)[..., None], a[0, 8], a)     # the back's crack is not on the front
    for top, strokes in ((2, (4, 6, 8, 10)), (8, (4, 6, 8))):                       # days, in fives
        for x in strokes:
            for y in range(4): dot(a, x, top + y, cut); dot(a, x + 1, top + y, edge)
    for x, y in ((3, 5), (4, 5), (5, 4), (6, 4), (7, 4), (8, 3), (9, 3), (10, 3), (11, 2), (12, 2)): dot(a, x, y, cut)
    for x, y in ((13, 7), (13, 8), (12, 9), (12, 10), (11, 11), (11, 12), (10, 13)): dot(a, x, y, (48, 51, 55))
    return grass(a)


def storm_lantern():
    """A dim amber lamp, the only warm light here. Something small is standing inside it."""
    yy, xx = np.mgrid[:16, :16]
    a = ramp(np.clip(0.95 - np.hypot(xx - 7.5, yy - 7.5) / 11 + (noise(16, 61) - 0.5) * 0.1, 0, 0.99), LAMP)
    edge = np.minimum(np.minimum(xx, 15 - xx), np.minimum(yy, 15 - yy))
    a[edge <= 1] = ramp(noise(16, 62) * 0.75, STONE)[edge <= 1]
    a[edge == 0] = (*STONE[1], 255)
    for i in range(2, 14): dot(a, 0, i, STONE[4]); dot(a, i, 0, STONE[5])
    person = ["..##..", ".####.", ".####.", "..##..", "######", "#.##.#", "#.##.#", "#.##.#", ".#..#.", ".#..#.", ".#..#."]
    for y, row in enumerate(person):
        for x, c in enumerate(row):
            if c == "#": dot(a, 5 + x, 3 + y, (16, 10, 8))
    return a


def third_realm_portal():
    """Storm clouds draining into a black hole with a bone-white rim. Replaces the placeholder swirl."""
    frames, (yy, xx) = [], np.mgrid[:16, :16]
    dx, dy = (xx - 7.5) / 7.5, (yy - 7.5) / 7.5
    dist, angle = np.hypot(dx, dy), np.arctan2(dy, dx)
    for f in range(8):
        swirl = 0.5 + 0.5 * np.sin(angle * 3 + dist * 5 - f / 8 * math.tau)
        a = ramp(np.clip(0.1 + 0.8 * swirl * (0.35 + 0.65 * dist), 0, 0.99), CLOUD)
        rim = 0.60 + 0.05 * math.sin(f / 8 * math.tau)                              # it breathes
        a[dist < rim] = (*BONE[3], 255)
        a[dist < rim - 0.15] = (3, 3, 4, 255)
        a[..., 3] = np.where(dist < rim, 250, 225)
        frames.append(a)
    return np.concatenate(frames)


def storm_clouds():
    """256x256 cloud deck that repeats without a seam. The sky draws it twice, at two speeds."""
    big = sum(noise(256, 70 + i, 1, (b, b)) * w for i, (b, w) in enumerate(((900, 0.55), (220, 0.28), (50, 0.12), (8, 0.05))))
    big = (big - big.min()) / (big.max() - big.min())
    lit = np.clip(big + (big - np.roll(big, 9, 0)) * 1.6, 0, 0.99)
    a = ramp(lit, [(10, 11, 13), (15, 16, 19), (21, 23, 27), (29, 31, 36), (38, 41, 47), (50, 53, 60), (65, 69, 76), (84, 88, 96)])
    a[..., 3] = np.clip(120 + big * 230, 0, 255).astype(np.uint8)
    return a


def cloud_face():
    """128x128. A face the size of a mountain, hidden in the clouds. The sky shows it only while a bolt flashes."""
    yy, xx = np.mgrid[:128, :128]
    wob = (noise(128, 95, 1, (60, 60)) - .5) * 13
    x, y = xx - 64 + wob, yy - 58 + np.roll(wob, 40, 1)
    hole = lambda cx, cy, rx, ry: np.clip(1.25 - np.hypot((x - cx) / rx, (y - cy) / ry), 0, 1) ** .6
    head = np.clip(1.15 - np.hypot(x / 46, y / (56 + (y > 0) * 6)), 0, 1) ** .7
    dark = np.maximum.reduce([hole(-19, -10, 13, 15), hole(19, -10, 13, 15), hole(0, 32, 13, 23), hole(-3, 9, 3, 7), hole(4, 9, 3, 7)])
    light = np.clip(head * (.72 + (noise(128, 96, 1, (20, 20)) - .5) * .5), 0, .99)
    a = ramp(light * (1 - dark), [(6, 6, 8), (24, 26, 31), (52, 56, 64), (88, 94, 104), (130, 138, 150), (176, 184, 196), (214, 220, 230)])
    a[..., 3] = (np.clip(head * 1.7, 0, 1) * 235).astype(np.uint8)
    return a


def lightning_bolts():
    """Four different bolts side by side, 64x128 each. The sky flashes one at a time, far away."""
    a = np.zeros((128, 256, 4), np.uint8)

    def stroke(x, y, steps, seed, width, lo, hi, drift):
        rng = np.random.default_rng(seed)
        points = []
        while steps > 0 and y < 127:
            run, slope = int(rng.integers(5, 13)), float(rng.uniform(-1.1, 1.1)) + drift
            for _ in range(run):
                if not lo <= x + slope <= hi: slope = -slope / 2                 # turn back before leaving this bolt's strip
                x += slope; y += 1; steps -= 1
                points.append((int(round(x)), int(y)))
        for i, (px, py) in enumerate(points):
            if py > 127: break
            w = max(0, round(width * (1 - i / (len(points) * 1.15))))
            for d in range(-w - 2, w + 3):
                if lo - 4 <= px + d <= hi + 4 and 0 <= px + d < 256:
                    c, al = ((255, 255, 255), 255) if abs(d) <= w else (BOLT[4], 210) if abs(d) == w + 1 else (BOLT[3], 80)
                    if al > a[py, px + d, 3]: a[py, px + d] = (*c, al)
        return points

    for n in range(4):
        lo, hi = n * 64 + 5, n * 64 + 58
        main = stroke(n * 64 + 30, 0, 128, 800 + n, 2, lo, hi, 0)
        for k, at in enumerate((26, 48, 74)[: 2 + n % 2]):
            stroke(*main[at], 34 - k * 6, 830 + n * 5 + k, 0, lo, hi, 0.9 if (k + n) % 2 else -0.9)
    return a


def glowing_rain(colors=RAIN):
    """64x256 like vanilla rain.png, but the drops shine."""
    a, rng = np.zeros((256, 64, 4), np.uint8), np.random.default_rng(90)
    for _ in range(38):          # about as wet as Minecraft's own rain. At 120 nobody could see the world.
        x, y, length = int(rng.integers(64)), int(rng.integers(256)), int(rng.integers(8, 19))
        for i in range(length):
            t = i / (length - 1)
            dot(a, x, y + i, colors[min(5, 2 + round(3 * t))], round(30 + 150 * t))
    return a


def red_rain():
    """The same drops in red, for the storms that look like they rain blood."""
    return glowing_rain(BLOOD)


def pool(colors, glints):
    """Still, deep liquid with raindrops landing in it. Eight frames, and it joins itself on every side."""
    depth, frames = noise(16, 71, 3, (3, 3)), []
    yy, xx = np.mgrid[:16, :16]
    for f in range(8):
        a = ramp(np.clip(depth * .8, 0, .99), colors[:4])
        for x, y, length in ((9, 6, 6), (1, 14, 5))[:glints]:                       # long, calm streaks of light
            for i in range(length): dot(a, x + i + f // 4, y, colors[4])
        for cx, cy, start in ((4, 4, 0), (11, 11, 4)):                              # a closed ring spreading from each drop
            age = (f - start) % 8
            if age > 3: continue
            dx, dy = (xx - cx + 8) % 16 - 8, (yy - cy + 8) % 16 - 8
            d = np.hypot(dx, dy)
            a[d < age + 2.2] = (*colors[1], 255)                                    # plain water around it
            a[np.abs(d - age) < .5] = (*colors[5 if age < 1 else 4], 255)
        frames.append(a)
    return np.concatenate(frames)


def black_pool():
    """Black water, always there. Nobody knows how deep."""
    return pool([(4, 5, 7), (8, 10, 13), (14, 17, 22), (25, 30, 37), (51, 61, 74), (104, 116, 130)], 2)


def blood_pool():
    """What a black pool turns into while the red rain falls."""
    return pool([(44, 3, 7), (58, 5, 9), (72, 7, 12), (86, 10, 16), (126, 16, 24), (184, 26, 34)], 1)


def rain_splash(frame, colors=((40, 43, 48), (62, 66, 73), (94, 99, 107), (116, 121, 129), (163, 169, 177), (200, 205, 211))):
    a = np.zeros((8, 8, 4), np.uint8)
    for x, y, c in ([(3, 6, 5), (4, 6, 5), (3, 5, 4), (4, 5, 4)], [(2, 6, 4), (5, 6, 4), (1, 4, 5), (6, 4, 5), (3, 3, 5), (4, 7, 3)],
                    [(0, 6, 3), (7, 6, 3), (1, 7, 2), (6, 7, 2), (2, 2, 4), (5, 2, 4)])[frame]:
        dot(a, x, y, colors[c], 255 - frame * 45)
    return a


def red_splash(frame): return rain_splash(frame, BLOOD)


def charge_spark(frame):
    a = np.zeros((8, 8, 4), np.uint8)
    paths = ([(4, 0), (4, 1), (4, 2), (2, 3), (3, 4), (3, 5), (4, 6)], [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5), (4, 5), (3, 6)], [(5, 1), (4, 2), (2, 5), (1, 6)])
    for i, (x, y) in enumerate(paths[frame]):
        dot(a, x, y, BOLT[6 if i % 2 else 4], 255 - frame * 40)
        dot(a, x + 1, y, BOLT[3], 170 - frame * 40)
    return a


TEXTURES = {
    "block": {f.__name__: f for f in (storm_turf_top, storm_turf_side, thunderstone, charged_thunderstone, thundercloud, stormglass, boltwood_log, boltwood_log_face,
                                      boltwood_log_top, boltwood_planks, boltwood_leaves, boltwood_sapling, bone_bloom, rain_reed, gravestone, gravestone_side, storm_lantern,
                                      third_realm_portal, black_pool, blood_pool)},
    "environment": {f.__name__: f for f in (storm_clouds, lightning_bolts, cloud_face, glowing_rain, red_rain)},
    "particle": {f"{f.__name__}_{i}": (lambda f=f, i=i: f(i)) for f in (rain_splash, charge_spark, red_splash) for i in range(3)},
}
# What the asset pipeline reviews together. The names match the briefs in asset-pipeline/games/artilian-blocks.
GROUPS = {
    "storm-ground": ["storm_turf_top", "storm_turf_side", "thunderstone", "charged_thunderstone", "thundercloud", "stormglass"],
    "boltwood": ["boltwood_log", "boltwood_log_face", "boltwood_log_top", "boltwood_planks", "boltwood_leaves", "boltwood_sapling"],
    "storm-lantern": ["storm_lantern"],
    "storm-plants": ["bone_bloom", "rain_reed"],
    "gravestone": ["gravestone", "gravestone_side"],
    "storm-portal": ["third_realm_portal"],
    "storm-sky": ["storm_clouds", "lightning_bolts", "cloud_face", "glowing_rain"],
    "storm-particles": [f"{n}_{i}" for n in ("rain_splash", "charge_spark") for i in range(3)],
    "pools": ["black_pool", "blood_pool"],
    "red-rain": ["red_rain"] + [f"red_splash_{i}" for i in range(3)],
}
ANIMATED = {"charged_thunderstone": {"frametime": 5, "interpolate": True}, "third_realm_portal": {"frametime": 3, "interpolate": True},
            "black_pool": {"frametime": 4}, "blood_pool": {"frametime": 4}}


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--ship", action="store_true", help="write into the mod's assets instead of the draft folder")
    out = SHIP if p.parse_args().ship else DRAFT
    for folder, makers in TEXTURES.items():
        (out / folder).mkdir(parents=True, exist_ok=True)
        for name, make in makers.items():
            Image.fromarray(make()).save(out / folder / f"{name}.png")
            if name in ANIMATED:
                (out / folder / f"{name}.png.mcmeta").write_text(json.dumps({"animation": ANIMATED[name]}, indent=2) + "\n", encoding="utf-8")
    print(f"{sum(len(m) for m in TEXTURES.values())} textures in {out}")


if __name__ == "__main__":
    main()
