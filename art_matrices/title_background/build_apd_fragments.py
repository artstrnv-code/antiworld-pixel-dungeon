"""Build APD-specific title-screen debris from existing dungeon tiles.

No generated art is used here.  Each 96x96 fragment is a masked crop of an
actual APD environment sheet, with a small dark edge so the pieces read as
floating chunks rather than as another full background.  The descriptor
matrix below is kept next to the generated PNG for easy review.
"""

from __future__ import annotations

from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "core/src/main/assets"
OUT = ROOT / "art_matrices/title_background"
OUT.mkdir(parents=True, exist_ok=True)
TARGET = ASSETS / "splashes/title/apd_fragments.png"

# (environment sheet, crop origin, rotation, palette multiplier)
FRAGMENTS = [
    ("tiles_frozen_sewers.png", (0, 0), -7, 0.72),
    ("tiles_city.png", (64, 16), 8, 0.70),
    ("tiles_server_room.png", (96, 0), -12, 0.76),
    ("tiles_wish_forge.png", (32, 48), 5, 0.78),
    ("tiles_shadow_zone.png", (0, 64), -9, 0.74),
    ("tiles_paradise.png", (80, 16), 11, 0.68),
    ("tiles_caves_gnoll.png", (48, 48), -5, 0.76),
    ("tiles_prison.png", (96, 16), 6, 0.74),
    ("tiles_gehenna.png", (16, 48), -10, 0.76),
    ("tiles_frozen_sewers.png", (112, 80), 9, 0.70),
    ("tiles_server_room.png", (16, 96), -6, 0.76),
    ("tiles_wish_forge.png", (112, 0), 12, 0.78),
]


def mask_for(size=(96, 96), inset=5):
    mask = Image.new("L", size, 0)
    draw = ImageDraw.Draw(mask)
    # A chunky, slightly asymmetrical stone/metal shard silhouette.
    points = [(inset + 8, inset), (size[0] - inset - 16, inset + 3),
              (size[0] - inset, inset + 18), (size[0] - inset - 5, size[1] - inset - 12),
              (size[0] - inset - 22, size[1] - inset), (inset + 3, size[1] - inset - 6),
              (inset, inset + 24)]
    draw.polygon(points, fill=220)
    # Remove two corners to make the frame less like a rectangle.
    draw.polygon([(inset, inset), (inset + 22, inset), (inset, inset + 18)], fill=0)
    draw.polygon([(size[0] - inset, size[1] - inset),
                  (size[0] - inset - 19, size[1] - inset),
                  (size[0] - inset, size[1] - inset - 18)], fill=0)
    return mask.filter(ImageFilter.GaussianBlur(0.35))


def make_fragment(filename, origin, angle, brightness, index):
    source = Image.open(ASSETS / "environment" / filename).convert("RGBA")
    x, y = origin
    crop = source.crop((x, y, x + 96, y + 96))
    # Darken and desaturate a little: the fragments must stay behind the logo.
    r, g, b, a = crop.split()
    crop = Image.merge("RGBA", tuple(channel.point(lambda p: int(p * brightness))
                                      for channel in (r, g, b)) + (a,))
    mask = mask_for()
    crop.putalpha(Image.composite(crop.getchannel("A"), Image.new("L", crop.size, 0), mask))
    edge = mask.filter(ImageFilter.MaxFilter(5))
    outline = Image.new("RGBA", crop.size, (16, 23, 30, 0))
    outline.putalpha(edge.point(lambda p: int(p * 0.35)))
    result = Image.alpha_composite(outline, crop)
    result = result.rotate(angle, resample=Image.Resampling.BICUBIC, expand=False)
    return result


sheet = Image.new("RGBA", (96 * 4, 96 * 3), (0, 0, 0, 0))
for index, fragment in enumerate(FRAGMENTS):
    image = make_fragment(*fragment, index)
    sheet.paste(image, ((index % 4) * 96, (index // 4) * 96), image)
sheet.save(TARGET)

(OUT / "apd_fragments.matrix.txt").write_text(
    "# 4x3 sheet; each cell is a 96x96 masked crop from an APD environment sheet\n"
    + "\n".join(" | ".join(f"{i:02d}:{name}" for i, (name, *_rest) in enumerate(FRAGMENTS[row * 4:row * 4 + 4]))
                 for row in range(3))
    + "\n", encoding="utf-8")
(OUT / "apd_fragments.palette.txt").write_text(
    "brightness=0.68..0.78\noutline=(16,23,30,0.35)\nmask=asymmetric_stone_shard\n",
    encoding="utf-8")
print(TARGET)
