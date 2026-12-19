#!/usr/bin/env python3
"""Render the 18 V8 Tarot sprites from editable pixel matrices.

The source matrices live in ``tools/v8_matrix_data.py``.  This script only
patches the reserved item-atlas cells 2000..2017 and leaves every other item
sprite byte-for-byte untouched.
"""
from pathlib import Path
import sys

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))
from v8_matrix_data import TAROT_MATRICES, TAROT_PALETTE  # noqa: E402

ATLAS = ROOT / "core/src/main/assets/sprites/items.png"
BASE = 2000


def render(matrix: list[str]) -> Image.Image:
    if len(matrix) != 16 or any(len(row) != 16 for row in matrix):
        raise ValueError("Tarot matrices must be 16x16")
    if any(pixel not in TAROT_PALETTE for row in matrix for pixel in row):
        raise ValueError("Tarot matrix contains an unknown palette symbol")
    tile = Image.new("RGBA", (16, 16))
    tile.putdata([TAROT_PALETTE[pixel] for row in matrix for pixel in row])
    return tile


image = Image.open(ATLAS).convert("RGBA")
for index, matrix in enumerate(TAROT_MATRICES):
    atlas_index = BASE + index
    x = (atlas_index % 16) * 16
    y = (atlas_index // 16) * 16
    tile = render(matrix)
    # Replace the complete 16x16 cell. Using the tile as a mask would leave
    # old opaque pixels in the new matrix's transparent border.
    image.paste(tile, (x, y))
image.save(ATLAS)
print(f"patched {len(TAROT_MATRICES)} Tarot matrices in {ATLAS}")
