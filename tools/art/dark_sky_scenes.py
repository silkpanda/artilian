"""Dark Sky landmarks and terrain as block scenes, and the draft pictures made from them (Phase 11 Stage 2).

    python tools/art/dark_sky_scenes.py       # writes the pictures into qa/reference/dark-sky/draft

The landmark functions are the plan for the Java builders in ArtilianStructureTemplateProvider: same size, same coordinates.
"""

import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402
import preview_blocks as pb  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
DRAFT = ROOT / "qa/reference/dark-sky/draft"
SHIPPED = ROOT / "src/main/resources/assets/artilian/textures"
FACES = {"storm_turf": ("storm_turf_top", "storm_turf_side"), "boltwood_log": ("boltwood_log_top", "boltwood_log")}
GLOW = ("charged_thunderstone", "storm_lantern", "spark_bloom", "rain_reed", "third_realm_portal")


def library(textures=None, frame=0):
    return pb.Blocks([Path(textures or DRAFT / "textures") / "block", SHIPPED / "block"], FACES, GLOW, frame)


def fill(s, x0, y0, z0, x1, y1, z1, block):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1): s[x, y, z] = block


def ring(s, lo, hi, y, block):
    """A square ring. block may be a function of (x, z)."""
    for i in range(lo, hi + 1):
        for x, z in ((i, lo), (i, hi), (lo, i), (hi, i)): s[x, y, z] = block(x, z) if callable(block) else block


def eaves(s, lo, hi, y, name, top=False):
    """A ring of stairs with the high side toward the middle, so it slopes outward."""
    end = "_top" if top else ""
    for i in range(lo, hi + 1):
        s[i, y, lo], s[i, y, hi] = f"{name}:stairs_south{end}", f"{name}:stairs_north{end}"
        s[lo, y, i], s[hi, y, i] = f"{name}:stairs_east{end}", f"{name}:stairs_west{end}"


def thunderspire():
    """15 x 31 x 15. A lightning-rod tower: the vein runs from the ground to the rod."""
    s = {}
    fill(s, 0, 0, 0, 14, 0, 14, "thunderstone")
    for c in ((0, 0), (1, 0), (0, 1), (14, 0), (13, 0), (14, 1), (0, 14), (1, 14), (0, 13), (14, 14), (13, 14), (14, 13)): s[c[0], 0, c[1]] = "storm_turf"
    eaves(s, 1, 13, 1, "thunderstone"); fill(s, 2, 1, 2, 12, 1, 12, "thunderstone")
    # shaft, narrower halfway up, hollow
    for y in range(2, 19):
        lo, hi = (3, 11) if y < 9 else (4, 10)
        ring(s, lo, hi, y, "thunderstone")
        for x, z in ((lo, lo), (lo, hi), (hi, lo), (hi, hi)): s[x, y, z] = "boltwood_log"
        for a, b in ((7, lo), (7, hi), (lo, 7), (hi, 7)):
            if y > 6 or b == lo: s[a, y, b] = "charged_thunderstone"
    eaves(s, 3, 11, 9, "thunderstone")
    for y in (4, 5, 12, 13, 14):                                                    # tall windows beside the vein
        lo, hi = (3, 11) if y < 9 else (4, 10)
        for i in (5, 9):
            s[i, y, lo] = s[i, y, hi] = "stormglass:pane_x"
            s[lo, y, i] = s[hi, y, i] = "stormglass:pane_z"
    # buttresses that step in as they rise
    for x, dx in ((2, -1), (12, 1)):
        for z in (4, 10):
            for y in range(2, 7): s[x, y, z] = "thunderstone"
            s[x, 7, z] = f"thunderstone:stairs_{'east' if dx < 0 else 'west'}"
            for a, b in ((z, x),):
                for y in range(2, 7): s[a, y, b] = "thunderstone"
                s[a, 7, b] = f"thunderstone:stairs_{'south' if dx < 0 else 'north'}"
    # doorway to the south, with a lantern on each side
    fill(s, 6, 2, 11, 8, 5, 11, "air"); s[6, 5, 11], s[8, 5, 11] = "thunderstone:stairs_west_top", "thunderstone:stairs_east_top"
    for x in (6, 7, 8): s[x, 1, 13] = "thunderstone:stairs_north"
    for x in (5, 9): s[x, 2, 12] = "thunderstone:wall"; s[x, 3, 12] = "storm_lantern"
    # the lookout: a wider floor on upside-down stairs, a railing, posts and a roof
    eaves(s, 3, 11, 18, "boltwood_planks", top=True)
    fill(s, 2, 19, 2, 12, 19, 12, "boltwood_planks"); ring(s, 2, 12, 19, "boltwood_planks:slab_top")
    ring(s, 2, 12, 20, lambda x, z: "thunderstone:wall" if (x + z) % 2 == 0 else "air")
    for x, z in ((3, 3), (3, 11), (11, 3), (11, 11)):
        for y in range(20, 24): s[x, y, z] = "boltwood_log"
    fill(s, 6, 20, 6, 8, 22, 8, "charged_thunderstone")
    for n, y in enumerate((24, 25, 26)): eaves(s, 2 + n, 12 - n, y, "boltwood_planks"); fill(s, 3 + n, y, 3 + n, 11 - n, y, 11 - n, "boltwood_planks")
    for x, z in ((2, 2), (2, 12), (12, 2), (12, 12)): s[x, 24, z] = "boltwood_planks:slab"; s[x, 21, z] = "storm_lantern"
    eaves(s, 5, 9, 27, "thunderstone"); fill(s, 6, 27, 6, 8, 27, 8, "charged_thunderstone")
    for y in (28, 29, 30): s[7, y, 7] = "charged_thunderstone:wall" if y < 30 else "charged_thunderstone:post"
    return {p: b for p, b in s.items() if b != "air"}


def raincatcher():
    """15 x 15 x 15. A ruined ring of pillars holding a small thundercloud captive over a glowing glass pool."""
    s = {}
    for x in range(15):
        for z in range(15):
            d = math.hypot(x - 7, z - 7)
            if d < 7.6: s[x, 0, z] = "storm_turf" if (x * 7 + z * 5) % 6 == 0 and d > 5.5 else "thunderstone"
            if d < 5.6: s[x, 1, z] = "boltwood_planks" if d > 4.6 else "thunderstone"
            if d < 3.5: s[x, 1, z] = "stormglass"; s[x, 0, z] = "storm_lantern"
            if 3.5 <= d < 4.4: s[x, 2, z] = "thunderstone:slab"
    for x, way in ((7, "north"),):
        for i in (-1, 0, 1): s[x + i, 1, 13] = f"thunderstone:stairs_{way}"; s.pop((x + i, 2, 11), None); s.pop((x + i, 2, 10), None)
    heights = [8, 8, 5, 8, 8, 3, 8, 7]                                              # two of the eight have broken
    tops = []
    for i, h in enumerate(heights):
        a = math.tau * (i + .5) / 8
        x, z = round(7 + 5.6 * math.cos(a)), round(7 + 5.6 * math.sin(a))
        s[x, 1, z] = "thunderstone"
        for y in range(2, 2 + h): s[x, y, z] = "boltwood_log" if 2 < y < 1 + h else "thunderstone"
        if h >= 8: tops.append((x, z)); s[x, 10, z] = "charged_thunderstone"; s[x, 11, z] = "thunderstone:wall"
        else: s[x, 2 + h, z] = "thunderstone:slab"
    for x in range(15):                                                             # the broken stone ring the pillars carry
        for z in range(15):
            d, near = math.hypot(x - 7, z - 7), min(math.hypot(x - a, z - b) for a, b in tops)
            if 5.0 <= d < 6.5 and near < 2.3 and (x, 10, z) not in s: s[x, 10, z] = "thunderstone:slab" if near > 1.5 else "thunderstone"
    for cx, cy, cz, r in ((7, 8, 7, 2.3), (5.4, 7.6, 7.6, 1.6), (8.7, 7.7, 6.2, 1.7), (7.4, 7.6, 8.8, 1.5)):
        for x in range(15):
            for y in range(6, 12):
                for z in range(15):
                    if math.hypot(x - cx, (y - cy) * 1.5, z - cz) <= r: s[x, y, z] = "thundercloud"
    for x, y, z in ((8, 6, 8), (8, 5, 8), (8, 4, 8), (8, 3, 8), (8, 2, 8)): s[x, y, z] = "charged_thunderstone:post"
    for x, z in ((2, 11), (12, 3), (11, 12)): s[x, 1, z] = "rain_reed:cross" if (x, 1, z) not in s else s[x, 1, z]
    return s


def boltwood_tree(s, x, y, z, tall, seed):
    """A split trunk and flat, wind-swept crowns, like a thorn tree."""
    rng = np.random.default_rng(seed)
    for i in range(tall): s[x, y + i, z] = "boltwood_log"
    for dx, dz, up in ((1, 0, 2), (-1, 0, 0), (0, 1, 1)):
        bx, by, bz = x, y + tall - 2 + up // 2, z
        for i in range(2): bx, bz = bx + dx, bz + dz; by += i; s[bx, by, bz] = "boltwood_log"
        for ax in range(-2, 3):
            for az in range(-2, 3):
                if math.hypot(ax, az) < 2.3 and rng.random() > .08: s.setdefault((bx + ax, by + 1, bz + az), "boltwood_leaves")
                if math.hypot(ax, az) < 1.3: s.setdefault((bx + ax, by + 2, bz + az), "boltwood_leaves")


def terrain(n=34):
    """A valley of storm turf under jagged peaks, with every ground block and plant in it."""
    s, rng = {}, np.random.default_rng(4)
    peaks = [(4, 5, 25, 1.9), (12, 2, 19, 2.1), (2, 15, 20, 2.0), (21, 4, 14, 2.0), (4, 25, 13, 2.2), (9, 9, 12, 2.3), (29, 2, 10, 2.0)]
    top = {}
    for x in range(n):
        for z in range(n):
            soft = 2 + 1.2 * math.sin(x / 5.2) + 1.1 * math.cos(z / 4.3 + x / 9)
            rock = max(h - r * (abs(x - px) + abs(z - pz)) * .62 - r * max(abs(x - px), abs(z - pz)) * .5 + rng.random() * 1.6 for px, pz, h, r in peaks)
            top[x, z] = h = max(1, round(max(soft, rock)))
            bare = rock > soft + 1
            for y in range(h + 1): s[x, y, z] = "thunderstone"
            if not bare: s[x, h, z] = "storm_turf"
    for px, pz, h, _ in peaks[:4]:                                                  # veins run down from the summits
        x, z, side = px, pz, 0
        while top[x, z] > h * .3 + 2:
            low = min(top[x + 1, z], top[x, z + 1])
            for y in range(max(0, min(low, top[x, z])), top[x, z] + 1): s[x, y, z] = "charged_thunderstone"
            if rng.random() < .3: side = 1 - side                                   # run one way for a while, then turn
            x, z = (x + 1, z) if side else (x, z + 1)
    for x, z, tall in ((20, 14, 6), (27, 22, 7), (13, 25, 6), (28, 10, 5)): boltwood_tree(s, x, top[x, z] + 1, z, tall, x * z)
    for x, y, z in ((24, 9, 28), (25, 9, 28), (24, 9, 29), (25, 9, 29), (26, 9, 28), (25, 10, 28), (23, 9, 28), (25, 9, 27), (24, 9, 27), (24, 10, 28)): s[x, y, z] = "thundercloud"
    for x, z in ((17, 21), (18, 21), (17, 22), (16, 21), (18, 22)): s[x, top[x, z], z] = "stormglass"
    for _ in range(75):
        x, z = (int(v) for v in rng.integers(6, n, 2))
        if s.get((x, top[x, z], z)) == "storm_turf" and (x, top[x, z] + 1, z) not in s:
            s[x, top[x, z] + 1, z] = "rain_reed:cross" if rng.random() < .62 else "spark_bloom:cross"
    return s


LANDMARKS = {"thunderspire": thunderspire, "raincatcher": raincatcher}


def sky(w, h, textures=None, bolts=((.18, 0, 1.5), (.80, 2, 2.0)), rain=.8, seed=1):
    """The sky as the game would layer it: horizon glow, two cloud decks in perspective, bolts, rain."""
    env = Path(textures or DRAFT / "textures") / "environment"
    v = np.linspace(0, 1, h)[:, None, None]
    img = Image.fromarray(np.broadcast_to(np.array([12, 14, 22]) * (1 - v ** 1.6) + np.array([58, 74, 104]) * v ** 1.6, (h, w, 3)).astype(np.uint8)).convert("RGBA")
    deck = np.array(Image.open(env / "storm_clouds.png").convert("RGBA"))
    yy, xx = np.mgrid[:h, :w]
    far = 1 / np.clip(1.12 - yy / (h * .78), .06, None)                             # rows near the horizon are farther away
    for scale, shift, strength in ((60, 40, 1.0), (105, 150, .75)):
        layer = deck[(far * scale + shift).astype(int) % 256, ((xx - w / 2) * far * scale / (w * .55) + shift).astype(int) % 256].copy()
        layer[..., 3] = (layer[..., 3] * strength * np.clip(1.25 - yy / (h * .72), 0, 1)).astype(np.uint8)
        img.alpha_composite(Image.fromarray(layer))
    sheet = Image.open(env / "lightning_bolts.png")
    for at, which, k in bolts:
        b = sheet.crop((which * 64, 0, which * 64 + 64, 128)); b = b.resize((round(64 * k * h / 420), round(128 * k * h / 420)), Image.NEAREST)
        x = round(at * w - b.width / 2)
        flash = np.exp(-(((xx - at * w) / (w * .13)) ** 2 + ((yy - h * .1) / (h * .24)) ** 2))[..., None] * np.array([150, 140, 96])
        img = Image.fromarray(np.dstack([np.minimum(255, np.array(img.convert("RGB")) + flash), np.full((h, w), 255)]).astype(np.uint8))
        img.alpha_composite(b, (max(0, x), 0))
    if rain: img.alpha_composite(rain_layer(w, h, env, rain))
    return img


def rain_layer(w, h, env, strength):
    r = Image.open(env / "glowing_rain.png").convert("RGBA").resize((128, 512), Image.NEAREST)
    out = Image.new("RGBA", (w, h))
    for x in range(0, w, 128):
        for y in range(-(x * 37 % 512), h, 512): out.paste(r, (x, y))
    out.putalpha(out.getchannel("A").point(lambda a: int(a * strength)))
    return out


def font(size):
    try: return ImageFont.truetype("arial.ttf", size)
    except OSError: return ImageFont.load_default(size)


def landmark_picture(scene, lib, textures=None):
    """The building from its front corner and its back corner, under the sky."""
    a, b = pb.draw(scene, lib, 2), pb.draw(scene, lib, 2, turn=2)
    bg = sky(a.width + b.width + 60, max(a.height, b.height) + 60, textures, bolts=((.5, 1, 1.3),), rain=.45)
    bg.alpha_composite(a, (20, bg.height - a.height - 20)); bg.alpha_composite(b, (a.width + 40, bg.height - b.height - 20))
    return bg.convert("RGB")


BOARD = [["storm_turf", "thunderstone", "charged_thunderstone", "thundercloud", "stormglass"],
         ["boltwood_log", "boltwood_planks", "boltwood_leaves", "boltwood_sapling:cross", "storm_lantern"],
         ["spark_bloom:cross", "rain_reed:cross", "third_realm_portal:pane_x", "rain_splash", "charge_spark"]]
NAMES = {"third_realm_portal": "Portal (new look)"}


def tile(b, lib, textures=None):
    """One block, plant or particle, large, on a transparent background."""
    if b not in ("rain_splash", "charge_spark"): return pb.draw({(0, 0, 0): b}, lib, 6, bloom=False, pad=0)
    out = Image.new("RGBA", (232, 210))
    for i in range(3):                                                              # a particle's three frames, in order
        im = Image.open(Path(textures or DRAFT / "textures") / "particle" / f"{b}_{i}.png").resize((72, 72), Image.NEAREST)
        out.alpha_composite(im, (i * 80, 70))
    return out


def board(lib):
    """Every block, plant and particle on its own, with its name. The briefs point at parts of this picture."""
    w, h = 300, 270
    img = Image.new("RGB", (5 * w, len(BOARD) * h), (58, 66, 88))
    d = ImageDraw.Draw(img)
    for r, row in enumerate(BOARD):
        for c, b in enumerate(row):
            im, name = tile(b, lib), b.partition(":")[0]
            img.paste(im, (c * w + (w - im.width) // 2, r * h + 14), im)
            d.text((c * w + w / 2, r * h + h - 22), NAMES.get(name, name.replace("_", " ").title()), font=font(24), fill="white", anchor="mm")
    return img


def on_square(pictures, gap=30):
    """Lay pictures out in a grid on a square, transparent canvas. The pipeline's sheets squash anything that is not square."""
    cols = math.ceil(math.sqrt(len(pictures)))
    w, h = max(p.width for p in pictures) + gap, max(p.height for p in pictures) + gap
    rows = math.ceil(len(pictures) / cols)
    side = max(cols * w, rows * h)
    out = Image.new("RGBA", (side, side))
    for i, p in enumerate(pictures):
        out.alpha_composite(p, ((side - cols * w) // 2 + i % cols * w + (w - p.width) // 2, (side - rows * h) // 2 + i // cols * h + (h - p.height) // 2))
    return out


def made_from(b, lib):
    """The texture files one entry of the board needs."""
    name = b.partition(":")[0]
    return {f"{name}_{i}" for i in range(3)} if name in ("rain_splash", "charge_spark") else set(lib.pair(name))


def members(textures, lib): return [b for row in BOARD for b in row if made_from(b, lib) <= set(textures)]


def main():
    lib = library()
    DRAFT.mkdir(parents=True, exist_ok=True)
    board(lib).save(DRAFT / "1-blocks.png")
    land = pb.draw(terrain(), lib, 1)
    bg = sky(1400, 1000)
    land = land.crop((0, max(0, land.height - 1000), land.width, land.height))
    bg.alpha_composite(land, ((bg.width - land.width) // 2, bg.height - land.height))
    bg.alpha_composite(rain_layer(bg.width, bg.height, DRAFT / "textures/environment", .3))
    bg.convert("RGB").save(DRAFT / "2-terrain-and-sky.png")
    for n, (name, build) in enumerate(LANDMARKS.items(), 3): landmark_picture(build(), lib).save(DRAFT / f"{n}-{name}.png")
    sky(1400, 700).convert("RGB").save(DRAFT / "5-sky.png")
    (DRAFT / "groups").mkdir(exist_ok=True)                                         # one picture per pipeline brief
    for group, textures in art.GROUPS.items():
        im = sky(1000, 1000) if group == "storm-sky" else on_square([tile(b, lib) for b in members(textures, lib)])
        back = Image.new("RGBA", im.size, (58, 66, 88, 255)); back.alpha_composite(im)
        back.convert("RGB").save(DRAFT / "groups" / f"{group}.png")
    print("Draft pictures in", DRAFT)


if __name__ == "__main__":
    main()
