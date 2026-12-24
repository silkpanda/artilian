"""Generate the Dark Sky textures (Phase 11 Stage 2): blocks, plants, sky and particles.

    python tools/art/make_dark_sky_art.py            # drafts, into qa/reference/dark-sky/draft/textures
    python tools/art/make_dark_sky_art.py --ship     # into the mod's assets. Only after the owner approved the drafts.

Colors: blue-black stone, white-gold lightning (the storm dragons' gold), blue glowing rain (their wing color).
No magenta or purple: that is the Eye Realm's.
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

STONE = [(12, 15, 24), (19, 23, 36), (27, 33, 50), (37, 45, 66), (50, 60, 86), (68, 80, 110), (90, 104, 138)]
TURF = [(14, 34, 46), (20, 50, 64), (28, 68, 84), (40, 90, 106), (58, 116, 130), (92, 152, 160)]
BARK = [(16, 15, 20), (26, 24, 31), (38, 35, 44), (52, 48, 60), (70, 65, 78), (92, 86, 100)]
PLANK = [(52, 54, 66), (74, 77, 90), (92, 95, 109), (110, 114, 128), (130, 134, 147), (154, 158, 170)]
LEAF = [(34, 44, 66), (50, 63, 90), (70, 86, 116), (94, 113, 145), (126, 147, 176), (168, 187, 208)]
CLOUD = [(30, 34, 48), (42, 48, 66), (56, 63, 84), (74, 82, 105), (96, 105, 130), (124, 134, 160), (158, 168, 190)]
GOLD = [(122, 86, 10), (168, 122, 14), (214, 162, 18), (250, 204, 21), (253, 224, 71), (254, 249, 195), (255, 255, 244)]
RAIN = [(16, 58, 92), (24, 86, 132), (34, 122, 174), (48, 162, 214), (84, 204, 238), (186, 246, 252)]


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
FORK = [(5, 5), (4, 6), (3, 6), (2, 7), (1, 7), (0, 8), (15, 8), (14, 8), (13, 9), (12, 9), (11, 8), (10, 8)]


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
                dot(a, x, y, GOLD[3 + round(3 * heat)])
                for dx in (-1, 1):
                    if (x + dx, y) not in VEIN + FORK:
                        dot(a, x + dx, y, GOLD[round(1.4 * heat)])
        frames.append(a)
    return np.concatenate(frames)


def storm_turf_top():
    a = ramp(noise(16, 21, 1, (1, 1)), TURF)
    for x, y in ((3, 2), (11, 5), (6, 9), (14, 12), (2, 13)):       # wet blades catching the light
        dot(a, x, y, RAIN[4])
        dot(a, x, y + 1, TURF[5])
    return a


def storm_turf_side():
    a, turf = thunderstone(), ramp(noise(16, 22, 1, (1, 0)), TURF)
    for x, depth in enumerate((4, 5, 3, 4, 6, 4, 3, 5, 7, 4, 3, 4, 5, 6, 4, 3)):
        a[:depth, x] = turf[:depth, x]
        dot(a, x, depth, STONE[0])
        dot(a, x, 0, TURF[4] if x % 3 else TURF[5])
    dot(a, 4, 6, RAIN[4])
    dot(a, 8, 7, RAIN[5])
    dot(a, 13, 6, RAIN[4])
    return a


def thundercloud():
    """Puffs lit from above. Soft to land on."""
    v = np.zeros((16, 16))
    yy, xx = np.mgrid[:16, :16]
    for cx, cy, r in ((3, 4, 4.4), (10, 2, 4.0), (14, 8, 4.2), (6, 10, 4.8), (12, 14, 4.2), (1, 13, 3.6)):
        dx, dy = (xx - cx + 8) % 16 - 8, (yy - cy + 8) % 16 - 8
        d = np.hypot(dx, dy) / r
        v = np.maximum(v, np.where(d < 1, 0.88 - 0.34 * d - 0.30 * (dy / r), 0))
    return ramp(np.clip(v + (noise(16, 31, 1, (1, 1)) - 0.5) * 0.16, 0, 0.99), CLOUD)


def stormglass():
    """See-through glass made where lightning hit the ground, with the strike frozen inside."""
    a = np.zeros((16, 16, 4), np.uint8)
    shade = noise(16, 41, 1, (1, 1))
    a[...] = ramp(shade, RAIN[:4])
    a[..., 3] = 92
    for i in range(16):
        for x, y in ((i, 0), (0, i), (i, 15), (15, i)):
            dot(a, x, y, RAIN[4] if x == 0 or y == 0 else RAIN[2], 235)
    for x, y in ((2, 2), (3, 2), (2, 3), (12, 4), (11, 5), (10, 6)):
        dot(a, x, y, RAIN[5], 220)
    for x, y in ((9, 1), (8, 2), (8, 3), (7, 4), (6, 5), (7, 6), (8, 7), (7, 8), (6, 9), (6, 10), (5, 11), (5, 12), (4, 13), (4, 14)):
        dot(a, x, y, GOLD[5], 255)
        dot(a, x + 1, y, GOLD[3], 190)
    for x, y in ((9, 8), (10, 9), (11, 10), (11, 11), (12, 12)):
        dot(a, x, y, GOLD[4], 230)
    return a


def boltwood_log():
    a = ramp(noise(16, 51, 1, (4, 0)) * 0.86, BARK)
    for x in (2, 6, 11, 14):
        for y in range(16):
            if (y + x) % 7:
                dot(a, x, y, BARK[0])
    for x, y in ((8, 0), (8, 1), (9, 2), (9, 3), (8, 4), (8, 5), (9, 6), (9, 7), (9, 8), (8, 9), (7, 10), (7, 11), (8, 12), (8, 13), (8, 14), (8, 15)):
        dot(a, x, y, GOLD[4] if y % 4 else GOLD[5])
        dot(a, x - 1, y, GOLD[0])
    return a


def boltwood_log_top():
    yy, xx = np.mgrid[:16, :16]
    d = np.maximum(abs(xx - 7.5), abs(yy - 7.5)) * 0.6 + np.hypot(xx - 7.5, yy - 7.5) * 0.4
    a = ramp(np.clip(0.5 + 0.26 * np.sin(d * 2.5) + (noise(16, 52) - 0.5) * 0.22, 0, 0.99), PLANK)
    edge = (np.minimum(np.minimum(xx, 15 - xx), np.minimum(yy, 15 - yy)) == 0)
    a[edge] = ramp(noise(16, 53) * 0.7, BARK)[edge]
    for x, y in ((7, 7), (8, 8), (7, 8), (8, 7)):
        dot(a, x, y, GOLD[5])
    for x, y in ((6, 6), (5, 5), (9, 6), (10, 5), (9, 9), (10, 10), (11, 10), (6, 9), (5, 10)):
        dot(a, x, y, GOLD[3])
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
    n = noise(16, 55, 1, (1, 1))
    a = ramp(noise(16, 56), LEAF)
    a[n < 0.24] = 0
    a[(np.roll(n, 1, 0) < 0.24) & (n >= 0.24)] = (*LEAF[0], 255)
    for x, y in ((3, 4), (10, 2), (13, 9), (6, 12)):
        dot(a, x, y, GOLD[5])
        dot(a, x + 1, y, GOLD[3])
    return a


def boltwood_sapling():
    a = np.zeros((16, 16, 4), np.uint8)
    for x, y in ((7, 15), (7, 14), (7, 13), (8, 12), (8, 11), (7, 10), (7, 9), (6, 8), (9, 10), (10, 9), (5, 7), (11, 8)):
        dot(a, x, y, GOLD[4] if y % 3 == 0 else BARK[3])
        dot(a, x + 1, y, BARK[1])
    rng = np.random.default_rng(57)
    for cx, cy, r in ((5, 5, 2.9), (11, 6, 2.6), (8, 3, 2.7)):
        for y in range(16):
            for x in range(16):
                if math.hypot(x - cx, y - cy) <= r:
                    dot(a, x, y, LEAF[min(5, max(0, round(3.4 - (y - cy) * 0.8 + rng.random())))])
    for x, y in ((5, 4), (11, 5), (8, 2)):
        dot(a, x, y, GOLD[5])
    return a


def spark_bloom():
    """A flower whose petals are little lightning bolts. Gives light."""
    a = np.zeros((16, 16, 4), np.uint8)
    for y in range(8, 16):
        dot(a, 7, y, TURF[3])
        dot(a, 8, y, TURF[1])
    for x, y, c in ((5, 12, 4), (6, 13, 3), (4, 11, 5), (10, 11, 4), (9, 12, 3), (11, 10, 5)):
        dot(a, x, y, TURF[c])
    for path in (((7, 4), (6, 3), (7, 2), (6, 1), (6, 0)), ((9, 5), (10, 4), (11, 5), (12, 4), (13, 4)), ((5, 5), (4, 4), (3, 5), (2, 4), (1, 4)),
                 ((9, 7), (10, 8), (11, 7), (12, 8)), ((5, 7), (4, 8), (3, 7), (2, 8)), ((8, 4), (9, 3), (9, 2), (10, 1))):
        for i, (x, y) in enumerate(path):
            dot(a, x, y, GOLD[max(2, 5 - i)])
            if i < 3:
                dot(a, x, y + 1, GOLD[2])
    for y in (5, 6, 7):
        for x in (6, 7, 8):
            dot(a, x, y, GOLD[6] if (x, y) == (7, 6) else GOLD[5])
    return a


def rain_reed():
    """Tall reeds with a glowing drop on each tip."""
    a = np.zeros((16, 16, 4), np.uint8)
    for base, top, lean in ((3, 6, -1), (6, 2, 0), (9, 4, 1), (12, 7, 1)):
        for y in range(top, 16):
            x = base + (lean if y < top + 4 else 0)
            dot(a, x, y, TURF[5 if y < top + 3 else 4 if y % 4 else 3])
            dot(a, x + 1, y, TURF[1])
        for dx, dy, c in ((0, -1, 5), (0, 0, 4), (1, 0, 3), (0, -2, 4), (1, -1, 4)):
            dot(a, base + lean + dx, top + dy, RAIN[c])
    return a


def storm_lantern():
    """One 16x16 face for a full lantern block, like the other realms' lanterns."""
    yy, xx = np.mgrid[:16, :16]
    a = ramp(np.clip(0.95 - np.hypot(xx - 7.5, yy - 7.5) / 11 + (noise(16, 61) - 0.5) * 0.1, 0, 0.99), RAIN)
    edge = np.minimum(np.minimum(xx, 15 - xx), np.minimum(yy, 15 - yy))
    a[edge <= 1] = ramp(noise(16, 62) * 0.75, STONE)[edge <= 1]
    a[edge == 0] = (*STONE[1], 255)
    for x, y in ((1, 1), (14, 1), (1, 14), (14, 14)):
        dot(a, x, y, GOLD[3])
    for i in range(2, 14):
        dot(a, 0, i, STONE[4])
        dot(a, i, 0, STONE[5])
    for x, y in ((9, 2), (8, 3), (8, 4), (7, 5), (6, 6), (7, 6), (8, 7), (9, 7), (8, 8), (7, 9), (7, 10), (6, 11), (6, 12), (5, 13)):
        dot(a, x, y, GOLD[6])
        dot(a, x + 1, y, GOLD[4])
        dot(a, x - 1, y, GOLD[4])
    return a


def third_realm_portal():
    """Storm clouds winding into a white-gold center, with a bolt that flickers. Replaces the placeholder swirl."""
    frames, yy, xx = [], *np.mgrid[:16, :16]
    dx, dy = (xx - 7.5) / 7.5, (yy - 7.5) / 7.5
    dist, angle = np.hypot(dx, dy), np.arctan2(dy, dx)
    for f in range(8):
        swirl = 0.5 + 0.5 * np.sin(angle * 3 + dist * 5 - f / 8 * math.tau)
        a = ramp(np.clip(0.2 + 0.62 * swirl * (0.4 + 0.6 * dist), 0, 0.99), STONE[1:3] + CLOUD[2:6])
        a[(swirl > 0.86) & (dist > 0.4)] = (*RAIN[3], 255)
        a[dist < 0.40] = (*GOLD[3], 255)
        a[dist < 0.28] = (*GOLD[5], 255)
        a[..., 3] = 225
        if f in (2, 3, 6):
            spin = {2: 0.6, 3: 0.8, 6: 3.6}[f]
            for r in np.linspace(0.3, 1.05, 12):
                t = spin + 0.35 * math.sin(r * 13)
                dot(a, min(15, max(0, round(7.5 + 7.5 * r * math.cos(t)))), min(15, max(0, round(7.5 + 7.5 * r * math.sin(t)))), GOLD[6], 245)
        frames.append(a)
    return np.concatenate(frames)


def storm_clouds():
    """256x256 cloud deck that repeats without a seam. The sky draws it twice, at two speeds."""
    big = sum(noise(256, 70 + i, 1, (b, b)) * w for i, (b, w) in enumerate(((900, 0.55), (220, 0.28), (50, 0.12), (8, 0.05))))
    big = (big - big.min()) / (big.max() - big.min())
    lit = np.clip(big + (big - np.roll(big, 9, 0)) * 1.6, 0, 0.99)
    a = ramp(lit, [(13, 15, 23), (18, 21, 31), (24, 28, 41), (32, 37, 53), (42, 48, 67), (55, 62, 84), (72, 80, 104), (95, 104, 130)])
    a[..., 3] = np.clip(120 + big * 230, 0, 255).astype(np.uint8)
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
                    c, al = ((255, 255, 244), 255) if abs(d) <= w else (GOLD[4], 210) if abs(d) == w + 1 else (GOLD[3], 80)
                    if al > a[py, px + d, 3]: a[py, px + d] = (*c, al)
        return points

    for n in range(4):
        lo, hi = n * 64 + 5, n * 64 + 58
        main = stroke(n * 64 + 30, 0, 128, 800 + n, 2, lo, hi, 0)
        for k, at in enumerate((26, 48, 74)[: 2 + n % 2]):
            stroke(*main[at], 34 - k * 6, 830 + n * 5 + k, 0, lo, hi, 0.9 if (k + n) % 2 else -0.9)
    return a


def glowing_rain():
    """64x256 like vanilla rain.png, but the drops shine."""
    a, rng = np.zeros((256, 64, 4), np.uint8), np.random.default_rng(90)
    for _ in range(120):
        x, y, length = int(rng.integers(64)), int(rng.integers(256)), int(rng.integers(8, 19))
        for i in range(length):
            t = i / (length - 1)
            dot(a, x, y + i, RAIN[min(5, 2 + round(3 * t))], round(40 + 190 * t))
    return a


def rain_splash(frame):
    a = np.zeros((8, 8, 4), np.uint8)
    for x, y, c in ([(3, 6, 5), (4, 6, 5), (3, 5, 4), (4, 5, 4)], [(2, 6, 4), (5, 6, 4), (1, 4, 5), (6, 4, 5), (3, 3, 5), (4, 7, 3)],
                    [(0, 6, 3), (7, 6, 3), (1, 7, 2), (6, 7, 2), (2, 2, 4), (5, 2, 4)])[frame]:
        dot(a, x, y, RAIN[c], 255 - frame * 45)
    return a


def charge_spark(frame):
    a = np.zeros((8, 8, 4), np.uint8)
    paths = ([(3, 1), (4, 2), (3, 3), (4, 4), (3, 5), (4, 6)], [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5)], [(5, 1), (4, 3), (3, 5), (2, 6)])
    for i, (x, y) in enumerate(paths[frame]):
        dot(a, x, y, GOLD[6 if i % 2 else 4], 255 - frame * 40)
        dot(a, x + 1, y, GOLD[3], 170 - frame * 40)
    return a


TEXTURES = {
    "block": {f.__name__: f for f in (storm_turf_top, storm_turf_side, thunderstone, charged_thunderstone, thundercloud, stormglass, boltwood_log,
                                      boltwood_log_top, boltwood_planks, boltwood_leaves, boltwood_sapling, spark_bloom, rain_reed, storm_lantern,
                                      third_realm_portal)},
    "environment": {f.__name__: f for f in (storm_clouds, lightning_bolts, glowing_rain)},
    "particle": {f"{f.__name__}_{i}": (lambda f=f, i=i: f(i)) for f in (rain_splash, charge_spark) for i in range(3)},
}
# What the asset pipeline reviews together. The names match the briefs in asset-pipeline/games/artilian-blocks.
GROUPS = {
    "storm-ground": ["storm_turf_top", "storm_turf_side", "thunderstone", "charged_thunderstone", "thundercloud", "stormglass"],
    "boltwood": ["boltwood_log", "boltwood_log_top", "boltwood_planks", "boltwood_leaves", "boltwood_sapling"],
    "storm-lantern": ["storm_lantern"],
    "storm-plants": ["spark_bloom", "rain_reed"],
    "storm-portal": ["third_realm_portal"],
    "storm-sky": ["storm_clouds", "lightning_bolts", "glowing_rain"],
    "storm-particles": [f"{n}_{i}" for n in ("rain_splash", "charge_spark") for i in range(3)],
}
ANIMATED = {"charged_thunderstone": {"frametime": 5, "interpolate": True}, "third_realm_portal": {"frametime": 3, "interpolate": True}}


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
