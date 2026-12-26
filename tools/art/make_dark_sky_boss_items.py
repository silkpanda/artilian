"""Generates 16x16 RGBA item textures for Dark Sky boss summon items and trophies.

Items:
  - spindle_effigy.png  : Bone-and-shadow charm with 1 crimson eye and 2 amber eyes.
  - spindle_trophy.png  : Bone rib-and-eye mini-boss trophy on a dark plinth.
  - blackout_core.png   : Dark storm orb cracked with cold white lightning.
  - blackout_trophy.png : Five-clawed dark storm crown with lightning fissures.
"""
from __future__ import annotations

from pathlib import Path
from PIL import Image

OUT = Path("src/main/resources/assets/artilian/textures/item")

TRANSPARENT = (0, 0, 0, 0)

# Shared Dark Sky palette
VOID = (11, 11, 16, 255)
INK = (22, 22, 30, 255)
ASH_D = (44, 46, 56, 255)
ASH_M = (74, 78, 92, 255)
ASH_L = (114, 118, 134, 255)
BONE_D = (128, 120, 108, 255)
BONE_M = (182, 174, 158, 255)
BONE_L = (226, 220, 206, 255)
WOOD_D = (68, 44, 34, 255)
WOOD_M = (104, 68, 52, 255)
RED_D = (138, 24, 30, 255)
RED_L = (228, 56, 56, 255)
AMBER_D = (168, 118, 24, 255)
AMBER_L = (244, 204, 74, 255)
BOLT_M = (186, 210, 232, 255)
BOLT_L = (242, 250, 255, 255)


def paint(name: str, rows: list[str], palette: dict[str, tuple[int, int, int, int]]) -> None:
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), f"{name} must be 16x16"
    img = Image.new("RGBA", (16, 16), TRANSPARENT)
    px = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            px[x, y] = palette[ch]
    OUT.mkdir(parents=True, exist_ok=True)
    img.save(OUT / f"{name}.png")
    print(f"wrote {OUT / f'{name}.png'}")


def main() -> None:
    pal = {
        ".": TRANSPARENT,
        "v": VOID,
        "i": INK,
        "d": ASH_D,
        "m": ASH_M,
        "l": ASH_L,
        "b": BONE_D,
        "B": BONE_M,
        "W": BONE_L,
        "w": WOOD_D,
        "u": WOOD_M,
        "r": RED_D,
        "R": RED_L,
        "a": AMBER_D,
        "A": AMBER_L,
        "c": BOLT_M,
        "C": BOLT_L,
    }

    paint(
        "spindle_effigy",
        [
            "................",
            "......iBBi......",
            ".....iBWWBi.....",
            "....ibBrrBbi....",
            "....ibBRRBbi....",
            "...iaAiBBiAai...",
            "...iiAiBBiAii...",
            "..iwi.ibbi.iwi..",
            "..iuBiiBBiiBui..",
            ".iwu.iBWWBi.uwi.",
            ".ii..ibBBbi..ii.",
            "....iwBiiBwi....",
            "....iiB..Bii....",
            "...iui....iui...",
            "...ii......ii...",
            "................",
        ],
        pal,
    )

    paint(
        "spindle_trophy",
        [
            "................",
            ".....iBWWBi.....",
            "....iBBRRBBi....",
            "...iaABrrBAai...",
            "...i.iBWWBi.i...",
            "..iB..ibbi..Bi..",
            "..iWi.iBBi.iWi..",
            "...iBiiWWiiBi...",
            "....ibBiiBbi....",
            "...iBB.ii.BBi...",
            "....ii.dd.ii....",
            ".....idmmddi....",
            "....idmlmldi....",
            "...idddmddddi...",
            "...ivvvvvvvvi...",
            "................",
        ],
        pal,
    )

    paint(
        "blackout_core",
        [
            "................",
            ".....idllmi.....",
            "...idmiCCimdi...",
            "..idmviCCivmdi..",
            "..imvviCivvmmi..",
            ".idvvvCCvvvvddi.",
            ".idvvCCivvvvddi.",
            ".ivvCciCCvvvvvi.",
            ".ivvciivvCcvvvi.",
            ".idvvvviCCvvddi.",
            ".idvvvviCivvddi.",
            "..imvvCCvvvmmi..",
            "..idmiCvvimddi..",
            "...idmiiimddi...",
            ".....iddddi.....",
            "................",
        ],
        pal,
    )

    paint(
        "blackout_trophy",
        [
            ".......iC.......",
            "..i...iCCi...i..",
            ".iCi..ivvi..iCi.",
            ".ivi.idCCdi.ivi.",
            ".idvidmCCmdvidi.",
            ".idvdmvCCvmvdvi.",
            ".ivmvvvCCvvvmvi.",
            "..ivmCvvvvCmvi..",
            "..idmvCvvCvmdi..",
            "..idvvvCCvvvdi..",
            "...imlvCvlmdi...",
            "...idmlmlmddi...",
            "..iddddddddddi..",
            "..ivmlllllmmvi..",
            "..ivvvvvvvvvvi..",
            "................",
        ],
        pal,
    )


if __name__ == "__main__":
    main()
