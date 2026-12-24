"""Shared code for drafting Dark Sky creatures: build a model from cubes, paint it, and photograph it.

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
from art_lib import assert_uv_layout_clean, box_faces, box_rect  # noqa: E402
from preview_geo import _cube_quads, render_angle  # noqa: E402

OUT = scenes.DRAFT / "creatures"
SHEET = 256
HIDE = [(17, 17, 20), (26, 26, 30), (36, 36, 41), (48, 48, 53), (62, 61, 66), (79, 77, 80), (98, 95, 95)]
MANE = [(7, 7, 8), (12, 12, 14), (19, 18, 20), (28, 26, 28), (40, 37, 38), (56, 51, 50)]
MUZZLE = [(58, 55, 54), (76, 72, 69), (96, 91, 86), (118, 112, 104), (140, 133, 122), (162, 154, 141)]
MOUTH = [(10, 6, 7), (18, 11, 12), (27, 20, 20), (38, 30, 28), (51, 41, 38), (66, 55, 50)]
SHELL = [(11, 12, 15), (17, 19, 24), (25, 28, 34), (35, 39, 47), (48, 53, 63), (66, 72, 83), (92, 99, 111)]
EYES = [(64, 4, 6), (112, 8, 10), (164, 14, 14), (214, 26, 22), (246, 58, 42), (255, 140, 112)]          # red, by the kid's request
RAMPS = {"hide": HIDE, "ribs": HIDE, "mane": MANE, "muzzle": MUZZLE, "mouth": MOUTH, "bone": art.BONE, "nose": MANE, "eye": EYES, "cub eye": EYES,
         "shell": SHELL, "band": [(48, 45, 42), (66, 62, 56), (86, 80, 72), (108, 101, 89), (132, 123, 107), (156, 146, 126)], "spider eye": art.BOLT[1:6]}


class Model:
    """Bones and cubes. Every cube gets its own space on the sheet. x is the creature's left, y is up, -z is forward."""

    def __init__(self, name): self.name, self.bones, self.look = name, {}, []

    def bone(self, name, parent, pivot, rot=(0, 0, 0)):
        self.bones[name] = {"name": name, "pivot": list(pivot), "cubes": []} | ({"parent": parent} if parent else {}) | ({"rotation": list(rot)} if any(rot) else {})

    def cube(self, bone, mat, origin, size, rot=None, pivot=None):
        c = {"origin": list(origin), "size": list(size)}
        if rot: c |= {"rotation": list(rot), "pivot": list(pivot or [o + s / 2 for o, s in zip(origin, size, strict=True)])}
        self.bones[bone]["cubes"].append(c)
        self.look.append((c, mat))

    def both(self, bone, mat, origin, size, rot=None, pivot=None):
        """The same cube on the left and the right."""
        self.cube(bone, mat, origin, size, rot, pivot)
        flip = (-origin[0] - size[0], *origin[1:])
        self.cube(bone, mat, flip, size, rot and (rot[0], -rot[1], -rot[2]), pivot and (-pivot[0], *pivot[1:]))

    def spike(self, bone, base, tall, lean, out=0, steps=((3, 4, -1, .38), (2, 3, .38, .7), (1, 1, .7, 1))):
        """A tapering bone spike in steps, leaning back, and outward by out degrees."""
        x, y, z = base
        for w, d, lo, hi in steps:
            bottom, height = round(tall * lo) if lo > 0 else -1, 0
            height = max(1, round(tall * hi) - bottom)
            self.cube(bone, "bone", (x - w / 2, y + bottom, z - d / 2), (w, height, d), (-lean, 0, out), base)

    def pack(self):
        """Give each cube its place on the sheet, tallest first."""
        x = y = shelf = 0
        for c, _ in sorted(self.look, key=lambda i: -(i[0]["size"][1] + i[0]["size"][2])):
            _, _, w, h = box_rect(0, 0, *c["size"])
            if x + w > SHEET: x, y, shelf = 0, y + shelf, 0
            c["uv"] = [x, y]
            x, shelf = x + w, max(shelf, h)
        geo = {"format_version": "1.12.0", "minecraft:geometry": [{"description": {
            "identifier": f"geometry.{self.name}", "texture_width": SHEET, "texture_height": SHEET,
            "visible_bounds_width": 6, "visible_bounds_height": 4, "visible_bounds_offset": [0, 1.25, 0]}, "bones": list(self.bones.values())}]}
        assert_uv_layout_clean(geo, (SHEET, SHEET), allow_mirror_overlap=False)
        return geo

    def paint(self):
        tex, glow = np.zeros((SHEET, SHEET, 4), np.uint8), np.zeros((SHEET, SHEET, 4), np.uint8)
        fur, strands = art.noise(64, 5, 1, (2, 1)), art.noise(64, 6, 1, (4, 0))
        for n, (c, mat) in enumerate(self.look):
            for side, (x, y, w, h) in box_faces(*c["uv"], *c["size"]).items():
                yy, xx = np.mgrid[:h, :w]
                grain = (strands if mat == "mane" else fur)[(yy + n * 7) % 64, (xx + n * 11) % 64]
                down = yy / max(1, h - 1)
                v = .56 - .34 * down + (grain - .5) * .5 + {"top": .16, "bottom": -.2}.get(side, 0)
                if mat == "bone": v = .74 - .42 * down + (grain - .5) * .35
                if mat == "mane": v = .16 + .5 * down + (grain - .5) * .55 if side != "bottom" else v              # lighter at the tips
                if mat == "ribs" and side in ("east", "west"): v = v - .26 * (xx % 3 == 1) * (down > .15) * (down < .85)
                face = art.ramp(np.clip(v, 0, .99), RAMPS[mat])
                if mat == "eye":
                    face = art.ramp(np.clip(.45 + .5 * (1 - down) + 0 * xx, 0, .99), EYES)
                    if side == "front":
                        cx = w // 2
                        slit = (xx == cx) if w % 2 else (xx == cx - (c["origin"][0] > 0))
                        face[slit] = (6, 5, 5, 255)
                        face[0, 0 if c["origin"][0] < 0 else w - 1] = (255, 255, 244, 255)                         # the wet shine
                        lit = face.copy(); lit[slit] = 0
                        glow[y:y + h, x:x + w] = lit
                if mat == "cub eye" and side == "front":                             # big round pupils: it likes you
                    left = c["origin"][0] < 0
                    pupil = (yy == 1) & (xx == 1) if w == 3 else (yy >= 1) & (yy <= 2) & (xx >= 1 + left) & (xx <= 2 + left)
                    face = art.ramp(np.clip(.95 - .4 * down, 0, .99), EYES)
                    face[pupil] = (6, 5, 5, 255)
                    face[0, 0 if left else w - 1] = (255, 255, 244, 255)
                    lit = face.copy(); lit[pupil] = 0
                    glow[y:y + h, x:x + w] = lit
                if mat == "shell" and h > 2 and side in ("front", "back", "east", "west"): face[0] = (*SHELL[5], 255); face[-1] = (*SHELL[0], 255)      # a hard edge
                if mat == "spider eye":
                    left = c["origin"][0] < 0
                    face = art.ramp(np.clip(.9 - .62 * down, 0, .99), art.BOLT[1:6])
                    if side == "front":
                        if w >= 4: pupil = (yy >= 1) & (yy <= h - 2) & (xx >= 1) & (xx <= w - 2)
                        else: pupil = (yy == h // 2) & (xx == (w - 1) // 2 + (left and w == 2))
                        face[pupil] = (5, 6, 9, 255)
                        face[0, 0 if left else w - 1] = (255, 255, 255, 255)
                        lit = face.copy(); lit[pupil] = 0
                        glow[y:y + h, x:x + w] = lit
                tex[y:y + h, x:x + w] = face
        return Image.fromarray(tex), Image.fromarray(glow)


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
    z = [p[2] for q in _cube_quads(geo, (SHEET, SHEET)) for p in q[0]]
    return (max(z) - min(z)) / 16


def sizes(forms):
    """Every form from the side next to a player, all to the same scale. forms is [(form, scale, name)]."""
    block = 205
    bg = scenes.fog(scenes.sky(1500, 620, bolts=(), rain=.3, face=None), strength=.6)
    d, x, floor = ImageDraw.Draw(bg), 60, 560
    d.line([(0, floor), (1500, floor)], fill=(120, 122, 124), width=3)
    for w, lo, hi in ((.5, 1.35, 1.8), (.25, .65, 1.35), (.25, 0, .65)):                 # a player is 1.8 blocks tall
        d.rectangle([x + (.5 - w) / 2 * block, floor - hi * block, x + (.5 + w) / 2 * block, floor - lo * block], fill=(104, 110, 118))
    x += 170
    for form, scale, name in forms:
        im, wide = shot(*form, 90, 0, 900), round(length(form[1]) * scale * block)
        im = im.resize((wide, round(im.height * wide / im.width)), Image.LANCZOS)
        bg.alpha_composite(im, (x, floor - im.height))
        d.text((x + max(wide, 300) / 2, floor + 28), f"{name}: {im.height / block:.1f} blocks tall, {wide / block:.1f} long", font=scenes.font(24), fill="white", anchor="mm")
        x += max(wide, 300) + 90
    d.text((60 + .25 * block, floor + 28), "Player", font=scenes.font(24), fill="white", anchor="mm")
    return bg.convert("RGB")


def draft(number, name, forms):
    """Write the files and pictures. forms is [(model, scale, label)]. Pictures are numbered from number on."""
    OUT.mkdir(parents=True, exist_ok=True)
    made = []
    for i, (m, scale, label) in enumerate(forms):
        geo = m.pack()
        tex, glow = m.paint()
        (OUT / f"{m.name}.geo.json").write_text(json.dumps(geo, indent=1) + "\n", encoding="utf-8", newline="\n")
        tex.save(OUT / f"{m.name}.png"); glow.save(OUT / f"{m.name}_glowmask.png")
        made.append(((m, geo, tex, glow), scale, label))
        picture(made[-1][0]).save(scenes.DRAFT / f"{number + i}-{name}-{label.lower()}.png")
        print(f"{m.name}: {len(m.bones)} bones, {len(m.look)} cubes")
    sizes(made).save(scenes.DRAFT / f"{number + len(forms)}-{name}-sizes.png")
