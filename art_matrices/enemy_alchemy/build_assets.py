#!/usr/bin/env python3
"""Render the hand-authored enemy-alchemy matrices into the item atlas."""
from pathlib import Path
import json
from PIL import Image

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
DATA = json.loads((HERE / "matrices.json").read_text(encoding="utf-8"))
ATLAS = ROOT / "core/src/main/assets/sprites/items.png"

palette = {key: tuple(bytes.fromhex(value)) for key, value in DATA["palette_rgba_hex"].items()}
atlas = Image.open(ATLAS).convert("RGBA")

def render(rows):
    assert len(rows) == 16
    assert all(len(row) == 16 for row in rows)
    image = Image.new("RGBA", (16, 16))
    pixels = image.load()
    for y, row in enumerate(rows):
        for x, symbol in enumerate(row):
            pixels[x, y] = palette[symbol]
    return image

columns = 4
rows_count = (len(DATA["sprites"]) + columns - 1) // columns
preview = Image.new("RGBA", (columns * 16, rows_count * 16), palette["."])
for index, (name, rows) in enumerate(DATA["sprites"].items()):
    image = render(rows)
    slot = DATA["slots"][name]
    x = (slot % 16) * 16
    y = (slot // 16) * 16
    atlas.alpha_composite(image, (x, y))
    preview.alpha_composite(image, ((index % 4) * 16, (index // 4) * 16))

atlas.save(ATLAS)
preview.resize((512, 384), Image.Resampling.NEAREST).save(HERE / "preview.png")
