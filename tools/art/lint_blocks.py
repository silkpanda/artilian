"""Check the Dark Sky textures the mod ships. Exits 1 if one is broken.

    python tools/art/lint_blocks.py --asset storm-ground      # one group from make_dark_sky_art.GROUPS
    python tools/art/lint_blocks.py                           # all of them
"""

import argparse
import json
import sys
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402

SIZE = {"storm_clouds": (256, 256), "lightning_bolts": (256, 128), "glowing_rain": (64, 256), "red_rain": (64, 256), "cloud_face": (128, 128)}
CUTOUT = {"boltwood_leaves", "boltwood_sapling", "bone_bloom", "rain_reed"}       # the game draws these with holes, never half see-through
TILES = {"storm_turf_top": "xy", "thunderstone": "xy", "thundercloud": "xy", "boltwood_planks": "xy", "boltwood_leaves": "xy", "storm_turf_side": "x",
         "boltwood_log": "y", "storm_clouds": "xy", "black_pool": "xy", "blood_pool": "xy"}
MIN_COLORS = 5


def seam(a, axis):
    """How much bigger the jump across the edge is than the usual jump between neighboring rows or columns."""
    v = a[..., :3].astype(float) * (a[..., 3:] / 255)
    jump = np.abs(v - np.roll(v, 1, axis)).mean(axis=(1 - axis, 2))
    return jump[0] / max(1.0, jump[2:-1].max())                 # not the two next to the edge: a line painted along it raises those too


def problems(folder, name, base):
    path = base / folder / f"{name}.png"
    if not path.exists(): return [f"{name}: missing"]
    a, bad = np.array(Image.open(path).convert("RGBA")), []
    h, w = a.shape[:2]
    frames = 1
    if name in art.ANIMATED:
        meta = path.with_name(path.name + ".mcmeta")
        if h % w or h == w: bad.append(f"{name}: {w}x{h} is not a strip of square frames")
        if not meta.exists() or "animation" not in json.loads(meta.read_text(encoding="utf-8")): bad.append(f"{name}: no animation file, the game would squash the frames")
        frames = h // w
    want = SIZE.get(name, (8, 8) if folder == "particle" else (16, 16 * frames))
    if (w, h) != want: bad.append(f"{name}: {w}x{h}, should be {want[0]}x{want[1]}")
    if folder == "block":
        colors = len(np.unique(a[a[..., 3] > 0][:, :3], axis=0))
        if colors < MIN_COLORS: bad.append(f"{name}: only {colors} colors, looks flat")
    if name in CUTOUT and set(np.unique(a[..., 3])) != {0, 255}: bad.append(f"{name}: needs fully clear and fully solid pixels, nothing between")
    for way in TILES.get(name, ""):
        s = seam(a, 1 if way == "x" else 0)
        if s > 1.35: bad.append(f"{name}: visible seam along {way}, {s:.1f}x its other steps")
    return bad


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--asset", choices=sorted(art.GROUPS))
    p.add_argument("--draft", action="store_true", help="check the drafts instead of what the mod ships")
    a = p.parse_args()
    names = art.GROUPS[a.asset] if a.asset else [n for g in art.GROUPS.values() for n in g]
    folder = {n: f for f, makers in art.TEXTURES.items() for n in makers}
    bad = [b for n in names for b in problems(folder[n], n, art.DRAFT if a.draft else art.SHIP)]
    print("\n".join(bad) if bad else f"{len(names)} textures fine")
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
