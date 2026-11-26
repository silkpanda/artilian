"""Generates GeckoLib model, animations, 256x256 texture, and glowmask for Starlight Star Bright (Pass 2).

Art Pass 2 creative refinement keeping the kid's core structure (3 face eyes, 4 eyeball hands,
3 legs) while elevating the silhouette and proportions into a polished storybook-fantasy creature:
- Sculpted tapered celestial head with sweeping cosmic star-crest fins, recessed nebula-indigo
  visor faceplate, 3 arched glowing eyes (elevated central third-eye + 2 side eyes), and glowing smile
- Tapered star-weaver torso with sculpted shoulder mantle, recessed star-crystal core, slim waist,
  and 2 floating astral crystal shards hovering behind the shoulders
- 4 dynamically fanned arms (upper pair sweeping upward/forward, lower pair sweeping outward/down)
  with glowing elbow rings and sculpted multi-layered ocular orbs + 4 fanned 3D star-ray lashes each
- 3 sleek digitigrade-style tripod strider legs (front-left, front-right, rear-center) with
  cosmic-indigo thigh plates, glowing cyan knee gems, tapered shins, and pointed star-boots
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

# Deep nebula indigo structural anchor (visor, mantle, joints, hand-eye orbs, spikes, boots)
NEBULA_INDIGO_RAMP = [
    (12, 18, 42, 255),
    (18, 26, 56, 255),
    (24, 34, 72, 255),
    (30, 42, 86, 255),
    (36, 50, 100, 255),
    (42, 58, 114, 255),
]

# Celestial sky-blue primary body
CELESTIAL_BLUE_RAMP = [
    (42, 116, 198, 255),
    (60, 140, 218, 255),
    (80, 164, 234, 255),
    (104, 188, 246, 255),
    (130, 210, 254, 255),
    (156, 228, 255, 255),
]

# Radiant starlight cyan glow (eyes, hand-eye irises, chest core, knee gems, ray tips)
STAR_CYAN_RAMP = [
    (96, 224, 248, 255),
    (130, 236, 252, 255),
    (164, 244, 255, 255),
    (194, 250, 255, 255),
    (220, 254, 255, 255),
    (242, 255, 255, 255),
]

# Twilight amethyst/violet glow (vertical slit pupils, floating astral shards, Eye Realm trim)
TWILIGHT_VIOLET_RAMP = [
    (108, 44, 186, 255),
    (134, 58, 208, 255),
    (160, 74, 226, 255),
    (184, 92, 240, 255),
    (208, 110, 250, 255),
    (228, 126, 255, 255),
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
    if kind == "celestial_blue":
        paint_organic_shaded(tex, u, v, w, h, d, CELESTIAL_BLUE_RAMP, spot_color=(194, 250, 255, 115), seed=seed)
    elif kind == "nebula_indigo":
        paint_weathered_stone(tex, u, v, w, h, d, NEBULA_INDIGO_RAMP, crack_color=(130, 210, 254, 85), seed=seed)
    elif kind == "star_cyan":
        paint_faceted_crystal(tex, u, v, w, h, d, STAR_CYAN_RAMP, vein_color=(242, 255, 255, 240), seed=seed)
        paint_faceted_crystal(glow, u, v, w, h, d, STAR_CYAN_RAMP, seed=seed)
    elif kind == "twilight_violet":
        paint_faceted_crystal(tex, u, v, w, h, d, TWILIGHT_VIOLET_RAMP, vein_color=(228, 126, 255, 225), seed=seed)
        paint_faceted_crystal(glow, u, v, w, h, d, TWILIGHT_VIOLET_RAMP, seed=seed)
    elif kind == "ray_lash":
        paint_weathered_stone(tex, u, v, w, h, d, NEBULA_INDIGO_RAMP, crack_color=(160, 74, 226, 120), seed=seed)
        # Bright starlight tip on the outer end of each radiating star-ray lash
        faces = box_faces(u, v, w, h, d)
        for fx, fy, fw, fh in faces.values():
            if fw >= 1 and fh >= 1:
                put_px(tex, fx + fw - 1, fy, (194, 250, 255, 255))
                put_px(glow, fx + fw - 1, fy, (194, 250, 255, 230))
    else:
        raise ValueError(f"Unknown material kind: {kind}")


def build_starlight_star_bright() -> None:
    parts: list[tuple[str, list[float], str]] = [
        # Tapered torso, sculpted mantle, star-core & floating astral shards
        ("torso_waist", [3, 3, 3], "celestial_blue"),
        ("torso_chest", [5, 5, 4], "celestial_blue"),
        ("torso_mantle", [6, 2, 5], "nebula_indigo"),
        ("torso_core_bezel", [3, 3, 1], "nebula_indigo"),
        ("torso_core_gem", [2, 2, 1], "star_cyan"),
        ("torso_neck", [2, 2, 2], "celestial_blue"),
        ("shard_l", [2, 4, 1], "twilight_violet"),
        ("shard_r", [2, 4, 1], "twilight_violet"),
        # Sculpted celestial head + crest fins + 3 arched eyes + glowing smile
        ("head_jaw", [7, 2, 5], "celestial_blue"),
        ("head_face", [9, 5, 6], "celestial_blue"),
        ("head_crown", [7, 2, 5], "celestial_blue"),
        ("head_dome_cap", [5, 1, 4], "celestial_blue"),
        ("head_star_v", [1, 3, 1], "star_cyan"),
        ("head_star_h", [3, 1, 1], "star_cyan"),
        ("head_visor", [8, 4, 1], "nebula_indigo"),
        ("head_smile_l", [2, 1, 1], "star_cyan"),
        ("head_smile_mid", [3, 1, 1], "star_cyan"),
        ("head_smile_r", [2, 2, 1], "star_cyan"),
        # 3 face eyes (left, elevated larger center third-eye, right)
        ("face_eye_rim_l", [2, 2, 1], "nebula_indigo"),
        ("face_eye_glow_l", [2, 2, 1], "star_cyan"),
        ("face_eye_pupil_l", [1, 2, 1], "twilight_violet"),
        ("face_eye_rim_c", [3, 3, 1], "nebula_indigo"),
        ("face_eye_glow_c", [2, 3, 1], "star_cyan"),
        ("face_eye_pupil_c", [1, 2, 1], "twilight_violet"),
        ("face_eye_rim_r", [2, 2, 1], "nebula_indigo"),
        ("face_eye_glow_r", [2, 2, 1], "star_cyan"),
        ("face_eye_pupil_r", [1, 2, 1], "twilight_violet"),
    ]

    # 3 sleek digitigrade-style tripod strider legs (left, rear-center, right)
    for leg_id in ("l", "c", "r"):
        parts.extend([
            (f"leg_{leg_id}_hip", [2, 2, 2], "nebula_indigo"),
            (f"leg_{leg_id}_thigh", [2, 5, 2], "celestial_blue"),
            (f"leg_{leg_id}_knee_gem", [2, 2, 2], "star_cyan"),
            (f"leg_{leg_id}_shin", [2, 5, 2], "celestial_blue"),
            (f"leg_{leg_id}_boot", [2, 2, 3], "nebula_indigo"),
        ])

    # 4 dynamically fanned arms (upper/lower left & right) with sculpted ocular orbs + 4 star-ray lashes each
    for arm_id in ("ul", "ll", "ur", "lr"):
        parts.extend([
            (f"arm_{arm_id}_upper", [5, 2, 2], "celestial_blue"),
            (f"arm_{arm_id}_elbow", [2, 2, 2], "star_cyan"),
            (f"arm_{arm_id}_fore", [4, 2, 2], "celestial_blue"),
            (f"hand_{arm_id}_orb_core", [4, 4, 3], "nebula_indigo"),
            (f"hand_{arm_id}_orb_cap_t", [3, 1, 2], "nebula_indigo"),
            (f"hand_{arm_id}_orb_cap_b", [3, 1, 2], "nebula_indigo"),
            (f"hand_{arm_id}_iris", [3, 3, 1], "star_cyan"),
            (f"hand_{arm_id}_pupil", [1, 2, 1], "twilight_violet"),
            (f"hand_{arm_id}_ray_1", [3, 1, 1], "ray_lash"),
            (f"hand_{arm_id}_ray_2", [3, 1, 1], "ray_lash"),
            (f"hand_{arm_id}_ray_3", [3, 1, 1], "ray_lash"),
            (f"hand_{arm_id}_ray_4", [3, 1, 1], "ray_lash"),
        ])

    uvs = _pack_uvs(parts)
    tex = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    glow = Image.new("RGBA", (SHEET_W, SHEET_H), (0, 0, 0, 0))
    for i, (name, size, kind) in enumerate(parts):
        u, v = uvs[name]
        _paint_cube(tex, glow, u, v, size, kind, seed=2400 + i)

    def _make_arm_bones(
        bone_prefix: str,
        side: int,        # +1 for left (+X), -1 for right (-X)
        pivot_y: float,
        upper_z_rot: float,
        upper_y_rot: float,
        fore_z_rot: float,
        z_offset: float,
    ) -> list[dict]:
        upper_origin_x = 2.0 if side > 0 else -7.0
        elbow_x = 7.0 * side
        fore_origin_x = 7.0 if side > 0 else -11.0
        hand_x = 11.0 * side
        orb_origin_x = 11.0 if side > 0 else -15.0
        cap_origin_x = 11.5 if side > 0 else -14.5
        iris_origin_x = 11.5 if side > 0 else -14.5
        pupil_origin_x = 12.5 if side > 0 else -13.5
        ray_origin_x = 14.6 if side > 0 else -17.6
        ray_pivot_x = 14.6 * side

        return [
            {
                "name": f"arm_{bone_prefix}",
                "parent": "body",
                "pivot": [2.0 * side, pivot_y, z_offset],
                "rotation": [0, upper_y_rot * side, upper_z_rot * side],
                "cubes": [
                    _cube([upper_origin_x, pivot_y - 1.0, z_offset - 1.0], [5, 2, 2], list(uvs[f"arm_{bone_prefix}_upper"])),
                ],
            },
            {
                "name": f"forearm_{bone_prefix}",
                "parent": f"arm_{bone_prefix}",
                "pivot": [elbow_x, pivot_y, z_offset],
                "rotation": [0, -10.0 * side, fore_z_rot * side],
                "cubes": [
                    _cube([elbow_x - 1.0, pivot_y - 1.0, z_offset - 1.0], [2, 2, 2], list(uvs[f"arm_{bone_prefix}_elbow"])),
                    _cube([fore_origin_x, pivot_y - 1.0, z_offset - 1.0], [4, 2, 2], list(uvs[f"arm_{bone_prefix}_fore"])),
                ],
            },
            {
                "name": f"hand_eye_{bone_prefix}",
                "parent": f"forearm_{bone_prefix}",
                "pivot": [hand_x, pivot_y, z_offset],
                "cubes": [
                    _cube([orb_origin_x, pivot_y - 2.0, z_offset - 1.5], [4, 4, 3], list(uvs[f"hand_{bone_prefix}_orb_core"])),
                    _cube([cap_origin_x, pivot_y + 1.8, z_offset - 1.0], [3, 1, 2], list(uvs[f"hand_{bone_prefix}_orb_cap_t"])),
                    _cube([cap_origin_x, pivot_y - 2.8, z_offset - 1.0], [3, 1, 2], list(uvs[f"hand_{bone_prefix}_orb_cap_b"])),
                    _cube([iris_origin_x, pivot_y - 1.5, z_offset - 1.9], [3, 3, 1], list(uvs[f"hand_{bone_prefix}_iris"])),
                    _cube([pupil_origin_x, pivot_y - 1.0, z_offset - 2.2], [1, 2, 1], list(uvs[f"hand_{bone_prefix}_pupil"])),
                    # 4 fanned 3D star-ray finger-lashes
                    _cube([ray_origin_x, pivot_y + 1.5, z_offset - 0.5], [3, 1, 1], list(uvs[f"hand_{bone_prefix}_ray_1"]),
                          rotation=[0, -8 * side, -38 * side], pivot=[ray_pivot_x, pivot_y + 2.0, z_offset]),
                    _cube([ray_origin_x, pivot_y + 0.5, z_offset - 0.5], [3, 1, 1], list(uvs[f"hand_{bone_prefix}_ray_2"]),
                          rotation=[0, -6 * side, -12 * side], pivot=[ray_pivot_x, pivot_y + 0.8, z_offset]),
                    _cube([ray_origin_x, pivot_y - 0.8, z_offset - 0.5], [3, 1, 1], list(uvs[f"hand_{bone_prefix}_ray_3"]),
                          rotation=[0, -6 * side, 12 * side], pivot=[ray_pivot_x, pivot_y - 0.5, z_offset]),
                    _cube([ray_origin_x, pivot_y - 2.0, z_offset - 0.5], [3, 1, 1], list(uvs[f"hand_{bone_prefix}_ray_4"]),
                          rotation=[0, -8 * side, 38 * side], pivot=[ray_pivot_x, pivot_y - 1.5, z_offset]),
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
                    "visible_bounds_width": 3.0,
                    "visible_bounds_height": 2.5,
                    "visible_bounds_offset": [0, 1.0, 0],
                },
                "bones": [
                    {"name": "root", "pivot": [0, 0, 0]},
                    {
                        "name": "body",
                        "parent": "root",
                        "pivot": [0, 10.5, 0],
                        "cubes": [
                            _cube([-1.5, 8.2, -1.5], [3, 3, 3], list(uvs["torso_waist"])),
                            _cube([-2.5, 11.0, -2.0], [5, 5, 4], list(uvs["torso_chest"])),
                            _cube([-3.0, 14.6, -2.5], [6, 2, 5], list(uvs["torso_mantle"])),
                            _cube([-1.5, 11.8, -2.3], [3, 3, 1], list(uvs["torso_core_bezel"])),
                            _cube([-1.0, 12.3, -2.7], [2, 2, 1], list(uvs["torso_core_gem"])),
                            _cube([-1.0, 16.4, -1.0], [2, 2, 2], list(uvs["torso_neck"])),
                        ],
                    },
                    {
                        "name": "astral_shards",
                        "parent": "body",
                        "pivot": [0, 15.5, 3.0],
                        "cubes": [
                            _cube([3.2, 15.0, 2.2], [2, 4, 1], list(uvs["shard_l"]), rotation=[-14, 10, -24], pivot=[4.2, 17.0, 2.7]),
                            _cube([-5.2, 15.0, 2.2], [2, 4, 1], list(uvs["shard_r"]), rotation=[-14, -10, 24], pivot=[-4.2, 17.0, 2.7]),
                        ],
                    },
                    {
                        "name": "head",
                        "parent": "body",
                        "pivot": [0, 18.0, 0],
                        "cubes": [
                            _cube([-3.5, 17.5, -2.5], [7, 2, 5], list(uvs["head_jaw"])),
                            _cube([-4.5, 19.2, -3.0], [9, 5, 6], list(uvs["head_face"])),
                            _cube([-3.5, 24.0, -2.5], [7, 2, 5], list(uvs["head_crown"])),
                            _cube([-2.5, 25.8, -2.0], [5, 1, 4], list(uvs["head_dome_cap"])),
                            # Recessed nebula-indigo visor faceplate
                            _cube([-4.0, 19.8, -3.3], [8, 4, 1], list(uvs["head_visor"])),
                            # Glowing crescent smile
                            _cube([-2.4, 18.4, -3.3], [2, 1, 1], list(uvs["head_smile_l"]), rotation=[0, 0, 14]),
                            _cube([-0.8, 18.1, -3.3], [3, 1, 1], list(uvs["head_smile_mid"])),
                            _cube([1.6, 18.4, -3.3], [2, 2, 1], list(uvs["head_smile_r"]), rotation=[0, 0, -20]),
                            # 3 arched face eyes (Left, elevated larger Center third-eye, Right)
                            _cube([2.0, 20.6, -3.6], [2, 2, 1], list(uvs["face_eye_rim_l"])),
                            _cube([2.0, 20.6, -3.9], [2, 2, 1], list(uvs["face_eye_glow_l"])),
                            _cube([2.5, 20.6, -4.2], [1, 2, 1], list(uvs["face_eye_pupil_l"])),
                            _cube([-1.5, 21.0, -3.7], [3, 3, 1], list(uvs["face_eye_rim_c"])),
                            _cube([-1.0, 21.0, -4.0], [2, 3, 1], list(uvs["face_eye_glow_c"])),
                            _cube([-0.5, 21.5, -4.3], [1, 2, 1], list(uvs["face_eye_pupil_c"])),
                            _cube([-4.0, 20.6, -3.6], [2, 2, 1], list(uvs["face_eye_rim_r"])),
                            _cube([-4.0, 20.6, -3.9], [2, 2, 1], list(uvs["face_eye_glow_r"])),
                            _cube([-3.5, 20.6, -4.2], [1, 2, 1], list(uvs["face_eye_pupil_r"])),
                        ],
                    },
                    {
                        "name": "head_star",
                        "parent": "head",
                        "pivot": [0, 29.0, 0],
                        "cubes": [
                            _cube([-0.5, 27.5, -0.5], [1, 3, 1], list(uvs["head_star_v"])),
                            _cube([-1.5, 28.5, -0.5], [3, 1, 1], list(uvs["head_star_h"])),
                        ],
                    },
                    # 4 dynamically fanned arms (upper sweeping up, lower sweeping out/down)
                    *_make_arm_bones("ul", 1, 14.8, 24.0, 12.0, 10.0, -0.4),
                    *_make_arm_bones("ll", 1, 11.2, -20.0, 14.0, -10.0, 0.4),
                    *_make_arm_bones("ur", -1, 14.8, 24.0, 12.0, 10.0, -0.4),
                    *_make_arm_bones("lr", -1, 11.2, -20.0, 14.0, -10.0, 0.4),
                    # 3 sleek digitigrade-style tripod strider legs
                    {
                        "name": "leg_l",
                        "parent": "root",
                        "pivot": [1.8, 9.0, -0.8],
                        "cubes": [
                            _cube([1.0, 7.6, -1.8], [2, 2, 2], list(uvs["leg_l_hip"])),
                            _cube([1.6, 3.8, -2.0], [2, 5, 2], list(uvs["leg_l_thigh"]), rotation=[-12, 0, -20], pivot=[2.0, 8.6, -1.0]),
                            _cube([2.6, 3.4, -2.6], [2, 2, 2], list(uvs["leg_l_knee_gem"])),
                            _cube([2.8, 0.6, -1.8], [2, 5, 2], list(uvs["leg_l_shin"]), rotation=[12, 0, -6], pivot=[3.6, 4.2, -1.2]),
                            _cube([3.0, 0.0, -3.0], [2, 2, 3], list(uvs["leg_l_boot"]), rotation=[0, -16, 0], pivot=[4.0, 1.0, -1.5]),
                        ],
                    },
                    {
                        "name": "leg_c",
                        "parent": "root",
                        "pivot": [0, 9.0, 1.4],
                        "cubes": [
                            _cube([-1.0, 7.6, 0.6], [2, 2, 2], list(uvs["leg_c_hip"])),
                            _cube([-1.0, 3.8, 1.0], [2, 5, 2], list(uvs["leg_c_thigh"]), rotation=[20, 0, 0], pivot=[0, 8.6, 1.6]),
                            _cube([-1.0, 3.4, 2.0], [2, 2, 2], list(uvs["leg_c_knee_gem"])),
                            _cube([-1.0, 0.4, 1.8], [2, 5, 2], list(uvs["leg_c_shin"]), rotation=[-8, 0, 0], pivot=[0, 4.2, 2.8]),
                            _cube([-1.0, 0.0, 1.2], [2, 2, 3], list(uvs["leg_c_boot"])),
                        ],
                    },
                    {
                        "name": "leg_r",
                        "parent": "root",
                        "pivot": [-1.8, 9.0, -0.8],
                        "cubes": [
                            _cube([-3.0, 7.6, -1.8], [2, 2, 2], list(uvs["leg_r_hip"])),
                            _cube([-3.6, 3.8, -2.0], [2, 5, 2], list(uvs["leg_r_thigh"]), rotation=[-12, 0, 20], pivot=[-2.0, 8.6, -1.0]),
                            _cube([-4.6, 3.4, -2.6], [2, 2, 2], list(uvs["leg_r_knee_gem"])),
                            _cube([-4.8, 0.6, -1.8], [2, 5, 2], list(uvs["leg_r_shin"]), rotation=[12, 0, 6], pivot=[-3.6, 4.2, -1.2]),
                            _cube([-5.0, 0.0, -3.0], [2, 2, 3], list(uvs["leg_r_boot"]), rotation=[0, 16, 0], pivot=[-4.0, 1.0, -1.5]),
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
                    "body": {"position": {"0.0": [0, 0, 0], "1.2": [0, 0.55, 0], "2.4": [0, 0, 0]}},
                    "astral_shards": {"position": {"0.0": [0, 0, 0], "1.2": [0, 0.9, 0], "2.4": [0, 0, 0]}},
                    "head_star": {
                        "position": {"0.0": [0, 0, 0], "1.2": [0, 0.7, 0], "2.4": [0, 0, 0]},
                        "rotation": {"0.0": [0, 0, 0], "1.2": [0, 180, 0], "2.4": [0, 360, 0]},
                    },
                    "head": {"rotation": {"0.0": [0, 0, -2], "1.2": [4, 0, 2], "2.4": [0, 0, -2]}},
                    "arm_ul": {"rotation": {"0.0": [0, 0, -4], "1.2": [6, -6, 6], "2.4": [0, 0, -4]}},
                    "arm_ll": {"rotation": {"0.0": [0, 0, 4], "1.2": [-6, -6, -6], "2.4": [0, 0, 4]}},
                    "arm_ur": {"rotation": {"0.0": [0, 0, 4], "1.2": [6, 6, -6], "2.4": [0, 0, 4]}},
                    "arm_lr": {"rotation": {"0.0": [0, 0, -4], "1.2": [-6, 6, 6], "2.4": [0, 0, -4]}},
                    "hand_eye_ul": {"rotation": {"0.0": [0, 0, 0], "1.2": [0, -16, 0], "2.4": [0, 0, 0]}},
                    "hand_eye_ur": {"rotation": {"0.0": [0, 0, 0], "1.2": [0, 16, 0], "2.4": [0, 0, 0]}},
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
                    "body": {"position": {"0.0": [0, -2.6, 0], "1.2": [0, -2.3, 0], "2.4": [0, -2.6, 0]}},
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
    print("Generated Starlight Star Bright Pass 2 256x256 art, glowmask, geo, and animations.")


if __name__ == "__main__":
    build_starlight_star_bright()
