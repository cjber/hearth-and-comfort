#!/usr/bin/env python3
"""Rebuild the Hearth and Cocoa Mug textures and the icon from the pixel grids below.

Every grid is 16x16, placed pixel by pixel at Minecraft's native resolution. The icon is the lit Hearth
front scaled with nearest neighbour on a flat dusk-blue field: 400x400 for the stores and the mod list.

Usage: scripts/make_art.py
"""

from __future__ import annotations

import math
from pathlib import Path

from PIL import Image, ImageDraw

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
    """Isometric voxel Hearth block rendered directly from TOP, SIDE and FRONT_LIT."""
    vox: dict[tuple[int, int, int], tuple[int, int, int]] = {}
    em: set[tuple[int, int, int]] = set()
    for y in range(16):
        ty = 15 - y
        for x in range(16):
            for z in range(16):
                if not (x in (0, 15) or y in (0, 15) or z in (0, 15)):
                    continue
                if y == 15:
                    ch = TOP[z][x]
                elif z == 15:
                    ch = FRONT_LIT[ty][x]
                elif x == 15:
                    ch = SIDE[ty][15 - z]
                elif x == 0:
                    ch = SIDE[ty][z]
                elif z == 0:
                    ch = SIDE[ty][15 - x]
                else:
                    ch = "D"
                if z == 15 and ch in ("k", "c", "a", "b", "j", "n", "r", "o", "y", "w"):
                    if ch in ("r", "o", "y", "w"):
                        vox[(x, y, 14)] = PALETTE[ch]
                        em.add((x, y, 14))
                        vox[(x, y, 13)] = PALETTE["c"]
                    elif ch in ("b", "j", "n"):
                        vox[(x, y, 14)] = PALETTE[ch]
                        vox[(x, y, 13)] = PALETTE["n"]
                    else:
                        vox[(x, y, 13)] = PALETTE[ch]
                    continue
                vox[(x, y, z)] = PALETTE[ch]
    for y in range(1, 13):
        for x in range(2, 14):
            if (x, y, 15) in vox:
                vox[(x, y, 14)] = PALETTE["D"]
                vox[(x, y, 13)] = PALETTE["k"]

    size = 400
    xs = [p[0] for p in vox]
    ys = [p[1] for p in vox]
    zs = [p[2] for p in vox]
    cx = (min(xs) + max(xs) + 1) / 2.0
    cy = (min(ys) + max(ys) + 1) / 2.0
    cz = (min(zs) + max(zs) + 1) / 2.0
    yaw = math.radians(34.0)
    pitch = math.radians(24.0)
    cam_dir = (math.sin(yaw) * math.cos(pitch), math.sin(pitch), math.cos(yaw) * math.cos(pitch))
    ux, uy, uz = math.cos(yaw), 0.0, -math.sin(yaw)
    vx = cam_dir[1] * uz - cam_dir[2] * uy
    vy = cam_dir[2] * ux - cam_dir[0] * uz
    vz = cam_dir[0] * uy - cam_dir[1] * ux
    min_u = min_v = 1e9
    max_u = max_v = -1e9
    for x in (min(xs), max(xs) + 1):
        for y in (min(ys), max(ys) + 1):
            for z in (min(zs), max(zs) + 1):
                dx, dy, dz = x - cx, y - cy, z - cz
                pu = dx * ux + dy * uy + dz * uz
                pv = dx * vx + dy * vy + dz * vz
                min_u, max_u = min(min_u, pu), max(max_u, pu)
                min_v, max_v = min(min_v, pv), max(max_v, pv)
    span = max(max_u - min_u, max_v - min_v)
    mid_u = (min_u + max_u) / 2.0
    mid_v = (min_v + max_v) / 2.0
    scale = (size * (1.0 - 2 * 0.11)) / span
    shade = {
        (0, 1, 0): 1.04,
        (0, -1, 0): 0.52,
        (0, 0, 1): 0.90,
        (0, 0, -1): 0.68,
        (1, 0, 0): 0.72,
        (-1, 0, 0): 0.84,
    }
    faces = [
        ((0, 1, 0), [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)]),
        ((0, -1, 0), [(0, 0, 0), (0, 0, 1), (1, 0, 1), (1, 0, 0)]),
        ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)]),
        ((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
        ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
    ]
    quads = []
    for (x, y, z), col in vox.items():
        is_em = (x, y, z) in em
        for (nx, ny, nz), verts in faces:
            if nx * cam_dir[0] + ny * cam_dir[1] + nz * cam_dir[2] <= 1e-6:
                continue
            if (x + nx, y + ny, z + nz) in vox:
                continue
            pts = []
            depth_sum = 0.0
            for dx, dy, dz in verts:
                wx, wy, wz = (x + dx) - cx, (y + dy) - cy, (z + dz) - cz
                su = (wx * ux + wy * uy + wz * uz - mid_u) * scale + size / 2.0
                sv = -(wx * vx + wy * vy + wz * vz - mid_v) * scale + size / 2.0
                pts.append((su, sv))
                depth_sum += wx * cam_dir[0] + wy * cam_dir[1] + wz * cam_dir[2]
            mult = 1.0 if is_em else shade[(nx, ny, nz)]
            c = tuple(max(0, min(255, int(round(ch * mult)))) for ch in col)
            quads.append((depth_sum / 4.0, pts, c))
    quads.sort(key=lambda q: q[0])
    img = Image.new("RGB", (size, size), (38, 28, 24))
    draw = ImageDraw.Draw(img)
    for _, pts, c in quads:
        draw.polygon(pts, fill=c)
    return img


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
