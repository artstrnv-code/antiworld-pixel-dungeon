"""Build the tainted-hero selection portraits from the existing pixel art.

No generated artwork is used here.  The two portraits that already existed in
the fork are kept as-is; the remaining four are made from their existing
tainted interface icons.  Every output is reconstructed through an indexed
pixel matrix so the result stays deterministic and editable by hand.
"""

from __future__ import annotations

import json
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "core" / "src" / "main" / "assets"
OUT_DIR = ASSETS / "splashes"
MATRIX_DIR = Path(__file__).resolve().parent


# Existing portrait assets are the source of truth for warrior and mage.
# The other four heroes already have canonical 12x15/16x16 tainted icons.
SOURCES = {
    "tainted_warrior": ASSETS / "splashes" / "tainted_warrior_portrait.png",
    "tainted_mage": ASSETS / "splashes" / "tainted_mage_portrait.png",
    "tainted_rogue": ASSETS / "interfaces" / "tainted_rogue_icon.png",
    "tainted_huntress": ASSETS / "interfaces" / "tainted_huntress_icon.png",
    "tainted_duelist": ASSETS / "interfaces" / "tainted_duelist_icon.png",
    "tainted_cleric": ASSETS / "interfaces" / "tainted_cleric_icon.png",
}


def fit_icon(source: Image.Image) -> Image.Image:
    """Put a small canonical icon into the common 32x32 portrait frame.

    A two-pixel nearest-neighbour scale preserves the source's pixel blocks.
    The 12x15 icons therefore become 24x30 and receive a transparent border;
    16x16 icons become 32x32.  Existing 32x32 portraits are not resized.
    """

    source = source.convert("RGBA")
    if source.size == (32, 32):
        return source

    if source.width not in (12, 16) or source.height not in (15, 16):
        raise ValueError(f"Unexpected tainted icon size: {source.size}")

    scale = 2
    enlarged = source.resize((source.width * scale, source.height * scale), Image.Resampling.NEAREST)
    portrait = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    portrait.alpha_composite(
        enlarged,
        ((32 - enlarged.width) // 2, (32 - enlarged.height) // 2),
    )
    return portrait


def matrix_roundtrip(image: Image.Image) -> tuple[Image.Image, dict[str, str], str]:
    """Serialize and reconstruct an image without colour loss."""

    image = image.convert("RGBA")
    palette: list[tuple[int, int, int, int]] = []
    indices: list[list[int]] = []
    lookup: dict[tuple[int, int, int, int], int] = {}

    for y in range(image.height):
        row: list[int] = []
        for x in range(image.width):
            colour = image.getpixel((x, y))
            if colour not in lookup:
                lookup[colour] = len(palette)
                palette.append(colour)
            row.append(lookup[colour])
        indices.append(row)

    rebuilt = Image.new("RGBA", image.size, (0, 0, 0, 0))
    for y, row in enumerate(indices):
        for x, colour_index in enumerate(row):
            rebuilt.putpixel((x, y), palette[colour_index])

    palette_json = {
        f"{index:03X}": "#%02X%02X%02X%02X" % colour
        for index, colour in enumerate(palette)
    }
    matrix_text = "\n".join(
        " ".join(f"{colour_index:03X}" for colour_index in row)
        for row in indices
    ) + "\n"
    return rebuilt, palette_json, matrix_text


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    MATRIX_DIR.mkdir(parents=True, exist_ok=True)

    for name, source_path in SOURCES.items():
        image = fit_icon(Image.open(source_path))
        rebuilt, palette, matrix = matrix_roundtrip(image)

        # Keep the runtime asset name separate from the matrix source name.
        output_path = OUT_DIR / f"{name}_portrait.png"
        rebuilt.save(output_path)
        (MATRIX_DIR / f"{name}_portrait.palette.json").write_text(
            json.dumps(palette, indent=2) + "\n",
            encoding="utf-8",
        )
        (MATRIX_DIR / f"{name}_portrait.matrix.txt").write_text(
            matrix,
            encoding="utf-8",
        )

        print(f"built {output_path.relative_to(ROOT)} ({rebuilt.width}x{rebuilt.height})")


if __name__ == "__main__":
    main()
