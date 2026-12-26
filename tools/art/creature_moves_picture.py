"""Draw a creature's animations as one looping picture, from the exported geometry and animation files.

    python tools/art/creature_moves_picture.py night_lion_cub qa/reference/dark-sky/draft/14-night-lion-cub-moves.gif

story() plays clips one after another in a single view instead. make_dark_sky_enemies.py uses it.
"""

import copy
import json
import math
import sys
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).parent))
from creature_draft import OUT, scenes  # noqa: E402
from creature_motion import turn  # noqa: E402
from preview_geo import _cube_quads  # noqa: E402

FPS, SIZE = 14, 400


def load(name):
    """Every face of the resting model, grouped by bone, plus the bones, the clips and the pictures."""
    geo = json.loads((OUT / f"{name}.geo.json").read_text(encoding="utf-8"))
    clips = json.loads((OUT / f"{name}.animation.json").read_text(encoding="utf-8"))["animations"]
    tex, glow = (np.array(Image.open(OUT / f"{name}{end}.png").convert("RGBA")) for end in ("", "_glowmask"))
    bones = {b["name"]: b for b in geo["minecraft:geometry"][0]["bones"]}
    flat = copy.deepcopy(geo)
    for b in flat["minecraft:geometry"][0]["bones"]: b.pop("rotation", None); b.pop("parent", None)
    faces = [(b, *q) for b in bones for q in _cube_quads(flat, (tex.shape[1], tex.shape[0]), {b})]
    lit = np.where(glow[..., 3:] > 128, glow, tex)
    return bones, clips, faces, tex, lit, glow[..., 3] > 128


def value(track, t):
    if track is None: return np.zeros(3)
    if isinstance(track, list): return np.array(track, float)
    pick = lambda v: np.array(v if isinstance(v, list) else v.get("post", v.get("vector", v.get("pre"))), float)
    row = sorted((float(k), pick(v)) for k, v in track.items())
    ts = [k for k, _ in row]
    return np.array([np.interp(t, ts, [v[i] for _, v in row]) for i in range(3)])


def pose(bones, clip, t):
    """Where each bone is at a moment: (rotation, shift). Bedrock files turn the other way on x and z (see preview_geo.py)."""
    done = {}
    def get(name):
        if name not in done:
            b, moves = bones[name], clip.get("bones", {}).get(name, {})
            o, r = np.array(b["pivot"], float), np.array(b.get("rotation", (0, 0, 0)), float) + value(moves.get("rotation"), t)
            rot = turn(-r[0], r[1], -r[2])
            if "scale" in moves: rot = rot * value(moves["scale"], t)
            shift = o - rot @ o + value(moves.get("position"), t)
            if b.get("parent"): up, move = get(b["parent"]); rot, shift = up @ rot, up @ shift + move
            done[name] = rot, shift
        return done[name]
    for name in bones: get(name)
    return done


def frame(model, clip, t, yaw, pitch, view, size):
    """One picture. view is (middle x, middle y, scale), so the camera holds still."""
    bones, _, faces, _, tex, lit = model
    where = pose(bones, clip, t)
    a, b = math.radians(yaw), math.radians(pitch)
    cam = np.array(((1, 0, 0), (0, math.cos(b), -math.sin(b)), (0, math.sin(b), math.cos(b)))) @ np.array(((math.cos(a), 0, math.sin(a)), (0, 1, 0), (-math.sin(a), 0, math.cos(a))))
    spots = []
    for bone, pts, *look in faces:
        rot, shift = where[bone]
        p = (cam @ (rot @ np.array(pts, float).T + shift[:, None])).T
        spots.append((np.stack((size / 2 + (p[:, 0] - view[0]) * view[2], size / 2 - (p[:, 1] - view[1]) * view[2], p[:, 2]), 1), *look))
    return raster(spots, tex, lit, size)[0]


def raster(spots, tex, lit, size):
    """Paint faces, nearest on top. Each is (corners as x, y and depth on the picture, then the rest of what _cube_quads gives). Returns picture and depth."""
    out, depth = np.zeros((size, size, 4), np.uint8), np.full((size, size), 1e9)
    for p, rect, sx, sy, fu, fv, shade in spots:
        x, y = p[:, 0], p[:, 1]
        ux, uy, vx, vy = x[1] - x[0], y[1] - y[0], x[3] - x[0], y[3] - y[0]                      # every face is flat with square corners, so two edges say it all
        det = ux * vy - uy * vx
        if abs(det) < 1e-6: continue
        x0, x1, y0, y1 = max(0, int(x.min())), min(size, int(x.max()) + 2), max(0, int(y.min())), min(size, int(y.max()) + 2)
        if x0 >= x1 or y0 >= y1: continue
        px, py = np.meshgrid(np.arange(x0, x1) + .5 - x[0], np.arange(y0, y1) + .5 - y[0])
        u, v = (px * vy - py * vx) / det, (py * ux - px * uy) / det
        inside = (u >= 0) & (u < 1) & (v >= 0) & (v < 1)
        if not inside.any(): continue
        z = p[0, 2] + u * (p[1, 2] - p[0, 2]) + v * (p[3, 2] - p[0, 2])
        s, w = np.clip(1 - u if fu else u, 0, .9999), np.clip(1 - v if fv else v, 0, .9999)
        tx, ty = (((rect[0] + s * rect[2]) * sx).astype(int)).clip(0, tex.shape[1] - 1), (((rect[1] + w * rect[3]) * sy).astype(int)).clip(0, tex.shape[0] - 1)
        c = tex[ty, tx]
        see = inside & (z < depth[y0:y1, x0:x1]) & (c[..., 3] > 128)
        light = np.where(lit[ty, tx], 1, shade)[..., None]
        out[y0:y1, x0:x1][see] = np.concatenate((np.clip(c[..., :3] * light, 0, 255), c[..., 3:]), -1)[see].astype(np.uint8)
        depth[y0:y1, x0:x1][see] = z[see]
    return out, depth


def fit(model, yaw, pitch, size, room=.74):
    bones, clips, faces, *_ = model
    a, b = math.radians(yaw), math.radians(pitch)
    cam = np.array(((1, 0, 0), (0, math.cos(b), -math.sin(b)), (0, math.sin(b), math.cos(b)))) @ np.array(((math.cos(a), 0, math.sin(a)), (0, 1, 0), (-math.sin(a), 0, math.cos(a))))
    where = pose(bones, {}, 0)
    p = np.concatenate([(cam @ (where[f[0]][0] @ np.array(f[1], float).T + where[f[0]][1][:, None])).T for f in faces])
    lo, hi = p.min(0), p.max(0)
    return (lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, size * room / max(hi[0] - lo[0], hi[1] - lo[1])


def _one(job):
    name, clip, t, yaw, pitch, view, size = job
    model = _one.__dict__.setdefault(name, None) or _one.__dict__.update({name: load(name)}) or _one.__dict__[name]
    return frame(model, model[1][clip], t, yaw, pitch, view, size)


def moves(name, path):
    """All four moves at once, each looping on its own clock."""
    model = load(name)
    clips, yaw, pitch = model[1], 38, -12
    view = fit(model, yaw, pitch, SIZE)
    count = round(FPS * max(c["animation_length"] for c in clips.values()))
    jobs = []
    for i in range(count):
        for key in clips:
            long = clips[key]["animation_length"]
            t = i / FPS
            if key.endswith("walk"): t = t * long * round(count / FPS / long) / (count / FPS) % long                      # a whole number of steps, so the picture loops
            elif key.endswith("attack"): t = min(t % (count / FPS / 3), long)                                             # strike, wait, strike
            else: t = t * long / (count / FPS)
            jobs.append((name, key, t, yaw, pitch, view, SIZE))
    with ProcessPoolExecutor() as pool: shots = list(pool.map(_one, jobs, chunksize=4))
    n, pages = len(clips), []
    for i in range(count):
        page = Image.new("RGBA", (SIZE * 2 + 6, SIZE * 2 + 6), (20, 20, 24, 255)); d = ImageDraw.Draw(page)
        for k, key in enumerate(clips):
            x, y = k % 2 * (SIZE + 6), k // 2 * (SIZE + 6)
            d.rectangle([x, y, x + SIZE - 1, y + SIZE - 1], fill=(46, 49, 56))
            page.alpha_composite(Image.fromarray(shots[i * n + k]), (x, y))
            d.text((x + 14, y + 10), key.split(".")[-1].capitalize(), font=scenes.font(24), fill="white")
        pages.append(page.convert("RGB").quantize(96, dither=Image.Dither.NONE))
    pages[0].save(path, save_all=True, append_images=pages[1:], duration=round(1000 / FPS), loop=0, optimize=True)


def story(scenes_, path, yaw=30, pitch=-8, size=520, fps=16, room=.7, up=0.0, fit_to=None):
    """Clips one after another, under the storm. scenes_ is [(model name, clip's last word, how many times, caption)]."""
    models = {n: load(n) for n, *_ in scenes_}
    x, y, zoom = fit(models[fit_to or scenes_[-1][0]], yaw, pitch, size, room)
    view = x, y + up, zoom                                                    # up leaves more sky over the creature
    jobs, words = [], []
    for name, move, times, caption in scenes_:
        key = next(k for k in models[name][1] if k.endswith("." + move)); long = models[name][1][key]["animation_length"]
        count = max(2, round(long * times * fps))
        for i in range(count): jobs.append((name, key, i / count * long * times % long, yaw, pitch, view, size)); words.append(caption)
    with ProcessPoolExecutor() as pool: shots = list(pool.map(_one, jobs, chunksize=4))
    back = scenes.fog(scenes.sky(size, size, bolts=(), rain=0, face=None), strength=.6).convert("RGBA")
    seen = np.concatenate([s[s[..., 3] > 0][::7] for s in shots[::3]] + [np.full((400, 4), 255, np.uint8)])                      # most of the colors go to the creature, not the sky
    colors = Image.new("P", (1, 1))
    pick = lambda pixels, n: Image.fromarray(pixels[None, :, :3].copy()).quantize(n, method=Image.Quantize.MAXCOVERAGE).getpalette()[:n * 3]
    colors.putpalette((pick(seen, 208) + pick(np.array(back).reshape(-1, 4)[::5], 44)))
    pages = []
    for shot, caption in zip(shots, words, strict=True):
        page = back.copy(); page.alpha_composite(Image.fromarray(shot))
        ImageDraw.Draw(page).text((16, 12), caption, font=scenes.font(26), fill="white")
        pages.append(page.convert("RGB").quantize(palette=colors, dither=Image.Dither.NONE))
    pages[0].save(path, save_all=True, append_images=pages[1:], duration=round(1000 / fps), loop=0, optimize=True)


if __name__ == "__main__": moves(sys.argv[1], sys.argv[2])
