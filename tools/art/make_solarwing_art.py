"""Generates GeckoLib model, animations, 256x128 texture, and glowmask for Solarwing.

Solarwing (working name) is a kid-drawn Sunsteel Bat pet (SUNSTEEL / AIR):
- Sculpted Sunsteel copper-orange & deep bronze upright torso with a 3D glowing solar medallion + 6 radiating rays on the chest
- Raised 3D glowing golden neck collar separating torso and head
- Boxy Sunsteel head with dark bronze brow crest, curved 3D side head-flaps, pointed bat ears with solar-gold inner ridges
- Raised 3D round bronze eye bezels with glowing Solar Gold eyes and dark pupils
- Recessed dark abyssal mouth cavity framed by 2 prominent upper ivory fangs and 2 smaller lower teeth
- Broad, articulated 2-segment bat wings with deep bronze spars, amber membranes with glowing gold solar veins, and clawed thumb spikes
- Two sturdy Sunsteel-armored legs with angled bronze claws
"""
from __future__ import annotations

import json
from pathlib import Path

from PIL import Image

from art_lib import (
    assert_uv_layout_clean,
    box_faces,
    box_rect,
    paint_faceted_crystal,
    paint_forged_metal,
    paint_organic_shaded,
    put_px,
)

ASSETS = Path("src/main/resources/assets/artilian")
GEO_DIR = ASSETS / "geo" / "entity"
ANIM_DIR = ASSETS / "animations" / "entity"
TEX_DIR = ASSETS / "textures" / "entity"

SHEET_W = 256
SHEET_H = 128

DEEP_BRONZE_RAMP = [
    (46, 26, 14, 255),
    (58, 34, 18, 255),
    (72, 42, 22, 255),
    (86, 50, 26, 255),
    (98, 58, 30, 255),
    (112, 66, 36, 255),
]

SUNSTEEL_ORANGE_RAMP = [
    (138, 54, 14, 255),
    (164, 68, 18, 255),
    (190, 86, 24, 255),
    (216, 108, 32, 255),
    (238, 134, 44, 255),
    (255, 159, 56, 255),
]

AMBER_MEMBRANE_RAMP = [
    (118, 42, 12, 255),
    (142, 54, 16, 255),
    (166, 68, 20, 255),
    (190, 84, 24, 255),
    (212, 102, 28, 255),
    (232, 122, 34, 255),
]

SOLAR_GOLD_RAMP = [
    (212, 148, 24, 255),
    (226, 172, 42, 255),
    (238, 196, 68, 255),
    (248, 218, 104, 255),
    (252, 234, 144, 255),
    (255, 246, 184, 255),
]

IVORY_FANG_RAMP = [
    (196, 184, 158, 255),
    (212, 202, 178, 255),
    (226, 218, 196, 255),
    (238, 232, 212, 255),
    (248, 244, 226, 255),
    (255, 252, 238, 255),
]

ABYSS_MOUTH_RAMP = [
    (18, 10, 8, 255),
    (24, 14, 10, 255),
    (32, 18, 14, 255),
    (40, 24, 18, 255),
    (48, 28, 20, 255),
    (56, 34, 24, 255),
]


def _save_json(path: Path, data: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")


def _cube(
    origin: list[float],
    size: list[float],
    uv: list[int],
    rotation: list[float] | None = None,
    pivot: list[float] | None = None,
) -> dict:
    c: dict = {"origin": origin, "size": size, "uv": uv}
    if rotation is not None:
        c["rotation"] = rotation
        c["pivot"] = pivot if pivot is not None else [
            round(origin[0] + size[0] / 2.0, 2),
            round(origin[1] + size[1] / 2.0, 2),
            round(origin[2] + size[2] / 2.0, 2),
        ]
    return c


def _pack_uvs(items: list[tuple[str, list[float], str]]) -> dict[str, tuple[int, int]]:
    """Deterministic shelf-packer for non-overlapping box UVs on a 256x128 sheet."""
    x, y, row_h = 0, 0, 0
    placed: dict[str, tuple[int, int]] = {}
    for name, size, _ in items:
        w, h, d = int(round(size[0])), int(round(size[1])), int(round(size[2]))
        _, _, rw, rh = box_rect(0, 0, w, h, d)
        if x + rw > SHEET_W:
            x = 0
            y += row_h + 1
            row_h = 0
        if y + rh > SHEET_H:
            raise ValueError(f"UV overflow packing {name} ({rw}x{rh}) at y={y}")
        placed[name] = (x, y)
        x += rw + 1
        row_h = max(row_h, rh)
    return placed


def _paint_cube(
    tex: Image.Image,
    glow: Image.Image,
    u: int,
    v: int,
    size: list[float],
    kind: str,
    seed: int,
) -> None:
    w, h, d = int(round(size[0])), int(round(size[1])), int(round(size[2]))
    if kind == "deep_bronze":
        paint_forged_metal(tex, u, v, w, h, d, DEEP_BRONZE_RAMP, seed=seed)
    elif kind == "sunsteel_orange":
        paint_forged_metal(tex, u, v, w, h, d, SUNSTEEL_ORANGE_RAMP, seed=seed)
    elif kind == "amber_membrane":
        paint_organic_shaded(tex, u, v, w, h, d, AMBER_MEMBRANE_RAMP, spot_color=(248, 196, 68, 120), seed=seed)
        faces = box_faces(u, v, w, h, d)
        fx, fy, fw, fh = faces["front"]
        if fw >= 4 and fh >= 3:
            for i in range(min(fw, fh)):
                px, py = fx + i, fy + (fh - 1 - i)
                put_px(tex, px, py, (252, 218, 96, 255))
                put_px(glow, px, py, (240, 185, 64, 220))
    elif kind == "solar_gold":
        paint_faceted_crystal(tex, u, v, w, h, d, SOLAR_GOLD_RAMP, vein_color=(255, 252, 220, 240), seed=seed)
        paint_faceted_crystal(glow, u, v, w, h, d, SOLAR_GOLD_RAMP, seed=seed)
    elif kind == "ivory_fang":
        paint_forged_metal(tex, u, v, w, h, d, IVORY_FANG_RAMP, seed=seed)
    elif kind == "abyss_mouth":
        paint_organic_shaded(tex, u, v, w, h, d, ABYSS_MOUTH_RAMP, seed=seed)
    else:
        raise ValueError(f"Unknown material kind: {kind}")


def build_solarwing() -> None:
    parts = [
        # Torso & chest sun emblem
        ("torso_core", [8, 9, 6], "sunsteel_orange"),
        ("chest_plate", [6, 7, 2], "deep_bronze"),
        ("sun_core", [3, 3, 1], "solar_gold"),
        ("sun_ray_0", [1, 2, 1], "solar_gold"),
        ("sun_ray_1", [1, 2, 1], "solar_gold"),
        ("sun_ray_2", [1, 2, 1], "solar_gold"),
        ("sun_ray_3", [1, 2, 1], "solar_gold"),
        ("sun_ray_4", [1, 2, 1], "solar_gold"),
        ("sun_ray_5", [1, 2, 1], "solar_gold"),
        # Golden neck collar
        ("collar_main", [9, 2, 7], "solar_gold"),
        # Head, brow, side head-flaps, eyes, mouth & fangs
        ("head_core", [8, 7, 6], "sunsteel_orange"),
        ("brow_crest", [9, 2, 7], "deep_bronze"),
        ("flap_l_top", [3, 4, 4], "deep_bronze"),
        ("flap_l_low", [2, 4, 3], "sunsteel_orange"),
        ("flap_r_top", [3, 4, 4], "deep_bronze"),
        ("flap_r_low", [2, 4, 3], "sunsteel_orange"),
        ("eye_bezel_l", [3, 3, 2], "deep_bronze"),
        ("eye_sclera_l", [3, 3, 1], "solar_gold"),
        ("eye_pupil_l", [1, 2, 1], "abyss_mouth"),
        ("eye_bezel_r", [3, 3, 2], "deep_bronze"),
        ("eye_sclera_r", [3, 3, 1], "solar_gold"),
        ("eye_pupil_r", [1, 2, 1], "abyss_mouth"),
        ("mouth_cavity", [6, 3, 2], "abyss_mouth"),
        ("upper_fang_l", [1, 2, 1], "ivory_fang"),
        ("upper_fang_r", [1, 2, 1], "ivory_fang"),
        ("jaw_plate", [7, 2, 3], "deep_bronze"),
        ("lower_fang_l", [1, 1, 1], "ivory_fang"),
        ("lower_fang_r", [1, 1, 1], "ivory_fang"),
        # Pointed bat ears
        ("ear_outer_l", [3, 4, 3], "deep_bronze"),
        ("ear_tip_l", [2, 3, 2], "solar_gold"),
        ("ear_inner_l", [2, 3, 1], "solar_gold"),
        ("ear_outer_r", [3, 4, 3], "deep_bronze"),
        ("ear_tip_r", [2, 3, 2], "solar_gold"),
        ("ear_inner_r", [2, 3, 1], "solar_gold"),
        # Articulated 2-segment wings
        ("wing_spar_l1", [8, 2, 2], "deep_bronze"),
        ("wing_mem_l1", [8, 5, 1], "amber_membrane"),
        ("wing_thumb_l", [2, 3, 2], "solar_gold"),
        ("wing_spar_l2", [8, 2, 2], "deep_bronze"),
        ("wing_mem_l2", [8, 5, 1], "amber_membrane"),
        ("wing_tip_l", [4, 3, 1], "solar_gold"),
        ("wing_spar_r1", [8, 2, 2], "deep_bronze"),
        ("wing_mem_r1", [8, 5, 1], "amber_membrane"),
        ("wing_thumb_r", [2, 3, 2], "solar_gold"),
        ("wing_spar_r2", [8, 2, 2], "deep_bronze"),
        ("wing_mem_r2", [8, 5, 1], "amber_membrane"),
        ("wing_tip_r", [4, 3, 1], "solar_gold"),
        # Two sturdy legs & claws
        ("leg_upper_l", [3, 4, 3], "sunsteel_orange"),
        ("foot_claw_l", [3, 2, 4], "deep_bronze"),
        ("leg_upper_r", [3, 4, 3], "sunsteel_orange"),
        ("foot_claw_r", [3, 2, 4], "deep_bronze"),
    ]
    uvs = _pack_uvs(parts)
    tex = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    glow = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    for i, (name, size, kind) in enumerate(parts):
        u, v = uvs[name]
        _paint_cube(tex, glow, u, v, size, kind, seed=1100 + i)

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.solarwing",
                    "texture_width": SHEET_W,
                    "texture_height": SHEET_H,
                    "visible_bounds_width": 3.6,
                    "visible_bounds_height": 2.6,
                    "visible_bounds_offset": [0, 1.1, 0],
                },
                "bones": [
                    {"name": "root", "pivot": [0, 0, 0]},
                    {
                        "name": "body",
                        "parent": "root",
                        "pivot": [0, 10.5, 0],
                        "cubes": [
                            _cube([-4, 6, -3], [8, 9, 6], list(uvs["torso_core"])),
                            _cube([-3, 7, -3.5], [6, 7, 2], list(uvs["chest_plate"])),
                            _cube([-1.5, 9.0, -4.1], [3, 3, 1], list(uvs["sun_core"])),
                            # 6 radiating sun rays around the chest sun medallion
                            _cube([-0.5, 12.1, -4.1], [1, 2, 1], list(uvs["sun_ray_0"]), rotation=[0, 0, 0]),
                            _cube([1.3, 11.2, -4.1], [1, 2, 1], list(uvs["sun_ray_1"]), rotation=[0, 0, -52]),
                            _cube([-2.3, 11.2, -4.1], [1, 2, 1], list(uvs["sun_ray_2"]), rotation=[0, 0, 52]),
                            _cube([1.3, 7.8, -4.1], [1, 2, 1], list(uvs["sun_ray_3"]), rotation=[0, 0, -128]),
                            _cube([-2.3, 7.8, -4.1], [1, 2, 1], list(uvs["sun_ray_4"]), rotation=[0, 0, 128]),
                            _cube([-0.5, 6.9, -4.1], [1, 2, 1], list(uvs["sun_ray_5"]), rotation=[0, 0, 180]),
                            # Glowing golden neck collar
                            _cube([-4.5, 14.5, -3.5], [9, 2, 7], list(uvs["collar_main"])),
                        ],
                    },
                    {
                        "name": "head",
                        "parent": "body",
                        "pivot": [0, 16.5, 0],
                        "cubes": [
                            _cube([-4, 16.2, -3], [8, 7, 6], list(uvs["head_core"])),
                            _cube([-4.5, 22.4, -3.5], [9, 2, 7], list(uvs["brow_crest"])),
                            # Curved 3D side head-flaps framing both sides of the head
                            _cube([3.8, 19.0, -2.0], [3, 4, 4], list(uvs["flap_l_top"]), rotation=[0, 0, -18]),
                            _cube([4.4, 15.6, -1.5], [2, 4, 3], list(uvs["flap_l_low"]), rotation=[0, 0, 14]),
                            _cube([-6.8, 19.0, -2.0], [3, 4, 4], list(uvs["flap_r_top"]), rotation=[0, 0, 18]),
                            _cube([-6.4, 15.6, -1.5], [2, 4, 3], list(uvs["flap_r_low"]), rotation=[0, 0, -14]),
                            # Raised 3D round eyes
                            _cube([1.0, 19.2, -3.7], [3, 3, 2], list(uvs["eye_bezel_l"])),
                            _cube([1.2, 19.4, -4.0], [3, 3, 1], list(uvs["eye_sclera_l"])),
                            _cube([2.0, 19.9, -4.3], [1, 2, 1], list(uvs["eye_pupil_l"])),
                            _cube([-4.0, 19.2, -3.7], [3, 3, 2], list(uvs["eye_bezel_r"])),
                            _cube([-4.2, 19.4, -4.0], [3, 3, 1], list(uvs["eye_sclera_r"])),
                            _cube([-3.0, 19.9, -4.3], [1, 2, 1], list(uvs["eye_pupil_r"])),
                            # Recessed dark mouth & upper fangs
                            _cube([-3.0, 16.5, -3.3], [6, 3, 2], list(uvs["mouth_cavity"])),
                            _cube([1.5, 17.5, -3.9], [1, 2, 1], list(uvs["upper_fang_l"]), rotation=[0, 0, 8]),
                            _cube([-2.5, 17.5, -3.9], [1, 2, 1], list(uvs["upper_fang_r"]), rotation=[0, 0, -8]),
                            _cube([-3.5, 15.8, -3.6], [7, 2, 3], list(uvs["jaw_plate"])),
                            _cube([0.8, 16.9, -3.8], [1, 1, 1], list(uvs["lower_fang_l"])),
                            _cube([-1.8, 16.9, -3.8], [1, 1, 1], list(uvs["lower_fang_r"])),
                        ],
                    },
                    {
                        "name": "ear_left",
                        "parent": "head",
                        "pivot": [3.0, 23.6, 0],
                        "cubes": [
                            _cube([2.0, 23.4, -1.5], [3, 4, 3], list(uvs["ear_outer_l"]), rotation=[0, 0, -10]),
                            _cube([2.5, 27.0, -1.0], [2, 3, 2], list(uvs["ear_tip_l"]), rotation=[0, 0, -14]),
                            _cube([2.3, 24.0, -1.8], [2, 3, 1], list(uvs["ear_inner_l"]), rotation=[0, 0, -10]),
                        ],
                    },
                    {
                        "name": "ear_right",
                        "parent": "head",
                        "pivot": [-3.0, 23.6, 0],
                        "cubes": [
                            _cube([-5.0, 23.4, -1.5], [3, 4, 3], list(uvs["ear_outer_r"]), rotation=[0, 0, 10]),
                            _cube([-4.5, 27.0, -1.0], [2, 3, 2], list(uvs["ear_tip_r"]), rotation=[0, 0, 14]),
                            _cube([-4.3, 24.0, -1.8], [2, 3, 1], list(uvs["ear_inner_r"]), rotation=[0, 0, 10]),
                        ],
                    },
                    {
                        "name": "wing_left",
                        "parent": "body",
                        "pivot": [4.2, 12.5, 0],
                        "cubes": [
                            _cube([4.2, 12.2, -1.0], [8, 2, 2], list(uvs["wing_spar_l1"]), rotation=[0, 0, -8]),
                            _cube([4.2, 7.6, -0.4], [8, 5, 1], list(uvs["wing_mem_l1"]), rotation=[0, 4, -8]),
                            _cube([10.8, 13.6, -1.2], [2, 3, 2], list(uvs["wing_thumb_l"]), rotation=[0, 0, -24]),
                        ],
                    },
                    {
                        "name": "wing_left_outer",
                        "parent": "wing_left",
                        "pivot": [11.8, 12.2, 0],
                        "cubes": [
                            _cube([11.8, 11.6, -0.8], [8, 2, 2], list(uvs["wing_spar_l2"]), rotation=[0, 8, -14]),
                            _cube([11.6, 7.0, -0.3], [8, 5, 1], list(uvs["wing_mem_l2"]), rotation=[0, 8, -14]),
                            _cube([18.8, 9.6, -0.4], [4, 3, 1], list(uvs["wing_tip_l"]), rotation=[0, 12, -22]),
                        ],
                    },
                    {
                        "name": "wing_right",
                        "parent": "body",
                        "pivot": [-4.2, 12.5, 0],
                        "cubes": [
                            _cube([-12.2, 12.2, -1.0], [8, 2, 2], list(uvs["wing_spar_r1"]), rotation=[0, 0, 8]),
                            _cube([-12.2, 7.6, -0.4], [8, 5, 1], list(uvs["wing_mem_r1"]), rotation=[0, -4, 8]),
                            _cube([-12.8, 13.6, -1.2], [2, 3, 2], list(uvs["wing_thumb_r"]), rotation=[0, 0, 24]),
                        ],
                    },
                    {
                        "name": "wing_right_outer",
                        "parent": "wing_right",
                        "pivot": [-11.8, 12.2, 0],
                        "cubes": [
                            _cube([-19.8, 11.6, -0.8], [8, 2, 2], list(uvs["wing_spar_r2"]), rotation=[0, -8, 14]),
                            _cube([-19.6, 7.0, -0.3], [8, 5, 1], list(uvs["wing_mem_r2"]), rotation=[0, -8, 14]),
                            _cube([-22.8, 9.6, -0.4], [4, 3, 1], list(uvs["wing_tip_r"]), rotation=[0, -12, 22]),
                        ],
                    },
                    {
                        "name": "leg_left",
                        "parent": "body",
                        "pivot": [2.2, 6.2, 0],
                        "cubes": [
                            _cube([1.0, 2.2, -1.5], [3, 4, 3], list(uvs["leg_upper_l"])),
                            _cube([1.0, 0.2, -2.5], [3, 2, 4], list(uvs["foot_claw_l"])),
                        ],
                    },
                    {
                        "name": "leg_right",
                        "parent": "body",
                        "pivot": [-2.2, 6.2, 0],
                        "cubes": [
                            _cube([-4.0, 2.2, -1.5], [3, 4, 3], list(uvs["leg_upper_r"])),
                            _cube([-4.0, 0.2, -2.5], [3, 2, 4], list(uvs["foot_claw_r"])),
                        ],
                    },
                ],
            }
        ],
    }

    assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
    _save_json(GEO_DIR / "solarwing.geo.json", geo)
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    tex.save(TEX_DIR / "solarwing.png")
    glow.save(TEX_DIR / "solarwing_glowmask.png")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.solarwing.idle": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "body": {"position": {"0.0": [0, 1.0, 0], "1.2": [0, 2.6, 0], "2.4": [0, 1.0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, 0], "1.2": [4, 0, 0], "2.4": [0, 0, 0]}},
                    "wing_left": {"rotation": {"0.0": [0, 4, 14], "0.6": [0, -6, -18], "1.2": [0, 4, 14], "1.8": [0, -6, -18], "2.4": [0, 4, 14]}},
                    "wing_left_outer": {"rotation": {"0.0": [0, 10, 12], "0.6": [0, -10, -14], "1.2": [0, 10, 12], "1.8": [0, -10, -14], "2.4": [0, 10, 12]}},
                    "wing_right": {"rotation": {"0.0": [0, -4, -14], "0.6": [0, 6, 18], "1.2": [0, -4, -14], "1.8": [0, 6, 18], "2.4": [0, -4, -14]}},
                    "wing_right_outer": {"rotation": {"0.0": [0, -10, -12], "0.6": [0, 10, 14], "1.2": [0, -10, -12], "1.8": [0, 10, 14], "2.4": [0, -10, -12]}},
                    "ear_left": {"rotation": {"0.0": [0, 0, 0], "1.0": [6, 0, -4], "2.4": [0, 0, 0]}},
                    "ear_right": {"rotation": {"0.0": [0, 0, 0], "1.0": [6, 0, 4], "2.4": [0, 0, 0]}},
                    "leg_left": {"rotation": {"0.0": [8, 0, 0], "1.2": [14, 0, 0], "2.4": [8, 0, 0]}},
                    "leg_right": {"rotation": {"0.0": [8, 0, 0], "1.2": [14, 0, 0], "2.4": [8, 0, 0]}},
                },
            },
            "animation.solarwing.walk": {
                "loop": True,
                "animation_length": 1.0,
                "bones": {
                    "body": {"rotation": {"0.0": [14, 0, 0], "0.5": [18, 0, 0], "1.0": [14, 0, 0]}, "position": {"0.0": [0, 1.2, 0], "0.5": [0, 2.6, 0], "1.0": [0, 1.2, 0]}},
                    "head": {"rotation": {"0.0": [-10, 0, 0], "0.5": [-14, 0, 0], "1.0": [-10, 0, 0]}},
                    "wing_left": {"rotation": {"0.0": [0, 8, 20], "0.25": [0, -12, -26], "0.5": [0, 8, 20], "0.75": [0, -12, -26], "1.0": [0, 8, 20]}},
                    "wing_left_outer": {"rotation": {"0.0": [0, 14, 16], "0.25": [0, -14, -20], "0.5": [0, 14, 16], "0.75": [0, -14, -20], "1.0": [0, 14, 16]}},
                    "wing_right": {"rotation": {"0.0": [0, -8, -20], "0.25": [0, 12, 26], "0.5": [0, -8, -20], "0.75": [0, 12, 26], "1.0": [0, -8, -20]}},
                    "wing_right_outer": {"rotation": {"0.0": [0, -14, -16], "0.25": [0, 14, 20], "0.5": [0, -14, -16], "0.75": [0, 14, 20], "1.0": [0, -14, -16]}},
                    "leg_left": {"rotation": {"0.0": [22, 0, 0], "0.5": [28, 0, 0], "1.0": [22, 0, 0]}},
                    "leg_right": {"rotation": {"0.0": [22, 0, 0], "0.5": [28, 0, 0], "1.0": [22, 0, 0]}},
                },
            },
            "animation.solarwing.sit": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "body": {"position": {"0.0": [0, -0.2, 0], "1.2": [0, 0.2, 0], "2.4": [0, -0.2, 0]}},
                    "wing_left": {"rotation": {"0.0": [0, 38, 24], "1.2": [0, 42, 28], "2.4": [0, 38, 24]}},
                    "wing_left_outer": {"rotation": {"0.0": [0, 34, 10], "1.2": [0, 38, 12], "2.4": [0, 34, 10]}},
                    "wing_right": {"rotation": {"0.0": [0, -38, -24], "1.2": [0, -42, -28], "2.4": [0, -38, -24]}},
                    "wing_right_outer": {"rotation": {"0.0": [0, -34, -10], "1.2": [0, -38, -12], "2.4": [0, -34, -10]}},
                },
            },
            "animation.solarwing.attack": {
                "animation_length": 0.55,
                "bones": {
                    "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-16, 0, 0], "0.35": [20, 0, 0], "0.55": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, 0], "0.18": [-10, 0, 0], "0.35": [12, 0, 0], "0.55": [0, 0, 0]}},
                    "wing_left": {"rotation": {"0.0": [0, 0, 0], "0.18": [0, -18, -32], "0.35": [0, 22, 22], "0.55": [0, 0, 0]}},
                    "wing_right": {"rotation": {"0.0": [0, 0, 0], "0.18": [0, 18, 32], "0.35": [0, -22, -22], "0.55": [0, 0, 0]}},
                },
            },
        },
    }
    _save_json(ANIM_DIR / "solarwing.animation.json", anims)
    print("Generated Solarwing 256x128 art, glowmask, geo, and animations.")


if __name__ == "__main__":
    build_solarwing()
