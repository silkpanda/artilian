"""Pickaxes, axes, shovels and hoes for every set: Minecraft's own tools in new colors, plus one moving extra each.

The owner, after a kid called the redrawn heads funky: "exact color reskins of the tools already in the game but add
something to them to enhance them but the core shape should be the same". So the shape is read from the diamond tools
in the game files Gradle already unpacked, every pixel keeps its place, and only its color changes. The extra is drawn
on top or beside it, and it moves (the .png.mcmeta next to each icon).

    python tools/art/make_tool_icons_art.py
"""
from __future__ import annotations

import io
import json
import zipfile
from collections.abc import Callable
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/artilian/textures/item")
GAME = Path("build/moddev/artifacts")

Spot = tuple[int, int]
Pixels = dict[Spot, str]

# Diamond tool colors, dark to light, split into head and stick.
HEAD = {"082520": 0, "0e3f36": 1, "1e8a77": 2, "27b29a": 3, "2bc7ac": 4, "33ebcb": 5}
STICK = {"281e0b": 0, "493615": 1, "684e1e": 2, "896727": 3}

SETS = {  # head (6 steps), stick (4 steps)
    "sunsteel": ("3e1202 6e2a04 c05e0a e08a12 f8b61a ffec80", "26080e 4a0e18 7a1822 a82834"),
    "starlight": ("0a1c38 16386a 2f86b4 38b0d8 76ecfc e2feff", "1e1210 3a2014 5e3820 804c2c"),
    "prismatic": ("", "120c1e 221a36 342a50 4c3e70"),
    "dragonscale": ("081a12 0f3420 1c6438 238048 3cb468 8cf0ac", "0c1216 1a242c 2e3a44 4a5864"),
    "watcherglass": ("0c0816 22163a 4c3474 6a4e94 8a68b8 dccaf8", "0c0816 1a1130 2c1e48 443266"),
    "twin_star": ("", "0e0a20 1e1640 342860 5a48a0"),
}
CRYSTAL = [  # pink, violet, blue, and back
    "4a1440 78246a c040a4 e060c4 ff94dc ffe0f6",
    "2c1450 4c2484 7c40c4 9a58e4 c490ff f0e0ff",
    "141c58 243890 3c64d0 4a80f0 84b4ff e0f0ff",
    "2c1450 4c2484 7c40c4 9a58e4 c490ff f0e0ff",
]
GOLD, ICE = "5a3204 8a5208 c8860e e8ac24 fcd44a fff4ac", "10325c 1c5490 3c98d0 58c8e8 a4f0ff ffffff"


def template(tool: str) -> Pixels:
    jar = next(GAME.glob("*client-extra*.jar"), None)
    if jar is None:
        raise SystemExit("Run ./gradlew build once first: the shapes come from the game files it unpacks.")
    with zipfile.ZipFile(jar) as game:
        img = Image.open(io.BytesIO(game.read(f"assets/minecraft/textures/item/diamond_{tool}.png"))).convert("RGBA")
    return {(x, y): "%02x%02x%02x" % img.getpixel((x, y))[:3]
            for y in range(16) for x in range(16) if img.getpixel((x, y))[3]}


def across(spot: Spot) -> int:
    """How far a pixel sits to the upper left (+) or lower right (-) of the stick."""
    return 15 - spot[0] - spot[1]


def reskin(shape: Pixels, ramp: Callable[[Spot], str], stick: str) -> Pixels:
    return {spot: ramp(spot).split()[HEAD[c]] if c in HEAD else stick.split()[STICK[c]] for spot, c in shape.items()}


# --------------------------------------------------------------------------- the extras, one per set
# Each returns the pixels to lay over frame ``f`` of ``FRAMES``.

FRAMES = 8


def flames(tool: str, f: int) -> Pixels:
    """Small fire licking off the top of the head."""
    at = {"pickaxe": [(7, 1), (9, 1), (11, 1)], "axe": [(8, 1), (11, 0), (12, 2)],
          "shovel": [(10, 1), (12, 1), (14, 1)], "hoe": [(7, 0), (9, 0), (11, 1)]}[tool]
    out: Pixels = {}
    for i, (x, y) in enumerate(at):
        beat = (f + i * 3) % 4
        out[x, y] = ("ff7a14", "ffb42a", "ff9a1e", "ff7a14")[beat]
        if beat in (1, 2) and y > 0:
            out[x, y - 1] = "ffe070" if beat == 1 else "ff7a14"
    return out


def twinkle(tool: str, f: int) -> Pixels:
    """A star that opens and closes beside the head, and a smaller one that answers it."""
    big, small = {"pickaxe": ((4, 6), (15, 2)), "axe": ((4, 3), (14, 3)),
                  "shovel": ((7, 3), (14, 8)), "hoe": ((4, 5), (14, 7))}[tool]
    out: Pixels = {big: "ffffff"}
    reach = (1, 2, 2, 1, 1, 0, 0, 1)[f]
    for r in range(1, reach + 1):
        for dx, dy in ((r, 0), (-r, 0), (0, r), (0, -r)):
            out[big[0] + dx, big[1] + dy] = "beffff" if r == 1 else "76ecfc"
    if f in (3, 4, 5, 6):
        out[small] = "ffffff" if f in (4, 5) else "76ecfc"
    return out


def claws(tool: str, f: int) -> Pixels:
    """Bone claws on the points and an ember that breathes."""
    bone = {"pickaxe": [(6, 3), (5, 3), (4, 4), (13, 10), (13, 11), (12, 12)], "axe": [(7, 7), (6, 8), (10, 2), (10, 1), (11, 0)],
            "shovel": [(13, 3), (14, 2), (15, 1)], "hoe": [(7, 2), (6, 2), (5, 3)]}[tool]
    ember = {"pickaxe": (10, 4), "axe": (11, 6), "shovel": (10, 7), "hoe": (10, 4)}[tool]
    out = {spot: ("d8d2bc", "f0ecdc", "ffffff")[i % 3] for i, spot in enumerate(bone)}
    out[ember] = ("c84a08", "e8640a", "ff7e0c", "ffa62a", "ffd060", "ffa62a", "ff7e0c", "e8640a")[f]
    return out


def eye(tool: str, f: int) -> Pixels:
    """One eye in the head. It glances, then blinks."""
    x, y = {"pickaxe": (10, 4), "axe": (9, 5), "shovel": (12, 4), "hoe": (10, 3)}[tool]
    lid, white, iris, pupil = "d946ef", "ecdcff", "7df9ff", "08040f"
    if f == 7:
        return {(x - 1, y): lid, (x, y): "821e98", (x + 1, y): lid}
    row = [iris, pupil, iris] if f < 4 else [pupil, iris, white]
    return {**{(x + d, y): c for d, c in zip((-1, 0, 1), row)}, (x, y - 1): lid, (x, y + 1): "821e98"}


def two_stars(tool: str, f: int) -> Pixels:
    """A gold star and an ice star that take turns shining."""
    gold, ice = {"pickaxe": ((4, 1), (15, 12)), "axe": ((5, 3), (14, 9)),
                 "shovel": ((8, 2), (14, 7)), "hoe": ((5, 1), (13, 8))}[tool]
    out: Pixels = {gold: "fff4ac", ice: "ffffff"}
    spot, color = (gold, "fcd44a") if f < 4 else (ice, "7df9ff")
    if f % 4 in (1, 2):
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            out[spot[0] + dx, spot[1] + dy] = color
    return out


EXTRAS = {"sunsteel": flames, "starlight": twinkle, "dragonscale": claws, "watcherglass": eye, "twin_star": two_stars}
TICKS = {"sunsteel": [3], "starlight": [5], "prismatic": [4], "dragonscale": [4], "watcherglass": [30, 1, 1, 1, 24, 1, 1, 3],
         "twin_star": [5]}


def frame(name: str, tool: str, f: int) -> Image.Image:
    head, stick = SETS[name]
    shape = template(tool)
    if name == "prismatic":
        ramp = lambda s: CRYSTAL[((across(s) + 2 * f + 16) % 16) // 4]  # noqa: E731
    elif name == "twin_star":
        ramp = lambda s: GOLD if across(s) >= (3 if tool == "axe" else 1) else ICE  # noqa: E731
    else:
        ramp = lambda s: head  # noqa: E731
    px = reskin(shape, ramp, stick)
    if name in EXTRAS:
        px |= EXTRAS[name](tool, f)
    img = Image.new("RGBA", (16, 16))
    for (x, y), c in px.items():
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), (int(c[:2], 16), int(c[2:4], 16), int(c[4:], 16), 255))
    return img


TOOLS = ("pickaxe", "axe", "shovel", "hoe")
NAMES = {f"{s}_{t}" for s in SETS for t in TOOLS}


def main() -> None:
    for name in SETS:
        for tool in TOOLS:
            strip = Image.new("RGBA", (16, 16 * FRAMES))
            for f in range(FRAMES):
                strip.paste(frame(name, tool, f), (0, 16 * f))
            path = OUT / f"{name}_{tool}.png"
            strip.save(path)
            ticks = TICKS[name]
            frames = [{"index": f, "time": ticks[f % len(ticks)]} for f in range(FRAMES)]
            Path(f"{path}.mcmeta").write_text(json.dumps({"animation": {"frames": frames}}, indent=2) + "\n", newline="\n")
    print(f"Generated {len(NAMES)} tool icons, {FRAMES} frames each, in {OUT}")


if __name__ == "__main__":
    main()
