#!/usr/bin/env python3
"""Render the V8 journal badge matrices into the badge atlas.

IDs 128..139 are already reserved by ``Badges.java``.  The script updates
only those 12 16x16 cells and keeps the existing badge IDs and frames intact.
"""
from pathlib import Path
import sys

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
from v8_matrix_data import BADGE_MATRICES, BADGE_PALETTE  # noqa: E402

ATLAS = ROOT / "core/src/main/assets/interfaces/badges.png"
BASE = 128
COLS = 8


def render(matrix: list[str]) -> Image.Image:
    if len(matrix) != 16 or any(len(row) != 16 for row in matrix):
        raise ValueError("Badge matrices must be 16x16")
    if any(pixel not in BADGE_PALETTE for row in matrix for pixel in row):
        raise ValueError("Badge matrix contains an unknown palette symbol")
    tile = Image.new("RGBA", (16, 16))
    tile.putdata([BADGE_PALETTE[pixel] for row in matrix for pixel in row])
    return tile


image = Image.open(ATLAS).convert("RGBA")
for index, matrix in enumerate(BADGE_MATRICES):
    atlas_index = BASE + index
    x = (atlas_index % COLS) * 16
    y = (atlas_index // COLS) * 16
    tile = render(matrix)
    # Replace the complete 16x16 cell so stale atlas pixels cannot survive
    # outside a newly authored matrix.
    image.paste(tile, (x, y))
image.save(ATLAS)
print(f"patched {len(BADGE_MATRICES)} journal badge matrices in {ATLAS}")
