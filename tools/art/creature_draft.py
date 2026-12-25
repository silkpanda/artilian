"""Shared colors and picture code for the Dark Sky creatures. The sculpting itself is in creature_sculpt.py.

Used by make_night_lion.py and make_night_weaver.py. Everything is written into qa/reference/dark-sky/draft, never into the mod.
"""

import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).parent))
import dark_sky_scenes as scenes  # noqa: E402
import make_dark_sky_art as art  # noqa: E402
from preview_geo import _cube_quads, render_angle  # noqa: E402

OUT = scenes.DRAFT / "creatures"
HIDE = [(17, 17, 20), (26, 26, 30), (36, 36, 41), (48, 48, 53), (62, 61, 66), (79, 77, 80), (98, 95, 95)]
MANE = [(7, 7, 8), (12, 12, 14), (19, 18, 20), (28, 26, 28), (40, 37, 38), (56, 51, 50)]
MUZZLE = [(58, 55, 54), (76, 72, 69), (96, 91, 86), (118, 112, 104), (140, 133, 122), (162, 154, 141)]
MOUTH = [(10, 6, 7), (18, 11, 12), (27, 20, 20), (38, 30, 28), (51, 41, 38), (66, 55, 50)]
SHELL = [(11, 12, 15), (17, 19, 24), (25, 28, 34), (35, 39, 47), (48, 53, 63), (66, 72, 83), (92, 99, 111)]
EYES = [(64, 4, 6), (112, 8, 10), (164, 14, 14), (214, 26, 22), (246, 58, 42), (255, 140, 112)]          # red, by the kid's request
BAND = [(48, 45, 42), (66, 62, 56), (86, 80, 72), (108, 101, 89), (132, 123, 107), (156, 146, 126)]


def cut_out(panel):
    """Clear the preview tool's flat background."""
    a = np.array(panel)
    a[(a[..., :3] == (32, 27, 44)).all(-1), 3] = 0
    return Image.fromarray(a)


def shot(m, geo, tex, glow, yaw, pitch, size):
    """One view, trimmed to the animal."""
    p = cut_out(render_angle(_cube_quads(geo, tex.size), tex, glow, yaw, pitch, size))
    return p.crop(p.getbbox())


def picture(form):
    """One big view under the storm, and front, side and back views below it."""
    bg = scenes.fog(scenes.sky(1500, 1000, bolts=((.14, 1, 1.3),), rain=.5, face=None), strength=.7)
    big = shot(*form, 38, -14, 1000)
    if big.height > 600: big.thumbnail((1200, 600), Image.LANCZOS)
    bg.alpha_composite(big, ((1500 - big.width) // 2, 640 - big.height))
    strip = Image.new("RGBA", (1500, 340), (46, 49, 56, 255))
    for i, (name, yaw, pitch) in enumerate((("Front", 0, -6), ("Side", 90, -6), ("Back", 145, -22))):
        im = shot(*form, yaw, pitch, 620); im.thumbnail((480, 290), Image.LANCZOS)
        strip.alpha_composite(im, (i * 500 + (500 - im.width) // 2, 325 - im.height))
        ImageDraw.Draw(strip).text((i * 500 + 14, 10), name, font=scenes.font(24), fill="white")
    bg.alpha_composite(strip, (0, 660))
    return bg.convert("RGB")


def length(geo):
    z = [p[2] for q in _cube_quads(geo, (512, 512)) for p in q[0]]
    return (max(z) - min(z)) / 16


def height(geo):
    y = [p[1] for q in _cube_quads(geo, (512, 512)) for p in q[0]]
    return (max(y) - min(y)) / 16


def sizes(forms, others=()):
    """Every form from the side next to a player, all to the same scale. forms is [(form, scale, name)]. others is [(name, wide, tall)], drawn as plain blocks."""
    block = min(205, 520 / max(height(f[1]) * scale for f, scale, _ in forms))
    bg = scenes.fog(scenes.sky(1500, 620, bolts=(), rain=.3, face=None), strength=.6)
    d, x, floor = ImageDraw.Draw(bg), 60, 560
    d.line([(0, floor), (1500, floor)], fill=(120, 122, 124), width=3)
    for w, lo, hi in ((.5, 1.35, 1.8), (.25, .65, 1.35), (.25, 0, .65)):                 # a player is 1.8 blocks tall
        d.rectangle([x + (.5 - w) / 2 * block, floor - hi * block, x + (.5 + w) / 2 * block, floor - lo * block], fill=(104, 110, 118))
    x += 170
    for name, w, h in others:
        d.rectangle([x, floor - h * block, x + w * block, floor], fill=(72, 78, 88)); d.text((x + w * block / 2, floor + 28), name, font=scenes.font(24), fill="white", anchor="mm")
        x += round(w * block) + 110
    for form, scale, name in forms:
        im, wide = shot(*form, 90, 0, 900), round(length(form[1]) * scale * block)
        im = im.resize((wide, round(im.height * wide / im.width)), Image.LANCZOS)
        bg.alpha_composite(im, (x, floor - im.height))
        d.text((x + max(wide, 300) / 2, floor + 28), f"{name}: {im.height / block:.1f} blocks tall, {wide / block:.1f} long", font=scenes.font(24), fill="white", anchor="mm")
        x += max(wide, 300) + 90
    d.text((60 + .25 * block, floor + 28), "Player", font=scenes.font(24), fill="white", anchor="mm")
    return bg.convert("RGB")


def draft(number, name, forms, others=()):
    """Write the files and pictures. forms is [(model, scale, label)]. Pictures are numbered from number on."""
    made = []
    for i, (m, scale, label) in enumerate(forms):
        geo, tex, glow, report = m.build(OUT)
        made.append(((m, geo, tex, glow), scale, label))
        picture(made[-1][0]).save(scenes.DRAFT / f"{number + i}-{name}-{label.lower()}.png")
        print(f"{m.name}: {len(m.groups)} bones, {len(m.cubes)} boxes and sheets, {m.used:.0%} of a {m.sheet} sheet. Blockbench: {report['summary']}" + (f". Moves: {report['moves']['summary']}" + (f", worst foot miss {m.missed:.2f}" if hasattr(m, "missed") else "") if m.clips else ""))
        for gate in report.get("moves", {}).get("gates", []):
            for v in gate["violations"][:4]: print("   ", v["message"])
    sizes(made, others).save(scenes.DRAFT / f"{number + len(forms)}-{name}-sizes.png")


def close(name, file, yaw=28, pitch=-4, box=(0, 0, 1, .5)):
    """A close-up under the storm. box is the part of the whole view to keep, as fractions."""
    parts = json.loads((OUT / f"{name}.geo.json").read_text(encoding="utf-8")), *(Image.open(OUT / f"{name}{end}.png") for end in ("", "_glowmask"))
    page = scenes.fog(scenes.sky(1500, 1000, bolts=(), rain=.5, face=None), strength=.6)
    big = shot(None, *parts, yaw, pitch, 2600)
    big = big.crop(tuple(round(k * v) for k, v in zip(box, big.size * 2, strict=True))); big.thumbnail((1500, 960), Image.LANCZOS)
    page.alpha_composite(big, ((1500 - big.width) // 2, 1000 - big.height))
    page.convert("RGB").save(scenes.DRAFT / file)
