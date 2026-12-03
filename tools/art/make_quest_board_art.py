"""Deterministic 16x16 pixel-art generator for Quest Board block textures and Adventure Badge item."""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
BLOCK_DIR = ROOT / "src/main/resources/assets/artilian/textures/block"
ITEM_DIR = ROOT / "src/main/resources/assets/artilian/textures/item"

T = (0, 0, 0, 0)
OUTLINE = (24, 16, 36, 255)
WOOD_DARK = (74, 46, 28, 255)
WOOD_MID = (112, 72, 42, 255)
WOOD_LIGHT = (146, 98, 58, 255)
CORK_DARK = (142, 108, 72, 255)
CORK_MID = (176, 138, 96, 255)
CORK_LIGHT = (196, 158, 114, 255)
SLATE_DARK = (43, 35, 56, 255)
SLATE_MID = (58, 47, 77, 255)
SLATE_LIGHT = (106, 90, 140, 255)
GOLD_DARK = (180, 102, 24, 255)
GOLD = (255, 159, 56, 255)
GOLD_BRIGHT = (255, 224, 130, 255)
TEAL_MID = (36, 170, 155, 255)
TEAL = (56, 217, 192, 255)
TEAL_GLOW = (180, 255, 244, 255)
CREAM = (255, 246, 214, 255)
CREAM_SHADE = (224, 208, 172, 255)
INK = (72, 56, 48, 255)
RIBBON_DARK = (112, 34, 62, 255)
RIBBON_MID = (178, 52, 92, 255)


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


def make_plank_face(accent_top: bool = False) -> list[list[tuple[int, int, int, int]]]:
    grid = []
    for y in range(16):
        row = []
        for x in range(16):
            is_edge = x == 0 or x == 15 or y == 0 or y == 15
            is_corner = (x in (1, 14)) and (y in (1, 14))
            if is_edge:
                row.append(WOOD_DARK)
            elif is_corner:
                row.append(GOLD)
            elif accent_top and (y in (2, 13) or x in (2, 13)):
                row.append(WOOD_LIGHT)
            elif y % 4 == 0:
                row.append(WOOD_DARK)
            elif (x + y) % 5 == 0:
                row.append(WOOD_LIGHT)
            else:
                row.append(WOOD_MID)
        grid.append(row)
    return grid


def make_front() -> list[list[tuple[int, int, int, int]]]:
    # Wooden frame around corkboard with 3 pinned parchment notices + gold/teal pins
    grid = []
    for y in range(16):
        row = []
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row.append(WOOD_DARK)
            elif x == 1 or x == 14 or y == 1 or y == 14:
                if (x in (1, 14)) and (y in (1, 14)):
                    row.append(GOLD_BRIGHT)
                elif (x + y) % 3 == 0:
                    row.append(WOOD_LIGHT)
                else:
                    row.append(WOOD_MID)
            else:
                # Cork background
                if (x * 3 + y * 5) % 7 == 0:
                    row.append(CORK_DARK)
                elif (x + y * 2) % 6 == 0:
                    row.append(CORK_LIGHT)
                else:
                    row.append(CORK_MID)
        grid.append(row)

    # Notice 1 (top-left parchment)
    for y in range(3, 9):
        for x in range(3, 8):
            grid[y][x] = CREAM_SHADE if (x == 7 or y == 8) else CREAM
    grid[3][5] = GOLD  # gold pin
    grid[5][4] = INK
    grid[5][5] = INK
    grid[6][4] = INK

    # Notice 2 (top-right parchment)
    for y in range(3, 9):
        for x in range(9, 13):
            grid[y][x] = CREAM_SHADE if (x == 12 or y == 8) else CREAM
    grid[3][10] = TEAL  # teal pin
    grid[5][10] = INK
    grid[5][11] = INK
    grid[6][10] = INK

    # Notice 3 (bottom center wide parchment)
    for y in range(9, 13):
        for x in range(4, 12):
            grid[y][x] = CREAM_SHADE if (x == 11 or y == 12) else CREAM
    grid[9][8] = GOLD_BRIGHT  # gold pin
    grid[10][5] = INK
    grid[10][6] = INK
    grid[10][7] = INK
    grid[11][5] = TEAL_MID
    grid[11][6] = TEAL
    grid[11][8] = INK
    grid[11][9] = INK
    return grid


ADVENTURE_BADGE_GRID = [
    [T, T, T, T, T, T, T, OUTLINE, OUTLINE, T, T, T, T, T, T, T],
    [T, T, T, T, T, T, OUTLINE, GOLD_BRIGHT, GOLD, OUTLINE, T, T, T, T, T, T],
    [T, T, T, T, T, OUTLINE, GOLD_BRIGHT, GOLD, GOLD_DARK, OUTLINE, T, T, T, T, T, T],
    [T, T, OUTLINE, OUTLINE, OUTLINE, OUTLINE, GOLD, GOLD_BRIGHT, GOLD, OUTLINE, OUTLINE, OUTLINE, OUTLINE, T, T, T],
    [T, OUTLINE, GOLD_BRIGHT, GOLD, GOLD, GOLD, GOLD_BRIGHT, TEAL, GOLD, GOLD, GOLD, GOLD_DARK, OUTLINE, T, T, T],
    [T, T, OUTLINE, GOLD, GOLD_BRIGHT, TEAL_MID, TEAL, TEAL_GLOW, TEAL, TEAL_MID, GOLD, OUTLINE, T, T, T, T],
    [T, T, T, OUTLINE, GOLD, GOLD, TEAL, CREAM, TEAL_GLOW, GOLD, GOLD_DARK, OUTLINE, T, T, T, T],
    [T, T, T, OUTLINE, GOLD, GOLD_BRIGHT, TEAL_MID, TEAL, TEAL_MID, GOLD, OUTLINE, T, T, T, T, T],
    [T, T, OUTLINE, GOLD, GOLD, GOLD, GOLD, TEAL_MID, GOLD, GOLD, GOLD_DARK, OUTLINE, T, T, T, T],
    [T, T, OUTLINE, GOLD_DARK, GOLD, OUTLINE, GOLD, GOLD, GOLD_DARK, OUTLINE, GOLD_DARK, OUTLINE, T, T, T, T],
    [T, T, T, OUTLINE, OUTLINE, T, OUTLINE, RIBBON_MID, RIBBON_DARK, OUTLINE, OUTLINE, T, T, T, T, T],
    [T, T, T, T, T, OUTLINE, RIBBON_MID, RIBBON_MID, RIBBON_DARK, RIBBON_DARK, OUTLINE, T, T, T, T, T],
    [T, T, T, T, OUTLINE, RIBBON_MID, RIBBON_DARK, OUTLINE, RIBBON_MID, RIBBON_DARK, OUTLINE, T, T, T, T, T],
    [T, T, T, T, OUTLINE, RIBBON_DARK, OUTLINE, T, OUTLINE, RIBBON_DARK, OUTLINE, T, T, T, T, T],
    [T, T, T, T, T, OUTLINE, T, T, T, OUTLINE, T, T, T, T, T, T],
    [T, T, T, T, T, T, T, T, T, T, T, T, T, T, T, T],
]


def main() -> None:
    write_grid(BLOCK_DIR / "quest_board_front.png", make_front())
    write_grid(BLOCK_DIR / "quest_board_side.png", make_plank_face(False))
    write_grid(BLOCK_DIR / "quest_board_top.png", make_plank_face(True))
    write_grid(BLOCK_DIR / "quest_board_bottom.png", make_plank_face(False))
    write_grid(ITEM_DIR / "adventure_badge.png", ADVENTURE_BADGE_GRID)


if __name__ == "__main__":
    main()
