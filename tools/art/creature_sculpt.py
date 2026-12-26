"""Sculpt a creature out of rounded forms and build it in Blockbench.

A form is a row of ovals along a line (a loft). Each oval becomes a few nested boxes, so the outline steps round instead of square, and
the paint is worked out from the form itself, so light and fur run across the boxes without a break. Fur, ears and other thin parts are
flat sheets with a curved outline cut out of the texture, like the mod's armor.

The model is built and exported by Blockbench, through the asset pipeline's client. Coordinates are Blockbench's: y up, -z forward,
rotations right-handed (positive x leans the top back and lowers the tail, positive z lifts the +x side).
"""

import base64
import io
import json
import math
import os
import shutil
import sys
import tempfile
from pathlib import Path

import numpy as np
from PIL import Image

sys.path.insert(0, str(Path(__file__).parent))
import make_dark_sky_art as art  # noqa: E402

PX = 2                                          # texture pixels per model unit
FACES = ("north", "south", "east", "west", "up", "down")


def half(v): return round(v * PX) / PX


def plain(v):
    """Blockbench writes the numbers in an animation as text. Turn them back into numbers."""
    if isinstance(v, dict): return {k: plain(x) if k != "format_version" else x for k, x in v.items()}
    if isinstance(v, list): return [plain(x) for x in v]
    try: return float(v) if isinstance(v, str) else v
    except ValueError: return v


class Sculpt:
    def __init__(self, name, sheet=512):
        self.name, self.sheet, self.groups, self.cubes, self.lofts, self.clips, self.feet = name, sheet, [], [], 0, [], {}
        self.fur = art.noise(128, 5, 1, (6, 1))

    def bone(self, name, parent, pivot, rot=(0, 0, 0)):
        self.groups.append({"op": "add_group", "name": name, "origin": list(pivot), "rotation": list(rot)} | ({"parent": parent} if parent else {}))

    def box(self, bone, lo, hi, paint, rot=None, pivot=None, skip=()):
        """paint(points, face) returns a color for every texel, given where it sits on the model."""
        self.cubes.append({"bone": bone, "lo": lo, "hi": hi, "paint": paint, "rot": rot, "pivot": pivot, "skip": set(skip)})

    def loft(self, bone, axis, rows, ramp, step=2.5, light=0.0, soft=.34, detail=1.0, extra=None, fine=False):
        """rows: (t, center 1, center 2, radius 1, radius 2) along axis "z" (centers x, y) or "y" (centers x, z)."""
        rows = np.array(sorted(rows), float)
        t = rows[:, 0]
        def at(q):                                                                      # smooth between the given ovals
            i = int(np.clip(np.searchsorted(t, q) - 1, 0, len(t) - 2))
            k = np.clip((q - t[i]) / (t[i + 1] - t[i]), 0, 1)
            k = k if len(t) == 2 else k * k * (3 - 2 * k) * .5 + k * .5
            return rows[i, 1:] * (1 - k) + rows[i + 1, 1:] * k
        colors = np.array(ramp, np.uint8)

        def paint(p, face):
            along, a, b = (p[..., 2], p[..., 0], p[..., 1]) if axis == "z" else (p[..., 1], p[..., 0], p[..., 2])
            c = np.array([at(q) for q in along.ravel()]).reshape(*along.shape, 4)
            da, db = (a - c[..., 0]) / np.maximum(c[..., 2], .5), (b - c[..., 1]) / np.maximum(c[..., 3], .5)
            size = np.maximum(np.hypot(da, db), .01)
            turn = np.arctan2(db, da)
            up = db / size if axis == "z" else -.35 * db / size + .5 * (along - t[0]) / (t[-1] - t[0]) - .1
            grain = self.fur[(along * PX + 64).astype(int) % 128, (turn / math.tau * np.maximum(16, 10 * c[..., 2])).astype(int) % 128]
            v = .5 + light + soft * up + (grain - .5) * .42 * detail
            if extra: v = v + extra(p)
            out = np.full((*v.shape, 4), 255, np.uint8)
            out[..., :3] = colors[np.clip((v * len(colors)).astype(int), 0, len(colors) - 1)]
            return out

        self.lofts += 1
        e = .015 * (self.lofts * 4 % 11)                                                       # so two forms never share a surface and flicker
        n = max(1, round((t[-1] - t[0]) / step))
        cuts = [half(q) for q in np.linspace(t[0], t[-1], n + 1)]
        shells = []
        for q0, q1 in zip(cuts, cuts[1:], strict=False):
            if q1 <= q0: continue
            c1, c2, r1, r2 = at((q0 + q1) / 2)
            big = max(r1, r2)
            angles = (45,) if big < 1.4 else (28, 62) if big < 4.4 else (15, 35, 55, 75) if fine else (20, 45, 70)
            boxes = []
            for deg in angles:
                w, h = max(.5, half(r1 * math.cos(math.radians(deg)) * 1.06)), max(.5, half(r2 * math.sin(math.radians(deg)) * 1.06))
                b = (half(c1 - w), half(c1 + w), half(c2 - h), half(c2 + h))
                if b not in boxes and b[1] > b[0] and b[3] > b[2]: boxes.append(b)
            shells.append((q0, q1, boxes))
        inside = lambda b, others: any(o[0] <= b[0] and o[1] >= b[1] and o[2] <= b[2] and o[3] >= b[3] for o in others)
        for i, (q0, q1, boxes) in enumerate(shells):
            before, after = shells[i - 1][2] if i else [], shells[i + 1][2] if i + 1 < len(shells) else []
            for b in boxes:
                if axis == "z": lo, hi, ends = (b[0], b[2], q0), (b[1], b[3], q1), ("north", "south")
                else: lo, hi, ends = (b[0], q0, b[2]), (b[1], q1, b[3]), ("down", "up")
                self.box(bone, [v - e for v in lo], [v + e for v in hi], paint, skip=[f for f, o in zip(ends, (before, after), strict=True) if inside(b, o)])

    def horn(self, bone, points, wide, ramp, deep=1.3, parts=5):
        """A curved, tapering horn along three points (base, bend, tip). Each piece is turned to follow the curve and overlaps the last."""
        a, b, c = (np.array(q, float) for q in points)
        curve = [a * (1 - k) ** 2 + 2 * b * k * (1 - k) + c * k * k for k in np.linspace(0, 1, parts + 1)]
        colors = np.array(ramp, np.uint8)
        for i, (p0, p1) in enumerate(zip(curve, curve[1:], strict=False)):
            way = (p1 - p0) / np.linalg.norm(p1 - p0)
            long, r = np.linalg.norm(p1 - p0) * 1.18, max(.27, wide * (1 - (i + .2) / parts) ** .85)       # the preview draws anything thinner as a flat sheet
            mid = (p0 + p1) / 2

            def paint(p, face, i=i, mid=mid, long=long):
                k = (i + (p[..., 1] - mid[1]) / long + .5) / parts
                grain = self.fur[(p[..., 1] * 3 + 64).astype(int) % 128, ((p[..., 0] + p[..., 2]) * 5 + 64).astype(int) % 128]
                v = .22 + .7 * k + (grain - .5) * .3 - {"south": .12, "down": .2}.get(face, 0)
                out = np.full((*k.shape, 4), 255, np.uint8)
                out[..., :3] = colors[np.clip((v * len(colors)).astype(int), 0, len(colors) - 1)]
                return out
            turn = (math.degrees(math.asin(way[2])), 0, math.degrees(math.atan2(-way[0], way[1])))
            size = np.array((r, long / 2, r * deep))
            self.box(bone, mid - size, mid + size, paint, turn, mid, ("down",) if i else ())

    def tube(self, bone, points, radii, ramps, parts=4, light=0.0, detail=.6):
        """A round limb along a curve of three points. radii are spread evenly along it. ramps: one ramp, or [(up to this far along, ramp)]."""
        a, b, c = (np.array(q, float) for q in points)
        curve = [a * (1 - k) ** 2 + 2 * b * k * (1 - k) + c * k * k for k in np.linspace(0, 1, parts + 1)]
        bands = ramps if isinstance(ramps[0][1], list) else [(1.01, ramps)]
        for i, (p0, p1) in enumerate(zip(curve, curve[1:], strict=False)):
            way, long = (p1 - p0) / np.linalg.norm(p1 - p0), np.linalg.norm(p1 - p0)
            r = max(.36, float(np.interp((i + .5) / parts, np.linspace(0, 1, len(radii)), radii)))
            ax, az = math.asin(way[2]), math.atan2(-way[0], way[1])
            mid, reach = (p0 + p1) / 2, long / 2 + r * .3

            def paint(p, face, i=i, mid=mid, long=long, ax=ax, az=az):
                x, y, z = (p[..., k] - mid[k] for k in range(3))
                size = np.maximum(np.hypot(x, z), .01)
                up = (math.sin(az) * x - math.cos(az) * math.sin(ax) * z) / size             # how far this side faces the sky
                k = np.clip((i + y / long + .5) / parts, 0, 1)
                grain = self.fur[((y + i * long) * 3 + 64).astype(int) % 128, (np.arctan2(z, x) * 4 + 64).astype(int) % 128]
                v = .46 + light + .32 * up + (grain - .5) * .4 * detail
                out = np.full((*k.shape, 4), 255, np.uint8)
                done = np.zeros(k.shape, bool)
                for end, ramp in bands:
                    here = (k <= end) & ~done; done |= here
                    out[here, :3] = np.array(ramp, np.uint8)[np.clip((v[here] * len(ramp)).astype(int), 0, len(ramp) - 1)]
                return out
            turn = (math.degrees(ax), 0, math.degrees(az))
            for deg in (45,) if r < .8 else (28, 62):
                size = np.array((r * math.cos(math.radians(deg)) * 1.08, reach, r * math.sin(math.radians(deg)) * 1.08))
                self.box(bone, mid - size, mid + size, paint, turn, mid)

    def orb(self, bone, x, y, z, r, ramp, rim, pupil=.45, slit=False, glint=True):
        """A round, bulging eye that faces forward and glows. The dark rim does not glow. Without a glint it looks dead."""
        colors, edge, x, y = np.array(ramp, np.uint8), np.array(rim, np.uint8), half(x), half(y)

        def paint(p, face):
            a, b = (p[..., 0] - x) / r, (p[..., 1] - y) / r
            d = np.hypot(a, b)
            out = np.full((*d.shape, 4), 255, np.uint8)
            out[..., :3] = colors[np.clip(((.72 + .3 * b - .25 * d) * len(colors)).astype(int), 1, len(colors) - 1)]
            hole = (np.abs(a) < .22) & (np.abs(b) < .8) if slit else d < pupil
            out[hole, :3] = (6, 6, 8)
            shine = (np.hypot(a + .34, b - .38) < max(.2, .36 / r)) & glint
            out[shine, :3] = (255, 255, 250)
            dark = (d > 1.04) | ((face != "north") & (p[..., 2] > z - .2 * r ** .5))
            out[dark, :3] = edge
            return out, ~dark & (~hole | shine)
        seen = [set(), set()]
        for depth, size in ((0, 1.22), (.35 * r ** .5, 1), (.62 * r ** .5, .74)):
            for i, deg in enumerate((45,) if r * size < 1 else (28, 62, 45)):                    # each a hair in front of the last, so they never flicker
                w, h = (max(.5, half(r * size * k(math.radians(deg)) * (1 if deg == 45 else 1.06))) for k in (math.cos, math.sin))
                while w in seen[0]: w -= .03                                                      # sides on the same plane would flicker
                while h in seen[1]: h -= .03
                seen[0].add(w); seen[1].add(h)
                self.box(bone, (x - w, y - h, z - depth - i * .06), (x + w, y + h, z + 2.4), paint, skip=("south",))

    def puff(self, bone, x, y, z, r, ramp, flat=.85, step=2.6, **look):
        """A round billow of cloud."""
        self.loft(bone, "y", [(y + k * r * flat, x, z, r * w, r * w) for k, w in ((-1, .42), (-.6, .82), (0, 1), (.6, .82), (1, .42))], ramp, step=step, **look)

    def bolt(self, bone, points, widths, ramp, deep=.45):
        """A jagged streak of lightning through the points. All of it glows, whitest down the middle."""
        colors = np.array(ramp, np.uint8)
        for i, (p0, p1) in enumerate(zip(points, points[1:], strict=False)):
            p0, p1 = np.array(p0, float), np.array(p1, float)
            long = np.linalg.norm(p1 - p0); way, mid, r = (p1 - p0) / long, (p0 + p1) / 2, max(.3, widths[i])

            def paint(p, face, mid=mid, r=r):
                k = 1 - np.abs(p[..., 0] - mid[0]) / r
                out = np.full((*k.shape, 4), 255, np.uint8)
                out[..., :3] = colors[np.clip(((.3 + .95 * k) * len(colors)).astype(int), 0, len(colors) - 1)]
                return out, np.ones(k.shape, bool)
            size = np.array((r, long / 2 + r * .55, max(.27, r * deep) + i * .02))
            self.box(bone, mid - size, mid + size, paint, (math.degrees(math.asin(way[2])), 0, math.degrees(math.atan2(-way[0], way[1]))), mid)

    def both(self, fn):
        """Call fn(side name, sign) for each side."""
        for side, s in (("left", 1), ("right", -1)): fn(side, s)

    def sheet_xy(self, bone, x, y, z, w, h, draw, rot=None, pivot=None):
        """A flat sheet facing forward. draw(columns, rows) returns its picture, see-through where the outline is cut away."""
        w, h = half(w), half(h)
        pic = draw(round(w * PX), round(h * PX))
        self.box(bone, (x - w / 2, y, z), (x + w / 2, y + h, z), pic, rot, pivot, ("east", "west", "up", "down"))

    def paint(self):
        """Lay every face out on the sheet and paint it. Returns the picture, the glow layer, and each cube's faces."""
        jobs = []
        for n, c in enumerate(self.cubes):
            w, h, d = (b - a for a, b in zip(c["lo"], c["hi"], strict=True))
            for f in FACES:
                if f in c["skip"]: continue
                fw, fh = {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}[f]
                jobs.append((max(1, round(fh * PX)), max(1, round(fw * PX)), n, f))
        tex, glow = (np.zeros((self.sheet, self.sheet, 4), np.uint8) for _ in range(2))
        faces = [{} for _ in self.cubes]
        x = y = shelf = 0
        for ph, pw, n, f in sorted(jobs, key=lambda j: (-j[0], -j[1], j[2])):
            c = self.cubes[n]
            if not callable(c["paint"]) and f == "south":                          # the back of a sheet is its front, turned over
                u1, v1, u2, v2 = faces[n]["north"]
                faces[n]["south"] = [u2, v1, u1, v2]
                continue
            if x + pw > self.sheet: x, y, shelf = 0, y + shelf, 0
            if y + ph > self.sheet: raise ValueError(f"{self.name} needs a sheet larger than {self.sheet}")
            shelf = max(shelf, ph)
            faces[n][f] = [x, y, x + pw, y + ph]
            if callable(c["paint"]):
                (x0, y0, z0), (x1, y1, z1) = c["lo"], c["hi"]
                v, u = np.mgrid[:ph, :pw]
                u, v = (u + .5) / pw, (v + .5) / ph
                p = {"north": (x1 + (x0 - x1) * u, y1 + (y0 - y1) * v, z0 + 0 * u), "south": (x0 + (x1 - x0) * u, y1 + (y0 - y1) * v, z1 + 0 * u),
                     "east": (x1 + 0 * u, y1 + (y0 - y1) * v, z1 + (z0 - z1) * u), "west": (x0 + 0 * u, y1 + (y0 - y1) * v, z0 + (z1 - z0) * u),
                     "up": (x0 + (x1 - x0) * u, y1 + 0 * u, z0 + (z1 - z0) * v), "down": (x0 + (x1 - x0) * u, y0 + 0 * u, z1 + (z0 - z1) * v)}[f]
                got = c["paint"](np.stack(p, -1), f)
            else: got = c["paint"]
            if isinstance(got, tuple):                                                   # (picture, which pixels glow)
                got, lit = got
                g = got.copy(); g[~lit] = 0
                glow[y:y + ph, x:x + pw] = g
            tex[y:y + ph, x:x + pw] = got
            x += pw
        self.used = (y + shelf) / self.sheet
        return Image.fromarray(tex), Image.fromarray(glow), faces

    def build(self, out):
        """Build it in Blockbench. Writes the .bbmodel, the exported geometry, the texture and the glow layer. Returns what Blockbench says about it."""
        pipeline = Path(os.environ.get("ASSET_PIPELINE", Path(__file__).resolve().parents[3] / "asset-pipeline"))
        sys.path.insert(0, str(pipeline / "src"))
        from asset_pipeline.bbmodel import Blockbench
        tex, glow, faces = self.paint()
        data = io.BytesIO(); tex.save(data, "PNG")
        ops = [{"op": "add_texture", "name": f"{self.name}.png", "source": "data:image/png;base64," + base64.b64encode(data.getvalue()).decode(),
                "width": self.sheet, "height": self.sheet}] + self.groups
        for n, c in enumerate(self.cubes):
            op = {"op": "add_cube", "name": f"{c['bone']}_{n}", "from": [round(float(v), 4) for v in c["lo"]], "to": [round(float(v), 4) for v in c["hi"]], "parent": c["bone"], "box_uv": False,
                  "faces": {f: {"uv": faces[n][f], "texture": 0} if f in faces[n] else {"texture": None} for f in FACES}}
            if c["rot"]: op |= {"rotation": [round(float(v), 3) for v in c["rot"]], "origin": [round(float(v), 4) for v in c["pivot"]]}
            ops.append(op)
        for *_, moves in self.clips: ops += moves
        out.mkdir(parents=True, exist_ok=True)
        with tempfile.TemporaryDirectory(ignore_cleanup_errors=True) as d, Blockbench(d) as bb:
            bb.call("bbmodel_create", file="m.bbmodel", format="geckolib_model", name=self.name, box_uv=False, resolution={"width": self.sheet, "height": self.sheet})
            for i in range(0, len(ops), 400): bb.call("bbmodel_edit", file="m.bbmodel", operations=ops[i:i + 400])        # it takes 500 at most
            bb.call("bbmodel_export_bedrock_geometry", file="m.bbmodel", output="m.geo.json", identifier=f"geometry.{self.name}")
            report = bb.call("bbmodel_validate", file="m.bbmodel")
            if self.clips:
                bb.call("bbmodel_export_bedrock_animation", file="m.bbmodel", output="m.animation.json")
                report["moves"] = bb.call("bbmodel_validate_animations", file="m.bbmodel")
                moves = plain(json.loads((Path(d) / "m.animation.json").read_text(encoding="utf-8")))
                (out / f"{self.name}.animation.json").write_text(json.dumps(moves) + "\n", encoding="utf-8", newline="\n")
            shutil.copy(Path(d) / "m.bbmodel", out / f"{self.name}.bbmodel")
            geo = json.loads((Path(d) / "m.geo.json").read_text(encoding="utf-8"))
        (out / f"{self.name}.geo.json").write_text(json.dumps(geo) + "\n", encoding="utf-8", newline="\n")
        tex.save(out / f"{self.name}.png"); glow.save(out / f"{self.name}_glowmask.png")
        return geo, tex, glow, report


def locks(ramp, count, seed, bend=0.0):
    """Curved, pointed locks of fur for a sheet, roots at the bottom."""
    colors = np.array(ramp, np.uint8)

    def draw(w, h):
        rng, out = np.random.default_rng(seed), np.zeros((h, w, 4), np.uint8)
        for i in rng.permutation(count):
            root, tall = (i + .5) / count * w, h * rng.uniform(.72, 1)
            wide, sway = w / count * .95, (bend + rng.uniform(-.25, .25)) * w * .4
            for y in range(round(tall)):
                t = y / tall
                mid, r = root + sway * t * t, max(.5, wide * (1 - t ** 1.7) * (.8 + .5 * math.sin(t * 3)))
                for x in range(max(0, round(mid - r)), min(w, round(mid + r))):
                    side = (x + .5 - mid) / r
                    v = .16 + .5 * t - .2 * side + .16 * ((x + i) % 3 == 0) - .3 * (abs(side) > .8)
                    out[h - 1 - y, x] = (*colors[int(np.clip(v * len(colors), 0, len(colors) - 1))], 255)
        return out
    return draw


def hand(m, bone, wrist, way, face, size, ramp, claw, long=6.0, curl=.6, thumb=1, spread=.5):
    """An open hand. way is where the fingers point, face is where the palm looks. thumb is which side the thumb is on."""
    w, way, face = (np.array(v, float) for v in (wrist, way, face))
    way /= np.linalg.norm(way); out = np.cross(face, way); out /= np.linalg.norm(out); face = np.cross(way, out)
    m.tube(bone, (w - way * .5 * size, w + way * 1.4 * size, w + way * 3 * size), (.8 * size, 1.2 * size, 1.25 * size), ramp, 3)
    for i, k in enumerate((-1.5, -.5, .5, 1.5)):
        base, reach = w + way * 2.8 * size + out * k * .75 * size, (long * (.84, 1, .97, .8)[i]) * size
        joint, tip = base + way * reach * .5 + out * k * spread * size - face * .6 * size, base + way * reach + out * k * spread * 1.7 * size + face * curl * size
        m.tube(bone, (base, joint, tip), (.52 * size, .5 * size, .4 * size), ramp, 3)
        m.horn(bone, (tip - way * .3 * size, tip + way * 1.2 * size + face * .2 * size, tip + way * 2.2 * size + face * (.4 + curl) * size), .42 * size, claw, 1, 3 if size > 1.4 else 2)
    t = w + way * 1.2 * size + out * thumb * 1.1 * size
    m.tube(bone, (t, t + out * thumb * 1.6 * size + way * 1.2 * size, t + out * thumb * 1.8 * size + way * 3.4 * size + face * .5 * size), (.5 * size, .5 * size, .36 * size), ramp, 3)


def hanging(ramp, count, seed, bend=0.0):
    """Locks that hang down instead of standing up: hair, rags, feathers."""
    draw = locks(ramp, count, seed, bend)
    return lambda w, h: draw(w, h)[::-1]
