"""Generates GeckoLib models, animations, 256x128 textures, glowmasks, and item icons
for Phase 8 Stage 2: Pet Evolution System & Evolved Forms (Flagship Batch).

Generates:
- crystal_fox_evolved (Prismtail Fox - Spectrobes + Ni no Kuni kitsune guardian)
- ember_drake_evolved (Solarwing Drake - DragonVale + Bakugan adult winged dragon)
- galecorn_evolved (Tempestcorn - Temtem + Ni no Kuni winged storm-alicorn fox)
- cinder_crag_evolved (Magma Titan - volcanic basalt colossus)
- textures/item/evolution_shard.png (16x16)
- textures/item/evolution_stone.png (16x16)

Run from the project root:
    python tools/art/make_evolved_pets_art.py
"""
from __future__ import annotations

import json
import sys
from pathlib import Path
from typing import Callable

from PIL import Image

from art_lib import (
    Color,
    assert_uv_layout_clean,
    box_faces,
    paint_faceted_crystal,
    paint_forged_metal,
    paint_organic_shaded,
    paint_weathered_stone,
    put_px,
)

ASSETS = Path("src/main/resources/assets/artilian")
GEO_DIR = ASSETS / "geo" / "entity"
ANIM_DIR = ASSETS / "animations" / "entity"
TEX_DIR = ASSETS / "textures" / "entity"
ITEM_TEX_DIR = ASSETS / "textures" / "item"

SHEET_W = 256
SHEET_H = 128

# ---- 6-stop Color Ramps (darkest -> brightest) ----

TWILIGHT_SLATE_RAMP: list[Color] = [
    (24, 18, 42, 255),
    (38, 28, 66, 255),
    (56, 42, 94, 255),
    (78, 60, 126, 255),
    (104, 82, 160, 255),
    (134, 110, 194, 255),
]

FROST_COAT_RAMP: list[Color] = [
    (104, 164, 178, 255),
    (144, 202, 214, 255),
    (182, 228, 236, 255),
    (212, 244, 248, 255),
    (234, 252, 254, 255),
    (248, 254, 255, 255),
]

STARLIGHT_CRYSTAL_RAMP: list[Color] = [
    (16, 78, 92, 255),
    (28, 128, 138, 255),
    (46, 184, 176, 255),
    (76, 228, 212, 255),
    (138, 250, 246, 255),
    (224, 255, 254, 255),
]

PRISM_AMETHYST_RAMP: list[Color] = [
    (58, 26, 98, 255),
    (92, 44, 146, 255),
    (132, 68, 196, 255),
    (174, 102, 234, 255),
    (216, 154, 252, 255),
    (246, 214, 255, 255),
]

VOLCANIC_OBSIDIAN_RAMP: list[Color] = [
    (16, 14, 24, 255),
    (28, 24, 40, 255),
    (42, 36, 58, 255),
    (60, 52, 80, 255),
    (82, 72, 106, 255),
    (108, 96, 136, 255),
]

CANOPY_EMERALD_RAMP: list[Color] = [
    (14, 52, 34, 255),
    (22, 86, 52, 255),
    (34, 128, 72, 255),
    (48, 174, 94, 255),
    (78, 214, 122, 255),
    (136, 244, 168, 255),
]

SUNSTEEL_GOLD_RAMP: list[Color] = [
    (104, 48, 12, 255),
    (152, 74, 16, 255),
    (204, 112, 26, 255),
    (242, 152, 46, 255),
    (255, 198, 96, 255),
    (255, 242, 186, 255),
]

EMBER_FLAME_RAMP: list[Color] = [
    (128, 24, 14, 255),
    (184, 46, 18, 255),
    (232, 82, 24, 255),
    (255, 134, 42, 255),
    (255, 192, 84, 255),
    (255, 244, 180, 255),
]

SUNSET_GOLD_COAT_RAMP: list[Color] = [
    (142, 84, 18, 255),
    (186, 118, 28, 255),
    (222, 156, 48, 255),
    (244, 188, 76, 255),
    (254, 216, 118, 255),
    (255, 242, 184, 255),
]

STORM_TEAL_RAMP: list[Color] = [
    (14, 42, 62, 255),
    (22, 66, 94, 255),
    (32, 96, 132, 255),
    (46, 132, 174, 255),
    (74, 174, 214, 255),
    (128, 214, 244, 255),
]

CLOUD_IVORY_RAMP: list[Color] = [
    (142, 158, 188, 255),
    (174, 190, 216, 255),
    (204, 218, 238, 255),
    (226, 236, 248, 255),
    (242, 248, 255, 255),
    (255, 255, 255, 255),
]

SKY_CYAN_RAMP: list[Color] = [
    (24, 96, 148, 255),
    (42, 142, 202, 255),
    (72, 188, 238, 255),
    (118, 224, 255, 255),
    (178, 244, 255, 255),
    (236, 254, 255, 255),
]

BASALT_CHAR_RAMP: list[Color] = [
    (22, 16, 20, 255),
    (36, 26, 32, 255),
    (54, 38, 46, 255),
    (76, 54, 62, 255),
    (102, 74, 82, 255),
    (132, 98, 106, 255),
]

CRIMSON_STONE_RAMP: list[Color] = [
    (62, 18, 22, 255),
    (94, 28, 32, 255),
    (132, 42, 42, 255),
    (172, 62, 54, 255),
    (210, 92, 74, 255),
    (240, 134, 108, 255),
]

STORM_INDIGO_RAMP: list[Color] = [
    (20, 18, 42, 255),
    (32, 30, 66, 255),
    (46, 44, 94, 255),
    (64, 62, 124, 255),
    (86, 84, 152, 255),
    (112, 108, 178, 255),
]

VOLT_YELLOW_RAMP: list[Color] = [
    (168, 114, 12, 255),
    (212, 152, 20, 255),
    (246, 192, 34, 255),
    (255, 224, 76, 255),
    (255, 242, 144, 255),
    (255, 252, 210, 255),
]


class UVPacker:
    """Packs box-UV rectangles cleanly into a 256x128 sheet with 1px padding."""

    def __init__(self, width: int = SHEET_W, height: int = SHEET_H) -> None:
        self.width = width
        self.height = height
        self.x = 0
        self.y = 0
        self.row_h = 0

    def alloc(self, w: int, h: int, d: int) -> tuple[int, int]:
        rw = 2 * (w + d)
        rh = h + d
        if self.x + rw > self.width:
            self.x = 0
            self.y += self.row_h + 1
            self.row_h = 0
        if self.y + rh > self.height:
            raise ValueError(f"UV sheet overflow at ({self.x}, {self.y}) for cube {w}x{h}x{d}")
        uv = (self.x, self.y)
        self.x += rw + 1
        self.row_h = max(self.row_h, rh)
        return uv


def _save_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def _paint_glow_face(glow: Image.Image, rect: tuple[int, int, int, int], color: Color, inner: Color | None = None) -> None:
    rx, ry, rw, rh = rect
    for ly in range(rh):
        for lx in range(rw):
            is_edge = lx == 0 or ly == 0 or lx == rw - 1 or ly == rh - 1
            put_px(glow, rx + lx, ry + ly, color if (inner is None or is_edge) else inner)


def _paint_expressive_eyes(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
    iris_color: Color,
    pupil_color: Color,
    brow_color: Color,
    *,
    eye_y_offset: int = 2,
    forehead_gem: Color | None = None,
) -> None:
    """Paint expressive anime/monster-tamer eyes onto a head front face (min width 6)."""
    fx, fy, fw, fh = front_rect
    white: Color = (255, 255, 255, 255)
    ey = fy + eye_y_offset
    lx = fx if fw <= 6 else fx + 1
    rx = fx + fw - 2 if fw <= 6 else fx + fw - 3

    for ex, is_left in ((lx, True), (rx, False)):
        # Upper lash/brow
        put_px(sheet, ex, ey - 1, brow_color)
        put_px(sheet, ex + 1, ey - 1, brow_color)
        # Sclera + Iris + Pupil (2x2 or 2x3 expressive eye)
        px_col = ex + (1 if is_left else 0)
        sc_col = ex + (0 if is_left else 1)
        put_px(sheet, sc_col, ey, white)
        put_px(sheet, px_col, ey, pupil_color)
        put_px(sheet, sc_col, ey + 1, iris_color)
        put_px(sheet, px_col, ey + 1, iris_color)
        # Glow only on the colored iris pixels
        put_px(glow, sc_col, ey + 1, iris_color)
        put_px(glow, px_col, ey + 1, iris_color)

    if forehead_gem is not None and fw >= 5:
        cx = fx + fw // 2
        put_px(sheet, cx, fy + 1, forehead_gem)
        put_px(glow, cx, fy + 1, forehead_gem)


def _paint_snout_nose(
    sheet: Image.Image,
    front_rect: tuple[int, int, int, int],
    nose_color: Color,
    fang_color: Color | None = None,
) -> None:
    fx, fy, fw, fh = front_rect
    cx = fx + fw // 2
    put_px(sheet, cx - 1 if fw % 2 == 0 else cx, fy, nose_color)
    put_px(sheet, cx, fy, nose_color)
    if fang_color is not None and fw >= 4 and fh >= 2:
        put_px(sheet, fx, fy + fh - 1, fang_color)
        put_px(sheet, fx + fw - 1, fy + fh - 1, fang_color)


class ModelBuilder:
    """Builds a Bedrock .geo.json and matching base + glowmask textures."""

    def __init__(
        self,
        identifier: str,
        bounds_w: float,
        bounds_h: float,
        bounds_offset_y: float,
        *,
        sheet_w: int = SHEET_W,
        sheet_h: int = SHEET_H,
    ) -> None:
        self.identifier = identifier
        self.bounds_w = bounds_w
        self.bounds_h = bounds_h
        self.bounds_offset_y = bounds_offset_y
        self.sheet_w = sheet_w
        self.sheet_h = sheet_h
        self.packer = UVPacker(sheet_w, sheet_h)
        self.sheet = Image.new("RGBA", (sheet_w, sheet_h), (0, 0, 0, 0))
        self.glow = Image.new("RGBA", (sheet_w, sheet_h), (0, 0, 0, 0))
        self.bones: dict[str, dict] = {}
        self.bone_order: list[str] = []
        self.seed_counter = 1

    def bone(self, name: str, parent: str | None = None, pivot: list[float] | None = None, rotation: list[float] | None = None) -> None:
        entry: dict = {"name": name, "pivot": pivot or [0, 0, 0], "cubes": []}
        if parent is not None:
            entry["parent"] = parent
        if rotation is not None:
            entry["rotation"] = rotation
        self.bones[name] = entry
        self.bone_order.append(name)

    def add_cube(
        self,
        bone_name: str,
        origin: list[float],
        size: list[float],
        painter: Callable[[Image.Image, int, int, int, int, int, int], None],
        *,
        rotation: list[float] | None = None,
        pivot: list[float] | None = None,
        glow_faces: dict[str, tuple[Color, Color | None]] | None = None,
    ) -> tuple[int, int, int, int, int]:
        w, h, d = int(round(size[0])), int(round(size[1])), int(round(size[2]))
        u, v = self.packer.alloc(w, h, d)
        cube: dict = {"origin": origin, "size": size, "uv": [u, v]}
        if rotation is not None:
            cube["rotation"] = rotation
        if pivot is not None:
            cube["pivot"] = pivot
        self.bones[bone_name]["cubes"].append(cube)

        seed = self.seed_counter * 17
        self.seed_counter += 1
        painter(self.sheet, u, v, w, h, d, seed)

        if glow_faces:
            faces = box_faces(u, v, w, h, d)
            for face_name, (c_edge, c_inner) in glow_faces.items():
                if face_name in faces:
                    _paint_glow_face(self.glow, faces[face_name], c_edge, c_inner)
        return u, v, w, h, d

    def add_cutout(
        self,
        bone_name: str,
        origin: list[float],
        size: list[float],
        rows: list[str],
        palette: dict[str, Color],
        *,
        glow_chars: str = "",
        rotation: list[float] | None = None,
        pivot: list[float] | None = None,
    ) -> None:
        """Add a 0-thickness alpha-cutout plane ([w, h, 0] or [0, h, d]) with front/back painted."""
        w, h, d = int(round(size[0])), int(round(size[1])), int(round(size[2]))
        u, v = self.packer.alloc(w, h, d)
        cube: dict = {"origin": origin, "size": size, "uv": [u, v]}
        if rotation is not None:
            cube["rotation"] = rotation
        if pivot is not None:
            cube["pivot"] = pivot
        self.bones[bone_name]["cubes"].append(cube)

        faces = box_faces(u, v, w, h, d)
        face_pair = ("front", "back") if d == 0 else ("east", "west")
        for fname in face_pair:
            rx, ry, rw, rh = faces[fname]
            for ly in range(min(rh, len(rows))):
                row = rows[ly]
                for lx in range(min(rw, len(row))):
                    ch = row[lx]
                    if ch == "." or ch not in palette:
                        continue
                    col = palette[ch]
                    put_px(self.sheet, rx + lx, ry + ly, col)
                    if ch in glow_chars:
                        put_px(self.glow, rx + lx, ry + ly, col)

    def build_and_save(self, name: str) -> None:
        geo = {
            "format_version": "1.12.0",
            "minecraft:geometry": [
                {
                    "description": {
                        "identifier": self.identifier,
                        "texture_width": self.sheet_w,
                        "texture_height": self.sheet_h,
                        "visible_bounds_width": self.bounds_w,
                        "visible_bounds_height": self.bounds_h,
                        "visible_bounds_offset": [0, self.bounds_offset_y, 0],
                    },
                    "bones": [self.bones[b] for b in self.bone_order],
                }
            ],
        }
        assert_uv_layout_clean(geo, (self.sheet_w, self.sheet_h))
        GEO_DIR.mkdir(parents=True, exist_ok=True)
        TEX_DIR.mkdir(parents=True, exist_ok=True)
        _save_json(GEO_DIR / f"{name}.geo.json", geo)
        self.sheet.save(TEX_DIR / f"{name}.png")
        self.glow.save(TEX_DIR / f"{name}_glowmask.png")


def _loop_anim(bones: dict) -> dict:
    return {"loop": True, "bones": bones}


def _once_anim(length: float, bones: dict) -> dict:
    return {"animation_length": length, "bones": bones}


# =====================================================================
# 1. Prismtail Fox (crystal_fox_evolved - Spectrobes + Ni no Kuni)
# =====================================================================

def build_crystal_fox_evolved() -> None:
    mb = ModelBuilder("geometry.crystal_fox_evolved", 2.8, 2.4, 0.85)
    slate = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s)
    fur = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, FROST_COAT_RAMP, belly_color=FROST_COAT_RAMP[5], seed=s)
    crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=PRISM_AMETHYST_RAMP[4], seed=s)
    prism = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 8, 0])

    # Sleek tapered torso + proud royal twilight-slate collar/mantle & heart-prism core
    mb.add_cube("body", [-3.5, 6.5, -5.0], [7, 6, 10], fur)
    mb.add_cube("body", [-4.0, 8.5, -6.0], [8, 4, 5], slate, rotation=[-10, 0, 0], pivot=[0, 10.5, -3.5])
    # Shoulder crystal blades (Spectrobes style)
    mb.add_cube("body", [-5.5, 10.0, -5.0], [2, 4, 3], crystal, rotation=[0, 0, 22], pivot=[-4.0, 10.5, -3.5], glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})
    mb.add_cube("body", [3.5, 10.0, -5.0], [2, 4, 3], crystal, rotation=[0, 0, -22], pivot=[4.0, 10.5, -3.5], glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})
    # Chest crystal core
    mb.add_cube("body", [-1.5, 6.5, -6.5], [3, 3, 2], prism, glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})

    # Floating 3-shard prismatic halo behind shoulders
    mb.bone("halo", "body", [0, 16, 0])
    mb.add_cube("halo", [-1.0, 17.5, -1.0], [2, 3, 2], crystal, rotation=[0, 45, 0], pivot=[0, 19.0, 0], glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]), "top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])})
    mb.add_cube("halo", [-4.5, 15.0, -0.5], [2, 2, 2], prism, rotation=[0, 0, 28], pivot=[-3.5, 16.0, 0.5], glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})
    mb.add_cube("halo", [2.5, 15.0, -0.5], [2, 2, 2], prism, rotation=[0, 0, -28], pivot=[3.5, 16.0, 0.5], glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})

    # Elevated neck + expressive head
    mb.bone("neck", "body", [0, 11.5, -4.5])
    mb.add_cube("neck", [-2.5, 10.5, -7.5], [5, 4, 4], fur, rotation=[18, 0, 0], pivot=[0, 11.5, -5.0])

    mb.bone("head", "neck", [0, 13.5, -7.0])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-3.5, 12.5, -11.5], [7, 6, 6], fur)
    hfaces = box_faces(hu, hv, hw, hh, hd)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, hfaces["front"],
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(28, 18, 52, 255),
        brow_color=TWILIGHT_SLATE_RAMP[2],
        eye_y_offset=2,
        forehead_gem=PRISM_AMETHYST_RAMP[4],
    )
    su, sv, sw, sh, sd = mb.add_cube("head", [-2.0, 12.5, -14.0], [4, 3, 3], fur)
    _paint_snout_nose(mb.sheet, box_faces(su, sv, sw, sh, sd)["front"], (32, 22, 54, 255))

    # Cheek fur tufts + tall layered crystal ears with alpha-cutout tips
    cut_pal = {
        "f": FROST_COAT_RAMP[4],
        "d": TWILIGHT_SLATE_RAMP[1],
        "c": STARLIGHT_CRYSTAL_RAMP[4],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
        "p": PRISM_AMETHYST_RAMP[3],
        "P": PRISM_AMETHYST_RAMP[4],
    }
    ear_cut = [
        "..C..",
        ".cCc.",
        ".cPc.",
        "dpPpd",
        "dfcfd",
    ]
    mb.add_cutout("head", [-5.0, 17.5, -8.5], [5, 5, 0], ear_cut, cut_pal, glow_chars="CcPp", rotation=[0, 0, -14], pivot=[-2.5, 17.5, -8.5])
    mb.add_cutout("head", [0.0, 17.5, -8.5], [5, 5, 0], ear_cut, cut_pal, glow_chars="CcPp", rotation=[0, 0, 14], pivot=[2.5, 17.5, -8.5])
    cheek_cut = ["fff.", ".ff.", "..f."]
    mb.add_cutout("head", [-5.5, 13.0, -10.0], [3, 3, 0], cheek_cut, cut_pal, rotation=[0, -25, 0], pivot=[-3.5, 14.0, -10.0])
    mb.add_cutout("head", [2.5, 13.0, -10.0], [3, 3, 0], [r[::-1] for r in cheek_cut], cut_pal, rotation=[0, 25, 0], pivot=[3.5, 14.0, -10.0])

    # 4 tall sculpted legs with slate greaves & glowing ankle gems
    for lname, lx, lz in [("leg_fl", -3.2, -4.2), ("leg_fr", 1.2, -4.2), ("leg_bl", -3.2, 2.8), ("leg_br", 1.2, 2.8)]:
        mb.bone(lname, "body", [lx + 1, 7, lz + 1])
        mb.add_cube(lname, [lx, 0, lz], [2, 7, 2], slate)
        mb.add_cube(lname, [lx - 0.2, 0, lz - 0.2], [2, 2, 2], crystal, glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})

    # 3-tail sweeping kitsune fan
    for tname, tx, ry, rx, painter, gcol in [
        ("tail_left", -2.0, -28, 22, crystal, STARLIGHT_CRYSTAL_RAMP),
        ("tail_center", 0.0, 0, 32, prism, PRISM_AMETHYST_RAMP),
        ("tail_right", 2.0, 28, 22, crystal, STARLIGHT_CRYSTAL_RAMP),
    ]:
        mb.bone(tname, "body", [tx, 9.5, 5.0])
        mb.add_cube(tname, [tx - 1.5, 8.0, 5.0], [3, 3, 6], fur, rotation=[rx, ry, 0], pivot=[tx, 9.5, 5.0])
        mb.add_cube(tname, [tx - 1.8, 9.8, 10.5], [3, 3, 5], painter, rotation=[rx + 12, ry, 0], pivot=[tx, 9.5, 5.0], glow_faces={"top": (gcol[3], gcol[5]), "back": (gcol[4], gcol[5])})

    mb.build_and_save("crystal_fox_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.crystal_fox.idle": _loop_anim({
                "head": {"rotation": ["math.sin(query.anim_time*120)*2.5", 0, 0]},
                "halo": {"position": [0, "math.sin(query.anim_time*180)*0.6", 0], "rotation": [0, "query.anim_time*30", 0]},
                "tail_left": {"rotation": ["math.sin(query.anim_time*150)*6", "math.cos(query.anim_time*120)*5", 0]},
                "tail_center": {"rotation": ["math.cos(query.anim_time*150)*7", 0, 0]},
                "tail_right": {"rotation": ["math.sin(query.anim_time*150)*6", "-math.cos(query.anim_time*120)*5", 0]},
            }),
            "animation.crystal_fox.walk": _loop_anim({
                "leg_fl": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "tail_center": {"rotation": ["8 + math.sin(query.anim_time*360)*10", 0, 0]},
            }),
            "animation.crystal_fox.sit": _loop_anim({
                "body": {"position": [0, -4, 0], "rotation": [-12, 0, 0]},
                "leg_bl": {"rotation": [-75, 0, 0]},
                "leg_br": {"rotation": [-75, 0, 0]},
            }),
            "animation.crystal_fox.attack": _once_anim(0.45, {
                "neck": {"rotation": {"0.0": [0, 0, 0], "0.18": [18, 0, 0], "0.45": [0, 0, 0]}},
                "tail_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [24, -22, 0], "0.45": [0, 0, 0]}},
                "tail_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [24, 22, 0], "0.45": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "crystal_fox_evolved.animation.json", anims)


# =====================================================================
# 2. Solarwing Drake (ember_drake_evolved - Bipedal Wyvern Blueprint)
# =====================================================================

def build_ember_drake_evolved() -> None:
    mb = ModelBuilder("geometry.ember_drake_evolved", 4.0, 2.8, 1.0, sheet_w=256, sheet_h=256)
    obsidian = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, crack_color=EMBER_FLAME_RAMP[2], seed=s)
    emerald = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, CANOPY_EMERALD_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[4], seed=s)
    gold = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, rivet_color=EMBER_FLAME_RAMP[4], seed=s)

    wing_pal = {
        "o": VOLCANIC_OBSIDIAN_RAMP[1],
        "O": VOLCANIC_OBSIDIAN_RAMP[3],
        "r": EMBER_FLAME_RAMP[1],
        "f": EMBER_FLAME_RAMP[3],
        "y": EMBER_FLAME_RAMP[4],
        "g": SUNSTEEL_GOLD_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 9, 0])

    # Diagonal forward-leaning wyvern torso + golden breastplate + obsidian shoulder carapace
    mb.add_cube("body", [-3.5, 7.5, -5.0], [7, 6, 11], emerald, rotation=[-22, 0, 0], pivot=[0, 10.0, 0])
    mb.add_cube("body", [-2.5, 8.0, -6.2], [5, 6, 2], gold, rotation=[-22, 0, 0], pivot=[0, 10.0, 0], glow_faces={"front": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4])})
    mb.add_cube("body", [-4.0, 11.5, -4.5], [8, 3, 5], obsidian, rotation=[-22, 0, 0], pivot=[0, 10.0, 0])

    # Jagged alpha-cutout dorsal flame spine along the back
    spine_cut = [
        "..g..y..",
        ".yfyfyg.",
        "rfoyfoyr",
        "oooooooo",
    ]
    mb.add_cutout("body", [0.0, 13.0, -3.5], [0, 4, 8], spine_cut, wing_pal, glow_chars="fyg", rotation=[-22, 0, 0], pivot=[0, 10.0, 0])

    # 2 muscular digitigrade hind legs (zero front stick legs!)
    for lname, side in [("leg_left", -1), ("leg_right", 1)]:
        hx = -4.8 if side < 0 else 1.8
        sx = -4.5 if side < 0 else 2.5
        fx = -5.0 if side < 0 else 2.0
        mb.bone(lname, "body", [hx + 1.5, 8.5, 1.5])
        mb.add_cube(lname, [hx, 4.5, 0.0], [3, 5, 4], emerald, rotation=[-18, 0, 0], pivot=[hx + 1.5, 8.5, 1.5])
        mb.add_cube(lname, [sx, 1.5, 1.5], [2, 4, 2], obsidian, rotation=[20, 0, 0], pivot=[sx + 1.0, 4.5, 2.0])
        mb.add_cube(lname, [fx, 0.0, -1.0], [3, 2, 4], gold)

    # Long S-curved dragon neck -> triangular draconic head
    mb.bone("neck_lower", "body", [0, 12.5, -4.5])
    mb.add_cube("neck_lower", [-2.0, 12.0, -8.0], [4, 6, 4], emerald, rotation=[28, 0, 0], pivot=[0, 12.5, -5.0])

    mb.bone("neck_upper", "neck_lower", [0, 17.0, -7.5])
    mb.add_cube("neck_upper", [-2.0, 16.5, -10.0], [4, 5, 4], emerald, rotation=[-12, 0, 0], pivot=[0, 17.0, -7.5])

    mb.bone("head", "neck_upper", [0, 20.5, -9.0])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-3.0, 19.0, -13.5], [6, 5, 6], emerald)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, box_faces(hu, hv, hw, hh, hd)["front"],
        iris_color=EMBER_FLAME_RAMP[4],
        pupil_color=(24, 12, 12, 255),
        brow_color=VOLCANIC_OBSIDIAN_RAMP[1],
        eye_y_offset=1,
    )
    # Elongated reptilian snout + 3D fangs
    su, sv, sw, sh, sd = mb.add_cube("head", [-2.0, 19.0, -17.5], [4, 3, 4], emerald)
    _paint_snout_nose(mb.sheet, box_faces(su, sv, sw, sh, sd)["front"], VOLCANIC_OBSIDIAN_RAMP[0], (255, 250, 235, 255))

    # Fiery cheek frills
    frill_cut = ["yg.", "rfy", "ofr"]
    mb.add_cutout("head", [-5.5, 19.5, -10.5], [3, 3, 0], frill_cut, wing_pal, glow_chars="fyg", rotation=[0, -28, 0], pivot=[-3.0, 21.0, -10.5])
    mb.add_cutout("head", [2.5, 19.5, -10.5], [3, 3, 0], [r[::-1] for r in frill_cut], wing_pal, glow_chars="fyg", rotation=[0, 28, 0], pivot=[3.0, 21.0, -10.5])

    # Twin swept 2-segment sunsteel horns
    mb.add_cube("head", [-2.8, 23.5, -11.0], [2, 4, 2], gold, rotation=[-24, 0, -14], pivot=[-1.8, 23.5, -10.0])
    mb.add_cube("head", [-3.4, 26.5, -9.2], [1, 4, 2], gold, rotation=[-42, 0, -18], pivot=[-2.8, 26.5, -8.5])
    mb.add_cube("head", [0.8, 23.5, -11.0], [2, 4, 2], gold, rotation=[-24, 0, 14], pivot=[1.8, 23.5, -10.0])
    mb.add_cube("head", [2.4, 26.5, -9.2], [1, 4, 2], gold, rotation=[-42, 0, 18], pivot=[2.8, 26.5, -8.5])

    # Massive sweeping Wyvern wings (14px span each side + scalloped flame membranes)
    inner_wing_l = [
        "oooooooo",
        "ofrryyyy",
        "oofrrygy",
        ".ooffryy",
        "..ooffr.",
        "...oof..",
        "....o...",
    ]
    outer_wing_l = [
        "ooooooooo",
        "yyyyyfrro",
        "gyyyrffoo",
        ".yyyyfro.",
        "..ryfro..",
        "...ryo...",
        "....o....",
    ]
    inner_wing_r = [r[::-1] for r in inner_wing_l]
    outer_wing_r = [r[::-1] for r in outer_wing_l]

    mb.bone("wing_left", "body", [-4.0, 13.0, -3.5])
    mb.add_cube("wing_left", [-11.0, 12.5, -4.0], [7, 2, 2], obsidian, rotation=[0, -18, 24], pivot=[-4.0, 13.0, -3.5])
    mb.add_cube("wing_left", [-18.0, 15.0, -2.0], [8, 2, 2], obsidian, rotation=[0, -8, -12], pivot=[-10.5, 15.5, -2.0])
    mb.add_cube("wing_left", [-11.0, 14.0, -4.0], [2, 2, 2], gold, rotation=[0, -18, 24], pivot=[-4.0, 13.0, -3.5])
    mb.add_cutout("wing_left", [-11.5, 6.0, -3.0], [8, 7, 0], inner_wing_l, wing_pal, glow_chars="fyg", rotation=[0, -18, 20], pivot=[-4.0, 13.0, -3.5])
    mb.add_cutout("wing_left", [-19.5, 8.0, -2.0], [9, 7, 0], outer_wing_l, wing_pal, glow_chars="fyg", rotation=[0, -8, -12], pivot=[-10.5, 15.5, -2.0])

    mb.bone("wing_right", "body", [4.0, 13.0, -3.5])
    mb.add_cube("wing_right", [4.0, 12.5, -4.0], [7, 2, 2], obsidian, rotation=[0, 18, -24], pivot=[4.0, 13.0, -3.5])
    mb.add_cube("wing_right", [10.0, 15.0, -2.0], [8, 2, 2], obsidian, rotation=[0, 8, 12], pivot=[10.5, 15.5, -2.0])
    mb.add_cube("wing_right", [9.0, 14.0, -4.0], [2, 2, 2], gold, rotation=[0, 18, -24], pivot=[4.0, 13.0, -3.5])
    mb.add_cutout("wing_right", [3.5, 6.0, -3.0], [8, 7, 0], inner_wing_r, wing_pal, glow_chars="fyg", rotation=[0, 18, -20], pivot=[4.0, 13.0, -3.5])
    mb.add_cutout("wing_right", [10.5, 8.0, -2.0], [9, 7, 0], outer_wing_r, wing_pal, glow_chars="fyg", rotation=[0, 8, 12], pivot=[10.5, 15.5, -2.0])

    # Long counterbalancing 3-segment whip-tail + crossed solar-flare plume
    mb.bone("tail_base", "body", [0, 8.0, 5.5])
    mb.add_cube("tail_base", [-2.0, 6.5, 5.5], [4, 3, 6], emerald, rotation=[-8, 0, 0], pivot=[0, 8.0, 5.5])

    mb.bone("tail_mid", "tail_base", [0, 7.5, 11.0])
    mb.add_cube("tail_mid", [-1.5, 6.5, 11.0], [3, 2, 6], obsidian, rotation=[12, 0, 0], pivot=[0, 7.5, 11.0])

    mb.bone("tail_tip", "tail_mid", [0, 8.5, 16.5])
    mb.add_cube("tail_tip", [-1.0, 8.0, 16.5], [2, 2, 5], emerald, rotation=[22, 0, 0], pivot=[0, 8.5, 16.5])
    plume_cut = ["..g..", ".ygy.", "yfofy", ".rfr.", "..r.."]
    mb.add_cutout("tail_tip", [-2.5, 9.5, 20.5], [5, 5, 0], plume_cut, wing_pal, glow_chars="ygf", rotation=[22, 0, 0], pivot=[0, 10.0, 20.5])
    mb.add_cutout("tail_tip", [0.0, 9.5, 18.5], [0, 5, 5], plume_cut, wing_pal, glow_chars="ygf", rotation=[22, 0, 0], pivot=[0, 10.0, 20.5])

    mb.build_and_save("ember_drake_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.ember_drake.idle": _loop_anim({
                "wing_left": {"rotation": [0, 0, "math.sin(query.anim_time*180)*12"]},
                "wing_right": {"rotation": [0, 0, "-math.sin(query.anim_time*180)*12"]},
                "neck_lower": {"rotation": ["math.sin(query.anim_time*120)*3", 0, 0]},
                "tail_base": {"rotation": ["math.sin(query.anim_time*140)*5", "math.cos(query.anim_time*110)*6", 0]},
                "tail_mid": {"rotation": ["math.cos(query.anim_time*140)*6", "math.sin(query.anim_time*110)*8", 0]},
            }),
            "animation.ember_drake.walk": _loop_anim({
                "leg_left": {"rotation": ["math.sin(query.anim_time*320)*28", 0, 0]},
                "leg_right": {"rotation": ["-math.sin(query.anim_time*320)*28", 0, 0]},
                "wing_left": {"rotation": [0, 0, "10 + math.sin(query.anim_time*320)*18"]},
                "wing_right": {"rotation": [0, 0, "-10 - math.sin(query.anim_time*320)*18"]},
                "tail_base": {"rotation": [0, "math.sin(query.anim_time*320)*10", 0]},
            }),
            "animation.ember_drake.sit": _loop_anim({
                "body": {"position": [0, -4, 0], "rotation": [12, 0, 0]},
                "leg_left": {"rotation": [-55, 0, 0]},
                "leg_right": {"rotation": [-55, 0, 0]},
                "wing_left": {"rotation": [0, 20, 28]},
                "wing_right": {"rotation": [0, -20, -28]},
            }),
            "animation.ember_drake.attack": _once_anim(0.45, {
                "neck_lower": {"rotation": {"0.0": [0, 0, 0], "0.18": [24, 0, 0], "0.45": [0, 0, 0]}},
                "head": {"rotation": {"0.0": [0, 0, 0], "0.18": [-18, 0, 0], "0.45": [0, 0, 0]}},
                "wing_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, -28], "0.45": [0, 0, 0]}},
                "wing_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, 28], "0.45": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "ember_drake_evolved.animation.json", anims)


# =====================================================================
# 3. Tempestcorn (galecorn_evolved - Wingless Storm-Alicorn Kirin)
# =====================================================================

def build_galecorn_evolved() -> None:
    mb = ModelBuilder("geometry.galecorn_evolved", 3.2, 3.0, 1.1, sheet_w=256, sheet_h=256)
    gold_coat = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, SUNSET_GOLD_COAT_RAMP, belly_color=SUNSET_GOLD_COAT_RAMP[5], seed=s)
    teal_armor = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, STORM_TEAL_RAMP, rivet_color=SKY_CYAN_RAMP[4], seed=s)
    cyan = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, SKY_CYAN_RAMP, vein_color=CLOUD_IVORY_RAMP[5], seed=s)
    cloud = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, CLOUD_IVORY_RAMP, belly_color=SKY_CYAN_RAMP[4], seed=s)

    wind_pal = {
        "t": STORM_TEAL_RAMP[2],
        "c": SKY_CYAN_RAMP[3],
        "C": SKY_CYAN_RAMP[4],
        "w": CLOUD_IVORY_RAMP[5],
        "g": SUNSET_GOLD_COAT_RAMP[4],
        "G": SUNSET_GOLD_COAT_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 10, 0])

    # Sleek, slender tapered golden-amber kirin torso + storm-teal royal chest collar
    mb.add_cube("body", [-3.0, 8.5, -6.0], [6, 5, 12], gold_coat)
    mb.add_cube("body", [-3.5, 9.5, -6.5], [7, 4, 4], teal_armor, rotation=[-8, 0, 0], pivot=[0, 11.5, -4.5])
    mb.add_cube("body", [-1.5, 8.2, -7.0], [3, 3, 2], cyan, glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})

    # Tall, proud 2-segment upright neck + flowing alpha-cutout wind-mane
    mb.bone("neck_lower", "body", [0, 12.5, -5.0])
    mb.add_cube("neck_lower", [-2.0, 12.0, -7.5], [4, 6, 4], gold_coat, rotation=[14, 0, 0], pivot=[0, 12.5, -5.5])

    mb.bone("neck_upper", "neck_lower", [0, 17.5, -6.5])
    mb.add_cube("neck_upper", [-2.0, 17.0, -8.5], [4, 5, 4], gold_coat, rotation=[-6, 0, 0], pivot=[0, 17.5, -6.5])

    mane_cut = [
        "..wC..",
        ".wCCc.",
        "wCCct.",
        ".wCCc.",
        "..wCCc",
        ".wCCc.",
        "..wCc.",
        "...wc.",
        "....c.",
    ]
    mb.add_cutout("neck_lower", [0.0, 12.5, -5.0], [0, 9, 6], mane_cut, wind_pal, glow_chars="cC", rotation=[10, 0, 0], pivot=[0, 13.0, -4.5])

    # Expressive golden fox-unicorn head (cleanly separated sky-blue eyes + dark nose)
    mb.bone("head", "neck_upper", [0, 21.5, -7.5])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-3.0, 20.5, -12.0], [6, 5, 6], gold_coat)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, box_faces(hu, hv, hw, hh, hd)["front"],
        iris_color=SKY_CYAN_RAMP[3],
        pupil_color=(16, 32, 64, 255),
        brow_color=STORM_TEAL_RAMP[2],
        eye_y_offset=1,
        forehead_gem=SKY_CYAN_RAMP[4],
    )
    su, sv, sw, sh, sd = mb.add_cube("head", [-2.0, 20.5, -15.0], [4, 3, 3], gold_coat)
    _paint_snout_nose(mb.sheet, box_faces(su, sv, sw, sh, sd)["front"], STORM_TEAL_RAMP[0])

    # Fluffy golden cheek whiskers + tall tufted fox-unicorn ears
    whisker_cut = ["GG.", ".GC", "..C"]
    mb.add_cutout("head", [-5.5, 20.5, -10.0], [3, 3, 0], whisker_cut, wind_pal, glow_chars="C", rotation=[0, -25, 0], pivot=[-3.0, 22.0, -10.0])
    mb.add_cutout("head", [2.5, 20.5, -10.0], [3, 3, 0], [r[::-1] for r in whisker_cut], wind_pal, glow_chars="C", rotation=[0, 25, 0], pivot=[3.0, 22.0, -10.0])

    ear_cut = [
        "..w..",
        ".tCt.",
        ".tgt.",
        "tgGgt",
    ]
    mb.add_cutout("head", [-4.8, 25.0, -9.0], [5, 4, 0], ear_cut, wind_pal, glow_chars="C", rotation=[0, 0, -14], pivot=[-2.3, 25.0, -9.0])
    mb.add_cutout("head", [-0.2, 25.0, -9.0], [5, 4, 0], ear_cut, wind_pal, glow_chars="C", rotation=[0, 0, 14], pivot=[2.3, 25.0, -9.0])

    # Tall 2-segment spiraled crystal alicorn horn
    mb.add_cube("head", [-1.0, 25.0, -11.5], [2, 4, 2], cyan, rotation=[20, 0, 0], pivot=[0, 25.0, -10.5], glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})
    mb.add_cube("head", [-0.5, 28.5, -12.3], [1, 4, 1], cyan, rotation=[20, 45, 0], pivot=[0, 28.5, -11.8], glow_faces={"front": (SKY_CYAN_RAMP[4], SKY_CYAN_RAMP[5]), "top": (SKY_CYAN_RAMP[4], SKY_CYAN_RAMP[5])})

    # 4 tall, slender Kirin legs (9px tall) with storm-teal greaves, glowing hooves & wind-fetlocks
    fetlock_cut = ["..w", ".Cc", "c.."]
    for lname, lx, lz in [("leg_fl", -2.8, -5.0), ("leg_fr", 0.8, -5.0), ("leg_bl", -2.8, 3.5), ("leg_br", 0.8, 3.5)]:
        mb.bone(lname, "body", [lx + 1, 9, lz + 1])
        mb.add_cube(lname, [lx, 0, lz], [2, 9, 2], teal_armor)
        mb.add_cube(lname, [lx - 0.2, 0, lz - 0.2], [2, 2, 2], cyan, glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})
        mb.add_cutout(lname, [lx + 1.0, 1.5, lz + 2.0], [0, 3, 3], fetlock_cut, wind_pal, glow_chars="Cc")

    # Gigantic 3-tier swirling Cloud-Cyclone Tail (no wings needed!)
    mb.bone("tail_base", "body", [0, 11.0, 6.0])
    mb.add_cube("tail_base", [-2.5, 9.0, 6.0], [5, 4, 5], cloud, rotation=[14, 0, 0], pivot=[0, 11.0, 6.0])

    mb.bone("tail_mid", "tail_base", [0, 12.0, 10.5])
    mb.add_cube("tail_mid", [-3.5, 11.5, 10.0], [7, 5, 5], cloud, rotation=[24, 0, 0], pivot=[0, 12.0, 10.5])

    mb.bone("tail_top", "tail_mid", [0, 16.0, 13.5])
    mb.add_cube("tail_top", [-2.5, 15.5, 13.0], [5, 5, 4], cyan, rotation=[32, 0, 0], pivot=[0, 16.0, 13.5], glow_faces={"top": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5]), "back": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})

    swirl_cut = [
        "..CCww",
        ".CCwww",
        "cCww..",
        ".cc...",
    ]
    mb.add_cutout("tail_mid", [-7.5, 12.0, 12.0], [6, 4, 0], swirl_cut, wind_pal, glow_chars="cC", rotation=[18, -22, 12], pivot=[-3.5, 14.0, 12.0])
    mb.add_cutout("tail_mid", [1.5, 12.0, 12.0], [6, 4, 0], [r[::-1] for r in swirl_cut], wind_pal, glow_chars="cC", rotation=[18, 22, -12], pivot=[3.5, 14.0, 12.0])

    mb.build_and_save("galecorn_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.galecorn.idle": _loop_anim({
                "neck_lower": {"rotation": ["math.sin(query.anim_time*120)*2.5", 0, 0]},
                "head": {"rotation": ["math.sin(query.anim_time*120)*3", 0, 0]},
                "tail_base": {"rotation": ["math.sin(query.anim_time*170)*6", "math.cos(query.anim_time*130)*7", 0]},
                "tail_mid": {"rotation": ["math.cos(query.anim_time*170)*7", "math.sin(query.anim_time*130)*9", 0]},
                "tail_top": {"rotation": [0, "query.anim_time*45", 0]},
            }),
            "animation.galecorn.walk": _loop_anim({
                "leg_fl": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "tail_base": {"rotation": ["10", "math.sin(query.anim_time*360)*12", 0]},
            }),
            "animation.galecorn.sit": _loop_anim({
                "body": {"position": [0, -5, 0], "rotation": [-12, 0, 0]},
                "leg_bl": {"rotation": [-75, 0, 0]},
                "leg_br": {"rotation": [-75, 0, 0]},
            }),
            "animation.galecorn.attack": _once_anim(0.5, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 180, 0], "0.5": [0, 360, 0]}},
                "tail_base": {"rotation": {"0.0": [0, 0, 0], "0.25": [20, 0, 0], "0.5": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "galecorn_evolved.animation.json", anims)


# =====================================================================
# 4. Magma Titan (cinder_crag_evolved - kept intact)
# =====================================================================

def build_cinder_crag_evolved() -> None:
    mb = ModelBuilder("geometry.cinder_crag_evolved", 2.8, 2.6, 0.9)
    basalt = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, BASALT_CHAR_RAMP, crack_color=EMBER_FLAME_RAMP[2], seed=s)
    crimson = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, CRIMSON_STONE_RAMP, crack_color=EMBER_FLAME_RAMP[3], seed=s)
    magma = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, EMBER_FLAME_RAMP, vein_color=SUNSTEEL_GOLD_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 10, 0])
    mb.add_cube("body", [-5.5, 7, -4.5], [11, 10, 9], basalt)
    mb.add_cube("body", [-3.5, 9.0, -5.2], [7, 5, 2], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})
    mb.add_cube("body", [-8.5, 13.0, -4.0], [4, 5, 8], crimson, rotation=[0, 0, 12], pivot=[-5.5, 15.0, 0])
    mb.add_cube("body", [4.5, 13.0, -4.0], [4, 5, 8], crimson, rotation=[0, 0, -12], pivot=[5.5, 15.0, 0])

    mb.bone("head", "body", [0, 17, 0])
    mb.add_cube("head", [-4.0, 17.0, -4.0], [8, 5, 8], crimson)
    mb.add_cube("head", [-3.0, 18.5, -4.5], [6, 2, 2], magma, glow_faces={"front": (EMBER_FLAME_RAMP[4], EMBER_FLAME_RAMP[5])})
    for sx, sz, rz in [(-3.5, -1.0, -16), (0.0, -2.5, 0), (3.5, -1.0, 16), (-2.0, 2.0, -10), (2.0, 2.0, 10)]:
        mb.add_cube("head", [sx - 1.0, 22.0, sz - 1.0], [2, 4, 2], magma, rotation=[0, 0, rz], pivot=[sx, 22.0, sz], glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5]), "top": (EMBER_FLAME_RAMP[4], EMBER_FLAME_RAMP[5])})

    mb.bone("arm_left", "body", [-7.5, 14, 0])
    mb.add_cube("arm_left", [-9.5, 6, -2.0], [4, 8, 4], basalt)
    mb.add_cube("arm_left", [-10.0, 4, -2.5], [5, 3, 5], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[4])})

    mb.bone("arm_right", "body", [7.5, 14, 0])
    mb.add_cube("arm_right", [5.5, 6, -2.0], [4, 8, 4], basalt)
    mb.add_cube("arm_right", [5.0, 4, -2.5], [5, 3, 5], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[4])})

    mb.bone("leg_left", "body", [-3.0, 7, 0])
    mb.add_cube("leg_left", [-4.5, 0, -2.5], [3, 7, 5], basalt)
    mb.bone("leg_right", "body", [3.0, 7, 0])
    mb.add_cube("leg_right", [1.5, 0, -2.5], [3, 7, 5], basalt)

    mb.build_and_save("cinder_crag_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.cinder_crag.idle": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*120)*0.4", 0]},
                "arm_left": {"rotation": ["math.sin(query.anim_time*120)*4", 0, 4]},
                "arm_right": {"rotation": ["-math.sin(query.anim_time*120)*4", 0, -4]},
            }),
            "animation.cinder_crag.walk": _loop_anim({
                "leg_left": {"rotation": ["math.sin(query.anim_time*280)*28", 0, 0]},
                "leg_right": {"rotation": ["-math.sin(query.anim_time*280)*28", 0, 0]},
                "arm_left": {"rotation": ["-math.sin(query.anim_time*280)*24", 0, 6]},
                "arm_right": {"rotation": ["math.sin(query.anim_time*280)*24", 0, -6]},
            }),
            "animation.cinder_crag.sit": _loop_anim({
                "body": {"position": [0, -4, 0]},
                "leg_left": {"rotation": [-60, 0, 0]},
                "leg_right": {"rotation": [-60, 0, 0]},
            }),
            "animation.cinder_crag.attack": _once_anim(0.5, {
                "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [-95, 0, 0], "0.35": [20, 0, 0], "0.5": [0, 0, 0]}},
                "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [-95, 0, 0], "0.35": [20, 0, 0], "0.5": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "cinder_crag_evolved.animation.json", anims)


# =====================================================================
# 5. Voltphox (zaphox_evolved - sleek crouched winged lightning-cheetah)
# =====================================================================

def _paint_cheetah_spots(
    sheet: Image.Image,
    u: int,
    v: int,
    w: int,
    h: int,
    d: int,
    spot_color: Color,
    seed: int = 1,
) -> None:
    """Paint organic, staggered cheetah spots onto flanks and back."""
    faces = box_faces(u, v, w, h, d)
    for fname in ("east", "west", "top"):
        rx, ry, rw, rh = faces[fname]
        for ly in range(1, max(1, rh - 1)):
            for lx in range(1, max(1, rw - 1)):
                if ((lx * 7 + ly * 13 + seed) % 11) in (0, 3):
                    put_px(sheet, rx + lx, ry + ly, spot_color)


def _paint_paw_stripe(sheet: Image.Image, glow: Image.Image, u: int, v: int, w: int, h: int, d: int, stripe: Color) -> None:
    faces = box_faces(u, v, w, h, d)
    for fname in ("front", "east", "west"):
        rx, ry, rw, rh = faces[fname]
        if rw >= 2:
            put_px(sheet, rx + rw // 2, ry, stripe)
            put_px(glow, rx + rw // 2, ry, stripe)


def build_zaphox_evolved() -> None:
    mb = ModelBuilder("geometry.zaphox_evolved", 3.8, 2.8, 0.85)
    gold_coat = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, SUNSET_GOLD_COAT_RAMP, belly_color=SUNSET_GOLD_COAT_RAMP[5], seed=s
    )
    indigo_armor = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, STORM_INDIGO_RAMP, rivet_color=SKY_CYAN_RAMP[4], seed=s
    )
    cyan = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, SKY_CYAN_RAMP, vein_color=VOLT_YELLOW_RAMP[4], seed=s
    )
    volt = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, VOLT_YELLOW_RAMP, vein_color=SKY_CYAN_RAMP[5], seed=s
    )
    ivory = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, CLOUD_IVORY_RAMP, belly_color=CLOUD_IVORY_RAMP[5], seed=s
    )

    elec_pal = {
        "d": STORM_INDIGO_RAMP[0],
        "i": STORM_INDIGO_RAMP[2],
        "I": STORM_INDIGO_RAMP[4],
        "g": SUNSET_GOLD_COAT_RAMP[3],
        "G": SUNSET_GOLD_COAT_RAMP[5],
        "p": (244, 198, 178, 255),  # warm soft inner elephant ear
        "y": VOLT_YELLOW_RAMP[3],
        "Y": VOLT_YELLOW_RAMP[5],
        "c": SKY_CYAN_RAMP[3],
        "C": SKY_CYAN_RAMP[5],
        "w": (245, 254, 255, 255),
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 9.0, -2.5])

    # 2-segment tapered feline torso: deep forward-pitched ribcage + storm-indigo collar
    bu, bv, bw, bh, bd = mb.add_cube(
        "body", [-2.5, 7.0, -5.5], [5, 5, 6], gold_coat,
        rotation=[8, 0, 0], pivot=[0, 9.5, -2.5],
    )
    _paint_cheetah_spots(mb.sheet, bu, bv, bw, bh, bd, STORM_INDIGO_RAMP[0], seed=3)
    mb.add_cube(
        "body", [-3.0, 8.8, -5.8], [6, 3, 4], indigo_armor,
        rotation=[10, 0, 0], pivot=[0, 10.0, -3.8],
    )

    # Slender tucked cheetah waist / hindquarters
    mb.bone("waist", "body", [0, 9.5, 0.2])
    wu, wv, ww, wh, wd = mb.add_cube(
        "waist", [-2.0, 7.8, 0.0], [4, 4, 6], gold_coat,
        rotation=[-6, 0, 0], pivot=[0, 9.8, 0.5],
    )
    _paint_cheetah_spots(mb.sheet, wu, wv, ww, wh, wd, STORM_INDIGO_RAMP[0], seed=11)

    # Forward-reaching cheetah neck + expressive Zaphox head
    mb.bone("neck", "body", [0, 10.5, -4.8])
    mb.add_cube(
        "neck", [-1.5, 9.8, -8.2], [3, 3, 4], gold_coat,
        rotation=[28, 0, 0], pivot=[0, 10.5, -5.2],
    )

    mb.bone("head", "neck", [0, 12.2, -7.8])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-3.0, 11.2, -12.5], [6, 5, 5], gold_coat)
    hfront = box_faces(hu, hv, hw, hh, hd)["front"]
    _paint_expressive_eyes(
        mb.sheet, mb.glow, hfront,
        iris_color=SKY_CYAN_RAMP[4],
        pupil_color=(16, 16, 40, 255),
        brow_color=STORM_INDIGO_RAMP[0],
        eye_y_offset=1,
        forehead_gem=SKY_CYAN_RAMP[5],
    )
    # Iconic cheetah tear-marks running down from eyes to muzzle
    fx, fy, fw, _fh = hfront
    put_px(mb.sheet, fx + 1, fy + 3, STORM_INDIGO_RAMP[0])
    put_px(mb.sheet, fx + 1, fy + 4, STORM_INDIGO_RAMP[0])
    put_px(mb.sheet, fx + fw - 2, fy + 3, STORM_INDIGO_RAMP[0])
    put_px(mb.sheet, fx + fw - 2, fy + 4, STORM_INDIGO_RAMP[0])

    # Compact low snout so eyes stay 100% uncovered
    su, sv, sw, sh, sd = mb.add_cube("head", [-1.5, 11.0, -14.3], [3, 2, 2], gold_coat)
    _paint_snout_nose(mb.sheet, box_faces(su, sv, sw, sh, sd)["front"], STORM_INDIGO_RAMP[0])

    # Longer S-curving trumpeting elephant trunk with subtle crease lines + plasma tip
    mb.bone("trunk_base", "head", [0, 11.8, -14.2], rotation=[22, 0, 0])
    tb_u, tb_v, tb_w, tb_h, tb_d = mb.add_cube("trunk_base", [-1.0, 10.6, -17.0], [2, 2, 3], gold_coat)
    tb_top = box_faces(tb_u, tb_v, tb_w, tb_h, tb_d)["top"]
    put_px(mb.sheet, tb_top[0], tb_top[1] + 1, SUNSET_GOLD_COAT_RAMP[1])
    put_px(mb.sheet, tb_top[0] + 1, tb_top[1] + 1, SUNSET_GOLD_COAT_RAMP[1])

    mb.bone("trunk_mid", "trunk_base", [0, 11.2, -16.8], rotation=[-36, 0, 0])
    tm_u, tm_v, tm_w, tm_h, tm_d = mb.add_cube("trunk_mid", [-1.0, 10.2, -19.5], [2, 2, 3], gold_coat)
    tm_top = box_faces(tm_u, tm_v, tm_w, tm_h, tm_d)["top"]
    put_px(mb.sheet, tm_top[0], tm_top[1] + 1, SUNSET_GOLD_COAT_RAMP[1])
    put_px(mb.sheet, tm_top[0] + 1, tm_top[1] + 1, SUNSET_GOLD_COAT_RAMP[1])

    mb.bone("trunk_tip", "trunk_mid", [0, 10.8, -19.2], rotation=[-48, 0, 0])
    mb.add_cube(
        "trunk_tip", [-1.0, 9.8, -22.0], [2, 2, 3], gold_coat,
        glow_faces={
            "front": (SKY_CYAN_RAMP[4], SKY_CYAN_RAMP[5]),
            "top": (VOLT_YELLOW_RAMP[4], SKY_CYAN_RAMP[5]),
            "east": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5]),
            "west": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5]),
        },
    )

    # Prominent 2-segment sweeping curved ivory tusks framing the trunk
    mb.bone("tusk_left", "head", [1.6, 11.2, -12.6], rotation=[-12, -18, 0])
    mb.add_cube("tusk_left", [1.3, 10.6, -15.4], [1, 1, 3], ivory)
    mb.add_cube(
        "tusk_left", [1.6, 10.8, -18.0], [1, 1, 3], ivory,
        rotation=[-34, -20, 0], pivot=[1.8, 11.0, -15.2],
    )
    mb.bone("tusk_right", "head", [-1.6, 11.2, -12.6], rotation=[-12, 18, 0])
    mb.add_cube("tusk_right", [-2.3, 10.6, -15.4], [1, 1, 3], ivory)
    mb.add_cube(
        "tusk_right", [-2.6, 10.8, -18.0], [1, 1, 3], ivory,
        rotation=[-34, 20, 0], pivot=[-1.8, 11.0, -15.2],
    )

    # Sleek swept-back lightning crown crest (clears ears cleanly)
    mb.bone("crest_base", "head", [0, 16.0, -10.2], rotation=[-36, 0, 0])
    mb.add_cube(
        "crest_base", [-0.5, 15.8, -11.0], [1, 3, 2], volt,
        glow_faces={"front": (VOLT_YELLOW_RAMP[3], VOLT_YELLOW_RAMP[5]), "top": (VOLT_YELLOW_RAMP[4], VOLT_YELLOW_RAMP[5])},
    )
    mb.bone("crest_tip", "crest_base", [0, 18.5, -10.0])
    crest_cut = [
        "Y...Y",
        "yC.Cy",
        ".yCy.",
        "..Y..",
    ]
    mb.add_cutout("crest_tip", [-2.5, 18.0, -10.0], [5, 4, 0], crest_cut, elec_pal, glow_chars="yYcC")

    # Hybrid Elephant-Fox Ears: tall pointed fox tips + wide swept-out elephant side pinnae
    ear_cut = [
        "..Y..",
        ".iCy.",
        ".gCg.",
        "dgGgd",
        "diGid",
        "ddddd",
    ]
    elephant_flap_cut = [
        ".gggg.",
        "gpppCg",
        "gpcppg",
        "gpppGg",
        ".gppg.",
        "..gg..",
    ]
    mb.bone("ear_left", "head", [2.2, 15.8, -9.2], rotation=[-12, 14, 20])
    mb.add_cutout("ear_left", [0.6, 15.5, -9.2], [5, 6, 0], ear_cut, elec_pal, glow_chars="yYC")
    mb.add_cutout(
        "ear_left", [2.8, 10.8, -9.4], [6, 6, 0], elephant_flap_cut, elec_pal,
        glow_chars="cC", rotation=[0, -24, -8], pivot=[3.0, 13.5, -9.4],
    )
    mb.bone("ear_right", "head", [-2.2, 15.8, -9.2], rotation=[-12, -14, -20])
    mb.add_cutout("ear_right", [-5.6, 15.5, -9.2], [5, 6, 0], ear_cut, elec_pal, glow_chars="yYC")
    mb.add_cutout(
        "ear_right", [-8.8, 10.8, -9.4], [6, 6, 0], [r[::-1] for r in elephant_flap_cut], elec_pal,
        glow_chars="cC", rotation=[0, 24, 8], pivot=[-3.0, 13.5, -9.4],
    )

    # Iconic swept-back jagged Z-bolt lightning wings (zero fire colors: indigo anchor -> cyan/volt/white-hot forks)
    wing_primary_cut = [
        "...........YY.",
        ".........wwCC.",
        "........yYcc..",
        "......yyYw....",
        ".....cCCy.....",
        "...ddiCc..YY..",
        "..dIIi..wwCC..",
        ".dIi...yYcc...",
        "dIi..yyYw.....",
        "di..cCCy......",
        "d..iCc........",
        "d.............",
    ]
    wing_secondary_cut = [
        "........YY.",
        "......wwCC.",
        ".....yYcc..",
        "...yyYw....",
        "..cCCy..YY.",
        ".iCc..wwCC.",
        "dI...yYcc..",
        "d...cCC....",
        "d..........",
    ]
    mb.bone("wing_left", "body", [2.2, 11.2, -3.5], rotation=[8, -22, 26])
    mb.add_cutout("wing_left", [2.2, 10.2, -4.5], [0, 12, 14], wing_primary_cut, elec_pal, glow_chars="yYcCw")
    mb.add_cutout(
        "wing_left", [2.6, 9.8, -3.2], [0, 9, 11], wing_secondary_cut, elec_pal,
        glow_chars="yYcCw", rotation=[0, -18, 16], pivot=[2.2, 11.2, -3.5],
    )

    mb.bone("wing_right", "body", [-2.2, 11.2, -3.5], rotation=[8, 22, -26])
    mb.add_cutout("wing_right", [-2.2, 10.2, -4.5], [0, 12, 14], wing_primary_cut, elec_pal, glow_chars="yYcCw")
    mb.add_cutout(
        "wing_right", [-2.6, 9.8, -3.2], [0, 9, 11], wing_secondary_cut, elec_pal,
        glow_chars="yYcCw", rotation=[0, 18, -16], pivot=[-2.2, 11.2, -3.5],
    )

    # Digitigrade 2-segment cheetah legs (angled shoulders/thighs + swept hocks + sleek paws)
    for lname, lx in [("leg_fl", -2.8), ("leg_fr", 0.8)]:
        mb.bone(lname, "body", [lx + 1.0, 8.0, -4.0])
        u1, v1, w1, h1, d1 = mb.add_cube(
            lname, [lx, 4.2, -5.0], [2, 4, 2], gold_coat,
            rotation=[10, 0, 0], pivot=[lx + 1.0, 8.0, -4.0],
        )
        _paint_cheetah_spots(mb.sheet, u1, v1, w1, h1, d1, STORM_INDIGO_RAMP[0], seed=19)
        mb.add_cube(
            lname, [lx, 0.8, -5.2], [2, 4, 2], indigo_armor,
            rotation=[-8, 0, 0], pivot=[lx + 1.0, 4.5, -4.2],
        )
        pu, pv, pw, ph, pd = mb.add_cube(lname, [lx, 0.0, -6.2], [2, 1, 3], indigo_armor)
        _paint_paw_stripe(mb.sheet, mb.glow, pu, pv, pw, ph, pd, SKY_CYAN_RAMP[4])

    for lname, lx in [("leg_bl", -2.3), ("leg_br", 0.3)]:
        mb.bone(lname, "waist", [lx + 1.0, 8.5, 4.2])
        u1, v1, w1, h1, d1 = mb.add_cube(
            lname, [lx, 4.2, 2.8], [2, 5, 3], gold_coat,
            rotation=[-18, 0, 0], pivot=[lx + 1.0, 8.5, 4.2],
        )
        _paint_cheetah_spots(mb.sheet, u1, v1, w1, h1, d1, STORM_INDIGO_RAMP[0], seed=29)
        mb.add_cube(
            lname, [lx, 0.8, 3.8], [2, 4, 2], indigo_armor,
            rotation=[20, 0, 0], pivot=[lx + 1.0, 4.5, 4.5],
        )
        pu, pv, pw, ph, pd = mb.add_cube(lname, [lx, 0.0, 2.4], [2, 1, 3], indigo_armor)
        _paint_paw_stripe(mb.sheet, mb.glow, pu, pv, pw, ph, pd, SKY_CYAN_RAMP[4])

    # Long whip-like Z-kink lightning tail
    mb.bone("tail_base", "waist", [0, 9.5, 5.8], rotation=[-22, 0, 0])
    mb.add_cube("tail_base", [-1.0, 8.5, 5.5], [2, 2, 5], gold_coat)
    mb.bone("tail_mid", "tail_base", [0, 9.5, 10.2], rotation=[28, 0, 0])
    mb.add_cube("tail_mid", [-1.0, 8.5, 10.0], [2, 2, 5], indigo_armor)
    mb.bone("tail_bolt", "tail_mid", [0, 9.5, 14.5], rotation=[14, 0, 0])
    mb.add_cube(
        "tail_bolt", [-0.5, 9.0, 14.2], [1, 1, 3], volt,
        glow_faces={"top": (VOLT_YELLOW_RAMP[4], VOLT_YELLOW_RAMP[5]), "front": (SKY_CYAN_RAMP[4], SKY_CYAN_RAMP[5])},
    )
    tail_fin_cut = [
        ".....YY..",
        "....wCCy.",
        "...yCCy..",
        "..wCCy...",
        ".yCCy....",
        "..YY.....",
    ]
    mb.add_cutout("tail_bolt", [0.0, 7.0, 14.0], [0, 6, 9], tail_fin_cut, elec_pal, glow_chars="yYCw")

    mb.build_and_save("zaphox_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.zaphox.idle": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*120)*0.25", 0]},
                "head": {"rotation": ["math.sin(query.anim_time*120)*2.5", "math.cos(query.anim_time*90)*3", 0]},
                "trunk_mid": {"rotation": ["math.sin(query.anim_time*120)*6", 0, 0]},
                "trunk_tip": {"rotation": ["math.sin(query.anim_time*120)*10", 0, 0]},
                "wing_left": {"rotation": [0, 0, "math.sin(query.anim_time*120)*5"]},
                "wing_right": {"rotation": [0, 0, "-math.sin(query.anim_time*120)*5"]},
                "tail_base": {"rotation": [0, "math.sin(query.anim_time*160)*12", 0]},
                "tail_mid": {"rotation": [0, "math.cos(query.anim_time*160)*10", 0]},
                "tail_bolt": {"rotation": [0, "math.sin(query.anim_time*200)*12", 0]},
            }),
            "animation.zaphox.walk": _loop_anim({
                "body": {"position": [0, "math.abs(math.sin(query.anim_time*360))*0.9", 0]},
                "waist": {"rotation": ["math.sin(query.anim_time*360)*4", 0, 0]},
                "leg_fl": {"rotation": ["math.sin(query.anim_time*360)*38", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*360)*38", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*360)*38", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*360)*38", 0, 0]},
                "wing_left": {"rotation": [0, 0, "8 + math.sin(query.anim_time*360)*6"]},
                "wing_right": {"rotation": [0, 0, "-8 - math.sin(query.anim_time*360)*6"]},
                "tail_base": {"rotation": [6, "math.sin(query.anim_time*360)*14", 0]},
            }),
            "animation.zaphox.fly": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*320)*1.0", 0], "rotation": [10, 0, 0]},
                "wing_left": {"rotation": [0, 0, "math.sin(query.anim_time*480)*24"]},
                "wing_right": {"rotation": [0, 0, "-math.sin(query.anim_time*480)*24"]},
                "leg_fl": {"rotation": [28, 0, 0]},
                "leg_fr": {"rotation": [28, 0, 0]},
                "leg_bl": {"rotation": [36, 0, 0]},
                "leg_br": {"rotation": [36, 0, 0]},
                "tail_base": {"rotation": [12, "math.sin(query.anim_time*320)*10", 0]},
            }),
            "animation.zaphox.sit": _loop_anim({
                "body": {"position": [0, -4.0, 0], "rotation": [-12, 0, 0]},
                "waist": {"rotation": [-18, 0, 0]},
                "leg_bl": {"rotation": [-68, 0, 0]},
                "leg_br": {"rotation": [-68, 0, 0]},
                "wing_left": {"rotation": [0, 0, -10]},
                "wing_right": {"rotation": [0, 0, 10]},
            }),
            "animation.zaphox.attack": _once_anim(0.5, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-16, 0, 0], "0.34": [18, 0, 0], "0.5": [0, 0, 0]}},
                "trunk_mid": {"rotation": {"0.0": [0, 0, 0], "0.22": [26, 0, 0], "0.5": [0, 0, 0]}},
                "trunk_tip": {"rotation": {"0.0": [0, 0, 0], "0.22": [30, 0, 0], "0.5": [0, 0, 0]}},
                "wing_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, 26], "0.5": [0, 0, 0]}},
                "wing_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, -26], "0.5": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "zaphox_evolved.animation.json", anims)


# =====================================================================
# 6. Starweaver (peepkin_evolved) - Celestial Hovering Star-Oracle
# =====================================================================

def _paint_starweaver_eye_core(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint a detailed 5x4 celestial iris/pupil/specular eye onto main_eye front face."""
    fx, fy, fw, fh = front_rect
    cx = fx + fw // 2
    cy = fy + fh // 2
    iris_outer = PRISM_AMETHYST_RAMP[3]
    iris_inner = STARLIGHT_CRYSTAL_RAMP[4]
    pupil = (14, 10, 28, 255)
    spec = (255, 255, 255, 255)

    for dy in range(fh):
        for dx in range(fw):
            col = iris_outer if (dx == 0 or dx == fw - 1 or dy == 0 or dy == fh - 1) else iris_inner
            put_px(sheet, fx + dx, fy + dy, col)
            put_px(glow, fx + dx, fy + dy, col)

    # Vertical slit-star pupil in center
    put_px(sheet, cx, cy - 1, pupil)
    put_px(sheet, cx, cy, pupil)
    put_px(glow, cx, cy - 1, (0, 0, 0, 0))
    put_px(glow, cx, cy, (0, 0, 0, 0))
    # Specular starlight glint
    put_px(sheet, cx - 1, max(fy, cy - 1), spec)
    put_px(glow, cx - 1, max(fy, cy - 1), spec)


def _paint_eyebud_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint a 3x3 orbital star-eye onto an eyebud front face."""
    fx, fy, fw, fh = front_rect
    if fw < 3 or fh < 3:
        return
    iris = STARLIGHT_CRYSTAL_RAMP[4]
    pupil = (16, 12, 32, 255)
    spec = (255, 255, 255, 255)
    for dy in range(fh):
        for dx in range(fw):
            put_px(sheet, fx + dx, fy + dy, iris)
            put_px(glow, fx + dx, fy + dy, iris)
    put_px(sheet, fx + 1, fy + 1, pupil)
    put_px(glow, fx + 1, fy + 1, (0, 0, 0, 0))
    put_px(sheet, fx, fy, spec)
    put_px(glow, fx, fy, spec)


def build_peepkin_evolved() -> None:
    mb = ModelBuilder("geometry.peepkin_evolved", 2.8, 2.3, 0.8)
    slate_mantle = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    frost_body = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, FROST_COAT_RAMP, belly_color=FROST_COAT_RAMP[5], seed=s
    )
    amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    starlight = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )

    star_pal = {
        "d": TWILIGHT_SLATE_RAMP[0],
        "m": TWILIGHT_SLATE_RAMP[2],
        "M": TWILIGHT_SLATE_RAMP[4],
        "f": FROST_COAT_RAMP[3],
        "F": FROST_COAT_RAMP[5],
        "p": PRISM_AMETHYST_RAMP[3],
        "P": PRISM_AMETHYST_RAMP[5],
        "c": STARLIGHT_CRYSTAL_RAMP[3],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
        "g": SUNSTEEL_GOLD_RAMP[4],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 10.5, 0])

    # Tapered celestial core + twilight-slate lower robe skirt + crescent shoulder mantle
    mb.add_cube("body", [-3.5, 4.5, -3.5], [7, 4, 7], slate_mantle)
    mb.add_cube("body", [-4.5, 8.0, -4.5], [9, 7, 9], frost_body)
    mb.add_cube(
        "body", [-5.5, 11.5, -4.0], [11, 3, 8], slate_mantle,
        rotation=[6, 0, 0], pivot=[0, 13.0, 0],
    )
    # Top celestial crown gem
    mb.add_cube(
        "body", [-1.5, 15.0, -1.5], [3, 3, 3], amethyst,
        glow_faces={
            "front": (PRISM_AMETHYST_RAMP[3], STARLIGHT_CRYSTAL_RAMP[4]),
            "top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]),
        },
    )
    # Angled star-halo crown arch behind head
    halo_cut = [
        "..dCCCd..",
        ".dPgggdP.",
        "dCc...cCd",
        "dm.....md",
        "d.......d",
    ]
    mb.add_cutout("body", [-4.5, 15.5, 1.5], [9, 5, 0], halo_cut, star_pal, glow_chars="CcPg")

    # Recessed 3D central eye socket + glowing star-eye core + animated eyelids
    mb.bone("main_eye", "body", [0, 11.5, -4.5])
    mb.add_cube("main_eye", [-3.5, 8.5, -5.0], [7, 6, 1], slate_mantle)
    eu, ev, ew, eh, ed = mb.add_cube("main_eye", [-2.5, 9.5, -5.3], [5, 4, 1], starlight)
    _paint_starweaver_eye_core(mb.sheet, mb.glow, box_faces(eu, ev, ew, eh, ed)["front"])

    mb.bone("eyelid_top", "body", [0, 14.5, -5.2])
    mb.add_cube("eyelid_top", [-3.5, 14.0, -5.5], [7, 1, 1], slate_mantle)
    brow_cut = [
        "d.....d",
        "dmgggmd",
    ]
    mb.add_cutout("eyelid_top", [-3.5, 14.6, -5.6], [7, 2, 0], brow_cut, star_pal, glow_chars="g")

    mb.bone("eyelid_bottom", "body", [0, 8.5, -5.2])
    mb.add_cube("eyelid_bottom", [-3.5, 8.0, -5.5], [7, 1, 1], slate_mantle)

    # Twin arched celestial eyebud stalks + orbital star-eyes
    tuft_cut = [
        ".C.",
        "gPg",
    ]
    mb.bone("eyebud_left", "body", [3.2, 14.5, -0.5], rotation=[0, 0, 18])
    mb.add_cube("eyebud_left", [2.7, 14.2, -1.0], [1, 4, 1], slate_mantle)
    lu, lv, lw, lh, ld = mb.add_cube("eyebud_left", [1.7, 18.0, -2.0], [3, 3, 3], starlight)
    _paint_eyebud_face(mb.sheet, mb.glow, box_faces(lu, lv, lw, lh, ld)["front"])
    mb.add_cutout("eyebud_left", [1.7, 20.8, -0.5], [3, 2, 0], tuft_cut, star_pal, glow_chars="CPg")

    mb.bone("eyebud_right", "body", [-3.2, 14.5, -0.5], rotation=[0, 0, -18])
    mb.add_cube("eyebud_right", [-3.7, 14.2, -1.0], [1, 4, 1], slate_mantle)
    ru, rv, rw, rh, rd = mb.add_cube("eyebud_right", [-4.7, 18.0, -2.0], [3, 3, 3], starlight)
    _paint_eyebud_face(mb.sheet, mb.glow, box_faces(ru, rv, rw, rh, rd)["front"])
    mb.add_cutout("eyebud_right", [-4.7, 20.8, -0.5], [3, 2, 0], tuft_cut, star_pal, glow_chars="CPg")

    # Swept multi-layered feathered star-plume ear-wings
    ear_wing_cut = [
        "....CC.",
        "..mPCf.",
        ".dMPf..",
        "dMMfC..",
        "dmfP...",
        "d......",
    ]
    mb.bone("ear_wing_left", "body", [5.0, 12.5, 0.0], rotation=[0, -14, 16])
    mb.add_cube("ear_wing_left", [4.8, 11.5, -1.0], [2, 2, 2], slate_mantle)
    mb.add_cutout("ear_wing_left", [6.2, 10.5, 0.0], [7, 6, 0], ear_wing_cut, star_pal, glow_chars="CP")

    mb.bone("ear_wing_right", "body", [-5.0, 12.5, 0.0], rotation=[0, 14, -16])
    mb.add_cube("ear_wing_right", [-6.8, 11.5, -1.0], [2, 2, 2], slate_mantle)
    mb.add_cutout(
        "ear_wing_right", [-13.2, 10.5, 0.0], [7, 6, 0],
        [r[::-1] for r in ear_wing_cut], star_pal, glow_chars="CP",
    )

    # Articulated hanging star-lantern pendulum tail with glowing eye core
    mb.bone("tail_eye", "body", [0, 6.5, 4.0], rotation=[16, 0, 0])
    mb.add_cube("tail_eye", [-0.5, 4.0, 3.8], [1, 3, 1], slate_mantle)
    tu, tv, tw, th, td = mb.add_cube(
        "tail_eye", [-1.5, 1.0, 2.8], [3, 3, 3], amethyst,
        glow_faces={
            "front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]),
            "back": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]),
        },
    )
    _paint_eyebud_face(mb.sheet, mb.glow, box_faces(tu, tv, tw, th, td)["back"])

    mb.build_and_save("peepkin_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.peepkin.idle": _loop_anim({
                "body": {"position": [0, "1.2 + math.sin(query.anim_time*140)*0.8", 0], "rotation": [0, 0, "math.sin(query.anim_time*140)*2"]},
                "eyebud_left": {"rotation": ["math.sin(query.anim_time*140)*6", 0, "18 + math.cos(query.anim_time*140)*5"]},
                "eyebud_right": {"rotation": ["-math.sin(query.anim_time*140)*6", 0, "-18 - math.cos(query.anim_time*140)*5"]},
                "ear_wing_left": {"rotation": [0, -14, "16 + math.sin(query.anim_time*220)*12"]},
                "ear_wing_right": {"rotation": [0, 14, "-16 - math.sin(query.anim_time*220)*12"]},
                "tail_eye": {"rotation": [16, "math.sin(query.anim_time*140)*14", 0]},
            }),
            "animation.peepkin.walk": _loop_anim({
                "body": {"position": [0, "1.6 + math.abs(math.sin(query.anim_time*360))*1.0", 0], "rotation": [10, 0, 0]},
                "ear_wing_left": {"rotation": [0, -10, "14 + math.sin(query.anim_time*480)*20"]},
                "ear_wing_right": {"rotation": [0, 10, "-14 - math.sin(query.anim_time*480)*20"]},
                "tail_eye": {"rotation": [26, "math.sin(query.anim_time*360)*16", 0]},
            }),
            "animation.peepkin.sit": _loop_anim({
                "body": {"position": [0, -2.5, 0], "rotation": [-6, 0, 0]},
                "eyebud_left": {"rotation": [0, 0, 10]},
                "eyebud_right": {"rotation": [0, 0, -10]},
                "ear_wing_left": {"rotation": [0, -8, 6]},
                "ear_wing_right": {"rotation": [0, 8, -6]},
            }),
            "animation.peepkin.attack": _once_anim(0.55, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-14, 0, 0], "0.36": [18, 0, 0], "0.55": [0, 0, 0]}},
                "ear_wing_left": {"rotation": {"0.0": [0, -14, 16], "0.22": [0, -14, 38], "0.55": [0, -14, 16]}},
                "ear_wing_right": {"rotation": {"0.0": [0, 14, -16], "0.22": [0, 14, -38], "0.55": [0, 14, -16]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "peepkin_evolved.animation.json", anims)


# =====================================================================
# 7. Solarchon (sunbeam_evolved) - Legendary Sunsteel Seraph-Colossus
# =====================================================================

def _paint_solarchon_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Sunbeam's iconic smiling orange round sun-face with expressive 2x2 eyes."""
    fx, fy, fw, fh = front_rect
    # Warm sun-face eyes + smile (fw=9, fh=7)
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=EMBER_FLAME_RAMP[4],
        pupil_color=(36, 14, 8, 255),
        brow_color=SUNSTEEL_GOLD_RAMP[0],
        eye_y_offset=2,
        forehead_gem=EMBER_FLAME_RAMP[5],
    )
    # Warm heroic smile across lower face
    smile_y = fy + fh - 2
    smile_col = (52, 20, 8, 255)
    cx = fx + fw // 2
    for dx in (-2, -1, 0, 1, 2):
        sy = smile_y - (1 if abs(dx) == 2 else 0)
        put_px(sheet, cx + dx, sy, smile_col)


def build_sunbeam_evolved() -> None:
    mb = ModelBuilder("geometry.sunbeam_evolved", 4.4, 3.2, 1.45)
    obsidian_trim = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, rivet_color=SUNSTEEL_GOLD_RAMP[4], seed=s
    )
    sunsteel_gold = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, rivet_color=EMBER_FLAME_RAMP[5], seed=s
    )
    ember_core = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, EMBER_FLAME_RAMP, vein_color=SUNSTEEL_GOLD_RAMP[5], seed=s
    )

    solar_pal = {
        "o": VOLCANIC_OBSIDIAN_RAMP[0],
        "O": VOLCANIC_OBSIDIAN_RAMP[2],
        "g": SUNSTEEL_GOLD_RAMP[2],
        "G": SUNSTEEL_GOLD_RAMP[4],
        "y": SUNSTEEL_GOLD_RAMP[5],
        "r": EMBER_FLAME_RAMP[2],
        "a": EMBER_FLAME_RAMP[3],
        "A": EMBER_FLAME_RAMP[4],
        "w": EMBER_FLAME_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 12.0, 0])

    # Tapered obsidian waist + broad sculpted Sunsteel cuirass
    mb.add_cube("body", [-4.0, 9.0, -3.0], [8, 4, 6], obsidian_trim)
    mb.add_cube("body", [-5.5, 13.0, -3.5], [11, 8, 7], sunsteel_gold)

    # Recessed 3D solar chest core
    mb.add_cube("body", [-3.0, 14.5, -4.1], [6, 5, 1], obsidian_trim)
    mb.add_cube(
        "body", [-2.0, 15.5, -4.4], [4, 3, 1], ember_core,
        glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])},
    )

    # Beveled Sunsteel shoulder pauldrons
    mb.add_cube(
        "body", [5.0, 17.5, -2.5], [3, 4, 5], obsidian_trim,
        rotation=[0, 0, -14], pivot=[5.5, 19.5, 0],
    )
    mb.add_cube(
        "body", [-8.0, 17.5, -2.5], [3, 4, 5], obsidian_trim,
        rotation=[0, 0, 14], pivot=[-5.5, 19.5, 0],
    )

    # Iconic long front flame-streamer banner hanging down the chest (from kid drawing)
    streamer_cut = [
        "oGGGo",
        "oAwAo",
        "oawao",
        ".oAo.",
        ".oao.",
        ".oro.",
        "..A..",
        "..a..",
        "..w..",
        "..a..",
    ]
    mb.add_cutout("body", [-2.5, 4.5, -4.6], [5, 10, 0], streamer_cut, solar_pal, glow_chars="aAw")

    # Neck + Sculpted golden-orange smiling sun-head + 3D sunburst ray-crown
    mb.bone("neck", "body", [0, 21.0, 0])
    mb.add_cube("neck", [-2.5, 20.5, -2.5], [5, 2, 5], obsidian_trim)

    mb.bone("head", "neck", [0, 22.5, 0])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-4.5, 22.0, -4.0], [9, 7, 8], sunsteel_gold)
    _paint_solarchon_face(mb.sheet, mb.glow, box_faces(hu, hv, hw, hh, hd)["front"])

    sunburst_cut = [
        ".......w.......",
        "..w...yAy...w..",
        "..yG.gAwAg.Gy..",
        "...oGoooooGo...",
        "w..o.......o..w",
        "yAo.........oAy",
        "...o.......o...",
        "..oG.......Go..",
        ".yA.........Ay.",
        "w.............w",
    ]
    mb.add_cutout("head", [-7.5, 21.5, 0.5], [15, 10, 0], sunburst_cut, solar_pal, glow_chars="Aw")

    # Dramatic 2-tier bladed spiky solar wings (4 articulated wings + tips)
    upper_wing_cut = [
        "....wAA.",
        "..yAGGo.",
        ".aAGoo..",
        "oGGoo...",
        "oooo....",
        "oo......",
    ]
    upper_tip_cut = [
        ".....ww.",
        "...wAAy.",
        ".yAGGo..",
        "aAGoo...",
        "oo......",
    ]
    lower_wing_cut = [
        "...wAA.",
        ".yAGGo.",
        "oGGoo..",
        "oooo...",
        "oo.....",
    ]
    lower_tip_cut = [
        "....ww.",
        "..wAAy.",
        "yAGGo..",
        "oo.....",
    ]

    mb.bone("wing_left_upper", "body", [5.5, 19.5, 1.5])
    mb.add_cutout("wing_left_upper", [5.5, 17.5, 1.5], [8, 6, 0], upper_wing_cut, solar_pal, glow_chars="aAw")
    mb.bone("wing_left_upper_tip", "wing_left_upper", [13.0, 21.5, 1.5])
    mb.add_cutout("wing_left_upper_tip", [13.0, 20.0, 1.5], [8, 5, 0], upper_tip_cut, solar_pal, glow_chars="aAw")

    mb.bone("wing_right_upper", "body", [-5.5, 19.5, 1.5])
    mb.add_cutout("wing_right_upper", [-13.5, 17.5, 1.5], [8, 6, 0], [r[::-1] for r in upper_wing_cut], solar_pal, glow_chars="aAw")
    mb.bone("wing_right_upper_tip", "wing_right_upper", [-13.0, 21.5, 1.5])
    mb.add_cutout("wing_right_upper_tip", [-21.0, 20.0, 1.5], [8, 5, 0], [r[::-1] for r in upper_tip_cut], solar_pal, glow_chars="aAw")

    mb.bone("wing_left_lower", "body", [5.0, 15.5, 2.0])
    mb.add_cutout("wing_left_lower", [5.0, 13.5, 2.0], [7, 5, 0], lower_wing_cut, solar_pal, glow_chars="aAw")
    mb.bone("wing_left_lower_tip", "wing_left_lower", [11.5, 16.5, 2.0])
    mb.add_cutout("wing_left_lower_tip", [11.5, 15.0, 2.0], [7, 4, 0], lower_tip_cut, solar_pal, glow_chars="aAw")

    mb.bone("wing_right_lower", "body", [-5.0, 15.5, 2.0])
    mb.add_cutout("wing_right_lower", [-12.0, 13.5, 2.0], [7, 5, 0], [r[::-1] for r in lower_wing_cut], solar_pal, glow_chars="aAw")
    mb.bone("wing_right_lower_tip", "wing_right_lower", [-11.5, 16.5, 2.0])
    mb.add_cutout("wing_right_lower_tip", [-18.5, 15.0, 2.0], [7, 4, 0], [r[::-1] for r in lower_tip_cut], solar_pal, glow_chars="aAw")

    # Armored Sunsteel greave legs with flared sun-anklets
    mb.bone("leg_left", "body", [2.5, 9.5, 0])
    mb.add_cube("leg_left", [1.0, 2.0, -1.5], [3, 7, 3], obsidian_trim)
    mb.add_cube("leg_left", [0.5, 0.0, -2.5], [4, 2, 5], sunsteel_gold)

    mb.bone("leg_right", "body", [-2.5, 9.5, 0])
    mb.add_cube("leg_right", [-4.0, 2.0, -1.5], [3, 7, 3], obsidian_trim)
    mb.add_cube("leg_right", [-4.5, 0.0, -2.5], [4, 2, 5], sunsteel_gold)

    mb.build_and_save("sunbeam_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.sunbeam.idle": _loop_anim({
                "root": {"position": [0, "1.5 + math.sin(query.anim_time*150)*0.8", 0]},
                "head": {"rotation": ["math.sin(query.anim_time*150)*2", 0, "math.cos(query.anim_time*150)*2"]},
                "wing_left_upper": {"rotation": [0, "math.sin(query.anim_time*150)*6", "-math.sin(query.anim_time*150)*6"]},
                "wing_left_upper_tip": {"rotation": [0, "math.sin(query.anim_time*150)*6", "-math.sin(query.anim_time*150)*8"]},
                "wing_right_upper": {"rotation": [0, "-math.sin(query.anim_time*150)*6", "math.sin(query.anim_time*150)*6"]},
                "wing_right_upper_tip": {"rotation": [0, "-math.sin(query.anim_time*150)*6", "math.sin(query.anim_time*150)*8"]},
                "wing_left_lower": {"rotation": [0, "math.sin(query.anim_time*150)*8", "-math.sin(query.anim_time*150)*4"]},
                "wing_left_lower_tip": {"rotation": [0, "math.sin(query.anim_time*150)*6", "-math.sin(query.anim_time*150)*6"]},
                "wing_right_lower": {"rotation": [0, "-math.sin(query.anim_time*150)*8", "math.sin(query.anim_time*150)*4"]},
                "wing_right_lower_tip": {"rotation": [0, "-math.sin(query.anim_time*150)*6", "math.sin(query.anim_time*150)*6"]},
                "leg_left": {"rotation": ["10 + math.sin(query.anim_time*150)*4", 0, 6]},
                "leg_right": {"rotation": ["10 - math.sin(query.anim_time*150)*4", 0, -6]},
            }),
            "animation.sunbeam.walk": _loop_anim({
                "root": {"position": [0, "2.0 + math.abs(math.sin(query.anim_time*360))*0.9", 0]},
                "body": {"rotation": [10, 0, 0]},
                "head": {"rotation": [-8, 0, 0]},
                "wing_left_upper": {"rotation": [0, "16 + math.sin(query.anim_time*360)*10", "-8 - math.sin(query.anim_time*360)*8"]},
                "wing_left_upper_tip": {"rotation": [0, "10 + math.sin(query.anim_time*360)*8", "-8 - math.sin(query.anim_time*360)*8"]},
                "wing_right_upper": {"rotation": [0, "-16 - math.sin(query.anim_time*360)*10", "8 + math.sin(query.anim_time*360)*8"]},
                "wing_right_upper_tip": {"rotation": [0, "-10 - math.sin(query.anim_time*360)*8", "8 + math.sin(query.anim_time*360)*8"]},
                "wing_left_lower": {"rotation": [0, "20 + math.sin(query.anim_time*360)*8", -4]},
                "wing_right_lower": {"rotation": [0, "-20 - math.sin(query.anim_time*360)*8", 4]},
                "leg_left": {"rotation": ["20 + math.sin(query.anim_time*360)*10", 0, 6]},
                "leg_right": {"rotation": ["20 - math.sin(query.anim_time*360)*10", 0, -6]},
            }),
            "animation.sunbeam.sit": _loop_anim({
                "root": {"position": [0, -4.5, 0]},
                "head": {"rotation": [6, 0, 0]},
                "wing_left_upper": {"rotation": [0, 12, 22]},
                "wing_left_upper_tip": {"rotation": [0, 0, 14]},
                "wing_right_upper": {"rotation": [0, -12, -22]},
                "wing_right_upper_tip": {"rotation": [0, 0, -14]},
                "wing_left_lower": {"rotation": [0, 16, 16]},
                "wing_right_lower": {"rotation": [0, -16, -16]},
                "leg_left": {"rotation": [-74, 10, 8]},
                "leg_right": {"rotation": [-74, -10, -8]},
            }),
            "animation.sunbeam.attack": _once_anim(0.75, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.2": [-12, 0, 0], "0.4": [14, 0, 0], "0.75": [0, 0, 0]}},
                "wing_left_upper": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 28, -18], "0.4": [0, -28, 10], "0.75": [0, 0, 0]}},
                "wing_right_upper": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, -28, 18], "0.4": [0, 28, -10], "0.75": [0, 0, 0]}},
                "wing_left_lower": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 24, -10], "0.4": [0, -24, 8], "0.75": [0, 0, 0]}},
                "wing_right_lower": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, -24, 10], "0.4": [0, 24, -8], "0.75": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "sunbeam_evolved.animation.json", anims)


# =====================================================================
# 8. Stargazer (blinky_evolved) - Hovering Eye Realm Astral Orb Guardian
# =====================================================================

def _paint_stargazer_eye(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint a 5x5 cosmic Eye-Realm iris, vertical slit pupil, and specular glint."""
    fx, fy, fw, fh = front_rect
    cx = fx + fw // 2
    cy = fy + fh // 2
    outer = PRISM_AMETHYST_RAMP[3]
    mid = PRISM_AMETHYST_RAMP[4]
    inner = STARLIGHT_CRYSTAL_RAMP[4]
    pupil = (14, 8, 28, 255)
    spec = (255, 255, 255, 255)

    for dy in range(fh):
        for dx in range(fw):
            dist = abs(dx - fw // 2) + abs(dy - fh // 2)
            col = outer if dist >= 3 else (mid if dist == 2 else inner)
            put_px(sheet, fx + dx, fy + dy, col)
            put_px(glow, fx + dx, fy + dy, col)

    for dy in (-1, 0, 1):
        put_px(sheet, cx, cy + dy, pupil)
        put_px(glow, cx, cy + dy, (0, 0, 0, 0))
    put_px(sheet, cx - 1, cy - 1, spec)
    put_px(glow, cx - 1, cy - 1, spec)


def build_blinky_evolved() -> None:
    mb = ModelBuilder("geometry.blinky_evolved", 2.8, 2.4, 0.95)
    obsidian_shell = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, rivet_color=PRISM_AMETHYST_RAMP[4], seed=s
    )
    slate_armor = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    gold_trim = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[5], seed=s
    )
    amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    cyan = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=PRISM_AMETHYST_RAMP[5], seed=s
    )

    astral_pal = {
        "o": VOLCANIC_OBSIDIAN_RAMP[0],
        "s": TWILIGHT_SLATE_RAMP[2],
        "g": SUNSTEEL_GOLD_RAMP[3],
        "G": SUNSTEEL_GOLD_RAMP[5],
        "p": PRISM_AMETHYST_RAMP[3],
        "P": PRISM_AMETHYST_RAMP[5],
        "c": STARLIGHT_CRYSTAL_RAMP[4],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 12.0, 0])

    # Sculpted layered orb shell
    mb.add_cube("body", [-4.0, 8.0, -4.0], [8, 8, 8], obsidian_shell)
    mb.add_cube("body", [-5.0, 14.5, -5.0], [10, 2, 10], slate_armor)
    mb.add_cube("body", [-5.0, 6.5, -5.0], [10, 2, 10], slate_armor)
    mb.add_cube("body", [3.8, 9.0, -4.0], [2, 6, 8], slate_armor)
    mb.add_cube("body", [-5.8, 9.0, -4.0], [2, 6, 8], slate_armor)

    # Recessed 3D ocular frame + glowing cosmic eye
    mb.add_cube("body", [-3.5, 9.0, -4.6], [7, 6, 1], gold_trim)
    eu, ev, ew, eh, ed = mb.add_cube("body", [-2.5, 9.5, -4.9], [5, 5, 1], amethyst)
    _paint_stargazer_eye(mb.sheet, mb.glow, box_faces(eu, ev, ew, eh, ed)["front"])

    # Armored eyelids with gold brow trim
    mb.bone("eyelid_top", "body", [0, 15.0, -4.8])
    mb.add_cube("eyelid_top", [-3.5, 14.5, -5.1], [7, 1, 1], gold_trim)
    mb.bone("eyelid_bottom", "body", [0, 9.0, -4.8])
    mb.add_cube("eyelid_bottom", [-3.5, 8.5, -5.1], [7, 1, 1], gold_trim)

    # Angled 4-sided 3D astrolabe halo ring framing the orb
    mb.bone("halo_ring", "body", [0, 12.0, 0], rotation=[18, 0, -14])
    mb.add_cube(
        "halo_ring", [-6.5, 17.5, -0.5], [13, 1, 1], gold_trim,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "halo_ring", [-6.5, 5.5, -0.5], [13, 1, 1], gold_trim,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube("halo_ring", [6.0, 6.0, -0.5], [1, 12, 1], gold_trim)
    mb.add_cube("halo_ring", [-7.0, 6.0, -0.5], [1, 12, 1], gold_trim)
    halo_node_cut = [
        ".C.",
        "gPg",
        ".C.",
    ]
    mb.add_cutout("halo_ring", [-1.5, 18.0, -0.5], [3, 3, 0], halo_node_cut, astral_pal, glow_chars="CP")

    # Flanking faceted amethyst/cyan crystal prisms
    mb.bone("prism_left", "body", [7.5, 13.0, 0])
    mb.add_cube(
        "prism_left", [7.0, 10.5, -1.0], [2, 5, 2], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[3], STARLIGHT_CRYSTAL_RAMP[4]), "top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("prism_right", "body", [-7.5, 13.0, 0])
    mb.add_cube(
        "prism_right", [-9.0, 10.5, -1.0], [2, 5, 2], cyan,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5]), "top": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # 3 trailing tapered arcane energy tendrils beneath the orb
    mb.bone("tendril_center", "body", [0, 6.5, 0])
    mb.add_cube(
        "tendril_center", [-1.0, 2.0, -1.0], [2, 5, 2], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[3], STARLIGHT_CRYSTAL_RAMP[4]), "bottom": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("tendril_left", "body", [3.0, 6.5, 1.0], rotation=[8, 0, -10])
    mb.add_cube(
        "tendril_left", [2.5, 2.5, 0.5], [1, 4, 1], cyan,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("tendril_right", "body", [-3.0, 6.5, 1.0], rotation=[8, 0, 10])
    mb.add_cube(
        "tendril_right", [-3.5, 2.5, 0.5], [1, 4, 1], cyan,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    mb.build_and_save("blinky_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.blinky.idle": _loop_anim({
                "body": {"position": [0, "1.2 + math.sin(query.anim_time*140)*0.8", 0]},
                "halo_ring": {"rotation": ["18 + math.sin(query.anim_time*120)*4", "query.anim_time*36", -14]},
                "prism_left": {"position": [0, "math.sin(query.anim_time*180)*0.7", 0], "rotation": [0, "query.anim_time*45", 0]},
                "prism_right": {"position": [0, "-math.sin(query.anim_time*180)*0.7", 0], "rotation": [0, "-query.anim_time*45", 0]},
                "tendril_center": {"rotation": ["math.sin(query.anim_time*140)*10", 0, 0]},
                "tendril_left": {"rotation": ["8 + math.cos(query.anim_time*140)*10", 0, -10]},
                "tendril_right": {"rotation": ["8 - math.cos(query.anim_time*140)*10", 0, 10]},
            }),
            "animation.blinky.walk": _loop_anim({
                "body": {"position": [0, "1.5 + math.abs(math.sin(query.anim_time*360))*0.9", 0], "rotation": [10, 0, 0]},
                "halo_ring": {"rotation": [24, "query.anim_time*72", -14]},
                "prism_left": {"position": [0, "math.sin(query.anim_time*360)*0.8", 0]},
                "prism_right": {"position": [0, "-math.sin(query.anim_time*360)*0.8", 0]},
                "tendril_center": {"rotation": [22, 0, 0]},
            }),
            "animation.blinky.sit": _loop_anim({
                "body": {"position": [0, -3.5, 0]},
                "halo_ring": {"rotation": [6, 0, 0]},
                "prism_left": {"position": [0, -1.5, 0]},
                "prism_right": {"position": [0, -1.5, 0]},
            }),
            "animation.blinky.attack": _once_anim(0.55, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-14, 0, 0], "0.35": [16, 0, 0], "0.55": [0, 0, 0]}},
                "halo_ring": {"rotation": {"0.0": [18, 0, -14], "0.25": [30, 90, 0], "0.55": [18, 180, -14]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "blinky_evolved.animation.json", anims)


# =====================================================================
# 9. Tidebloom (viner_evolved) - Botanical-Tidal Lotus Sentinel
# =====================================================================

def _paint_tidebloom_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Viner's water-core blossom face with bright cyan eyes and cheerful sprout smile."""
    fx, fy, fw, fh = front_rect
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(10, 24, 38, 255),
        brow_color=CANOPY_EMERALD_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )
    smile_y = fy + fh - 2
    smile_col = (12, 42, 44, 255)
    cx = fx + fw // 2
    for dx in (-1, 0, 1):
        put_px(sheet, cx + dx, smile_y, smile_col)


def build_viner_evolved() -> None:
    mb = ModelBuilder("geometry.viner_evolved", 2.8, 2.3, 0.9)
    emerald_vine = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, CANOPY_EMERALD_RAMP, belly_color=STARLIGHT_CRYSTAL_RAMP[2], seed=s
    )
    slate_bark = lambda img, u, v, w, h, d, s: paint_weathered_stone(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, crack_color=CANOPY_EMERALD_RAMP[2], seed=s
    )
    water_core = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )
    gold_petal = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[5], seed=s
    )

    bloom_pal = {
        "d": CANOPY_EMERALD_RAMP[0],
        "e": CANOPY_EMERALD_RAMP[2],
        "E": CANOPY_EMERALD_RAMP[4],
        "c": STARLIGHT_CRYSTAL_RAMP[3],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
        "g": SUNSTEEL_GOLD_RAMP[3],
        "G": SUNSTEEL_GOLD_RAMP[4],
        "y": SUNSTEEL_GOLD_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])

    # Grounded root hub + 4 splayed articulated root-feet
    mb.bone("root_base", "root", [0, 1.0, 0])
    mb.add_cube("root_base", [-2.5, 0.0, -2.5], [5, 2, 5], slate_bark)

    for rname, orig, piv, rot in [
        ("root_fl", [1.5, 0.0, -5.0], [2.2, 1.0, -1.8], [0, -30, 0]),
        ("root_fr", [-3.5, 0.0, -5.0], [-2.2, 1.0, -1.8], [0, 30, 0]),
        ("root_bl", [1.5, 0.0, 1.0], [2.2, 1.0, 1.8], [0, 30, 0]),
        ("root_br", [-3.5, 0.0, 1.0], [-2.2, 1.0, 1.8], [0, -30, 0]),
    ]:
        mb.bone(rname, "root_base", piv, rotation=rot)
        mb.add_cube(rname, orig, [2, 2, 4], emerald_vine)

    # Tapered 2-segment vine stalk + upper calyx + leafy sepal collar
    mb.bone("stem", "root_base", [0, 2.0, 0])
    mb.add_cube("stem", [-2.0, 2.0, -2.0], [4, 7, 4], emerald_vine)
    mb.add_cube("stem", [-3.0, 8.5, -3.0], [6, 3, 6], slate_bark)

    # Articulated long hooked teal vine arms
    hook_cut = [
        "..CC.",
        ".cCC.",
        "deCc.",
        "dEe..",
        "d....",
    ]
    mb.bone("arm_left", "stem", [2.5, 8.5, 0], rotation=[0, 0, -10])
    mb.add_cube("arm_left", [2.5, 7.5, -1.0], [5, 2, 2], emerald_vine)
    mb.bone("arm_left_hook", "arm_left", [7.5, 8.5, 0], rotation=[0, 24, 14])
    mb.add_cube("arm_left_hook", [7.5, 7.5, -1.0], [4, 2, 2], emerald_vine)
    mb.add_cutout("arm_left_hook", [10.5, 7.0, 0.0], [5, 5, 0], hook_cut, bloom_pal, glow_chars="cC")

    mb.bone("arm_right", "stem", [-2.5, 8.5, 0], rotation=[0, 0, 10])
    mb.add_cube("arm_right", [-7.5, 7.5, -1.0], [5, 2, 2], emerald_vine)
    mb.bone("arm_right_hook", "arm_right", [-7.5, 8.5, 0], rotation=[0, -24, -14])
    mb.add_cube("arm_right_hook", [-11.5, 7.5, -1.0], [4, 2, 2], emerald_vine)
    mb.add_cutout("arm_right_hook", [-15.5, 7.0, 0.0], [5, 5, 0], [r[::-1] for r in hook_cut], bloom_pal, glow_chars="cC")

    # Water-core blossom head ringed with yellow-and-teal flower petals
    mb.bone("head", "stem", [0, 11.5, 0])
    hu, hv, hw, hh, hd = mb.add_cube("head", [-3.5, 11.5, -3.5], [7, 7, 7], water_core)
    _paint_tidebloom_face(mb.sheet, mb.glow, box_faces(hu, hv, hw, hh, hd)["front"])

    # Side & top golden petal sepals
    mb.add_cube("head", [-4.5, 18.0, -2.5], [9, 2, 5], gold_petal)
    mb.add_cube("head", [3.2, 12.5, -2.5], [2, 5, 5], gold_petal)
    mb.add_cube("head", [-5.2, 12.5, -2.5], [2, 5, 5], gold_petal)

    # Lush 15x15 sunburst lotus-petal halo behind face
    petal_halo_cut = [
        ".....yyGyy.....",
        "....yGGcGGy....",
        "..yGdcCCCcdGy..",
        ".yGc.......cGy.",
        ".GG.........GG.",
        "yGc.........cGy",
        "Gdc.........cdG",
        "CCc.........cCC",
        "Gdc.........cdG",
        "yGc.........cGy",
        ".GG.........GG.",
        ".yGc.......cGy.",
        "..yGdcCCCcdGy..",
        "....yGGcGGy....",
        ".....ddEdd.....",
    ]
    mb.add_cutout("head", [-7.5, 7.5, 0.5], [15, 15, 0], petal_halo_cut, bloom_pal, glow_chars="cC")

    mb.build_and_save("viner_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.viner.idle": _loop_anim({
                "stem": {"rotation": ["math.sin(query.anim_time*140)*3", 0, "math.cos(query.anim_time*120)*2.5"]},
                "head": {"rotation": ["math.sin(query.anim_time*140)*4", 0, 0]},
                "arm_left": {"rotation": [0, "math.sin(query.anim_time*140)*8", "-10 + math.sin(query.anim_time*160)*6"]},
                "arm_right": {"rotation": [0, "-math.sin(query.anim_time*140)*8", "10 - math.sin(query.anim_time*160)*6"]},
            }),
            "animation.viner.walk": _loop_anim({
                "root_base": {"position": [0, "math.abs(math.sin(query.anim_time*360))*0.7", 0]},
                "root_fl": {"rotation": ["math.sin(query.anim_time*360)*18", -30, 0]},
                "root_br": {"rotation": ["math.sin(query.anim_time*360)*18", -30, 0]},
                "root_fr": {"rotation": ["-math.sin(query.anim_time*360)*18", 30, 0]},
                "root_bl": {"rotation": ["-math.sin(query.anim_time*360)*18", 30, 0]},
                "stem": {"rotation": [8, 0, "math.sin(query.anim_time*360)*4"]},
                "arm_left": {"rotation": [0, 14, "-6 + math.sin(query.anim_time*360)*12"]},
                "arm_right": {"rotation": [0, -14, "6 - math.sin(query.anim_time*360)*12"]},
            }),
            "animation.viner.sit": _loop_anim({
                "root_base": {"position": [0, -1.5, 0]},
                "stem": {"rotation": [-8, 0, 0]},
                "arm_left": {"rotation": [0, 16, 20]},
                "arm_right": {"rotation": [0, -16, -20]},
            }),
            "animation.viner.attack": _once_anim(0.55, {
                "stem": {"rotation": {"0.0": [0, 0, 0], "0.18": [-16, 0, 0], "0.35": [22, 0, 0], "0.55": [0, 0, 0]}},
                "arm_left": {"rotation": {"0.0": [0, 0, -10], "0.22": [0, -35, 10], "0.55": [0, 0, -10]}},
                "arm_right": {"rotation": {"0.0": [0, 0, 10], "0.22": [0, 35, -10], "0.55": [0, 0, 10]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "viner_evolved.animation.json", anims)


# =====================================================================
# 10. Prismarch (prismling_evolved) - All-Types Prismatic Sovereign Knight
# =====================================================================

def build_prismling_evolved() -> None:
    mb = ModelBuilder("geometry.prismling_evolved", 4.5, 5.5, 2.5)
    obsidian = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    slate = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, rivet_color=SUNSTEEL_GOLD_RAMP[4], seed=s
    )
    frost_plate = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, FROST_COAT_RAMP, belly_color=FROST_COAT_RAMP[5], seed=s
    )
    cyan_crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )
    amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[5], seed=s
    )
    gold_trim = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, rivet_color=SUNSTEEL_GOLD_RAMP[5], seed=s
    )
    emerald_crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, CANOPY_EMERALD_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )
    ember_crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, EMBER_FLAME_RAMP, vein_color=SUNSTEEL_GOLD_RAMP[5], seed=s
    )

    mb.bone("root", None, [0, 0, 0])

    # Armored greaves + knee guards + boots
    for side, sx in (("right", -1), ("left", 1)):
        leg_name = f"leg_{side}"
        mb.bone(leg_name, "root", [sx * 4.0, 10.0, 0])
        mb.add_cube(leg_name, [sx * 4.0 - 2.0, 2.0, -2.5], [4, 8, 5], slate)
        mb.add_cube(leg_name, [sx * 4.0 - 2.5, 5.5, -3.2], [5, 3, 2], gold_trim)
        mb.add_cube(leg_name, [sx * 4.0 - 2.5, 0.0, -3.5], [5, 2, 6], obsidian)

    # Tapered sovereign torso + frost-white breastplate + glowing rainbow chest core
    mb.bone("body", "root", [0, 10.0, 0])
    mb.add_cube("body", [-5.5, 9.5, -3.0], [11, 3, 6], obsidian)
    mb.add_cube("body", [-7.0, 12.5, -3.5], [14, 9, 7], slate)
    mb.add_cube("body", [-5.0, 13.5, -4.1], [10, 7, 1], frost_plate)
    mb.add_cube(
        "body", [-2.5, 15.0, -4.6], [5, 4, 1], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube("body", [-8.5, 21.0, -4.0], [17, 3, 8], obsidian)

    # Angled layered crystal shoulder pauldrons
    mb.add_cube("body", [-13.0, 21.5, -3.5], [5, 3, 7], slate, pivot=[-8.5, 22.5, 0], rotation=[0, 0, -16])
    mb.add_cube(
        "body", [-12.5, 24.0, -2.0], [3, 3, 4], cyan_crystal,
        pivot=[-9.5, 24.0, 0], rotation=[0, 0, -22],
        glow_faces={"top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube("body", [8.0, 21.5, -3.5], [5, 3, 7], slate, pivot=[8.5, 22.5, 0], rotation=[0, 0, 16])
    mb.add_cube(
        "body", [9.5, 24.0, -2.0], [3, 3, 4], amethyst,
        pivot=[9.5, 24.0, 0], rotation=[0, 0, 22],
        glow_faces={"top": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Armored helm with expressive starlight eyes & 3-spire prismatic crown
    mb.bone("head", "body", [0, 24.0, 0])
    head_uv = mb.add_cube("head", [-5.0, 24.0, -4.5], [10, 9, 9], frost_plate)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, box_faces(*head_uv)["front"],
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(16, 14, 34, 255),
        brow_color=TWILIGHT_SLATE_RAMP[0],
        eye_y_offset=3,
        forehead_gem=PRISM_AMETHYST_RAMP[5],
    )
    mb.add_cube("head", [-6.2, 24.5, -5.0], [1, 7, 9], obsidian)
    mb.add_cube("head", [5.2, 24.5, -5.0], [1, 7, 9], obsidian)
    mb.add_cube("head", [-5.5, 32.0, -5.0], [11, 2, 10], slate)
    mb.add_cube(
        "head", [-1.5, 34.0, -4.8], [3, 5, 2], gold_trim,
        glow_faces={"front": (SUNSTEEL_GOLD_RAMP[4], SUNSTEEL_GOLD_RAMP[5])},
    )
    mb.add_cube(
        "head", [-5.5, 33.5, -2.0], [2, 4, 2], cyan_crystal,
        pivot=[-4.5, 33.5, -1.0], rotation=[0, 0, -18],
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "head", [3.5, 33.5, -2.0], [2, 4, 2], amethyst,
        pivot=[4.5, 33.5, -1.0], rotation=[0, 0, 18],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Articulated arms + crystal gauntlets + energy-blade claws
    mb.bone("arm_right", "body", [-8.5, 20.0, 0])
    mb.add_cube("arm_right", [-13.5, 18.5, -1.5], [5, 3, 3], obsidian)
    mb.add_cube(
        "arm_right", [-15.0, 17.5, -2.0], [3, 5, 4], cyan_crystal,
        glow_faces={"top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("hand_right", "arm_right", [-15.0, 19.5, 0])
    mb.add_cube("hand_right", [-18.0, 16.5, -1.5], [3, 6, 3], slate)
    mb.add_cube(
        "hand_right", [-21.0, 20.5, -0.5], [3, 1, 1], cyan_crystal,
        pivot=[-18.0, 21.0, 0], rotation=[0, 0, -16],
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "hand_right", [-22.0, 18.5, -0.5], [4, 2, 1], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "hand_right", [-21.0, 16.0, -0.5], [3, 1, 1], gold_trim,
        pivot=[-18.0, 16.5, 0], rotation=[0, 0, 16],
        glow_faces={"front": (SUNSTEEL_GOLD_RAMP[4], SUNSTEEL_GOLD_RAMP[5])},
    )

    mb.bone("arm_left", "body", [8.5, 20.0, 0])
    mb.add_cube("arm_left", [8.5, 18.5, -1.5], [5, 3, 3], obsidian)
    mb.add_cube(
        "arm_left", [12.0, 17.5, -2.0], [3, 5, 4], amethyst,
        glow_faces={"top": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("hand_left", "arm_left", [15.0, 19.5, 0])
    mb.add_cube("hand_left", [15.0, 16.5, -1.5], [3, 6, 3], slate)
    mb.add_cube(
        "hand_left", [18.0, 20.5, -0.5], [3, 1, 1], cyan_crystal,
        pivot=[18.0, 21.0, 0], rotation=[0, 0, 16],
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "hand_left", [18.0, 18.5, -0.5], [4, 2, 1], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "hand_left", [18.0, 16.0, -0.5], [3, 1, 1], gold_trim,
        pivot=[18.0, 16.5, 0], rotation=[0, 0, -16],
        glow_faces={"front": (SUNSTEEL_GOLD_RAMP[4], SUNSTEEL_GOLD_RAMP[5])},
    )

    # Floating elemental crystal shard halo arch behind/above the crown
    mb.bone("halo", "body", [0, 36.0, 2.0])
    shard_specs = [
        ("shard_ember", [-14.0, 33.0, 1.5], [-12.5, 35.0, 2.0], [0, 0, -28], ember_crystal, EMBER_FLAME_RAMP),
        ("shard_gold", [-9.5, 38.0, 1.0], [-8.0, 40.0, 1.5], [0, 0, -16], gold_trim, SUNSTEEL_GOLD_RAMP),
        ("shard_emerald", [-4.5, 41.0, 0.5], [-3.0, 43.0, 1.0], [0, 0, -6], emerald_crystal, CANOPY_EMERALD_RAMP),
        ("shard_cyan", [1.5, 41.0, 0.5], [3.0, 43.0, 1.0], [0, 0, 6], cyan_crystal, STARLIGHT_CRYSTAL_RAMP),
        ("shard_amethyst", [6.5, 38.0, 1.0], [8.0, 40.0, 1.5], [0, 0, 16], amethyst, PRISM_AMETHYST_RAMP),
        ("shard_obsidian", [11.0, 33.0, 1.5], [12.5, 35.0, 2.0], [0, 0, 28], slate, PRISM_AMETHYST_RAMP),
    ]
    for sname, orig, piv, rot, painter, ramp in shard_specs:
        mb.bone(sname, "halo", piv, rotation=rot)
        mb.add_cube(
            sname, orig, [3, 4, 1], painter,
            glow_faces={"front": (ramp[3], ramp[5]), "back": (ramp[3], ramp[5])},
        )

    mb.build_and_save("prismling_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.prismling.idle": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*140)*0.6", 0]},
                "halo": {"position": [0, "math.sin(query.anim_time*140)*0.9", 0], "rotation": [0, "math.sin(query.anim_time*70)*8", 0]},
                "arm_left": {"rotation": ["math.sin(query.anim_time*140)*5", 0, 0]},
                "arm_right": {"rotation": ["-math.sin(query.anim_time*140)*5", 0, 0]},
            }),
            "animation.prismling.walk": _loop_anim({
                "leg_left": {"rotation": ["math.sin(query.anim_time*360)*26", 0, 0]},
                "leg_right": {"rotation": ["-math.sin(query.anim_time*360)*26", 0, 0]},
                "arm_left": {"rotation": ["-math.sin(query.anim_time*360)*22", 0, 0]},
                "arm_right": {"rotation": ["math.sin(query.anim_time*360)*22", 0, 0]},
                "halo": {"position": [0, "math.abs(math.sin(query.anim_time*360))*0.8", 0]},
            }),
            "animation.prismling.sit": _loop_anim({
                "body": {"position": [0, -3.5, 0]},
                "leg_left": {"rotation": [-70, 12, 0]},
                "leg_right": {"rotation": [-70, -12, 0]},
            }),
            "animation.prismling.attack": _once_anim(0.55, {
                "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.18": [-65, 0, -15], "0.35": [35, 0, 10], "0.55": [0, 0, 0]}},
                "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.18": [-65, 0, 15], "0.35": [35, 0, -10], "0.55": [0, 0, 0]}},
                "halo": {"rotation": {"0.0": [0, 0, 0], "0.25": [12, 0, 0], "0.55": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "prismling_evolved.animation.json", anims)


# =====================================================================
# 11. Glaciara (flurrywing_evolved) - Ascended 4-Winged Frost Monarch
# =====================================================================

def _paint_glaciara_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Glaciara's icy-cyan eyes and cheerful frosty cheeks."""
    fx, fy, fw, fh = front_rect
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(16, 28, 52, 255),
        brow_color=STORM_TEAL_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )
    cheek_y = fy + fh - 2
    cheek_col = (146, 224, 248, 255)
    put_px(sheet, fx + 1, cheek_y, cheek_col)
    put_px(sheet, fx + fw - 2, cheek_y, cheek_col)


def build_flurrywing_evolved() -> None:
    mb = ModelBuilder("geometry.flurrywing_evolved", 3.6, 3.8, 1.5)
    snow = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, FROST_COAT_RAMP, belly_color=FROST_COAT_RAMP[5], seed=s
    )
    navy_mantle = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, STORM_INDIGO_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    ice_crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )
    aurora_amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[5], seed=s
    )
    carrot_nose = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, EMBER_FLAME_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[4], seed=s
    )
    branch_wood = lambda img, u, v, w, h, d, s: paint_weathered_stone(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, crack_color=STARLIGHT_CRYSTAL_RAMP[3], seed=s
    )

    wing_pal = {
        "n": STORM_INDIGO_RAMP[1],
        "b": STORM_TEAL_RAMP[3],
        "c": STARLIGHT_CRYSTAL_RAMP[3],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
        "p": PRISM_AMETHYST_RAMP[3],
        "P": PRISM_AMETHYST_RAMP[4],
        "w": FROST_COAT_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 2.0, 0])

    # Sculpted snow base + glacial icicle skirt
    mb.bone("bottom_ball", "body", [0, 2.0, 0])
    mb.add_cube("bottom_ball", [-4.5, 3.0, -4.5], [9, 6, 9], snow)
    mb.add_cube("bottom_ball", [-3.5, 2.0, -3.5], [7, 8, 7], snow)
    for ic_orig, ic_piv, ic_rot in [
        ([-1.5, 0.5, -4.2], [0, 3.0, -3.5], [-14, 0, 0]),
        ([-1.5, 0.5, 3.2], [0, 3.0, 3.5], [14, 0, 0]),
        ([-4.2, 0.5, -1.5], [-3.5, 3.0, 0], [0, 0, -14]),
        ([3.2, 0.5, -1.5], [3.5, 3.0, 0], [0, 0, 14]),
    ]:
        mb.add_cube(
            "bottom_ball", ic_orig, [3, 3, 1] if ic_orig[2] != -1.5 else [1, 3, 3], ice_crystal,
            pivot=ic_piv, rotation=ic_rot,
            glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
        )

    # Snow torso + royal winter mantle collar + glowing snowflake chest core
    mb.bone("middle_ball", "body", [0, 10.0, 0])
    mb.add_cube("middle_ball", [-3.5, 10.0, -3.5], [7, 5, 7], snow)
    mb.add_cube("middle_ball", [-4.0, 14.0, -4.0], [8, 2, 8], navy_mantle)
    mb.add_cube(
        "middle_ball", [-1.5, 11.0, -3.9], [3, 3, 1], ice_crystal,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Expressive snow head + frost-orange nose + royal winter crown-hat
    mb.bone("head", "body", [0, 16.0, 0])
    head_uv = mb.add_cube("head", [-3.5, 16.0, -3.5], [7, 6, 7], snow)
    _paint_glaciara_face(mb.sheet, mb.glow, box_faces(*head_uv)["front"])
    mb.add_cube("head", [-0.5, 17.5, -4.6], [1, 1, 2], carrot_nose)

    mb.bone("hat", "head", [0, 21.5, 0])
    mb.add_cube("hat", [-4.0, 21.5, -4.0], [8, 2, 8], navy_mantle)
    mb.add_cube("hat", [-2.5, 23.5, -2.5], [5, 2, 5], aurora_amethyst)
    mb.add_cube(
        "hat", [-1.0, 24.5, -3.8], [2, 3, 1], ice_crystal,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Branch arms + winter mittens + glowing frost-crystal wand on left hand
    mb.bone("arm_right", "body", [-3.5, 13.0, 0])
    mb.add_cube("arm_right", [-7.5, 12.5, -0.5], [4, 1, 1], branch_wood)
    mb.add_cube("arm_right", [-9.5, 12.0, -1.0], [2, 2, 2], navy_mantle)

    mb.bone("arm_left", "body", [3.5, 13.0, 0])
    mb.add_cube("arm_left", [3.5, 12.5, -0.5], [4, 1, 1], branch_wood)
    mb.add_cube("arm_left", [7.5, 12.0, -1.0], [2, 2, 2], navy_mantle)
    mb.add_cube("arm_left", [8.5, 11.0, -0.5], [1, 5, 1], branch_wood)
    mb.add_cube(
        "arm_left", [8.0, 16.0, -1.0], [2, 2, 2], ice_crystal,
        glow_faces={
            "front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]),
            "top": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]),
        },
    )

    # 4 grand aurora-frost fairy wings
    upper_wing_cut = [
        "....CCww",
        "..ccCCPw",
        ".bbCCcPw",
        "nbbCcPw.",
        "nbCcP...",
        "nbw.....",
    ]
    lower_wing_cut = [
        "nbbCcP..",
        ".nbCCcw.",
        "..bCcPw.",
        "...cP...",
    ]
    mb.bone("wing_upper_left", "body", [2.5, 14.0, 3.5], rotation=[0, 18, -16])
    mb.add_cutout("wing_upper_left", [2.5, 14.0, 3.5], [8, 6, 0], upper_wing_cut, wing_pal, glow_chars="CP")
    mb.bone("wing_upper_right", "body", [-2.5, 14.0, 3.5], rotation=[0, -18, 16])
    mb.add_cutout("wing_upper_right", [-10.5, 14.0, 3.5], [8, 6, 0], [row[::-1] for row in upper_wing_cut], wing_pal, glow_chars="CP")

    mb.bone("wing_lower_left", "body", [2.5, 11.0, 3.5], rotation=[0, 14, 14])
    mb.add_cutout("wing_lower_left", [2.5, 7.5, 3.5], [8, 4, 0], lower_wing_cut, wing_pal, glow_chars="CP")
    mb.bone("wing_lower_right", "body", [-2.5, 11.0, 3.5], rotation=[0, -14, -14])
    mb.add_cutout("wing_lower_right", [-10.5, 7.5, 3.5], [8, 4, 0], [row[::-1] for row in lower_wing_cut], wing_pal, glow_chars="CP")

    mb.build_and_save("flurrywing_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.flurrywing.idle": _loop_anim({
                "body": {"position": [0, "1.2 + math.sin(query.anim_time*140)*0.8", 0]},
                "wing_upper_left": {"rotation": [0, "18 + math.sin(query.anim_time*360)*16", -16]},
                "wing_upper_right": {"rotation": [0, "-18 - math.sin(query.anim_time*360)*16", 16]},
                "wing_lower_left": {"rotation": [0, "14 + math.sin(query.anim_time*360)*12", 14]},
                "wing_lower_right": {"rotation": [0, "-14 - math.sin(query.anim_time*360)*12", -14]},
            }),
            "animation.flurrywing.walk": _loop_anim({
                "body": {"position": [0, "1.6 + math.sin(query.anim_time*420)*0.9", 0], "rotation": [10, 0, 0]},
                "wing_upper_left": {"rotation": [0, "24 + math.sin(query.anim_time*540)*24", -16]},
                "wing_upper_right": {"rotation": [0, "-24 - math.sin(query.anim_time*540)*24", 16]},
                "wing_lower_left": {"rotation": [0, "18 + math.sin(query.anim_time*540)*18", 14]},
                "wing_lower_right": {"rotation": [0, "-18 - math.sin(query.anim_time*540)*18", -14]},
            }),
            "animation.flurrywing.sit": _loop_anim({
                "body": {"position": [0, -2.5, 0]},
                "wing_upper_left": {"rotation": [0, 8, -24]},
                "wing_upper_right": {"rotation": [0, -8, 24]},
                "wing_lower_left": {"rotation": [0, 6, 20]},
                "wing_lower_right": {"rotation": [0, -6, -20]},
            }),
            "animation.flurrywing.attack": _once_anim(0.55, {
                "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [-50, 0, 20], "0.4": [20, 0, -10], "0.55": [0, 0, 0]}},
                "body": {"rotation": {"0.0": [0, 0, 0], "0.2": [-12, 0, 0], "0.4": [14, 0, 0], "0.55": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "flurrywing_evolved.animation.json", anims)


# =====================================================================
# 12. Tidequack (frogduck_evolved) - Lily-Armor Frog & Royal Duck Duo
# =====================================================================

def _paint_tidequack_frog_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Frogduck's front chest-face with bright cyan eyes and cheerful wide frog smile."""
    fx, fy, fw, fh = front_rect
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(12, 32, 36, 255),
        brow_color=STORM_TEAL_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )
    smile_y = fy + fh - 2
    smile_col = (10, 38, 36, 255)
    cx = fx + fw // 2
    for dx in (-2, -1, 0, 1, 2):
        put_px(sheet, cx + dx, smile_y, smile_col)


def build_frogduck_evolved() -> None:
    mb = ModelBuilder("geometry.frogduck_evolved", 2.8, 2.5, 1.0)
    teal_armor = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, STORM_TEAL_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )
    emerald_frog = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, CANOPY_EMERALD_RAMP, belly_color=STARLIGHT_CRYSTAL_RAMP[3], seed=s
    )
    tidal_crest = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=FROST_COAT_RAMP[5], seed=s
    )
    gold_duck = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[5], seed=s
    )
    orange_beak = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, EMBER_FLAME_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[4], seed=s
    )

    wing_pal = {
        "o": SUNSTEEL_GOLD_RAMP[1],
        "g": SUNSTEEL_GOLD_RAMP[3],
        "G": SUNSTEEL_GOLD_RAMP[4],
        "y": SUNSTEEL_GOLD_RAMP[5],
        "c": STARLIGHT_CRYSTAL_RAMP[3],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])

    # Broad lily-armored frog torso + expressive front face + tidal chest crest + side gill fins
    mb.bone("body", "root", [0, 6.0, 0])
    mb.add_cube("body", [-6.0, 3.0, -5.0], [12, 8, 10], teal_armor)
    mb.add_cube("body", [-5.0, 11.0, -4.0], [10, 1, 8], emerald_frog)
    face_uv = mb.add_cube("body", [-4.5, 3.5, -5.8], [9, 7, 1], emerald_frog)
    _paint_tidequack_frog_face(mb.sheet, mb.glow, box_faces(*face_uv)["front"])
    mb.add_cube(
        "body", [-2.0, 2.0, -6.1], [4, 2, 1], tidal_crest,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    # Angled side gill-fins
    mb.add_cube(
        "body", [6.0, 6.0, -3.5], [2, 4, 5], tidal_crest,
        pivot=[6.0, 8.0, -1.0], rotation=[0, -18, 0],
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "body", [-8.0, 6.0, -3.5], [2, 4, 5], tidal_crest,
        pivot=[-6.0, 8.0, -1.0], rotation=[0, 18, 0],
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # 4 articulated webbed frog legs
    for lname, piv, x_off, z_off in [
        ("leg_front_left", [5.0, 5.5, -3.0], 5.0, -4.5),
        ("leg_front_right", [-5.0, 5.5, -3.0], -8.0, -4.5),
        ("leg_back_left", [5.0, 5.0, 3.0], 5.0, 1.0),
        ("leg_back_right", [-5.0, 5.0, 3.0], -8.0, 1.0),
    ]:
        mb.bone(lname, "body", piv)
        mb.add_cube(lname, [x_off, 1.0, z_off], [3, 5, 3], emerald_frog)
        foot_x = x_off if x_off > 0 else x_off - 1.0
        mb.add_cube(lname, [foot_x, 0.0, z_off - 1.0], [4, 1, 4], teal_armor)

    # Royal golden-orange duck perched on top + tidal crown + sculpted wings
    mb.bone("duck_body", "body", [0, 12.0, 0])
    mb.add_cube("duck_body", [-3.5, 12.0, -3.5], [7, 4, 7], gold_duck)
    mb.add_cube("duck_body", [-1.5, 13.0, 3.5], [3, 2, 2], orange_beak, pivot=[0, 13.5, 3.5], rotation=[20, 0, 0])

    mb.bone("duck_head", "duck_body", [0, 16.0, -1.0])
    dhead_uv = mb.add_cube("duck_head", [-3.0, 16.0, -4.0], [6, 5, 6], gold_duck)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, box_faces(*dhead_uv)["front"],
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(28, 16, 12, 255),
        brow_color=SUNSTEEL_GOLD_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )
    mb.add_cube("duck_head", [-1.5, 16.5, -6.0], [3, 1, 2], orange_beak)
    mb.add_cube(
        "duck_head", [-1.5, 21.0, -2.5], [3, 2, 3], tidal_crest,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    duck_wing_cut = [
        "....CCyy",
        "..ccGGGy",
        ".ooggGGy",
        "ooogGGc.",
        "oogGc...",
    ]
    mb.bone("duck_wing_left", "duck_body", [3.5, 14.5, 0], rotation=[0, 12, -14])
    mb.add_cutout("duck_wing_left", [3.5, 13.0, 0], [8, 5, 0], duck_wing_cut, wing_pal, glow_chars="C")
    mb.bone("duck_wing_right", "duck_body", [-3.5, 14.5, 0], rotation=[0, -12, 14])
    mb.add_cutout("duck_wing_right", [-11.5, 13.0, 0], [8, 5, 0], [row[::-1] for row in duck_wing_cut], wing_pal, glow_chars="C")

    mb.build_and_save("frogduck_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.frogduck.idle": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*140)*0.4", 0]},
                "duck_head": {"rotation": ["math.sin(query.anim_time*140)*6", 0, 0]},
                "duck_wing_left": {"rotation": [0, 12, "-14 + math.sin(query.anim_time*240)*10"]},
                "duck_wing_right": {"rotation": [0, -12, "14 - math.sin(query.anim_time*240)*10"]},
            }),
            "animation.frogduck.walk": _loop_anim({
                "body": {"position": [0, "math.abs(math.sin(query.anim_time*360))*1.6", 0]},
                "leg_front_left": {"rotation": ["math.sin(query.anim_time*360)*26", 0, 0]},
                "leg_front_right": {"rotation": ["-math.sin(query.anim_time*360)*26", 0, 0]},
                "leg_back_left": {"rotation": ["-math.sin(query.anim_time*360)*26", 0, 0]},
                "leg_back_right": {"rotation": ["math.sin(query.anim_time*360)*26", 0, 0]},
                "duck_wing_left": {"rotation": [0, 12, "-14 + math.sin(query.anim_time*540)*22"]},
                "duck_wing_right": {"rotation": [0, -12, "14 - math.sin(query.anim_time*540)*22"]},
            }),
            "animation.frogduck.sit": _loop_anim({
                "body": {"position": [0, -2.0, 0]},
                "duck_wing_left": {"rotation": [0, 6, -4]},
                "duck_wing_right": {"rotation": [0, -6, 4]},
            }),
            "animation.frogduck.attack": _once_anim(0.55, {
                "body": {"position": {"0.0": [0, 0, 0], "0.18": [0, 3.0, -2.0], "0.38": [0, 0, 0], "0.55": [0, 0, 0]}},
                "duck_wing_left": {"rotation": {"0.0": [0, 12, -14], "0.2": [0, 24, -40], "0.55": [0, 12, -14]}},
                "duck_wing_right": {"rotation": {"0.0": [0, -12, 14], "0.2": [0, -24, 40], "0.55": [0, -12, 14]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "frogduck_evolved.animation.json", anims)


# =====================================================================
# 13. Voltkin (zapkin_evolved) - Supercharged Tesla Striker
# =====================================================================

def build_zapkin_evolved() -> None:
    mb = ModelBuilder("geometry.zapkin_evolved", 3.2, 3.2, 1.3)
    indigo = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, STORM_INDIGO_RAMP, rivet_color=VOLT_YELLOW_RAMP[4], seed=s
    )
    volt_gold = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLT_YELLOW_RAMP, rivet_color=EMBER_FLAME_RAMP[4], seed=s
    )
    ember_red = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, EMBER_FLAME_RAMP, belly_color=VOLT_YELLOW_RAMP[4], seed=s
    )
    plasma_cyan = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=VOLT_YELLOW_RAMP[5], seed=s
    )

    spark_pal = {
        "y": VOLT_YELLOW_RAMP[3],
        "Y": VOLT_YELLOW_RAMP[5],
        "c": STARLIGHT_CRYSTAL_RAMP[4],
        "C": STARLIGHT_CRYSTAL_RAMP[5],
    }

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 8.0, 0])

    # Armored sprinter legs + volt boots
    for side, sx in (("left", 1), ("right", -1)):
        leg_name = f"leg_{side}"
        foot_name = f"foot_{side}"
        mb.bone(leg_name, "body", [sx * 2.5, 7.5, 0])
        mb.add_cube(leg_name, [sx * 2.5 - 1.5, 2.0, -1.5], [3, 6, 3], indigo)
        mb.bone(foot_name, leg_name, [sx * 2.5, 2.0, 0])
        mb.add_cube(
            foot_name, [sx * 2.5 - 2.0, 0.0, -3.0], [4, 2, 5], volt_gold,
            glow_faces={"front": (VOLT_YELLOW_RAMP[4], VOLT_YELLOW_RAMP[5])},
        )

    # Insulator-armored torso + blazing chest lightning core + pauldrons + twin back tesla coils
    mb.bone("torso", "body", [0, 7.5, 0])
    mb.add_cube("torso", [-3.0, 7.5, -2.5], [6, 3, 5], indigo)
    mb.add_cube("torso", [-4.5, 10.5, -3.0], [9, 5, 6], volt_gold)
    mb.add_cube(
        "torso", [-2.5, 11.0, -3.5], [5, 4, 1], ember_red,
        glow_faces={"front": (VOLT_YELLOW_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube("torso", [4.0, 13.5, -2.5], [4, 2, 5], indigo, pivot=[4.5, 14.5, 0], rotation=[0, 0, 18])
    mb.add_cube("torso", [-8.0, 13.5, -2.5], [4, 2, 5], indigo, pivot=[-4.5, 14.5, 0], rotation=[0, 0, -18])
    mb.add_cube(
        "torso", [1.5, 12.5, 2.5], [2, 6, 2], plasma_cyan,
        pivot=[2.5, 13.5, 3.0], rotation=[-22, 0, 22],
        glow_faces={"top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "torso", [-3.5, 12.5, 2.5], [2, 6, 2], plasma_cyan,
        pivot=[-2.5, 13.5, 3.0], rotation=[-22, 0, -22],
        glow_faces={"top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Expressive head + swept-back jagged lightning horns
    mb.bone("head", "torso", [0, 15.5, 0])
    head_uv = mb.add_cube("head", [-3.5, 15.5, -3.5], [7, 6, 7], volt_gold)
    _paint_expressive_eyes(
        mb.sheet, mb.glow, box_faces(*head_uv)["front"],
        iris_color=STARLIGHT_CRYSTAL_RAMP[4],
        pupil_color=(24, 14, 42, 255),
        brow_color=EMBER_FLAME_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )
    mb.add_cube(
        "head", [2.5, 20.5, -1.0], [2, 5, 2], ember_red,
        pivot=[3.0, 21.0, 0], rotation=[-18, 0, 24],
        glow_faces={"front": (VOLT_YELLOW_RAMP[4], VOLT_YELLOW_RAMP[5])},
    )
    mb.add_cube(
        "head", [-4.5, 20.5, -1.0], [2, 5, 2], ember_red,
        pivot=[-3.0, 21.0, 0], rotation=[-18, 0, -24],
        glow_faces={"front": (VOLT_YELLOW_RAMP[4], VOLT_YELLOW_RAMP[5])},
    )

    # Articulated arms + glowing plasma-orb gauntlets
    mb.bone("arm_left", "torso", [4.5, 13.5, 0])
    mb.add_cube("arm_left", [4.5, 12.5, -1.0], [4, 2, 2], indigo)
    mb.add_cube(
        "arm_left", [8.0, 12.0, -1.5], [3, 3, 3], plasma_cyan,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]), "top": (VOLT_YELLOW_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.bone("arm_right", "torso", [-4.5, 13.5, 0])
    mb.add_cube("arm_right", [-8.5, 12.5, -1.0], [4, 2, 2], indigo)
    mb.add_cube(
        "arm_right", [-11.0, 12.0, -1.5], [3, 3, 3], plasma_cyan,
        glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]), "top": (VOLT_YELLOW_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Floating cutout lightning arcs flanking the torso
    spark_cut = [
        "..CC",
        ".YY.",
        "yy..",
        ".YY.",
        "..CC",
    ]
    mb.bone("spark_left", "body", [6.5, 9.0, -1.0])
    mb.add_cutout("spark_left", [5.0, 7.0, -1.0], [4, 5, 0], spark_cut, spark_pal, glow_chars="YC")
    mb.bone("spark_right", "body", [-6.5, 9.0, -1.0])
    mb.add_cutout("spark_right", [-9.0, 7.0, -1.0], [4, 5, 0], [row[::-1] for row in spark_cut], spark_pal, glow_chars="YC")

    mb.build_and_save("zapkin_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.zapkin.idle": _loop_anim({
                "body": {"position": [0, "math.sin(query.anim_time*180)*0.5", 0]},
                "spark_left": {"position": [0, "math.sin(query.anim_time*360)*0.8", 0]},
                "spark_right": {"position": [0, "-math.sin(query.anim_time*360)*0.8", 0]},
            }),
            "animation.zapkin.walk": _loop_anim({
                "leg_left": {"rotation": ["math.sin(query.anim_time*480)*34", 0, 0]},
                "leg_right": {"rotation": ["-math.sin(query.anim_time*480)*34", 0, 0]},
                "arm_left": {"rotation": ["-math.sin(query.anim_time*480)*24", 0, 0]},
                "arm_right": {"rotation": ["math.sin(query.anim_time*480)*24", 0, 0]},
            }),
            "animation.zapkin.sit": _loop_anim({
                "body": {"position": [0, -4.0, 0]},
                "leg_left": {"rotation": [-70, 12, 0]},
                "leg_right": {"rotation": [-70, -12, 0]},
            }),
            "animation.zapkin.attack": _once_anim(0.5, {
                "arm_left": {"rotation": {"0.0": [0, 0, 0], "0.18": [-65, 0, 18], "0.35": [25, 0, -10], "0.5": [0, 0, 0]}},
                "arm_right": {"rotation": {"0.0": [0, 0, 0], "0.18": [-65, 0, -18], "0.35": [25, 0, 10], "0.5": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "zapkin_evolved.animation.json", anims)


# =====================================================================
# 14. Umbrax (shadow_wisp_evolved) - Ascended Umbral Wraith Sovereign
# =====================================================================

def _paint_umbrax_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Umbrax's spectral magenta/amethyst eyes and umbral rune mark."""
    fx, fy, fw, fh = front_rect
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=PRISM_AMETHYST_RAMP[4],
        pupil_color=(16, 10, 28, 255),
        brow_color=VOLCANIC_OBSIDIAN_RAMP[0],
        eye_y_offset=2,
        forehead_gem=STARLIGHT_CRYSTAL_RAMP[5],
    )


def build_shadow_wisp_evolved() -> None:
    mb = ModelBuilder("geometry.shadow_wisp_evolved", 2.8, 2.8, 1.0)
    obsidian = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, rivet_color=PRISM_AMETHYST_RAMP[4], seed=s
    )
    slate = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, belly_color=PRISM_AMETHYST_RAMP[2], seed=s
    )
    amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s
    )

    mb.bone("root", None, [0, 0, 0])

    # Tapered wraith cloak torso + glowing amethyst rift chest core + spectral pauldrons
    mb.bone("body", "root", [0, 10.0, 0])
    mb.add_cube("body", [-3.0, 9.5, -2.5], [6, 5, 5], obsidian)
    mb.add_cube("body", [-2.0, 6.5, -2.0], [4, 3, 4], slate)
    mb.add_cube(
        "body", [-1.5, 10.5, -2.9], [3, 3, 1], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube("body", [2.5, 12.5, -2.5], [3, 2, 5], obsidian, pivot=[3.0, 13.5, 0], rotation=[0, 0, 18])
    mb.add_cube("body", [-5.5, 12.5, -2.5], [3, 2, 5], obsidian, pivot=[-3.0, 13.5, 0], rotation=[0, 0, -18])

    # Blocky Shadow Wisp head elevated with horned hood-crest + crescent halo
    mb.bone("head", "body", [0, 14.5, 0])
    head_uv = mb.add_cube("head", [-4.0, 14.5, -3.5], [8, 6, 7], slate)
    _paint_umbrax_face(mb.sheet, mb.glow, box_faces(*head_uv)["front"])
    mb.add_cube("head", [-4.5, 19.5, -4.0], [9, 2, 8], obsidian)
    mb.add_cube(
        "head", [3.0, 21.0, -1.5], [2, 3, 2], amethyst,
        pivot=[3.5, 21.0, -0.5], rotation=[0, 0, 18],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    mb.add_cube(
        "head", [-5.0, 21.0, -1.5], [2, 3, 2], amethyst,
        pivot=[-3.5, 21.0, -0.5], rotation=[0, 0, -18],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )
    # Floating amethyst crescent halo behind crown
    mb.add_cube(
        "head", [-3.0, 22.5, 2.5], [6, 1, 1], amethyst,
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]), "back": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
    )

    # Articulated spectral arms ending in 3-pronged glowing amethyst shadow claws
    for side, sx, rot_z in (("left", 1, -30), ("right", -1, 30)):
        arm_name = f"arm_{side}"
        claw_name = f"claw_{side}"
        mb.bone(arm_name, "body", [sx * 2.8, 10.5, 0], rotation=[0, 0, rot_z])
        mb.add_cube(arm_name, [sx * 2.8 - 0.5, 5.5, -0.5], [1, 5, 1], obsidian)
        mb.bone(claw_name, arm_name, [sx * 2.8, 5.5, 0])
        for cz in (-22, 0, 22):
            mb.add_cube(
                claw_name, [sx * 2.8 - 0.5, 2.0, -0.5], [1, 3, 1], amethyst,
                pivot=[sx * 2.8, 5.5, 0], rotation=[0, 0, cz],
                glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
            )

    # Trailing tapered shadow-tendril legs with glowing violet wisp tips
    for side, sx, rot_z in (("left", 1, -14), ("right", -1, 14)):
        leg_name = f"leg_{side}"
        tip_name = f"leg_{side}_tip"
        mb.bone(leg_name, "body", [sx * 1.4, 6.5, 0], rotation=[0, 0, rot_z])
        mb.add_cube(leg_name, [sx * 1.4 - 1.0, 2.5, -1.0], [2, 4, 2], slate)
        mb.bone(tip_name, leg_name, [sx * 1.4, 2.5, 0], rotation=[0, 0, -rot_z * 0.7])
        mb.add_cube(
            tip_name, [sx * 1.4 - 1.0, 0.0, -1.0], [2, 3, 2], amethyst,
            glow_faces={"front": (PRISM_AMETHYST_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])},
        )

    mb.build_and_save("shadow_wisp_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.shadow_wisp.idle": _loop_anim({
                "body": {"position": [0, "1.0 + math.sin(query.anim_time*140)*0.7", 0]},
                "arm_left": {"rotation": ["math.sin(query.anim_time*140)*8", 0, -30]},
                "arm_right": {"rotation": ["-math.sin(query.anim_time*140)*8", 0, 30]},
                "leg_left": {"rotation": ["math.sin(query.anim_time*140)*10", 0, -14]},
                "leg_right": {"rotation": ["-math.sin(query.anim_time*140)*10", 0, 14]},
            }),
            "animation.shadow_wisp.walk": _loop_anim({
                "body": {"position": [0, "1.4 + math.sin(query.anim_time*360)*0.8", 0], "rotation": [12, 0, 0]},
                "leg_left": {"rotation": [24, 0, -14]},
                "leg_right": {"rotation": [24, 0, 14]},
            }),
            "animation.shadow_wisp.sit": _loop_anim({
                "body": {"position": [0, -3.0, 0]},
                "arm_left": {"rotation": [-20, 0, -24]},
                "arm_right": {"rotation": [-20, 0, 24]},
            }),
            "animation.shadow_wisp.attack": _once_anim(0.55, {
                "arm_left": {"rotation": {"0.0": [0, 0, -30], "0.2": [-75, 0, -10], "0.4": [25, 0, -30], "0.55": [0, 0, -30]}},
                "arm_right": {"rotation": {"0.0": [0, 0, 30], "0.2": [-75, 0, 10], "0.4": [25, 0, 30], "0.55": [0, 0, 30]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "shadow_wisp_evolved.animation.json", anims)


# =====================================================================
# 15. Dreadwing (fangwing_evolved) - Ascended Twilight Bat Sovereign
# =====================================================================

def _paint_dreadwing_face(
    sheet: Image.Image,
    glow: Image.Image,
    front_rect: tuple[int, int, int, int],
) -> None:
    """Paint Dreadwing's fierce crimson-magenta eyes and prominent ivory fangs."""
    fx, fy, fw, fh = front_rect
    _paint_expressive_eyes(
        sheet, glow, front_rect,
        iris_color=EMBER_FLAME_RAMP[3],
        pupil_color=(20, 10, 24, 255),
        brow_color=VOLCANIC_OBSIDIAN_RAMP[0],
        eye_y_offset=2,
        forehead_gem=PRISM_AMETHYST_RAMP[5],
    )
    mouth_y = fy + fh - 2
    fang_col: Color = (248, 252, 255, 255)
    mouth_dark: Color = (18, 12, 24, 255)
    cx = fx + fw // 2
    for dx in (-2, -1, 0, 1, 2):
        put_px(sheet, cx + dx, mouth_y, mouth_dark)
    put_px(sheet, cx - 2, mouth_y + 1, fang_col)
    put_px(sheet, cx + 2, mouth_y + 1, fang_col)


def build_fangwing_evolved() -> None:
    mb = ModelBuilder("geometry.fangwing_evolved", 4.2, 2.8, 1.1)
    obsidian = lambda img, u, v, w, h, d, s: paint_forged_metal(
        img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, rivet_color=PRISM_AMETHYST_RAMP[4], seed=s
    )
    slate = lambda img, u, v, w, h, d, s: paint_organic_shaded(
        img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, belly_color=PRISM_AMETHYST_RAMP[2], seed=s
    )
    crimson = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, CRIMSON_STONE_RAMP, vein_color=EMBER_FLAME_RAMP[4], seed=s
    )
    amethyst = lambda img, u, v, w, h, d, s: paint_faceted_crystal(
        img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=EMBER_FLAME_RAMP[4], seed=s
    )

    wing_pal = {
        "o": VOLCANIC_OBSIDIAN_RAMP[0],
        "s": TWILIGHT_SLATE_RAMP[2],
        "p": PRISM_AMETHYST_RAMP[2],
        "P": PRISM_AMETHYST_RAMP[4],
        "r": CRIMSON_STONE_RAMP[3],
        "R": EMBER_FLAME_RAMP[3],
    }

    mb.bone("root", None, [0, 0, 0])

    # Armored bat-sovereign torso + glowing crimson/amethyst chest sigil + ears + tail ribbons
    mb.bone("body", "root", [0, 11.0, 0])
    body_uv = mb.add_cube("body", [-4.5, 8.0, -3.0], [9, 9, 6], slate)
    _paint_dreadwing_face(mb.sheet, mb.glow, box_faces(*body_uv)["front"])
    mb.add_cube("body", [-5.0, 16.5, -3.5], [10, 2, 7], obsidian)
    mb.add_cube(
        "body", [-2.0, 8.8, -3.5], [4, 2, 1], crimson,
        glow_faces={"front": (EMBER_FLAME_RAMP[3], PRISM_AMETHYST_RAMP[5])},
    )
    # Tall angled bat ears with glowing inner amethyst membranes
    mb.add_cube(
        "body", [2.5, 18.0, -1.0], [2, 5, 2], obsidian,
        pivot=[3.5, 18.0, 0], rotation=[0, 0, 16],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])},
    )
    mb.add_cube(
        "body", [-4.5, 18.0, -1.0], [2, 5, 2], obsidian,
        pivot=[-3.5, 18.0, 0], rotation=[0, 0, -16],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])},
    )
    # Twin hanging shadow-tail ribbons
    mb.add_cube(
        "body", [1.5, 3.0, 1.5], [1, 5, 1], amethyst,
        pivot=[2.0, 8.0, 2.0], rotation=[16, 0, 10],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], EMBER_FLAME_RAMP[4])},
    )
    mb.add_cube(
        "body", [-2.5, 3.0, 1.5], [1, 5, 1], amethyst,
        pivot=[-2.0, 8.0, 2.0], rotation=[16, 0, -10],
        glow_faces={"front": (PRISM_AMETHYST_RAMP[4], EMBER_FLAME_RAMP[4])},
    )

    # Broad 2-segment sculpted bat wings
    inner_wing_cut = [
        "oooooo..",
        "osssPRoo",
        "opPPPPRo",
        "opPPrrs.",
        ".pp..s..",
    ]
    outer_wing_cut = [
        "oooooo..",
        "oPPPPRoo",
        ".ssPRRo.",
        "..sR....",
        "..o.....",
    ]
    mb.bone("wing_left", "body", [4.5, 14.0, 1.0], rotation=[0, 8, -10])
    mb.add_cutout("wing_left", [4.5, 11.0, 1.0], [8, 5, 0], inner_wing_cut, wing_pal, glow_chars="PR")
    mb.bone("wing_left_tip", "wing_left", [12.5, 14.0, 1.0], rotation=[0, 16, 12])
    mb.add_cutout("wing_left_tip", [12.5, 11.0, 1.0], [8, 5, 0], outer_wing_cut, wing_pal, glow_chars="PR")

    mb.bone("wing_right", "body", [-4.5, 14.0, 1.0], rotation=[0, -8, 10])
    mb.add_cutout("wing_right", [-12.5, 11.0, 1.0], [8, 5, 0], [row[::-1] for row in inner_wing_cut], wing_pal, glow_chars="PR")
    mb.bone("wing_right_tip", "wing_right", [-12.5, 14.0, 1.0], rotation=[0, -16, -12])
    mb.add_cutout("wing_right_tip", [-20.5, 11.0, 1.0], [8, 5, 0], [row[::-1] for row in outer_wing_cut], wing_pal, glow_chars="PR")

    mb.build_and_save("fangwing_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.fangwing.idle": _loop_anim({
                "body": {"position": [0, "1.2 + math.sin(query.anim_time*160)*0.8", 0]},
                "wing_left": {"rotation": [0, "8 + math.sin(query.anim_time*360)*18", -10]},
                "wing_right": {"rotation": [0, "-8 - math.sin(query.anim_time*360)*18", 10]},
                "wing_left_tip": {"rotation": [0, "16 + math.sin(query.anim_time*360)*14", 12]},
                "wing_right_tip": {"rotation": [0, "-16 - math.sin(query.anim_time*360)*14", -12]},
            }),
            "animation.fangwing.walk": _loop_anim({
                "body": {"position": [0, "1.5 + math.sin(query.anim_time*480)*1.0", 0], "rotation": [14, 0, 0]},
                "wing_left": {"rotation": [0, "12 + math.sin(query.anim_time*540)*28", -10]},
                "wing_right": {"rotation": [0, "-12 - math.sin(query.anim_time*540)*28", 10]},
                "wing_left_tip": {"rotation": [0, "20 + math.sin(query.anim_time*540)*20", 12]},
                "wing_right_tip": {"rotation": [0, "-20 - math.sin(query.anim_time*540)*20", -12]},
            }),
            "animation.fangwing.sit": _loop_anim({
                "body": {"position": [0, -3.5, 0]},
                "wing_left": {"rotation": [0, -28, -20]},
                "wing_right": {"rotation": [0, 28, 20]},
            }),
            "animation.fangwing.attack": _once_anim(0.5, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-18, 0, 0], "0.35": [22, 0, 0], "0.5": [0, 0, 0]}},
                "wing_left": {"rotation": {"0.0": [0, 8, -10], "0.2": [0, 32, -26], "0.5": [0, 8, -10]}},
                "wing_right": {"rotation": {"0.0": [0, -8, 10], "0.2": [0, -32, 26], "0.5": [0, -8, 10]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "fangwing_evolved.animation.json", anims)


# =====================================================================
# 16. Item Icons (16x16): evolution_shard.png & evolution_stone.png
# =====================================================================

def _draw_grid(path: Path, rows: list[str], palette: dict[str, Color]) -> None:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), palette[ch])
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)


def build_item_icons() -> None:
    pal = {
        "o": (24, 18, 36, 255),
        "s": (56, 42, 94, 255),
        "S": (92, 72, 138, 255),
        "c": (46, 184, 176, 255),
        "C": (138, 250, 246, 255),
        "w": (236, 254, 255, 255),
        "g": (204, 112, 26, 255),
        "G": (255, 178, 64, 255),
        "y": (255, 242, 186, 255),
    }

    shard_grid = [
        "................",
        ".......oo.......",
        "......oCCo......",
        ".....oCwwCo.....",
        "....oCCccCCo....",
        "....oCccGGCo....",
        "...oCCcGyGCco...",
        "...oCccGGccCo...",
        "...oSscGGccso...",
        "....oSscgcso....",
        "....oSsccsso....",
        ".....oSssso.....",
        "......oSSo......",
        ".......oo.......",
        "................",
        "................",
    ]
    _draw_grid(ITEM_TEX_DIR / "evolution_shard.png", shard_grid, pal)

    stone_grid = [
        "................",
        ".....oooooo.....",
        "...ooSSSSSSoo...",
        "..oSSssssssSSo..",
        "..oSsccGGccsSo..",
        ".oSscCGyyGCcsSo.",
        ".oSscGyyyyGcsSo.",
        ".oSscGyyyyGcsSo.",
        ".oSscCGyyGCcsSo.",
        ".oSssccGGccssSo.",
        "..oSsccccccsSo..",
        "..oSSssssssSSo..",
        "...ooSSssSSoo...",
        ".....oooooo.....",
        "................",
        "................",
    ]
    _draw_grid(ITEM_TEX_DIR / "evolution_stone.png", stone_grid, pal)


def main() -> None:
    if "--zaphox" in sys.argv:
        build_zaphox_evolved()
        print("Generated zaphox_evolved (Voltphox) model/texture/glowmask/animation.")
        return
    if "--peepkin" in sys.argv:
        build_peepkin_evolved()
        print("Generated peepkin_evolved (Starweaver) model/texture/glowmask/animation.")
        return
    if "--sunbeam" in sys.argv:
        build_sunbeam_evolved()
        print("Generated sunbeam_evolved (Solarchon) model/texture/glowmask/animation.")
        return
    if "--blinky" in sys.argv:
        build_blinky_evolved()
        print("Generated blinky_evolved (Stargazer) model/texture/glowmask/animation.")
        return
    if "--viner" in sys.argv:
        build_viner_evolved()
        print("Generated viner_evolved (Tidebloom) model/texture/glowmask/animation.")
        return
    if "--prismling" in sys.argv:
        build_prismling_evolved()
        print("Generated prismling_evolved (Prismarch) model/texture/glowmask/animation.")
        return
    if "--flurrywing" in sys.argv:
        build_flurrywing_evolved()
        print("Generated flurrywing_evolved (Glaciara) model/texture/glowmask/animation.")
        return
    if "--frogduck" in sys.argv:
        build_frogduck_evolved()
        print("Generated frogduck_evolved (Tidequack) model/texture/glowmask/animation.")
        return
    if "--zapkin" in sys.argv:
        build_zapkin_evolved()
        print("Generated zapkin_evolved (Voltkin) model/texture/glowmask/animation.")
        return
    if "--shadow-wisp" in sys.argv:
        build_shadow_wisp_evolved()
        print("Generated shadow_wisp_evolved (Umbrax) model/texture/glowmask/animation.")
        return
    if "--fangwing" in sys.argv:
        build_fangwing_evolved()
        print("Generated fangwing_evolved (Dreadwing) model/texture/glowmask/animation.")
        return
    build_crystal_fox_evolved()
    build_ember_drake_evolved()
    build_galecorn_evolved()
    build_cinder_crag_evolved()
    build_zaphox_evolved()
    build_peepkin_evolved()
    build_sunbeam_evolved()
    build_blinky_evolved()
    build_viner_evolved()
    build_prismling_evolved()
    build_flurrywing_evolved()
    build_frogduck_evolved()
    build_zapkin_evolved()
    build_shadow_wisp_evolved()
    build_fangwing_evolved()
    build_item_icons()
    print("Generated all 15 flagship + standard evolved pet assets and 2 item icons.")


if __name__ == "__main__":
    main()
