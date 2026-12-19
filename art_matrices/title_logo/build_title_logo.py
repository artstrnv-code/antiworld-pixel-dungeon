"""Refresh the APD title banner with a deterministic pixel palette.

The original bitmap and dimensions are preserved.  Only the two title crops
and their companion glow crops are touched; boss/game-over banners remain
byte-for-byte in place.
"""

from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageFilter

ROOT = Path(__file__).resolve().parents[2]
TARGET = ROOT / "core/src/main/assets/interfaces/banners.png"
OUT = ROOT / "art_matrices/title_logo"
OUT.mkdir(parents=True, exist_ok=True)
BACKUP = OUT / "source_banners.png"

if not BACKUP.exists():
    BACKUP.write_bytes(TARGET.read_bytes())

image = Image.open(TARGET).convert("RGBA")


def recolor_title(box):
    crop = image.crop(box)
    pixels = crop.load()
    for y in range(crop.height):
        for x in range(crop.width):
            r, g, b, a = pixels[x, y]
            if a == 0:
                continue
            luminance = (r * 30 + g * 59 + b * 11) / 100
            # Dark outline, cool steel body, and a warm ivory highlight.
            if luminance < 45:
                color = (29, 47, 55)
            elif luminance < 115:
                t = (luminance - 45) / 70
                color = tuple(int(a0 + (b0 - a0) * t) for a0, b0 in zip((45, 80, 84), (115, 153, 154)))
            else:
                t = min(1.0, (luminance - 115) / 140)
                color = tuple(int(a0 + (b0 - a0) * t) for a0, b0 in zip((155, 181, 177), (240, 245, 220)))
            pixels[x, y] = (*color, a)
    image.paste(crop, box)
    return crop


def make_glow(box, title_crop):
    # A restrained green/cyan aura matches the two APD flames in the menu.
    alpha = title_crop.getchannel("A").filter(ImageFilter.GaussianBlur(2.2))
    alpha = alpha.point(lambda value: min(105, int(value * 0.62)))
    glow = Image.new("RGBA", title_crop.size, (54, 222, 125, 0))
    glow.putalpha(alpha)
    image.paste(glow, box, glow)


land = recolor_title((0, 100, 240, 157))
port = recolor_title((0, 0, 139, 100))
make_glow((240, 100, 480, 157), land)
make_glow((139, 0, 278, 100), port)
image.save(TARGET)

(OUT / "title_logo.palette.txt").write_text(
    "outline=(29,47,55)\nsteel=(45,80,84)->(155,181,177)\nhighlight=(240,245,220)\nglow=(54,222,125), alpha<=105\n",
    encoding="utf-8",
)
print(TARGET)
