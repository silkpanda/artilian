"""What it is like to be stalked by the Spindle, through the player's eyes. A drawing of the idea, not the game.

    python tools/art/dark_sky_stalking_picture.py     # after make_dark_sky_spindle.py. Writes draft/42-spindle-stalking.gif
"""

import math
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).parent))
from creature_motion import keys  # noqa: E402
from creature_moves_picture import _one, load  # noqa: E402
from dark_sky_scenes import DRAFT, fog, font, sky  # noqa: E402

W, H, FPS, EYE = 720, 405, 14, 1.62
ZOOM = H / 2 / math.tan(math.radians(35))                                      # Minecraft's normal view is 70 degrees from top to bottom
FAR, NEAR = (46, 13), (-43, 10)                                                 # (degrees to the side, blocks away): where it stands first, and after it vanishes
LOOKED, GONE, AGAIN, END = 3.4, 5.2, 7.2, 10.2                                 # when you are looking at it, when it goes, when it is back, when the picture ends


def look(t): return keys(t, (0, 0), (2.6, 0), (LOOKED, 46), (6.2, 46), (AGAIN, 2), (END, 2))


def place(deg, away, up, facing):
    """Where a spot lands in the picture, or None if it is behind you."""
    a = math.radians(deg - facing)
    if math.cos(a) < .25: return None
    d = away * math.cos(a)
    return W / 2 + ZOOM * math.tan(a), H / 2 + ZOOM * (EYE - up) / d, ZOOM / d


def world(facing, back):
    """The storm, the ground and some dead trees, turned to where you are looking."""
    x = round((facing + 70) * 7); page = back.crop((x, 0, x + W, H)); d = ImageDraw.Draw(page)
    for y in range(H // 2, H):
        k = (y - H / 2) / (H / 2); d.line([(0, y), (W, y)], fill=tuple(round(v * (.8 + .7 * k)) for v in (50, 51, 52)))
    rng = np.random.default_rng(4)
    for deg, away in sorted(((rng.uniform(-110, 130), rng.uniform(11, 34)) for _ in range(46)), key=lambda v: -v[1]):
        tall, lean, arms = rng.uniform(5, 9), rng.uniform(-.5, .5), [(rng.uniform(.45, .95), rng.choice((-1, 1)), rng.uniform(.8, 2)) for _ in range(5)]
        spot = place(deg, away, 0, facing)
        if spot is None: continue
        x, y, k = spot; dim = tuple(round(v + (46 - v) * min(1, away / 38)) for v in (9, 9, 11)); at = lambda u, side=0, x=x, y=y, k=k, lean=lean: (x + (lean * u / 6 + side) * k, y - u * k)
        d.line([at(0), at(tall)], fill=dim, width=max(2, round(.45 * k)))
        for u, side, long in arms: d.line([at(u * tall), at(u * tall + long * .6, side * long)], fill=dim, width=max(1, round(.18 * k)))
    return page


def main():
    clips = load("spindle")[1]; long = clips["animation.spindle.vanish"]["animation_length"]
    jobs, plan = [], []
    for i in range(round(END * FPS)):
        t = i / FPS; spot = FAR if t < GONE + long else NEAR
        if GONE + long <= t < AGAIN - .5: plan.append((t, None)); continue
        clip, at = ("vanish", t - GONE) if GONE <= t < GONE + long else ("lurk", (t * .9) % 6)
        plan.append((t, spot)); jobs.append(("spindle", f"animation.spindle.{clip}", at, 0, 0, (0, 60, 3.4), 512))
    with ProcessPoolExecutor() as pool: shots = iter(list(pool.map(_one, jobs, chunksize=4)))
    back = fog(sky(1700, H, bolts=(), rain=0, face=None), strength=.6).convert("RGBA"); pages = []
    for t, spot in plan:
        page = world(look(t), back)
        if spot:
            shot, here = Image.fromarray(next(shots)), place(spot[0], spot[1], 0, look(t))
            if here:
                x, y, k = here; size = round(512 / 3.4 / 16 * .95 * k)                  # it is drawn at .95 in the game
                small = np.array(shot.resize((size, size), Image.LANCZOS)); small[..., :3] = small[..., :3] * (.85 if spot is FAR else 1)
                floor = (256 + 60 * 3.4) / 512 * size
                page.paste(Image.fromarray(small), (round(x - size / 2), round(y - floor)), Image.fromarray(small))
        d = ImageDraw.Draw(page); d.line([(W / 2 - 7, H / 2), (W / 2 + 7, H / 2)], fill=(200, 200, 200), width=2); d.line([(W / 2, H / 2 - 7), (W / 2, H / 2 + 7)], fill=(200, 200, 200), width=2)
        words = ("Something is standing there..." if t < 2.6 else "Look at it" if t < LOOKED + .3 else "Look too long..." if t < GONE + long else "Gone" if t < AGAIN - .5 else "Closer")
        d.text((W / 2, H - 34), words, font=font(28), fill="white", anchor="mm"); pages.append(page.convert("RGB"))
    colors = Image.fromarray(np.concatenate([np.array(p)[::3, ::3] for p in pages[::12]])).quantize(224, method=Image.Quantize.MEDIANCUT)
    pages = [p.quantize(palette=colors, dither=Image.Dither.NONE) for p in pages]
    pages[0].save(DRAFT / "42-spindle-stalking.gif", save_all=True, append_images=pages[1:], duration=round(1000 / FPS), loop=0, optimize=True)


if __name__ == "__main__": main()
