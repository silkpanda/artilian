"""Generates Blended Jaeger x Titanfall x Heroic Mecha GeckoLib model, textures,
glowmask, animations, and block/item textures for Phase 10 Stage 1:

  - artilian_mech (9.0-block-tall / 144u, 512x512 + glowmask):
    * Inverted-triangle Jaeger chest + compact nested conning-tower head
    * Exposed gunmetal joint drums, hydraulic pistons & negative space
    * Asymmetric Titanfall shoulders: heavy shield-pauldron (L) vs Pet Co-Pilot
      tactical cradle + radar mast (R)
    * Athletic brawler arms (bent elbows, articulated 4-part claws) & wide-stanced
      bent-knee legs with splayed 3-claw stabilizer feet
    * Rich mechanical pixel-art: panel lines, hazard stripes, radiator vents,
      circular glowing chest turbine, HUD cockpit visor & swept thruster wings

Run from the project root:
    python tools/art/make_mech_art.py
"""
from __future__ import annotations

import json
import math
from pathlib import Path
from PIL import Image

from art_lib import (
    assert_uv_layout_clean,
    box_faces,
    fill_rect,
    paint_faceted_crystal,
    paint_forged_metal,
    put_px,
)

ASSETS = Path("src/main/resources/assets/artilian")

# Dark structural anchor (Arcane Slate forged metal, 7-stop ramp)
SLATE_RAMP = [
    (20, 18, 30, 255),
    (30, 27, 43, 255),
    (42, 38, 60, 255),
    (56, 52, 79, 255),
    (74, 68, 101, 255),
    (94, 88, 125, 255),
    (118, 112, 152, 255),
]

# Dark gunmetal for exposed inner frame, joint drums & hydraulic pistons
GUNMETAL_RAMP = [
    (14, 15, 22, 255),
    (22, 24, 33, 255),
    (33, 36, 48, 255),
    (47, 51, 66, 255),
    (63, 68, 86, 255),
    (82, 88, 108, 255),
]

# Sunsteel Gold armor plating & trim (7-stop ramp)
GOLD_RAMP = [
    (116, 58, 10, 255),
    (152, 82, 16, 255),
    (190, 110, 26, 255),
    (226, 142, 40, 255),
    (255, 168, 64, 255),
    (255, 198, 108, 255),
    (255, 228, 168, 255),
]

# Starlight Teal emissive conduits, visor, turbine & optic
TEAL_RAMP = [
    (12, 82, 78, 255),
    (22, 124, 116, 255),
    (36, 170, 156, 255),
    (56, 217, 192, 255),
    (112, 242, 222, 255),
    (186, 255, 244, 255),
]

TEAL_GLOW = (56, 217, 192, 255)
TEAL_BRIGHT = (176, 255, 242, 255)
GOLD_GLOW = (255, 175, 72, 255)
GOLD_EDGE = (255, 216, 134, 255)
HAZARD_DARK = (20, 20, 26, 255)
HAZARD_GOLD = (242, 172, 38, 255)

# Dragonfire Ember ramp (6-stop) for Dragonfire/Frost Blaster upper barrel
EMBER_RAMP = [
    (78, 18, 12, 255),
    (122, 30, 16, 255),
    (170, 52, 20, 255),
    (216, 86, 28, 255),
    (248, 132, 44, 255),
    (255, 196, 102, 255),
]
EMBER_GLOW = (255, 138, 48, 255)

# Frost Ice ramp (6-stop) for Dragonfire/Frost Blaster lower barrel
FROST_RAMP = [
    (18, 56, 98, 255),
    (32, 92, 146, 255),
    (54, 136, 196, 255),
    (96, 186, 236, 255),
    (154, 224, 252, 255),
    (220, 248, 255, 255),
]
FROST_GLOW = (140, 226, 255, 255)

# Six bespoke Mech Livery palettes (each with 6-7 stop ramps for strict shading lint)
LIVERY_PALETTES: dict[str, dict] = {
    "artilian_mech": {
        "slate": SLATE_RAMP,
        "gunmetal": GUNMETAL_RAMP,
        "gold": GOLD_RAMP,
        "teal": TEAL_RAMP,
        "teal_glow": TEAL_GLOW,
        "teal_bright": TEAL_BRIGHT,
        "gold_edge": GOLD_EDGE,
        "hazard_dark": HAZARD_DARK,
        "hazard_gold": HAZARD_GOLD,
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
    "artilian_mech_starlight_teal": {
        # Deep Astral Navy + Dark Steel + Starlight Silver-Teal trim + Bright Cyan-Star glow
        "slate": [
            (12, 22, 42, 255),
            (18, 34, 62, 255),
            (26, 50, 86, 255),
            (38, 68, 112, 255),
            (54, 92, 142, 255),
            (74, 120, 174, 255),
            (102, 152, 206, 255),
        ],
        "gunmetal": [
            (12, 18, 28, 255),
            (20, 28, 42, 255),
            (32, 44, 62, 255),
            (48, 62, 84, 255),
            (68, 86, 112, 255),
            (92, 114, 142, 255),
        ],
        "gold": [
            (32, 92, 108, 255),
            (52, 126, 144, 255),
            (78, 162, 180, 255),
            (114, 194, 210, 255),
            (156, 222, 232, 255),
            (198, 240, 246, 255),
            (226, 250, 255, 255),
        ],
        "teal": [
            (10, 56, 112, 255),
            (24, 98, 172, 255),
            (44, 144, 224, 255),
            (71, 184, 255, 255),
            (142, 218, 255, 255),
            (214, 248, 255, 255),
        ],
        "teal_glow": (71, 184, 255, 255),
        "teal_bright": (214, 248, 255, 255),
        "gold_edge": (198, 244, 252, 255),
        "hazard_dark": (14, 24, 40, 255),
        "hazard_gold": (94, 204, 232, 255),
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
    "artilian_mech_arcane_slate": {
        # Midnight Violet-Slate + Shadow Charcoal + Amethyst Bronze trim + Arcane Violet glow
        "slate": [
            (22, 16, 36, 255),
            (34, 25, 52, 255),
            (48, 36, 72, 255),
            (66, 50, 96, 255),
            (88, 68, 122, 255),
            (114, 90, 150, 255),
            (142, 116, 178, 255),
        ],
        "gunmetal": [
            (14, 12, 18, 255),
            (24, 20, 30, 255),
            (36, 31, 44, 255),
            (52, 46, 62, 255),
            (72, 64, 84, 255),
            (94, 86, 108, 255),
        ],
        "gold": [
            (72, 42, 86, 255),
            (102, 62, 118, 255),
            (134, 84, 150, 255),
            (168, 112, 182, 255),
            (198, 144, 208, 255),
            (224, 180, 230, 255),
            (244, 214, 248, 255),
        ],
        "teal": [
            (58, 20, 120, 255),
            (88, 38, 174, 255),
            (124, 62, 224, 255),
            (156, 92, 255, 255),
            (196, 150, 255, 255),
            (229, 204, 255, 255),
        ],
        "teal_glow": (156, 92, 255, 255),
        "teal_bright": (229, 204, 255, 255),
        "gold_edge": (232, 188, 242, 255),
        "hazard_dark": (18, 14, 26, 255),
        "hazard_gold": (182, 122, 232, 255),
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
    "artilian_mech_eye_realm": {
        # Deep Ocular Plum + Void Obsidian + Twilight Magenta trim (#D946EF) + Pupil Glow Cyan (#7DF9FF)
        "slate": [
            (28, 12, 34, 255),
            (44, 18, 52, 255),
            (62, 26, 74, 255),
            (84, 38, 98, 255),
            (110, 52, 126, 255),
            (138, 70, 156, 255),
            (168, 94, 188, 255),
        ],
        "gunmetal": [
            (12, 10, 18, 255),
            (20, 16, 30, 255),
            (32, 26, 46, 255),
            (46, 38, 64, 255),
            (64, 54, 86, 255),
            (86, 74, 110, 255),
        ],
        "gold": [
            (98, 16, 118, 255),
            (136, 26, 158, 255),
            (176, 42, 198, 255),
            (217, 70, 239, 255),
            (234, 114, 248, 255),
            (246, 166, 254, 255),
            (255, 214, 255, 255),
        ],
        "teal": [
            (16, 86, 108, 255),
            (32, 138, 166, 255),
            (62, 196, 222, 255),
            (125, 249, 255, 255),
            (178, 252, 255, 255),
            (224, 255, 255, 255),
        ],
        "teal_glow": (125, 249, 255, 255),
        "teal_bright": (224, 255, 255, 255),
        "gold_edge": (250, 182, 255, 255),
        "hazard_dark": (20, 10, 26, 255),
        "hazard_gold": (217, 70, 239, 255),
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
    "artilian_mech_dragon_jungle": {
        # Deep Canopy Jade + Primal Basalt + Ember Amber trim (#F97316) + Canopy Emerald glow (#22C55E)
        "slate": [
            (10, 28, 20, 255),
            (16, 44, 30, 255),
            (24, 62, 42, 255),
            (36, 84, 56, 255),
            (50, 108, 72, 255),
            (68, 134, 90, 255),
            (92, 164, 112, 255),
        ],
        "gunmetal": [
            (16, 15, 14, 255),
            (26, 25, 23, 255),
            (40, 38, 34, 255),
            (56, 54, 48, 255),
            (74, 72, 64, 255),
            (96, 92, 82, 255),
        ],
        "gold": [
            (116, 40, 8, 255),
            (158, 58, 12, 255),
            (204, 84, 16, 255),
            (249, 115, 22, 255),
            (255, 152, 60, 255),
            (255, 190, 112, 255),
            (255, 224, 168, 255),
        ],
        "teal": [
            (12, 72, 34, 255),
            (18, 114, 54, 255),
            (26, 158, 74, 255),
            (34, 197, 94, 255),
            (98, 232, 142, 255),
            (155, 255, 184, 255),
        ],
        "teal_glow": (34, 197, 94, 255),
        "teal_bright": (155, 255, 184, 255),
        "gold_edge": (255, 202, 128, 255),
        "hazard_dark": (18, 22, 16, 255),
        "hazard_gold": (249, 115, 22, 255),
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
    "artilian_mech_twin_star_royal": {
        # Celestial Indigo + Forged Star-Iron + Radiant Twin-Gold trim + Dual Solar-Gold glow
        "slate": [
            (16, 18, 44, 255),
            (26, 30, 68, 255),
            (38, 44, 94, 255),
            (54, 62, 124, 255),
            (74, 84, 154, 255),
            (98, 110, 186, 255),
            (128, 140, 218, 255),
        ],
        "gunmetal": [
            (16, 18, 26, 255),
            (26, 30, 42, 255),
            (40, 46, 62, 255),
            (58, 66, 86, 255),
            (80, 90, 114, 255),
            (108, 118, 146, 255),
        ],
        "gold": [
            (132, 86, 12, 255),
            (174, 120, 20, 255),
            (214, 158, 32, 255),
            (244, 192, 54, 255),
            (255, 218, 92, 255),
            (255, 238, 148, 255),
            (255, 250, 208, 255),
        ],
        "teal": [
            (142, 100, 12, 255),
            (194, 144, 26, 255),
            (236, 188, 52, 255),
            (255, 224, 102, 255),
            (255, 240, 164, 255),
            (255, 249, 214, 255),
        ],
        "teal_glow": (255, 224, 102, 255),
        "teal_bright": (255, 249, 214, 255),
        "gold_edge": (255, 244, 180, 255),
        "hazard_dark": (18, 20, 42, 255),
        "hazard_gold": (255, 224, 102, 255),
        "ember": EMBER_RAMP,
        "ember_glow": EMBER_GLOW,
        "frost": FROST_RAMP,
        "frost_glow": FROST_GLOW,
    },
}


class UvPacker:
    """Shelf packer guaranteeing non-overlapping box-UV rects inside 512x1024."""

    def __init__(self, width: int = 512, height: int = 1024) -> None:
        self.width = width
        self.height = height
        self.x = 0
        self.y = 0
        self.row_h = 0

    def alloc(self, w: int, h: int, d: int) -> tuple[int, int]:
        rw, rh = 2 * (w + d), h + d
        if self.x + rw > self.width:
            self.x = 0
            self.y += self.row_h + 1
            self.row_h = 0
        if self.y + rh > self.height:
            raise ValueError(f"UV sheet {self.width}x{self.height} overflow at cube {(w, h, d)}")
        u, v = self.x, self.y
        self.x += rw + 1
        self.row_h = max(self.row_h, rh)
        return u, v


def add_cube(
    cubes_list: list[dict],
    paint_ops: list[tuple],
    packer: UvPacker,
    origin: list[float],
    size: list[int],
    material: str,
    *,
    rotation: list[float] | None = None,
    pivot: list[float] | None = None,
    glow: bool = False,
    detail: str = "",
    seed: int = 0,
) -> None:
    w, h, d = size
    u, v = packer.alloc(w, h, d)
    cube: dict = {"origin": origin, "size": [w, h, d], "uv": [u, v]}
    if rotation is not None:
        cube["rotation"] = rotation
        cube["pivot"] = pivot if pivot is not None else [
            origin[0] + w / 2.0,
            origin[1] + h / 2.0,
            origin[2] + d / 2.0,
        ]
    cubes_list.append(cube)
    paint_ops.append(("cube", u, v, w, h, d, material, glow, detail, seed))


def add_cutout_plane(
    cubes_list: list[dict],
    paint_ops: list[tuple],
    packer: UvPacker,
    origin: list[float],
    size: list[int],
    shape: str,
    *,
    rotation: list[float] | None = None,
    pivot: list[float] | None = None,
    mirror_x: bool = False,
) -> None:
    w, h, d = size
    u, v = packer.alloc(w, h, d)
    cube: dict = {"origin": origin, "size": [w, h, d], "uv": [u, v]}
    if rotation is not None:
        cube["rotation"] = rotation
        cube["pivot"] = pivot if pivot is not None else [
            origin[0] + w / 2.0,
            origin[1] + h / 2.0,
            origin[2] + d / 2.0,
        ]
    cubes_list.append(cube)
    paint_ops.append(("cutout", u, v, w, h, d, shape, mirror_x, "", 0))


def _paint_cutout_shape(
    tex: Image.Image,
    glow_img: Image.Image,
    u: int,
    v: int,
    w: int,
    h: int,
    d: int,
    shape: str,
    mirror_x: bool,
    pal: dict,
) -> None:
    slate = pal["slate"]
    gunmetal = pal["gunmetal"]
    gold = pal["gold"]
    teal_glow = pal["teal_glow"]
    teal_bright = pal["teal_bright"]
    gold_edge = pal["gold_edge"]

    f = box_faces(u, v, w, h, d)
    faces_to_paint = ["front", "back"] if d == 0 else ["east", "west"]
    for fname in faces_to_paint:
        rx, ry, rw, rh = f[fname]
        if rw <= 0 or rh <= 0:
            continue
        flip_this = mirror_x ^ (fname in ("back", "west"))
        for ly in range(rh):
            ty = ly / max(1, rh - 1)
            for lx in range(rw):
                tx_raw = lx / max(1, rw - 1)
                tx = (1.0 - tx_raw) if flip_this else tx_raw
                color = None
                is_glow = False

                if shape == "v_crest":
                    dx = abs(tx - 0.5) * 2.0
                    curve_y = 0.72 - 0.62 * (dx ** 1.35)
                    thickness = 0.24 * (1.0 - 0.45 * dx)
                    if abs((1.0 - ty) - (1.0 - curve_y)) <= thickness:
                        if dx < 0.16 and ty > 0.52:
                            color = teal_bright
                            is_glow = True
                        elif (1.0 - ty) > (1.0 - curve_y):
                            color = gold[5]
                        else:
                            color = gold[2]

                elif shape == "ear_fin":
                    min_x = 0.15 + 0.45 * (1.0 - ty)
                    max_x = 0.92 - 0.15 * ((1.0 - ty) ** 2)
                    if min_x <= tx <= max_x and ty >= 0.08:
                        if abs(tx - (min_x + 0.12)) < 0.12:
                            color = teal_glow
                            is_glow = True
                        elif tx > max_x - 0.16:
                            color = gold[5]
                        else:
                            color = slate[3]

                elif shape == "shield_binder":
                    # Swept curved shoulder wing-binder on left pauldron
                    arc = 0.88 * math.sin(tx * math.pi * 0.85)
                    if (1.0 - ty) <= arc and tx >= 0.06:
                        if abs((1.0 - ty) - arc * 0.62) < 0.13:
                            color = teal_glow
                            is_glow = True
                        elif (1.0 - ty) > arc - 0.16:
                            color = gold_edge
                        else:
                            color = slate[3]

                elif shape == "radar_mast":
                    # Titanfall-style comms mast & angled sensor array on right shoulder
                    if 0.36 <= tx <= 0.54 and ty >= 0.05:
                        color = gunmetal[4] if tx < 0.45 else gold[4]
                    if 0.15 <= ty <= 0.34 and 0.15 <= tx <= 0.88:
                        color = slate[4] if (lx + ly) % 2 == 0 else gold[3]
                    if ty < 0.14 and 0.30 <= tx <= 0.60:
                        color = teal_bright
                        is_glow = True

                elif shape == "thruster_wing":
                    # Swept aerodynamic Jaeger wing with scalloped trailing edge + energy vein
                    leading = 0.08 + 0.58 * (1.0 - ty)
                    scallop = 0.07 * math.sin(ty * math.pi * 3.0)
                    trailing = 0.96 - 0.16 * (ty ** 1.3) + scallop
                    if leading <= tx <= trailing:
                        if abs(tx - (leading + 0.16)) < 0.09:
                            color = teal_bright
                            is_glow = True
                        elif tx < leading + 0.09:
                            color = gold[5]
                        elif tx > trailing - 0.09:
                            color = slate[5]
                        else:
                            color = slate[2]

                elif shape == "jet_fin":
                    # Swept stabilizer: tall at the trailing edge, energy line along the sweep
                    top = 0.95 - 0.90 * tx
                    if ty >= top and ty <= 0.95 - 0.30 * (1.0 - tx):
                        if abs(ty - (top + 0.20)) < 0.06:
                            color = teal_bright
                            is_glow = True
                        elif ty < top + 0.12:
                            color = gold[5]
                        else:
                            color = slate[3 if (lx + ly) % 4 else 4]

                elif shape == "dive_fin":
                    # Fish-tail flipper: scalloped trailing edge with webbing ribs
                    reach = 0.30 + 0.62 * abs(2.0 * ty - 1.0) ** 0.8 + 0.05 * math.sin(ty * math.pi * 7.0)
                    if tx <= reach:
                        if tx > reach - 0.10:
                            color = gold_edge
                        elif int(ty * 9.0 + tx * 3.0) % 3 == 0:
                            color = teal_glow
                            is_glow = True
                        else:
                            color = slate[4 if lx % 3 else 2]

                if color is not None:
                    put_px(tex, rx + lx, ry + ly, color)
                    if is_glow:
                        put_px(glow_img, rx + lx, ry + ly, color)


def _apply_mechanical_detail(
    tex: Image.Image,
    glow_img: Image.Image,
    u: int,
    v: int,
    w: int,
    h: int,
    d: int,
    material: str,
    detail: str,
    pal: dict,
) -> None:
    """Add rich panel seams, hazard stripes, radiator vents, conduits, and circular turbines."""
    slate = pal["slate"]
    gunmetal = pal["gunmetal"]
    gold = pal["gold"]
    teal = pal["teal"]
    teal_glow = pal["teal_glow"]
    teal_bright = pal["teal_bright"]
    hazard_dark = pal["hazard_dark"]
    hazard_gold = pal["hazard_gold"]

    f = box_faces(u, v, w, h, d)

    # Panelized seam lines + subtle emissive conduit on large armor surfaces
    if material in ("slate", "gold") and detail == "panel":
        for fname in ("front", "east", "west", "back"):
            rx, ry, rw, rh = f[fname]
            if rw >= 8 and rh >= 10:
                for lx in range(1, rw - 1):
                    put_px(tex, rx + lx, ry + 3, slate[0])
                    put_px(tex, rx + lx, ry + rh - 4, slate[0])
                for ly in range(3, rh - 3):
                    put_px(tex, rx + rw // 2, ry + ly, slate[0])
            if fname == "front" and rw >= 6 and rh >= 12:
                cx = rx + rw // 2
                for ly in range(4, rh - 4):
                    if ly % 3 != 0:
                        put_px(tex, cx, ry + ly, teal_glow)
                        put_px(glow_img, cx, ry + ly, teal_glow)

    if detail == "hazard":
        for fname in ("front", "east", "west"):
            rx, ry, rw, rh = f[fname]
            if rw >= 4 and rh >= 3:
                stripe_y0 = ry + max(0, rh - 3)
                for ly in range(stripe_y0, ry + rh):
                    for lx in range(rw):
                        c = hazard_gold if ((lx + ly) // 2) % 2 == 0 else hazard_dark
                        put_px(tex, rx + lx, ly, c)

    elif detail == "tread":
        # Track links: bright lug, body, dark gap, running around the pod
        for fname in ("front", "back", "top", "bottom", "east", "west"):
            rx, ry, rw, rh = f[fname]
            for ly in range(rh):
                for lx in range(rw):
                    step = lx if fname in ("east", "west") else ly
                    if fname in ("east", "west") and 2 <= ly < rh - 2:
                        continue
                    if step % 4 == 0:
                        put_px(tex, rx + lx, ry + ly, gunmetal[0])
                    elif step % 4 == 1:
                        put_px(tex, rx + lx, ry + ly, gunmetal[5])

    elif detail == "vents":
        rx, ry, rw, rh = f["front"]
        for ly in range(1, rh - 1):
            for lx in range(1, rw - 1):
                if ly % 2 == 0:
                    put_px(tex, rx + lx, ry + ly, gunmetal[0])
                else:
                    put_px(tex, rx + lx, ry + ly, teal_glow if (lx % 3 == 1) else slate[4])
                    if lx % 3 == 1:
                        put_px(glow_img, rx + lx, ry + ly, teal_glow)

    elif detail == "visor":
        rx, ry, rw, rh = f["front"]
        for ly in range(rh):
            for lx in range(rw):
                if ly == 0 or ly == rh - 1 or lx == 0 or lx == rw - 1:
                    put_px(tex, rx + lx, ry + ly, gunmetal[1])
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))
                elif 2 <= lx + ly <= 4 or (rw - 5 <= lx - ly + rh <= rw - 3):
                    put_px(tex, rx + lx, ry + ly, teal_bright)
                    put_px(glow_img, rx + lx, ry + ly, teal_bright)
                elif ly % 4 == 2:
                    put_px(tex, rx + lx, ry + ly, teal[4])
                    put_px(glow_img, rx + lx, ry + ly, teal[4])

    elif detail == "turbine":
        rx, ry, rw, rh = f["front"]
        cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
        max_r = min(rw, rh) * 0.48
        for ly in range(rh):
            for lx in range(rw):
                dx, dy = lx - cx, ly - cy
                dist = math.hypot(dx, dy)
                angle = math.atan2(dy, dx)
                if dist > max_r:
                    put_px(tex, rx + lx, ry + ly, gold[3])
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))
                elif dist > max_r * 0.72:
                    put_px(tex, rx + lx, ry + ly, gunmetal[1])
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))
                elif dist < max_r * 0.28 or math.sin(angle * 4.0) > 0.1:
                    put_px(tex, rx + lx, ry + ly, teal_bright)
                    put_px(glow_img, rx + lx, ry + ly, teal_bright)
                else:
                    put_px(tex, rx + lx, ry + ly, teal[1])
                    put_px(glow_img, rx + lx, ry + ly, teal[2])

    elif detail == "perch_pad":
        rx, ry, rw, rh = f["top"]
        cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
        max_r = min(rw, rh) * 0.46
        for ly in range(rh):
            for lx in range(rw):
                dist = math.hypot(lx - cx, ly - cy)
                if abs(dist - max_r * 0.85) < 1.2 or dist < max_r * 0.28:
                    put_px(tex, rx + lx, ry + ly, teal_bright)
                    put_px(glow_img, rx + lx, ry + ly, teal_bright)
                else:
                    put_px(tex, rx + lx, ry + ly, slate[2])
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))


def paint_mech_textures(paint_ops: list[tuple], palette: dict) -> tuple[Image.Image, Image.Image]:
    tex = Image.new("RGBA", (512, 1024), (0, 0, 0, 0))
    glow_img = Image.new("RGBA", (512, 1024), (0, 0, 0, 0))

    slate = palette["slate"]
    gunmetal = palette["gunmetal"]
    gold = palette["gold"]
    teal = palette["teal"]
    teal_bright = palette["teal_bright"]
    gold_edge = palette["gold_edge"]
    ember = palette["ember"]
    ember_glow = palette["ember_glow"]
    frost = palette["frost"]
    frost_glow = palette["frost_glow"]

    for op in paint_ops:
        if op[0] == "cutout":
            _, u, v, w, h, d, shape, mirror_x, _, _ = op
            _paint_cutout_shape(tex, glow_img, u, v, w, h, d, shape, mirror_x, palette)
            continue

        _, u, v, w, h, d, material, is_glow, detail, seed = op
        if material == "slate":
            paint_forged_metal(tex, u, v, w, h, d, slate, rivet_color=gold[4], trim_color=gold[3], seed=seed)
        elif material == "gunmetal":
            paint_forged_metal(tex, u, v, w, h, d, gunmetal, rivet_color=slate[-1], seed=seed)
        elif material == "gold":
            paint_forged_metal(tex, u, v, w, h, d, gold, rivet_color=gold[-1], trim_color=slate[1], seed=seed)
        elif material == "teal":
            paint_faceted_crystal(tex, u, v, w, h, d, teal, vein_color=teal_bright, seed=seed)
            if is_glow:
                paint_faceted_crystal(glow_img, u, v, w, h, d, teal[2:], vein_color=teal_bright, seed=seed)
        elif material == "ember":
            paint_forged_metal(tex, u, v, w, h, d, ember, rivet_color=gold[-1], trim_color=ember_glow, seed=seed)
            if is_glow:
                paint_faceted_crystal(glow_img, u, v, w, h, d, ember[2:], vein_color=gold_edge, seed=seed)
        elif material == "frost":
            paint_forged_metal(tex, u, v, w, h, d, frost, rivet_color=frost[-1], trim_color=frost_glow, seed=seed)
            if is_glow:
                paint_faceted_crystal(glow_img, u, v, w, h, d, frost[2:], vein_color=frost[-1], seed=seed)

        if detail:
            _apply_mechanical_detail(tex, glow_img, u, v, w, h, d, material, detail, palette)

    return tex, glow_img


# Armor added over the standard leg for each LEGS module, written for the left side (+X is outboard).
# "leg" cubes ride the shin bone, "foot" cubes ride the ankle: (origin, size, material, options).
LEG_MODULES: dict[str, dict[str, list[tuple]]] = {
    # Pile-driver boots: the silhouette is two enormous feet with a ram beside each shin.
    "stomp_striders": {
        "leg": [
            ([4, 9, -12], [22, 9, 24], "slate", {"detail": "hazard"}),
            ([24, 10, -4], [7, 27, 8], "gunmetal", {"rotation": [0, 0, -5]}),
            ([23, 35, -5], [9, 5, 10], "gold", {"rotation": [0, 0, -5]}),
            ([30, 17, -2], [2, 13, 4], "teal", {"glow": True, "rotation": [0, 0, -5]}),
            ([11, 12, 13], [8, 23, 6], "gunmetal", {"rotation": [-9, 0, 0]}),
            ([10, 33, 14], [10, 4, 8], "gold", {"rotation": [-9, 0, 0]}),
        ],
        "foot": [
            ([2, 0, -14], [27, 4, 31], "gunmetal", {}),
            ([4, 3, -20], [23, 8, 9], "gold", {"rotation": [14, 0, 0], "detail": "hazard"}),
            ([5, 4, -11], [21, 5, 20], "slate", {"detail": "panel"}),
            ([26, 1, -8], [5, 6, 18], "gold", {"rotation": [0, 0, -16]}),
            ([8, 5, -22], [15, 2, 3], "teal", {"glow": True, "rotation": [14, 0, 0]}),
        ],
    },
    # Turbine calves: rockets strapped outboard and behind, nozzles pointing down and back.
    "hover_jets": {
        "leg": [
            ([24, 10, -5], [10, 24, 11], "slate", {"rotation": [18, 0, -7], "detail": "panel"}),
            ([23, 33, -8], [12, 5, 13], "gunmetal", {"rotation": [18, 0, -7], "detail": "vents"}),
            ([23, 8, -2], [12, 4, 13], "gold", {"rotation": [18, 0, -7]}),
            ([25, 3, 1], [8, 6, 9], "teal", {"glow": True, "rotation": [18, 0, -7]}),
            ([9, 11, 13], [12, 22, 11], "slate", {"rotation": [20, 0, 0], "detail": "panel"}),
            ([8, 8, 17], [14, 4, 13], "gold", {"rotation": [20, 0, 0]}),
            ([10, 3, 20], [10, 6, 9], "teal", {"glow": True, "rotation": [20, 0, 0]}),
            ([33, 14, 2], [0, 24, 20], "jet_fin", {"cutout": True, "mirror_x": True, "rotation": [10, 22, -10]}),
        ],
        "foot": [
            ([9, 1, 11], [12, 6, 6], "gunmetal", {"rotation": [-12, 0, 0]}),
            ([11, 1, 15], [8, 3, 4], "teal", {"glow": True}),
        ],
    },
    # Tank tracks with flippers: a tread pod each side of the foot, a dive fin behind the shin.
    "aqua_treads": {
        "leg": [
            ([22, 13, -7], [6, 14, 14], "slate", {"detail": "panel"}),
            ([27, 15, -5], [3, 10, 10], "teal", {"glow": True}),
            ([15, 8, 12], [0, 30, 24], "dive_fin", {"cutout": True, "mirror_x": True}),
            ([12, 12, 9], [6, 16, 5], "gold", {"rotation": [-10, 0, 0]}),
        ],
        "foot": [
            ([21, 0, -13], [9, 11, 27], "gunmetal", {"detail": "tread"}),
            ([21, 3, -20], [9, 8, 10], "gunmetal", {"rotation": [-32, 0, 0], "detail": "tread"}),
            ([21, 3, 11], [9, 8, 10], "gunmetal", {"rotation": [32, 0, 0], "detail": "tread"}),
            ([29, 3, -11], [3, 6, 6], "gold", {"rotation": [45, 0, 0]}),
            ([29, 3, -2], [3, 6, 6], "gold", {"rotation": [45, 0, 0]}),
            ([29, 3, 7], [3, 6, 6], "gold", {"rotation": [45, 0, 0]}),
            ([2, 0, -13], [6, 9, 27], "gunmetal", {"detail": "tread"}),
            ([9, 2, 12], [12, 3, 13], "gold", {"rotation": [8, 0, 0]}),
        ],
    },
}


def build_leg_modules(make_bone, paint_ops: list[tuple], packer: UvPacker) -> None:
    seed = 900
    for module_id, parts in LEG_MODULES.items():
        for side, sign in (("left", 1), ("right", -1)):
            for part, parent, pivot_y in (("leg", "shin", 32), ("foot", "foot", 6)):
                _, cubes = make_bone(f"{side}_{part}_{module_id}", [15 * sign, pivot_y, 0], parent=f"{side}_{parent}")
                for (x, y, z), size, material, options in parts[part]:
                    opts = dict(options)
                    cutout = opts.pop("cutout", False)
                    origin = [x if sign > 0 else -x - size[0], y, z]
                    if "rotation" in opts:
                        rx, ry, rz = opts["rotation"]
                        opts["rotation"] = [rx, ry * sign, rz * sign]
                    seed += 1
                    if cutout:
                        add_cutout_plane(cubes, paint_ops, packer, origin, size, material, **opts)
                    else:
                        add_cube(cubes, paint_ops, packer, origin, size, material, seed=seed, **opts)


def build_mech_geo_and_textures() -> tuple[dict, list[tuple]]:
    packer = UvPacker(512, 1024)
    paint_ops: list[tuple] = []
    bones: list[dict] = []

    def make_bone(
        name: str,
        pivot: list[float],
        parent: str | None = None,
        rotation: list[float] | None = None,
    ) -> tuple[dict, list[dict]]:
        cubes: list[dict] = []
        bone: dict = {"name": name, "pivot": pivot, "cubes": cubes}
        if parent is not None:
            bone["parent"] = parent
        if rotation is not None:
            bone["rotation"] = rotation
        bones.append(bone)
        return bone, cubes

    # Root & Sculpted Pelvis (y=56..72): solid pelvic chassis + hip joint drums + angled codpiece + hip skirts
    make_bone("root", [0, 0, 0])
    _, pelvis_cubes = make_bone("pelvis", [0, 62, 0], parent="root")
    add_cube(pelvis_cubes, paint_ops, packer, [-14, 56, -9], [28, 13, 18], "slate", detail="panel", seed=9)
    add_cube(pelvis_cubes, paint_ops, packer, [-18, 57, -5], [36, 8, 10], "gunmetal", seed=10)
    add_cube(pelvis_cubes, paint_ops, packer, [-6, 53, -13], [12, 16, 6], "gold", rotation=[-14, 0, 0], detail="hazard", seed=11)
    add_cube(pelvis_cubes, paint_ops, packer, [-21, 56, -8], [7, 13, 16], "slate", rotation=[0, 0, 22], detail="panel", seed=12)
    add_cube(pelvis_cubes, paint_ops, packer, [14, 56, -8], [7, 13, 16], "slate", rotation=[0, 0, -22], detail="panel", seed=13)

    # Torso (y=66..124): Anchored waist pistons -> lower-sternum turbine housing -> Jaeger chest -> dorsal pylons
    _, torso_cubes = make_bone("torso", [0, 70, 0], parent="pelvis")
    # Narrow mechanical waist spine + 4 anchored hydraulic pistons (pelvis y=66 -> chest y=83)
    add_cube(torso_cubes, paint_ops, packer, [-10, 67, -8], [20, 16, 16], "gunmetal", seed=20)
    add_cube(torso_cubes, paint_ops, packer, [-15, 66, -7], [4, 17, 4], "gold", rotation=[0, 0, -14], seed=21)
    add_cube(torso_cubes, paint_ops, packer, [11, 66, -7], [4, 17, 4], "gold", rotation=[0, 0, 14], seed=22)
    add_cube(torso_cubes, paint_ops, packer, [-15, 66, 3], [4, 17, 4], "gold", rotation=[0, 0, -14], seed=23)
    add_cube(torso_cubes, paint_ops, packer, [11, 66, 3], [4, 17, 4], "gold", rotation=[0, 0, 14], seed=24)

    # Solid lower-sternum housing behind the circular Arc-Turbine & chest vents
    add_cube(torso_cubes, paint_ops, packer, [-18, 71, -13], [36, 13, 12], "slate", detail="panel", seed=240)

    # Massive inverted-triangle upper chest
    add_cube(torso_cubes, paint_ops, packer, [-22, 82, -13], [44, 34, 26], "slate", detail="panel", seed=25)
    # Forward-jutting angled pec/clavicle armor slabs
    add_cube(torso_cubes, paint_ops, packer, [-25, 90, -18], [14, 24, 7], "gold", rotation=[12, 20, 0], detail="panel", seed=26)
    add_cube(torso_cubes, paint_ops, packer, [11, 90, -18], [14, 24, 7], "gold", rotation=[12, -20, 0], detail="panel", seed=27)
    # Hunched Jaeger collar cowls flaring outward with clean negative space around head
    add_cube(torso_cubes, paint_ops, packer, [-22, 114, -12], [11, 10, 22], "slate", rotation=[0, 0, -16], detail="hazard", seed=28)
    add_cube(torso_cubes, paint_ops, packer, [11, 114, -12], [11, 10, 22], "slate", rotation=[0, 0, 16], detail="hazard", seed=29)
    # Chamfered cockpit brow & chin + recessed glowing panoramic visor + circular Arc-Turbine + chest vents
    add_cube(torso_cubes, paint_ops, packer, [-12, 110, -19], [24, 6, 8], "slate", rotation=[-18, 0, 0], seed=30)
    add_cube(torso_cubes, paint_ops, packer, [-10, 86, -18], [20, 4, 6], "gunmetal", rotation=[16, 0, 0], seed=31)
    add_cube(torso_cubes, paint_ops, packer, [-9, 91, -16], [18, 17, 3], "teal", glow=True, detail="visor", seed=32)
    add_cube(torso_cubes, paint_ops, packer, [-6, 72, -16], [12, 12, 4], "teal", glow=True, detail="turbine", seed=33)
    add_cube(torso_cubes, paint_ops, packer, [-19, 75, -15], [10, 10, 3], "slate", glow=True, detail="vents", seed=34)
    add_cube(torso_cubes, paint_ops, packer, [9, 75, -15], [10, 10, 3], "slate", glow=True, detail="vents", seed=35)

    # Dorsal twin angled cooling stacks + thruster pylons + glowing exhausts + wide swept wings
    add_cube(torso_cubes, paint_ops, packer, [-21, 82, 12], [14, 30, 11], "gunmetal", rotation=[16, -8, 0], detail="vents", seed=36)
    add_cube(torso_cubes, paint_ops, packer, [7, 82, 12], [14, 30, 11], "gunmetal", rotation=[16, 8, 0], detail="vents", seed=37)
    add_cube(torso_cubes, paint_ops, packer, [-22, 92, 17], [6, 16, 6], "gold", rotation=[12, -8, 0], seed=370)
    add_cube(torso_cubes, paint_ops, packer, [16, 92, 17], [6, 16, 6], "gold", rotation=[12, 8, 0], seed=371)
    add_cube(torso_cubes, paint_ops, packer, [-18, 76, 15], [9, 5, 7], "teal", glow=True, rotation=[16, -8, 0], seed=38)
    add_cube(torso_cubes, paint_ops, packer, [9, 76, 15], [9, 5, 7], "teal", glow=True, rotation=[16, 8, 0], seed=39)
    add_cutout_plane(torso_cubes, paint_ops, packer, [-54, 86, 22], [32, 40, 0], "thruster_wing",
                     rotation=[12, 22, -12], pivot=[-22, 98, 22], mirror_x=True)
    add_cutout_plane(torso_cubes, paint_ops, packer, [22, 86, 22], [32, 40, 0], "thruster_wing",
                     rotation=[12, -22, 12], pivot=[22, 98, 22], mirror_x=False)

    # Compact Armored Conning-Tower Head (nested between flared collars, clear v_crest & ear drums, y=116..144)
    _, head_cubes = make_bone("head", [0, 118, 0], parent="torso")
    add_cube(head_cubes, paint_ops, packer, [-5, 114, -5], [10, 6, 10], "gunmetal", seed=40)
    add_cube(head_cubes, paint_ops, packer, [-8, 119, -8], [16, 14, 16], "slate", seed=41)
    add_cube(head_cubes, paint_ops, packer, [-6, 132, -6], [12, 4, 12], "gold", seed=42)
    add_cube(head_cubes, paint_ops, packer, [-9, 129, -10], [18, 4, 6], "gold", rotation=[-14, 0, 0], seed=43)
    add_cube(head_cubes, paint_ops, packer, [-10, 120, -9], [4, 9, 9], "slate", rotation=[0, 18, 0], seed=44)
    add_cube(head_cubes, paint_ops, packer, [6, 120, -9], [4, 9, 9], "slate", rotation=[0, -18, 0], seed=45)
    add_cube(head_cubes, paint_ops, packer, [-6, 124, -9], [12, 4, 2], "teal", glow=True, seed=46)
    add_cube(head_cubes, paint_ops, packer, [-11, 123, -3], [3, 6, 6], "gunmetal", seed=460)
    add_cube(head_cubes, paint_ops, packer, [8, 123, -3], [3, 6, 6], "gunmetal", seed=461)
    add_cutout_plane(head_cubes, paint_ops, packer, [-14, 131, -10.2], [28, 13, 0], "v_crest",
                     rotation=[-12, 0, 0], pivot=[0, 133, -10.2])
    add_cutout_plane(head_cubes, paint_ops, packer, [-11.5, 122, -4], [0, 13, 11], "ear_fin",
                     rotation=[0, 0, -16], pivot=[-10.5, 124, 2], mirror_x=True)
    add_cutout_plane(head_cubes, paint_ops, packer, [11.5, 122, -4], [0, 13, 11], "ear_fin",
                     rotation=[0, 0, 16], pivot=[10.5, 124, 2], mirror_x=False)

    # Right-Shoulder Pet Co-Pilot Tactical Cradle + Cantilevered Strut + Radar Mast
    _, perch_cubes = make_bone("pet_perch", [-32, 122, 0], parent="torso")
    add_cube(perch_cubes, paint_ops, packer, [-38, 115, -6], [19, 6, 12], "gunmetal", seed=465)
    add_cube(perch_cubes, paint_ops, packer, [-40, 120, -7], [14, 3, 14], "gold", detail="hazard", seed=47)
    add_cube(perch_cubes, paint_ops, packer, [-38, 120, -9], [10, 3, 18], "gold", seed=48)
    add_cube(perch_cubes, paint_ops, packer, [-42, 120, -5], [18, 3, 10], "gold", seed=49)
    add_cube(perch_cubes, paint_ops, packer, [-39, 123, -6], [12, 1, 12], "teal", glow=True, detail="perch_pad", seed=50)
    add_cutout_plane(perch_cubes, paint_ops, packer, [-42, 122, 2], [12, 20, 0], "radar_mast",
                     rotation=[-8, 10, -8], pivot=[-36, 122, 2])

    # Left Arm (Heavy Shield Pauldron + Wing Bracket + Elbow Drum/Rod + Bent Forearm + Wrist/Claw)
    _, l_arm = make_bone("left_arm", [24, 110, 0], parent="torso", rotation=[10, 0, -14])
    add_cube(l_arm, paint_ops, packer, [19, 104, -7], [8, 10, 14], "gunmetal", seed=51)
    add_cube(l_arm, paint_ops, packer, [22, 103, -11], [19, 16, 22], "gold", rotation=[0, 0, 20], detail="hazard", seed=52)
    add_cube(l_arm, paint_ops, packer, [25, 116, -9], [13, 6, 18], "slate", rotation=[0, 0, 12], detail="panel", seed=53)
    add_cube(l_arm, paint_ops, packer, [27, 120, -3], [10, 3, 6], "gunmetal", seed=530)
    add_cutout_plane(l_arm, paint_ops, packer, [27, 121, 0], [18, 16, 0], "shield_binder",
                     rotation=[0, 0, 16], pivot=[28, 121, 0], mirror_x=False)
    add_cube(l_arm, paint_ops, packer, [25, 84, -6], [10, 21, 12], "gunmetal", seed=54)
    add_cube(l_arm, paint_ops, packer, [26, 80, -5], [8, 8, 10], "gunmetal", seed=540)
    _, l_forearm = make_bone("left_forearm", [30, 84, 0], parent="left_arm", rotation=[-28, 0, 0])
    add_cube(l_forearm, paint_ops, packer, [28, 76, 4], [4, 12, 4], "gold", rotation=[14, 0, 0], seed=541)
    add_cube(l_forearm, paint_ops, packer, [23, 57, -8], [14, 27, 16], "slate", detail="panel", seed=55)
    add_cube(l_forearm, paint_ops, packer, [35, 59, -7], [5, 24, 14], "gold", rotation=[0, 0, -8], detail="hazard", seed=56)
    add_cube(l_forearm, paint_ops, packer, [38, 63, -2], [2, 14, 4], "teal", glow=True, seed=57)
    add_cube(l_forearm, paint_ops, packer, [25, 54, -5], [10, 4, 10], "gunmetal", seed=570)

    # Left Arm Swappable Modules (child bones under left_forearm; model toggles visibility)
    _, l_fist = make_bone("left_arm_standard_fist", [30, 54, 0], parent="left_forearm")
    add_cube(l_fist, paint_ops, packer, [24, 47, -6], [11, 8, 12], "gunmetal", seed=58)
    add_cube(l_fist, paint_ops, packer, [21, 44, -6], [4, 7, 4], "gold", rotation=[0, 0, 24], seed=59)
    add_cube(l_fist, paint_ops, packer, [26, 41, -5], [8, 7, 10], "slate", rotation=[-22, 0, 0], seed=60)

    _, l_shield = make_bone("left_arm_sunsteel_shield_arm", [34, 68, 0], parent="left_forearm")
    add_cube(l_shield, paint_ops, packer, [36, 52, -13], [4, 34, 26], "slate", detail="panel", seed=581)
    add_cube(l_shield, paint_ops, packer, [39, 50, -11], [4, 38, 22], "gold", detail="hazard", seed=582)
    add_cube(l_shield, paint_ops, packer, [42, 61, -6], [3, 16, 12], "teal", glow=True, detail="turbine", seed=583)

    _, l_plasma = make_bone("left_arm_starlight_plasma_cannon", [30, 54, 0], parent="left_forearm")
    add_cube(l_plasma, paint_ops, packer, [24, 44, -7], [12, 12, 14], "gunmetal", seed=584)
    add_cube(l_plasma, paint_ops, packer, [22, 34, -9], [16, 12, 6], "gold", rotation=[-10, 0, 0], detail="hazard", seed=585)
    add_cube(l_plasma, paint_ops, packer, [25, 22, -5], [10, 22, 10], "slate", detail="panel", seed=586)
    add_cube(l_plasma, paint_ops, packer, [27, 16, -3], [6, 8, 6], "teal", glow=True, seed=587)

    _, l_drill = make_bone("left_arm_prismatic_drill_arm", [30, 54, 0], parent="left_forearm")
    add_cube(l_drill, paint_ops, packer, [24, 46, -6], [12, 8, 12], "gunmetal", seed=588)
    add_cube(l_drill, paint_ops, packer, [23, 38, -7], [14, 8, 14], "gold", detail="hazard", seed=589)
    add_cube(l_drill, paint_ops, packer, [25, 28, -5], [10, 10, 10], "teal", glow=True, rotation=[0, 22, 0], seed=590)
    add_cube(l_drill, paint_ops, packer, [27, 18, -3], [6, 10, 6], "teal", glow=True, rotation=[0, 45, 0], seed=591)

    _, l_grapple = make_bone("left_arm_grapple_magnet_claw", [30, 54, 0], parent="left_forearm")
    add_cube(l_grapple, paint_ops, packer, [24, 45, -6], [12, 9, 12], "gunmetal", seed=592)
    add_cube(l_grapple, paint_ops, packer, [26, 38, -4], [8, 7, 8], "teal", glow=True, seed=593)
    add_cube(l_grapple, paint_ops, packer, [21, 30, -8], [4, 12, 4], "gold", rotation=[-18, 0, 18], seed=594)
    add_cube(l_grapple, paint_ops, packer, [35, 30, -8], [4, 12, 4], "gold", rotation=[-18, 0, -18], seed=595)
    add_cube(l_grapple, paint_ops, packer, [28, 29, 4], [4, 12, 4], "gold", rotation=[20, 0, 0], seed=596)

    _, l_blaster = make_bone("left_arm_dragonfire_frost_blaster", [30, 54, 0], parent="left_forearm")
    add_cube(l_blaster, paint_ops, packer, [23, 44, -8], [14, 10, 16], "gunmetal", seed=597)
    add_cube(l_blaster, paint_ops, packer, [24, 24, -8], [12, 20, 7], "ember", glow=True, detail="vents", seed=598)
    add_cube(l_blaster, paint_ops, packer, [24, 26, 1], [12, 18, 7], "frost", glow=True, detail="vents", seed=599)
    add_cube(l_blaster, paint_ops, packer, [26, 20, -6], [8, 5, 12], "gold", detail="hazard", seed=600)

    # Right Arm (Compact Pauldron clear of Perch + Elbow Drum/Rod + Bent Forearm + Swappable Modules)
    _, r_arm = make_bone("right_arm", [-24, 110, 0], parent="torso", rotation=[10, 0, 14])
    add_cube(r_arm, paint_ops, packer, [-27, 104, -7], [8, 10, 14], "gunmetal", seed=61)
    add_cube(r_arm, paint_ops, packer, [-39, 101, -10], [16, 13, 20], "slate", rotation=[0, 0, -16], detail="hazard", seed=62)
    add_cube(r_arm, paint_ops, packer, [-35, 84, -6], [10, 21, 12], "gunmetal", seed=63)
    add_cube(r_arm, paint_ops, packer, [-34, 80, -5], [8, 8, 10], "gunmetal", seed=630)
    _, r_forearm = make_bone("right_forearm", [-30, 84, 0], parent="right_arm", rotation=[-28, 0, 0])
    add_cube(r_forearm, paint_ops, packer, [-32, 76, 4], [4, 12, 4], "gold", rotation=[14, 0, 0], seed=631)
    add_cube(r_forearm, paint_ops, packer, [-37, 57, -8], [14, 27, 16], "slate", detail="panel", seed=64)
    add_cube(r_forearm, paint_ops, packer, [-40, 59, -7], [5, 24, 14], "gold", rotation=[0, 0, 8], detail="hazard", seed=65)
    add_cube(r_forearm, paint_ops, packer, [-40, 63, -2], [2, 14, 4], "teal", glow=True, seed=66)
    add_cube(r_forearm, paint_ops, packer, [-35, 54, -5], [10, 4, 10], "gunmetal", seed=660)

    # Right Arm Swappable Modules (child bones under right_forearm; model toggles visibility)
    _, r_fist = make_bone("right_arm_standard_fist", [-30, 54, 0], parent="right_forearm")
    add_cube(r_fist, paint_ops, packer, [-35, 47, -6], [11, 8, 12], "gunmetal", seed=67)
    add_cube(r_fist, paint_ops, packer, [-25, 44, -6], [4, 7, 4], "gold", rotation=[0, 0, -24], seed=68)
    add_cube(r_fist, paint_ops, packer, [-34, 41, -5], [8, 7, 10], "slate", rotation=[-22, 0, 0], seed=69)

    _, r_shield = make_bone("right_arm_sunsteel_shield_arm", [-34, 68, 0], parent="right_forearm")
    add_cube(r_shield, paint_ops, packer, [-40, 52, -13], [4, 34, 26], "slate", detail="panel", seed=681)
    add_cube(r_shield, paint_ops, packer, [-43, 50, -11], [4, 38, 22], "gold", detail="hazard", seed=682)
    add_cube(r_shield, paint_ops, packer, [-45, 61, -6], [3, 16, 12], "teal", glow=True, detail="turbine", seed=683)

    _, r_plasma = make_bone("right_arm_starlight_plasma_cannon", [-30, 54, 0], parent="right_forearm")
    add_cube(r_plasma, paint_ops, packer, [-36, 44, -7], [12, 12, 14], "gunmetal", seed=684)
    add_cube(r_plasma, paint_ops, packer, [-38, 34, -9], [16, 12, 6], "gold", rotation=[-10, 0, 0], detail="hazard", seed=685)
    add_cube(r_plasma, paint_ops, packer, [-35, 22, -5], [10, 22, 10], "slate", detail="panel", seed=686)
    add_cube(r_plasma, paint_ops, packer, [-33, 16, -3], [6, 8, 6], "teal", glow=True, seed=687)

    _, r_drill = make_bone("right_arm_prismatic_drill_arm", [-30, 54, 0], parent="right_forearm")
    add_cube(r_drill, paint_ops, packer, [-36, 46, -6], [12, 8, 12], "gunmetal", seed=688)
    add_cube(r_drill, paint_ops, packer, [-37, 38, -7], [14, 8, 14], "gold", detail="hazard", seed=689)
    add_cube(r_drill, paint_ops, packer, [-35, 28, -5], [10, 10, 10], "teal", glow=True, rotation=[0, -22, 0], seed=690)
    add_cube(r_drill, paint_ops, packer, [-33, 18, -3], [6, 10, 6], "teal", glow=True, rotation=[0, -45, 0], seed=691)

    _, r_grapple = make_bone("right_arm_grapple_magnet_claw", [-30, 54, 0], parent="right_forearm")
    add_cube(r_grapple, paint_ops, packer, [-36, 45, -6], [12, 9, 12], "gunmetal", seed=692)
    add_cube(r_grapple, paint_ops, packer, [-34, 38, -4], [8, 7, 8], "teal", glow=True, seed=693)
    add_cube(r_grapple, paint_ops, packer, [-25, 30, -8], [4, 12, 4], "gold", rotation=[-18, 0, -18], seed=694)
    add_cube(r_grapple, paint_ops, packer, [-39, 30, -8], [4, 12, 4], "gold", rotation=[-18, 0, 18], seed=695)
    add_cube(r_grapple, paint_ops, packer, [-32, 29, 4], [4, 12, 4], "gold", rotation=[20, 0, 0], seed=696)

    _, r_blaster = make_bone("right_arm_dragonfire_frost_blaster", [-30, 54, 0], parent="right_forearm")
    add_cube(r_blaster, paint_ops, packer, [-37, 44, -8], [14, 10, 16], "gunmetal", seed=697)
    add_cube(r_blaster, paint_ops, packer, [-36, 24, -8], [12, 20, 7], "ember", glow=True, detail="vents", seed=698)
    add_cube(r_blaster, paint_ops, packer, [-36, 26, 1], [12, 18, 7], "frost", glow=True, detail="vents", seed=699)
    add_cube(r_blaster, paint_ops, packer, [-34, 20, -6], [8, 5, 12], "gold", detail="hazard", seed=700)

    # Left Leg, Knee Drum, Shin, Ankle Pistons & Splayed 3-Claw Foot
    _, l_leg = make_bone("left_leg", [15, 60, 0], parent="pelvis", rotation=[-12, 8, -6])
    add_cube(l_leg, paint_ops, packer, [10, 54, -5], [10, 9, 10], "gunmetal", seed=70)
    add_cube(l_leg, paint_ops, packer, [8, 32, -8], [14, 26, 16], "slate", detail="panel", seed=71)
    add_cube(l_leg, paint_ops, packer, [20, 35, -6], [5, 20, 12], "gold", rotation=[0, 0, -8], detail="hazard", seed=72)
    add_cube(l_leg, paint_ops, packer, [10, 28, -5], [10, 8, 10], "gunmetal", seed=720)
    _, l_shin = make_bone("left_shin", [15, 32, 0], parent="left_leg", rotation=[16, 0, 0])
    add_cube(l_shin, paint_ops, packer, [7, 8, -9], [16, 24, 18], "slate", detail="panel", seed=73)
    add_cube(l_shin, paint_ops, packer, [9, 25, -12], [12, 11, 5], "gold", rotation=[-16, 0, 0], detail="hazard", seed=74)
    add_cube(l_shin, paint_ops, packer, [11, 29, -13], [8, 3, 2], "teal", glow=True, rotation=[-16, 0, 0], seed=75)
    add_cube(l_shin, paint_ops, packer, [11, 10, 8], [8, 17, 6], "gunmetal", rotation=[-12, 0, 0], seed=76)
    add_cube(l_shin, paint_ops, packer, [11, 4, -5], [8, 7, 10], "gunmetal", seed=760)
    add_cube(l_shin, paint_ops, packer, [13, 4, -8], [4, 7, 3], "gold", seed=761)
    _, l_foot = make_bone("left_foot", [15, 6, 0], parent="left_shin", rotation=[-4, -8, 6])
    add_cube(l_foot, paint_ops, packer, [8, 2, -9], [14, 6, 18], "gunmetal", seed=77)
    add_cube(l_foot, paint_ops, packer, [11, 0, -17], [8, 5, 11], "slate", detail="panel", seed=78)
    add_cube(l_foot, paint_ops, packer, [5, 0, -15], [5, 4, 10], "gold", rotation=[0, 20, 0], seed=79)
    add_cube(l_foot, paint_ops, packer, [20, 0, -15], [5, 4, 10], "gold", rotation=[0, -20, 0], seed=80)
    add_cube(l_foot, paint_ops, packer, [11, 0, 6], [8, 5, 8], "gunmetal", seed=81)

    # Right Leg, Knee Drum, Shin, Ankle Pistons & Splayed 3-Claw Foot
    _, r_leg = make_bone("right_leg", [-15, 60, 0], parent="pelvis", rotation=[-12, -8, 6])
    add_cube(r_leg, paint_ops, packer, [-20, 54, -5], [10, 9, 10], "gunmetal", seed=82)
    add_cube(r_leg, paint_ops, packer, [-22, 32, -8], [14, 26, 16], "slate", detail="panel", seed=83)
    add_cube(r_leg, paint_ops, packer, [-25, 35, -6], [5, 20, 12], "gold", rotation=[0, 0, 8], detail="hazard", seed=84)
    add_cube(r_leg, paint_ops, packer, [-20, 28, -5], [10, 8, 10], "gunmetal", seed=840)
    _, r_shin = make_bone("right_shin", [-15, 32, 0], parent="right_leg", rotation=[16, 0, 0])
    add_cube(r_shin, paint_ops, packer, [-23, 8, -9], [16, 24, 18], "slate", detail="panel", seed=85)
    add_cube(r_shin, paint_ops, packer, [-21, 25, -12], [12, 11, 5], "gold", rotation=[-16, 0, 0], detail="hazard", seed=86)
    add_cube(r_shin, paint_ops, packer, [-19, 29, -13], [8, 3, 2], "teal", glow=True, rotation=[-16, 0, 0], seed=87)
    add_cube(r_shin, paint_ops, packer, [-19, 10, 8], [8, 17, 6], "gunmetal", rotation=[-12, 0, 0], seed=88)
    add_cube(r_shin, paint_ops, packer, [-19, 4, -5], [8, 7, 10], "gunmetal", seed=880)
    add_cube(r_shin, paint_ops, packer, [-17, 4, -8], [4, 7, 3], "gold", seed=881)
    _, r_foot = make_bone("right_foot", [-15, 6, 0], parent="right_shin", rotation=[-4, 8, -6])
    add_cube(r_foot, paint_ops, packer, [-22, 2, -9], [14, 6, 18], "gunmetal", seed=89)
    add_cube(r_foot, paint_ops, packer, [-19, 0, -17], [8, 5, 11], "slate", detail="panel", seed=90)
    add_cube(r_foot, paint_ops, packer, [-25, 0, -15], [5, 4, 10], "gold", rotation=[0, 20, 0], seed=91)
    add_cube(r_foot, paint_ops, packer, [-10, 0, -15], [5, 4, 10], "gold", rotation=[0, -20, 0], seed=92)
    add_cube(r_foot, paint_ops, packer, [-19, 0, 6], [8, 5, 8], "gunmetal", seed=93)

    # Swappable Leg Modules. Appended last so every older cube keeps its UVs.
    build_leg_modules(make_bone, paint_ops, packer)

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.artilian_mech",
                    "texture_width": 512,
                    "texture_height": 1024,
                    "visible_bounds_width": 8.5,
                    "visible_bounds_height": 10.5,
                    "visible_bounds_offset": [0, 4.5, 0],
                },
                "bones": bones,
            }
        ],
    }

    assert_uv_layout_clean(geo, (512, 1024))
    return geo, paint_ops


def build_mech_animations() -> dict:
    return {
        "format_version": "1.8.0",
        "animations": {
            "animation.artilian_mech.idle": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "torso": {"position": {"0.0": [0, 0, 0], "1.2": [0, 1.2, 0], "2.4": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, -4, 0], "1.2": [2, 4, 0], "2.4": [0, -4, 0]}},
                    "left_arm": {"rotation": {"0.0": [0, 0, 3], "1.2": [-4, 0, 6], "2.4": [0, 0, 3]}},
                    "right_arm": {"rotation": {"0.0": [0, 0, -3], "1.2": [4, 0, -6], "2.4": [0, 0, -3]}},
                },
            },
            "animation.artilian_mech.walk": {
                "loop": True,
                "animation_length": 1.2,
                "bones": {
                    "torso": {"position": {"0.0": [0, 0, 0], "0.3": [0, 2.0, 0], "0.6": [0, 0, 0], "0.9": [0, 2.0, 0], "1.2": [0, 0, 0]}},
                    "left_leg": {"rotation": {"0.0": [-22, 0, 0], "0.6": [22, 0, 0], "1.2": [-22, 0, 0]}},
                    "right_leg": {"rotation": {"0.0": [22, 0, 0], "0.6": [-22, 0, 0], "1.2": [22, 0, 0]}},
                    "left_arm": {"rotation": {"0.0": [18, 0, 5], "0.6": [-18, 0, 5], "1.2": [18, 0, 5]}},
                    "right_arm": {"rotation": {"0.0": [-18, 0, -5], "0.6": [18, 0, -5], "1.2": [-18, 0, -5]}},
                },
            },
            "animation.artilian_mech.docked": {
                "loop": True,
                "animation_length": 2.0,
                "bones": {
                    "head": {"rotation": [14, 0, 0]},
                    "left_arm": {"rotation": [8, 0, 10]},
                    "right_arm": {"rotation": [8, 0, -10]},
                },
            },
        },
    }


def make_16x16_block_textures(block_dir: Path) -> None:
    block_dir.mkdir(parents=True, exist_ok=True)

    top = Image.new("RGBA", (16, 16), SLATE_RAMP[2])
    fill_rect(top, (0, 0, 16, 16), SLATE_RAMP[2])
    fill_rect(top, (1, 1, 14, 14), SLATE_RAMP[3])
    fill_rect(top, (2, 2, 12, 12), GUNMETAL_RAMP[1])
    for i in range(4, 12):
        put_px(top, i, 3, GOLD_RAMP[4])
        put_px(top, i, 12, GOLD_RAMP[4])
        put_px(top, 3, i, GOLD_RAMP[4])
        put_px(top, 12, i, GOLD_RAMP[4])
    fill_rect(top, (5, 5, 6, 6), TEAL_RAMP[3])
    fill_rect(top, (6, 6, 4, 4), TEAL_BRIGHT)
    top.save(block_dir / "mech_bay_top.png")

    front = Image.new("RGBA", (16, 16), SLATE_RAMP[2])
    fill_rect(front, (0, 0, 16, 2), GOLD_RAMP[3])
    fill_rect(front, (1, 2, 14, 12), SLATE_RAMP[3])
    fill_rect(front, (2, 4, 12, 6), GUNMETAL_RAMP[0])
    fill_rect(front, (3, 5, 10, 4), TEAL_RAMP[3])
    fill_rect(front, (4, 6, 4, 2), TEAL_BRIGHT)
    put_px(front, 11, 6, GOLD_GLOW)
    fill_rect(front, (3, 12, 3, 2), TEAL_GLOW)
    fill_rect(front, (7, 12, 2, 2), GOLD_GLOW)
    fill_rect(front, (10, 12, 3, 2), TEAL_GLOW)
    fill_rect(front, (0, 14, 16, 2), GUNMETAL_RAMP[2])
    front.save(block_dir / "mech_bay_front.png")

    side = Image.new("RGBA", (16, 16), SLATE_RAMP[2])
    fill_rect(side, (0, 0, 16, 2), GOLD_RAMP[3])
    fill_rect(side, (1, 2, 14, 12), SLATE_RAMP[3])
    fill_rect(side, (2, 7, 12, 2), GUNMETAL_RAMP[1])
    for x, y in ((2, 3), (13, 3), (2, 12), (13, 12)):
        put_px(side, x, y, GOLD_RAMP[5])
    fill_rect(side, (0, 14, 16, 2), GUNMETAL_RAMP[2])
    side.save(block_dir / "mech_bay_side.png")

    bottom = Image.new("RGBA", (16, 16), GUNMETAL_RAMP[1])
    fill_rect(bottom, (2, 2, 12, 12), GUNMETAL_RAMP[2])
    fill_rect(bottom, (5, 5, 6, 6), GUNMETAL_RAMP[3])
    bottom.save(block_dir / "mech_bay_bottom.png")


def make_recall_beacon_texture(item_dir: Path) -> None:
    item_dir.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    fill_rect(img, (7, 1, 2, 4), GOLD_RAMP[4])
    put_px(img, 7, 1, TEAL_BRIGHT)
    put_px(img, 8, 1, TEAL_BRIGHT)
    fill_rect(img, (4, 5, 8, 8), SLATE_RAMP[3])
    fill_rect(img, (5, 4, 6, 1), GOLD_RAMP[4])
    fill_rect(img, (5, 13, 6, 2), GUNMETAL_RAMP[2])
    fill_rect(img, (6, 7, 4, 4), TEAL_RAMP[3])
    fill_rect(img, (7, 8, 2, 2), TEAL_BRIGHT)
    for x, y in ((4, 5), (11, 5), (4, 12), (11, 12)):
        put_px(img, x, y, GOLD_RAMP[5])
    img.save(item_dir / "mech_recall_beacon.png")


def make_mech_upgrade_textures(item_dir: Path) -> None:
    """Create 4 crisp 16x16 armored core / blueprint upgrade kit icons."""
    item_dir.mkdir(parents=True, exist_ok=True)
    specs = {
        "starlight_mech_upgrade": (
            (18, 34, 62, 255),
            (54, 92, 142, 255),
            (114, 194, 210, 255),
            (71, 184, 255, 255),
            (214, 248, 255, 255),
        ),
        "prismatic_mech_upgrade": (
            (44, 18, 52, 255),
            (84, 38, 98, 255),
            (217, 70, 239, 255),
            (125, 249, 255, 255),
            (224, 255, 255, 255),
        ),
        "dragonscale_mech_upgrade": (
            (16, 44, 30, 255),
            (36, 84, 56, 255),
            (249, 115, 22, 255),
            (34, 197, 94, 255),
            (255, 224, 168, 255),
        ),
        "twin_star_mech_upgrade": (
            (26, 30, 68, 255),
            (74, 84, 154, 255),
            (244, 192, 54, 255),
            (255, 224, 102, 255),
            (255, 250, 224, 255),
        ),
    }

    for name, (dark, body, trim, core, glint) in specs.items():
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        # Outer armored module silhouette (chamfered octagonal core plate)
        fill_rect(img, (3, 2, 10, 12), dark)
        fill_rect(img, (2, 3, 12, 10), dark)
        fill_rect(img, (3, 3, 10, 10), body)
        # Trim bevel & corner rivets
        for x in range(4, 12):
            put_px(img, x, 2, trim)
            put_px(img, x, 13, dark)
        for y in range(4, 12):
            put_px(img, 2, y, trim)
            put_px(img, 13, y, dark)
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            put_px(img, x, y, trim)
        # Glowing upward chevron & reactor core diamond
        fill_rect(img, (6, 5, 4, 6), core)
        fill_rect(img, (5, 6, 6, 4), core)
        fill_rect(img, (7, 7, 2, 2), glint)
        # Top energy pins
        for px in (5, 7, 8, 10):
            put_px(img, px, 1, trim if px in (5, 10) else glint)
        # Bottom connector pins
        for px in (5, 10):
            put_px(img, px, 14, trim)
        img.save(item_dir / f"{name}.png")


def main() -> None:
    geo, paint_ops = build_mech_geo_and_textures()
    anims = build_mech_animations()

    geo_path = ASSETS / "geo" / "entity" / "artilian_mech.geo.json"
    anim_path = ASSETS / "animations" / "entity" / "artilian_mech.animation.json"
    tex_dir = ASSETS / "textures" / "entity"
    for p in (geo_path, anim_path, tex_dir / "artilian_mech.png"):
        p.parent.mkdir(parents=True, exist_ok=True)

    geo_path.write_text(json.dumps(geo, indent=2) + "\n", encoding="utf-8")
    anim_path.write_text(json.dumps(anims, indent=2) + "\n", encoding="utf-8")

    for livery_name, palette in LIVERY_PALETTES.items():
        tex, glow = paint_mech_textures(paint_ops, palette)
        tex.save(tex_dir / f"{livery_name}.png")
        glow.save(tex_dir / f"{livery_name}_glowmask.png")

    make_16x16_block_textures(ASSETS / "textures" / "block")
    make_recall_beacon_texture(ASSETS / "textures" / "item")
    make_mech_upgrade_textures(ASSETS / "textures" / "item")
    print(f"Generated artilian_mech.geo.json, {len(LIVERY_PALETTES)} livery sheets + glowmasks, and 4 upgrade icons.")


if __name__ == "__main__":
    main()
