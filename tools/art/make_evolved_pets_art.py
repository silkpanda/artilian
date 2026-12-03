"""Generates GeckoLib models, animations, 256x128 textures, glowmasks, and item icons
for Phase 8 Stage 2: Pet Evolution System & Evolved Forms (Flagship Batch).

Generates:
- crystal_fox_evolved (Prismtail Fox)
- ember_drake_evolved (Solarwing Drake)
- galecorn_evolved (Tempestcorn)
- cinder_crag_evolved (Magma Titan)
- textures/item/evolution_shard.png (16x16)
- textures/item/evolution_stone.png (16x16)

Run from the project root:
    python tools/art/make_evolved_pets_art.py
"""
from __future__ import annotations

import json
from pathlib import Path
from typing import Callable

from PIL import Image

from art_lib import (
    Color,
    assert_uv_layout_clean,
    box_faces,
    box_rect,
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
    (96, 152, 168, 255),
    (134, 192, 204, 255),
    (170, 222, 230, 255),
    (204, 240, 244, 255),
    (228, 250, 252, 255),
    (246, 254, 255, 255),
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

STORM_NAVY_RAMP: list[Color] = [
    (18, 26, 54, 255),
    (28, 44, 86, 255),
    (42, 68, 124, 255),
    (62, 98, 166, 255),
    (92, 136, 206, 255),
    (138, 182, 238, 255),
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


class ModelBuilder:
    """Builds a Bedrock .geo.json and matching base + glowmask 256x128 textures."""

    def __init__(self, identifier: str, bounds_w: float, bounds_h: float, bounds_offset_y: float) -> None:
        self.identifier = identifier
        self.bounds_w = bounds_w
        self.bounds_h = bounds_h
        self.bounds_offset_y = bounds_offset_y
        self.packer = UVPacker(SHEET_W, SHEET_H)
        self.sheet = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
        self.glow = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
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
    ) -> None:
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

    def build_and_save(self, name: str) -> None:
        geo = {
            "format_version": "1.12.0",
            "minecraft:geometry": [
                {
                    "description": {
                        "identifier": self.identifier,
                        "texture_width": SHEET_W,
                        "texture_height": SHEET_H,
                        "visible_bounds_width": self.bounds_w,
                        "visible_bounds_height": self.bounds_h,
                        "visible_bounds_offset": [0, self.bounds_offset_y, 0],
                    },
                    "bones": [self.bones[b] for b in self.bone_order],
                }
            ],
        }
        assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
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
# 1. Prismtail Fox (crystal_fox_evolved)
# =====================================================================

def build_crystal_fox_evolved() -> None:
    mb = ModelBuilder("geometry.crystal_fox_evolved", 2.5, 2.0, 0.7)
    slate = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, TWILIGHT_SLATE_RAMP, rivet_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s)
    fur = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, FROST_COAT_RAMP, belly_color=STARLIGHT_CRYSTAL_RAMP[4], seed=s)
    crystal = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, STARLIGHT_CRYSTAL_RAMP, vein_color=PRISM_AMETHYST_RAMP[4], seed=s)
    prism = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, PRISM_AMETHYST_RAMP, vein_color=STARLIGHT_CRYSTAL_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 7, 0])
    # Sculpted slate armored torso + crystal spine ridge + chest mane ruff
    mb.add_cube("body", [-3.5, 5, -5.5], [7, 6, 11], fur)
    mb.add_cube("body", [-4.0, 7.5, -5.0], [8, 4, 5], slate)  # Shoulder armor saddle
    mb.add_cube("body", [-3.0, 4.5, -6.5], [6, 5, 3], crystal, glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})
    mb.add_cube("body", [-1.0, 11.0, -3.5], [2, 2, 7], prism, glow_faces={"top": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})

    # Head + recessed 3D eye sockets + snout + tall ears + floating crown shard
    mb.bone("head", "body", [0, 10, -5.5])
    mb.add_cube("head", [-3.5, 8.5, -10.5], [7, 6, 6], fur)
    mb.add_cube("head", [-2.0, 8.5, -13.0], [4, 3, 3], fur)  # Snout
    # 3D eye bezels + glowing cyan eyes
    mb.add_cube("head", [-3.7, 10.5, -10.8], [2, 2, 2], slate, glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})
    mb.add_cube("head", [1.7, 10.5, -10.8], [2, 2, 2], slate, glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5])})
    # Tall angled ears
    mb.add_cube("head", [-3.5, 14.0, -7.5], [2, 4, 2], prism, rotation=[0, 0, -12], pivot=[-2.5, 14.0, -6.5], glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})
    mb.add_cube("head", [1.5, 14.0, -7.5], [2, 4, 2], prism, rotation=[0, 0, 12], pivot=[2.5, 14.0, -6.5], glow_faces={"front": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5])})
    # Floating prismatic crown shard
    mb.add_cube("head", [-1.0, 16.0, -8.5], [2, 3, 2], crystal, rotation=[15, 45, 0], pivot=[0, 17.5, -7.5], glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5]), "top": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])})

    # 4 legs with slate-crystal greaves
    for lname, lx, lz in [("leg_fl", -3.2, -4.5), ("leg_fr", 1.2, -4.5), ("leg_bl", -3.2, 3.0), ("leg_br", 1.2, 3.0)]:
        mb.bone(lname, "body", [lx + 1, 5, lz + 1])
        mb.add_cube(lname, [lx, 0, lz], [2, 5, 2], slate)
        mb.add_cube(lname, [lx - 0.2, 0, lz - 0.2], [2, 2, 2], crystal, glow_faces={"front": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[4])})

    # Twin fanned crystal-tipped tails
    mb.bone("tail_left", "body", [-1.5, 8.5, 5.5])
    mb.add_cube("tail_left", [-3.0, 7.0, 5.5], [3, 3, 6], fur, rotation=[15, -22, 0], pivot=[-1.5, 8.5, 5.5])
    mb.add_cube("tail_left", [-3.5, 7.5, 10.5], [3, 3, 4], crystal, rotation=[20, -28, 0], pivot=[-1.5, 8.5, 5.5], glow_faces={"top": (STARLIGHT_CRYSTAL_RAMP[3], STARLIGHT_CRYSTAL_RAMP[5]), "back": (STARLIGHT_CRYSTAL_RAMP[4], STARLIGHT_CRYSTAL_RAMP[5])})

    mb.bone("tail_right", "body", [1.5, 8.5, 5.5])
    mb.add_cube("tail_right", [0.0, 7.0, 5.5], [3, 3, 6], fur, rotation=[15, 22, 0], pivot=[1.5, 8.5, 5.5])
    mb.add_cube("tail_right", [0.5, 7.5, 10.5], [3, 3, 4], prism, rotation=[20, 28, 0], pivot=[1.5, 8.5, 5.5], glow_faces={"top": (PRISM_AMETHYST_RAMP[3], PRISM_AMETHYST_RAMP[5]), "back": (PRISM_AMETHYST_RAMP[4], PRISM_AMETHYST_RAMP[5])})

    mb.build_and_save("crystal_fox_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.crystal_fox.idle": _loop_anim({
                "head": {"rotation": ["math.sin(query.anim_time*120)*2.5", 0, 0]},
                "tail_left": {"rotation": ["math.sin(query.anim_time*160)*6", "math.cos(query.anim_time*120)*5", 0]},
                "tail_right": {"rotation": ["math.cos(query.anim_time*160)*6", "-math.cos(query.anim_time*120)*5", 0]},
            }),
            "animation.crystal_fox.walk": _loop_anim({
                "leg_fl": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "tail_left": {"rotation": ["10 + math.sin(query.anim_time*360)*8", 0, 0]},
                "tail_right": {"rotation": ["10 - math.sin(query.anim_time*360)*8", 0, 0]},
            }),
            "animation.crystal_fox.sit": _loop_anim({
                "body": {"position": [0, -3, 0], "rotation": [-12, 0, 0]},
                "leg_bl": {"rotation": [-75, 0, 0]},
                "leg_br": {"rotation": [-75, 0, 0]},
                "tail_left": {"rotation": [5, -18, 0]},
                "tail_right": {"rotation": [5, 18, 0]},
            }),
            "animation.crystal_fox.attack": _once_anim(0.45, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-14, 0, 0], "0.45": [0, 0, 0]}},
                "head": {"rotation": {"0.0": [0, 0, 0], "0.18": [20, 0, 0], "0.45": [0, 0, 0]}},
                "tail_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [25, -25, 0], "0.45": [0, 0, 0]}},
                "tail_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [25, 25, 0], "0.45": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "crystal_fox_evolved.animation.json", anims)


# =====================================================================
# 2. Solarwing Drake (ember_drake_evolved)
# =====================================================================

def build_ember_drake_evolved() -> None:
    mb = ModelBuilder("geometry.ember_drake_evolved", 2.8, 2.2, 0.8)
    obsidian = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, VOLCANIC_OBSIDIAN_RAMP, crack_color=EMBER_FLAME_RAMP[2], seed=s)
    emerald = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, CANOPY_EMERALD_RAMP, belly_color=SUNSTEEL_GOLD_RAMP[3], seed=s)
    gold = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, SUNSTEEL_GOLD_RAMP, rivet_color=EMBER_FLAME_RAMP[4], seed=s)
    flame = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, EMBER_FLAME_RAMP, vein_color=SUNSTEEL_GOLD_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 8, 0])
    mb.add_cube("body", [-4.0, 6, -5.5], [8, 7, 11], emerald)
    mb.add_cube("body", [-3.0, 6.5, -6.5], [6, 5, 2], gold, glow_faces={"front": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4])})  # Chest core
    mb.add_cube("body", [-1.0, 13.0, -4.0], [2, 2, 8], obsidian)  # Dorsal ridge

    # Head + swept sunsteel horns + snout
    mb.bone("head", "body", [0, 12, -5.5])
    mb.add_cube("head", [-3.5, 11.0, -11.0], [7, 6, 6], emerald)
    mb.add_cube("head", [-2.5, 11.0, -14.0], [5, 3, 3], obsidian)
    mb.add_cube("head", [-3.8, 13.2, -11.3], [2, 2, 2], obsidian, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})
    mb.add_cube("head", [1.8, 13.2, -11.3], [2, 2, 2], obsidian, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})
    # Swept horns
    mb.add_cube("head", [-3.5, 16.5, -8.5], [2, 5, 2], gold, rotation=[-28, 0, -14], pivot=[-2.5, 16.5, -7.5])
    mb.add_cube("head", [1.5, 16.5, -8.5], [2, 5, 2], gold, rotation=[-28, 0, 14], pivot=[2.5, 16.5, -7.5])

    # Broad 2-segment Solarwings
    mb.bone("wing_left", "body", [-4.0, 12.0, -2.0])
    mb.add_cube("wing_left", [-12.0, 11.0, -2.0], [8, 2, 2], obsidian, rotation=[0, 0, 14], pivot=[-4.0, 12.0, -1.0])
    mb.add_cube("wing_left", [-13.0, 8.0, -1.0], [9, 4, 1], flame, rotation=[0, 0, 10], pivot=[-4.0, 12.0, -1.0], glow_faces={"front": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4]), "back": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4])})

    mb.bone("wing_right", "body", [4.0, 12.0, -2.0])
    mb.add_cube("wing_right", [4.0, 11.0, -2.0], [8, 2, 2], obsidian, rotation=[0, 0, -14], pivot=[4.0, 12.0, -1.0])
    mb.add_cube("wing_right", [4.0, 8.0, -1.0], [9, 4, 1], flame, rotation=[0, 0, -10], pivot=[4.0, 12.0, -1.0], glow_faces={"front": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4]), "back": (EMBER_FLAME_RAMP[2], EMBER_FLAME_RAMP[4])})

    # 4 legs
    for lname, lx, lz in [("leg_fl", -3.8, -4.5), ("leg_fr", 1.8, -4.5), ("leg_bl", -3.8, 3.0), ("leg_br", 1.8, 3.0)]:
        mb.bone(lname, "body", [lx + 1, 6, lz + 1])
        mb.add_cube(lname, [lx, 0, lz], [2, 6, 2], obsidian)
        mb.add_cube(lname, [lx - 0.2, 0, lz - 0.5], [2, 2, 3], gold)

    # Forked blazing tail
    mb.bone("tail", "body", [0, 9.0, 5.5])
    mb.add_cube("tail", [-2.0, 7.5, 5.5], [4, 3, 6], emerald)
    mb.add_cube("tail", [-3.0, 8.0, 10.5], [2, 2, 5], flame, rotation=[8, -18, 0], pivot=[0, 9.0, 10.5], glow_faces={"top": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})
    mb.add_cube("tail", [1.0, 8.0, 10.5], [2, 2, 5], flame, rotation=[8, 18, 0], pivot=[0, 9.0, 10.5], glow_faces={"top": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})

    mb.build_and_save("ember_drake_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.ember_drake.idle": _loop_anim({
                "wing_left": {"rotation": [0, 0, "math.sin(query.anim_time*180)*12"]},
                "wing_right": {"rotation": [0, 0, "-math.sin(query.anim_time*180)*12"]},
                "tail": {"rotation": ["math.sin(query.anim_time*140)*5", "math.cos(query.anim_time*110)*6", 0]},
            }),
            "animation.ember_drake.walk": _loop_anim({
                "leg_fl": {"rotation": ["math.sin(query.anim_time*340)*30", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*340)*30", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*340)*30", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*340)*30", 0, 0]},
                "wing_left": {"rotation": [0, 0, "10 + math.sin(query.anim_time*340)*16"]},
                "wing_right": {"rotation": [0, 0, "-10 - math.sin(query.anim_time*340)*16"]},
            }),
            "animation.ember_drake.sit": _loop_anim({
                "body": {"position": [0, -3.5, 0], "rotation": [-10, 0, 0]},
                "wing_left": {"rotation": [0, 18, 22]},
                "wing_right": {"rotation": [0, -18, -22]},
            }),
            "animation.ember_drake.attack": _once_anim(0.45, {
                "head": {"rotation": {"0.0": [0, 0, 0], "0.15": [-22, 0, 0], "0.3": [18, 0, 0], "0.45": [0, 0, 0]}},
                "wing_left": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, -24], "0.45": [0, 0, 0]}},
                "wing_right": {"rotation": {"0.0": [0, 0, 0], "0.2": [0, 0, 24], "0.45": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "ember_drake_evolved.animation.json", anims)


# =====================================================================
# 3. Tempestcorn (galecorn_evolved)
# =====================================================================

def build_galecorn_evolved() -> None:
    mb = ModelBuilder("geometry.galecorn_evolved", 2.6, 2.2, 0.75)
    navy = lambda img, u, v, w, h, d, s: paint_forged_metal(img, u, v, w, h, d, STORM_NAVY_RAMP, rivet_color=SKY_CYAN_RAMP[4], seed=s)
    ivory = lambda img, u, v, w, h, d, s: paint_organic_shaded(img, u, v, w, h, d, CLOUD_IVORY_RAMP, belly_color=SKY_CYAN_RAMP[4], seed=s)
    cyan = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, SKY_CYAN_RAMP, vein_color=CLOUD_IVORY_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 8, 0])
    mb.add_cube("body", [-3.5, 6, -5.5], [7, 6, 11], ivory)
    mb.add_cube("body", [-4.0, 8.0, -5.0], [8, 4, 5], navy)  # Storm barding
    # Shoulder wind-crest winglets
    mb.add_cube("body", [-6.5, 9.0, -3.5], [3, 4, 3], cyan, rotation=[0, 0, 18], pivot=[-4.0, 10.0, -2.0], glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})
    mb.add_cube("body", [3.5, 9.0, -3.5], [3, 4, 3], cyan, rotation=[0, 0, -18], pivot=[4.0, 10.0, -2.0], glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})

    # Head + tall spiral storm horn
    mb.bone("head", "body", [0, 11, -5.5])
    mb.add_cube("head", [-3.5, 10.0, -11.0], [7, 6, 6], ivory)
    mb.add_cube("head", [-2.0, 10.0, -13.5], [4, 3, 3], ivory)
    mb.add_cube("head", [-3.7, 12.2, -11.3], [2, 2, 2], navy, glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})
    mb.add_cube("head", [1.7, 12.2, -11.3], [2, 2, 2], navy, glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})
    # Tall angled unicorn storm horn
    mb.add_cube("head", [-1.0, 15.5, -10.5], [2, 6, 2], cyan, rotation=[22, 0, 0], pivot=[0, 15.5, -9.5], glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5]), "top": (SKY_CYAN_RAMP[4], SKY_CYAN_RAMP[5])})

    # 4 legs with glowing storm hooves
    for lname, lx, lz in [("leg_fl", -3.2, -4.5), ("leg_fr", 1.2, -4.5), ("leg_bl", -3.2, 3.0), ("leg_br", 1.2, 3.0)]:
        mb.bone(lname, "body", [lx + 1, 6, lz + 1])
        mb.add_cube(lname, [lx, 0, lz], [2, 6, 2], navy)
        mb.add_cube(lname, [lx - 0.2, 0, lz - 0.2], [2, 2, 2], cyan, glow_faces={"front": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})

    # Expansive layered cyclone-plume tail
    mb.bone("tail", "body", [0, 9.5, 5.5])
    mb.add_cube("tail", [-3.0, 7.5, 5.5], [6, 5, 5], ivory, rotation=[12, 0, 0], pivot=[0, 9.5, 5.5])
    mb.add_cube("tail", [-4.0, 8.5, 9.5], [8, 5, 4], cyan, rotation=[18, 0, 0], pivot=[0, 9.5, 5.5], glow_faces={"top": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5]), "back": (SKY_CYAN_RAMP[3], SKY_CYAN_RAMP[5])})

    mb.build_and_save("galecorn_evolved")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.galecorn.idle": _loop_anim({
                "head": {"rotation": ["math.sin(query.anim_time*120)*3", 0, 0]},
                "tail": {"rotation": ["math.sin(query.anim_time*170)*7", "math.cos(query.anim_time*130)*8", 0]},
            }),
            "animation.galecorn.walk": _loop_anim({
                "leg_fl": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_br": {"rotation": ["math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_fr": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "leg_bl": {"rotation": ["-math.sin(query.anim_time*360)*32", 0, 0]},
                "tail": {"rotation": ["10", "math.sin(query.anim_time*360)*12", 0]},
            }),
            "animation.galecorn.sit": _loop_anim({
                "body": {"position": [0, -3.5, 0], "rotation": [-12, 0, 0]},
                "leg_bl": {"rotation": [-75, 0, 0]},
                "leg_br": {"rotation": [-75, 0, 0]},
            }),
            "animation.galecorn.attack": _once_anim(0.5, {
                "body": {"rotation": {"0.0": [0, 0, 0], "0.25": [0, 180, 0], "0.5": [0, 360, 0]}},
                "tail": {"rotation": {"0.0": [0, 0, 0], "0.25": [20, 0, 0], "0.5": [0, 0, 0]}},
            }),
        },
    }
    _save_json(ANIM_DIR / "galecorn_evolved.animation.json", anims)


# =====================================================================
# 4. Magma Titan (cinder_crag_evolved)
# =====================================================================

def build_cinder_crag_evolved() -> None:
    mb = ModelBuilder("geometry.cinder_crag_evolved", 2.8, 2.6, 0.9)
    basalt = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, BASALT_CHAR_RAMP, crack_color=EMBER_FLAME_RAMP[2], seed=s)
    crimson = lambda img, u, v, w, h, d, s: paint_weathered_stone(img, u, v, w, h, d, CRIMSON_STONE_RAMP, crack_color=EMBER_FLAME_RAMP[3], seed=s)
    magma = lambda img, u, v, w, h, d, s: paint_faceted_crystal(img, u, v, w, h, d, EMBER_FLAME_RAMP, vein_color=SUNSTEEL_GOLD_RAMP[5], seed=s)

    mb.bone("root", None, [0, 0, 0])
    mb.bone("body", "root", [0, 10, 0])
    # Heavy volcanic-basalt torso + glowing furnace core
    mb.add_cube("body", [-5.5, 7, -4.5], [11, 10, 9], basalt)
    mb.add_cube("body", [-3.5, 9.0, -5.2], [7, 5, 2], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5])})
    # Broad beveled magma shoulder pauldrons
    mb.add_cube("body", [-8.5, 13.0, -4.0], [4, 5, 8], crimson, rotation=[0, 0, 12], pivot=[-5.5, 15.0, 0])
    mb.add_cube("body", [4.5, 13.0, -4.0], [4, 5, 8], crimson, rotation=[0, 0, -12], pivot=[5.5, 15.0, 0])

    # Head / furnace visor + 5-spire blazing lava crown
    mb.bone("head", "body", [0, 17, 0])
    mb.add_cube("head", [-4.0, 17.0, -4.0], [8, 5, 8], crimson)
    mb.add_cube("head", [-3.0, 18.5, -4.5], [6, 2, 2], magma, glow_faces={"front": (EMBER_FLAME_RAMP[4], EMBER_FLAME_RAMP[5])})
    # 5 angled crown spires
    for sx, sz, rz in [(-3.5, -1.0, -16), (0.0, -2.5, 0), (3.5, -1.0, 16), (-2.0, 2.0, -10), (2.0, 2.0, 10)]:
        mb.add_cube("head", [sx - 1.0, 22.0, sz - 1.0], [2, 4, 2], magma, rotation=[0, 0, rz], pivot=[sx, 22.0, sz], glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[5]), "top": (EMBER_FLAME_RAMP[4], EMBER_FLAME_RAMP[5])})

    # Heavy gauntlet arms
    mb.bone("arm_left", "body", [-7.5, 14, 0])
    mb.add_cube("arm_left", [-9.5, 6, -2.0], [4, 8, 4], basalt)
    mb.add_cube("arm_left", [-10.0, 4, -2.5], [5, 3, 5], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[4])})

    mb.bone("arm_right", "body", [7.5, 14, 0])
    mb.add_cube("arm_right", [5.5, 6, -2.0], [4, 8, 4], basalt)
    mb.add_cube("arm_right", [5.0, 4, -2.5], [5, 3, 5], magma, glow_faces={"front": (EMBER_FLAME_RAMP[3], EMBER_FLAME_RAMP[4])})

    # Pillar legs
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
# 5. Item Icons (16x16): evolution_shard.png & evolution_stone.png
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
        "o": (24, 18, 36, 255),      # dark slate outline
        "s": (56, 42, 94, 255),      # slate body
        "S": (92, 72, 138, 255),     # slate highlight
        "c": (46, 184, 176, 255),    # starlight teal
        "C": (138, 250, 246, 255),   # bright cyan
        "w": (236, 254, 255, 255),   # white glint
        "g": (204, 112, 26, 255),    # sunsteel gold dark
        "G": (255, 178, 64, 255),    # sunsteel gold bright
        "y": (255, 242, 186, 255),   # gold core highlight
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
        "....oSsccssO....".replace("O", "o"),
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
    build_crystal_fox_evolved()
    build_ember_drake_evolved()
    build_galecorn_evolved()
    build_cinder_crag_evolved()
    build_item_icons()
    print("Generated 4 flagship evolved pet models/textures/glowmasks/animations and 2 item icons.")


if __name__ == "__main__":
    main()
