"""Generates GeckoLib model, animations, 256x256 texture, and glowmask for Starlight Star Bright.

Starlight Star Bright is a kid-drawn Starlight / Shadow pet:
- Domed sky-blue head with recessed cosmic-indigo brow sockets, 3 glowing 3D eyes with
  vertical slit pupils, and a cheeky 3D smile
- Slender faceted star-node torso with a glowing Starlight/Shadow core gem
- 4 articulated outstretched arms (2 left, 2 right), each ending in a large sculpted
  3D eyeball hand with glowing iris, vertical slit pupil, and 3D radiating star-ray eyelashes
- 3 articulated legs in a splayed tripod stance with dark cosmic-indigo angled boots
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
    paint_organic_shaded,
    paint_weathered_stone,
    put_px,
)

ASSETS = Path("src/main/resources/assets/artilian")
GEO_DIR = ASSETS / "geo" / "entity"
ANIM_DIR = ASSETS / "animations" / "entity"
TEX_DIR = ASSETS / "textures" / "entity"

SHEET_W = 256
SHEET_H = 256

# Deep cosmic indigo structural anchor (sockets, joints, hand-eye rims, spikes, boots)
COSMIC_INDIGO_RAMP = [
    (14, 20, 44, 255),
    (20, 28, 58, 255),
    (26, 36, 74, 255),
    (32, 44, 88, 255),
    (38, 52, 100, 255),
    (44, 58, 108, 255),
]

# Luminous starlight sky-blue primary body
STARLIGHT_BLUE_RAMP = [
    (36, 96, 162, 255),
    (52, 122, 192, 255),
    (68, 148, 218, 255),
    (86, 174, 238, 255),
    (104, 194, 250, 255),
    (124, 212, 255, 255),
]

# Bright starlight cyan glow (eyes, hand-eye irises, chest core, ray tips)
STAR_CYAN_RAMP = [
    (86, 208, 238, 255),
    (118, 228, 248, 255),
    (150, 240, 255, 255),
    (182, 248, 255, 255),
    (210, 252, 255, 255),
    (232, 255, 255, 255),
]

# Twilight violet shadow accent (slit pupils, shadow core trim)
TWILIGHT_VIOLET_RAMP = [
    (54, 22, 98, 255),
    (78, 34, 134, 255),
    (106, 48, 172, 255),
    (136, 66, 212, 255),
    (168, 86, 240, 255),
    (204, 114, 255, 255),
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
    """Deterministic shelf-packer for non-overlapping box UVs on a 256x256 sheet."""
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
    if kind == "starlight_blue":
        paint_organic_shaded(tex, u, v, w, h, d, STARLIGHT_BLUE_RAMP, spot_color=(182, 248, 255, 110), seed=seed)
    elif kind == "cosmic_indigo":
        paint_weathered_stone(tex, u, v, w, h, d, COSMIC_INDIGO_RAMP, crack_color=(104, 194, 250, 80), seed=seed)
    elif kind == "star_cyan":
        paint_faceted_crystal(tex, u, v, w, h, d, STAR_CYAN_RAMP, vein_color=(232, 255, 255, 235), seed=seed)
        paint_faceted_crystal(glow, u, v, w, h, d, STAR_CYAN_RAMP, seed=seed)
    elif kind == "twilight_violet":
        paint_faceted_crystal(tex, u, v, w, h, d, TWILIGHT_VIOLET_RAMP, vein_color=(210, 140, 255, 220), seed=seed)
        paint_faceted_crystal(glow, u, v, w, h, d, TWILIGHT_VIOLET_RAMP, seed=seed)
    elif kind == "ray_spike":
        paint_weathered_stone(tex, u, v, w, h, d, COSMIC_INDIGO_RAMP, crack_color=(124, 212, 255, 110), seed=seed)
        # Luminous starlight tip on the outer end of each radiating eyelash spike
        faces = box_faces(u, v, w, h, d)
        for fx, fy, fw, fh in faces.values():
            if fw >= 1 and fh >= 1:
                put_px(tex, fx + fw - 1, fy, (182, 248, 255, 255))
                put_px(glow, fx + fw - 1, fy, (182, 248, 255, 220))
    else:
        raise ValueError(f"Unknown material kind: {kind}")


def build_starlight_star_bright() -> None:
    parts: list[tuple[str, list[float], str]] = [
        # Torso & star-node hub
        ("torso_neck", [2, 3, 2], "starlight_blue"),
        ("torso_hub", [4, 4, 3], "cosmic_indigo"),
        ("torso_core_gem", [2, 2, 1], "star_cyan"),
        ("torso_pelvis", [3, 2, 3], "starlight_blue"),
        # Domed head + 3 face eyes + cheeky grin
        ("head_main", [10, 6, 6], "starlight_blue"),
        ("head_crown", [8, 2, 5], "starlight_blue"),
        ("head_brow_recess", [9, 3, 1], "cosmic_indigo"),
        ("head_smile_l", [2, 1, 1], "cosmic_indigo"),
        ("head_smile_mid", [3, 1, 1], "cosmic_indigo"),
        ("head_smile_r", [2, 2, 1], "cosmic_indigo"),
        ("face_eye_rim_l", [2, 2, 1], "cosmic_indigo"),
        ("face_eye_glow_l", [2, 2, 1], "star_cyan"),
        ("face_eye_pupil_l", [1, 2, 1], "twilight_violet"),
        ("face_eye_rim_c", [2, 2, 1], "cosmic_indigo"),
        ("face_eye_glow_c", [2, 2, 1], "star_cyan"),
        ("face_eye_pupil_c", [1, 2, 1], "twilight_violet"),
        ("face_eye_rim_r", [2, 2, 1], "cosmic_indigo"),
        ("face_eye_glow_r", [2, 2, 1], "star_cyan"),
        ("face_eye_pupil_r", [1, 2, 1], "twilight_violet"),
    ]

    # 3 articulated legs (left, center, right)
    for leg_id in ("l", "c", "r"):
        parts.extend([
            (f"leg_{leg_id}_thigh", [2, 5, 2], "starlight_blue"),
            (f"leg_{leg_id}_knee", [2, 2, 2], "cosmic_indigo"),
            (f"leg_{leg_id}_shin", [2, 4, 2], "starlight_blue"),
            (f"leg_{leg_id}_boot", [2, 2, 3], "cosmic_indigo"),
        ])

    # 4 articulated arms (upper/lower left & right) with eyeball hands + 3 radiating ray spikes each
    for arm_id in ("ul", "ll", "ur", "lr"):
        parts.extend([
            (f"arm_{arm_id}_upper", [5, 2, 2], "starlight_blue"),
            (f"arm_{arm_id}_joint", [2, 2, 2], "cosmic_indigo"),
            (f"arm_{arm_id}_fore", [4, 2, 2], "starlight_blue"),
            (f"hand_{arm_id}_rim", [4, 4, 2], "cosmic_indigo"),
            (f"hand_{arm_id}_iris", [3, 3, 1], "star_cyan"),
            (f"hand_{arm_id}_pupil", [1, 2, 1], "twilight_violet"),
            (f"hand_{arm_id}_ray_top", [3, 1, 1], "ray_spike"),
            (f"hand_{arm_id}_ray_mid", [3, 1, 1], "ray_spike"),
            (f"hand_{arm_id}_ray_bot", [3, 1, 1], "ray_spike"),
        ])

    uvs = _pack_uvs(parts)
    tex = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    glow = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    for i, (name, size, kind) in enumerate(parts):
        u, v = uvs[name]
        _paint_cube(tex, glow, u, v, size, kind, seed=2100 + i)

    def _make_arm_bones(
        bone_prefix: str,
        side: int,  # +1 for left (+X), -1 for right (-X)
        pivot_y: float,
        upper_z_rot: float,
        fore_z_rot: float,
        z_offset: float,
    ) -> list[dict]:
        # Upper arm extends outward along +X (side=+1) or -X (side=-1)
        upper_origin_x = 1.5 if side > 0 else -6.5
        joint_x = 6.5 * side
        fore_origin_x = 6.5 if side > 0 else -10.5
        hand_x = 10.5 * side
        hand_rim_origin_x = 10.5 if side > 0 else -14.5
        hand_iris_origin_x = 11.0 if side > 0 else -14.0
        hand_pupil_origin_x = 12.0 if side > 0 else -13.0
        ray_origin_x = 14.2 if side > 0 else -17.2
        ray_pivot_x = 14.2 * side

        return [
            {
                "name": f"arm_{bone_prefix}",
                "parent": "body",
                "pivot": [1.5 * side, pivot_y, z_offset],
                "cubes": [
                    _cube(
                        [upper_origin_x, pivot_y - 1.0, z_offset - 1.0],
                        [5, 2, 2],
                        list(uvs[f"arm_{bone_prefix}_upper"]),
                        rotation=[0, 0, upper_z_rot * side],
                        pivot=[1.5 * side, pivot_y, z_offset],
                    ),
                ],
            },
            {
                "name": f"forearm_{bone_prefix}",
                "parent": f"arm_{bone_prefix}",
                "pivot": [joint_x, pivot_y, z_offset],
                "cubes": [
                    _cube(
                        [joint_x - 1.0, pivot_y - 1.0, z_offset - 1.0],
                        [2, 2, 2],
                        list(uvs[f"arm_{bone_prefix}_joint"]),
                    ),
                    _cube(
                        [fore_origin_x, pivot_y - 1.0, z_offset - 1.0],
                        [4, 2, 2],
                        list(uvs[f"arm_{bone_prefix}_fore"]),
                        rotation=[0, 0, fore_z_rot * side],
                        pivot=[joint_x, pivot_y, z_offset],
                    ),
                ],
            },
            {
                "name": f"hand_eye_{bone_prefix}",
                "parent": f"forearm_{bone_prefix}",
                "pivot": [hand_x, pivot_y, z_offset],
                "cubes": [
                    _cube([hand_rim_origin_x, pivot_y - 2.0, z_offset - 1.0], [4, 4, 2], list(uvs[f"hand_{bone_prefix}_rim"])),
                    _cube([hand_iris_origin_x, pivot_y - 1.5, z_offset - 1.4], [3, 3, 1], list(uvs[f"hand_{bone_prefix}_iris"])),
                    _cube([hand_pupil_origin_x, pivot_y - 1.0, z_offset - 1.7], [1, 2, 1], list(uvs[f"hand_{bone_prefix}_pupil"])),
                    _cube(
                        [ray_origin_x, pivot_y + 1.1, z_offset - 0.5],
                        [3, 1, 1],
                        list(uvs[f"hand_{bone_prefix}_ray_top"]),
                        rotation=[0, 0, -28 * side],
                        pivot=[ray_pivot_x, pivot_y + 1.5, z_offset],
                    ),
                    _cube(
                        [ray_origin_x, pivot_y - 0.5, z_offset - 0.5],
                        [3, 1, 1],
                        list(uvs[f"hand_{bone_prefix}_ray_mid"]),
                        rotation=[0, 0, 0],
                        pivot=[ray_pivot_x, pivot_y, z_offset],
                    ),
                    _cube(
                        [ray_origin_x, pivot_y - 2.1, z_offset - 0.5],
                        [3, 1, 1],
                        list(uvs[f"hand_{bone_prefix}_ray_bot"]),
                        rotation=[0, 0, 28 * side],
                        pivot=[ray_pivot_x, pivot_y - 1.5, z_offset],
                    ),
                ],
            },
        ]

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.starlight_star_bright",
                    "texture_width": SHEET_W,
                    "texture_height": SHEET_H,
                    "visible_bounds_width": 2.8,
                    "visible_bounds_height": 2.2,
                    "visible_bounds_offset": [0, 0.9, 0],
                },
                "bones": [
                    {"name": "root", "pivot": [0, 0, 0]},
                    {
                        "name": "body",
                        "parent": "root",
                        "pivot": [0, 9.5, 0],
                        "cubes": [
                            _cube([-1.5, 7.5, -1.5], [3, 2, 3], list(uvs["torso_pelvis"])),
                            _cube([-2.0, 9.0, -1.5], [4, 4, 3], list(uvs["torso_hub"])),
                            _cube([-1.0, 10.0, -1.9], [2, 2, 1], list(uvs["torso_core_gem"])),
                            _cube([-1.0, 13.0, -1.0], [2, 3, 2], list(uvs["torso_neck"])),
                        ],
                    },
                    {
                        "name": "head",
                        "parent": "body",
                        "pivot": [0, 15.5, 0],
                        "cubes": [
                            _cube([-5.0, 15.5, -3.0], [10, 6, 6], list(uvs["head_main"])),
                            _cube([-4.0, 21.5, -2.5], [8, 2, 5], list(uvs["head_crown"])),
                            _cube([-4.5, 18.2, -3.2], [9, 3, 1], list(uvs["head_brow_recess"])),
                            # Cheeky smile (curved up on right)
                            _cube([-2.5, 16.8, -3.3], [2, 1, 1], list(uvs["head_smile_l"]), rotation=[0, 0, 14]),
                            _cube([-0.8, 16.4, -3.3], [3, 1, 1], list(uvs["head_smile_mid"])),
                            _cube([1.8, 16.8, -3.3], [2, 2, 1], list(uvs["head_smile_r"]), rotation=[0, 0, -22]),
                            # 3 face eyes (Left, Center, Right)
                            _cube([2.2, 18.6, -3.6], [2, 2, 1], list(uvs["face_eye_rim_l"])),
                            _cube([2.2, 18.6, -3.9], [2, 2, 1], list(uvs["face_eye_glow_l"])),
                            _cube([2.7, 18.6, -4.2], [1, 2, 1], list(uvs["face_eye_pupil_l"])),
                            _cube([-1.0, 18.8, -3.6], [2, 2, 1], list(uvs["face_eye_rim_c"])),
                            _cube([-1.0, 18.8, -3.9], [2, 2, 1], list(uvs["face_eye_glow_c"])),
                            _cube([-0.5, 18.8, -4.2], [1, 2, 1], list(uvs["face_eye_pupil_c"])),
                            _cube([-4.2, 18.6, -3.6], [2, 2, 1], list(uvs["face_eye_rim_r"])),
                            _cube([-4.2, 18.6, -3.9], [2, 2, 1], list(uvs["face_eye_glow_r"])),
                            _cube([-3.7, 18.6, -4.2], [1, 2, 1], list(uvs["face_eye_pupil_r"])),
                        ],
                    },
                    # 4 arms with eyeball hands
                    *_make_arm_bones("ul", 1, 12.5, -14.0, 8.0, -0.3),
                    *_make_arm_bones("ll", 1, 9.6, 12.0, -8.0, 0.3),
                    *_make_arm_bones("ur", -1, 12.5, -14.0, 8.0, -0.3),
                    *_make_arm_bones("lr", -1, 9.6, 12.0, -8.0, 0.3),
                    # 3 splayed tripod legs (left, center, right)
                    {
                        "name": "leg_l",
                        "parent": "root",
                        "pivot": [1.8, 8.0, -0.6],
                        "cubes": [
                            _cube([1.2, 3.6, -1.6], [2, 5, 2], list(uvs["leg_l_thigh"]), rotation=[0, 0, -22], pivot=[1.8, 8.0, -0.6]),
                            _cube([2.8, 2.8, -1.6], [2, 2, 2], list(uvs["leg_l_knee"])),
                            _cube([3.0, 0.6, -1.6], [2, 4, 2], list(uvs["leg_l_shin"]), rotation=[0, 0, -10], pivot=[3.8, 3.6, -0.6]),
                            _cube([3.4, 0.0, -2.8], [2, 2, 3], list(uvs["leg_l_boot"]), rotation=[0, -18, 0], pivot=[4.4, 1.0, -1.3]),
                        ],
                    },
                    {
                        "name": "leg_c",
                        "parent": "root",
                        "pivot": [0, 8.0, 1.2],
                        "cubes": [
                            _cube([-1.0, 3.6, 0.4], [2, 5, 2], list(uvs["leg_c_thigh"]), rotation=[14, 0, 0], pivot=[0, 8.0, 1.2]),
                            _cube([-1.0, 2.6, 1.4], [2, 2, 2], list(uvs["leg_c_knee"])),
                            _cube([-1.0, 0.2, 1.6], [2, 4, 2], list(uvs["leg_c_shin"]), rotation=[8, 0, 0], pivot=[0, 3.4, 2.4]),
                            _cube([-1.0, 0.0, 1.0], [2, 2, 3], list(uvs["leg_c_boot"])),
                        ],
                    },
                    {
                        "name": "leg_r",
                        "parent": "root",
                        "pivot": [-1.8, 8.0, -0.6],
                        "cubes": [
                            _cube([-3.2, 3.6, -1.6], [2, 5, 2], list(uvs["leg_r_thigh"]), rotation=[0, 0, 22], pivot=[-1.8, 8.0, -0.6]),
                            _cube([-4.8, 2.8, -1.6], [2, 2, 2], list(uvs["leg_r_knee"])),
                            _cube([-5.0, 0.6, -1.6], [2, 4, 2], list(uvs["leg_r_shin"]), rotation=[0, 0, 10], pivot=[-3.8, 3.6, -0.6]),
                            _cube([-5.4, 0.0, -2.8], [2, 2, 3], list(uvs["leg_r_boot"]), rotation=[0, 18, 0], pivot=[-4.4, 1.0, -1.3]),
                        ],
                    },
                ],
            }
        ],
    }

    assert_uv_layout_clean(geo, (SHEET_W, SHEET_H))
    _save_json(GEO_DIR / "starlight_star_bright.geo.json", geo)
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    tex.save(TEX_DIR / "starlight_star_bright.png")
    glow.save(TEX_DIR / "starlight_star_bright_glowmask.png")

    anims = {
        "format_version": "1.8.0",
        "animations": {
            "animation.starlight_star_bright.idle": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "body": {"position": {"0.0": [0, 0, 0], "1.2": [0, 0.45, 0], "2.4": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, -2], "1.2": [3, 0, 2], "2.4": [0, 0, -2]}},
                    "arm_ul": {"rotation": {"0.0": [0, 0, -6], "1.2": [6, -6, 6], "2.4": [0, 0, -6]}},
                    "arm_ll": {"rotation": {"0.0": [0, 0, 6], "1.2": [-6, -6, -6], "2.4": [0, 0, 6]}},
                    "arm_ur": {"rotation": {"0.0": [0, 0, 6], "1.2": [6, 6, -6], "2.4": [0, 0, 6]}},
                    "arm_lr": {"rotation": {"0.0": [0, 0, -6], "1.2": [-6, 6, 6], "2.4": [0, 0, -6]}},
                    "hand_eye_ul": {"rotation": {"0.0": [0, 0, 0], "1.2": [0, -14, 0], "2.4": [0, 0, 0]}},
                    "hand_eye_ur": {"rotation": {"0.0": [0, 0, 0], "1.2": [0, 14, 0], "2.4": [0, 0, 0]}},
                },
            },
            "animation.starlight_star_bright.walk": {
                "loop": True,
                "animation_length": 0.9,
                "bones": {
                    "leg_l": {"rotation": {"0.0": [22, 0, 0], "0.45": [-18, 0, 0], "0.9": [22, 0, 0]}},
                    "leg_r": {"rotation": {"0.0": [22, 0, 0], "0.45": [-18, 0, 0], "0.9": [22, 0, 0]}},
                    "leg_c": {"rotation": {"0.0": [-22, 0, 0], "0.45": [22, 0, 0], "0.9": [-22, 0, 0]}},
                    "body": {"rotation": {"0.0": [4, 0, -3], "0.45": [4, 0, 3], "0.9": [4, 0, -3]}},
                    "head": {"rotation": {"0.0": [-4, 0, 3], "0.45": [-2, 0, -3], "0.9": [-4, 0, 3]}},
                    "arm_ul": {"rotation": {"0.0": [12, -10, 0], "0.45": [-12, 10, 0], "0.9": [12, -10, 0]}},
                    "arm_ll": {"rotation": {"0.0": [-10, 8, 0], "0.45": [10, -8, 0], "0.9": [-10, 8, 0]}},
                    "arm_ur": {"rotation": {"0.0": [-12, 10, 0], "0.45": [12, -10, 0], "0.9": [-12, 10, 0]}},
                    "arm_lr": {"rotation": {"0.0": [10, -8, 0], "0.45": [-10, 8, 0], "0.9": [10, -8, 0]}},
                },
            },
            "animation.starlight_star_bright.sit": {
                "loop": True,
                "animation_length": 2.4,
                "bones": {
                    "body": {"position": {"0.0": [0, -2.5, 0], "1.2": [0, -2.2, 0], "2.4": [0, -2.5, 0]}},
                    "head": {"rotation": {"0.0": [12, 0, 0], "1.2": [15, 0, 0], "2.4": [12, 0, 0]}},
                    "leg_l": {"rotation": {"0.0": [-28, 0, -10], "1.2": [-28, 0, -10], "2.4": [-28, 0, -10]}},
                    "leg_r": {"rotation": {"0.0": [-28, 0, 10], "1.2": [-28, 0, 10], "2.4": [-28, 0, 10]}},
                    "leg_c": {"rotation": {"0.0": [28, 0, 0], "1.2": [28, 0, 0], "2.4": [28, 0, 0]}},
                    "arm_ul": {"rotation": {"0.0": [12, 22, 18], "1.2": [12, 26, 20], "2.4": [12, 22, 18]}},
                    "arm_ll": {"rotation": {"0.0": [12, 24, 14], "1.2": [12, 28, 16], "2.4": [12, 24, 14]}},
                    "arm_ur": {"rotation": {"0.0": [12, -22, -18], "1.2": [12, -26, -20], "2.4": [12, -22, -18]}},
                    "arm_lr": {"rotation": {"0.0": [12, -24, -14], "1.2": [12, -28, -16], "2.4": [12, -24, -14]}},
                },
            },
            "animation.starlight_star_bright.attack": {
                "animation_length": 0.55,
                "bones": {
                    "body": {"rotation": {"0.0": [0, 0, 0], "0.18": [-12, 0, 0], "0.34": [16, 0, 0], "0.55": [0, 0, 0]}},
                    "head": {"rotation": {"0.0": [0, 0, 0], "0.18": [-10, 0, 0], "0.34": [10, 0, 0], "0.55": [0, 0, 0]}},
                    "arm_ul": {"rotation": {"0.0": [0, 0, 0], "0.16": [0, 18, -18], "0.32": [0, -52, 8], "0.55": [0, 0, 0]}},
                    "arm_ll": {"rotation": {"0.0": [0, 0, 0], "0.16": [0, 18, -10], "0.32": [0, -52, -8], "0.55": [0, 0, 0]}},
                    "arm_ur": {"rotation": {"0.0": [0, 0, 0], "0.16": [0, -18, 18], "0.32": [0, 52, -8], "0.55": [0, 0, 0]}},
                    "arm_lr": {"rotation": {"0.0": [0, 0, 0], "0.16": [0, -18, 10], "0.32": [0, 52, 8], "0.55": [0, 0, 0]}},
                },
            },
        },
    }
    _save_json(ANIM_DIR / "starlight_star_bright.animation.json", anims)
    print("Generated Starlight Star Bright 256x256 art, glowmask, geo, and animations.")


if __name__ == "__main__":
    build_starlight_star_bright()
