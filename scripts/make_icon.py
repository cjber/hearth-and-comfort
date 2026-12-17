#!/usr/bin/env python3
"""Rebuild the mod icon: Minecraft's campfire item sprite on a flat colour.

The 16x16 sprite is read from the Minecraft client jar, placed on a flat background and scaled up
with nearest neighbour: 400x400 for the store and README, 128x128 for the mod list.

Usage: scripts/make_icon.py [path/to/minecraft-client.jar]
"""

from __future__ import annotations

import io
import sys
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_JAR = Path.home() / ".gradle/caches/fabric-loom/26.4/minecraft-client.jar"
BACKGROUND = (56, 40, 30, 255)  # dark spruce brown, flat


def build(jar_path: Path) -> Image.Image:
    with zipfile.ZipFile(jar_path) as jar:
        sprite = Image.open(io.BytesIO(jar.read("assets/minecraft/textures/item/campfire.png")))
    canvas = Image.new("RGBA", (16, 16), BACKGROUND)
    canvas.alpha_composite(sprite.convert("RGBA"))
    return canvas.convert("RGB")


def main() -> int:
    jar_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_JAR
    if not jar_path.is_file():
        print(f"Minecraft client jar not found: {jar_path}", file=sys.stderr)
        return 1
    icon = build(jar_path)
    icon.resize((400, 400), Image.Resampling.NEAREST).save(ROOT / "docs/icon.png", optimize=True)
    icon.resize((128, 128), Image.Resampling.NEAREST).save(
        ROOT / "src/main/resources/assets/hearthcomfort/icon.png", optimize=True
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
