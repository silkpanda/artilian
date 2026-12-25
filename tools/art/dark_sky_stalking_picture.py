"""What it is like to be stalked by the Spindle, through the player's eyes. A drawing of the idea, not the game.

    python tools/art/dark_sky_stalking_picture.py     # after make_dark_sky_spindle.py. Writes draft/42 (being stalked) and draft/43 (each way it hides)
"""

import math
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).parent))
from creature_motion import keys, turn  # noqa: E402
from creature_moves_picture import load, pose, raster  # noqa: E402
from dark_sky_scenes import DRAFT, dead_tree, fog, font, sky  # noqa: E402

W, H, FPS, EYE = 720, 405, 14, 1.62 * 16
ZOOM = H / 2 / math.tan(math.radians(35))                                      # Minecraft's normal view is 70 degrees from top to bottom
STAND, SCALE, CORNER = 22.7 * .95, .95, 2.6                                    # how far behind the middle of the trunk it stands, how big the game draws it, and its step to the side when you see the trunk corner on
FOG = np.array((58, 60, 66))
BLOCKS = "boltwood_log", "boltwood_log_top", "boltwood_log_face", "thunderstone", "boltwood_leaves"


def spot(deg, away): return np.array((math.sin(math.radians(deg)), 0, math.cos(math.radians(deg)))) * away * 16


FIRST, SECOND = (40, 6.5, 8), (-37, 4.4, 8)                                    # its trees: (degrees to the side, blocks away, how tall)
LOOKED, GONE, ROUND, AGAIN, END = 5.4, 7.0, 9.2, 11.0, 16.6                    # you are looking at it, it goes, you see nobody is there, you turn back, the end


def look(t): return keys(t, (0, 0), (4.4, 0), (LOOKED, 38), (7.6, 38), (ROUND, 104), (9.8, 104), (AGAIN, 0), (14.4, 0), (15.2, -31), (END, -31))
def walk(t): return np.array((keys(t, (0, 0), (7.6, 0), (ROUND, -1), (9.8, -1), (AGAIN, 0), (END, 0)), 0, keys(t, (0, 0), (7.6, 0), (ROUND, 7.5), (9.8, 7.5), (AGAIN, 0), (END, 0)))) * 16

def near(t): return keys(t, (0, 1), (5.0, 1), (6.2, 2.1), (GONE + .7, 2.1), (8.4, 1), (14.8, 1), (15.8, 1.9), (END, 1.9))                  # leaning in to see
def lift(t): return keys(t, (0, 30), (4.4, 30), (5.0, 60), (6.2, 150), (GONE + .7, 150), (8.4, 30), (14.4, 30), (15.2, 45), (15.8, 60), (END, 60))      # looking up


def acting(t):
    """(clip, moment, tree, which way it faces the picture) or None while it is not there at all."""
    if t < GONE: return "peek_left", min(max(0, t - .5), 5.04), FIRST
    if t < GONE + .5: return "hide_left", t - GONE, FIRST
    if t < AGAIN - .4: return None
    return "hang_right", min((t - AGAIN + .4) * 1.05, 5.04), SECOND


def build(blocks, where, sheet):
    """The faces of some of the realm's own blocks, {(x, y, z): name}, as raster wants them. BLOCKS is the order of their textures on the sheet."""
    out = []
    for (x, y, z), kind in blocks.items():
        side = (BLOCKS.index(kind.split(":")[0]) * 16, sheet, 16, 16); end = (16, sheet, 16, 16) if "log" in kind else side; boxes = [((0, 0, 0), (8, 8, 8))]
        if ":fence" in kind: boxes = [((0, 0, 0), (2, 8, 2))] + [((5 * i, up, 5 * j), (3 if i else 1, 1.5, 3 if j else 1)) for i, j in ((1, 0), (-1, 0), (0, 1), (0, -1)) if (x + i, y, z + j) in blocks for up in (-1, 5)]
        for (off, size), (n, u, shade) in ((b, f) for b in boxes for f in (((0, 0, -1), (1, 0, 0), .8), ((0, 0, 1), (-1, 0, 0), .8), ((1, 0, 0), (0, 0, 1), .6), ((-1, 0, 0), (0, 0, -1), .6), ((0, 1, 0), (1, 0, 0), 1), ((0, -1, 0), (1, 0, 0), .5))):
            mid = np.array((x * 16, y * 16 + 8, z * 16)) + off + where
            if len(boxes) == 1 and ":fence" not in blocks.get((x + n[0], y + n[1], z + n[2]), ":fence"): continue                  # between two solid blocks, never seen
            n, u = np.array(n), np.array(u); v = np.cross(n, u) if n[1] else np.array((0, 1, 0)); size = np.array(size)
            corner = lambda a, b, n=n, u=u, v=v, size=size, mid=mid: mid + (n + a * u + b * v) * size
            out.append((np.array([corner(-1, 1), corner(1, 1), corner(1, -1), corner(-1, -1)]), end if n[1] else side, 1, 1, False, False, shade))
    return out


def tree(where, tall, seed, sheet): blocks = {}; dead_tree(blocks, 0, 0, 0, tall, seed); return build(blocks, where, sheet)


def scene():
    """The Spindle, and a wood to hide in. Its sheet gets the log textures added at the bottom."""
    model = load("spindle"); tex, lit = model[3], model[5]; high, wide = tex.shape[:2]
    more = np.zeros((16, wide, 4), np.uint8)
    for i, n in enumerate(BLOCKS): more[:, i * 16:i * 16 + 16] = np.array(Image.open(DRAFT / f"textures/block/{n}.png").convert("RGBA"))[:16, :16]
    rng = np.random.default_rng(11); wood = []
    for i, (deg, away, tall) in enumerate((FIRST, SECOND)): wood += tree(spot(deg, away), tall, i + 3, high)
    for i in range(34):
        deg, away = rng.uniform(-115, 150), rng.uniform(14, 34)
        if min(abs(deg - FIRST[0] + 6), abs(deg - SECOND[0] - 6)) > 13: wood += tree(spot(deg, away), int(rng.integers(5, 9)), i, high)
    return model, np.concatenate((tex, more)), np.concatenate((lit, np.zeros((16, wide), bool))), wood


def made(): return made.__dict__.setdefault("it", None) or made.__dict__.update(it=scene()) or made.it


def actor(clip, at, deg, home, back=STAND):
    """The Spindle's faces, standing back behind home and facing you. home is in the direction deg."""
    model = made()[0]; where = pose(model[0], model[1][f"animation.spindle.{clip}"], at); toward = turn(0, deg, 0)
    return [((toward @ ((rot @ np.array(pts, float).T + shift[:, None]) * SCALE + np.array(((0,), (0,), (back,))))).T + home, *rest) for bone, pts, *rest in model[2] for rot, shift in (where[bone],)]


def paint(faces, eye, deg, zoom, up):
    """What you see, looking deg to the side. up slides the view up the picture."""
    _, tex, lit, _ = made(); a = math.radians(deg); right, ahead = np.array((math.cos(a), 0, -math.sin(a))), np.array((math.sin(a), 0, math.cos(a))); spots = []
    for pts, *rest in faces:
        q = pts - eye; far = q @ ahead
        if far.min() < 6: continue
        spots.append((np.stack((W / 2 + ZOOM * zoom * (q @ right) / far, W / 2 - ZOOM * zoom * q[:, 1] / far, far), 1), *rest))
    out, depth = raster(spots, tex, lit, W)
    haze = np.clip((depth / 16 - 4) / 34, 0, .85)[..., None]; out = np.minimum(out * (1.3, 1.3, 1.3, 1), 255); out[..., :3] = out[..., :3] * (1 - haze) + FOG * haze
    top = (W - H) // 2 - round(up)
    return out[top:top + H].astype(np.uint8)


def ground(page, up):
    low, d = H // 2 + round(up), ImageDraw.Draw(page)
    for y in range(low, H): d.line([(0, y), (W, y)], fill=tuple(round(v * (.85 - .35 * (y - low) / (H / 2))) for v in FOG))


def shot(t):
    faces, act = made()[3], acting(t)
    if act:
        name, at, (deg, away, _) = act
        faces = actor(name, at, deg, spot(deg, away) + turn(0, deg, 0) @ np.array(((-CORNER if "left" in name else CORNER), 0, 0))) + faces
    return paint(faces, walk(t) + (0, EYE, 0), look(t), near(t), lift(t))


HIDING = ("Peeks round", "peek_left", "hide_left"), ("Hangs upside down", "hang_right", "hang_hide_right"), ("Waves", "wave_left", "wave_hide_left"), ("Rises up", "rise", "rise_hide")
SEEN, REST = 5.04, 1.1                                                          # how long you get before it hides, and the empty tree after


def place(job):
    """One hiding place at one moment, straight ahead of you."""
    (_, clip, hide), t = job; low = clip == "rise"; home = spot(0, 7); sheet = made()[0][3].shape[0]
    faces = build({(x, y, 0): "thunderstone" for x in range(-2, 3) for y in range(2)}, home, sheet) if low else tree(home, 8, 6, sheet)
    if t < SEEN + .5: faces = actor(clip if t < SEEN else hide, t if t < SEEN else t - SEEN, 0, home, 68 * SCALE if low else STAND) + faces
    return paint(faces, np.array((0, EYE, 0)), 0, 1.75, 20 if low else 125)


def hiding(back):
    """Every way it hides, side by side."""
    times = [i / FPS for i in range(round((SEEN + .5 + REST) * FPS))]
    with ProcessPoolExecutor() as pool: shots = iter(list(pool.map(place, [(h, t) for t in times for h in HIDING], chunksize=4)))
    pages, left = [], (W - H) // 2
    for _ in times:
        sheet = Image.new("RGB", (H * 2 + 6, H * 2 + 6), (12, 12, 14))
        for i, (says, clip, _) in enumerate(HIDING):
            page = back.crop((200 + 300 * i, 0, 200 + 300 * i + W, H)); ground(page, 20 if clip == "rise" else 125); page.alpha_composite(Image.fromarray(next(shots)))
            tile = page.crop((left, 0, left + H, H)); ImageDraw.Draw(tile).text((14, 10), says, font=font(26), fill="white"); sheet.paste(tile.convert("RGB"), (i % 2 * (H + 6), i // 2 * (H + 6)))
        pages.append(sheet)
    save(pages, "43-spindle-hiding-places.gif")


def save(pages, name):
    dots = np.concatenate([np.array(p).reshape(-1, 3)[::5] for p in pages[::4]]); bright = dots[np.ptp(dots.astype(int), axis=1) > 45]          # its reds and yellows get their own share of the colors
    pick = lambda some, n: Image.fromarray(some[None].copy()).quantize(n, method=Image.Quantize.MEDIANCUT).getpalette()[:n * 3]
    colors = Image.new("P", (1, 1)); colors.putpalette(pick(dots, 176) + pick(bright, 72)); pages = [p.quantize(palette=colors, dither=Image.Dither.NONE) for p in pages]
    pages[0].save(DRAFT / name, save_all=True, append_images=pages[1:], duration=round(1000 / FPS), loop=0, optimize=True)


def words(t):
    if t < 1.6: return "You are alone. Probably."
    if t < 4.4: return "Something is behind that tree..."
    if t < GONE: return "Look too long..."
    if t < ROUND - .4: return "and it slips away"
    return "Nobody there" if t < AGAIN - .6 else "" if t < AGAIN + 1.4 else "It followed you"


def main():
    back = fog(sky(2100, H, bolts=(), rain=0, face=None), strength=.6).convert("RGBA"); hiding(back)
    times = [i / FPS for i in range(round(END * FPS))]
    with ProcessPoolExecutor() as pool: shots = list(pool.map(shot, times, chunksize=4))
    pages = []
    for t, picture in zip(times, shots, strict=True):
        x = round((look(t) + 70) * 7); page = back.crop((x, 0, x + W, H)); ground(page, lift(t)); page.alpha_composite(Image.fromarray(picture)); d = ImageDraw.Draw(page)
        for line in ([(W / 2 - 7, H / 2), (W / 2 + 7, H / 2)], [(W / 2, H / 2 - 7), (W / 2, H / 2 + 7)]): d.line(line, fill=(200, 200, 200), width=2)
        d.text((W / 2, H - 34), words(t), font=font(28), fill="white", anchor="mm"); pages.append(page.convert("RGB"))
    save(pages, "42-spindle-stalking.gif")


if __name__ == "__main__": main()
