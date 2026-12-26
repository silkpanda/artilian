"""Draws Chester's 128x128 entity textures (awake + sleep reference) and optional 16x16 Chester Whistle icon.
Run from the project root:

    python tools/art/make_chester_art.py            # generates chester.png and chester_sleep.png (128x128)
    python tools/art/make_chester_art.py --whistle  # also regenerates chester_whistle.png

Layouts match src/main/resources/assets/artilian/geo/entity/chester.geo.json (box UV, 64x64 grid at 2x)
and src/main/resources/assets/artilian/geo/entity/chester_sleep.geo.json (per-face vanilla chest UV at 2x).
"""
import sys
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/artilian/textures")
SCALE = 2

# Rich oak-chest wood palette (6-8 stop shaded oak + interior tones)
EDGE = (42, 27, 12, 255)
WOOD_DEEP = (86, 54, 20, 255)
WOOD_DARK = (114, 74, 28, 255)
WOOD_MID = (142, 95, 36, 255)
WOOD = (166, 114, 44, 255)
WOOD_LIGHT = (188, 135, 58, 255)
WOOD_HI = (204, 152, 72, 255)
WOOD_PEAK = (218, 168, 86, 255)
INSIDE_DEEP = (34, 20, 8, 255)
INSIDE_DARK = (44, 26, 10, 255)
INSIDE = (64, 38, 16, 255)
INSIDE_LIGHT = (82, 50, 22, 255)

# Hammered iron latch
IRON_OUTLINE = (46, 46, 54, 255)
IRON_DARK = (114, 114, 124, 255)
IRON = (182, 182, 190, 255)
IRON_LIGHT = (210, 212, 220, 255)
IRON_HI = (232, 232, 238, 255)

# Sunsteel Gold feet & whistle
GOLD_OUTLINE = (72, 34, 10, 255)
GOLD_DARK = (178, 88, 18, 255)
GOLD = (255, 159, 56, 255)       # #FF9F38 Sunsteel Gold
GOLD_LIGHT = (255, 206, 98, 255)
GOLD_HI = (255, 246, 214, 255)   # #FFF6D6 highlight

THEMES = {
    "oak": {
        "edge": EDGE, "deep": WOOD_DEEP, "dark": WOOD_DARK, "mid": WOOD_MID,
        "base": WOOD, "light": WOOD_LIGHT, "hi": WOOD_HI, "peak": WOOD_PEAK,
        "in_deep": INSIDE_DEEP, "in_dark": INSIDE_DARK, "in_base": INSIDE, "in_light": INSIDE_LIGHT,
        "latch_out": IRON_OUTLINE, "latch_dark": IRON_DARK, "latch": IRON, "latch_light": IRON_LIGHT, "latch_hi": IRON_HI,
        "foot_out": GOLD_OUTLINE, "foot_dark": GOLD_DARK, "foot": GOLD, "foot_light": GOLD_LIGHT, "foot_hi": GOLD_HI,
    },
    "starlight": {
        "edge": (20, 18, 34, 255), "deep": (36, 32, 58, 255), "dark": (48, 44, 78, 255), "mid": (62, 58, 98, 255),
        "base": (78, 72, 118, 255), "light": (98, 92, 144, 255), "hi": (124, 128, 178, 255), "peak": (162, 224, 232, 255),
        "in_deep": (18, 14, 28, 255), "in_dark": (26, 22, 42, 255), "in_base": (38, 32, 60, 255), "in_light": (54, 46, 82, 255),
        "latch_out": (22, 54, 62, 255), "latch_dark": (32, 132, 130, 255), "latch": (56, 217, 192, 255), "latch_light": (125, 249, 255, 255), "latch_hi": (232, 255, 255, 255),
        "foot_out": (24, 48, 62, 255), "foot_dark": (36, 136, 140, 255), "foot": (56, 217, 192, 255), "foot_light": (125, 249, 255, 255), "foot_hi": (236, 255, 255, 255),
    },
    "dragonscale": {
        "edge": (18, 14, 22, 255), "deep": (34, 24, 42, 255), "dark": (48, 36, 58, 255), "mid": (64, 48, 78, 255),
        "base": (82, 62, 96, 255), "light": (106, 84, 122, 255), "hi": (146, 114, 148, 255), "peak": (214, 162, 92, 255),
        "in_deep": (18, 10, 14, 255), "in_dark": (28, 16, 22, 255), "in_base": (44, 24, 30, 255), "in_light": (64, 36, 42, 255),
        "latch_out": (72, 34, 10, 255), "latch_dark": (178, 88, 18, 255), "latch": (255, 159, 56, 255), "latch_light": (255, 206, 98, 255), "latch_hi": (255, 246, 214, 255),
        "foot_out": (14, 46, 30, 255), "foot_dark": (26, 112, 68, 255), "foot": (46, 182, 108, 255), "foot_light": (126, 232, 156, 255), "foot_hi": (255, 224, 128, 255),
    },
}

# Expressive eyes & mouth
WHITE = (255, 255, 255, 255)
EYE_SHADE = (214, 226, 238, 255)
PUPIL = (30, 22, 42, 255)
TEAL_DARK = (32, 158, 154, 255)
TEAL = (56, 217, 192, 255)       # #38D9C0 Starlight Teal iris/sparkle
CYAN_HI = (125, 249, 255, 255)   # #7DF9FF bright catchlight

TONGUE_DEEP = (154, 42, 74, 255)
TONGUE_DARK = (196, 56, 92, 255)
TONGUE = (255, 108, 144, 255)
TONGUE_HI = (255, 168, 192, 255)
TOOTH = (255, 246, 214, 255)
TOOTH_SHADE = (224, 208, 172, 255)
TOOTH_DEEP = (188, 172, 138, 255)


def faces(u, v, w, h, d):
    """Bedrock box-UV face rectangles scaled by SCALE as (x, y, width, height)."""
    return {
        "top": ((u + d) * SCALE, v * SCALE, w * SCALE, d * SCALE),
        "bottom": ((u + d + w) * SCALE, v * SCALE, w * SCALE, d * SCALE),
        "east": (u * SCALE, (v + d) * SCALE, d * SCALE, h * SCALE),
        "front": ((u + d) * SCALE, (v + d) * SCALE, w * SCALE, h * SCALE),
        "west": ((u + d + w) * SCALE, (v + d) * SCALE, d * SCALE, h * SCALE),
        "back": ((u + d + w + d) * SCALE, (v + d) * SCALE, w * SCALE, h * SCALE),
    }


def scale_rect(rect):
    x, y, w, h = rect
    return (x * SCALE, y * SCALE, w * SCALE, h * SCALE)


def put(img, x, y, color):
    if 0 <= x < img.width and 0 <= y < img.height:
        img.putpixel((x, y), color)


def fill(img, rect, color):
    x, y, w, h = rect
    for px in range(x, x + w):
        for py in range(y, y + h):
            put(img, px, py, color)


def outline(img, rect, color, thickness=1):
    x, y, w, h = rect
    for t in range(thickness):
        for px in range(x + t, x + w - t):
            put(img, px, y + t, color)
            put(img, px, y + h - 1 - t, color)
        for py in range(y + t, y + h - t):
            put(img, x + t, py, color)
            put(img, x + w - 1 - t, py, color)


def oak_panel(img, rect, horizontal_seams=True, pal=None):
    """2x high-detail oak chest face: dark frame, recessed beveled panel, plank grain, rivets."""
    p = pal or THEMES["oak"]
    x, y, w, h = rect
    fill(img, rect, p["base"])

    # Interior plank grain & subtle deterministic variation
    for py in range(y + 2, y + h - 2):
        rel_y = py - (y + 2)
        is_seam = horizontal_seams and (rel_y % 5 == 4) and (py < y + h - 3)
        for px in range(x + 2, x + w - 2):
            rel_x = px - (x + 2)
            if is_seam:
                put(img, px, py, p["dark"] if (rel_x + rel_y) % 4 != 0 else p["mid"])
            elif horizontal_seams and (rel_y % 5 == 0) and (rel_x % 6 != 0):
                put(img, px, py, p["light"])
            else:
                n = (rel_x * 7 + rel_y * 13 + (rel_x ^ rel_y) * 5) % 17
                if n in (0, 1):
                    put(img, px, py, p["light"])
                elif n == 2:
                    put(img, px, py, p["hi"])
                elif n in (3, 4, 5):
                    put(img, px, py, p["mid"])
                elif n == 6 and rel_y < 4:
                    put(img, px, py, p["peak"])
                else:
                    put(img, px, py, p["base"])

    # Recessed oak frame bezel inside outer rim
    if w >= 8 and h >= 8:
        outline(img, (x + 2, y + 2, w - 4, h - 4), p["dark"])
        for px in range(x + 3, x + w - 3):
            put(img, px, y + 3, p["light"])
            put(img, px, y + h - 4, p["mid"])
        for py in range(y + 3, y + h - 3):
            put(img, x + 3, py, p["light"])
            put(img, x + w - 4, py, p["mid"])

    # Rich dark timber border (1px outer outline + 1px deep bevel) + subtle corner rivets
    outline(img, rect, p["edge"])
    if w >= 6 and h >= 6:
        outline(img, (x + 1, y + 1, w - 2, h - 2), p["deep"])
        for cx, cy in ((x + 2, y + 2), (x + w - 3, y + 2), (x + 2, y + h - 3), (x + w - 3, y + h - 3)):
            put(img, cx, cy, p["edge"])


def oak_interior(img, rect, pal=None):
    """Shaded hollow interior of the chest lid/base (plank grain + deep rim shadow)."""
    p = pal or THEMES["oak"]
    x, y, w, h = rect
    for py in range(y, y + h):
        for px in range(x, x + w):
            rx, ry = px - x, py - y
            if rx == 0 or ry == 0 or rx == w - 1 or ry == h - 1:
                put(img, px, py, p["edge"])
            elif rx == 1 or ry == 1 or rx == w - 2 or ry == h - 2:
                put(img, px, py, p["in_deep"])
            elif ry % 4 == 0:
                put(img, px, py, p["in_dark"])
            elif (rx * 5 + ry * 9) % 7 == 0:
                put(img, px, py, p["in_light"])
            else:
                put(img, px, py, p["in_base"])


def paint_latch_rect(img, rect, face_name, invert_y=False, pal=None):
    """Paint one face of the 2x4x1 latch (works for box-UV and per-face UV)."""
    p = pal or THEMES["oak"]
    l_out, l_dark, l_mid, l_light, l_hi = p["latch_out"], p["latch_dark"], p["latch"], p["latch_light"], p["latch_hi"]
    x, y, w, h = rect
    if face_name in ("top", "up"):
        fill(img, rect, l_hi)
        outline(img, rect, l_light)
        return
    if face_name in ("bottom", "down"):
        fill(img, rect, l_dark)
        if w >= 2:
            put(img, x, y, l_out)
            put(img, x + w - 1, y, l_out)
        return
    if face_name in ("back", "south"):
        for py in range(y, y + h):
            for px in range(x, x + w):
                put(img, px, py, l_out if py in (y, y + h - 1) else l_dark)
        return
    if face_name in ("east", "west"):
        for dy in range(h):
            py = (y + h - 1 - dy) if invert_y else (y + dy)
            color = l_hi if dy < 2 else (l_mid if dy < h - 2 else l_dark)
            for px in range(x, x + w):
                put(img, px, py, l_out if (dy == h - 1 or px == x + w - 1) else color)
        return

    # Front / north face (4x8 pixels at 2x)
    for dy in range(h):
        py = (y + h - 1 - dy) if invert_y else (y + dy)
        for dx in range(w):
            px = x + dx
            if dy == h - 1:
                put(img, px, py, l_out)
            elif dy == 0:
                put(img, px, py, l_hi)
            elif dy in (1, 2):
                put(img, px, py, l_hi if dx in (1, 2) else l_light)
            elif dy in (3, 4) and dx in (1, 2):
                # Keyhole recess
                put(img, px, py, l_out)
            elif dy >= h - 3:
                put(img, px, py, l_dark)
            else:
                put(img, px, py, l_mid if dx in (0, 3) else l_light)


def paint_shaded_box(img, box_faces, dark, mid, light, hi, outline_col):
    """Paint a 6-face box with 4-stop shading and crisp border so no face is flat."""
    for name, rect in box_faces.items():
        x, y, w, h = rect
        if name == "top":
            fill(img, rect, light)
            outline(img, rect, mid)
            if w >= 4 and h >= 4:
                fill(img, (x + 1, y + 1, w - 2, 1), hi)
        elif name == "bottom":
            fill(img, rect, dark)
            outline(img, rect, outline_col)
            if w >= 4 and h >= 4:
                fill(img, (x + 1, y + 1, w - 2, h - 2), dark)
                put(img, x + w // 2, y + h // 2, mid)
        else:
            for py in range(y, y + h):
                t = (py - y) / max(1, h - 1)
                col = light if t < 0.25 else (mid if t < 0.7 else dark)
                for px in range(x, x + w):
                    if px in (x, x + w - 1) or py == y + h - 1:
                        put(img, px, py, outline_col)
                    elif py == y:
                        put(img, px, py, hi if name == "front" else light)
                    else:
                        put(img, px, py, col)


def paint_hats(img):
    """Paint the 3 cosmetic hats into [64..128, 0..64] (128..256 at 2x)."""
    # 1. Explorer Hat (warm adventurer leather + Sunsteel buckle)
    EXP_OUT = (46, 26, 12, 255)
    EXP_DARK = (96, 56, 26, 255)
    EXP_MID = (138, 86, 42, 255)
    EXP_LIGHT = (176, 118, 62, 255)
    EXP_HI = (206, 148, 86, 255)
    paint_shaded_box(img, faces(64, 0, 12, 1, 12), EXP_DARK, EXP_MID, EXP_LIGHT, EXP_HI, EXP_OUT)
    paint_shaded_box(img, faces(64, 14, 7, 4, 7), EXP_DARK, EXP_MID, EXP_LIGHT, EXP_HI, EXP_OUT)
    band = faces(92, 14, 7, 1, 7)
    paint_shaded_box(img, band, (112, 62, 16, 255), GOLD_DARK, GOLD, GOLD_LIGHT, GOLD_OUTLINE)
    bx, by, bw, bh = band["front"]
    fill(img, (bx + bw // 2 - 2, by, 4, bh), GOLD_HI)
    put(img, bx + bw // 2 - 1, by + bh // 2, GOLD_OUTLINE)

    # 2. Royal Crown (Sunsteel Gold + Starlight Teal gem)
    paint_shaded_box(img, faces(64, 26, 8, 2, 8), GOLD_DARK, GOLD, GOLD_LIGHT, GOLD_HI, GOLD_OUTLINE)
    for u in (96, 102, 108, 114):
        d = 1 if u < 108 else 2
        w = 2 if u < 108 else 1
        paint_shaded_box(img, faces(u, 26, w, 2, d), GOLD_DARK, GOLD, GOLD_LIGHT, GOLD_HI, GOLD_OUTLINE)
    paint_shaded_box(img, faces(120, 26, 2, 2, 1), TEAL_DARK, TEAL, CYAN_HI, WHITE, (18, 56, 62, 255))

    # 3. Wizard Hat (Arcane indigo + Starlight Gold stars)
    WIZ_OUT = (22, 16, 40, 255)
    WIZ_DARK = (46, 34, 86, 255)
    WIZ_MID = (72, 52, 132, 255)
    WIZ_LIGHT = (104, 78, 174, 255)
    WIZ_HI = (144, 116, 214, 255)
    paint_shaded_box(img, faces(64, 37, 12, 1, 12), WIZ_DARK, WIZ_MID, WIZ_LIGHT, WIZ_HI, WIZ_OUT)
    wband = faces(64, 51, 7, 1, 7)
    paint_shaded_box(img, wband, GOLD_DARK, GOLD, GOLD_LIGHT, GOLD_HI, GOLD_OUTLINE)
    cone = faces(92, 51, 7, 4, 7)
    paint_shaded_box(img, cone, WIZ_DARK, WIZ_MID, WIZ_LIGHT, WIZ_HI, WIZ_OUT)
    cx, cy, cw, ch = cone["front"]
    put(img, cx + 3, cy + 2, GOLD_HI)
    put(img, cx + cw - 4, cy + 4, CYAN_HI)
    paint_shaded_box(img, faces(112, 0, 4, 4, 4), WIZ_DARK, WIZ_MID, WIZ_LIGHT, WIZ_HI, WIZ_OUT)


def chester(theme_name="oak", filename="chester.png"):
    pal = THEMES[theme_name]
    img = Image.new("RGBA", (128 * SCALE, 64 * SCALE), (0, 0, 0, 0))

    # Lid (14x5x14 at uv [0, 0])
    lid = faces(0, 0, 14, 5, 14)
    for name in ("top", "east", "front", "west", "back"):
        oak_panel(img, lid[name], horizontal_seams=(name == "top"), pal=pal)
    oak_interior(img, lid["bottom"], pal=pal)

    # Base (14x10x14 at uv [0, 19])
    base = faces(0, 19, 14, 10, 14)
    for name in ("bottom", "east", "front", "west", "back"):
        oak_panel(img, base[name], horizontal_seams=True, pal=pal)
    oak_interior(img, base["top"], pal=pal)

    # Latch (2x4x1 at uv [40, 44], non-overlapping in chester.geo.json)
    latch = faces(40, 44, 2, 4, 1)
    for name, rect in latch.items():
        paint_latch_rect(img, rect, name, invert_y=False, pal=pal)

    # Feet (4x2x6 at uv [0, 44] and [20, 44])
    f_out, f_dark, f_mid, f_light, f_hi = pal["foot_out"], pal["foot_dark"], pal["foot"], pal["foot_light"], pal["foot_hi"]
    for u in (0, 20):
        foot = faces(u, 44, 4, 2, 6)
        for name, rect in foot.items():
            x, y, w, h = rect
            if name == "top":
                fill(img, rect, f_light)
                outline(img, rect, f_dark)
                for py in range(y + 2, y + h - 2, 3):
                    fill(img, (x + 2, py, w - 4, 1), f_mid)
            elif name == "bottom":
                fill(img, rect, f_out)
                for py in range(y + 1, y + h - 1):
                    for px in range(x + 1, x + w - 1):
                        if py % 3 == 0:
                            put(img, px, py, f_dark)
                        elif py in (y + 2, y + 5, y + 8) and 1 <= (px - x) <= w - 2:
                            put(img, px, py, f_mid)
            else:
                fill(img, (x, y, w, 1), f_light)
                fill(img, (x, y + 1, w, 1), f_mid)
                fill(img, (x, y + 2, w, 1), f_dark)
                fill(img, (x, y + 3, w, 1), f_out)
                put(img, x, y, f_dark)
                put(img, x + w - 1, y, f_dark)
        fx, fy, fw, fh = foot["front"]
        for tx in (fx + 1, fx + 3, fx + 4, fx + 6):
            put(img, tx, fy, f_hi)
            put(img, tx, fy + 1, f_light)
        put(img, fx + 2, fy + 2, f_out)
        put(img, fx + 5, fy + 2, f_out)

    # Expressive cartoony eyes (4x4x1 at uv [0, 54] and [12, 54])
    for u, pupil_dx in ((0, 2), (12, 2)):
        eye = faces(u, 54, 4, 4, 1)
        for name, rect in eye.items():
            x, y, w, h = rect
            if name == "front":
                fill(img, rect, WHITE)
            elif name == "back":
                for py in range(y, y + h):
                    for px in range(x, x + w):
                        if px in (x, x + w - 1) or py in (y, y + h - 1):
                            put(img, px, py, pal["edge"])
                        elif (px + py) % 3 == 0:
                            put(img, px, py, pal["dark"])
                        else:
                            put(img, px, py, pal["deep"])
            else:
                for py in range(y, y + h):
                    for px in range(x, x + w):
                        put(img, px, py, pal["dark"] if (px + py) % 2 == 0 else pal["deep"])

        ex, ey, ew, eh = eye["front"]
        for cx, cy in ((ex, ey), (ex + 1, ey), (ex, ey + 1), (ex + ew - 1, ey), (ex + ew - 2, ey), (ex + ew - 1, ey + 1)):
            put(img, cx, cy, pal["deep"])
        for cx, cy in ((ex, ey + eh - 1), (ex + ew - 1, ey + eh - 1)):
            put(img, cx, cy, pal["edge"])
        fill(img, (ex + 1, ey + eh - 1, ew - 2, 1), EYE_SHADE)
        fill(img, (ex + pupil_dx, ey + 2, 4, 5), PUPIL)
        fill(img, (ex + pupil_dx + 1, ey + 5, 3, 2), TEAL_DARK)
        fill(img, (ex + pupil_dx + 1, ey + 6, 2, 1), TEAL)
        put(img, ex + pupil_dx + 2, ey + 6, CYAN_HI)
        fill(img, (ex + pupil_dx, ey + 2, 2, 2), WHITE)
        put(img, ex + pupil_dx + 2, ey + 2, CYAN_HI)
        put(img, ex + pupil_dx + 3, ey + 4, TEAL)

    # Cute pink tongue (5x1x5 at uv [24, 53])
    tongue = faces(24, 53, 5, 1, 5)
    for name, rect in tongue.items():
        x, y, w, h = rect
        if name == "top":
            fill(img, rect, TONGUE)
            outline(img, rect, TONGUE_DARK)
            fill(img, (x + 4, y + 2, 2, 6), TONGUE_HI)
            fill(img, (x + 4, y + 1, 2, 1), TONGUE_DARK)
            put(img, x + 2, y + 3, TONGUE_HI)
            put(img, x + 7, y + 3, TONGUE_HI)
        elif name == "bottom":
            fill(img, rect, TONGUE_DARK)
            outline(img, rect, TONGUE_DEEP)
            fill(img, (x + 3, y + 3, w - 6, h - 6), TONGUE)
            fill(img, (x + 2, y + h - 2, w - 4, 1), pal["in_dark"])
        else:
            fill(img, (x, y, w, 1), TONGUE)
            if h > 1:
                fill(img, (x, y + 1, w, h - 1), TONGUE_DARK)

    # Cute ivory chest teeth (2x2x1 at uv [46, 54])
    tooth = faces(46, 54, 2, 2, 1)
    for name, rect in tooth.items():
        x, y, w, h = rect
        if name in ("front", "top"):
            fill(img, rect, TOOTH)
            if name == "front":
                fill(img, (x, y, w, 1), WHITE)
                fill(img, (x, y + h - 1, w, 1), TOOTH_SHADE)
        else:
            fill(img, rect, TOOTH_SHADE)
            if h > 1:
                fill(img, (x, y + h - 1, w, 1), TOOTH_DEEP)

    paint_hats(img)

    (OUT / "entity").mkdir(parents=True, exist_ok=True)
    img.save(OUT / "entity" / filename)


def chester_sleep():
    """Generate 128x128 sleeping Chester texture matching chester_sleep.geo.json per-face UVs."""
    img = Image.new("RGBA", (64 * SCALE, 64 * SCALE), (0, 0, 0, 0))

    # Lid per-face rects from chester_sleep.geo.json
    lid_outer = [
        ((28, 0, 14, 14), True),   # up
        ((0, 14, 14, 5), False),   # east
        ((14, 14, 14, 5), False),  # south
        ((28, 14, 14, 5), False),  # west
        ((42, 14, 14, 5), False),  # north
    ]
    for rect, seams in lid_outer:
        oak_panel(img, scale_rect(rect), horizontal_seams=seams)
    oak_interior(img, scale_rect((14, 0, 14, 14)))  # lid down

    # Body per-face rects from chester_sleep.geo.json
    body_outer = [
        ((14, 19, 14, 14), True),  # down
        ((0, 33, 14, 10), True),   # east
        ((14, 33, 14, 10), True),  # south
        ((28, 33, 14, 10), True),  # west
        ((42, 33, 14, 10), True),  # north
    ]
    for rect, seams in body_outer:
        oak_panel(img, scale_rect(rect), horizontal_seams=seams)
    oak_interior(img, scale_rect((28, 19, 14, 14)))  # body up

    # Latch per-face rects from chester_sleep.geo.json (negative uv_size height -> invert_y=True)
    latch_faces = [
        ("up", (3, 0, 2, 1), False),
        ("down", (1, 0, 2, 1), False),
        ("east", (0, 1, 1, 4), True),
        ("south", (1, 1, 2, 4), True),
        ("west", (3, 1, 1, 4), True),
        ("north", (4, 1, 2, 4), True),
    ]
    for face_name, rect, inv in latch_faces:
        paint_latch_rect(img, scale_rect(rect), face_name, invert_y=inv)

    (OUT / "entity").mkdir(parents=True, exist_ok=True)
    img.save(OUT / "entity" / "chester_sleep.png")


def whistle():
    """Crisp 16x16 Sunsteel Gold & Starlight Teal Adventurer's Whistle."""
    palette = {
        ".": None,
        "O": GOLD_OUTLINE,
        "D": GOLD_DARK,
        "G": GOLD,
        "L": GOLD_LIGHT,
        "H": GOLD_HI,
        "P": PUPIL,
        "T": TEAL,
        "C": CYAN_HI,
    }
    rows = [
        "................",
        "..C.............",
        ".CTC......OO....",
        "..T......OLLOO..",
        "........OLHHGDO.",
        "...C....OGPGGDO.",
        "..CTC..OLGDDDO..",
        "...T...OLGGDO...",
        "......OLGGDO....",
        "...OOOLGGDO.....",
        "..OLLOOGDO......",
        ".OL..LGDO.......",
        ".OG..GDO........",
        ".ODDDDD.........",
        "..OOOO..........",
        "................",
    ]
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16
        for x, ch in enumerate(row):
            color = palette[ch]
            if color is not None:
                put(img, x, y, color)
    (OUT / "item").mkdir(parents=True, exist_ok=True)
    img.save(OUT / "item" / "chester_whistle.png")


def write_icon(filename, palette, rows):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, f"{filename} row {y} len={len(row)}"
        for x, ch in enumerate(row):
            color = palette[ch]
            if color is not None:
                put(img, x, y, color)
    (OUT / "item").mkdir(parents=True, exist_ok=True)
    img.save(OUT / "item" / filename)


def upgrade_and_cosmetic_icons():
    # 1. Chester Pouch Upgrade (leather satchel + Sunsteel clasp + Starlight gem)
    write_icon("chester_pouch_upgrade.png", {
        ".": None, "O": (46, 26, 12, 255), "D": (104, 58, 24, 255), "M": (148, 88, 38, 255),
        "L": (188, 124, 62, 255), "G": GOLD, "H": GOLD_HI, "T": TEAL, "C": CYAN_HI,
    }, [
        "................",
        ".....OOOOOO.....",
        "....OMMMMMMO....",
        "....O.OOOO.O....",
        "...OOMMMMMMOO...",
        "..OMMLLLLLLMMO..",
        "..OMGGGGGGGGMO..",
        "..OMGGTCCTGGMO..",
        "..OMGGGCCGGGMO..",
        "..OMMDDDDDDMMO..",
        "..OMMMMMMMMMMO..",
        "..OMMDDDDDDMMO..",
        "..OMMMMMMMMMMO..",
        "...ODDDDDDDDO...",
        "....OOOOOOOO....",
        "................",
    ])

    # 2. Chester Magnet Charm (Sunsteel & Starlight horseshoe magnet)
    write_icon("chester_magnet_charm.png", {
        ".": None, "O": (34, 28, 44, 255), "R": (214, 54, 72, 255), "r": (152, 32, 48, 255),
        "B": (58, 134, 224, 255), "b": (36, 84, 162, 255), "G": GOLD, "H": GOLD_HI, "C": CYAN_HI,
    }, [
        "................",
        "....OO....OO....",
        "...ORRO..OBBO...",
        "...ORrO..OBbO...",
        "...OGGO..OGGO...",
        "...OGHO..OGHO...",
        "...OGGO..OGGO...",
        "...OGGO..OGGO...",
        "...OGGO..OGGO...",
        "...OGGHOOGGHO...",
        "....OGGGGGGO....",
        "....OOGGGGOO....",
        "..C...OOOO...C..",
        ".C............C.",
        "................",
        "................",
    ])

    # 3. Chester Explorer Hat
    write_icon("chester_explorer_hat.png", {
        ".": None, "O": (46, 26, 12, 255), "D": (96, 56, 26, 255), "M": (138, 86, 42, 255),
        "L": (176, 118, 62, 255), "G": GOLD, "H": GOLD_HI,
    }, [
        "................",
        "................",
        "................",
        ".....OOOOOO.....",
        "....OMLLLLMO....",
        "....OMMMMMMO....",
        "....OMMMMMMO....",
        "....OGGHHGGO....",
        "..OOODDDDDDOOO..",
        ".OLLLLMMMMMMMDO.",
        ".ODDDDDDDDDDDDO.",
        "..OOOOOOOOOOOO..",
        "................",
        "................",
        "................",
        "................",
    ])

    # 4. Chester Royal Crown
    write_icon("chester_crown.png", {
        ".": None, "O": GOLD_OUTLINE, "D": GOLD_DARK, "G": GOLD, "L": GOLD_LIGHT,
        "H": GOLD_HI, "T": TEAL, "C": CYAN_HI,
    }, [
        "................",
        "................",
        "..O....OO....O..",
        ".OHO..OHHO..OHO.",
        ".OGO..OGGO..OGO.",
        ".OGLOOGGGOOLGGO.",
        ".OGGGGGGGGGGGGO.",
        ".OGGGTCCTGGGGGO.",
        ".OGGGGTCGGGGGOO.",
        ".ODDDDDDDDDDDDO.",
        "..OOOOOOOOOOOO..",
        "................",
        "................",
        "................",
        "................",
        "................",
    ])

    # 5. Chester Wizard Hat
    write_icon("chester_wizard_hat.png", {
        ".": None, "O": (22, 16, 40, 255), "D": (46, 34, 86, 255), "M": (72, 52, 132, 255),
        "L": (104, 78, 174, 255), "G": GOLD, "H": GOLD_HI, "C": CYAN_HI,
    }, [
        "................",
        ".........OOO....",
        "........OLLO....",
        ".......OMMMO....",
        "......OMLMOO....",
        ".....OMMHMO.....",
        ".....OMMMMO.....",
        "....OMCMMMMO....",
        "....OGGHHGGO....",
        "..OOODDDDDDOOO..",
        ".OLLLLMMMMMMMDO.",
        ".ODDDDDDDDDDDDO.",
        "..OOOOOOOOOOOO..",
        "................",
        "................",
        "................",
    ])

    # 6. Chester Starlight Paint Bucket
    write_icon("chester_starlight_paint.png", {
        ".": None, "O": (20, 18, 34, 255), "S": (62, 58, 98, 255), "L": (98, 92, 144, 255),
        "T": TEAL, "C": CYAN_HI, "I": IRON, "D": IRON_DARK,
    }, [
        "................",
        ".....OOOOOO.....",
        "....O......O....",
        "...O.OOOOOO.O...",
        "...OOTCCCCCTO...",
        "...OOTTTTCCCO...",
        "...OSSSSSSSSO...",
        "...OSLLLLLLSO...",
        "...OSSSTTSSSO...",
        "...OSSSSSSSSO...",
        "...OIIIIIIIIO...",
        "...ODDDDDDDDO...",
        "....OOOOOOOO....",
        "................",
        "................",
        "................",
    ])

    # 7. Chester Dragonscale Paint Bucket
    write_icon("chester_dragonscale_paint.png", {
        ".": None, "O": (18, 14, 22, 255), "P": (82, 62, 96, 255), "L": (122, 92, 138, 255),
        "E": (46, 182, 108, 255), "e": (126, 232, 156, 255), "G": GOLD, "H": GOLD_HI,
    }, [
        "................",
        ".....OOOOOO.....",
        "....O......O....",
        "...O.OOOOOO.O...",
        "...OOGGHHGGEO...",
        "...OOGGGGGEEO...",
        "...OPPPPPPPPO...",
        "...OPLLLLLLPO...",
        "...OPPPGGPPPO...",
        "...OPPPPPPPPO...",
        "...OEEEEEEEEO...",
        "...OeeeeeeeeO...",
        "....OOOOOOOO....",
        "................",
        "................",
        "................",
    ])


if __name__ == "__main__":
    chester("oak", "chester.png")
    chester("starlight", "chester_starlight.png")
    chester("dragonscale", "chester_dragonscale.png")
    chester_sleep()
    upgrade_and_cosmetic_icons()
    if "--whistle" in sys.argv:
        whistle()
        print("wrote chester themes (256x128), chester_sleep.png (128x128), upgrade icons, and chester_whistle.png")
    else:
        print("wrote chester themes (256x128), chester_sleep.png (128x128), and upgrade icons")
