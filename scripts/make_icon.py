#!/usr/bin/env python3
"""Rebuild the mod icon from Minecraft item and block textures.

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


def texture(jar: zipfile.ZipFile, name: str) -> Image.Image:
    data = jar.read(f"assets/minecraft/textures/{name}")
    image = Image.open(io.BytesIO(data)).convert("RGBA")
    if image.height > 16 and image.width == 16:
        image = image.crop((0, 0, 16, 16))
    return image


def tile(image: Image.Image, size: tuple[int, int]) -> Image.Image:
    width, height = size
    out = Image.new("RGBA", size)
    for y in range(0, height, image.height):
        for x in range(0, width, image.width):
            out.alpha_composite(image, (x, y))
    return out


def build(jar_path: Path) -> Image.Image:
    with zipfile.ZipFile(jar_path) as jar:
        planks = texture(jar, "block/oak_planks.png")
        carpet = texture(jar, "block/red_wool.png")
        campfire = texture(jar, "item/campfire.png")
        lantern = texture(jar, "item/lantern.png")

    canvas = tile(planks, (64, 64))
    canvas.alpha_composite(tile(carpet, (64, 64)).crop((0, 52, 64, 64)), (0, 52))
    canvas.alpha_composite(campfire.resize((48, 48), Image.Resampling.NEAREST), (8, 8))
    canvas.alpha_composite(lantern, (48, 0))
    return canvas.convert("RGB")


def main() -> int:
    jar_path = Path(sys.argv[1]) if len(sys.argv) > 1 else DEFAULT_JAR
    if not jar_path.is_file():
        print(f"Minecraft client jar not found: {jar_path}", file=sys.stderr)
        return 1
    icon = build(jar_path)
    icon.resize((256, 256), Image.Resampling.NEAREST).save(ROOT / "docs/icon.png", optimize=True)
    icon.resize((128, 128), Image.Resampling.NEAREST).save(
        ROOT / "src/main/resources/assets/hearthcomfort/icon.png", optimize=True
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
