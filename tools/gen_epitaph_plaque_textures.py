"""
Generates the three epitaph plaques' textures: epitaph_plaque.png, chi_rho_plaque.png and
anchor_plaque.png - small marble tablets fixed to a catacomb wall over a grave, as the Romans
sealed their loculi.

Two tablet shapes, 1px thick, facing north (models/block/template_wide_plaque.json and
template_square_plaque.json, hand-written in src/main/resources): the epitaph is wide, 12x8, its face the texture's
cols 2-13, rows 4-11; the two signs are square, 10x10, cols 3-12, rows 3-12 - a 6px-tall Chi-Rho
did not leave room for both the X and the loop. Each face takes its window by default UV and the
1px edges take the marble outside it, so the whole texture is plain marble with the tablet drawn
in the window.

The tablet: pale cream marble with faint grey veins, a 1px bevelled rim (lit top and left, shaded
bottom and right), and the carving inside it in red, the minium the Romans painted into incised
letters. Red is the one strong accent a catacomb gallery gets, and a warm dark reads as deliberate
where near-black reads as dirt (memory small-sprite-emblem-legibility). Glyphs, not objects: at
10x6 pixels inside the rim, only a sign that reads by its strokes survives.

- epitaph: three lines of letters - 1px strokes in short words with gaps, a leaf stop on one line.
- chi rho: the P's stem with its loop at the top right, and the X across its lower half.
- anchor: shaft, stock across the top, ring above, arms curving up at the foot.

Deterministic. Hand edits to the generated PNGs will be overwritten.
Run from the repo root:  python tools/gen_epitaph_plaque_textures.py
"""
import random

from PIL import Image

TEX = "src/main/resources/assets/dungeonblocks/textures/block/"

MARBLE = [(222, 218, 207), (228, 224, 214), (233, 230, 221)]
VEIN = (196, 192, 182)
RIM_LIT = (240, 237, 229)
RIM_SHADE = (184, 178, 165)
RED = (152, 54, 42)
RED_SHADE = (118, 44, 36)

# the tablets' windows on the texture (inclusive); the carving goes inside the 1px rim
WIDE = (2, 4, 13, 11)
SQUARE = (3, 3, 12, 12)

EPITAPH = [
    "##.#.###.#",
    "..........",
    "#.##.#.##.",
    "..........",
    "##.###.*..",
    "..........",
]
CHI_RHO = [
    "...##...",
    "...#.#..",
    "...##...",
    ".#.#.#..",
    "..###...",
    "...#....",
    "..###...",
    ".#...#..",
]
ANCHOR = [
    "...#....",
    "..#.#...",
    "...#....",
    ".#####..",
    "...#....",
    "...#....",
    "#..#..#.",
    ".#####..",
]


def marble(rng):
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = rng.choice(MARBLE) + (255,)
    # a couple of faint veins, drifting diagonally
    for start in (1, 9):
        x = start
        for y in range(16):
            if rng.random() < 0.7:
                px[x % 16, y] = VEIN + (255,)
            x += rng.choice([0, 1, 1])
    return im


def tablet(name, window, glyph, seed):
    X0, Y0, X1, Y1 = window
    FX, FY = X0 + 1, Y0 + 1
    rng = random.Random(seed)
    im = marble(rng)
    px = im.load()
    for x in range(X0, X1 + 1):
        px[x, Y0] = RIM_LIT + (255,)
        px[x, Y1] = RIM_SHADE + (255,)
    for y in range(Y0, Y1 + 1):
        px[X0, y] = RIM_LIT + (255,)
        px[X1, y] = RIM_SHADE + (255,)
    px[X1, Y0] = MARBLE[1] + (255,)
    px[X0, Y1] = MARBLE[1] + (255,)
    for gy, row in enumerate(glyph):
        for gx, c in enumerate(row):
            if c == "#":
                px[FX + gx, FY + gy] = RED + (255,)
            elif c == "*":  # a leaf stop, a shade darker
                px[FX + gx, FY + gy] = RED_SHADE + (255,)
    im.save(TEX + name + ".png")


if __name__ == "__main__":
    tablet("epitaph_plaque", WIDE, EPITAPH, 4101)
    tablet("chi_rho_plaque", SQUARE, CHI_RHO, 4102)
    tablet("anchor_plaque", SQUARE, ANCHOR, 4103)
    print("wrote epitaph_plaque, chi_rho_plaque and anchor_plaque")
