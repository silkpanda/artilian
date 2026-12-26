"""Generate the Third Realm Portal texture. Colors are placeholders until the kids pick a Phase 11 theme."""

import json
import math
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
BLOCK_TEX = ROOT / "src/main/resources/assets/artilian/textures/block"

STARLIGHT_TEAL = (56, 217, 192)
SUNSTEEL_GOLD = (255, 159, 56)
DEEP_SLATE = (43, 35, 56)
CORE_LIGHT = (255, 246, 214)
FRAMES = 8


def _mix(a, b, t):
    t = max(0.0, min(1.0, t))
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def build_third_realm_portal() -> None:
    """Two arms, one teal and one gold, winding into a bright center."""
    img = Image.new("RGBA", (16, 16 * FRAMES))
    px = img.load()
    for f in range(FRAMES):
        phase = f / FRAMES * math.tau
        for y in range(16):
            for x in range(16):
                dx, dy = (x - 7.5) / 7.5, (y - 7.5) / 7.5
                dist = math.hypot(dx, dy)
                arm = math.sin(math.atan2(dy, dx) + dist * 4.5 - phase)
                arm_color = STARLIGHT_TEAL if arm > 0 else SUNSTEEL_GOLD
                color = _mix(DEEP_SLATE, arm_color, abs(arm) * 1.15 - 0.1)
                color = _mix(CORE_LIGHT, color, dist / 0.45)
                px[x, f * 16 + y] = (*color, round(235 - 45 * min(1.0, dist)))
    img.save(BLOCK_TEX / "third_realm_portal.png")
    (BLOCK_TEX / "third_realm_portal.png.mcmeta").write_text(
        json.dumps({"animation": {"frametime": 3, "interpolate": True}}, indent=2) + "\n", encoding="utf-8"
    )


if __name__ == "__main__":
    build_third_realm_portal()
