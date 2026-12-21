#!/usr/bin/env python3
"""Generate 3 animated 16x16 RGBA particle sprite sets for Adventures in Artilian (Phase 9 Stage 4)."""

from __future__ import annotations

import math
import pathlib
from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parents[2]
PARTICLE_TEX_DIR = ROOT / "src" / "main" / "resources" / "assets" / "artilian" / "textures" / "particle"


def _blend_pixel(img: Image.Image, x: int, y: int, rgba: tuple[int, int, int, int]) -> None:
    if not (0 <= x < 16 and 0 <= y < 16):
        return
    br, bg, bb, ba = img.getpixel((x, y))
    sr, sg, sb, sa = rgba
    if sa == 0:
        return
    a_s = sa / 255.0
    a_b = ba / 255.0
    out_a = a_s + a_b * (1.0 - a_s)
    if out_a <= 1e-6:
        return
    r = int(round((sr * a_s + br * a_b * (1.0 - a_s)) / out_a))
    g = int(round((sg * a_s + bg * a_b * (1.0 - a_s)) / out_a))
    b = int(round((sb * a_s + bb * a_b * (1.0 - a_s)) / out_a))
    img.putpixel((x, y), (r, g, b, int(round(out_a * 255))))


def _make_starlight_spark(frame: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    scales = [1.0, 0.78, 0.55]
    alpha_scales = [1.0, 0.85, 0.60]
    s = scales[frame]
    asc = alpha_scales[frame]
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            dx = abs(x - cx)
            dy = abs(y - cy)
            dist = math.hypot(dx, dy)
            star = (dx + 0.6) * (dy + 0.6)
            if dist <= 6.2 * s:
                glow = max(0.0, 1.0 - dist / (6.2 * s))
                if dist <= 1.6 * s:
                    col = (240, 250, 255, int(245 * asc))
                elif star <= 4.5 * s and (dx <= 1.5 or dy <= 1.5 or dist <= 3.2 * s):
                    col = (71, 184, 255, int(225 * glow * asc + 40 * asc))
                else:
                    col = (156, 92, 255, int(135 * (glow ** 1.5) * asc))
                _blend_pixel(img, x, y, col)
    return img


def _make_frost_petal(frame: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    rot_angles = [0.0, math.pi / 12.0, math.pi / 6.0]
    alpha_scales = [1.0, 0.86, 0.62]
    rot = rot_angles[frame]
    asc = alpha_scales[frame]
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            dx = x - cx
            dy = y - cy
            dist = math.hypot(dx, dy)
            if dist > 6.5:
                continue
            ang = math.atan2(dy, dx) + rot
            petal = abs(math.cos(3.0 * ang))
            if dist <= 1.4:
                _blend_pixel(img, x, y, (224, 247, 255, int(245 * asc)))
            elif petal > 0.72 and dist <= 6.0:
                fade = max(0.0, 1.0 - dist / 6.4)
                _blend_pixel(img, x, y, (125, 211, 252, int(220 * fade * asc + 35 * asc)))
            elif dist <= 4.2:
                fade = max(0.0, 1.0 - dist / 4.5)
                _blend_pixel(img, x, y, (56, 189, 248, int(105 * fade * asc)))
    return img


def _make_trophy_glint(frame: int) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    scales = [0.75, 1.0, 0.60]
    alpha_scales = [0.88, 1.0, 0.65]
    s = scales[frame]
    asc = alpha_scales[frame]
    cx, cy = 7.5, 7.5
    for y in range(16):
        for x in range(16):
            dx = abs(x - cx)
            dy = abs(y - cy)
            manhattan = dx + dy
            if manhattan <= 6.5 * s:
                glow = max(0.0, 1.0 - manhattan / (6.8 * s))
                if manhattan <= 1.6 * s:
                    col = (255, 248, 220, int(250 * asc))
                elif manhattan <= 3.6 * s:
                    col = (255, 206, 69, int(225 * glow * asc + 45 * asc))
                else:
                    col = (255, 159, 56, int(145 * glow * asc))
                _blend_pixel(img, x, y, col)
    return img


def main() -> int:
    PARTICLE_TEX_DIR.mkdir(parents=True, exist_ok=True)
    for frame in range(3):
        _make_starlight_spark(frame).save(PARTICLE_TEX_DIR / f"starlight_spark_{frame}.png")
        _make_frost_petal(frame).save(PARTICLE_TEX_DIR / f"frost_petal_{frame}.png")
        _make_trophy_glint(frame).save(PARTICLE_TEX_DIR / f"trophy_glint_{frame}.png")
    print("Generated 9 particle textures in", PARTICLE_TEX_DIR)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
