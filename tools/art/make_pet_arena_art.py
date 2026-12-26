"""Deterministic 16x16 pixel-art generator for the Pet Battle Arena block textures."""

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
BLOCK_DIR = ROOT / "src/main/resources/assets/artilian/textures/block"

T = (0, 0, 0, 0)
SLATE_DEEP = (32, 24, 44, 255)
SLATE_DARK = (43, 35, 56, 255)
SLATE_MID = (58, 47, 77, 255)
SLATE_LIGHT = (86, 72, 114, 255)
SLATE_HIGHLIGHT = (106, 90, 140, 255)
GOLD_DARK = (180, 102, 24, 255)
GOLD = (255, 159, 56, 255)
GOLD_BRIGHT = (255, 224, 130, 255)
TEAL_DARK = (22, 112, 104, 255)
TEAL_MID = (36, 170, 155, 255)
TEAL = (56, 217, 192, 255)
TEAL_GLOW = (180, 255, 244, 255)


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


def make_top() -> list[list[tuple[int, int, int, int]]]:
    grid: list[list[tuple[int, int, int, int]]] = []
    for y in range(16):
        row = []
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row.append(SLATE_DEEP)
            elif x == 1 or x == 14 or y == 1 or y == 14:
                is_corner = (x in (1, 14)) and (y in (1, 14))
                row.append(GOLD_BRIGHT if is_corner else GOLD)
            elif x == 2 or x == 13 or y == 2 or y == 13:
                row.append(GOLD_DARK)
            elif (x + y) % 4 == 0:
                row.append(SLATE_LIGHT)
            elif (x * 3 + y * 5) % 7 == 0:
                row.append(SLATE_DARK)
            else:
                row.append(SLATE_MID)
        grid.append(row)

    # Inner Starlight-cyan duel ring
    ring_coords = [
        (5, 3), (6, 3), (9, 3), (10, 3),
        (3, 5), (3, 6), (3, 9), (3, 10),
        (12, 5), (12, 6), (12, 9), (12, 10),
        (5, 12), (6, 12), (9, 12), (10, 12),
    ]
    for rx, ry in ring_coords:
        grid[ry][rx] = TEAL_MID

    # Crossed sparks / center duel emblem
    for i in range(5, 11):
        grid[i][i] = TEAL if i in (5, 10) else TEAL_GLOW
        grid[i][15 - i] = TEAL if i in (5, 10) else TEAL_GLOW
    grid[7][7] = GOLD_BRIGHT
    grid[7][8] = GOLD_BRIGHT
    grid[8][7] = GOLD_BRIGHT
    grid[8][8] = GOLD_BRIGHT
    grid[4][7] = TEAL
    grid[4][8] = TEAL
    grid[11][7] = TEAL
    grid[11][8] = TEAL
    grid[7][4] = TEAL
    grid[8][4] = TEAL
    grid[7][11] = TEAL
    grid[8][11] = TEAL
    return grid


def make_side() -> list[list[tuple[int, int, int, int]]]:
    grid: list[list[tuple[int, int, int, int]]] = []
    for y in range(16):
        row = []
        for x in range(16):
            if y == 0 or y == 15 or x == 0 or x == 15:
                row.append(SLATE_DEEP)
            elif y == 1 or y == 14:
                row.append(GOLD_BRIGHT if x in (1, 14) else GOLD)
            elif y == 2 or y == 13:
                row.append(GOLD_DARK)
            elif x in (2, 13):
                # Corner Starlight-cyan crystal inlays
                if 4 <= y <= 11:
                    row.append(TEAL_GLOW if y in (7, 8) else TEAL)
                else:
                    row.append(TEAL_DARK)
            elif y in (5, 10) and (x % 3 == 0):
                row.append(SLATE_HIGHLIGHT)
            elif (x + y) % 5 == 0:
                row.append(SLATE_LIGHT)
            elif (x * 2 + y * 3) % 7 == 0:
                row.append(SLATE_DARK)
            else:
                row.append(SLATE_MID)
        grid.append(row)

    # Central glowing duel medallion
    for y in range(5, 11):
        for x in range(5, 11):
            dist = abs(x - 7.5) + abs(y - 7.5)
            if dist <= 1.2:
                grid[y][x] = TEAL_GLOW
            elif dist <= 2.3:
                grid[y][x] = TEAL
            elif dist <= 3.3:
                grid[y][x] = GOLD
            elif dist <= 4.1:
                grid[y][x] = GOLD_DARK
    return grid


def make_bottom() -> list[list[tuple[int, int, int, int]]]:
    grid: list[list[tuple[int, int, int, int]]] = []
    for y in range(16):
        row = []
        for x in range(16):
            if x == 0 or x == 15 or y == 0 or y == 15:
                row.append(SLATE_DEEP)
            elif (x in (2, 13)) and (y in (2, 13)):
                row.append(GOLD)
            elif (x in (1, 2, 13, 14)) and (y in (1, 2, 13, 14)):
                row.append(GOLD_DARK)
            elif (x + y) % 4 == 0:
                row.append(SLATE_LIGHT)
            elif (x * 3 + y * 2) % 6 == 0:
                row.append(SLATE_DARK)
            else:
                row.append(SLATE_MID)
        grid.append(row)
    return grid


def main() -> None:
    write_grid(BLOCK_DIR / "pet_battle_arena_top.png", make_top())
    write_grid(BLOCK_DIR / "pet_battle_arena_side.png", make_side())
    write_grid(BLOCK_DIR / "pet_battle_arena_bottom.png", make_bottom())


if __name__ == "__main__":
    main()
