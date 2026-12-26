"""Watcherglass: the Eye Realm's ore, material, sword and armor icons, armor model and textures, and the Unseen icon.

The look: violet-black glass that is always watching. Only irises glow, so in the dark all you see is eyes.
Art Brief: PLAN.md, One Road step 4.

    python tools/art/make_watcherglass_art.py
"""
from __future__ import annotations

import math
import sys
from pathlib import Path

from PIL import Image

sys.path.insert(0, str(Path(__file__).parent))
from make_bespoke_armors import ArmorBuilder, _hash, box_faces  # noqa: E402
from make_gear_icons_art import Icon, Material, blade, handle, shade, taper  # noqa: E402
from make_hero_weapons_art import render_icon  # noqa: E402

TEX = Path("src/main/resources/assets/artilian/textures")

GLASS = [(12, 8, 20), (22, 15, 36), (36, 25, 56), (54, 38, 82), (78, 56, 114), (106, 78, 148), (150, 118, 190)]
LID = [(74, 18, 92), (130, 34, 152), (184, 52, 206), (217, 70, 239), (244, 158, 255)]
SCLERA = [(120, 106, 156), (172, 160, 204), (222, 214, 240)]
IRIS = [(24, 92, 128), (56, 176, 212), (125, 249, 255)]
PUPIL = (8, 4, 16)
SHINE = (240, 255, 255)

PAL = {
    ".": (0, 0, 0, 0),
    "0": (*GLASS[0], 255), "1": (*GLASS[1], 255), "2": (*GLASS[2], 255), "3": (*GLASS[3], 255),
    "4": (*GLASS[4], 255), "5": (*GLASS[5], 255), "6": (*GLASS[6], 255),
    "a": (*LID[0], 255), "b": (*LID[1], 255), "m": (*LID[2], 255), "M": (*LID[3], 255), "L": (*LID[4], 255),
    "s": (*SCLERA[0], 255), "S": (*SCLERA[1], 255), "w": (*SCLERA[2], 255),
    "i": (*IRIS[0], 255), "c": (*IRIS[1], 255), "C": (*IRIS[2], 255),
    "p": (*PUPIL, 255), "W": (*SHINE, 255),
}

ICONS = {
    # A shard of glass with one eye in it.
    "watcherglass": [
        ".........00.....",
        "........060.....",
        ".......0650.....",
        "......06530.....",
        ".....065320.....",
        "....0655320.....",
        "...065bbbb200...",
        "..06bbMMMMbb20..",
        "..0bMwCppCwMb0..",
        "..04bbwCCwbb20..",
        "..0543bbbb3210..",
        "...05433322100..",
        "....054332210...",
        ".....0532210....",
        "......03210.....",
        ".......000......",
    ],
    # Lashes on top, and one big eye where a face should be.
    "watcherglass_helmet": [
        "....M..MM..M....",
        ".M..bM.MM.Mb..M.",
        ".bM.abMMMMba.Mb.",
        "..ba0a5665a0ab..",
        "...0455665540...",
        "..045500005540..",
        ".04500000000540.",
        ".04300bbbb00340.",
        ".043bMwwwwMb340.",
        ".042bwcppcwb240.",
        ".0430bwCCwb0340.",
        ".04300bbbb00340.",
        ".03400000000430.",
        "..034000000430..",
        "...0333333330...",
        "....00000000....",
    ],
    "watcherglass_chestplate": [
        "................",
        "..bbb......bbb..",
        ".bMwMb0..0bMwMb.",
        ".bwpCb4004bCpwb.",
        ".0bbb454454bbb0.",
        ".00304445544030.",
        "..020344443020..",
        "..0034bMMb4300..",
        "...03bwCCwb30...",
        "...03MwppwM30...",
        "...024bwwb420...",
        "...0243bb3420...",
        "...0234443320...",
        "...0123333210...",
        "....01222210....",
        ".....000000.....",
    ],
    "watcherglass_leggings": [
        "................",
        "...0000000000...",
        "..0abMMMMMMba0..",
        "..045544445540..",
        "..034443344430..",
        "..034430034430..",
        "..0bbb0..0bbb0..",
        ".0bMwwb..bwwMb0.",
        ".0bCpCb..bCpCb0.",
        "..0bbb0..0bbb0..",
        "..03430..03430..",
        "..02430..03420..",
        "..02330..03320..",
        "..0120....0210..",
        "..000......000..",
        "................",
    ],
    "watcherglass_boots": [
        "................",
        "................",
        "...0000..0000...",
        "...0450..0540...",
        "...0440..0440...",
        "...0340..0430...",
        "...0340..0430...",
        "..0bbb0..0bbb0..",
        ".0bMwwb..bwwMb0.",
        ".bwCpCb..bCpCwb.",
        "0bbbbb30.03bbbb0",
        "03443330.0333443",
        "00123320.0233210",
        ".000000...000000",
        "................",
        "................",
    ],
}

# The Unseen effect: a shut eye with its lashes down.
UNSEEN = [
    "..................",
    "..................",
    "..................",
    "..................",
    "..................",
    ".00............00.",
    ".0M0..........0M0.",
    ".0LM00......00ML0.",
    "..0LMM000000MML0..",
    "...00LMMMMMML00...",
    "..0C000LLLL000C0..",
    "..00.0C0000C0.00..",
    ".....00.0C0.00....",
    "........0C0.......",
    ".........0........",
    "..................",
    "..................",
    "..................",
]


GLASS_EDGE = Material("0c0814 241938 4e3872 9676be d8c8f5", "0c0814 241938 4e3872", "b834ce", "d946ef", "")
EYE = {"M": "d946ef", "b": "822298", "w": "ded6f0", "C": "7df9ff", "c": "38b0d4", "p": "080410"}


def sword() -> Icon:
    """A splinter of glass: narrow at the guard, a step wider, then one long point."""
    icon, m = Icon(), GLASS_EDGE
    wide = lambda u: 1.4 if u < 14 else 2.4 if u < 18 else taper(2.4, 19)(u)  # noqa: E731
    blade(icon, 10, wide, wide, shade(m, lambda u, v: "822298" if v == 0 and u % 4 == 2 and u < 26 else None), m.line)
    handle(icon, m, 6)
    # A straight guard of lashes, with a small eye set into the middle.
    for v in range(2, 7):
        for side in (1, -1):
            color = "f49eff" if v == 6 else "d946ef" if side > 0 else "822298"
            for u in (9, 10):
                if v < 6 or u == 10:
                    icon.uv(u, side * v, color, None if v == 6 else "4a125c")
    icon.grid(["MMM", "CpC", "bbb"], 3, 9, EYE, m.line)
    return icon


def write_icons() -> None:
    sword().save(TEX / "item" / "watcherglass_sword.png")  # the tools come from make_tool_icons_art.py
    for name, rows in ICONS.items():
        render_icon(rows, PAL).save(TEX / "item" / f"{name}.png")
    img = Image.new("RGBA", (18, 18))
    for y, row in enumerate(UNSEEN):
        assert len(row) == 18, (y, len(row))
        for x, key in enumerate(row):
            img.putpixel((x, y), PAL[key])
    (TEX / "mob_effect").mkdir(parents=True, exist_ok=True)
    img.save(TEX / "mob_effect" / "unseen.png")


# --------------------------------------------------------------------------- ore

# (left, top, rows): a big one, a small one and a sideways glance, placed over the carved eyes Gaze Stone already has.
ORE_EYES = [
    (0, 2, ["..bbMMMbb..", ".bMSwwwSMb.", "bMwwcCcwwMb", "bSwwCpCwwSb", ".bSwcCcwSb.", "..bbSSSbb..", "....aaa...."]),
    (8, 10, [".bMMMb.", "bwcCpwb", ".bSCSb.", "..aaa.."]),
    (11, 6, ["bMMb", "pCwb", "abba"]),
]


def write_ore() -> None:
    """Shut, it is Gaze Stone with three faint creases. Open, three eyes."""
    stone = Image.open(TEX / "block" / "gaze_stone.png").convert("RGBA")
    shut, opened = stone.copy(), stone.copy()
    for left, top, rows in ORE_EYES:
        for dy, row in enumerate(rows):
            for dx, key in enumerate(row):
                if key != ".":
                    opened.putpixel(((left + dx) % 16, (top + dy) % 16), PAL[key])
        # The crease sags in the middle, where the lids meet.
        width = len(rows[0])
        for dx in range(1, width - 1):
            spot = ((left + dx) % 16, (top + len(rows) // 2 + (width // 4 <= dx < width - width // 4)) % 16)
            r, g, b, _ = shut.getpixel(spot)
            shut.putpixel(spot, (int(r * 0.55), int(g * 0.5), int(b * 0.62), 255))
    shut.save(TEX / "block" / "watcherglass_ore_shut.png")
    opened.save(TEX / "block" / "watcherglass_ore.png")


# --------------------------------------------------------------------------- armor


class Painter:
    """Draws glass and eyes straight onto the armor sheet."""

    def __init__(self, builder: ArmorBuilder):
        self.px = builder.img.load()
        self.glow = builder.glow.load()

    def glass(self, rect, light=0, keep=lambda x, y, w, h: True, trim=False):
        """Facets of dark glass lit from above. ``keep`` cuts the shape out, and ``trim`` runs a lid color along the cut."""
        rx, ry, w, h = rect
        for y in range(h):
            for x in range(w):
                if not keep(x, y, w, h):
                    self.px[rx + x, ry + y] = (0, 0, 0, 0)
                    continue
                # Big flat planes with hard diagonal breaks between them, and a lit line along each break.
                plane = (x + y) // 7 + (2 * x - y + 40) // 9
                broke = (x + y - 1) // 7 + (2 * x - y + 39) // 9 != plane and y > 0
                tone = (4, 2, 3, 1)[plane % 4] + light - int(1.6 * y / max(1, h - 1)) + (2 if broke and plane % 2 else 0)
                if _hash(rx + x, ry + y) < 14:
                    tone -= 1
                color = GLASS[max(0, min(6, tone))]
                if trim:
                    cut = [d for d in (1, 2) for ax, ay in ((d, 0), (-d, 0), (0, d), (0, -d))
                           if 0 <= x + ax < w and 0 <= y + ay < h and not keep(x + ax, y + ay, w, h)]
                    if 1 in cut:
                        color = LID[3 if y < h * 0.6 else 2]
                    elif 2 in cut:
                        color = LID[1 if (x + y) % 3 else 0]
                self.px[rx + x, ry + y] = (*color, 255)

    def eye(self, rect, cx, cy, rx, ry, look=(0.0, 0.0), shut=False):
        """An almond eye centered at (cx, cy) in the face, ``rx`` by ``ry`` pixels, looking along ``look``."""
        ox, oy, w, h = rect
        for y in range(h):
            for x in range(w):
                u, v = (x + 0.5 - cx) / rx, (y + 0.5 - cy) / ry
                if abs(u) >= 1.12:
                    continue
                edge = max(0.0, 1 - u * u)
                d = abs(v) / max(0.08, edge)
                here = (ox + x, oy + y)
                if shut:
                    if 0 <= v - edge * 0.5 < 1.6 / ry and abs(u) < 1:
                        self.px[here] = (*LID[2 if abs(u) < 0.6 else 1], 255)
                    continue
                lid = 1.0 + 1.7 / ry
                if d > lid or (abs(u) >= 1 and abs(v) > 0.9 / ry):
                    continue
                if d > 1 or abs(u) >= 1:
                    self.px[here] = (*(LID[4] if v < 0 and abs(u) < 0.35 else LID[3] if v < 0 else LID[1]), 255)
                    continue
                r = math.hypot((x + 0.5 - cx - look[0] * rx) / ry, (y + 0.5 - cy - look[1] * ry) / ry)
                if r < max(0.3, 0.75 / ry):
                    color, lit = PUPIL, False
                elif r < max(0.52, 1.6 / ry):
                    color, lit = IRIS[2], True
                elif r < 0.8:
                    color, lit = IRIS[1], True
                elif r < 0.95:
                    color, lit = IRIS[0], True
                else:
                    color, lit = SCLERA[0 if v < -0.35 or abs(u) > 0.75 else 2 if v > 0 else 1], False
                if ry >= 3 and abs(x + 0.5 - cx - look[0] * rx + ry * 0.35) < 0.6 and abs(y + 0.5 - cy + ry * 0.35) < 0.6:
                    color, lit = SHINE, True
                self.px[here] = (*color, 255)
                self.glow[here] = (*color, 255) if lit else (0, 0, 0, 0)

    def fill(self, rect, color):
        rx, ry, w, h = rect
        for y in range(h):
            for x in range(w):
                shift = 14 - 28 * y // max(1, h - 1) - (_hash(rx + x, ry + y) < 60) * 8
                self.px[rx + x, ry + y] = (*(max(0, min(255, c + shift)) for c in color), 255)


def write_flat_layers() -> None:
    """The two plain armor sheets the game wants for every armor material. The 3D model covers them."""
    folder = TEX / "models" / "armor"
    for layer in (1, 2):
        img = Image.open(folder / f"dragonscale_layer_{layer}.png").convert("RGBA")
        px = img.load()
        for y in range(img.height):
            for x in range(img.width):
                r, g, b, a = px[x, y]
                if a:
                    px[x, y] = (*GLASS[min(6, (r + g + b) * 7 // 600)], a)
        img.save(folder / f"watcherglass_layer_{layer}.png")


def plane_z(uv, w, h):
    """Front and back rectangles of a flat panel facing north."""
    return (uv[0] * 2, uv[1] * 2, w * 2, h * 2), ((uv[0] + w) * 2, uv[1] * 2, w * 2, h * 2)


def build_armor() -> None:
    b = ArmorBuilder("watcherglass")
    p = Painter(b)
    dark = [(*c, 255) for c in GLASS[:4]]

    # Head: nothing inside the hood but one eye.
    uv = b.add_cube("armorHead", [-4, 24, -4], [8, 8, 8], inflate=0.45)
    b.paint_inner_shell(uv, 8, 8, 8, dark, pattern="ribbed")
    face = box_faces(*uv, 8, 8, 8)["north"]
    rx, ry, w, h = face
    for y in range(h):
        for x in range(w):
            fade = math.hypot(x - 7.5, (y - 8.5) * 1.3)
            p.px[rx + x, ry + y] = (*GLASS[0 if fade < 8 else 1 if (x + y) % 2 else 2], 255)
    p.eye(face, 8, 8.5, 6.6, 4.6)

    uv = b.add_cube("armorHead", [-4, 24, -4], [8, 8, 8], inflate=1.0)
    hood = box_faces(*uv, 8, 8, 8)
    p.glass(hood["up"], 1)
    p.glass(hood["south"], 0)
    p.glass(hood["north"], 1, keep=lambda x, y, w, h: ((x - 7.5) / 6.4) ** 2 + ((y - 9.0) / 6.8) ** 2 > 1 and y < 15, trim=True)
    side = lambda x, y, w, h: y < 14 + (x % 5 < 3)  # noqa: E731
    p.glass(hood["east"], 0, keep=side)
    p.glass(hood["west"], 0, keep=side)
    for name in ("east", "west"):
        p.eye(hood[name], 8, 8, 3.6, 2.2)
    p.eye(hood["south"], 8, 7, 5.4, 3.6)

    # A crown of lashes, three rows deep, each leaning further back than the one before.
    lash = b.alloc_uv(12, 7, 0)
    for rect in plane_z(lash, 12, 7):
        rx, ry, w, h = rect
        for i in range(5):
            base = 4 + i * (w - 9) / 4
            length = h * (1.0 - 0.1 * abs(i - 2) ** 1.5)
            for step in range(int(length * 3)):
                t = step / (length * 3)
                cx = base + (i - 2) * (0.7 * t + 0.9 * t * t) * 2
                half = 1.4 * (1 - t)
                y = h - 1 - int(t * length)
                for x in range(max(0, round(cx - half)), min(w, round(cx + half) + 1)):
                    tone = 0 if t < 0.12 else 1 if t < 0.35 else 2 if t < 0.6 else 3 if t < 0.85 else 4
                    p.px[rx + x, ry + max(0, y)] = (*LID[tone], 255)
    for z, pitch in ((-4.6, 14), (-1.8, -8), (1.0, -30)):
        b.add_cube("armorHead", [-6, 32.8, z], [12, 7, 0], pivot=[0, 32.8, z], rotation=[pitch, 0, 0], uv=lash)
    # Seen from the side the rows are only lines, so a ridge of lashes runs front to back as well.
    ridge = b.alloc_uv(0, 7, 10)
    for left in (0, 10):
        rx, ry = (ridge[0] + left) * 2, (ridge[1] + 10) * 2
        for i in range(4):
            for step in range(42):
                t = step / 42
                at = 3 + i * 4.4 + t * 3 * (i - 0.6)
                at = at if left == 0 else 19 - at
                for x in range(max(0, round(at - 1.4 * (1 - t))), min(20, round(at + 1.4 * (1 - t)) + 1)):
                    p.px[rx + x, ry + 13 - int(t * 13)] = (*LID[min(4, int(t * 5))], 255)
    b.add_cube("armorHead", [0, 32.8, -5], [0, 7, 10], uv=ridge)

    # Body: a breastplate around the largest eye, and one in the middle of the back.
    uv = b.add_cube("armorBody", [-4, 12, -2], [8, 12, 4], inflate=0.45)
    b.paint_inner_shell(uv, 8, 12, 4, dark, pattern="ribbed")
    uv = b.add_cube("armorBody", [-4, 12, -2], [8, 12, 4], inflate=0.9)
    body = box_faces(*uv, 8, 12, 4)
    chest = lambda x, y, w, h: y < 15 or abs(x - 7.5) < (h - y) * 0.75  # noqa: E731
    p.glass(body["north"], 1, keep=chest)
    p.glass(body["south"], 0)
    p.glass(body["up"], 1)
    p.glass(body["east"], 0, keep=lambda x, y, w, h: y < 15 or (x // 2) % 2 == 0)
    p.glass(body["west"], 0, keep=lambda x, y, w, h: y < 15 or (x // 2) % 2 == 0)
    p.eye(body["north"], 8, 7, 6.4, 3.4, shut=False)
    p.eye(body["north"], 4, 14, 2.6, 1.6, look=(0.2, 0))
    p.eye(body["north"], 12, 14, 2.6, 1.6, look=(-0.2, 0))
    uv = b.add_cube("armorBody", [-3, 16, 2.6], [6, 6, 2])
    boss = box_faces(*uv, 6, 6, 2)
    for name, rect in boss.items():
        p.glass(rect, 1 if name == "up" else 0)
    p.eye(boss["south"], 6, 6, 5.2, 4.2)

    # A cloak hanging from under that eye: wider than the body, nearly black, and torn into five strips.
    x0 = -6
    for wide, long, eye_at in ((3, 15, None), (2, 18, None), (3, 13, 17), (2, 17, None), (2, 14, None)):
        strip = b.add_cube("armorBody", [x0, 18.5 - long, 3.2], [wide, long, 1], pivot=[0, 18.5, 3.2], rotation=[12, 0, 0])
        for name, rect in box_faces(*strip, wide, long, 1).items():
            rx, ry, w, h = rect
            for y in range(h):
                for x in range(w):
                    fold = (x + (_hash(rx, ry + y // 5) < 90)) % 4 < 2
                    color = GLASS[1] if fold else (13, 9, 22)
                    if name not in ("up", "down"):
                        frayed = h - 1 - y - _hash(rx + x, ry) % 3
                        color = LID[2] if frayed <= 0 else LID[0] if frayed <= 2 else color
                    p.px[rx + x, ry + y] = (*color, 255)
            if name == "south" and wide == 3:
                p.eye(rect, 3, eye_at or 14, 2.7, 1.7, shut=eye_at is None)
        x0 += wide

    # Shoulders: two real eyeballs, each under a pair of heavy lids.
    uv = b.add_cube("armorRightArm", [-8, 12, -2], [4, 12, 4], inflate=0.38)
    b.paint_inner_shell(uv, 4, 12, 4, dark, pattern="ribbed")
    b.add_cube("armorLeftArm", [4, 12, -2], [4, 12, 4], inflate=0.38, mirror=True, uv=uv)
    ball = b.add_cube("armorRightArm", [-9.9, 20.6, -2.5], [5, 5, 5], pivot=[-7.4, 23, 0], rotation=[0, 0, 14])
    for name, rect in box_faces(*ball, 5, 5, 5).items():
        p.fill(rect, SCLERA[0 if name == "down" else 1])
        if name in ("north", "west", "south"):
            p.eye(rect, 5, 5.2, 5.2, 4.2)
    b.add_cube("armorLeftArm", [4.9, 20.6, -2.5], [5, 5, 5], pivot=[7.4, 23, 0], rotation=[0, 0, -14], mirror=True, uv=ball)
    lids = b.add_cube("armorRightArm", [-9.9, 20.6, -2.5], [5, 5, 5], pivot=[-7.4, 23, 0], rotation=[0, 0, 14], inflate=0.5)
    gap = lambda x, y, w, h: ((x - 4.5) / 5.4) ** 2 + ((y - 5.0) / 2.9) ** 2 > 1  # noqa: E731
    for name, rect in box_faces(*lids, 5, 5, 5).items():
        if name in ("north", "west", "south"):
            p.glass(rect, 1, keep=gap, trim=True)
        else:
            p.glass(rect, 1)
    b.add_cube("armorLeftArm", [4.9, 20.6, -2.5], [5, 5, 5], pivot=[7.4, 23, 0], rotation=[0, 0, -14], inflate=0.5, mirror=True, uv=lids)

    # Bracers with an eye on the outside of each wrist.
    uv = b.add_cube("armorRightArm", [-8, 12, -2], [4, 6, 4], inflate=0.75)
    for name, rect in box_faces(*uv, 4, 6, 4).items():
        p.glass(rect, 1 if name == "up" else 0, keep=lambda x, y, w, h: y > abs(x - 3.5) * 0.7 - 0.5, trim=name != "up" and name != "down")
    p.eye(box_faces(*uv, 4, 6, 4)["west"], 4, 6.4, 3.2, 2.2)
    b.add_cube("armorLeftArm", [4, 12, -2], [4, 6, 4], inflate=0.75, mirror=True, uv=uv)

    # Legs: long plates with an eye at each knee.
    uv = b.add_cube("armorRightLeg", [-4, 0, -2], [4, 12, 4], inflate=0.30)
    b.paint_inner_shell(uv, 4, 12, 4, dark, pattern="ribbed")
    b.add_cube("armorLeftLeg", [0, 0, -2], [4, 12, 4], inflate=0.30, mirror=True, uv=uv)
    uv = b.add_cube("armorRightLeg", [-4, 4, -2], [4, 8, 4], inflate=0.62)
    legs = box_faces(*uv, 4, 8, 4)
    for name, rect in legs.items():
        p.glass(rect, 0, keep=(lambda x, y, w, h: y < 12 or abs(x - 3.5) < (h - y)) if name in ("north", "south", "east", "west") else (lambda x, y, w, h: True),
                trim=name in ("north", "west"))
    p.eye(legs["north"], 4, 9, 3.2, 2.4)
    b.add_cube("armorLeftLeg", [0, 4, -2], [4, 8, 4], inflate=0.62, mirror=True, uv=uv)

    # Boots: toe caps that are eyelids.
    uv = b.add_cube("armorRightBoot", [-4, 0, -2], [4, 6, 4], inflate=0.8)
    boot = box_faces(*uv, 4, 6, 4)
    for name, rect in boot.items():
        p.glass(rect, 1 if name == "north" else 0, keep=(lambda x, y, w, h: y > 1 + (x % 3 == 0)) if name not in ("up", "down") else (lambda x, y, w, h: name == "down"))
    p.eye(boot["west"], 4, 6, 2.6, 1.7)
    b.add_cube("armorLeftBoot", [0, 0, -2], [4, 6, 4], inflate=0.8, mirror=True, uv=uv)
    uv = b.add_cube("armorRightBoot", [-4, 0, -4.4], [4, 3, 2], inflate=0.35)
    toe = box_faces(*uv, 4, 3, 2)
    for name, rect in toe.items():
        p.glass(rect, 1)
    p.eye(toe["north"], 4, 3.2, 3.4, 2.0)
    b.add_cube("armorLeftBoot", [0, 0, -4.4], [4, 3, 2], inflate=0.35, mirror=True, uv=uv)
    b.save()


def main() -> None:
    write_icons()
    write_ore()
    write_flat_layers()
    build_armor()
    print("Generated Watcherglass textures and armor.")


if __name__ == "__main__":
    main()
