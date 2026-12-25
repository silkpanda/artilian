"""Animate a sculpted creature. Motions are written as functions of time, and the leg joints are worked out so planted feet stay put.

Poses use Blockbench's coordinates (see creature_sculpt.py): for a leg, positive x swings the foot forward; for a head, positive x looks up;
for a tail, positive x lowers it; positive y turns to the creature's right. Rotations are added to the bone's resting rotation.
"""

import math

import numpy as np

TAU = math.tau


def sin(t): return math.sin(TAU * t)
def cos(t): return math.cos(TAU * t)


def keys(t, *points):
    """A value that eases from point to point. points are (time, value), times from 0 to 1."""
    for (t0, v0), (t1, v1) in zip(points, points[1:], strict=False):
        if t <= t1:
            k = max(0, (t - t0) / (t1 - t0)); k = k * k * (3 - 2 * k)
            return v0 + (v1 - v0) * k
    return points[-1][1]


def turn(x, y, z):
    cx, sx, cy, sy, cz, sz = (f(math.radians(a)) for a in (x, y, z) for f in (math.cos, math.sin))
    return np.array(((cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx), (sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx), (-sy, cy * sx, cy * cx)))


def angles(m):
    """The three turns that make up a rotation matrix. The opposite of turn."""
    return [math.degrees(math.atan2(m[2, 1], m[2, 2])), math.degrees(math.asin(max(-1, min(1, -m[2, 0])))), math.degrees(math.atan2(m[1, 0], m[0, 0]))]


def swing(a, b):
    """The shortest turn that takes direction a to direction b, as a matrix."""
    a, b = (np.array(v, float) / np.linalg.norm(v) for v in (a, b))
    v, c = np.cross(a, b), float(a @ b)
    k = np.array(((0, -v[2], v[1]), (v[2], 0, -v[0]), (-v[1], v[0], 0)))
    return np.eye(3) + k + k @ k / max(1 + c, 1e-6)


class Pose:
    """One moment. rot and pos map a bone to three numbers. Bones the creature does not have are ignored, so two forms can share a motion."""

    def __init__(self, m):
        self.m, self.rot, self.pos, self.size = m, {}, {}, {}
        self.rest = {g["name"]: g for g in m.groups}

    def set(self, bone, rot=None, pos=None, size=None):
        """Add to a bone's turn and shift. size stretches it, and everything on it, from its pivot. plant does not know about size."""
        if bone not in self.rest: return
        if size is not None: self.size[bone] = [a * b for a, b in zip(self.size.get(bone, (1, 1, 1)), size, strict=True)]
        if rot is not None: self.rot[bone] = [a + b for a, b in zip(self.rot.get(bone, (0, 0, 0)), rot, strict=True)]
        if pos is not None: self.pos[bone] = [a + b for a, b in zip(self.pos.get(bone, (0, 0, 0)), pos, strict=True)]

    def where(self, bone, point):
        """Where a point that rides on a bone ends up."""
        p = np.array(point, float)
        while bone:
            g = self.rest[bone]
            o = np.array(g["origin"], float)
            p = turn(*(a + b for a, b in zip(g["rotation"], self.rot.get(bone, (0, 0, 0)), strict=True))) @ (p - o) + o + np.array(self.pos.get(bone, (0, 0, 0)))
            bone = g.get("parent")
        return p

    def facing(self, bone):
        """How a bone is turned, all told, as a matrix."""
        out = np.eye(3)
        while bone:
            g = self.rest[bone]
            out = turn(*(a + b for a, b in zip(g["rotation"], self.rot.get(bone, (0, 0, 0)), strict=True))) @ out
            bone = g.get("parent")
        return out

    def face(self, bone, matrix):
        """Turn a bone so that, all told, it is turned like the matrix. Set its parents first."""
        g = self.rest[bone]
        self.rot[bone] = [a - b for a, b in zip(angles(self.facing(g.get("parent")).T @ matrix), g["rotation"], strict=True)]

    def aim(self, bone, along, way, seen_from=None):
        """Point a bone. along is the way it points at rest, way is where it should point, as seen from another bone (or the world)."""
        g = self.rest[bone]
        up = self.facing(g.get("parent"))
        way = up.T @ (self.facing(seen_from) if seen_from else np.eye(3)) @ np.array(way, float)
        self.rot[bone] = [a - b for a, b in zip(angles(swing(along, way)), g["rotation"], strict=True)]

    def plant(self, bone, point, target, joints, axes=(0, 1, 2)):
        """Turn the joints so that the point lands on the target. joints are (bone, "rot" or "pos", axis, starting value)."""
        def put(v):
            for (b, kind, axis, _), a in zip(joints, v, strict=True): getattr(self, kind).setdefault(b, [0, 0, 0])[axis] = a
        start = np.array([j[3] for j in joints], float)
        scale = np.array([1 if j[1] == "rot" else .05 for j in joints])                       # one unit of sliding counts like twenty degrees
        v, target = start.copy(), np.array(target, float)
        miss = None
        for _ in range(60):
            put(v); miss = (target - self.where(bone, point))[list(axes)]
            if np.linalg.norm(miss) < .01: break
            grad = np.zeros((len(axes), len(v)))
            for i in range(len(v)):
                w = v.copy(); w[i] += .5 * scale[i]; put(w)
                grad[:, i] = ((target - self.where(bone, point))[list(axes)] - miss) / -.5
            step = grad.T @ np.linalg.solve(grad @ grad.T + .002 * np.eye(len(axes)), miss)
            v = v + np.clip(step, -15, 15) * scale
        put(v)
        self.m.missed = max(getattr(self.m, "missed", 0), float(np.linalg.norm(miss)))


def step(t, stride, lift, planted=.6):
    """A walking foot: (how high, how far back). It moves back with the ground, then lifts and swings forward."""
    t %= 1
    if t < planted: return 0, stride * (t / planted - .5)
    k = (t - planted) / (1 - planted)
    return lift * math.sin(math.pi * k), stride * (.5 - k * k * (3 - 2 * k))


GRID = 40                                       # Blockbench moves every key onto a grid of this many a second


def unwind(poses, rest):
    """Keep turns continuous from key to key. The same turn can be written several ways, and a jump between two of them would whip the bone round."""
    for bone in {b: 0 for p in poses for b in p.rot}:
        last = None
        for p in poses:
            if bone not in p.rot: last = None; continue
            now = p.rot[bone]
            if last is not None and max(abs(a - b) for a, b in zip(now, last, strict=True)) > 90:
                ways = [now] + ([[now[0] + 180, 180 - now[1], now[2] + 180]] if not any(rest[bone]["rotation"]) else [])
                ways = [[v - 360 * round((v - w) / 360) for v, w in zip(way, last, strict=True)] for way in ways]
                now = p.rot[bone] = min(ways, key=lambda way: sum(abs(v - w) for v, w in zip(way, last, strict=True)))
            last = now


def clip(m, name, seconds, motion, fps, loop=True, spin=None):
    """Work out every key of one animation. motion(t, pose) fills in the pose for t from 0 to 1.

    spin is {bone: (x, y, z)}, a steady turn over the whole clip. In a loop it must end on a turn that looks the same as the start.
    """
    frames = round(seconds * fps)
    if GRID % fps or abs(seconds * fps - frames) > 1e-6: raise ValueError(f"{name}: {seconds} seconds at {fps} keys a second does not fit the grid")
    poses = []
    for i in range(frames + 1):
        t = i / frames
        p = Pose(m); motion(t % 1 if loop else t, p); poses.append((round(t * seconds, 4), p))
        for bone, turns in (spin or {}).items(): p.set(bone, [v * t for v in turns])
    unwind([p for _, p in poses], poses[0][1].rest)
    ops = [{"op": "add_animation", "name": name, "length": seconds, "loop": "loop" if loop else "once", "snapping": GRID}]
    for kind, channel, still in (("rot", "rotation", [0, 0, 0]), ("pos", "position", [0, 0, 0]), ("size", "scale", [1, 1, 1])):
        for bone in {b: 0 for _, p in poses for b in getattr(p, kind)}:
            row = [(t, [round(v, 2 if kind != "size" else 3) for v in getattr(p, kind).get(bone, still)]) for t, p in poses]
            if all(v == still for _, v in row): continue
            if all(v == row[0][1] for _, v in row): row = row[:1]
            row = [r for i, r in enumerate(row) if i in (0, len(row) - 1) or not (row[i - 1][1] == r[1] == row[i + 1][1])]      # a held value needs only its ends
            ops += [{"op": "set_keyframe", "animation": name, "bone": bone, "channel": channel, "time": t, "value": v} for t, v in row]
    m.clips.append((name, seconds, loop, ops))
