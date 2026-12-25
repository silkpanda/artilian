"""Draw blocks and whole landmarks from their textures, without starting Minecraft.

A scene is {(x, y, z): "block"} or {(x, y, z): "block:shape"}. x is east, y is up, z is south.
Shapes: cube, slab, slab_top, stairs_<way> (the high side faces that way), stairs_<way>_top, wall, post, cross, pane_x, pane_z, layer, pool (a full block of liquid, a little lower than the ground), fence
(joins its neighbors like the game's own fences), grave (a headstone facing south), grave_x (facing east).
The camera is above, at one of four corners: turn=0 looks from the south-east.
"""

from functools import lru_cache
from pathlib import Path

import numpy as np
from PIL import Image, ImageFilter

HALF = {"north": (0, .5, 0, 1, 1, .5), "south": (0, .5, .5, 1, 1, 1), "west": (0, .5, 0, .5, 1, 1), "east": (.5, .5, 0, 1, 1, 1)}
TURNS = ["north", "east", "south", "west"]


def boxes(shape):
    if shape == "cube": return [(0, 0, 0, 1, 1, 1)]
    if shape == "slab": return [(0, 0, 0, 1, .5, 1)]
    if shape == "slab_top": return [(0, .5, 0, 1, 1, 1)]
    if shape == "layer": return [(0, 0, 0, 1, .125, 1)]
    if shape == "pool": return [(0, 0, 0, 1, .875, 1)]
    if shape == "wall": return [(.25, 0, .25, .75, 1, .75)]
    if shape == "post": return [(.4, 0, .4, .6, 1, .6)]
    if shape.startswith("fence"):
        arms = {"e": (.6, .42, .42, 1, .62, .58), "s": (.42, .42, .6, .58, .62, 1), "w": (0, .42, .42, .4, .62, .58), "n": (.42, .42, 0, .58, .62, .4)}
        return [(.38, 0, .38, .62, 1, .62)] + [arms[a] for a in shape[5:].strip("_")]
    if shape == "grave": return [(.1, 0, .38, .9, .85, .64), (.22, .85, .38, .78, 1, .64)]
    if shape == "grave_x": return [(.38, 0, .1, .64, .85, .9), (.38, .85, .22, .64, 1, .78)]
    if shape == "pane_x": return [(0, 0, .44, 1, 1, .56)]
    if shape == "pane_z": return [(.44, 0, 0, .56, 1, 1)]
    if shape.startswith("stairs_"):
        way, top = shape.split("_")[1], shape.endswith("_top")
        x0, y0, z0, x1, y1, z1 = HALF[way]
        return [(x0, 0, z0, x1, .5, z1), (0, .5, 0, 1, 1, 1)] if top else [(0, 0, 0, 1, .5, 1), HALF[way]]
    raise ValueError(f"Unknown shape {shape}")


class Blocks:
    """Finds textures by block name. faces: {block: (top, side)}; anything else uses one texture all round."""

    def __init__(self, folders, faces=None, glow=(), frame=0):
        self.folders, self.faces, self.glow, self.frame = [Path(f) for f in folders], faces or {}, set(glow), frame

    @lru_cache(maxsize=None)
    def texture(self, name):
        for f in self.folders:
            if (f / f"{name}.png").exists():
                im = Image.open(f / f"{name}.png").convert("RGBA")
                w = im.width
                return np.array(im.crop((0, self.frame % (im.height // w) * w, w, (self.frame % (im.height // w) + 1) * w)))
        raise FileNotFoundError(f"No texture {name}.png in {', '.join(map(str, self.folders))}")

    def pair(self, block): return self.faces.get(block, (block, block))


LIGHT = {"top": 1.0, "right": .80, "left": .62}            # the three sides you see, brightest on top


def _sprite(lib, block, shape, k, clay):
    """One block as a picture: 32k wide, plus its glow. One block is 16k across each way and 18k tall."""
    W, HH, V = 16 * k, 8 * k, 18 * k
    canvas = np.zeros((2 * HH + V, 2 * W, 4), float)
    yy, xx = np.mgrid[: canvas.shape[0], : canvas.shape[1]] + 0.5
    top_t, side_t = (lib.texture(t) for t in lib.pair(block))
    south_t, east_t = (side_t, top_t) if shape == "grave" else (top_t, side_t) if shape == "grave_x" else (side_t, side_t)      # a headstone is written on in front only

    def paint(tex, u, v, inside, light):
        n = tex.shape[0]
        ui, vi = np.clip((u * n).astype(int), 0, n - 1), np.clip((v * n).astype(int), 0, n - 1)
        px = tex[vi, ui].astype(float)
        if clay: px[..., :3] = (225, 220, 214)
        px[..., :3] *= 1 if block in lib.glow and not clay else light
        a = np.where(inside, px[..., 3:] [..., 0] / 255, 0)[..., None]
        canvas[..., :3] = px[..., :3] * a + canvas[..., :3] * (1 - a)
        canvas[..., 3:] = np.maximum(canvas[..., 3:], a * 255)

    # screen x = W + (x - z) W, screen y = V + (x + z) HH - y V
    if shape == "cross":
        s, v = (xx - W * .3) / (W * 1.4), (yy - HH) / V
        paint(side_t, s, v, (s >= 0) & (s < 1) & (v >= 0) & (v < 1), .95)
        return canvas
    for x0, y0, z0, x1, y1, z1 in sorted(boxes(shape), key=lambda b: sum(b)):
        diff, total = (xx - W) / W, (yy - V + y1 * V) / HH                                  # top
        x, z = (total + diff) / 2, (total - diff) / 2
        paint(top_t, x, z, (x >= x0) & (x < x1) & (z >= z0) & (z < z1), LIGHT["top"])
        x = z1 + diff; y = (V + (x + z1) * HH - yy) / V                                     # the side facing south
        paint(south_t, x, 1 - y, (x >= x0) & (x < x1) & (y >= y0) & (y < y1), LIGHT["left"])
        z = x1 - diff; y = (V + (x1 + z) * HH - yy) / V                                     # the side facing east
        paint(east_t, 1 - z, 1 - y, (z >= z0) & (z < z1) & (y >= y0) & (y < y1), LIGHT["right"])
    return canvas


def turned(scene, turn):
    """Rotate the scene a quarter turn at a time, so any corner can face the camera."""
    for _ in range(turn % 4):
        far = max(x for x, _, _ in scene)
        new = {}
        for (x, y, z), b in scene.items():
            name, _, shape = b.partition(":")
            if shape.startswith("stairs_"):
                bits = shape.split("_"); bits[1] = TURNS[(TURNS.index(bits[1]) - 1) % 4]; shape = "_".join(bits)
            elif shape.startswith("pane_"): shape = "pane_z" if shape == "pane_x" else "pane_x"
            elif shape.startswith("grave"): shape = "grave_x" if shape == "grave" else "grave"
            new[z, y, far - x] = f"{name}:{shape}" if shape else name
        scene = new
    return scene


def draw(scene, lib, k=1, turn=0, clay=False, bloom=True, pad=24):
    """Returns the scene as a picture with a transparent background."""
    scene = turned(scene, turn)
    joins = lambda p: p in scene and (":" not in scene[p] or scene[p].endswith(":fence") or scene[p].endswith(":wall"))
    ways = {"e": (1, 0, 0), "s": (0, 0, 1), "w": (-1, 0, 0), "n": (0, 0, -1)}
    scene = {(x, y, z): b + "_" + "".join(w for w, (dx, dy, dz) in ways.items() if joins((x + dx, y + dy, z + dz))) if b.endswith(":fence") else b
             for (x, y, z), b in scene.items()}
    see_through = lambda b: ":" in b or lib.texture(lib.pair(b)[1])[..., 3].min() < 255
    solid = {p for p, b in scene.items() if not see_through(b)}
    W, HH, V = 16 * k, 8 * k, 18 * k
    at = {(x, y, z): ((x - z) * W, (x + z) * HH - y * V) for x, y, z in scene}
    x0, y0 = min(p[0] for p in at.values()) - pad, min(p[1] for p in at.values()) - pad
    size = (max(p[0] for p in at.values()) - x0 + 2 * W + pad, max(p[1] for p in at.values()) - y0 + 2 * HH + V + pad)
    out, light, made = Image.new("RGBA", size), Image.new("RGBA", size), {}
    for (x, y, z), b in sorted(scene.items(), key=lambda i: (sum(i[0]), i[0][1])):
        if {(x + 1, y, z), (x, y + 1, z), (x, y, z + 1)} <= solid: continue                  # nothing of it shows
        name, _, shape = b.partition(":")
        if b not in made: made[b] = Image.fromarray(_sprite(lib, name, shape or "cube", k, clay).round().astype(np.uint8))
        spot = (at[x, y, z][0] - x0, at[x, y, z][1] - y0)
        out.alpha_composite(made[b], spot)
        if name in lib.glow: light.alpha_composite(made[b], spot)
        else: light.paste((0, 0, 0, 0), spot, made[b].getchannel("A").point(lambda v: 255 if v > 127 else 0))
    if clay or not bloom: return out
    halo = np.array(light.filter(ImageFilter.GaussianBlur(9 * k)), float)
    base = np.array(out, float)
    add = halo[..., :3] * halo[..., 3:] / 255 * .75
    base[..., :3] = np.minimum(255, base[..., :3] + add * (base[..., 3:] > 0))
    return Image.fromarray(base.astype(np.uint8))
