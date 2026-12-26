"""Dark Sky landmarks and terrain as block scenes, and the draft pictures made from them (Phase 11 Stage 2).

    python tools/art/dark_sky_scenes.py              # writes the pictures into qa/reference/dark-sky/draft
    python tools/art/dark_sky_scenes.py --export     # writes the landmarks, block by block, for the mod's data generator

ArtilianStructureTemplateProvider reads the exported lists, so the game gets exactly the buildings in the approved pictures.
"""

import argparse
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
FACES = {"storm_turf": ("storm_turf_top", "storm_turf_side"), "boltwood_log": ("boltwood_log_top", "boltwood_log"),
         "boltwood_log_face": ("boltwood_log_top", "boltwood_log_face"), "gravestone": ("gravestone_side", "gravestone")}
GLOW = ("charged_thunderstone", "storm_lantern", "bone_bloom")
PLANS = ROOT / "src/main/resources/landmarks"
PARTICLES = ("rain_splash", "charge_spark", "red_splash")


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


def red(scene):
    """The same place while the red rain falls: every black pool turns to blood."""
    return {p: b.replace("black_pool", "blood_pool") for p, b in scene.items()}


def dead_tree(s, x, y, z, tall, seed, face=True):
    """A bare trunk that splits into thin, grasping branches. One log has a face in the bark."""
    rng = np.random.default_rng(seed)
    for i in range(tall): s[x, y + i, z] = "boltwood_log"
    if face: s[x, y + 2, z] = "boltwood_log_face"
    for n, (dx, dz) in enumerate(((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (-1, -1))):
        bx, by, bz = x, y + tall - 1 - n % 3, z
        for i in range(int(rng.integers(3, 6))):
            if i % 2 == 0 or not (dx and dz): bx += dx
            if i % 2 == 1 or not (dx and dz): bz += dz
            s.setdefault((bx, by, bz), "boltwood_log:fence")
            if i and rng.random() < .75: by += 1; s.setdefault((bx, by, bz), "boltwood_log:fence")
            if i > 1 and rng.random() < .3: s.setdefault((bx, by - 1, bz), "boltwood_leaves:cross")       # rags hanging off it
    for i in range(2): s.setdefault((x, y + tall + i, z), "boltwood_log:fence")


def hollow_house():
    """15 x 24 x 15. A rotting two-storey house with a crooked tower. One window is lit, and nobody lives there."""
    s, rng = {}, np.random.default_rng(13)
    for x in range(15):
        for z in range(15): s[x, 0, z] = "storm_turf" if min(x, z, 14 - x, 14 - z) < 1 or rng.random() < .25 else "thunderstone"
    fill(s, 2, 1, 2, 12, 1, 10, "thunderstone")
    for y in range(2, 10):                                                          # walls, 11 wide and 9 deep, with gaps where boards fell off
        for x in range(2, 13):
            for z in range(2, 11):
                if x in (2, 12) or z in (2, 10):
                    corner = x in (2, 12) and z in (2, 10)
                    s[x, y, z] = "boltwood_log" if corner or y == 6 else "boltwood_planks"
    fill(s, 3, 6, 3, 11, 6, 9, "boltwood_planks")                                    # upstairs floor
    for p in ((12, 3, 4), (12, 8, 3), (9, 9, 10), (12, 5, 8)): s.pop(p)
    for z in (4, 8):                                                                # windows on the east side
        for y in (3, 4): s[12, y, z] = "stormglass:pane_z"
    for y in (7, 8): s[12, y, 6] = "storm_lantern"                                  # the lit one, with someone in it
    for y in (7, 8): s[8, y, 10] = s[11, y, 10] = "stormglass:pane_x"
    for y in (3, 4): s[11, y, 10] = "stormglass:pane_x"
    for y in (2, 3, 4): s.pop((8, y, 10)); s.pop((9, y, 10), None)                  # the front door is open
    s[9, 4, 10] = "boltwood_planks:stairs_east_top"
    for x in range(6, 13):                                                          # porch, with missing boards and one missing post
        for z in (11, 12):
            if (x, z) not in ((7, 12), (11, 11)): s[x, 1, z] = "boltwood_planks:slab_top"
            if (x, z) not in ((9, 12), (10, 12), (7, 11)): s[x, 5, z] = "boltwood_planks:slab"
    for x in (6, 12):
        for y in (2, 3, 4): s[x, y, 12] = "boltwood_log:post"
    for x in (8, 9): s[x, 1, 13] = "thunderstone:stairs_north"
    for i in range(6):                                                              # steep roof, ridge running east to west, with holes in it
        for x in range(1, 14):
            for z, way in ((1 + i, "south"), (11 - i, "north")):
                if i == 5: s[x, 10 + i, 6] = "thunderstone:slab"
                elif rng.random() > .07: s[x, 10 + i, z] = f"thunderstone:stairs_{way}"
        for x in (2, 12):
            for z in range(2 + i, 11 - i): s[x, 10 + i, z] = "boltwood_planks"
    s[12, 12, 6] = "stormglass:pane_z"
    for y in range(10, 18): s[4 if y < 15 else 3, y, 3] = "thunderstone" if y < 17 else "thunderstone:wall"          # the chimney leans
    for y in range(1, 17):                                                          # the tower, front left, one block askew at the top
        o = 1 if y > 11 else 0
        for x in range(1, 6):
            for z in range(9, 14):
                if x in (1, 5) or z in (9, 13): s[x - o, y, z] = "boltwood_log" if x in (1, 5) and z in (9, 13) else "thunderstone" if y < 3 or y == 11 else "boltwood_planks"
                elif y in (6, 11): s[x - o, y, z] = "boltwood_planks"
                else: s.pop((x, y, z), None)
    for y in (4, 8, 9): s[3, y, 13] = "stormglass:pane_x"; s[5, y, 11] = "stormglass:pane_z"
    for y in (13, 14): s[2, y, 13] = "charged_thunderstone:post"; s[4, y, 11] = "charged_thunderstone:post"
    for n in range(3):
        for k in (0, 1):
            y = 17 + n * 2 + k
            lo, hi = n, 4 - n
            for i in range(lo, hi + 1):
                for x, z in ((i, 9 + lo), (i, 9 + hi), (lo, 9 + i), (hi, 9 + i)): s[x, y, z] = "thunderstone"
    s[2, 23, 11] = "charged_thunderstone:post"
    for x, z in ((14, 3), (13, 13), (0, 4), (14, 9)): s[x, 1, z] = "rain_reed:cross"
    s[7, 1, 14] = "bone_bloom:cross"; s[13, 1, 11] = "gravestone:grave"
    return s


def graveyard():
    """15 x 14 x 15. A fenced graveyard with a crypt whose door is open, and one grave that has been dug from the inside."""
    s, rng = {}, np.random.default_rng(6)
    for x in range(15):
        for z in range(15):
            s[x, 0, z] = "thunderstone"; s[x, 1, z] = "thunderstone"
            s[x, 2, z] = "storm_turf" if rng.random() > .12 else "thunderstone"
    for i in range(15):                                                             # iron-dark fence, broken in places
        for x, z in ((i, 0), (i, 14), (0, i), (14, i)):
            if (x, z) in ((6, 14), (7, 14), (8, 14), (14, 5), (14, 6), (3, 14)): continue
            s[x, 3, z] = "thunderstone:wall" if (x + z) % 4 == 0 else "boltwood_log:fence"
            if (x + z) % 4 == 0: s[x, 4, z] = "thunderstone:post"
    for x in (5, 9):                                                                # gate
        for y in (3, 4, 5): s[x, y, 14] = "thunderstone:wall"
        s[x, 6, 14] = "storm_lantern"
    fill(s, 2, 3, 1, 8, 3, 6, "thunderstone")                                       # the crypt, back left
    for y in range(4, 8):
        for x in range(2, 9):
            for z in range(1, 7):
                if x in (2, 8) or z in (1, 6): s[x, y, z] = "boltwood_log" if x in (2, 8) and z in (1, 6) else "thunderstone"
    for y in (4, 5, 6): s.pop((5, y, 6)); s[4, y, 6] = s[6, y, 6] = "thunderstone:wall"
    s[5, 7, 6] = "charged_thunderstone"; s[5, 3, 7] = "thunderstone:stairs_north"
    for y in (5, 6): s[8, y, 3] = "stormglass:pane_z"
    for i in range(4):
        for z in range(0, 8): s[1 + i, 8 + i, z] = "thunderstone:stairs_east"; s[9 - i, 8 + i, z] = "thunderstone:stairs_west"
        for x in range(2 + i, 9 - i): s[x, 8 + i, 1] = s[x, 8 + i, 6] = "thunderstone"
    for z in range(0, 8): s[5, 12, z] = "thunderstone:slab"
    s[5, 12, 7] = "thunderstone:wall"; s[5, 13, 7] = "charged_thunderstone:post"
    for x, z, lean in ((3, 9, 0), (6, 9, 0), (12, 8, 0), (12, 10, 1), (3, 12, 0), (11, 6, 0)): s[x, 3, z] = "gravestone:grave" if not lean else "gravestone:grave_x"
    for x, z in ((6, 11), (12, 11)): s[x, 3, z] = "thunderstone:slab"               # stones that fell over
    for x in (9, 10):                                                               # the open grave, soil thrown outward
        for z in (10, 11, 12): s.pop((x, 2, z)); s.pop((x, 1, z))
    s[9, 3, 9] = "gravestone:grave"
    for x, z in ((8, 11), (8, 12), (11, 12)): s[x, 3, z] = "storm_turf:slab"
    for x in (9, 10):                                                               # flooded to the brim, with one hand still in it
        for z in (10, 11, 12): s[x, 1, z] = "thunderstone"; s[x, 2, z] = "black_pool:pool"
    s[9, 3, 12] = "bone_bloom:cross"
    for x, z in ((3, 10), (6, 10), (13, 5), (2, 13), (13, 12)): s[x, 3, z] = "bone_bloom:cross" if x % 3 == 0 else "rain_reed:cross"
    dead_tree(s, 11, 3, 3, 7, 5)
    return {p: b for p, b in s.items() if 0 <= p[0] < 15 and 0 <= p[2] < 15 and p[1] < 14}


def terrain(n=34):
    """Dead ground under black peaks, with every ground block and plant in it."""
    s, rng = {}, np.random.default_rng(4)
    peaks = [(4, 5, 25, 1.9), (12, 2, 19, 2.1), (2, 15, 20, 2.0), (21, 4, 14, 2.0), (4, 25, 13, 2.2), (9, 9, 12, 2.3), (29, 2, 10, 2.0)]
    top = {}
    for x in range(n):
        for z in range(n):
            soft = 2 + 1.2 * math.sin(x / 5.2) + 1.1 * math.cos(z / 4.3 + x / 9)
            rock = max(h - r * (abs(x - px) + abs(z - pz)) * .62 - r * max(abs(x - px), abs(z - pz)) * .5 + rng.random() * 1.6 for px, pz, h, r in peaks)
            top[x, z] = h = max(1, round(max(soft, rock)))
            for y in range(h + 1): s[x, y, z] = "thunderstone"
            if rock <= soft + 1: s[x, h, z] = "storm_turf"
    x, z, side = 4, 5, 0                                                            # a single vein, down the tallest peak
    while top[x, z] > 9:
        for y in range(max(0, min(top[x + 1, z], top[x, z + 1], top[x, z])), top[x, z] + 1): s[x, y, z] = "charged_thunderstone"
        if rng.random() < .3: side = 1 - side
        x, z = (x + 1, z) if side else (x, z + 1)
    trees = ((20, 14, 7), (28, 22, 8), (14, 26, 7), (29, 10, 6), (21, 29, 6))
    for x, z, tall in trees: dead_tree(s, x, top[x, z] + 1, z, tall, x * z)
    for x, z in ((23, 19), (25, 18), (22, 21), (18, 20), (25, 26), (17, 31)): s[x, top[x, z] + 1, z] = "gravestone:grave"
    for x, z in ((30, 28), (31, 28), (30, 29), (31, 29), (29, 29)): s[x, top[x, z] + 1, z] = "thundercloud"
    s[31, top[31, 28] + 2, 28] = "thundercloud"
    pools = np.random.default_rng(2)
    for x, z, size in ((24, 16, 15), (20, 24, 12), (28, 30, 8), (14, 30, 9), (30, 18, 7), (25, 22, 6)):       # they lie in dips one block deep
        spots, wet, h = [(x, z)], set(), top[x, z]
        while spots and len(wet) < size:
            x, z = spots.pop(int(pools.integers(len(spots))))
            near = [(x + 1, z), (x - 1, z), (x, z + 1), (x, z - 1)]
            if (x, z) in wet or s.get((x, h, z)) != "storm_turf" or (x, h + 1, z) in s or any(top.get(n, 0) != h for n in near): continue
            wet.add((x, z)); spots += near
        for x, z in wet: s[x, h, z] = "black_pool:pool"
    for _ in range(80):
        x, z = (int(v) for v in rng.integers(6, n, 2))
        if s.get((x, top[x, z], z)) == "storm_turf" and (x, top[x, z] + 1, z) not in s:
            s[x, top[x, z] + 1, z] = "rain_reed:cross" if rng.random() < .7 else "bone_bloom:cross"
    return s


LANDMARKS = {"hollow-house": hollow_house, "graveyard": graveyard}


def sky(w, h, textures=None, bolts=((.17, 0, 1.4),), rain=.7, red=False, face=.70):
    """The sky as the game would layer it: horizon, two cloud decks in perspective, a bolt, rain. red is the rare red storm.
    face is where the thing in the clouds shows up while the bolt flashes, or None."""
    env = Path(textures or DRAFT / "textures") / "environment"
    v = np.linspace(0, 1, h)[:, None, None]
    img = Image.fromarray(np.broadcast_to(np.array([9, 10, 12]) * (1 - v ** 1.6) + np.array([84, 12, 18] if red else [54, 58, 60]) * v ** 1.6, (h, w, 3)).astype(np.uint8)).convert("RGBA")
    deck = np.array(Image.open(env / "storm_clouds.png").convert("RGBA"))
    yy, xx = np.mgrid[:h, :w]
    far = 1 / np.clip(1.12 - yy / (h * .78), .06, None)                             # rows near the horizon are farther away
    for scale, shift, strength in ((60, 40, 1.0), (105, 150, .75)):
        layer = deck[(far * scale + shift).astype(int) % 256, ((xx - w / 2) * far * scale / (w * .55) + shift).astype(int) % 256].copy()
        if red: layer[..., :3] = (layer[..., :3] * (1.25, .30, .32)).astype(np.uint8)       # the game tints the same clouds, no second texture
        layer[..., 3] = (layer[..., 3] * strength * np.clip(1.25 - yy / (h * .72), 0, 1)).astype(np.uint8)
        img.alpha_composite(Image.fromarray(layer))
    if face is not None:
        f = Image.open(env / "cloud_face.png").convert("RGBA").resize((round(h * .52), round(h * .52)), Image.NEAREST)
        if red: f = Image.merge("RGBA", [c.point(lambda p, k=k: min(255, int(p * k))) for c, k in zip(f.split(), (1.1, .34, .34, 1), strict=True)])
        img.alpha_composite(f, (max(0, round(face * w - f.width / 2)), round(h * .01)))
    sheet = Image.open(env / "lightning_bolts.png")
    for at, which, k in bolts:
        b = sheet.crop((which * 64, 0, which * 64 + 64, 128)); b = b.resize((round(64 * k * h / 420), round(128 * k * h / 420)), Image.NEAREST)
        flash = np.exp(-(((xx - at * w) / (w * .13)) ** 2 + ((yy - h * .1) / (h * .24)) ** 2))[..., None] * np.array([150, 70, 72] if red else [104, 116, 134])
        img = Image.fromarray(np.dstack([np.minimum(255, np.array(img.convert("RGB")) + flash), np.full((h, w), 255)]).astype(np.uint8))
        img.alpha_composite(b, (max(0, round(at * w - b.width / 2)), 0))
    if rain: img.alpha_composite(rain_layer(w, h, env, rain, red))
    return img


def fog(img, red=False, strength=.62):
    """Ground fog, thickest low down, and dark corners. In the game this is the biome's fog color, not a texture."""
    w, h = img.size
    yy, xx = np.mgrid[:h, :w]
    drift = .5 + .5 * np.sin(xx / 170 + np.sin(yy / 60) * 1.4) * np.cos(yy / 45 + xx / 400)
    a = np.clip((yy / h - .38) * 1.5, 0, 1) * (.35 + .65 * drift) * strength
    out = np.array(img.convert("RGB"), float)
    out = out * (1 - a[..., None]) + np.array([70, 20, 24] if red else [92, 97, 99]) * a[..., None]
    out *= np.clip(1.25 - .62 * np.hypot((xx - w / 2) / (w / 2), (yy - h / 2) / (h / 2)) ** 2, .35, 1)[..., None]
    return Image.fromarray(out.astype(np.uint8)).convert("RGBA")


def rain_layer(w, h, env, strength, red=False):
    r = Image.open(env / ("red_rain.png" if red else "glowing_rain.png")).convert("RGBA").resize((128, 512), Image.NEAREST)
    out = Image.new("RGBA", (w, h))
    for x in range(0, w, 128):
        for y in range(-(x * 37 % 512), h, 512): out.paste(r, (x, y))
    out.putalpha(out.getchannel("A").point(lambda a: int(a * strength)))
    return out


def font(size):
    try: return ImageFont.truetype("arial.ttf", size)
    except OSError: return ImageFont.load_default(size)


def landmark_picture(scene, lib, textures=None, red=False):
    """The building from its front corner and its back corner, under the sky."""
    a, b = pb.draw(scene, lib, 2), pb.draw(scene, lib, 2, turn=2)
    bg = sky(a.width + b.width + 60, max(a.height, b.height) + 60, textures, bolts=((.5, 1, 1.1),), rain=.45, red=red, face=None)
    bg = fog(bg, red, strength=.8)
    bg.alpha_composite(a, (20, bg.height - a.height - 20)); bg.alpha_composite(b, (a.width + 40, bg.height - b.height - 20))
    return bg.convert("RGB")


BOARD = [["storm_turf", "thunderstone", "charged_thunderstone", "thundercloud", "stormglass"],
         ["boltwood_log", "boltwood_log_face", "boltwood_planks", "boltwood_leaves", "boltwood_sapling:cross"],
         ["storm_lantern", "gravestone:grave", "bone_bloom:cross", "rain_reed:cross", "third_realm_portal:pane_x"],
         ["black_pool:layer", "blood_pool:layer", "rain_splash", "charge_spark", "red_splash"]]
NAMES = {"third_realm_portal": "Portal (new look)", "storm_turf": "Dead Turf", "boltwood_log": "Dead Log", "boltwood_log_face": "Screaming Log",
         "boltwood_planks": "Rotten Planks", "boltwood_leaves": "Tattered Leaves", "boltwood_sapling": "Dead Sapling", "stormglass": "Haunted Glass",
         "storm_lantern": "Watcher Lantern"}


def tile(b, lib, textures=None):
    """One block, plant or particle, large, on a transparent background."""
    if b not in PARTICLES: return pb.draw({(0, 0, 0): b}, lib, 6, bloom=False, pad=0)
    out = Image.new("RGBA", (232, 210))
    for i in range(3):                                                              # a particle's three frames, in order
        im = Image.open(Path(textures or DRAFT / "textures") / "particle" / f"{b}_{i}.png").resize((72, 72), Image.NEAREST)
        out.alpha_composite(im, (i * 80, 70))
    return out


def board(lib):
    """Every block, plant and particle on its own, with its name. The briefs point at parts of this picture."""
    w, h = 300, 270
    img = Image.new("RGB", (5 * w, len(BOARD) * h), (66, 70, 80))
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
    return {f"{name}_{i}" for i in range(3)} if name in PARTICLES else set(lib.pair(name))


def members(textures, lib): return [b for row in BOARD for b in row if made_from(b, lib) <= set(textures)]


def red_storm(textures=None):
    """The red storm's sky, with the three splash frames enlarged along the bottom."""
    im = sky(1000, 1000, textures, red=True)
    for i in range(3):
        s = Image.open(Path(textures or DRAFT / "textures") / "particle" / f"red_splash_{i}.png").resize((160, 160), Image.NEAREST)
        im.alpha_composite(s, (200 + i * 220, 800))
    return im


def world(land, red=False):
    bg = sky(1400, 1000, red=red)
    land = land.crop((0, max(0, land.height - 1000), land.width, land.height))
    bg.alpha_composite(land, ((bg.width - land.width) // 2, bg.height - land.height))
    bg = fog(bg, red)
    bg.alpha_composite(rain_layer(bg.width, bg.height, DRAFT / "textures/environment", .3, red))
    return bg.convert("RGB")


def export():
    """One line per block: x y z name:shape."""
    PLANS.mkdir(parents=True, exist_ok=True)
    for name, build in LANDMARKS.items():
        lines = [f"{x} {y} {z} {b}" for (x, y, z), b in sorted(build().items())]
        (PLANS / f"{name.replace('-', '_')}.txt").write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
        print(name, len(lines), "blocks")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--export", action="store_true", help="write the landmarks for the mod instead of the pictures")
    if p.parse_args().export: return export()
    lib = library()
    DRAFT.mkdir(parents=True, exist_ok=True)
    board(lib).save(DRAFT / "1-blocks.png")
    land = pb.draw(terrain(), lib, 1)
    world(land).save(DRAFT / "2-terrain-and-sky.png")
    world(pb.draw(red(terrain()), lib, 1), red=True).save(DRAFT / "6-red-rain.png")
    landmark_picture(red(graveyard()), lib, red=True).save(DRAFT / "7-blood-pools.png")
    for n, (name, build) in enumerate(LANDMARKS.items(), 3): landmark_picture(build(), lib).save(DRAFT / f"{n}-{name}.png")
    sky(1400, 700).convert("RGB").save(DRAFT / "5-sky.png")
    (DRAFT / "groups").mkdir(exist_ok=True)                                         # one picture per pipeline brief
    for group, textures in art.GROUPS.items():
        im = sky(1000, 1000) if group == "storm-sky" else red_storm() if group == "red-rain" else on_square([tile(b, lib) for b in members(textures, lib)])
        back = Image.new("RGBA", im.size, (66, 70, 80, 255)); back.alpha_composite(im)
        back.convert("RGB").save(DRAFT / "groups" / f"{group}.png")
    print("Draft pictures in", DRAFT)


if __name__ == "__main__":
    main()
