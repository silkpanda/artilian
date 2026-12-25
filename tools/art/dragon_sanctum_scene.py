"""The Dragon Sanctum as a block scene, and the pictures made from it (Phase 11, One Road step 3).

    python tools/art/dragon_sanctum_scene.py              # writes the pictures into qa/evidence/one-road-step-3
    python tools/art/dragon_sanctum_scene.py --export     # writes the building, block by block, for the mod's data generator

ArtilianStructureTemplateProvider reads the exported list, so the game gets exactly the building in the pictures.
Look at it against qa/reference/structures/dragon-sanctum.md. x is east, y is up, z is south; the way in is south.
"""

import argparse
import sys
import zipfile
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).parent))
import preview_blocks as pb  # noqa: E402

ROOT = Path(__file__).resolve().parents[2]
OURS = ROOT / "src/main/resources/assets/artilian/textures/block"
VANILLA = ROOT / "build/vanilla-textures"          # unpacked from the game on this computer, never committed
PLAN = ROOT / "src/main/resources/landmarks/dragon_sanctum.txt"
PICTURES = ROOT / "qa/evidence/one-road-step-3"
FACES = {"jungle_turf": ("jungle_turf_top", "jungle_turf_side"), "dragonwood_log": ("dragonwood_log_top", "dragonwood_log")}
GLOW = ("shroomlight", "lantern")
STONE, GILT, GOLD, TOOTH, EMBER = "primal_basalt", "gilded_blackstone", "gold_block", "diorite:wall", "shroomlight"
PALE = "smooth_basalt"                               # lighter stone, so the snout, jaw and paws stand out
SCALE, BONE = "dragonwood_planks", "dragonwood_log"
SIZE = 15


def library():
    VANILLA.mkdir(parents=True, exist_ok=True)
    jar = next((ROOT / "build/moddev/artifacts").glob("*client-extra*.jar"))
    with zipfile.ZipFile(jar) as z:
        for name in ("gilded_blackstone", "gold_block", "diorite", "smooth_basalt", "shroomlight", "orange_stained_glass", "orange_terracotta", "fern", "lantern", "barrel_top"):
            (VANILLA / f"{name}.png").write_bytes(z.read(f"assets/minecraft/textures/block/{name}.png"))
    return pb.Blocks([OURS, VANILLA], FACES, GLOW)


def fill(s, x0, y0, z0, x1, y1, z1, block):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1): s[x, y, z] = block


def both(s, x, y, z, block):
    """The same block on both sides. A stair that faces east on the left faces west on the right."""
    s[x, y, z] = block
    s[14 - x, y, z] = block.replace("east", "WEST").replace("west", "east").replace("WEST", "west")


def ground(s):
    for x in range(SIZE):
        for z in range(SIZE):
            corner = min(x, 14 - x) + min(z, 14 - z)
            s[x, 0, z] = "jungle_turf" if corner < 4 else "amber_moss" if corner == 4 else STONE
            if corner >= 4 and 0 < x < 14 and 0 < z < 14: s[x, 1, z] = STONE
    for x, z in ((1, 0), (0, 2), (2, 1)): both(s, x, 1, 14 - z, "fern:cross")
    for x in range(4, 11):                                                        # a gilded ring around the altar
        for z in range(5, 12):
            d = (x - 7) ** 2 + (z - 8) ** 2
            if 7 < d < 14: s[x, 1, z] = GILT
    for x in range(5, 10):
        s[x, 1, 13] = f"{STONE}:stairs_north"
    s[7, 2, 8] = "boss_altar"


def body(s):
    fill(s, 4, 2, 0, 10, 6, 1, STONE)                                             # shoulders
    fill(s, 5, 2, 2, 9, 5, 2, STONE)                                              # chest
    both(s, 5, 6, 2, f"{STONE}:stairs_north")
    both(s, 3, 6, 1, f"{STONE}:stairs_east"); both(s, 3, 6, 0, f"{STONE}:stairs_east")
    both(s, 3, 5, 1, STONE); both(s, 3, 5, 0, STONE)
    both(s, 4, 7, 1, f"{STONE}:stairs_east"); both(s, 4, 7, 0, f"{STONE}:stairs_east")
    fill(s, 5, 2, 2, 9, 3, 2, SCALE); both(s, 5, 4, 2, SCALE); both(s, 5, 5, 2, SCALE)
    for x, y in ((6, 5), (8, 5), (6, 4), (7, 4), (8, 4), (7, 3)): s[x, y, 2] = EMBER                  # the heart, set in gilded stone
    for x, y in ((7, 5), (6, 3), (8, 3), (5, 4), (9, 4), (5, 5), (9, 5)): s[x, y, 2] = GILT
    fill(s, 5, 7, 0, 9, 8, 1, STONE); fill(s, 6, 6, 2, 8, 7, 2, SCALE)                       # neck
    for z in (3, 4, 5): both(s, 3, 2, z, PALE); both(s, 4, 2, z, PALE)         # paws beside the altar
    both(s, 3, 3, 3, STONE); both(s, 4, 3, 3, STONE); both(s, 3, 3, 4, f"{STONE}:stairs_north"); both(s, 4, 3, 4, f"{STONE}:stairs_north")
    both(s, 4, 3, 2, STONE); both(s, 3, 3, 2, STONE); both(s, 4, 4, 2, f"{STONE}:stairs_north"); both(s, 3, 2, 2, STONE)
    both(s, 3, 2, 6, "diorite:slab"); both(s, 4, 2, 6, "diorite:slab")           # claws


def head(s):
    fill(s, 5, 9, 1, 9, 11, 3, STONE)                                             # skull
    fill(s, 6, 9, 0, 8, 11, 0, STONE)
    fill(s, 6, 10, 4, 8, 10, 6, PALE)                                            # snout
    for x in (6, 7, 8): s[x, 11, 4] = f"{STONE}:stairs_north"
    fill(s, 6, 11, 3, 8, 11, 3, PALE)
    both(s, 6, 11, 6, "gilded_blackstone")                                          # nostrils
    s[7, 11, 5] = f"{STONE}:slab"
    fill(s, 6, 9, 2, 8, 9, 3, EMBER)                                              # throat
    fill(s, 6, 8, 2, 8, 8, 2, STONE)
    fill(s, 6, 7, 3, 8, 7, 6, PALE)                                              # jaw, hanging open
    fill(s, 6, 8, 3, 8, 8, 3, STONE)
    both(s, 6, 8, 4, TOOTH)
    both(s, 6, 8, 6, TOOTH); both(s, 6, 9, 5, TOOTH); s[7, 9, 6] = TOOTH
    both(s, 5, 10, 3, EMBER)                                                      # eyes under heavy brows
    both(s, 5, 11, 3, GILT); both(s, 5, 11, 4, f"{STONE}:stairs_east_top"); both(s, 4, 11, 3, f"{STONE}:stairs_east_top"); both(s, 4, 11, 2, GILT)
    both(s, 5, 9, 4, f"{PALE}"); both(s, 5, 8, 3, f"{STONE}:stairs_east_top"); both(s, 5, 9, 3, f"{STONE}:stairs_north_top")
    both(s, 4, 9, 2, f"{STONE}:stairs_east_top"); both(s, 4, 10, 2, STONE); both(s, 4, 10, 1, STONE)


def crown(s):
    """Five horns, tallest in the middle. Only the tips are gold, so they catch the light and are not a gold mine."""
    fill(s, 5, 12, 1, 9, 12, 2, GILT)
    s[7, 13, 2] = f"{GILT}"
    fill(s, 7, 13, 1, 7, 14, 1, GILT); fill(s, 7, 15, 1, 7, 16, 1, GOLD)
    both(s, 5, 13, 1, GILT); both(s, 5, 14, 1, GOLD); both(s, 5, 13, 0, f"{GILT}")
    both(s, 4, 11, 1, GILT); both(s, 3, 12, 1, GILT); both(s, 4, 12, 1, GILT); both(s, 3, 13, 1, GOLD)


TOP = {1: 11, 2: 13, 3: 14, 4: 13, 5: 12, 6: 11, 7: 10, 8: 10, 9: 9, 10: 8, 11: 7, 12: 6}
FINGERS = (3, 7, 12)


def wings(s):
    for y, x in ((7, 3), (8, 2), (9, 2), (10, 1)):                                # the arm, from shoulder to wrist
        both(s, x, y, 1, STONE); both(s, x, y, 0, STONE if y < 9 else f"{STONE}:slab")
    for z, top in TOP.items():
        both(s, 1, top, z, STONE)
        both(s, 1, top + 1, z, f"{STONE}:slab" if TOP.get(z + 1, 0) == top else f"{STONE}:stairs_north" if z > 3 else f"{STONE}:stairs_south")
        if z in FINGERS:
            for y in range(2, top): both(s, 1, y, z, BONE)
            continue
        low = {1: 4, 2: 6}[min(min(abs(z - f) for f in FINGERS), 2)]              # scalloped, so there is a way out under it
        for y in range(low, top): both(s, 1, y, z, "orange_terracotta" if y > low + 1 else "orange_stained_glass:pane_z")
    both(s, 1, 15, 3, GILT); both(s, 1, 16, 3, GOLD); both(s, 1, 14, 2, f"{STONE}:stairs_south")      # thumb claws
    for z in FINGERS: both(s, 2, 2, z, "diorite:slab")


def back(s):
    """Seen from behind: rows of scales with a gilded spine down the middle."""
    fill(s, 4, 1, 0, 10, 1, 0, STONE)
    for y in range(2, 9):
        for x in range(4 if y < 7 else 5, 11 if y < 7 else 10): s[x, y, 0] = f"{STONE}:stairs_south" if (x + y) % 2 else STONE
    for y in range(2, 12): s[7, y, 0] = GILT if y % 2 else STONE
    for y in (3, 6, 9): s[7, y, 0] = "diorite"


def overgrown(s):
    for p in ((3, 1, 11), (12, 1, 4), (2, 1, 6), (10, 1, 12), (4, 6, 0), (9, 8, 0), (8, 11, 0), (13, 7, 11), (1, 9, 8)): s[p] = "amber_moss"
    for x, z in ((3, 12), (11, 12)): s[x, 2, z] = f"{STONE}:wall"; s[x, 3, z] = "lantern:post"
    s[7, 2, 3] = "barrel_top"                                                     # stands in for the chest


def dragon_sanctum():
    s = {}
    ground(s); body(s); wings(s); head(s); crown(s); back(s); overgrown(s)
    return s


def export(scene):
    lines = [f"{x} {y} {z} {b}" for (x, y, z), b in sorted(scene.items()) if b != "barrel_top"]
    PLAN.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
    print(f"{PLAN.relative_to(ROOT)}: {len(lines)} blocks")


def picture(scene, lib, turn, k=2):
    im = pb.draw(scene, lib, k=k, turn=turn)
    sky = Image.new("RGBA", im.size, (44, 62, 58, 255)); sky.alpha_composite(im)
    return sky


def front(scene, lib, k=2):
    """Straight on from the south, the way a player walks up. Farther blocks are darker."""
    n, high = 16 * k, max(y for _, y, _ in scene) + 1
    out = np.zeros((high * n, SIZE * n, 3), float); out[:] = (44, 62, 58)
    for (x, y, z), b in sorted(scene.items(), key=lambda i: i[0][2]):
        name, _, shape = b.partition(":")
        tex = np.array(Image.fromarray(lib.texture(lib.pair(name)[1])).resize((n, n), 0), float)
        shade = 1 if name in GLOW else .55 + .45 * z / 14
        for x0, y0, z0, x1, y1, z1 in ([(0, 0, 0, 1, 1, 1)] if shape == "cross" else sorted(pb.boxes(shape or "cube"), key=lambda q: q[5])):
            a, c, t, d = round(x0 * n), round(x1 * n), round((1 - y1) * n), round((1 - y0) * n)
            part = tex[t:d, a:c]; alpha = part[..., 3:] / 255
            spot = out[(high - 1 - y) * n + t:(high - 1 - y) * n + d, x * n + a:x * n + c]
            spot[:] = part[..., :3] * alpha * shade * (.85 + .15 * z1) + spot * (1 - alpha)
    return Image.fromarray(out.clip(0, 255).astype(np.uint8))


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--export", action="store_true", help="write the building for the mod instead of the pictures")
    scene = dragon_sanctum()
    if p.parse_args().export: return export(scene)
    lib = library(); PICTURES.mkdir(parents=True, exist_ok=True)
    views = [picture(scene, lib, t) for t in range(4)]
    w, h = max(v.width for v in views), max(v.height for v in views)
    sheet = Image.new("RGB", (2 * w, 2 * h), (44, 62, 58))
    for i, v in enumerate(views): sheet.paste(v.convert("RGB"), (i % 2 * w + (w - v.width) // 2, i // 2 * h + h - v.height))
    sheet.save(PICTURES / "dragon-sanctum-4-angles.png")
    front(scene, lib, 3).save(PICTURES / "dragon-sanctum-front.png")
    print(len(scene), "blocks; top", max(y for _, y, _ in scene), sheet.size)


if __name__ == "__main__": main()
