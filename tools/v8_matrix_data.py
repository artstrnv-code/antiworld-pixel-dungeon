"""Hand-authored 16x16 matrices for the V8 Tarot and journal icons.

Tarot cells use the same card composition as the original deck: a dark
one-pixel shadow, a cream or lilac frame, a six-by-ten illustration, and a
solid card face.  The illustrations below are deliberately small matrices,
so changing a symbol never changes atlas coordinates or Java item IDs.
"""


TAROT_PALETTE = {
    ".": (0, 0, 0, 0),             # transparent atlas background
    "d": (37, 32, 54, 255),        # card shadow / outer outline
    "f": (221, 208, 160, 255),     # upright frame
    "s": (121, 102, 74, 255),      # upright card face
    "r": (181, 161, 186, 255),     # reversed frame
    "q": (112, 75, 102, 255),      # reversed card face
    "y": (233, 178, 77, 255),      # warm gold
    "Y": (255, 244, 187, 255),     # gold highlight
    "G": (230, 173, 48, 255),      # bright yellow-gold
    "g": (128, 76, 19, 255),       # gold shadow
    "R": (165, 44, 60, 255),       # red
    "e": (124, 34, 39, 255),       # red shadow
    "O": (247, 133, 42, 255),      # orange
    "o": (101, 51, 24, 255),       # orange shadow
    "W": (245, 239, 211, 255),     # ivory
    "w": (174, 184, 193, 255),     # silver shadow
    "B": (77, 157, 221, 255),      # blue highlight
    "b": (57, 59, 120, 255),       # blue shadow
    "C": (104, 218, 212, 255),     # cyan highlight
    "c": (40, 117, 124, 255),      # cyan shadow
    "P": (177, 80, 190, 255),      # violet highlight
    "p": (75, 35, 102, 255),       # violet shadow
}


def _tarot_card(glyph: list[str], reversed_card: bool = False) -> list[str]:
    """Place a six-by-ten illustration into the original Tarot card frame."""
    if len(glyph) != 10 or any(len(row) != 6 for row in glyph):
        raise ValueError("Tarot illustration must be 6x10")

    frame = "r" if reversed_card else "f"
    face = "q" if reversed_card else "s"
    canvas = [["." for _ in range(16)] for _ in range(16)]

    # This is the exact silhouette used by the first Tarot cards in the
    # atlas: transparent outside, a dark outer shadow, then the light frame.
    canvas[1] = list("...dddddddddd...")
    canvas[2] = list("...d" + frame * 8 + "d...")
    canvas[13] = list("...d" + frame * 8 + "d...")
    canvas[14] = list("...dddddddddd...")

    for y, row in enumerate(glyph, start=3):
        # A dot in an illustration means the card face, not transparency.
        picture = [face if pixel == "." else pixel for pixel in row]
        canvas[y] = list("...d" + frame + "".join(picture) + frame + "d...")

    result = ["".join(row) for row in canvas]
    if any(len(row) != 16 for row in result):
        raise ValueError("Tarot card did not normalize to 16x16")
    return result


# Nine upright/reversed pairs.  Reversed cards retain the original card
# silhouette and symbol language; only the frame and the orientation of the
# illustration change, exactly as in the first Tarot rows of the atlas.
TAROT_MATRICES = [
    # Sun — radiant disc / eclipsed disc.
    _tarot_card([
        "..y...", ".yyy..", "yYYYYy", "yYyYYy", "YYYYYY",
        "yYyYYy", "yYYYYy", ".yyy..", "..y...", "...Y..",
    ]),
    _tarot_card([
        ".RRRR.", "RRRRRR", "RRdRRR", "RRRRRR", "RddRRR",
        "RRRRRR", "RRdRRR", "RRRRRR", ".RRRR.", "..R...",
    ], True),

    # Emperor — crown and throne / inverted crown and throne.
    _tarot_card([
        "y.Y.Y.", "yYYYYy", "YYYYYY", ".YYYY.", "..YY..",
        "..YY..", "..YY..", ".YYYY.", "Y....Y", "YYYYYY",
    ]),
    _tarot_card([
        "YYYYYY", "Y....Y", ".YYYY.", "..YY..", "..YY..",
        "..YY..", ".YYYY.", "YYYYYY", "yYYYYy", "y.Y.Y.",
    ], True),

    # Strength — lion's face / inverted lion.
    _tarot_card([
        ".OOO..", "OyOOyO", "OOYOOO", "OYYYYO", "OOOOOO",
        "OYOOYO", "OOOOOO", ".OYYO.", "..OO..", "..O...",
    ]),
    _tarot_card([
        "..O...", "..OO..", ".OYYO.", "OOOOOO", "OYOOYO",
        "OOOOOO", "OYYYYO", "OOYOOO", "OyOOyO", ".OOO..",
    ], True),

    # Hermit — hood and lantern / the same figure turned around.
    _tarot_card([
        "..PP..", ".PPPP.", "PPPPPP", "P....P", "P.PP.P",
        "P.YY.P", "P.YYYP", ".PYYP.", "..YY..", "..Y...",
    ]),
    _tarot_card([
        "..Y...", "..YY..", ".PYYP.", "P.YYYP", "P.YY.P",
        "P.PP.P", "P....P", "PPPPPP", ".PPPP.", "..PP..",
    ], True),

    # Justice — balanced scales / tilted, broken scales.
    _tarot_card([
        "..W...", "..W...", "..W...", "W.W.W.", "WWWWWW",
        ".W...W", "..W.W.", "...W..", "..W.W.", ".W...W",
    ]),
    _tarot_card([
        "...W..", "..W...", ".W....", "W.W...", "WWWW..",
        "...W..", "..W.W.", ".W...W", "W....W", "WWWWWW",
    ], True),

    # Star — eight-point star / falling violet comet.
    _tarot_card([
        "..Y...", "..Y...", "Y.Y.Y.", ".YYYY.", "YYYYYY",
        ".YYYY.", "Y.Y.Y.", "..Y...", ".Y.Y..", "Y...Y.",
    ]),
    _tarot_card([
        "....P.", "...PP.", "..PPP.", ".PPPPP", "PPPPPP",
        ".PPPP.", "..PPP.", "...PP.", "..P...", ".P....",
    ], True),

    # Temperance — two cups and a controlled stream / spilled stream.
    _tarot_card([
        "W....W", "WW..WW", "WCCCCW", ".CCCC.", "..CC..",
        "..CC..", ".CCCC.", "WCCCCW", "WW..WW", "W....W",
    ]),
    _tarot_card([
        "W....W", "WW..WW", "W....W", ".C..C.", "..CC..",
        "...C..", "..C...", ".C....", "C.....", "......",
    ], True),

    # Tower — masonry tower / collapsing tower with a lightning crack.
    _tarot_card([
        "OOOOOO", "O....O", "O.OO.O", "OOOOOO", "O.YO.O",
        "O.YYO.", "O.YO.O", "O....O", ".OOOO.", "..OO..",
    ]),
    _tarot_card([
        "..OO..", ".OOOO.", "O....O", "O.YO.O", "O.YYO.",
        "O.YO.O", "OOOOOO", "O.OO.O", "O....O", "OOOOOO",
    ], True),

    # World — globe and continents / cracked violet globe.
    _tarot_card([
        ".BBBB.", "BBccBB", "BcGGcB", "cGGGGc", "cGGGGc",
        "cGGGGc", "BcGGcB", "BBccBB", ".BBBB.", "..BB..",
    ]),
    _tarot_card([
        "..PP..", ".P..P.", "P.CC.P", "P..C.P", "PP..PP",
        "P.C..P", "P..C.P", "P.CC.P", ".P..P.", "..PP..",
    ], True),
]


BADGE_PALETTE = {
    ".": (0, 0, 0, 0),
    "k": (34, 36, 40, 255),
    "g": (113, 79, 24, 255),
    "G": (230, 181, 53, 255),
    "t": (27, 119, 111, 255),
    "T": (79, 204, 189, 255),
    "r": (125, 30, 45, 255),
    "R": (229, 66, 79, 255),
    "b": (37, 89, 128, 255),
    "B": (93, 188, 227, 255),
    "p": (79, 41, 104, 255),
    "P": (187, 103, 211, 255),
    "o": (112, 62, 33, 255),
    "O": (231, 145, 58, 255),
    "w": (170, 179, 183, 255),
    "W": (244, 238, 202, 255),
    "y": (255, 221, 75, 255),
    "Y": (255, 245, 130, 255),
    "c": (37, 113, 128, 255),
    "C": (98, 212, 224, 255),
}


def _badge(frame_dark: str, frame_light: str, icon: list[str]) -> list[str]:
    """Place an 8x8 icon in a readable 16x16 badge frame."""
    if len(icon) != 8 or any(len(row) != 8 for row in icon):
        raise ValueError("badge icon must be 8x8")
    canvas = [["." for _ in range(16)] for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                canvas[y][x] = frame_dark
            elif x in (1, 14) or y in (1, 14):
                canvas[y][x] = frame_light
    for y, row in enumerate(icon, start=4):
        for x, pixel in enumerate(row, start=4):
            if pixel != ".":
                canvas[y][x] = pixel
    return ["".join(row) for row in canvas]


# IDs 128..139 in Badges.java. Local deaths use a gold frame; journal
# discoveries use the cyan frame used by the later journal badge tier.
BADGE_MATRICES = [
    _badge("g", "G", [
        "...RR...", "..RRRR..", ".RRRRRR.", "RRRRRRRR",
        ".RRRRRR.", "..RRRR..", "...RR...", "...R....",
    ]),
    _badge("g", "G", [
        "..OO....", ".OOOOO..", "OOOWOOO.", "OOOWWOOO",
        ".OOOWOO.", "..OOO...", "...O....", "........",
    ]),
    _badge("g", "G", [
        "..BB....", ".BBBBB..", "BBBWWBBB", "BBWWWWBB",
        ".BBBBBB.", "..BBBB..", "...B....", "........",
    ]),
    _badge("t", "T", [
        "..BBBB..", ".BCCCCB.", "BC....CB", "BC.GG.CB",
        "BC.GG.CB", "BC....CB", ".BCCCCB.", "..BBBB..",
    ]),
    _badge("t", "T", [
        "..PPPP..", ".PWWWWP.", "PW....WP", "PW.PP.WP",
        "PW.PP.WP", "PW....WP", ".PWWWWP.", "..PPPP..",
    ]),
    _badge("t", "T", [
        "...RR...", "..RRRR..", ".RRRRRR.", "RRRYYRRR",
        ".RRYYYY.", "..RRYY..", "...RY...", "........",
    ]),
    _badge("t", "T", [
        "...GG...", "..GYYG..", ".GYYYYG.", "GYYYYYYG",
        ".GYYYYG.", "..GYYG..", "...GG...", "........",
    ]),
    _badge("t", "T", [
        "..wwww..", ".wWWWWw.", "wW....Ww", "wW.k..Ww",
        "wW....Ww", "wWWWWWWw", ".wwwwww.", "........",
    ]),
    _badge("t", "T", [
        "...CC...", "..CCCCC.", ".CCCCCCC", "CCCCCCCC",
        ".CCCCCCC", "..CCCCC.", "...CC...", "........",
    ]),
    _badge("t", "T", [
        "..wwww..", ".wBBBBw.", "wBWWWWBw", "wBWWWWBw",
        "wBBBBBBw", "wBWWWWBw", ".wBBBBw.", "..wwww..",
    ]),
    _badge("t", "T", [
        "..oo....", ".oOOOOo.", "oOwwwwOo", "oOwOOwOo",
        "oOwwwwOo", "oOOOOOOo", ".oOOOOo.", "..oooo..",
    ]),
    _badge("t", "T", [
        "...YY...", "..Y..Y..", ".Y....Y.", "Y..GG..Y",
        ".Y....Y.", "..Y..Y..", "...YY...", "........",
    ]),
]


if len(TAROT_MATRICES) != 18:
    raise ValueError("V8 Tarot pack must contain exactly 18 matrices")
if len(BADGE_MATRICES) != 12:
    raise ValueError("V8 journal badge pack must contain exactly 12 matrices")
