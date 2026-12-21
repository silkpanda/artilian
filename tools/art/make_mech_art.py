"""Generates v3-grade sculpted GeckoLib model, textures, glowmask, animations, and
block/item textures for Phase 10 Stage 1:

  - artilian_mech (9.0-block-tall / 144u Jaeger/kaiju bipedal mech, 512x512 + glowmask,
    chamfered/angled armor plates, splayed 3-toe feet, articulated hands, and 0-thickness
    curved alpha-cutout V-crest, shoulder fins, and swept thruster wings)
  - mech_bay block faces (top, front, side, bottom)
  - mech_recall_beacon item icon (16x16)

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
GOLD_EDGE = (255, 214, 130, 255)


class UvPacker:
    """Shelf packer guaranteeing non-overlapping box-UV rects inside 512x512."""

    def __init__(self, width: int = 512, height: int = 512) -> None:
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
    paint_ops.append(("cube", u, v, w, h, d, material, glow, seed))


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
    """Add a 0-thickness alpha-cutout plane ([w, h, 0] or [0, h, d]) with curved sprite art."""
    w, h, d = size
    u, v = packer.alloc(w, h, d)
    cube: dict = {
        "origin": origin,
        "size": [w, h, d],
        "uv": [u, v],
    }
    if rotation is not None:
        cube["rotation"] = rotation
        cube["pivot"] = pivot if pivot is not None else [
            origin[0] + w / 2.0,
            origin[1] + h / 2.0,
            origin[2] + d / 2.0,
        ]
    cubes_list.append(cube)
    paint_ops.append(("cutout", u, v, w, h, d, shape, mirror_x, 0))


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
) -> None:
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
                    # Swept curved V-crest crown (left & right swept horns meeting at center)
                    dx = abs(tx - 0.5) * 2.0
                    curve_y = 0.72 - 0.62 * (dx ** 1.4)
                    thickness = 0.24 * (1.0 - 0.45 * dx)
                    if abs((1.0 - ty) - (1.0 - curve_y)) <= thickness:
                        if dx < 0.14 and ty > 0.55:
                            color = TEAL_BRIGHT
                            is_glow = True
                        elif (1.0 - ty) > (1.0 - curve_y):
                            color = GOLD_RAMP[5]
                        else:
                            color = GOLD_RAMP[2]

                elif shape == "ear_fin":
                    # Swept curved side helmet fin tapering toward top-back
                    min_x = 0.15 + 0.45 * (1.0 - ty)
                    max_x = 0.92 - 0.15 * ((1.0 - ty) ** 2)
                    if min_x <= tx <= max_x and ty >= 0.08:
                        if abs(tx - (min_x + 0.12)) < 0.12:
                            color = TEAL_GLOW
                            is_glow = True
                        elif tx > max_x - 0.16:
                            color = GOLD_RAMP[5]
                        else:
                            color = SLATE_RAMP[3]

                elif shape == "shoulder_fin":
                    # Curved pauldron dorsal crest fin
                    arc = 0.85 * math.sin(tx * math.pi * 0.85)
                    if (1.0 - ty) <= arc and tx >= 0.08:
                        if abs((1.0 - ty) - arc * 0.65) < 0.14:
                            color = TEAL_GLOW
                            is_glow = True
                        elif (1.0 - ty) > arc - 0.18:
                            color = GOLD_EDGE
                        else:
                            color = GOLD_RAMP[3]

                elif shape == "thruster_wing":
                    # Swept aerodynamic Jaeger wing with scalloped trailing edge + teal energy vein
                    leading = 0.10 + 0.55 * (1.0 - ty)
                    scallop = 0.08 * math.sin(ty * math.pi * 3.0)
                    trailing = 0.95 - 0.18 * (ty ** 1.3) + scallop
                    if leading <= tx <= trailing:
                        if abs(tx - (leading + 0.18)) < 0.10:
                            color = TEAL_BRIGHT
                            is_glow = True
                        elif tx < leading + 0.10:
                            color = GOLD_RAMP[5]
                        elif tx > trailing - 0.10:
                            color = SLATE_RAMP[5]
                        else:
                            color = SLATE_RAMP[2]

                if color is not None:
                    put_px(tex, rx + lx, ry + ly, color)
                    if is_glow:
                        put_px(glow_img, rx + lx, ry + ly, color)


def _paint_curved_overlays(
    tex: Image.Image,
    glow_img: Image.Image,
    u: int,
    v: int,
    w: int,
    h: int,
    d: int,
    material: str,
) -> None:
    """Paint curved visor highlights, octagonal reactor rings, or circular perch runes."""
    f = box_faces(u, v, w, h, d)
    if material == "visor":
        rx, ry, rw, rh = f["front"]
        for ly in range(rh):
            for lx in range(rw):
                # Diagonal curved glass sheen across panoramic cockpit canopy
                if 2 <= lx + ly <= 5 or (rw - 5 <= lx - ly + rh <= rw - 2):
                    put_px(tex, rx + lx, ry + ly, TEAL_BRIGHT)
                    put_px(glow_img, rx + lx, ry + ly, TEAL_BRIGHT)
    elif material == "reactor":
        rx, ry, rw, rh = f["front"]
        cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
        max_r = min(rw, rh) * 0.48
        for ly in range(rh):
            for lx in range(rw):
                dist = math.hypot(lx - cx, ly - cy)
                if dist > max_r:
                    # Gold corner housing around circular reactor core
                    c = GOLD_RAMP[3]
                    put_px(tex, rx + lx, ry + ly, c)
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))
                elif dist > max_r * 0.72:
                    put_px(tex, rx + lx, ry + ly, TEAL_RAMP[2])
                    put_px(glow_img, rx + lx, ry + ly, TEAL_GLOW)
                else:
                    put_px(tex, rx + lx, ry + ly, TEAL_BRIGHT)
                    put_px(glow_img, rx + lx, ry + ly, TEAL_BRIGHT)
    elif material == "perch_pad":
        rx, ry, rw, rh = f["top"]
        cx, cy = (rw - 1) / 2.0, (rh - 1) / 2.0
        max_r = min(rw, rh) * 0.46
        for ly in range(rh):
            for lx in range(rw):
                dist = math.hypot(lx - cx, ly - cy)
                if abs(dist - max_r * 0.85) < 1.2 or dist < max_r * 0.30:
                    put_px(tex, rx + lx, ry + ly, TEAL_BRIGHT)
                    put_px(glow_img, rx + lx, ry + ly, TEAL_BRIGHT)
                else:
                    put_px(tex, rx + lx, ry + ly, SLATE_RAMP[2])
                    put_px(glow_img, rx + lx, ry + ly, (0, 0, 0, 0))


def build_mech_geo_and_textures() -> tuple[dict, Image.Image, Image.Image]:
    packer = UvPacker(512, 512)
    paint_ops: list[tuple] = []
    bones: list[dict] = []

    def make_bone(name: str, pivot: list[float], parent: str | None = None) -> tuple[dict, list[dict]]:
        cubes: list[dict] = []
        bone: dict = {"name": name, "pivot": pivot, "cubes": cubes}
        if parent is not None:
            bone["parent"] = parent
        bones.append(bone)
        return bone, cubes

    # Root & Sculpted Pelvis (y=56..72): chamfered core + angled codpiece + angled hip skirts
    _, _ = make_bone("root", [0, 0, 0])
    _, pelvis_cubes = make_bone("pelvis", [0, 62, 0], parent="root")
    add_cube(pelvis_cubes, paint_ops, packer, [-14, 58, -9], [28, 12, 18], "slate", seed=10)
    add_cube(pelvis_cubes, paint_ops, packer, [-6, 55, -13], [12, 15, 5], "gold", rotation=[-14, 0, 0], seed=11)
    add_cube(pelvis_cubes, paint_ops, packer, [-19, 57, -8], [6, 12, 16], "slate", rotation=[0, 0, 20], seed=12)
    add_cube(pelvis_cubes, paint_ops, packer, [13, 57, -8], [6, 12, 16], "slate", rotation=[0, 0, -20], seed=13)

    # Torso (y=70..120): V-tapered waist->chest, angled pecs, chamfered 3D cockpit, octagonal reactor, swept wings
    _, torso_cubes = make_bone("torso", [0, 70, 0], parent="pelvis")
    # Tapered abdomen + diagonal hydraulic waist pistons
    add_cube(torso_cubes, paint_ops, packer, [-13, 68, -10], [26, 14, 20], "gunmetal", seed=20)
    add_cube(torso_cubes, paint_ops, packer, [-17, 70, -7], [5, 14, 14], "gold", rotation=[0, 0, -12], seed=21)
    add_cube(torso_cubes, paint_ops, packer, [12, 70, -7], [5, 14, 14], "gold", rotation=[0, 0, 12], seed=22)
    # Upper sculpted chest core
    add_cube(torso_cubes, paint_ops, packer, [-20, 82, -12], [40, 34, 24], "slate", seed=23)
    # Angled beveled gold pec plates framing the cockpit
    add_cube(torso_cubes, paint_ops, packer, [-23, 88, -16], [13, 24, 6], "gold", rotation=[10, 18, 0], seed=24)
    add_cube(torso_cubes, paint_ops, packer, [10, 88, -16], [13, 24, 6], "gold", rotation=[10, -18, 0], seed=25)
    # Chamfered 3D cockpit brow & chin cowl
    add_cube(torso_cubes, paint_ops, packer, [-12, 110, -17], [24, 6, 7], "slate", rotation=[-18, 0, 0], seed=26)
    add_cube(torso_cubes, paint_ops, packer, [-10, 84, -16], [20, 4, 6], "gunmetal", rotation=[16, 0, 0], seed=27)
    # Recessed glowing panoramic cockpit visor
    add_cube(torso_cubes, paint_ops, packer, [-9, 90, -14], [18, 18, 3], "visor", glow=True, seed=28)
    # Octagonal/circular Arc-Reactor Core
    add_cube(torso_cubes, paint_ops, packer, [-6, 72, -14], [12, 11, 4], "reactor", glow=True, seed=29)
    # Angled collar guards
    add_cube(torso_cubes, paint_ops, packer, [-17, 114, -9], [9, 7, 18], "gold", rotation=[0, 0, -14], seed=30)
    add_cube(torso_cubes, paint_ops, packer, [8, 114, -9], [9, 7, 18], "gold", rotation=[0, 0, 14], seed=31)
    # Angled dorsal jump-thruster pods + glowing nozzles
    add_cube(torso_cubes, paint_ops, packer, [-19, 82, 12], [13, 28, 10], "gunmetal", rotation=[14, -6, 0], seed=32)
    add_cube(torso_cubes, paint_ops, packer, [6, 82, 12], [13, 28, 10], "gunmetal", rotation=[14, 6, 0], seed=33)
    add_cube(torso_cubes, paint_ops, packer, [-17, 77, 14], [9, 5, 7], "teal", glow=True, rotation=[14, -6, 0], seed=34)
    add_cube(torso_cubes, paint_ops, packer, [8, 77, 14], [9, 5, 7], "teal", glow=True, rotation=[14, 6, 0], seed=35)
    # 0-thickness swept aerodynamic thruster wings
    add_cutout_plane(torso_cubes, paint_ops, packer, [-46, 84, 16], [26, 34, 0], "thruster_wing",
                     rotation=[10, 22, -12], pivot=[-20, 96, 16], mirror_x=True)
    add_cutout_plane(torso_cubes, paint_ops, packer, [20, 84, 16], [26, 34, 0], "thruster_wing",
                     rotation=[10, -22, 12], pivot=[20, 96, 16], mirror_x=False)

    # Shoulder Pet Co-Pilot Perch (child of torso on right pauldron, y=122) — chamfered octagon pad
    _, perch_cubes = make_bone("pet_perch", [-30, 122, 0], parent="torso")
    add_cube(perch_cubes, paint_ops, packer, [-37, 121, -7], [14, 3, 14], "gold", seed=36)
    add_cube(perch_cubes, paint_ops, packer, [-35, 121, -9], [10, 3, 18], "gold", seed=37)
    add_cube(perch_cubes, paint_ops, packer, [-39, 121, -5], [18, 3, 10], "gold", seed=38)
    add_cube(perch_cubes, paint_ops, packer, [-36, 124, -6], [12, 1, 12], "perch_pad", glow=True, seed=39)

    # Sculpted Head (y=118..144): rounded dome crown, angled cheeks/chin, brow cowl, 0-thickness V-crest & ear fins
    _, head_cubes = make_bone("head", [0, 118, 0], parent="torso")
    add_cube(head_cubes, paint_ops, packer, [-9, 118, -9], [18, 17, 18], "slate", seed=40)
    add_cube(head_cubes, paint_ops, packer, [-7, 134, -7], [14, 4, 14], "gold", seed=41)
    # Angled brow cowl & cheek plates
    add_cube(head_cubes, paint_ops, packer, [-10, 131, -11], [20, 4, 6], "gold", rotation=[-14, 0, 0], seed=42)
    add_cube(head_cubes, paint_ops, packer, [-11, 120, -10], [4, 11, 10], "slate", rotation=[0, 18, 0], seed=43)
    add_cube(head_cubes, paint_ops, packer, [7, 120, -10], [4, 11, 10], "slate", rotation=[0, -18, 0], seed=44)
    add_cube(head_cubes, paint_ops, packer, [-6, 117, -11], [12, 4, 5], "gunmetal", rotation=[14, 0, 0], seed=45)
    # Recessed glowing optic slit
    add_cube(head_cubes, paint_ops, packer, [-7, 125, -10], [14, 5, 2], "teal", glow=True, seed=46)
    # 0-thickness curved gold V-crest crown & side ear fins reaching 144u (9.0 blocks)
    add_cutout_plane(head_cubes, paint_ops, packer, [-15, 132, -10], [30, 12, 0], "v_crest",
                     rotation=[-12, 0, 0], pivot=[0, 134, -10])
    add_cutout_plane(head_cubes, paint_ops, packer, [-11, 124, -4], [0, 14, 12], "ear_fin",
                     rotation=[0, 0, -16], pivot=[-10, 126, 2], mirror_x=True)
    add_cutout_plane(head_cubes, paint_ops, packer, [11, 124, -4], [0, 14, 12], "ear_fin",
                     rotation=[0, 0, 16], pivot=[10, 126, 2], mirror_x=False)

    # Left Arm & Forearm (sloped layered pauldron + fin, piston arm, armored gauntlet, articulated hand)
    _, l_arm = make_bone("left_arm", [24, 110, 0], parent="torso")
    add_cube(l_arm, paint_ops, packer, [20, 104, -10], [16, 14, 20], "gold", rotation=[0, 0, 16], seed=50)
    add_cube(l_arm, paint_ops, packer, [23, 116, -8], [11, 5, 16], "slate", rotation=[0, 0, 10], seed=51)
    add_cutout_plane(l_arm, paint_ops, packer, [24, 116, 0], [14, 12, 0], "shoulder_fin",
                     rotation=[0, 0, 14], pivot=[26, 116, 0], mirror_x=False)
    add_cube(l_arm, paint_ops, packer, [24, 85, -6], [11, 20, 12], "gunmetal", seed=52)
    _, l_forearm = make_bone("left_forearm", [30, 84, 0], parent="left_arm")
    add_cube(l_forearm, paint_ops, packer, [23, 58, -8], [14, 26, 16], "slate", seed=53)
    add_cube(l_forearm, paint_ops, packer, [35, 60, -6], [4, 22, 12], "gold", rotation=[0, 0, -8], seed=54)
    add_cube(l_forearm, paint_ops, packer, [36, 64, -2], [2, 14, 4], "teal", glow=True, seed=55)
    # Articulated hand (palm + thumb + fingers)
    add_cube(l_forearm, paint_ops, packer, [24, 49, -6], [11, 9, 12], "gunmetal", seed=56)
    add_cube(l_forearm, paint_ops, packer, [22, 46, -6], [4, 6, 4], "gold", rotation=[0, 0, 22], seed=57)
    add_cube(l_forearm, paint_ops, packer, [26, 43, -5], [8, 7, 10], "slate", rotation=[18, 0, 0], seed=58)

    # Right Arm & Forearm (mirrored sculpted assembly)
    _, r_arm = make_bone("right_arm", [-24, 110, 0], parent="torso")
    add_cube(r_arm, paint_ops, packer, [-36, 104, -10], [16, 14, 20], "gold", rotation=[0, 0, -16], seed=60)
    add_cube(r_arm, paint_ops, packer, [-34, 116, -8], [11, 5, 16], "slate", rotation=[0, 0, -10], seed=61)
    add_cutout_plane(r_arm, paint_ops, packer, [-38, 116, 0], [14, 12, 0], "shoulder_fin",
                     rotation=[0, 0, -14], pivot=[-26, 116, 0], mirror_x=True)
    add_cube(r_arm, paint_ops, packer, [-35, 85, -6], [11, 20, 12], "gunmetal", seed=62)
    _, r_forearm = make_bone("right_forearm", [-30, 84, 0], parent="right_arm")
    add_cube(r_forearm, paint_ops, packer, [-37, 58, -8], [14, 26, 16], "slate", seed=63)
    add_cube(r_forearm, paint_ops, packer, [-39, 60, -6], [4, 22, 12], "gold", rotation=[0, 0, 8], seed=64)
    add_cube(r_forearm, paint_ops, packer, [-38, 64, -2], [2, 14, 4], "teal", glow=True, seed=65)
    add_cube(r_forearm, paint_ops, packer, [-35, 49, -6], [11, 9, 12], "gunmetal", seed=66)
    add_cube(r_forearm, paint_ops, packer, [-26, 46, -6], [4, 6, 4], "gold", rotation=[0, 0, -22], seed=67)
    add_cube(r_forearm, paint_ops, packer, [-34, 43, -5], [8, 7, 10], "slate", rotation=[18, 0, 0], seed=68)

    # Left Leg, Shin & Splayed 3-Toe Foot (y = 0..60)
    _, l_leg = make_bone("left_leg", [14, 60, 0], parent="pelvis")
    add_cube(l_leg, paint_ops, packer, [7, 33, -8], [14, 27, 16], "slate", seed=70)
    add_cube(l_leg, paint_ops, packer, [19, 36, -6], [4, 20, 12], "gold", rotation=[0, 0, -8], seed=71)
    _, l_shin = make_bone("left_shin", [14, 32, 0], parent="left_leg")
    add_cube(l_shin, paint_ops, packer, [6, 7, -9], [16, 25, 18], "slate", rotation=[5, 0, 0], seed=72)
    add_cube(l_shin, paint_ops, packer, [8, 25, -12], [12, 11, 5], "gold", rotation=[-16, 0, 0], seed=73)
    add_cube(l_shin, paint_ops, packer, [10, 29, -13], [8, 3, 2], "teal", glow=True, rotation=[-16, 0, 0], seed=74)
    add_cube(l_shin, paint_ops, packer, [10, 11, 8], [8, 16, 5], "gunmetal", rotation=[-10, 0, 0], seed=75)
    _, l_foot = make_bone("left_foot", [14, 6, 0], parent="left_shin")
    add_cube(l_foot, paint_ops, packer, [7, 2, -9], [14, 6, 18], "gunmetal", seed=76)
    add_cube(l_foot, paint_ops, packer, [10, 0, -16], [8, 5, 10], "slate", seed=77)
    add_cube(l_foot, paint_ops, packer, [5, 0, -14], [5, 4, 9], "gold", rotation=[0, 16, 0], seed=78)
    add_cube(l_foot, paint_ops, packer, [18, 0, -14], [5, 4, 9], "gold", rotation=[0, -16, 0], seed=79)
    add_cube(l_foot, paint_ops, packer, [10, 0, 6], [8, 5, 7], "gunmetal", seed=80)

    # Right Leg, Shin & Splayed 3-Toe Foot (y = 0..60)
    _, r_leg = make_bone("right_leg", [-14, 60, 0], parent="pelvis")
    add_cube(r_leg, paint_ops, packer, [-21, 33, -8], [14, 27, 16], "slate", seed=81)
    add_cube(r_leg, paint_ops, packer, [-23, 36, -6], [4, 20, 12], "gold", rotation=[0, 0, 8], seed=82)
    _, r_shin = make_bone("right_shin", [-14, 32, 0], parent="right_leg")
    add_cube(r_shin, paint_ops, packer, [-22, 7, -9], [16, 25, 18], "slate", rotation=[5, 0, 0], seed=83)
    add_cube(r_shin, paint_ops, packer, [-20, 25, -12], [12, 11, 5], "gold", rotation=[-16, 0, 0], seed=84)
    add_cube(r_shin, paint_ops, packer, [-18, 29, -13], [8, 3, 2], "teal", glow=True, rotation=[-16, 0, 0], seed=85)
    add_cube(r_shin, paint_ops, packer, [-18, 11, 8], [8, 16, 5], "gunmetal", rotation=[-10, 0, 0], seed=86)
    _, r_foot = make_bone("right_foot", [-14, 6, 0], parent="right_shin")
    add_cube(r_foot, paint_ops, packer, [-21, 2, -9], [14, 6, 18], "gunmetal", seed=87)
    add_cube(r_foot, paint_ops, packer, [-18, 0, -16], [8, 5, 10], "slate", seed=88)
    add_cube(r_foot, paint_ops, packer, [-23, 0, -14], [5, 4, 9], "gold", rotation=[0, 16, 0], seed=89)
    add_cube(r_foot, paint_ops, packer, [-10, 0, -14], [5, 4, 9], "gold", rotation=[0, -16, 0], seed=90)
    add_cube(r_foot, paint_ops, packer, [-18, 0, 6], [8, 5, 7], "gunmetal", seed=91)

    geo = {
        "format_version": "1.12.0",
        "minecraft:geometry": [
            {
                "description": {
                    "identifier": "geometry.artilian_mech",
                    "texture_width": 512,
                    "texture_height": 512,
                    "visible_bounds_width": 8,
                    "visible_bounds_height": 10.5,
                    "visible_bounds_offset": [0, 4.5, 0],
                },
                "bones": bones,
            }
        ],
    }

    assert_uv_layout_clean(geo, (512, 512))

    tex = Image.new("RGBA", (512, 512), (0, 0, 0, 0))
    glow_img = Image.new("RGBA", (512, 512), (0, 0, 0, 0))

    for op in paint_ops:
        if op[0] == "cutout":
            _, u, v, w, h, d, shape, mirror_x, _ = op
            _paint_cutout_shape(tex, glow_img, u, v, w, h, d, shape, mirror_x)
            continue

        _, u, v, w, h, d, material, is_glow, seed = op
        if material == "slate":
            paint_forged_metal(tex, u, v, w, h, d, SLATE_RAMP, rivet_color=GOLD_RAMP[4], trim_color=GOLD_RAMP[3], seed=seed)
        elif material == "gunmetal":
            paint_forged_metal(tex, u, v, w, h, d, GUNMETAL_RAMP, rivet_color=SLATE_RAMP[-1], seed=seed)
        elif material == "gold":
            paint_forged_metal(tex, u, v, w, h, d, GOLD_RAMP, rivet_color=GOLD_RAMP[-1], trim_color=SLATE_RAMP[1], seed=seed)
        elif material in ("teal", "visor", "reactor", "perch_pad"):
            paint_faceted_crystal(tex, u, v, w, h, d, TEAL_RAMP, vein_color=TEAL_BRIGHT, seed=seed)
            if is_glow:
                paint_faceted_crystal(glow_img, u, v, w, h, d, TEAL_RAMP[2:], vein_color=TEAL_BRIGHT, seed=seed)
            _paint_curved_overlays(tex, glow_img, u, v, w, h, d, material)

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
    print("Generated sculpted v3-grade artilian_mech (144u = 9.0 blocks tall, 512x512).")


if __name__ == "__main__":
    main()
