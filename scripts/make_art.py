#!/usr/bin/env python3
"""Rebuild the Hearth and Cocoa Mug textures and the icon from the pixel grids below.

Every grid is 16x16, placed pixel by pixel at Minecraft's native resolution. The icon is the lit Hearth
front scaled with nearest neighbour on a flat dusk-blue field: 400x400 for the stores and the mod list.

Usage: scripts/make_art.py
"""

from __future__ import annotations

from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/hearthcomfort"

PALETTE = {
    ".": None,
    "M": (62, 62, 60),  # mortar
    "L": (150, 150, 146),  # stone highlight
    "S": (120, 120, 116),  # stone
    "D": (96, 96, 94),  # stone shade
    "k": (30, 27, 27),  # soot
    "c": (52, 46, 44),  # firebox back wall
    "a": (122, 112, 104),  # ash
    "b": (104, 72, 40),  # log
    "j": (150, 108, 62),  # log highlight
    "n": (70, 48, 28),  # log shade
    "r": (150, 52, 20),  # flame edge
    "o": (214, 112, 24),  # flame
    "y": (240, 176, 40),  # flame core
    "w": (255, 238, 150),  # flame heart
    # mug
    "O": (60, 38, 28),  # mug outline
    "W": (232, 224, 208),  # ceramic
    "H": (190, 178, 160),  # ceramic shade
    "C": (110, 62, 36),  # cocoa
    "E": (140, 86, 52),  # cocoa light
    "m": (250, 246, 240),  # marshmallow
    "R": (200, 80, 60),  # band
    "t": (205, 205, 210),  # steam
}

ICON_BACKGROUND = (48, 62, 82)  # dusk blue, one flat colour

COURSE_A = ["M" * 16, "L" * 7 + "M" + "L" * 7 + "M", "SSSSSSDM" + "SSSSSSDM", "SSDSSSDM" + "SSSSSDSM"]
COURSE_B = ["M" * 16, "LLLM" + "L" * 7 + "M" + "LLLL", "SSDM" + "SSSSSSS" + "M" + "SSDS", "SSSM" + "SDSSSDS" + "M" + "SSDS"]
SIDE = COURSE_A + COURSE_B + COURSE_A + COURSE_B

TOP = (
    ["DDDDDDDDDDDDDDDD"]
    + ["DSSSSSSSSSSSSSSD", "DSSLSSSSSSSSSSSD", "DSSSSSSSSSDSSSSD", "DSSSSLSSSSSSSSSD"]
    + ["DSSSSSSSSSSSSLSD", "DSDSSSSSSSSSSSSD", "DSSSSSSSLSSSSSSD", "DSSSSSSSSSSSSDSD"]
    + ["DSSSLSSSSSSSSSSD", "DSSSSSSSDSSSSSSD", "DSLSSSSSSSSSLSSD", "DSSSSSSSSSSSSSSD"]
    + ["DSSSSSDSSSSSSSSD", "DSSSSSSSSSSSSSSD", "DDDDDDDDDDDDDDDD"]
)

# Rows 3 to 14 of the firebox opening: 10 columns between 3 stone columns on each side.
ARCH = {3: (5, 6), 4: (4, 8), 5: (3, 10)}
FIREBOX_BACK = {y: "kcccccccck" for y in range(6, 14)}
FIREBOX_BACK[14] = "kaaaaaaaak"

LOGS = {12: "kcbjjjjbck", 13: "knbbbbbbnk", 14: "kbjjbbjjbk"}
FLAME = {
    6: "kccccrccck",
    7: "kcccrorcck",
    8: "kccroyorck",
    9: "kcrooyyork",
    10: "kroyywyyok",
    11: "kroywwyork",
    12: "kobjjjjbok",
    13: "knbbbbbbnk",
    14: "kbjjbbjjbk",
}


def front(contents: dict[int, str]) -> list[str]:
    rows = [list(r) for r in SIDE]
    for y in range(3, 15):
        if y in ARCH:
            start, width = ARCH[y]
            for x in range(start, start + width):
                rows[y][x] = "k"
        else:
            body = contents.get(y, FIREBOX_BACK[y])
            for i, key in enumerate(body):
                rows[y][3 + i] = key
    return ["".join(r) for r in rows]


FRONT_EMPTY = front({})
FRONT_LOGS = front(LOGS)
FRONT_LIT = front(FLAME)

MUG = [
    "................",
    ".....t...t......",
    "......t...t.....",
    ".....t...t......",
    "................",
    "..OOOOOOOOOO....",
    "..OEmCmmCmEO....",
    "..OWWWWWWWWO.OOO",
    "..OWWWWWWWWOO..O",
    "..OWRRRRRRWO...O",
    "..OWWWWWWWWOO..O",
    "..OHWWWWWWHO.OO.",
    "..OHHHHHHHHO....",
    "...OOOOOOOO.....",
    "................",
    "................",
]


def image(grid: list[str]) -> Image.Image:
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        assert len(row) == 16, f"row {y} has {len(row)} columns: {row}"
        for x, key in enumerate(row):
            colour = PALETTE[key]
            if colour is not None:
                out.putpixel((x, y), (*colour, 255))
    return out


def icon() -> Image.Image:
    """The lit Hearth front on a plain dusk-blue field, every sprite pixel 20x20."""
    canvas = Image.new("RGBA", (40, 40), (*ICON_BACKGROUND, 255))
    sprite = image(FRONT_LIT).resize((32, 32), Image.Resampling.NEAREST)
    canvas.alpha_composite(sprite, (4, 4))
    return canvas.convert("RGB").resize((400, 400), Image.Resampling.NEAREST)


def main() -> int:
    assert len(SIDE) == 16 and len(TOP) == 16 and len(MUG) == 16
    block = ASSETS / "textures/block"
    block.mkdir(parents=True, exist_ok=True)
    (ASSETS / "textures/item").mkdir(parents=True, exist_ok=True)
    image(SIDE).save(block / "hearth_side.png")
    image(TOP).save(block / "hearth_top.png")
    image(FRONT_EMPTY).save(block / "hearth_front_empty.png")
    image(FRONT_LOGS).save(block / "hearth_front_logs.png")
    image(FRONT_LIT).save(block / "hearth_front_lit.png")
    image(MUG).save(ASSETS / "textures/item/cocoa_mug.png")
    big = icon()
    (ROOT / "media").mkdir(parents=True, exist_ok=True)
    big.save(ROOT / "media/icon-400.png", optimize=True)
    big.save(ASSETS / "icon.png", optimize=True)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
