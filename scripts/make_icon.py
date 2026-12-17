#!/usr/bin/env python3
"""Rebuild the mod icon from the hand-drawn 16x16 pixel grid below.

The grid is scaled up with nearest neighbour: 400x400 for the store and README, 128x128 for the mod
list.

Usage: scripts/make_icon.py
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent

PALETTE = {
    ".": (56, 40, 30),  # background: dark spruce brown
    "r": (150, 52, 20),  # flame edge
    "o": (214, 112, 24),  # flame
    "y": (240, 176, 40),  # flame core
    "w": (255, 238, 150),  # flame heart
    "d": (84, 56, 34),  # log shadow
    "b": (130, 90, 52),  # log
    "l": (176, 130, 78),  # log highlight
    "s": (110, 110, 106),  # stone
}

GRID = [
    "................",
    ".......r........",
    "......ro........",
    "......roo.......",
    ".....rooyr......",
    ".....royyor.....",
    "....rooyywor....",
    "....royywwyor...",
    "....royywwyor...",
    "....rooyywor....",
    ".....roooor.....",
    "..dd..dbbd..dd..",
    ".dbld.dllbddbld.",
    "dblbbddbbbddbblb",
    ".ddddddddddddddd",
    "..ssssssssssss..",
]


def build() -> Image.Image:
    image = Image.new("RGB", (16, 16))
    for y, row in enumerate(GRID):
        assert len(row) == 16, f"row {y} has {len(row)} columns"
        for x, key in enumerate(row):
            image.putpixel((x, y), PALETTE[key])
    return image


def main() -> int:
    icon = build()
    icon.resize((400, 400), Image.Resampling.NEAREST).save(ROOT / "docs/icon.png", optimize=True)
    icon.resize((128, 128), Image.Resampling.NEAREST).save(
        ROOT / "src/main/resources/assets/hearthcomfort/icon.png", optimize=True
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
