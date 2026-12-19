"""Hand-authored 16x16 redraws for the last Alpha25 placeholder sprites.

The game stores these actors as five 16x16 frames in one horizontal strip.
Keeping the source as character matrices makes the redraws reviewable and
prevents another opaque, generated-looking placeholder from entering the
sprite set.
"""

from __future__ import annotations

from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[2]
SPRITES = ROOT / "core/src/main/assets/sprites"
OUT = Path(__file__).resolve().parent / "placeholder_redraws"
OUT.mkdir(parents=True, exist_ok=True)

PALETTES = {
    "rat_guardsman": {
        ".": (0, 0, 0, 0), "K": (25, 30, 38, 255), "k": (38, 48, 57, 255), "F": (126, 128, 136, 255),
        "f": (185, 184, 177, 255), "B": (49, 72, 91, 255), "b": (91, 121, 142, 255),
        "R": (161, 52, 48, 255), "W": (206, 211, 201, 255), "M": (116, 128, 133, 255),
        "E": (245, 215, 91, 255), "T": (91, 83, 87, 255),
    },
    "polisher": {
        ".": (0, 0, 0, 0), "K": (30, 31, 35, 255), "Y": (210, 170, 45, 255),
        "y": (246, 211, 86, 255), "S": (151, 158, 158, 255), "s": (203, 207, 194, 255),
        "A": (116, 78, 47, 255), "a": (171, 113, 55, 255), "W": (224, 225, 209, 255),
        "C": (67, 82, 88, 255), "c": (109, 127, 131, 255), "E": (238, 222, 130, 255),
    },
}

# Each row is deliberately 16 characters.  The five frames match the
# Alpha25Sprite idle/walk/attack/death frame indices used by the game.
FRAMES = {
    "rat_guardsman": [
        [
            "....K..K........", "...KfKKK........", "..KFFFK.........", "..KFEFK.........",
            "...KFK...KK.....", "..KBBB..KWWK....", ".KkBbbBK..WK....", "..KBBBBKK.WK....",
            "...KBBBK..WK....", "...KBBB...WK....", "..KBBBK...WK....", "..KBBBK..K......",
            "...KFK...K......", "...KFK..K.......", "..KTKK..........", "...KK...........",
        ],
        [
            "....K..K........", "...KfKKK........", "..KFFFK.........", "..KFEFK.........",
            "...KFK...KK.....", "..KBBB..KWWK....", ".KkBbbBK..WK....", "..KBBBBKK.WK....",
            "...KBBBK..WK....", "...KBBB...WK....", "....BBBK..WK....", "...KBBBK.K......",
            "...KFK...K......", "..KFK...K.......", "...TKK..........", "....KK..........",
        ],
        [
            "....K..K........", "...KfKKK........", "..KFFFK.........", "..KFEFK.........",
            "...KFK....KK....", "..KBBB..KWWK....", ".KkBbbBK..WK....", "..KBBBBKK.WK....",
            "...KBBBK..WK....", "...KBBB...WK....", "...KBBBK..WK....", "...KBBBK.K......",
            "...KFK...K......", "...KFK..K.......", "..KTKK..........", "...KK...........",
        ],
        [
            ".....K.K........", "....KfKK........", "...KFFFK........", "...KFEFK........",
            "....KFK...KK....", "...KBBB.KWWK....", "..KkBbbBK.WK....", "...KBBBBK..WK...",
            "....KBBBK..WK...", "....KBBB...WK...", "...KBBBK...WK...", "...KBBBK..K.....",
            "....KFK...K.....", "....KFK..K......", "...KTKK.........", "....KK..........",
        ],
        [
            "....K..K........", "...KfKKK........", "..KFFFK.........", "..KFEFK.........",
            "...KFK...KK.....", "..KBBB..KWWK....", ".KkBbbBK..WK....", "..KBBBBKK.WK....",
            "...KBBBK..WK....", "...KBBB...WK....", "..KBBBK...WK....", "..KBBBK..K......",
            "...KFK...K......", "...KFK..K.......", "..KTKK..........", "...KK...........",
        ],
    ],
    "polisher": [
        [
            "....KKKK........", "...KyyyyK.......", "..KYYYYYYK......", "..KYYEYYYK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KCssCK.......", "..KCCssCCK......",
            "..KCCSSCCK......", "...KSSSSK.......", "...KSSSSK.......", "..KSSSSSSK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KAAAK........", "..KKKKKKK.......",
        ],
        [
            "....KKKK........", "...KyyyyK.......", "..KYYYYYYK......", "..KYYEYYYK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KCssCK.......", "..KCCssCCK......",
            "..KCCSSCCK......", "...KSSSSK.......", "....SSSSK.......", "...KSSSSK.......",
            "...KSSSSK.......", "....KSSSK.......", "....KAAK........", "...KKKKK........",
        ],
        [
            "....KKKK........", "...KyyyyK.......", "..KYYYYYYK......", "..KYYEYYYK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KCssCK.......", "..KCCssCCK......",
            "..KCCSSCCK......", "...KSSSSK.......", "...KSSSSK.......", "..KSSSSSSK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KAAAK........", "..KKKKKKK.......",
        ],
        [
            "....KKKK........", "...KyyyyK.......", "..KYYYYYYK......", "..KYYEYYYK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KCssCK.......", "..KCCssCCK......",
            "..KCCSSCCK......", "....SSSSK.......", "...KSSSSK.......", "...KSSSSK.......",
            "...KSSSSK.......", "....KSSSK.......", "....KAAK........", "...KKKKK........",
        ],
        [
            "....KKKK........", "...KyyyyK.......", "..KYYYYYYK......", "..KYYEYYYK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KCssCK.......", "..KCCssCCK......",
            "..KCCSSCCK......", "...KSSSSK.......", "...KSSSSK.......", "..KSSSSSSK......",
            "..KSSSSSSK......", "...KSSSSK.......", "...KAAAK........", "..KKKKKKK.......",
        ],
    ],
}

FALLBACK_TILE = [
    "KKKKKKKKKKKKKKKK", "KccccccccccccccK", "KcSSSSSSSSSSSScK", "KcSssSSSSSSssScK",
    "KcSSSSSCCSSSSScK", "KcSSSSCCCSSSSScK", "KcSSSSSCCSSSSScK", "KcSSSSSSSSSSSSSK",
    "KcSSSSSSSSSSSSSK", "KcSSSSSCCSSSSScK", "KcSSSSCCCSSSSScK", "KcSSSSSCCSSSSScK",
    "KcSSSSSSSSSSSSSK", "KcSSSSSSSSSSSSSK", "KccccccccccccccK", "KKKKKKKKKKKKKKKK",
]
FALLBACK_PALETTE = {
    "K": (30, 35, 40, 255), "c": (81, 103, 105, 255), "S": (119, 133, 128, 255),
    "s": (151, 164, 151, 255), "C": (54, 72, 76, 255),
}


def render(name: str) -> None:
    frames = FRAMES[name]
    palette = PALETTES[name]
    if len(frames) != 5 or any(len(frame) != 16 or any(len(row) != 16 for row in frame) for frame in frames):
        raise ValueError(f"bad matrix dimensions for {name}")
    image = Image.new("RGBA", (80, 16), (0, 0, 0, 0))
    pixels = image.load()
    for frame_index, frame in enumerate(frames):
        for y, row in enumerate(frame):
            for x, code in enumerate(row):
                pixels[frame_index * 16 + x, y] = palette[code]
    target = SPRITES / f"hard_a25_{name}.png"
    image.save(target)
    (OUT / f"{name}.matrix.txt").write_text("\n\n".join("\n".join(frame) for frame in frames) + "\n", encoding="utf-8")
    (OUT / f"{name}.palette.txt").write_text("\n".join(f"{key}={value}" for key, value in palette.items()) + "\n", encoding="utf-8")
    print(target)


def render_fallback_tile() -> None:
    if len(FALLBACK_TILE) != 16 or any(len(row) != 16 for row in FALLBACK_TILE):
        raise ValueError("bad fallback tile matrix dimensions")
    image = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pixels = image.load()
    for y, row in enumerate(FALLBACK_TILE):
        for x, code in enumerate(row):
            pixels[x, y] = FALLBACK_PALETTE[code]
    target = SPRITES / "apd_texture_fallback.png"
    image.save(target)
    (OUT / "apd_texture_fallback.matrix.txt").write_text("\n".join(FALLBACK_TILE) + "\n", encoding="utf-8")
    (OUT / "apd_texture_fallback.palette.txt").write_text("\n".join(f"{key}={value}" for key, value in FALLBACK_PALETTE.items()) + "\n", encoding="utf-8")
    print(target)


if __name__ == "__main__":
    for actor in FRAMES:
        render(actor)
    render_fallback_tile()
