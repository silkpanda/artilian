"""Deterministic 16x16 pixel-art generator for Phase 9 Stage 3 Co-op Base Decor & Trophy Displays."""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
BLOCK_DIR = ROOT / "src/main/resources/assets/artilian/textures/block"
ITEM_DIR = ROOT / "src/main/resources/assets/artilian/textures/item"

T = (0, 0, 0, 0)

# DESIGN.md Palette
SLATE_DEEP = (32, 24, 44, 255)
SLATE_DARK = (43, 35, 56, 255)
SLATE_MID = (58, 47, 77, 255)
SLATE_LIGHT = (86, 72, 114, 255)
SLATE_HIGHLIGHT = (106, 90, 140, 255)

GOLD_DEEP = (135, 72, 16, 255)
GOLD_DARK = (180, 102, 24, 255)
GOLD = (255, 159, 56, 255)
GOLD_BRIGHT = (255, 224, 130, 255)

TEAL_DEEP = (16, 82, 76, 255)
TEAL_DARK = (22, 112, 104, 255)
TEAL_MID = (36, 170, 155, 255)
TEAL = (56, 217, 192, 255)
TEAL_GLOW = (180, 255, 244, 255)

EMBER_WOOD_DEEP = (68, 30, 14, 255)
EMBER_WOOD_DARK = (102, 46, 22, 255)
EMBER_WOOD_MID = (138, 66, 32, 255)
EMBER_WOOD_LIGHT = (176, 92, 46, 255)
EMBER_WOOD_HIGHLIGHT = (210, 124, 68, 255)

DARK_WOOD_DEEP = (40, 28, 36, 255)
DARK_WOOD_DARK = (58, 40, 50, 255)
DARK_WOOD_MID = (82, 56, 68, 255)
DARK_WOOD_LIGHT = (108, 76, 90, 255)
DARK_WOOD_HIGHLIGHT = (136, 98, 112, 255)

CRYSTAL_WOOD_DEEP = (24, 48, 74, 255)
CRYSTAL_WOOD_DARK = (36, 70, 104, 255)
CRYSTAL_WOOD_MID = (52, 96, 138, 255)
CRYSTAL_WOOD_LIGHT = (74, 130, 178, 255)
CRYSTAL_WOOD_HIGHLIGHT = (112, 172, 216, 255)


def write_grid(path: Path, grid: list[list[tuple[int, int, int, int]]]) -> None:
    assert len(grid) == 16 and all(len(row) == 16 for row in grid), f"Bad grid for {path}"
    img = Image.new("RGBA", (16, 16), T)
    pixels = img.load()
    for y, row in enumerate(grid):
        for x, rgba in enumerate(row):
            pixels[x, y] = rgba
    path.parent.mkdir(parents=True, exist_ok=True)
    img.save(path)
    print(f"Wrote {path}")


def empty_grid() -> list[list[tuple[int, int, int, int]]]:
    return [[T for _ in range(16)] for _ in range(16)]


def make_trophy_pedestal_top() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = SLATE_DEEP
            elif x in (1, 14) or y in (1, 14):
                grid[y][x] = GOLD_BRIGHT if (x in (1, 14) and y in (1, 14)) else GOLD
            elif x in (2, 13) or y in (2, 13):
                grid[y][x] = GOLD_DARK
            elif (x + y) % 4 == 0:
                grid[y][x] = SLATE_LIGHT
            elif (x * 3 + y * 5) % 7 == 0:
                grid[y][x] = SLATE_DARK
            else:
                grid[y][x] = SLATE_MID
    for cx, cy in ((3, 3), (12, 3), (3, 12), (12, 12)):
        grid[cy][cx] = TEAL_GLOW
    for i in range(5, 11):
        grid[5][i] = TEAL_DARK
        grid[10][i] = TEAL_DARK
        grid[i][5] = TEAL_DARK
        grid[i][10] = TEAL_DARK
    for y in range(6, 10):
        for x in range(6, 10):
            dist = abs(x - 7.5) + abs(y - 7.5)
            grid[y][x] = TEAL_GLOW if dist <= 1.2 else (TEAL if dist <= 2.2 else TEAL_MID)
    return grid


def make_trophy_pedestal_side() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                grid[y][x] = SLATE_DEEP
            elif y in (2, 3, 12, 13):
                grid[y][x] = GOLD_BRIGHT if x in (1, 14) else (GOLD if y in (2, 12) else GOLD_DARK)
            elif x in (2, 13) and 4 <= y <= 11:
                grid[y][x] = TEAL_GLOW if y in (7, 8) else TEAL
            elif (x + y) % 5 == 0:
                grid[y][x] = SLATE_LIGHT
            elif (x * 2 + y * 3) % 7 == 0:
                grid[y][x] = SLATE_DARK
            else:
                grid[y][x] = SLATE_MID
    for y in range(5, 11):
        for x in range(6, 10):
            if x in (7, 8) and y in (7, 8):
                grid[y][x] = TEAL_GLOW
            elif x in (6, 9) and y in (5, 10):
                grid[y][x] = SLATE_HIGHLIGHT
            else:
                grid[y][x] = TEAL_MID
    return grid


def make_trophy_pedestal_bottom() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = SLATE_DEEP
            elif x in (1, 14) or y in (1, 14):
                grid[y][x] = GOLD_DEEP
            elif (x + y) % 3 == 0:
                grid[y][x] = SLATE_DARK
            elif (x * 3 + y) % 5 == 0:
                grid[y][x] = SLATE_LIGHT
            else:
                grid[y][x] = SLATE_MID
    return grid


def make_pet_bed_top() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = EMBER_WOOD_DEEP
            elif x in (1, 14) or y in (1, 14):
                grid[y][x] = EMBER_WOOD_HIGHLIGHT if (x + y) % 2 == 0 else EMBER_WOOD_LIGHT
            elif x in (2, 13) or y in (2, 13):
                grid[y][x] = EMBER_WOOD_DARK
            else:
                # Quilted Starlight-teal cushion with subtle diamond stitching
                dx = abs((x - 7.5))
                dy = abs((y - 7.5))
                if (x + y) % 4 == 0:
                    grid[y][x] = TEAL_DARK
                elif dx + dy <= 2.2:
                    grid[y][x] = TEAL_GLOW
                elif (x * 3 + y * 2) % 5 == 0:
                    grid[y][x] = TEAL_MID
                else:
                    grid[y][x] = TEAL
    return grid


def make_pet_bed_side() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                grid[y][x] = EMBER_WOOD_DEEP
            elif y in (1, 2) or (4 <= y <= 6 and 3 <= x <= 12):
                grid[y][x] = TEAL_GLOW if (x in (7, 8) and y == 5) else (TEAL if (x + y) % 2 == 0 else TEAL_MID)
            elif y in (11, 12):
                grid[y][x] = GOLD_DARK if x % 3 == 0 else EMBER_WOOD_DARK
            elif (x + y) % 4 == 0:
                grid[y][x] = EMBER_WOOD_HIGHLIGHT
            elif (x * 2 + y) % 5 == 0:
                grid[y][x] = EMBER_WOOD_DARK
            else:
                grid[y][x] = EMBER_WOOD_MID
    return grid


def make_pet_bed_bottom() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = EMBER_WOOD_DEEP
            elif (x + y) % 3 == 0:
                grid[y][x] = EMBER_WOOD_DARK
            elif (x * 2 + y * 3) % 5 == 0:
                grid[y][x] = EMBER_WOOD_LIGHT
            else:
                grid[y][x] = EMBER_WOOD_MID
    return grid


def make_pet_perch_top() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = CRYSTAL_WOOD_DEEP
            elif x in (1, 14) or y in (1, 14):
                grid[y][x] = GOLD if (x in (1, 14) and y in (1, 14)) else CRYSTAL_WOOD_HIGHLIGHT
            elif 6 <= x <= 9 and 6 <= y <= 9:
                grid[y][x] = TEAL_GLOW if (x in (7, 8) and y in (7, 8)) else TEAL
            elif (x + y) % 3 == 0:
                grid[y][x] = CRYSTAL_WOOD_LIGHT
            elif (x * 3 + y) % 5 == 0:
                grid[y][x] = CRYSTAL_WOOD_DARK
            else:
                grid[y][x] = CRYSTAL_WOOD_MID
    return grid


def make_pet_perch_side() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = CRYSTAL_WOOD_DEEP
            elif y in (3, 4, 12, 13):
                grid[y][x] = GOLD_BRIGHT if x in (7, 8) else (GOLD if y in (3, 12) else GOLD_DARK)
            elif x in (7, 8) and 6 <= y <= 10:
                grid[y][x] = TEAL_GLOW if y == 8 else TEAL
            elif (x + y) % 4 == 0:
                grid[y][x] = CRYSTAL_WOOD_LIGHT
            elif (x * 2 + y * 3) % 6 == 0:
                grid[y][x] = CRYSTAL_WOOD_DARK
            else:
                grid[y][x] = CRYSTAL_WOOD_MID
    return grid


def make_display_rack_wood() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if y in (0, 15) or x in (0, 15):
                grid[y][x] = DARK_WOOD_DEEP
            elif y % 4 == 0:
                grid[y][x] = DARK_WOOD_DARK
            elif (x + y * 2) % 5 == 0:
                grid[y][x] = DARK_WOOD_HIGHLIGHT
            elif (x * 3 + y) % 7 == 0:
                grid[y][x] = DARK_WOOD_LIGHT
            else:
                grid[y][x] = DARK_WOOD_MID
    return grid


def make_display_rack_trim() -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                grid[y][x] = SLATE_DEEP
            elif y in (2, 3, 12, 13):
                grid[y][x] = GOLD_BRIGHT if x in (7, 8) else (GOLD if y in (2, 12) else GOLD_DARK)
            elif x in (7, 8) and 6 <= y <= 9:
                grid[y][x] = TEAL_GLOW
            elif (x + y) % 4 == 0:
                grid[y][x] = SLATE_LIGHT
            else:
                grid[y][x] = SLATE_MID
    return grid


def make_biome_lantern_block(
    frame_dark: tuple[int, int, int, int],
    frame_mid: tuple[int, int, int, int],
    frame_light: tuple[int, int, int, int],
    core_outer: tuple[int, int, int, int],
    core_mid: tuple[int, int, int, int],
    core_bright: tuple[int, int, int, int],
) -> list[list[tuple[int, int, int, int]]]:
    """Follows vanilla minecraft:block/template_lantern UV layout on 16x16."""
    grid = empty_grid()

    # Top cap sides [1..5, 0..2]
    for y in range(0, 2):
        for x in range(0, 6):
            if x in (0, 5):
                grid[y][x] = frame_dark
            elif y == 0:
                grid[y][x] = frame_light if x in (2, 3) else frame_mid
            else:
                grid[y][x] = frame_mid

    # Lantern body sides [0..6, 2..9]
    for y in range(2, 9):
        for x in range(0, 6):
            if y in (2, 8) or x in (0, 5):
                if (x in (0, 5)) and (y in (2, 8)):
                    grid[y][x] = frame_dark
                elif y == 2 or x == 0:
                    grid[y][x] = frame_light if (x in (2, 3) or y == 5) else frame_mid
                else:
                    grid[y][x] = frame_mid
            else:
                # Glowing 4x5 core window
                if x in (2, 3) and y in (4, 5, 6):
                    grid[y][x] = core_bright if y == 5 else core_mid
                else:
                    grid[y][x] = core_outer

    # Lantern top & bottom [0..6, 9..15]
    for y in range(9, 15):
        for x in range(0, 6):
            if x in (0, 5) or y in (9, 14):
                grid[y][x] = frame_dark
            elif x in (1, 4) or y in (10, 13):
                grid[y][x] = frame_light if (x + y) % 2 == 0 else frame_mid
            else:
                grid[y][x] = core_mid if (x + y) % 2 == 0 else core_bright

    # Chain [11..14, 1..10]
    for y in range(1, 10):
        grid[y][11] = frame_light if y % 2 == 1 else T
        grid[y][12] = frame_mid if y % 2 == 0 else frame_dark
        grid[y][13] = frame_light if y % 2 == 1 else T

    return grid


def make_biome_lantern_item(
    frame_dark: tuple[int, int, int, int],
    frame_mid: tuple[int, int, int, int],
    frame_light: tuple[int, int, int, int],
    core_outer: tuple[int, int, int, int],
    core_mid: tuple[int, int, int, int],
    core_bright: tuple[int, int, int, int],
) -> list[list[tuple[int, int, int, int]]]:
    grid = empty_grid()
    # Ring handle
    for x in (7, 8):
        grid[1][x] = frame_light
        grid[4][x] = frame_mid
    grid[2][6] = frame_mid
    grid[2][9] = frame_mid
    grid[3][6] = frame_dark
    grid[3][9] = frame_dark
    # Top cap
    for x in range(5, 11):
        grid[5][x] = frame_light if x in (7, 8) else frame_mid
    for x in range(4, 12):
        grid[6][x] = frame_dark if x in (4, 11) else frame_mid
    # Glowing body
    for y in range(7, 13):
        for x in range(4, 12):
            if x in (4, 11):
                grid[y][x] = frame_dark
            elif x in (5, 10):
                grid[y][x] = frame_mid if y in (7, 12) else core_outer
            elif x in (7, 8) and y in (9, 10):
                grid[y][x] = core_bright
            else:
                grid[y][x] = core_mid if 8 <= y <= 11 else core_outer
    # Base
    for x in range(4, 12):
        grid[13][x] = frame_dark if x in (4, 11) else frame_mid
    for x in range(5, 11):
        grid[14][x] = frame_dark
    return grid


def main() -> None:
    write_grid(BLOCK_DIR / "trophy_pedestal_top.png", make_trophy_pedestal_top())
    write_grid(BLOCK_DIR / "trophy_pedestal_side.png", make_trophy_pedestal_side())
    write_grid(BLOCK_DIR / "trophy_pedestal_bottom.png", make_trophy_pedestal_bottom())

    write_grid(BLOCK_DIR / "pet_bed_top.png", make_pet_bed_top())
    write_grid(BLOCK_DIR / "pet_bed_side.png", make_pet_bed_side())
    write_grid(BLOCK_DIR / "pet_bed_bottom.png", make_pet_bed_bottom())

    write_grid(BLOCK_DIR / "pet_perch_top.png", make_pet_perch_top())
    write_grid(BLOCK_DIR / "pet_perch_side.png", make_pet_perch_side())

    write_grid(BLOCK_DIR / "display_rack_wood.png", make_display_rack_wood())
    write_grid(BLOCK_DIR / "display_rack_trim.png", make_display_rack_trim())

    lantern_palettes = {
        "crystal_lantern": (
            (28, 42, 68, 255), (46, 72, 110, 255), (86, 130, 178, 255),
            (28, 132, 124, 255), (56, 217, 192, 255), (200, 255, 248, 255),
        ),
        "ember_lantern": (
            (58, 26, 16, 255), (108, 52, 24, 255), (180, 102, 36, 255),
            (188, 72, 18, 255), (249, 135, 28, 255), (255, 232, 148, 255),
        ),
        "eye_lantern": (
            (32, 22, 46, 255), (58, 42, 82, 255), (106, 80, 142, 255),
            (142, 44, 178, 255), (217, 70, 239, 255), (125, 249, 255, 255),
        ),
        "dragon_lantern": (
            (28, 34, 30, 255), (56, 68, 58, 255), (156, 110, 44, 255),
            (24, 126, 64, 255), (34, 197, 94, 255), (255, 210, 110, 255),
        ),
    }
    for name, pal in lantern_palettes.items():
        write_grid(BLOCK_DIR / f"{name}.png", make_biome_lantern_block(*pal))
        write_grid(ITEM_DIR / f"{name}.png", make_biome_lantern_item(*pal))


if __name__ == "__main__":
    main()
