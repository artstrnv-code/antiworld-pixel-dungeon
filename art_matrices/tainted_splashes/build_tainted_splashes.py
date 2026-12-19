"""Build full-screen tainted hero splash art from project-owned sources.

Each hero uses a reviewed imagegen concept stored in ``concepts/``.  The
concepts are resized, palette-cleaned and exported as editable indexed
matrices here.  The deterministic colour-transform code remains available as
a fallback for future heroes without a dedicated concept.
"""

from __future__ import annotations

import colorsys
import json
import math
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "core" / "src" / "main" / "assets"
OUT_DIR = ASSETS / "splashes"
MATRIX_DIR = Path(__file__).resolve().parent
CONCEPT_DIR = MATRIX_DIR / "concepts"

CONCEPT_SOURCES = {
    "warrior": CONCEPT_DIR / "tainted_warrior_concept.png",
    "mage": CONCEPT_DIR / "tainted_mage_concept.png",
    "rogue": CONCEPT_DIR / "tainted_rogue_concept.png",
    "huntress": CONCEPT_DIR / "tainted_huntress_concept.png",
    "duelist": CONCEPT_DIR / "tainted_duelist_concept.png",
    "cleric": CONCEPT_DIR / "tainted_cleric_concept.png",
}


# All values are intentionally explicit so the tainted palette can be edited
# without touching the image-processing code.
TAINTS = {
    "warrior": {
        "hue_shift": 0.64,
        "saturation": 1.15,
        "value": 0.76,
        "tint": [55, 20, 82],
        "tint_strength": 0.20,
        "vignette": 0.22,
    },
    "mage": {
        "hue_shift": 0.84,
        "saturation": 1.35,
        "value": 0.74,
        "tint": [35, 8, 65],
        "tint_strength": 0.18,
        "vignette": 0.24,
    },
    "rogue": {
        "hue_shift": 0.78,
        "saturation": 1.25,
        "value": 0.72,
        "tint": [28, 5, 55],
        "tint_strength": 0.20,
        "vignette": 0.20,
    },
    "huntress": {
        "hue_shift": 0.66,
        "saturation": 1.28,
        "value": 0.72,
        "tint": [18, 48, 40],
        "tint_strength": 0.18,
        "vignette": 0.20,
    },
    "duelist": {
        "hue_shift": 0.88,
        "saturation": 1.28,
        "value": 0.75,
        "tint": [58, 8, 62],
        "tint_strength": 0.18,
        "vignette": 0.20,
    },
    "cleric": {
        "hue_shift": 0.78,
        "saturation": 1.22,
        "value": 0.72,
        "tint": [42, 8, 56],
        "tint_strength": 0.22,
        "vignette": 0.22,
    },
}


def transform_pixel(
    red: int,
    green: int,
    blue: int,
    x: int,
    y: int,
    width: int,
    height: int,
    config: dict,
) -> tuple[int, int, int]:
    """Transform one RGB matrix cell without introducing random noise."""

    hue, saturation, value = colorsys.rgb_to_hsv(
        red / 255.0,
        green / 255.0,
        blue / 255.0,
    )

    # Keep near-black pixels stable so silhouettes and deep shadows remain
    # readable after the hue shift.
    if value > 0.035:
        hue = (hue + config["hue_shift"]) % 1.0
        saturation = min(1.0, saturation * config["saturation"] + 0.05)
        value = min(1.0, value * config["value"])
        red, green, blue = (
            channel * 255.0
            for channel in colorsys.hsv_to_rgb(hue, saturation, value)
        )

    # Mix in a low-opacity class tint, then darken the outer edge of the
    # image.  The centre remains legible when the menu brightens the texture.
    dx = (x - width / 2.0) / (width / 2.0)
    dy = (y - height / 2.0) / (height / 2.0)
    edge = max(0.0, math.sqrt(dx * dx + dy * dy) - 0.30) / 0.90
    shade = min(1.0, edge) * config["vignette"]

    tint_red, tint_green, tint_blue = config["tint"]
    tint_strength = config["tint_strength"]
    red = red * (1.0 - tint_strength) + tint_red * tint_strength
    green = green * (1.0 - tint_strength) + tint_green * tint_strength
    blue = blue * (1.0 - tint_strength) + tint_blue * tint_strength

    red *= 1.0 - shade
    green *= 1.0 - shade
    blue *= 1.0 - shade
    return tuple(max(0, min(255, round(channel))) for channel in (red, green, blue))


def transform_image(source: Image.Image, config: dict) -> Image.Image:
    """Apply the taint to the complete source pixel matrix."""

    source = source.convert("RGB")
    output = Image.new("RGB", source.size)
    source_pixels = source.load()
    output_pixels = output.load()
    width, height = source.size

    for y in range(height):
        for x in range(width):
            output_pixels[x, y] = transform_pixel(
                *source_pixels[x, y], x, y, width, height, config
            )
    return output


def concept_image(source_path: Path) -> Image.Image:
    """Prepare a reviewed concept for the game's fixed 800x450 splash frame."""

    return Image.open(source_path).convert("RGB").resize((800, 450), Image.Resampling.LANCZOS)


def save_indexed_matrix(image: Image.Image, output_path: Path, name: str) -> None:
    """Save a stable 256-colour PNG together with its editable matrix."""

    indexed = image.convert("RGB").quantize(
        colors=256,
        method=Image.Quantize.MEDIANCUT,
        dither=Image.Dither.NONE,
    )
    indexed.save(output_path, optimize=True)

    palette = indexed.getpalette()
    histogram = indexed.histogram()
    max_index = max(index for index, count in enumerate(histogram[:256]) if count)
    palette_json = {
        f"{index:02X}": "#%02X%02X%02XFF" % tuple(palette[index * 3:index * 3 + 3])
        for index in range(max_index + 1)
    }
    (MATRIX_DIR / f"{name}.palette.json").write_text(
        json.dumps(palette_json, indent=2) + "\n",
        encoding="utf-8",
    )

    pixels = indexed.load()
    matrix_text = "\n".join(
        " ".join(f"{pixels[x, y]:02X}" for x in range(indexed.width))
        for y in range(indexed.height)
    ) + "\n"
    (MATRIX_DIR / f"{name}.matrix.txt").write_text(matrix_text, encoding="utf-8")


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    MATRIX_DIR.mkdir(parents=True, exist_ok=True)

    for hero, config in TAINTS.items():
        output_path = OUT_DIR / f"tainted_{hero}.png"
        if hero in CONCEPT_SOURCES:
            transformed = concept_image(CONCEPT_SOURCES[hero])
            source_description = f"reviewed concept: {CONCEPT_SOURCES[hero].name}"
        else:
            source_path = OUT_DIR / f"{hero}.jpg"
            transformed = transform_image(Image.open(source_path), config)
            source_description = f"original splash: {source_path.name}"

        save_indexed_matrix(transformed, output_path, f"tainted_{hero}")
        print(
            f"built {output_path.relative_to(ROOT)} ({transformed.width}x{transformed.height}); "
            f"{source_description}"
        )

    (MATRIX_DIR / "manifest.json").write_text(
        json.dumps(
            {
                "format": "APD tainted splash matrix pack v3",
                "source_format": "original splash and sprite referenced imagegen concept PNG",
                "output_format": "800x450 indexed PNG, 256-colour palette",
                "heroes": TAINTS,
                "concept_sources": {
                    hero: str(path.relative_to(ROOT))
                    for hero, path in CONCEPT_SOURCES.items()
                },
            },
            indent=2,
        )
        + "\n",
        encoding="utf-8",
    )


if __name__ == "__main__":
    main()
