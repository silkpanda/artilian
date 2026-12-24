"""Draft of the three-eyed night lion for the Dark Sky (Phase 11 Stage 3), from a kid's description. There is no drawing.

    python tools/art/make_night_lion.py       # model, texture, glow layer and picture, into qa/reference/dark-sky/draft

Nothing here writes into the mod. The spec is qa/reference/dark-sky/night-lion.md.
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
RAMPS = {"hide": HIDE, "ribs": HIDE, "mane": MANE, "muzzle": MUZZLE, "mouth": MOUTH, "bone": art.BONE, "nose": MANE, "eye": art.LAMP}


class Model:
    """Bones and cubes. Every cube gets its own space on the sheet. x is the creature's left, y is up, -z is forward."""

    def __init__(self): self.bones, self.look = {}, []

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

    def spike(self, bone, base, tall, lean, out=0):
        """A tapering bone spike in three steps, leaning back, and outward by out degrees."""
        x, y, z = base
        for w, d, lo, hi in ((3, 4, -1, .38), (2, 3, .38, .7), (1, 1, .7, 1)):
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
            "identifier": "geometry.night_lion", "texture_width": SHEET, "texture_height": SHEET,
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
                    face = art.ramp(np.clip(.45 + .5 * (1 - down) + 0 * xx, 0, .99), art.LAMP)
                    if side == "front":
                        cx = w // 2
                        slit = (xx == cx) if w % 2 else (xx == cx - (c["origin"][0] > 0))
                        face[slit] = (6, 5, 5, 255)
                        face[0, 0 if c["origin"][0] < 0 else w - 1] = (255, 255, 244, 255)                         # the wet shine
                        lit = face.copy(); lit[slit] = 0
                        glow[y:y + h, x:x + w] = lit
                tex[y:y + h, x:x + w] = face
        return Image.fromarray(tex), Image.fromarray(glow)


def night_lion():
    m = Model()
    m.bone("root", None, (0, 0, 0))
    m.bone("body", "root", (0, 22, 2))
    m.cube("body", "hide", (-7, 15, -13), (14, 14, 13))                              # deep chest, narrow waist, strong hips
    m.cube("body", "ribs", (-5, 18, 0), (10, 9, 10))
    m.cube("body", "hide", (-6, 16, 9), (12, 12, 10))
    m.both("body", "hide", (4, 21, -12), (4, 10, 8), (0, 0, 8))                      # shoulder blades stand above the back, like a stalking cat
    m.bone("spikes", "body", (0, 28, 0))
    for z, y, tall in ((-10, 28, 13), (-3, 27, 18), (4, 26, 17), (11, 27, 13), (17, 27, 9)): m.spike("spikes", (0, y, z), tall, 22)
    for z, y, tall in ((-6, 27, 10), (1, 25, 10), (8, 25, 9), (14, 26, 7)):
        for way in (-1, 1): m.spike("spikes", (5 * way, y, z), tall, 22, 52 * way)

    m.bone("neck", "body", (0, 24, -11), (6, 0, 0))
    m.cube("neck", "hide", (-5, 18, -20), (10, 12, 9))
    m.bone("mane", "neck", (0, 24, -15))
    m.cube("mane", "mane", (-8, 15, -19), (16, 19, 4))
    m.cube("mane", "mane", (-9, 14, -15), (18, 18, 5))
    for ring, (z, reach, lean, turn) in enumerate(((-20, 7, 12, 0), (-17, 9, 32, 15), (-13, 8, 50, 0))):   # three ragged rings of tufts
        for i in range(12):
            tall = 6 + (i * 5 + ring * 3) % 4 + (2 if 4 <= i <= 8 else 0)
            m.cube("mane", "mane", (-2.5, 24 + reach - 2, z), (5, tall, 2), (-lean, 0, i * 30 + turn), (0, 24, z))

    m.bone("head", "neck", (0, 25, -20), (4, 0, 0))
    m.cube("head", "hide", (-6, 20, -28), (12, 12, 8))
    m.cube("head", "muzzle", (-4, 20, -33), (8, 5, 5))
    m.cube("head", "hide", (-2, 23, -33), (4, 3, 6), (18, 0, 0), (0, 25, -28))       # nose bridge
    m.cube("head", "nose", (-2, 23, -34), (4, 2, 1))
    m.both("head", "muzzle", (4, 19, -29), (3, 6, 6), (0, 0, 10))                    # cheekbones
    m.both("head", "eye", (1.5, 25.2, -28.6), (4, 3, 1))
    m.both("head", "hide", (1, 28, -29.5), (6, 2, 3), (0, 0, -20), (1, 28, -28))     # heavy, angry brows
    m.cube("head", "eye", (-1.5, 29.5, -28.8), (3, 5, 1))                            # the third eye, standing upright
    m.both("head", "bone", (1.5, 29, -29.2), (1, 6, 2), (0, 0, -8))
    m.both("head", "bone", (2.4, 15.5, -32.6), (1, 5, 1))                            # saber teeth
    m.both("head", "bone", (1, 18.5, -32.8), (1, 2, 1))
    m.both("head", "hide", (4.5, 30, -25), (5, 5, 2), (0, 0, -18))
    m.both("head", "mouth", (5.5, 31, -25.3), (3, 3, 1), (0, 0, -18), (7, 32.5, -24))
    m.bone("jaw", "head", (0, 20, -26), (24, 0, 0))
    m.cube("jaw", "muzzle", (-3, 17, -32), (6, 2, 8))
    m.cube("jaw", "mouth", (-2, 18.6, -31), (4, 1, 7))
    m.both("jaw", "bone", (1.7, 19, -31.6), (1, 2, 1))
    m.cube("jaw", "mane", (-2, 13, -31), (4, 4, 3), (-10, 0, 0))                     # beard

    for side, s in (("left", 1), ("right", -1)):
        def part(bone, mat, x, y, z, w, h, d, s=s): m.cube(bone, mat, (x if s > 0 else -x - w, y, z), (w, h, d))
        m.bone(f"{side}_front_leg", "body", (6 * s, 22, -8), (-6 * s, 0, 0))
        part(f"{side}_front_leg", "hide", 3.5, 11, -11, 5, 13, 7)
        m.bone(f"{side}_front_shin", f"{side}_front_leg", (6 * s, 12, -8), (0, 0, 0))
        part(f"{side}_front_shin", "hide", 4, 2, -10, 4, 10, 5)
        m.bone(f"{side}_back_leg", "body", (6 * s, 22, 14), (7 * s, 0, 0))
        part(f"{side}_back_leg", "hide", 3, 12, 9, 5, 13, 10)
        m.bone(f"{side}_back_shin", f"{side}_back_leg", (6 * s, 13, 17), (0, 0, 0))
        part(f"{side}_back_shin", "hide", 3.5, 2, 14, 4, 12, 5)
        for bone, z in ((f"{side}_front_shin", -13), (f"{side}_back_shin", 11)):
            part(bone, "hide", 3, 0, z, 6, 3, 8)
            for i in range(3): part(bone, "bone", 3.5 + i * 2, 0, z - 2, 1, 2, 3)

    parent, z = "body", 18                                                          # thick tail, thinner at every joint, ending in a bone point
    for i, (size, length, bend) in enumerate(((10, 9, -34), (9, 10, 4), (7, 10, 22), (5, 9, 22), (3, 8, 12)), 1):
        m.bone(f"tail_{i}", parent, (0, 24, z), (bend, 0, 0))
        m.cube(f"tail_{i}", "hide" if i < 5 else "bone", (-size / 2, 24 - size / 2, z - 1), (size, size, length + 1))
        if i in (2, 3, 4): m.spike(f"tail_{i}", (0, 24 + size / 2 - 1, z + length / 2), 7 - i, 40)
        parent, z = f"tail_{i}", z + length
    m.cube("tail_5", "bone", (-.5, 23.5, z - 1), (1, 1, 6))
    return m


def cut_out(panel):
    """Clear the preview tool's flat background."""
    a = np.array(panel)
    a[(a[..., :3] == (32, 27, 44)).all(-1), 3] = 0
    return Image.fromarray(a)


def picture(geo, tex, glow):
    """One big view under the storm, and front, side and back views below it."""
    quads = _cube_quads(geo, tex.size)
    bg = scenes.fog(scenes.sky(1500, 1000, bolts=((.14, 1, 1.3),), rain=.5, face=None), strength=.7)
    view = lambda yaw, pitch, size: (lambda p: p.crop(p.getbbox()))(cut_out(render_angle(quads, tex, glow, yaw, pitch, size)))
    big = view(38, -14, 1000)
    bg.alpha_composite(big, ((1500 - big.width) // 2, 640 - big.height if big.height < 620 else 10))
    strip = Image.new("RGBA", (1500, 340), (46, 49, 56, 255))
    for i, (name, yaw, pitch) in enumerate((("Front", 0, -6), ("Side", 90, -6), ("Back", 145, -22))):
        im = view(yaw, pitch, 620); im.thumbnail((480, 290), Image.LANCZOS)
        strip.alpha_composite(im, (i * 500 + (500 - im.width) // 2, 325 - im.height))
        ImageDraw.Draw(strip).text((i * 500 + 14, 10), name, font=scenes.font(24), fill="white")
    bg.alpha_composite(strip, (0, 660))
    return bg.convert("RGB")


def main() -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    m = night_lion()
    geo = m.pack()
    tex, glow = m.paint()
    (OUT / "night_lion.geo.json").write_text(json.dumps(geo, indent=1) + "\n", encoding="utf-8", newline="\n")
    tex.save(OUT / "night_lion.png"); glow.save(OUT / "night_lion_glowmask.png")
    picture(geo, tex, glow).save(scenes.DRAFT / "8-night-lion.png")
    print(f"{len(m.bones)} bones, {len(m.look)} cubes, in {OUT}")


if __name__ == "__main__":
    main()
