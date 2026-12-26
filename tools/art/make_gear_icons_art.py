"""16x16 icons for the swords and staves, built from straight edges and real points.

The owner on the icons this replaces: "weird curves and parts that don't look sharp". Blades are cut out along the
diagonal the handle runs on, and taper to one pixel. Each material has its own outline, so you can tell Dragonscale from
Sunsteel in black and white. Tools come from make_tool_icons_art.py, Heart Bloom and the wands from make_hero_weapons_art.py.

    python tools/art/make_gear_icons_art.py

Pixels on the diagonal use two numbers: ``u`` runs from the handle's end (0) to the top right corner (30), and ``v`` is
how far a pixel sits to the upper left (+) or lower right (-) of that line.
"""
from __future__ import annotations

from collections.abc import Callable
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/artilian/textures/item")

RGB = tuple[int, int, int]


def rgb(code: str) -> RGB:
    return int(code[0:2], 16), int(code[2:4], 16), int(code[4:6], 16)


class Icon:
    """Pixels plus the outline each of them asks for. A ``bare`` pixel asks for none, which is what keeps a tip sharp."""

    def __init__(self) -> None:
        self.px: dict[tuple[int, int], RGB] = {}
        self.line: dict[tuple[int, int], RGB | None] = {}

    def put(self, x: int, y: int, color: str, line: str | None) -> None:
        if 0 <= x < 16 and 0 <= y < 16:
            self.px[x, y] = rgb(color)
            self.line[x, y] = rgb(line) if line else None

    def uv(self, u: int, v: int, color: str, line: str | None) -> None:
        if (u + v) % 2 == 0:
            self.put((u - v) // 2, 15 - (u + v) // 2, color, line)

    def grid(self, rows: list[str], left: int, top: int, colors: dict[str, str], line: str | None) -> None:
        """Stamp letters. ``*`` erases. A color starting with ``!`` gets no outline."""
        for y, row in enumerate(rows):
            for x, key in enumerate(row):
                if key == "*":
                    self.px.pop((left + x, top + y), None)
                elif key not in ". ":
                    color = colors[key]
                    self.put(left + x, top + y, color.lstrip("!"), None if color.startswith("!") else line)

    def save(self, path: Path) -> None:
        img = Image.new("RGBA", (16, 16))
        for (x, y), line in self.line.items():
            if line and (x, y) in self.px:
                for spot in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                    if spot not in self.px and 0 <= spot[0] < 16 and 0 <= spot[1] < 16:
                        img.putpixel(spot, (*line, 255))
        for (x, y), color in self.px.items():
            img.putpixel((x, y), (*color, 255))
        img.save(path)


class Material:
    """``ramp`` goes outline, dark, middle, light, edge."""

    def __init__(self, ramp: str, handle: str, pommel: str, collar: str, accent: str):
        self.line, self.dark, self.mid, self.light, self.edge = ramp.split()
        self.handle = handle.split()  # outline, dark, light
        self.pommel, self.collar, self.accent = pommel, collar, accent


SUN = Material("3e1202 b05a0a e08a12 f8b61a ffec80", "26080e 721622 a21e2c", "f8b61a", "ff6c00", "4c2e66")
STAR = Material("0a1c38 223a78 2f86b4 76ecfc e2feff", "1e1210 482816 804c2c", "76ecfc", "38d9c0", "beffff")
PRISM = Material("1c1030 4c2484 9a58e4 c490ff f0e0ff", "120c1e 221a36 4c3e70", "f8c43e", "f8c43e", "e888ff")
SCALE = Material("081a12 145030 238048 54da86 c4ffd4", "0c1216 242c34 46525c", "e6e2d0", "ff7e0c", "e6e2d0")
TWIN = Material("0e0a20 3a62a8 58c8e8 bafcff ffffff", "0e0a20 2e205c 5a48a0", "fcd44a", "fcd44a", "d946ef")
GOLD = ("7a4408", "dc9c1c", "fcd44a", "fff4ac")


def handle(icon: Icon, m: Material, end: int, start: int = 2) -> None:
    outline, dark, light = m.handle
    for u in range(start, end + 1, 2):
        icon.uv(u, 0, light if (u // 2) % 2 else dark, outline)
    icon.uv(start, 0, m.pommel, outline)


def taper(full: float, from_u: float, tip: int = 30) -> Callable[[int], float]:
    """Half width ``full`` up to ``from_u``, then a straight line to nothing at ``tip``."""
    return lambda u: full if u <= from_u else full * (tip - u) / (tip - from_u)


def blade(icon: Icon, start: int, upper: Callable[[int], float], lower: Callable[[int], float],
          color: Callable[[int, int, bool, bool], str], line: str, tip: int = 30) -> None:
    """Everything between ``lower`` and ``upper``. ``color`` is told whether a pixel is on the upper or lower edge."""
    for u in range(start, tip + 1):
        up, low = upper(u), lower(u)
        for v in range(-9, 10):
            if (u + v) % 2 == 0 and -low <= v <= up:
                icon.uv(u, v, color(u, v, v + 2 > up, v - 2 < -low), line if u < tip - 2 else None)


def shade(m: Material, core: Callable[[int, int], str | None] = lambda u, v: None) -> Callable[[int, int, bool, bool], str]:
    """Light from the upper left: a bright cutting edge, a clean middle and a dark far side."""
    def pick(u: int, v: int, on_upper: bool, on_lower: bool) -> str:
        if u >= 28:
            return m.edge
        if on_upper and v >= 0:
            return m.edge
        special = core(u, v)
        if special:
            return special
        if on_lower:
            return m.dark
        return m.light if v > 0 else m.mid
    return pick


# --------------------------------------------------------------------------- swords


def bar(icon: Icon, u: int, up: int, low: int, colors: tuple[str, str, str], line: str, tips: bool = True) -> None:
    """A straight guard across the blade, two pixels thick, ending in points."""
    for v in range(-low, up + 1):
        for spot in (u, u + 1):
            if (spot + v) % 2 == 0:
                end = v in (up, -low)
                icon.uv(spot, v, colors[2] if v > 0 else colors[1] if v > -low + 1 else colors[0], None if end and tips else line)


def sunsteel_sword() -> Icon:
    icon, m = Icon(), SUN
    steel = Material("1a0c28 301a44 4c2e66 7a4e98 ffd860", "0 0 0", "", "", "")
    blade(icon, 10, taper(2.6, 21), taper(2.6, 21),
          shade(steel, lambda u, v: ("ffec80" if u < 20 else "f8b61a") if v in (0, -1) and u < 26 else None), steel.line)
    handle(icon, m, 8)
    bar(icon, 9, 5, 5, ("b05a0a", "e08a12", "f8b61a"), m.line, tips=False)
    icon.uv(9, 1, "ffffff", m.line)
    icon.uv(10, 0, "ffec80", m.line)
    icon.uv(9, -1, "ff6c00", m.line)
    return icon


def starlight_sword() -> Icon:
    """The old blade, which was the sharp one. Only the lower half of its guard is new, to match the upper half."""
    icon = Icon()
    c = {"0": "0a0e22", "2": "223060", "d": "14668e", "c": "30b4d6", "C": "76ecfc", "h": "e2feff", "E": "beffff",
         "L": "804c2c", "l": "482816"}
    icon.grid([
        "..............00",
        "............0Ch0",
        "...........0ChC0",
        "..........0Cc20.",
        ".........0Cc20..",
        "........0CE20...",
        ".......0Cc20....",
        "......0Cc20.....",
        "...0d0Cc20......",
        "..0cCEc20.......",
        "...00c2200......",
        "....0LCd0.......",
        "...0lLc0........",
        "..0lL00.........",
        ".0CE0...........",
        ".000............",
    ], 0, 0, c, None)
    return icon


def prismatic_sword() -> Icon:
    icon, m = Icon(), PRISM
    # One cutting edge, cut off at a slant: long on the upper side, short on the back. Pink fades to violet, then blue.
    def crystal(u: int, v: int) -> str:
        dark, light = ("c040a4", "ff94dc") if u < 16 else ("7c40c4", "c490ff") if u < 22 else ("3c64d0", "84b4ff")
        return light if v >= 0 else dark
    blade(icon, 10, taper(2.4, 25), taper(2.4, 19), shade(m, crystal), m.line)
    handle(icon, m, 8)
    bar(icon, 9, 5, 5, ("b87414", "f8c43e", "ffe48a"), "361604", tips=False)
    icon.uv(9, 1, "e888ff", "361604")
    return icon


def dragonscale_sword() -> Icon:
    icon, m = Icon(), SCALE
    def core(u: int, v: int) -> str | None:
        return (m.light if u % 4 == 0 else m.dark) if v in (0, -1) and u < 27 else None
    saw = lambda u: taper(3, 22)(u) + (1.2 if 12 <= u <= 24 and u % 4 in (2, 3) else 0)  # noqa: E731
    blade(icon, 10, taper(2, 20), saw, shade(m, core), m.line)
    handle(icon, m, 8)
    bar(icon, 9, 3, 3, ("8a867a", "ff7e0c", "e6e2d0"), m.line, tips=False)
    # Two fangs, swept toward the tip.
    for v, u, color in ((4, 10, "c8c4b4"), (5, 11, "e6e2d0"), (5, 13, "ffffff")):
        icon.uv(u, v, color, m.line if u < 13 else None)
        icon.uv(u, -v, "a8a494" if u < 13 else "e6e2d0", m.line if u < 13 else None)
    return icon


def twin_star_blade() -> Icon:
    icon, m = Icon(), TWIN
    def color(u: int, v: int, on_upper: bool, on_lower: bool) -> str:
        if u >= 28 or v == 0:
            return "ffffff"
        if v > 0:
            return "fff4ac" if on_upper else "fcd44a"
        return "58c8e8" if on_lower else "bafcff"
    wide = lambda u: 2 if u < 17 else taper(3, 20)(u)  # noqa: E731
    blade(icon, 10, wide, wide, color, m.line)
    handle(icon, m, 8)
    for v, u in ((2, 10), (3, 9), (4, 10), (5, 11), (6, 12)):
        icon.uv(u, v, GOLD[3] if v > 4 else GOLD[2], m.line if v < 6 else None)
        icon.uv(u, -v, "bafcff" if v > 4 else "58c8e8", m.line if v < 6 else None)
    icon.uv(9, 1, "ffffff", m.line)
    icon.uv(9, -1, "ffffff", m.line)
    icon.uv(8, 0, "d946ef", m.line)
    return icon


# --------------------------------------------------------------------------- staves

SHAFT = Material("20182e 0 0 0 0", "20182e 3a2e52 5c4a7a", "ff9f38", "ff9f38", "")


def staff(end: int, collar: bool = True) -> Icon:
    icon = Icon()
    handle(icon, SHAFT, end)
    if collar:
        icon.uv(end, 0, "ff9f38", "20182e")
    return icon


def prism_nova_staff() -> Icon:
    icon = staff(16)
    c = {"w": "ffffff", "v": "9c5cff", "V": "d0b0ff", "b": "47b8ff", "B": "a8e8ff", "t": "!ffffff", "p": "!d0b0ff", "c": "!7df9ff"}
    icon.grid([
        "....p....",
        "p...V....",
        ".V.vVb.B.",
        "..vVwBb..",
        "tVVwwwBBt",
        "..vVwBb..",
        "...vbb.B.",
        "....b...c",
        "....t....",
    ], 7, 0, c, "2a1c58")
    return icon


def starlight_vortex_staff() -> Icon:
    icon = staff(12)
    c = {"w": "ffffff", "v": "9c5cff", "V": "d0b0ff", "b": "2f86d8", "B": "47b8ff", "c": "!7df9ff", "C": "a8f4ff"}
    icon.grid([
        "...BBCCC...",
        "..B.....C..",
        ".b.......C.",
        ".b..vVV..Cc",
        "b..v...V...",
        "b..v.w.V...",
        "b..v.VVV...",
        ".b.........",
        ".bb......B.",
        "..bbb..BB..",
        "....bbB....",
    ], 5, 0, c, "14103a")
    return icon


def twin_star_staff() -> Icon:
    icon = staff(16)
    gold = {"g": "ff9f38", "G": "ffd04a", "t": "!ffe88a", "w": "ffffff"}
    ice = {"g": "9c5cff", "G": "7df9ff", "t": "!d8fcff", "w": "ffffff"}
    star = [
        "...t...",
        "...G...",
        "..GGG..",
        "tGGwGGt",
        "..GGg..",
        "...g...",
        "...t...",
    ]
    icon.grid(star, 3, 1, gold, "5a2408")
    icon.grid(star, 9, 5, ice, "20104a")
    return icon


def starfall_lantern_staff() -> Icon:
    icon = Icon()
    handle(icon, SHAFT, 10)
    for y in range(9, 1, -1):
        icon.put(6, y, "5c4a7a" if y % 2 else "3a2e52", "20182e")
    for x in range(6, 13):
        icon.put(x, 1, "ff9f38" if x < 12 else "ffd04a", "20182e")
    icon.put(12, 2, "ff9f38", None)
    icon.put(12, 3, "ffd04a", None)
    c = {"k": "20182e", "o": "ff9f38", "y": "ffd04a", "w": "ffffff", "l": "fff0a8"}
    icon.grid(["..o..", "koook", "klylk", "kywyk", "klylk", "koook"], 10, 4, c, None)
    icon.put(12, 11, "ffd04a", None)
    return icon


def frost_blossom_staff() -> Icon:
    icon = staff(12)
    c = {"t": "!ffffff", "w": "f0ffff", "c": "a8ecff", "b": "3c96d0", "d": "1e6cb0"}
    icon.grid([
        ".....t.....",
        "....cwc....",
        "tc..cwc..ct",
        ".cwc.w.cwc.",
        "..cwwdwwc..",
        "....dbd....",
        "..cwwdwwc..",
        ".cwc.w.cwc.",
        "tc..cwc..ct",
        "....cwc....",
        ".....t.....",
    ], 5, 0, c, "144a80")
    return icon


def brimstone_meteor_staff() -> Icon:
    icon = staff(12)
    c = {"r": "4a2018", "R": "6e3422", "o": "ff6a1a", "y": "ffc83a", "w": "fff0b0", "f": "!ff9a2a", "F": "!ffe070", "e": "e03a1a"}
    icon.grid([
        ".......f.F",
        "....f.oyf.",
        "...ooyyo.f",
        "..RroyyoF.",
        ".RoRryoo..",
        "RRyoRro...",
        "RowyoRr...",
        "rRooRre...",
        ".rrRre....",
        "..rrr.....",
    ], 6, 0, c, "2a0c0c")
    return icon


STAVES = {f.__name__: f for f in (
    prism_nova_staff, starlight_vortex_staff, twin_star_staff, starfall_lantern_staff, frost_blossom_staff, brimstone_meteor_staff)}
SWORDS = {f.__name__: f for f in (sunsteel_sword, starlight_sword, prismatic_sword, dragonscale_sword, twin_star_blade)}
NAMES = {*STAVES, *SWORDS}


def main() -> None:
    for name, draw in (STAVES | SWORDS).items():
        draw().save(OUT / f"{name}.png")
    print(f"Generated {len(NAMES)} sword and staff icons in {OUT}")


if __name__ == "__main__":
    main()
