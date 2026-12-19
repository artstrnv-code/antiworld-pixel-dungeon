"""Build the tainted hero sprite atlases from editable pixel rules.

This pass deliberately does not use generated artwork.  The original tainted
frame on row 0 remains the source of truth.  Rows 1..5 are reserved for
costume/progression states, row 6 is the class-armour state, and row 7 stays
empty because the native 12x15 film only has seven complete rows in a 128px
atlas.

The ordinary-armour and class-armour masks are taken from the corresponding
native hero atlas: the pixels that differ between its naked row and an armour
row describe the silhouette without importing the native hero's colours. Each
tainted hero receives its own compact palette, so the resulting armour remains
recognisable as that hero instead of becoming a recoloured copy of a normal
class. Canonical base atlases live in ``base/`` so rebuilding never uses a
previous generated output as its source.
"""

from __future__ import annotations

import json
from pathlib import Path
from typing import Iterable

from PIL import Image


ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "core" / "src" / "main" / "assets"
SPRITES = ASSETS / "sprites"
MATRIX_DIR = Path(__file__).resolve().parent

ROW_HEIGHT = 15
ATLAS_WIDTH = 256
ATLAS_HEIGHT = 128
FRAME_WIDTH = 12
FRAME_COUNT = ATLAS_WIDTH // FRAME_WIDTH


SPECS = {
    "tainted_warrior": {
        "source": "tainted_warrior.png",
        "base_source": "base/tainted_warrior_source.png",
        "native": "warrior.png",
        "palette": ((36, 34, 43, 255), (67, 83, 105, 255), (126, 151, 168, 255), (206, 206, 196, 255)),
    },
    "tainted_mage": {
        "source": "tainted_mage.png",
        "base_source": "base/tainted_mage_source.png",
        "native": "mage.png",
        # The tainted mage has no ordinary armour slot.  Keep the cloak as a
        # costume strip instead of showing armour that the player cannot wear.
        "ordinary_armor": False,
        "palette": ((31, 39, 55, 255), (55, 76, 101, 255), (105, 139, 160, 255), (204, 223, 227, 255)),
        "cloak_palette": ((35, 29, 42, 255), (62, 42, 78, 255), (103, 65, 119, 255), (170, 113, 165, 255)),
    },
    "tainted_rogue_material": {
        "source": "tainted_rogue_material.png",
        "base_source": "base/tainted_rogue_material_source.png",
        "native": "rogue.png",
        "palette": ((35, 29, 34, 255), (67, 40, 54, 255), (117, 60, 78, 255), (202, 132, 117, 255)),
    },
    "tainted_rogue_ghost": {
        "source": "tainted_rogue_ghost.png",
        "base_source": "base/tainted_rogue_ghost_source.png",
        "native": "rogue.png",
        "palette": ((35, 29, 34, 255), (67, 40, 54, 255), (117, 60, 78, 255), (202, 132, 117, 255)),
        "preserve_alpha": True,
    },
    "tainted_huntress": {
        "source": "tainted_huntress.png",
        "base_source": "base/tainted_huntress_source.png",
        "native": "huntress.png",
        "palette": ((21, 47, 45, 255), (34, 92, 82, 255), (74, 151, 123, 255), (181, 220, 164, 255)),
    },
    "tainted_duelist": {
        "source": "tainted_duelist.png",
        "base_source": "base/tainted_duelist_source.png",
        "native": "duelist.png",
        "palette": ((38, 42, 45, 255), (67, 76, 80, 255), (119, 132, 135, 255), (213, 216, 196, 255)),
    },
    "tainted_cleric": {
        "source": "tainted_cleric.png",
        "base_source": "base/tainted_cleric_source.png",
        "native": "cleric.png",
        "palette": ((42, 28, 47, 255), (75, 43, 78, 255), (135, 91, 131, 255), (212, 188, 205, 255)),
    },
}


def row_crop(image: Image.Image, row: int) -> Image.Image:
    return image.crop((0, row * ROW_HEIGHT, ATLAS_WIDTH, (row + 1) * ROW_HEIGHT))


def copy_row(target: Image.Image, source: Image.Image, row: int, source_row: int = 0) -> None:
    target.paste(row_crop(source, source_row), (0, row * ROW_HEIGHT))


def luma(colour: tuple[int, int, int, int]) -> int:
    return (colour[0] * 30 + colour[1] * 59 + colour[2] * 11) // 100


def shade(colour: tuple[int, int, int, int], palette: tuple[tuple[int, int, int, int], ...]) -> tuple[int, int, int, int]:
    """Select a palette shade using the native armour's brightness."""

    value = luma(colour)
    if value >= 205:
        return palette[3]
    if value >= 135:
        return palette[2]
    if value >= 75:
        return palette[1]
    return palette[0]


def armour_mask(native: Image.Image) -> list[bool]:
    """Return the native class-armour delta for one 15px row."""

    naked = row_crop(native, 0)
    plated = row_crop(native, 6)
    result: list[bool] = []
    for y in range(ROW_HEIGHT):
        for x in range(ATLAS_WIDTH):
            result.append(naked.getpixel((x, y)) != plated.getpixel((x, y)))
    return result


def build_armour_row(
    source: Image.Image,
    native: Image.Image,
    palette: tuple[tuple[int, int, int, int], ...],
    preserve_alpha: bool = False,
    native_row: int = 6,
) -> Image.Image:
    """Overlay one native armour silhouette on the tainted base frame.

    Rows 1..5 are the ordinary armour tiers and row 6 is the class armour.
    The native row is used only as a shape mask; all visible colours still
    come from the tainted hero's own palette.
    """

    base = row_crop(source, 0)
    native_base = row_crop(native, 0)
    native_armour = row_crop(native, native_row)
    result = base.copy()
    for y in range(ROW_HEIGHT):
        for x in range(ATLAS_WIDTH):
            old = base.getpixel((x, y))
            reference = native_base.getpixel((x, y))
            plated = native_armour.getpixel((x, y))
            # Do not paint into transparent pixels.  This preserves the exact
            # silhouette and the skull/death frames in the middle of the film.
            if old[3] and reference != plated and plated[3]:
                colour = shade(plated, palette)
                if preserve_alpha:
                    colour = (*colour[:3], old[3])
                result.putpixel((x, y), colour)
    return result


def build_cloak_row(
    source: Image.Image,
    native: Image.Image,
    palette: tuple[tuple[int, int, int, int], ...],
) -> Image.Image:
    """Dress the armourless mage in a simple cloak without adding a slot.

    The native mage's class-armour delta supplies the torso silhouette.  We
    stop above the shoulders and use a soft cloth palette, so the base strip
    reads as clothing rather than plated armour.
    """

    base = row_crop(source, 0)
    native_base = row_crop(native, 0)
    native_armour = row_crop(native, 6)
    result = base.copy()
    for y in range(ROW_HEIGHT):
        if y < 4:
            continue
        for x in range(ATLAS_WIDTH):
            old = base.getpixel((x, y))
            if not old[3]:
                continue
            if native_base.getpixel((x, y)) != native_armour.getpixel((x, y)):
                result.putpixel((x, y), shade(native_armour.getpixel((x, y)), palette))
    return result


RUST_COLOURS = {
    # The current duelist base atlas uses a warmer palette than the first
    # prototype. Keep exact colours here rather than using a broad "brown"
    # test: lenses, outlines and neutral steel must not be recoloured.
    (186, 154, 105, 255),
    (141, 97, 66, 255),
    (208, 183, 139, 255),
    (144, 66, 51, 255),
    # Colours from the older source remain supported for archived atlases.
    (214, 163, 92, 255),
    (172, 112, 66, 255),
    (121, 80, 59, 255),
    (255, 173, 83, 255),
    (138, 104, 62, 255),
    (183, 61, 37, 255),
}


def cleaned_duelist(source: Image.Image, stage: int) -> Image.Image:
    """Return one rust-cleaning costume state for the mechanical duelist.

    Stage 0 is the original rusted body.  Stages 1..5 progressively replace
    only the known rust colours with the steel palette, leaving outlines,
    lenses, and empty animation frames untouched.
    """

    base = row_crop(source, 0)
    result = base.copy()
    progress = max(0.0, min(1.0, stage / 5.0))
    steel = ((38, 42, 45, 255), (67, 76, 80, 255), (119, 132, 135, 255), (213, 216, 196, 255))
    for y in range(ROW_HEIGHT):
        for x in range(ATLAS_WIDTH):
            old = base.getpixel((x, y))
            if old not in RUST_COLOURS:
                continue
            target = shade(old, steel)
            mixed = tuple(round(old[i] + (target[i] - old[i]) * progress) for i in range(4))
            result.putpixel((x, y), mixed)  # type: ignore[arg-type]
    return result


def matrix_roundtrip(image: Image.Image) -> tuple[Image.Image, dict[str, str], str]:
    """Serialize and reconstruct an RGBA atlas through an indexed matrix."""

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
    matrix_text = "\n".join(" ".join(f"{idx:03X}" for idx in row) for row in indices) + "\n"
    return rebuilt, palette_json, matrix_text


def main() -> None:
    MATRIX_DIR.mkdir(parents=True, exist_ok=True)
    for name, spec in SPECS.items():
        # Keep a canonical source outside the generated atlas.  The runtime
        # file is intentionally overwritten by this script, so a future build
        # must not treat generated armour rows as its input.
        source_path = MATRIX_DIR / spec["base_source"] if spec.get("base_source") else SPRITES / spec["source"]
        source = Image.open(source_path).convert("RGBA")
        native = Image.open(SPRITES / spec["native"]).convert("RGBA")
        if source.size != (ATLAS_WIDTH, ATLAS_HEIGHT) or native.size != (ATLAS_WIDTH, ATLAS_HEIGHT):
            raise ValueError(f"Unexpected atlas size for {name}")

        output = Image.new("RGBA", (ATLAS_WIDTH, ATLAS_HEIGHT), (0, 0, 0, 0))
        base_row = (
            build_cloak_row(source, native, spec["cloak_palette"])
            if spec.get("cloak_palette") is not None
            else row_crop(source, 0)
        )
        output.paste(base_row, (0, 0))

        if name == "tainted_duelist":
            for row in range(1, 6):
                output.paste(cleaned_duelist(source, row), (0, row * ROW_HEIGHT))
        elif spec.get("ordinary_armor", True):
            # Unlike the old placeholder pass, every ordinary armour tier gets
            # its own silhouette. This keeps the hero recognisable while still
            # showing the same progression as the native armour system.
            for row in range(1, 6):
                output.paste(
                    build_armour_row(
                        source,
                        native,
                        spec["palette"],
                        bool(spec.get("preserve_alpha", False)),
                        native_row=row,
                    ),
                    (0, row * ROW_HEIGHT),
                )
        else:
            # The mage has no ordinary armour slot. Repeating the cloak row
            # here keeps the unused atlas rows harmless and deterministic.
            for row in range(1, 6):
                output.paste(base_row, (0, row * ROW_HEIGHT))

        output.paste(
            build_armour_row(
                source,
                native,
                spec["palette"],
                bool(spec.get("preserve_alpha", False)),
            ),
            (0, 6 * ROW_HEIGHT),
        )
        # Row 7 is intentionally transparent; TextureFilm cannot display a
        # complete eighth 15px row in a 128px atlas.
        rebuilt, palette, matrix = matrix_roundtrip(output)
        path = SPRITES / f"{name}.png"
        rebuilt.save(path)
        (MATRIX_DIR / f"{name}.matrix.txt").write_text(matrix, encoding="utf-8")
        (MATRIX_DIR / f"{name}.palette.json").write_text(json.dumps(palette, indent=2) + "\n", encoding="utf-8")
        print(f"built {path.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
