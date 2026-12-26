"""Generates Pass-1 Art-Gate 256x128 GeckoLib models, animations, textures, and glowmasks
for Phase 8 Stage 3 (Rideable Adult Dragon Mounts) plus the 16x16 Dragon Saddle item sprite:
- canopy_dragon_adult: 4-legged Canopy Sky-Wyvern with leather & Sunsteel saddle + bridle
- amber_dragon_adult: bipedal Amber Flame-Wyvern with dark-steel & amber saddle + magma vents
- storm_dragon_adult: sleek Storm Sky-Dragon with Starlight-trimmed saddle + lightning ribs
- item/dragon_saddle.png: 16x16 winged dragon saddle icon
"""
from __future__ import annotations

import json
from pathlib import Path

from PIL import Image, ImageDraw

from art_lib import (
    assert_uv_layout_clean,
    box_faces,
    box_rect,
    paint_faceted_crystal,
    paint_forged_metal,
    paint_organic_shaded,
    paint_weathered_stone,
    put_px,
)
from make_dragons_art import (
    AMBER_HORN_RAMP,
    AMBER_OBSIDIAN_RAMP,
    DARK_CLAW_RAMP,
    ELECTRIC_GOLD_RAMP,
    EMBER_WING_RAMP,
    EMERALD_BELLY_RAMP,
    JUNGLE_SCALE_RAMP,
    MOLTEN_BELLY_RAMP,
    STORM_CYAN_BELLY_RAMP,
    STORM_INDIGO_RAMP,
    STORM_WING_RAMP,
    WING_MEMBRANE_RAMP,
)

ASSETS = Path("src/main/resources/assets/artilian")
GEO_DIR = ASSETS / "geo" / "entity"
ANIM_DIR = ASSETS / "animations" / "entity"
TEX_DIR = ASSETS / "textures" / "entity"
ITEM_TEX_DIR = ASSETS / "textures" / "item"

SHEET_W = 256
SHEET_H = 128

SADDLE_LEATHER_RAMP = [
    (52, 28, 16, 255),
    (74, 40, 22, 255),
    (98, 54, 30, 255),
    (124, 70, 40, 255),
    (150, 88, 52, 255),
    (176, 110, 68, 255),
]

SADDLE_DARK_STEEL_RAMP = [
    (22, 20, 28, 255),
    (36, 32, 44, 255),
    (52, 46, 62, 255),
    (72, 64, 84, 255),
    (96, 86, 112, 255),
    (124, 112, 142, 255),
]

SUNSTEEL_TRIM_RAMP = [
    (138, 72, 12, 255),
    (184, 102, 18, 255),
    (224, 134, 28, 255),
    (255, 159, 56, 255),
    (255, 198, 102, 255),
    (255, 232, 164, 255),
]

STARLIGHT_TRIM_RAMP = [
    (18, 92, 92, 255),
    (28, 134, 130, 255),
    (42, 178, 164, 255),
    (56, 217, 192, 255),
    (118, 240, 222, 255),
    (188, 252, 244, 255),
]


class ShelfPacker:
    """Packs cube UV rectangles onto a 256x128 sheet with 1px padding and zero overlap."""

    def __init__(self, width: int = SHEET_W, height: int = SHEET_H) -> None:
        self.width = width
        self.height = height
        self.x = 0
        self.y = 0
        self.row_h = 0

    def alloc(self, size: list[float]) -> list[int]:
        w = max(1, int(round(size[0])))
        h = max(1, int(round(size[1])))
        d = max(1, int(round(size[2])))
        _, _, rw, rh = box_rect(0, 0, w, h, d)
        if self.x + rw > self.width:
            self.x = 0
            self.y += self.row_h + 1
            self.row_h = 0
        if self.y + rh > self.height:
            raise ValueError(f"UV sheet overflow at {self.x},{self.y} needing {rw}x{rh}")
        uv = [self.x, self.y]
        self.x += rw + 1
        self.row_h = max(self.row_h, rh)
        return uv


def _save_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def _cube(
    packer: ShelfPacker,
    origin: list[float],
    size: list[float],
    meta: list[dict],
    *,
    role: str,
    style: str = "organic",
    glow_faces: set[str] | None = None,
    glow_kind: str = "primary",
    rotation: list[float] | None = None,
) -> dict:
    uv = packer.alloc(size)
    c: dict = {"origin": origin, "size": size, "uv": uv}
    if rotation is not None:
        c["rotation"] = rotation
        c["pivot"] = [
            origin[0] + size[0] * 0.5,
            origin[1] + size[1] * 0.5,
            origin[2] + size[2] * 0.5,
        ]
    meta.append(
        {
            "uv": uv,
            "size": size,
            "role": role,
            "style": style,
            "glow_faces": glow_faces or set(),
            "glow_kind": glow_kind,
        }
    )
    return c


def _build_canopy_adult_geo() -> tuple[dict, list[dict]]:
    """4-legged Canopy Sky-Wyvern with 3D saddle, backrest, stirrups, and bridle."""
    p = ShelfPacker()
    meta: list[dict] = []

    def c(origin, size, role, style="organic", glow_faces=None, glow_kind="primary", rotation=None):
        return _cube(p, origin, size, meta, role=role, style=style, glow_faces=glow_faces, glow_kind=glow_kind, rotation=rotation)

    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {
            "name": "body",
            "parent": "root",
            "pivot": [0, 15, 0],
            "cubes": [
                c([-6.5, 11.5, -11], [13, 10.5, 13], "scale"),
                c([-3.5, 12.5, -11.8], [7, 6.5, 2], "accent", "crystal", {"front", "top", "east", "west"}),
                c([-5, 12, 2], [10, 8.5, 9.5], "scale"),
                c([-1, 22, 4], [2, 4, 5], "accent", "crystal", {"top", "east", "west"}, rotation=[-16, 0, 0]),
                # 3D Riding Saddle + Backrest + Pommel + Stirrups
                c([-5.5, 21.8, -6.5], [11, 2.2, 9.5], "saddle_base", "organic"),
                c([-4.8, 24.0, 0.8], [9.6, 3.2, 2.4], "saddle_trim", "metal", {"top", "front"}, "secondary", rotation=[-12, 0, 0]),
                c([-3.8, 23.6, -6.8], [7.6, 2.4, 2.2], "saddle_trim", "metal", {"top"}, "primary", rotation=[10, 0, 0]),
                c([-1.8, 24.2, -5.8], [3.6, 2.0, 2.0], "accent", "crystal", {"top", "front", "east", "west"}, "secondary"),
                c([5.5, 16.5, -3.5], [1.6, 5.5, 2.5], "saddle_trim", "metal"),
                c([-7.1, 16.5, -3.5], [1.6, 5.5, 2.5], "saddle_trim", "metal"),
            ],
        },
        {
            "name": "neck_base",
            "parent": "body",
            "pivot": [0, 19, -10],
            "cubes": [c([-3.2, 17, -16.5], [6.4, 7.5, 7.5], "scale", rotation=[-22, 0, 0])],
        },
        {
            "name": "neck_upper",
            "parent": "neck_base",
            "pivot": [0, 23, -15.5],
            "cubes": [
                c([-2.6, 22, -20.5], [5.2, 7.5, 6.2], "scale", rotation=[12, 0, 0]),
                c([-1, 28, -19.5], [2, 3.5, 4.5], "accent", "crystal", {"top", "front"}, rotation=[-15, 0, 0]),
            ],
        },
        {
            "name": "head",
            "parent": "neck_upper",
            "pivot": [0, 28, -19.5],
            "cubes": [
                c([-4.2, 26, -27.5], [8.4, 6.2, 8], "scale"),
                c([-3.2, 27.2, -33.8], [6.4, 4, 6.5], "scale"),
                c([-3.5, 27.6, -32.2], [7, 3.6, 1.8], "saddle_trim", "metal"),
                c([1.6, 30.8, -29], [3, 1.6, 4.2], "belly", rotation=[0, 0, 10]),
                c([-4.6, 30.8, -29], [3, 1.6, 4.2], "belly", rotation=[0, 0, -10]),
                c([3.0, 28.4, -28], [1.6, 2.2, 2.5], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([-4.6, 28.4, -28], [1.6, 2.2, 2.5], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([2.4, 31.4, -24], [2.2, 7, 2.2], "accent", "crystal", {"top"}, "primary", rotation=[-28, 12, 12]),
                c([-4.6, 31.4, -24], [2.2, 7, 2.2], "accent", "crystal", {"top"}, "primary", rotation=[-28, -12, -12]),
                c([-1, 32, -25.2], [2, 3.5, 5], "belly", "crystal", {"top"}, "secondary", rotation=[-20, 0, 0]),
            ],
        },
        {
            "name": "jaw",
            "parent": "head",
            "pivot": [0, 26.8, -26.5],
            "cubes": [c([-2.6, 25.2, -33.2], [5.2, 2.2, 6.8], "belly")],
        },
        {
            "name": "left_wing_inner",
            "parent": "body",
            "pivot": [6, 21, -6.5],
            "rotation": [0, 0, -8],
            "cubes": [
                c([6, 20, -7.5], [13, 2.6, 2.6], "scale"),
                c([6, 20.8, -5], [13, 1, 10.5], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "left_wing_outer",
            "parent": "left_wing_inner",
            "pivot": [19, 21.2, -6.5],
            "rotation": [0, 0, 14],
            "cubes": [
                c([19, 20.2, -7.3], [15, 2, 2.2], "scale", rotation=[0, -10, 0]),
                c([18, 21.2, -9.5], [1.6, 1.6, 3.2], "claw", "metal", rotation=[15, 0, 0]),
                c([19, 20.8, -5.2], [15, 1, 9.5], "wing", "organic", {"top"}, "secondary", rotation=[0, -10, 0]),
            ],
        },
        {
            "name": "right_wing_inner",
            "parent": "body",
            "pivot": [-6, 21, -6.5],
            "rotation": [0, 0, 8],
            "cubes": [
                c([-19, 20, -7.5], [13, 2.6, 2.6], "scale"),
                c([-19, 20.8, -5], [13, 1, 10.5], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "right_wing_outer",
            "parent": "right_wing_inner",
            "pivot": [-19, 21.2, -6.5],
            "rotation": [0, 0, -14],
            "cubes": [
                c([-34, 20.2, -7.3], [15, 2, 2.2], "scale", rotation=[0, 10, 0]),
                c([-19.6, 21.2, -9.5], [1.6, 1.6, 3.2], "claw", "metal", rotation=[15, 0, 0]),
                c([-34, 20.8, -5.2], [15, 1, 9.5], "wing", "organic", {"top"}, "secondary", rotation=[0, 10, 0]),
            ],
        },
        {
            "name": "front_left_leg",
            "parent": "body",
            "pivot": [6, 12.5, -7.5],
            "cubes": [
                c([4.2, 2, -9.5], [3.8, 10.5, 4.2], "scale"),
                c([3.8, 0, -11.5], [4.6, 2, 5.2], "claw", "metal"),
            ],
        },
        {
            "name": "front_right_leg",
            "parent": "body",
            "pivot": [-6, 12.5, -7.5],
            "cubes": [
                c([-8.0, 2, -9.5], [3.8, 10.5, 4.2], "scale"),
                c([-8.4, 0, -11.5], [4.6, 2, 5.2], "claw", "metal"),
            ],
        },
        {
            "name": "back_left_leg",
            "parent": "body",
            "pivot": [5, 12.5, 8],
            "cubes": [
                c([3.2, 2, 6], [4.2, 10.5, 5.2], "scale"),
                c([2.7, 0, 4], [5.2, 2, 6.2], "claw", "metal"),
            ],
        },
        {
            "name": "back_right_leg",
            "parent": "body",
            "pivot": [-5, 12.5, 8],
            "cubes": [
                c([-7.4, 2, 6], [4.2, 10.5, 5.2], "scale"),
                c([-7.9, 0, 4], [5.2, 2, 6.2], "claw", "metal"),
            ],
        },
        {
            "name": "tail_1",
            "parent": "body",
            "pivot": [0, 15.5, 11.5],
            "cubes": [
                c([-3.2, 13, 11.5], [6.4, 5.2, 9], "scale"),
                c([-0.9, 18.2, 13.5], [1.8, 3.2, 4], "accent", "crystal", {"top"}, "primary", rotation=[-16, 0, 0]),
            ],
        },
        {
            "name": "tail_2",
            "parent": "tail_1",
            "pivot": [0, 15.5, 20.5],
            "cubes": [
                c([-2.4, 13.6, 20.5], [4.8, 4.2, 9], "scale"),
                c([-0.9, 17.8, 22.5], [1.8, 2.8, 4], "accent", "crystal", {"top"}, "primary", rotation=[-16, 0, 0]),
            ],
        },
        {
            "name": "tail_3",
            "parent": "tail_2",
            "pivot": [0, 15.5, 29.5],
            "cubes": [
                c([-1.6, 14.2, 29.5], [3.2, 3, 8], "scale"),
                c([-3.4, 15, 34.5], [6.8, 1.4, 5.5], "belly", "crystal", {"top", "east", "west"}, "secondary"),
            ],
        },
    ]

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.canopy_dragon_adult",
                    "texture_width": SHEET_W,
                    "texture_height": SHEET_H,
                    "visible_bounds_width": 6,
                    "visible_bounds_height": 4,
                    "visible_bounds_offset": [0, 1.5, 0],
                },
                "bones": bones,
            }
        ],
    }
    assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
    return geo, meta


def _build_amber_adult_geo() -> tuple[dict, list[dict]]:
    """Bipedal Amber Flame-Wyvern with dark-steel & amber saddle, magma vents, and stinger tail."""
    p = ShelfPacker()
    meta: list[dict] = []

    def c(origin, size, role, style="organic", glow_faces=None, glow_kind="primary", rotation=None):
        return _cube(p, origin, size, meta, role=role, style=style, glow_faces=glow_faces, glow_kind=glow_kind, rotation=rotation)

    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {
            "name": "body",
            "parent": "root",
            "pivot": [0, 17, 0],
            "cubes": [
                c([-6.8, 13.5, -10.5], [13.6, 11.5, 13], "scale", "stone"),
                c([-4.2, 14.2, -11.4], [8.4, 7.5, 2.2], "belly", "crystal", {"front", "top", "east", "west"}, "primary"),
                c([-5.2, 14, 2.5], [10.4, 9, 9], "scale", "stone"),
                c([-1.2, 24.5, 4.5], [2.4, 4.5, 5], "accent", "crystal", {"top", "east", "west"}, "secondary", rotation=[-18, 0, 0]),
                # Armored Dark-Steel & Ember Saddle
                c([-5.8, 24.5, -6.2], [11.6, 2.2, 9.5], "saddle_base", "metal"),
                c([-5.0, 26.5, 1.0], [10.0, 3.6, 2.4], "saddle_trim", "metal", {"top", "front"}, "primary", rotation=[-14, 0, 0]),
                c([-4.0, 26.2, -6.5], [8.0, 2.6, 2.2], "saddle_trim", "metal", {"top"}, "secondary", rotation=[12, 0, 0]),
                c([-2.0, 26.8, -5.5], [4.0, 2.2, 2.2], "accent", "crystal", {"top", "front", "east", "west"}, "primary"),
                c([5.8, 18.8, -3.2], [1.6, 5.5, 2.5], "saddle_trim", "metal"),
                c([-7.4, 18.8, -3.2], [1.6, 5.5, 2.5], "saddle_trim", "metal"),
            ],
        },
        {
            "name": "neck_base",
            "parent": "body",
            "pivot": [0, 22, -9.5],
            "cubes": [c([-3.4, 20, -16], [6.8, 7.8, 7.5], "scale", "stone", rotation=[-24, 0, 0])],
        },
        {
            "name": "neck_upper",
            "parent": "neck_base",
            "pivot": [0, 26, -15],
            "cubes": [
                c([-2.8, 25, -20], [5.6, 7.5, 6.2], "scale", "stone", rotation=[14, 0, 0]),
                c([-1.1, 31, -19], [2.2, 3.5, 4.5], "accent", "crystal", {"top", "front"}, "primary", rotation=[-16, 0, 0]),
            ],
        },
        {
            "name": "head",
            "parent": "neck_upper",
            "pivot": [0, 31, -19],
            "cubes": [
                c([-4.5, 29, -27], [9, 6.5, 8], "scale", "stone"),
                c([-3.4, 30.2, -33.5], [6.8, 4.2, 6.5], "scale", "stone"),
                c([-3.7, 30.6, -32], [7.4, 3.6, 1.8], "saddle_trim", "metal"),
                c([3.2, 31.4, -27.5], [1.6, 2.4, 2.6], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([-4.8, 31.4, -27.5], [1.6, 2.4, 2.6], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([2.6, 34.4, -23.5], [2.2, 7.5, 2.2], "accent", "crystal", {"top"}, "primary", rotation=[-30, 14, 14]),
                c([-4.8, 34.4, -23.5], [2.2, 7.5, 2.2], "accent", "crystal", {"top"}, "primary", rotation=[-30, -14, -14]),
                c([-1.2, 35, -24.8], [2.4, 4, 5.5], "belly", "crystal", {"top"}, "secondary", rotation=[-22, 0, 0]),
            ],
        },
        {
            "name": "jaw",
            "parent": "head",
            "pivot": [0, 29.8, -26],
            "cubes": [c([-2.8, 28, -32.8], [5.6, 2.4, 6.8], "belly", "stone")],
        },
        {
            "name": "left_wing_inner",
            "parent": "body",
            "pivot": [6.5, 23, -6.5],
            "rotation": [0, 0, -10],
            "cubes": [
                c([6.5, 22, -7.8], [14, 3, 3], "scale", "stone"),
                c([6.5, 22.8, -4.8], [14, 1, 11], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "left_wing_outer",
            "parent": "left_wing_inner",
            "pivot": [20.5, 23.2, -6.5],
            "rotation": [0, 0, 18],
            "cubes": [
                c([20.5, 22.2, -7.5], [16, 2.4, 2.4], "scale", "stone", rotation=[0, -12, 0]),
                c([19.5, 23.2, -10], [1.8, 1.8, 3.6], "claw", "metal", rotation=[18, 0, 0]),
                c([20.5, 22.8, -5.2], [16, 1, 10], "wing", "organic", {"top"}, "secondary", rotation=[0, -12, 0]),
            ],
        },
        {
            "name": "right_wing_inner",
            "parent": "body",
            "pivot": [-6.5, 23, -6.5],
            "rotation": [0, 0, 10],
            "cubes": [
                c([-20.5, 22, -7.8], [14, 3, 3], "scale", "stone"),
                c([-20.5, 22.8, -4.8], [14, 1, 11], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "right_wing_outer",
            "parent": "right_wing_inner",
            "pivot": [-20.5, 23.2, -6.5],
            "rotation": [0, 0, -18],
            "cubes": [
                c([-36.5, 22.2, -7.5], [16, 2.4, 2.4], "scale", "stone", rotation=[0, 12, 0]),
                c([-21.3, 23.2, -10], [1.8, 1.8, 3.6], "claw", "metal", rotation=[18, 0, 0]),
                c([-36.5, 22.8, -5.2], [16, 1, 10], "wing", "organic", {"top"}, "secondary", rotation=[0, 12, 0]),
            ],
        },
        {
            "name": "back_left_leg",
            "parent": "body",
            "pivot": [5.5, 14, 3.5],
            "cubes": [
                c([3.8, 2.2, 1.2], [4.6, 12.2, 5.8], "scale", "stone"),
                c([3.2, 0, -1.2], [5.8, 2.2, 7.2], "claw", "metal"),
            ],
        },
        {
            "name": "back_right_leg",
            "parent": "body",
            "pivot": [-5.5, 14, 3.5],
            "cubes": [
                c([-8.4, 2.2, 1.2], [4.6, 12.2, 5.8], "scale", "stone"),
                c([-9.0, 0, -1.2], [5.8, 2.2, 7.2], "claw", "metal"),
            ],
        },
        {
            "name": "tail_1",
            "parent": "body",
            "pivot": [0, 17, 11.5],
            "cubes": [
                c([-3.4, 14.5, 11.5], [6.8, 5.5, 9.5], "scale", "stone"),
                c([-1, 20, 13.5], [2, 3.5, 4], "accent", "crystal", {"top"}, "primary", rotation=[-16, 0, 0]),
            ],
        },
        {
            "name": "tail_2",
            "parent": "tail_1",
            "pivot": [0, 17, 21],
            "cubes": [
                c([-2.4, 15, 21], [4.8, 4.4, 9.5], "scale", "stone"),
                c([-0.9, 19.4, 23], [1.8, 3, 4], "accent", "crystal", {"top"}, "primary", rotation=[-16, 0, 0]),
            ],
        },
        {
            "name": "tail_3",
            "parent": "tail_2",
            "pivot": [0, 17, 30.5],
            "cubes": [
                c([-1.6, 15.6, 30.5], [3.2, 3.2, 8.5], "scale", "stone"),
                c([-3.8, 16.4, 36.5], [7.6, 1.8, 6.2], "belly", "crystal", {"top", "east", "west", "south"}, "primary"),
            ],
        },
    ]

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.amber_dragon_adult",
                    "texture_width": SHEET_W,
                    "texture_height": SHEET_H,
                    "visible_bounds_width": 6,
                    "visible_bounds_height": 4,
                    "visible_bounds_offset": [0, 1.5, 0],
                },
                "bones": bones,
            }
        ],
    }
    assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
    return geo, meta


def _build_storm_adult_geo() -> tuple[dict, list[dict]]:
    """Sleek Storm Sky-Dragon with Starlight-trimmed saddle, lightning ribs, and forked tail."""
    p = ShelfPacker()
    meta: list[dict] = []

    def c(origin, size, role, style="organic", glow_faces=None, glow_kind="primary", rotation=None):
        return _cube(p, origin, size, meta, role=role, style=style, glow_faces=glow_faces, glow_kind=glow_kind, rotation=rotation)

    bones = [
        {"name": "root", "pivot": [0, 0, 0]},
        {
            "name": "body",
            "parent": "root",
            "pivot": [0, 15, 0],
            "cubes": [
                c([-5.8, 11.8, -11.5], [11.6, 9.6, 14], "scale"),
                c([-3.2, 12.6, -12.3], [6.4, 6.2, 2], "belly", "crystal", {"front", "top", "east", "west"}, "secondary"),
                c([-4.6, 12.2, 2.5], [9.2, 8.0, 9.5], "scale"),
                c([-0.9, 21.6, 4.5], [1.8, 4.2, 5], "accent", "crystal", {"top", "east", "west"}, "primary", rotation=[-20, 0, 0]),
                # Aerodynamic Starlight-trimmed Saddle
                c([-5.0, 21.2, -6.5], [10.0, 2.0, 9.5], "saddle_base", "organic"),
                c([-4.4, 23.2, 0.8], [8.8, 3.0, 2.2], "saddle_trim", "metal", {"top", "front"}, "secondary", rotation=[-12, 0, 0]),
                c([-3.5, 22.8, -6.8], [7.0, 2.4, 2.0], "saddle_trim", "metal", {"top"}, "primary", rotation=[10, 0, 0]),
                c([-1.6, 23.4, -5.8], [3.2, 2.0, 2.0], "accent", "crystal", {"top", "front", "east", "west"}, "primary"),
                c([5.0, 16.2, -3.5], [1.5, 5.0, 2.4], "saddle_trim", "metal"),
                c([-6.5, 16.2, -3.5], [1.5, 5.0, 2.4], "saddle_trim", "metal"),
            ],
        },
        {
            "name": "neck_base",
            "parent": "body",
            "pivot": [0, 19, -10.5],
            "cubes": [c([-2.8, 17, -17.5], [5.6, 6.8, 8], "scale", rotation=[-20, 0, 0])],
        },
        {
            "name": "neck_upper",
            "parent": "neck_base",
            "pivot": [0, 23, -16.5],
            "cubes": [
                c([-2.4, 22, -22], [4.8, 6.8, 6.5], "scale", rotation=[12, 0, 0]),
                c([-0.9, 28, -21], [1.8, 3.5, 4.5], "accent", "crystal", {"top", "front"}, "primary", rotation=[-18, 0, 0]),
            ],
        },
        {
            "name": "head",
            "parent": "neck_upper",
            "pivot": [0, 28, -21],
            "cubes": [
                c([-3.8, 26, -29], [7.6, 5.8, 8], "scale"),
                c([-2.8, 27, -36], [5.6, 3.6, 7], "scale"),
                c([-3.1, 27.4, -34.2], [6.2, 3.2, 1.8], "saddle_trim", "metal"),
                c([2.8, 28.2, -29.5], [1.5, 2.1, 2.4], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([-4.3, 28.2, -29.5], [1.5, 2.1, 2.4], "accent", "crystal", {"front", "east", "west", "top"}, "primary"),
                c([2.2, 31, -25], [1.8, 8, 2], "accent", "crystal", {"top"}, "primary", rotation=[-38, 14, 14]),
                c([-4.0, 31, -25], [1.8, 8, 2], "accent", "crystal", {"top"}, "primary", rotation=[-38, -14, -14]),
                c([-0.9, 31.8, -26.5], [1.8, 3.5, 5], "belly", "crystal", {"top"}, "secondary", rotation=[-24, 0, 0]),
            ],
        },
        {
            "name": "jaw",
            "parent": "head",
            "pivot": [0, 26.6, -28],
            "cubes": [c([-2.2, 25, -35.2], [4.4, 2, 7.2], "belly")],
        },
        {
            "name": "left_wing_inner",
            "parent": "body",
            "pivot": [5.5, 20.5, -7],
            "rotation": [0, 0, -6],
            "cubes": [
                c([5.5, 19.6, -8], [14, 2.4, 2.4], "scale"),
                c([5.5, 20.4, -5.5], [14, 1, 10], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "left_wing_outer",
            "parent": "left_wing_inner",
            "pivot": [19.5, 20.6, -7],
            "rotation": [0, 0, 12],
            "cubes": [
                c([19.5, 19.8, -7.8], [17, 1.8, 2], "scale", rotation=[0, -14, 0]),
                c([18.5, 20.6, -9.8], [1.5, 1.5, 3], "claw", "metal", rotation=[15, 0, 0]),
                c([19.5, 20.4, -5.8], [17, 1, 9], "wing", "organic", {"top"}, "secondary", rotation=[0, -14, 0]),
            ],
        },
        {
            "name": "right_wing_inner",
            "parent": "body",
            "pivot": [-5.5, 20.5, -7],
            "rotation": [0, 0, 6],
            "cubes": [
                c([-19.5, 19.6, -8], [14, 2.4, 2.4], "scale"),
                c([-19.5, 20.4, -5.5], [14, 1, 10], "wing", "organic", {"top"}, "secondary"),
            ],
        },
        {
            "name": "right_wing_outer",
            "parent": "right_wing_inner",
            "pivot": [-19.5, 20.6, -7],
            "rotation": [0, 0, -12],
            "cubes": [
                c([-36.5, 19.8, -7.8], [17, 1.8, 2], "scale", rotation=[0, 14, 0]),
                c([-20.0, 20.6, -9.8], [1.5, 1.5, 3], "claw", "metal", rotation=[15, 0, 0]),
                c([-36.5, 20.4, -5.8], [17, 1, 9], "wing", "organic", {"top"}, "secondary", rotation=[0, 14, 0]),
            ],
        },
        {
            "name": "front_left_leg",
            "parent": "body",
            "pivot": [5.2, 12.2, -8],
            "cubes": [
                c([3.8, 2, -9.8], [3.2, 10.2, 3.8], "scale"),
                c([3.3, 0, -11.6], [4.2, 2, 4.8], "claw", "metal"),
            ],
        },
        {
            "name": "front_right_leg",
            "parent": "body",
            "pivot": [-5.2, 12.2, -8],
            "cubes": [
                c([-7.0, 2, -9.8], [3.2, 10.2, 3.8], "scale"),
                c([-7.5, 0, -11.6], [4.2, 2, 4.8], "claw", "metal"),
            ],
        },
        {
            "name": "back_left_leg",
            "parent": "body",
            "pivot": [4.5, 12.2, 8],
            "cubes": [
                c([3.0, 2, 6], [3.8, 10.2, 4.8], "scale"),
                c([2.5, 0, 4], [4.8, 2, 5.8], "claw", "metal"),
            ],
        },
        {
            "name": "back_right_leg",
            "parent": "body",
            "pivot": [-4.5, 12.2, 8],
            "cubes": [
                c([-6.8, 2, 6], [3.8, 10.2, 4.8], "scale"),
                c([-7.3, 0, 4], [4.8, 2, 5.8], "claw", "metal"),
            ],
        },
        {
            "name": "tail_1",
            "parent": "body",
            "pivot": [0, 15, 12],
            "cubes": [
                c([-2.8, 12.8, 12], [5.6, 4.6, 9.5], "scale"),
                c([-0.8, 17.4, 14], [1.6, 3, 4], "accent", "crystal", {"top"}, "primary", rotation=[-18, 0, 0]),
            ],
        },
        {
            "name": "tail_2",
            "parent": "tail_1",
            "pivot": [0, 15, 21.5],
            "cubes": [
                c([-2.0, 13.4, 21.5], [4.0, 3.8, 9.5], "scale"),
                c([-0.8, 17.2, 23.5], [1.6, 2.8, 4], "accent", "crystal", {"top"}, "primary", rotation=[-18, 0, 0]),
            ],
        },
        {
            "name": "tail_3",
            "parent": "tail_2",
            "pivot": [0, 15, 31],
            "cubes": [
                c([-1.4, 14, 31], [2.8, 2.8, 8.5], "scale"),
                c([1.2, 14.5, 36.5], [3.2, 1.2, 6], "accent", "crystal", {"top", "east"}, "primary", rotation=[0, 16, 0]),
                c([-4.4, 14.5, 36.5], [3.2, 1.2, 6], "accent", "crystal", {"top", "west"}, "primary", rotation=[0, -16, 0]),
            ],
        },
    ]

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.storm_dragon_adult",
                    "texture_width": SHEET_W,
                    "texture_height": SHEET_H,
                    "visible_bounds_width": 6,
                    "visible_bounds_height": 4,
                    "visible_bounds_offset": [0, 1.5, 0],
                },
                "bones": bones,
            }
        ],
    }
    assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
    return geo, meta


def _paint_mount_textures(
    meta: list[dict],
    *,
    ramps: dict[str, list[tuple[int, int, int, int]]],
    primary_glow: tuple[int, int, int, int],
    secondary_glow: tuple[int, int, int, int],
    seed_offset: int,
) -> tuple[Image.Image, Image.Image]:
    img = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    glow = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))

    for idx, entry in enumerate(meta):
        u, v = entry["uv"]
        sx, sy, sz = entry["size"]
        w, h, d = max(1, int(round(sx))), max(1, int(round(sy))), max(1, int(round(sz)))
        ramp = ramps[entry["role"]]
        style = entry["style"]
        seed = seed_offset + idx * 7 + 11

        if style == "metal":
            paint_forged_metal(img, u, v, w, h, d, ramp, seed=seed)
        elif style == "crystal":
            paint_faceted_crystal(img, u, v, w, h, d, ramp, seed=seed)
        elif style == "stone":
            paint_weathered_stone(img, u, v, w, h, d, ramp, seed=seed)
        else:
            paint_organic_shaded(img, u, v, w, h, d, ramp, seed=seed)

        glow_faces = entry["glow_faces"]
        if glow_faces:
            gcolor = primary_glow if entry["glow_kind"] == "primary" else secondary_glow
            faces = box_faces(u, v, w, h, d)
            for fname in glow_faces:
                rect = faces.get(fname)
                if rect is None:
                    continue
                rx, ry, rw, rh = rect
                if entry["role"] == "wing":
                    for dx in range(2, max(3, rw - 1), 4):
                        for dy in range(rh):
                            put_px(img, rx + dx, ry + dy, ramps["accent"][4])
                            put_px(glow, rx + dx, ry + dy, gcolor)
                else:
                    for dy in range(rh):
                        for dx in range(rw):
                            put_px(glow, rx + dx, ry + dy, gcolor)

    return img, glow


def _build_adult_animations(species_id: str, bipedal: bool) -> dict:
    """Build idle, walk, sit, fly, and attack animations for an adult dragon mount."""
    p = f"animation.{species_id}"
    walk_bones: dict = {
        "body": {"position": {"0.0": [0, 0, 0], "0.22": [0, 0.7, 0], "0.45": [0, 0, 0], "0.68": [0, 0.7, 0], "0.9": [0, 0, 0]}},
        "back_left_leg": {"rotation": {"0.0": [22, 0, 0], "0.45": [-22, 0, 0], "0.9": [22, 0, 0]}},
        "back_right_leg": {"rotation": {"0.0": [-22, 0, 0], "0.45": [22, 0, 0], "0.9": [-22, 0, 0]}},
        "left_wing_inner": {"rotation": {"0.0": [0, 0, -10], "0.45": [0, 0, -18], "0.9": [0, 0, -10]}},
        "right_wing_inner": {"rotation": {"0.0": [0, 0, 10], "0.45": [0, 0, 18], "0.9": [0, 0, 10]}},
        "tail_1": {"rotation": {"0.0": [0, 10, 0], "0.45": [0, -10, 0], "0.9": [0, 10, 0]}},
        "tail_2": {"rotation": {"0.0": [0, 14, 0], "0.45": [0, -14, 0], "0.9": [0, 14, 0]}},
    }
    fly_bones: dict = {
        "body": {"position": {"0.0": [0, 1.5, 0], "0.4": [0, -1.0, 0], "0.8": [0, 1.5, 0]}},
        "left_wing_inner": {"rotation": {"0.0": [0, 0, -28], "0.4": [0, 0, 28], "0.8": [0, 0, -28]}},
        "left_wing_outer": {"rotation": {"0.0": [0, 0, -18], "0.4": [0, 0, 22], "0.8": [0, 0, -18]}},
        "right_wing_inner": {"rotation": {"0.0": [0, 0, 28], "0.4": [0, 0, -28], "0.8": [0, 0, 28]}},
        "right_wing_outer": {"rotation": {"0.0": [0, 0, 18], "0.4": [0, 0, -22], "0.8": [0, 0, 18]}},
        "back_left_leg": {"rotation": [38, 0, 0]},
        "back_right_leg": {"rotation": [38, 0, 0]},
        "tail_1": {"rotation": {"0.0": [-8, 0, 0], "0.4": [8, 0, 0], "0.8": [-8, 0, 0]}},
    }
    sit_bones: dict = {
        "body": {"position": [0, -6.5, 0], "rotation": [-10, 0, 0]},
        "back_left_leg": {"rotation": [-52, 0, 0]},
        "back_right_leg": {"rotation": [-52, 0, 0]},
        "left_wing_inner": {"rotation": [0, 0, 14]},
        "right_wing_inner": {"rotation": [0, 0, -14]},
        "tail_1": {"rotation": [8, 10, 0]},
    }
    if not bipedal:
        walk_bones["front_left_leg"] = {"rotation": {"0.0": [-24, 0, 0], "0.45": [24, 0, 0], "0.9": [-24, 0, 0]}}
        walk_bones["front_right_leg"] = {"rotation": {"0.0": [24, 0, 0], "0.45": [-24, 0, 0], "0.9": [24, 0, 0]}}
        fly_bones["front_left_leg"] = {"rotation": [32, 0, 0]}
        fly_bones["front_right_leg"] = {"rotation": [32, 0, 0]}
        sit_bones["front_left_leg"] = {"rotation": [-25, 0, 0]}
        sit_bones["front_right_leg"] = {"rotation": [-25, 0, 0]}

    return {
        "format_version": "1.8.0",
        "animations": {
            f"{p}.idle": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "body": {"position": {"0.0": [0, 0, 0], "1.2": [0, 0.4, 0], "2.4": [0, 0, 0]}},
                    "neck_base": {"rotation": {"0.0": [0, 0, 0], "1.2": [4, 0, 0], "2.4": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, 0], "1.2": [-5, 0, 0], "2.4": [0, 0, 0]}},
                    "jaw": {"rotation": {"0.0": [0, 0, 0], "1.2": [6, 0, 0], "2.4": [0, 0, 0]}},
                    "left_wing_inner": {"rotation": {"0.0": [0, 0, -6], "1.2": [0, 0, -14], "2.4": [0, 0, -6]}},
                    "right_wing_inner": {"rotation": {"0.0": [0, 0, 6], "1.2": [0, 0, 14], "2.4": [0, 0, 6]}},
                    "tail_1": {"rotation": {"0.0": [0, -6, 0], "1.2": [0, 6, 0], "2.4": [0, -6, 0]}},
                    "tail_2": {"rotation": {"0.0": [0, -10, 0], "1.2": [0, 10, 0], "2.4": [0, -10, 0]}},
                },
            },
            f"{p}.walk": {
                "loop": True,
                "animation_length": 0.9,
                "bones": walk_bones,
            },
            f"{p}.sit": {
                "loop": True,
                "animation_length": 2.0,
                "bones": sit_bones,
            },
            f"{p}.fly": {
                "loop": True,
                "animation_length": 0.8,
                "bones": fly_bones,
            },
            f"{p}.attack": {
                "animation_length": 0.55,
                "bones": {
                    "neck_base": {"rotation": {"0.0": [0, 0, 0], "0.18": [-20, 0, 0], "0.35": [24, 0, 0], "0.55": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, 0], "0.18": [-18, 0, 0], "0.35": [16, 0, 0], "0.55": [0, 0, 0]}},
                    "jaw": {"rotation": {"0.0": [0, 0, 0], "0.18": [38, 0, 0], "0.35": [6, 0, 0], "0.55": [0, 0, 0]}},
                    "left_wing_inner": {"rotation": {"0.0": [0, 0, -8], "0.2": [0, 0, -34], "0.55": [0, 0, -8]}},
                    "right_wing_inner": {"rotation": {"0.0": [0, 0, 8], "0.2": [0, 0, 34], "0.55": [0, 0, 8]}},
                },
            },
        },
    }


def make_dragon_saddle_sprite() -> Image.Image:
    """Create a 16x16 winged Dragon Saddle item sprite with Sunsteel & Starlight trim."""
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    # Winged side flaps
    draw.polygon([(2, 6), (5, 4), (5, 9), (1, 9)], fill=EMERALD_BELLY_RAMP[2], outline=JUNGLE_SCALE_RAMP[0])
    draw.polygon([(14, 6), (11, 4), (11, 9), (15, 9)], fill=EMERALD_BELLY_RAMP[2], outline=JUNGLE_SCALE_RAMP[0])
    # Main curved leather saddle body
    draw.rounded_rectangle([4, 4, 11, 11], radius=2, fill=SADDLE_LEATHER_RAMP[2], outline=SADDLE_LEATHER_RAMP[0])
    draw.rectangle([5, 5, 10, 7], fill=SADDLE_LEATHER_RAMP[4])
    # Sunsteel pommel & Starlight crest gem
    draw.rectangle([6, 3, 9, 4], fill=SUNSTEEL_TRIM_RAMP[3])
    draw.point((7, 7), fill=STARLIGHT_TRIM_RAMP[4])
    draw.point((8, 7), fill=STARLIGHT_TRIM_RAMP[4])
    # Hanging stirrups
    draw.line([(5, 11), (5, 14)], fill=SADDLE_DARK_STEEL_RAMP[3])
    draw.line([(10, 11), (10, 14)], fill=SADDLE_DARK_STEEL_RAMP[3])
    draw.rectangle([4, 13, 6, 14], fill=SUNSTEEL_TRIM_RAMP[4])
    draw.rectangle([9, 13, 11, 14], fill=SUNSTEEL_TRIM_RAMP[4])
    return img


def main() -> None:
    specs = [
        (
            "canopy_dragon_adult",
            False,
            _build_canopy_adult_geo,
            {
                "scale": JUNGLE_SCALE_RAMP,
                "belly": EMERALD_BELLY_RAMP,
                "wing": WING_MEMBRANE_RAMP,
                "accent": AMBER_HORN_RAMP,
                "claw": DARK_CLAW_RAMP,
                "saddle_base": SADDLE_LEATHER_RAMP,
                "saddle_trim": SUNSTEEL_TRIM_RAMP,
            },
            (251, 164, 56, 255),
            (74, 222, 128, 255),
            1000,
        ),
        (
            "amber_dragon_adult",
            True,
            _build_amber_adult_geo,
            {
                "scale": AMBER_OBSIDIAN_RAMP,
                "belly": MOLTEN_BELLY_RAMP,
                "wing": EMBER_WING_RAMP,
                "accent": MOLTEN_BELLY_RAMP,
                "claw": DARK_CLAW_RAMP,
                "saddle_base": SADDLE_DARK_STEEL_RAMP,
                "saddle_trim": SUNSTEEL_TRIM_RAMP,
            },
            (253, 224, 71, 255),
            (249, 115, 22, 255),
            2000,
        ),
        (
            "storm_dragon_adult",
            False,
            _build_storm_adult_geo,
            {
                "scale": STORM_INDIGO_RAMP,
                "belly": STORM_CYAN_BELLY_RAMP,
                "wing": STORM_WING_RAMP,
                "accent": ELECTRIC_GOLD_RAMP,
                "claw": DARK_CLAW_RAMP,
                "saddle_base": SADDLE_DARK_STEEL_RAMP,
                "saddle_trim": STARLIGHT_TRIM_RAMP,
            },
            (250, 204, 21, 255),
            (56, 217, 192, 255),
            3000,
        ),
    ]

    TEX_DIR.mkdir(parents=True, exist_ok=True)
    ITEM_TEX_DIR.mkdir(parents=True, exist_ok=True)

    for species_id, bipedal, geo_fn, ramps, g1, g2, seed_offset in specs:
        geo, meta = geo_fn()
        _save_json(GEO_DIR / f"{species_id}.geo.json", geo)
        _save_json(ANIM_DIR / f"{species_id}.animation.json", _build_adult_animations(species_id, bipedal))
        img, glow = _paint_mount_textures(
            meta, ramps=ramps, primary_glow=g1, secondary_glow=g2, seed_offset=seed_offset
        )
        img.save(TEX_DIR / f"{species_id}.png")
        glow.save(TEX_DIR / f"{species_id}_glowmask.png")
        print(f"Generated {species_id} ({len(meta)} cubes)")

    make_dragon_saddle_sprite().save(ITEM_TEX_DIR / "dragon_saddle.png")
    print("Generated item/dragon_saddle.png")


if __name__ == "__main__":
    main()
