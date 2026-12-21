"""Generates Pass-1 Art-Gate GeckoLib model, textures, glowmask, animations, and
block/item textures for Phase 10 Stage 1:

  - artilian_mech (9.0-block-tall Jaeger/kaiju bipedal mech, 256x128 + glowmask)
  - mech_bay block faces (top, front, side, bottom)
  - mech_recall_beacon item icon (16x16)

Run from the project root:
    python tools/art/make_mech_art.py
"""
from __future__ import annotations

import json
from pathlib import Path
from PIL import Image

from art_lib import (
    assert_uv_layout_clean,
    box_faces,
    box_rect,
    fill_rect,
    paint_faceted_crystal,
    paint_forged_metal,
    put_px,
)

ASSETS = Path("src/main/resources/assets/artilian")

# Dark structural anchor (Arcane Slate forged metal, 7-stop ramp)
SLATE_RAMP = [
    (22, 19, 32, 255),
    (31, 28, 44, 255),
    (43, 38, 61, 255),
    (58, 53, 80, 255),
    (75, 69, 102, 255),
    (95, 89, 126, 255),
    (118, 112, 152, 255),
]

# Secondary dark gunmetal for joints, pistons & inner frame
GUNMETAL_RAMP = [
    (16, 17, 24, 255),
    (25, 27, 36, 255),
    (36, 39, 51, 255),
    (50, 54, 69, 255),
    (66, 71, 89, 255),
    (84, 90, 110, 255),
]

# Sunsteel Gold armor trim & pauldrons (7-stop ramp)
GOLD_RAMP = [
    (122, 62, 12, 255),
    (158, 86, 18, 255),
    (194, 114, 28, 255),
    (228, 144, 42, 255),
    (255, 168, 64, 255),
    (255, 198, 108, 255),
    (255, 228, 168, 255),
]

# Starlight Teal emissive conduits, visor, reactor & optic
TEAL_RAMP = [
    (12, 82, 78, 255),
    (22, 124, 116, 255),
    (36, 170, 156, 255),
    (56, 217, 192, 255),
    (112, 242, 222, 255),
    (186, 255, 244, 255),
]

TEAL_GLOW = (56, 217, 192, 255)
TEAL_BRIGHT = (168, 255, 240, 255)
GOLD_GLOW = (255, 175, 72, 255)


class UvPacker:
    """Simple shelf packer guaranteeing non-overlapping box-UV rects inside 256x128."""

    def __init__(self, width: int = 256, height: int = 128) -> None:
        self.width = width
        self.height = height
        self.x = 0
        self.y = 0
        self.row_h = 0

    def alloc(self, w: int, h: int, d: int) -> tuple[int, int]:
        rw, rh = 2 * (w + d), h + d
        if self.x + rw > self.width:
            self.x = 0
            self.y += self.row_h
            self.row_h = 0
        if self.y + rh > self.height:
            raise ValueError(f"UV sheet {self.width}x{self.height} overflow at cube {(w, h, d)}")
        u, v = self.x, self.y
        self.x += rw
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
    inflate: float = 0.0,
    glow: bool = False,
    seed: int = 0,
) -> None:
    w, h, d = size
    u, v = packer.alloc(w, h, d)
    cube: dict = {
        "origin": origin,
        "size": [w, h, d],
        "uv": [u, v],
    }
    if inflate != 0.0:
        cube["inflate"] = inflate
    if rotation is not None:
        cube["rotation"] = rotation
        cube["pivot"] = pivot if pivot is not None else [
            origin[0] + w / 2.0,
            origin[1] + h / 2.0,
            origin[2] + d / 2.0,
        ]
    cubes_list.append(cube)
    paint_ops.append((u, v, w, h, d, material, glow, seed))


def build_mech_geo_and_textures() -> tuple[dict, Image.Image, Image.Image]:
    packer = UvPacker(512, 256)
    paint_ops: list[tuple] = []
    bones: list[dict] = []

    def make_bone(name: str, pivot: list[float], parent: str | None = None) -> tuple[dict, list[dict]]:
        cubes: list[dict] = []
        bone: dict = {"name": name, "pivot": pivot, "cubes": cubes}
        if parent is not None:
            bone["parent"] = parent
        bones.append(bone)
        return bone, cubes

    # Root & Pelvis (y=58..72)
    _, _ = make_bone("root", [0, 0, 0])
    _, pelvis_cubes = make_bone("pelvis", [0, 62, 0], parent="root")
    add_cube(pelvis_cubes, paint_ops, packer, [-16, 58, -10], [32, 12, 20], "slate", seed=10)
    add_cube(pelvis_cubes, paint_ops, packer, [-7, 56, -12], [14, 14, 4], "gold", seed=11)
    add_cube(pelvis_cubes, paint_ops, packer, [-18, 60, -8], [4, 10, 16], "gunmetal", seed=12)
    add_cube(pelvis_cubes, paint_ops, packer, [14, 60, -8], [4, 10, 16], "gunmetal", seed=13)

    # Torso (y=70..120) — broad Jaeger chest, recessed cockpit, reactor core & dorsal thrusters
    _, torso_cubes = make_bone("torso", [0, 70, 0], parent="pelvis")
    # Main upper torso mass
    add_cube(torso_cubes, paint_ops, packer, [-22, 70, -13], [44, 46, 26], "slate", seed=20)
    # Waist core cylinder block
    add_cube(torso_cubes, paint_ops, packer, [-14, 68, -11], [28, 8, 22], "gunmetal", seed=21)
    # Left & Right armored chest plates framing the recessed cockpit
    add_cube(torso_cubes, paint_ops, packer, [-24, 86, -17], [14, 26, 6], "gold", seed=22)
    add_cube(torso_cubes, paint_ops, packer, [10, 86, -17], [14, 26, 6], "gold", seed=23)
    # Cockpit brow & chin guard (3D recessed frame)
    add_cube(torso_cubes, paint_ops, packer, [-12, 110, -18], [24, 6, 7], "slate", seed=24)
    add_cube(torso_cubes, paint_ops, packer, [-10, 84, -17], [20, 4, 5], "gunmetal", seed=25)
    # Recessed glowing panoramic cockpit visor
    add_cube(torso_cubes, paint_ops, packer, [-9, 90, -15], [18, 18, 3], "teal", glow=True, seed=26)
    # Central arc-reactor core below cockpit
    add_cube(torso_cubes, paint_ops, packer, [-6, 73, -15], [12, 10, 3], "teal", glow=True, seed=27)
    # Collar armor guards
    add_cube(torso_cubes, paint_ops, packer, [-18, 114, -10], [10, 8, 20], "gold", rotation=[0, 0, -10], seed=28)
    add_cube(torso_cubes, paint_ops, packer, [8, 114, -10], [10, 8, 20], "gold", rotation=[0, 0, 10], seed=29)
    # Dorsal twin jump-thruster pods
    add_cube(torso_cubes, paint_ops, packer, [-20, 82, 13], [14, 30, 10], "gunmetal", rotation=[8, 0, 0], seed=30)
    add_cube(torso_cubes, paint_ops, packer, [6, 82, 13], [14, 30, 10], "gunmetal", rotation=[8, 0, 0], seed=31)
    add_cube(torso_cubes, paint_ops, packer, [-17, 78, 15], [8, 5, 6], "teal", glow=True, seed=32)
    add_cube(torso_cubes, paint_ops, packer, [9, 78, 15], [8, 5, 6], "teal", glow=True, seed=33)

    # Shoulder Pet Co-Pilot Perch (child of torso on right pauldron, y=122)
    _, perch_cubes = make_bone("pet_perch", [-30, 122, 0], parent="torso")
    add_cube(perch_cubes, paint_ops, packer, [-38, 121, -8], [16, 3, 16], "gold", seed=35)
    add_cube(perch_cubes, paint_ops, packer, [-36, 124, -6], [12, 1, 12], "teal", glow=True, seed=36)

    # Head (y=118..144) — armored helmet, V-crest antennae, recessed optic slit
    _, head_cubes = make_bone("head", [0, 118, 0], parent="torso")
    add_cube(head_cubes, paint_ops, packer, [-10, 118, -10], [20, 20, 20], "slate", seed=40)
    add_cube(head_cubes, paint_ops, packer, [-11, 134, -11], [22, 5, 22], "gold", seed=41)
    # Recessed glowing optic visor slit
    add_cube(head_cubes, paint_ops, packer, [-7, 125, -11], [14, 5, 2], "teal", glow=True, seed=42)
    # Angled V-crest antennae reaching 144 units (9.0 blocks)
    add_cube(head_cubes, paint_ops, packer, [-15, 136, -9], [4, 10, 3], "gold", rotation=[0, 0, -24], seed=43)
    add_cube(head_cubes, paint_ops, packer, [11, 136, -9], [4, 10, 3], "gold", rotation=[0, 0, 24], seed=44)

    # Left Arm & Forearm (x = +22..+40)
    _, l_arm = make_bone("left_arm", [24, 110, 0], parent="torso")
    add_cube(l_arm, paint_ops, packer, [22, 104, -11], [18, 18, 22], "gold", seed=50)
    add_cube(l_arm, paint_ops, packer, [24, 84, -7], [12, 22, 14], "slate", seed=51)
    _, l_forearm = make_bone("left_forearm", [30, 84, 0], parent="left_arm")
    add_cube(l_forearm, paint_ops, packer, [22, 56, -9], [16, 28, 18], "slate", seed=52)
    add_cube(l_forearm, paint_ops, packer, [23, 48, -7], [14, 10, 14], "gunmetal", seed=53)

    # Right Arm & Forearm (x = -40..-22)
    _, r_arm = make_bone("right_arm", [-24, 110, 0], parent="torso")
    add_cube(r_arm, paint_ops, packer, [-40, 104, -11], [18, 18, 22], "gold", seed=60)
    add_cube(r_arm, paint_ops, packer, [-36, 84, -7], [12, 22, 14], "slate", seed=61)
    _, r_forearm = make_bone("right_forearm", [-30, 84, 0], parent="right_arm")
    add_cube(r_forearm, paint_ops, packer, [-38, 56, -9], [16, 28, 18], "slate", seed=62)
    add_cube(r_forearm, paint_ops, packer, [-37, 48, -7], [14, 10, 14], "gunmetal", seed=63)

    # Left Leg, Shin & Foot (x = +6..+22, y = 0..60)
    _, l_leg = make_bone("left_leg", [14, 60, 0], parent="pelvis")
    add_cube(l_leg, paint_ops, packer, [6, 32, -9], [16, 28, 18], "slate", seed=70)
    _, l_shin = make_bone("left_shin", [14, 32, 0], parent="left_leg")
    add_cube(l_shin, paint_ops, packer, [5, 6, -10], [18, 26, 20], "slate", seed=71)
    add_cube(l_shin, paint_ops, packer, [7, 26, -12], [14, 10, 4], "gold", seed=72)
    _, l_foot = make_bone("left_foot", [14, 6, 0], parent="left_shin")
    add_cube(l_foot, paint_ops, packer, [4, 0, -15], [20, 7, 26], "gunmetal", seed=73)

    # Right Leg, Shin & Foot (x = -22..-6, y = 0..60)
    _, r_leg = make_bone("right_leg", [-14, 60, 0], parent="pelvis")
    add_cube(r_leg, paint_ops, packer, [-22, 32, -9], [16, 28, 18], "slate", seed=80)
    _, r_shin = make_bone("right_shin", [-14, 32, 0], parent="right_leg")
    add_cube(r_shin, paint_ops, packer, [-23, 6, -10], [18, 26, 20], "slate", seed=81)
    add_cube(r_shin, paint_ops, packer, [-21, 26, -12], [14, 10, 4], "gold", seed=82)
    _, r_foot = make_bone("right_foot", [-14, 6, 0], parent="right_shin")
    add_cube(r_foot, paint_ops, packer, [-24, 0, -15], [20, 7, 26], "gunmetal", seed=83)

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.artilian_mech",
                    "texture_width": 512,
                    "texture_height": 256,
                    "visible_bounds_width": 7,
                    "visible_bounds_height": 10.5,
                    "visible_bounds_offset": [0, 4.5, 0],
                },
                "bones": bones,
            }
        ],
    }

    assert_uv_layout_clean(geo, (512, 256))

    tex = Image.new("RGBA", (512, 256), (0, 0, 0, 0))
    glow_img = Image.new("RGBA", (512, 256), (0, 0, 0, 0))

    for u, v, w, h, d, material, is_glow, seed in paint_ops:
        if material == "slate":
            paint_forged_metal(tex, u, v, w, h, d, SLATE_RAMP, rivet_color=GOLD_RAMP[4], trim_color=GOLD_RAMP[3], seed=seed)
        elif material == "gunmetal":
            paint_forged_metal(tex, u, v, w, h, d, GUNMETAL_RAMP, rivet_color=SLATE_RAMP[-1], seed=seed)
        elif material == "gold":
            paint_forged_metal(tex, u, v, w, h, d, GOLD_RAMP, rivet_color=GOLD_RAMP[-1], trim_color=SLATE_RAMP[1], seed=seed)
        elif material == "teal":
            paint_faceted_crystal(tex, u, v, w, h, d, TEAL_RAMP, vein_color=TEAL_BRIGHT, seed=seed)

        if is_glow:
            paint_faceted_crystal(glow_img, u, v, w, h, d, TEAL_RAMP[2:], vein_color=TEAL_BRIGHT, seed=seed)

    return geo, tex, glow_img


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
                    "left_arm": {"rotation": {"0.0": [0, 0, 4], "1.2": [-4, 0, 7], "2.4": [0, 0, 4]}},
                    "right_arm": {"rotation": {"0.0": [0, 0, -4], "1.2": [4, 0, -7], "2.4": [0, 0, -4]}},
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

    # Top: docking pad with teal/gold chevron ring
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

    # Front: control console screen + status lights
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

    # Side: riveted arcane-slate armor plates
    side = Image.new("RGBA", (16, 16), SLATE_RAMP[2])
    fill_rect(side, (0, 0, 16, 2), GOLD_RAMP[3])
    fill_rect(side, (1, 2, 14, 12), SLATE_RAMP[3])
    fill_rect(side, (2, 7, 12, 2), GUNMETAL_RAMP[1])
    for x, y in ((2, 3), (13, 3), (2, 12), (13, 12)):
        put_px(side, x, y, GOLD_RAMP[5])
    fill_rect(side, (0, 14, 16, 2), GUNMETAL_RAMP[2])
    side.save(block_dir / "mech_bay_side.png")

    # Bottom: heavy steel baseplate
    bottom = Image.new("RGBA", (16, 16), GUNMETAL_RAMP[1])
    fill_rect(bottom, (2, 2, 12, 12), GUNMETAL_RAMP[2])
    fill_rect(bottom, (5, 5, 6, 6), GUNMETAL_RAMP[3])
    bottom.save(block_dir / "mech_bay_bottom.png")


def make_recall_beacon_texture(item_dir: Path) -> None:
    item_dir.mkdir(parents=True, exist_ok=True)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    # Antenna mast
    fill_rect(img, (7, 1, 2, 4), GOLD_RAMP[4])
    put_px(img, 7, 1, TEAL_BRIGHT)
    put_px(img, 8, 1, TEAL_BRIGHT)
    # Bezel body
    fill_rect(img, (4, 5, 8, 8), SLATE_RAMP[3])
    fill_rect(img, (5, 4, 6, 1), GOLD_RAMP[4])
    fill_rect(img, (5, 13, 6, 2), GUNMETAL_RAMP[2])
    # Glowing teal core
    fill_rect(img, (6, 7, 4, 4), TEAL_RAMP[3])
    fill_rect(img, (7, 8, 2, 2), TEAL_BRIGHT)
    # Gold corner rivets
    for x, y in ((4, 5), (11, 5), (4, 12), (11, 12)):
        put_px(img, x, y, GOLD_RAMP[5])
    img.save(item_dir / "mech_recall_beacon.png")


def main() -> None:
    geo, tex, glow = build_mech_geo_and_textures()
    anims = build_mech_animations()

    geo_path = ASSETS / "geo" / "entity" / "artilian_mech.geo.json"
    tex_path = ASSETS / "textures" / "entity" / "artilian_mech.png"
    glow_path = ASSETS / "textures" / "entity" / "artilian_mech_glowmask.png"
    anim_path = ASSETS / "animations" / "entity" / "artilian_mech.animation.json"

    for p in (geo_path, tex_path, glow_path, anim_path):
        p.parent.mkdir(parents=True, exist_ok=True)

    geo_path.write_text(json.dumps(geo, indent=2) + "\n", encoding="utf-8")
    tex.save(tex_path)
    glow.save(glow_path)
    anim_path.write_text(json.dumps(anims, indent=2) + "\n", encoding="utf-8")

    make_16x16_block_textures(ASSETS / "textures" / "block")
    make_recall_beacon_texture(ASSETS / "textures" / "item")
    print("Generated artilian_mech (144u = 9.0 blocks tall), mech_bay, and mech_recall_beacon assets.")


if __name__ == "__main__":
    main()
