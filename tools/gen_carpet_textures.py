#!/usr/bin/env python3
"""Generate the full-block carpets' textures: a field, a border and a plain side.

Run from the repo root. Every PNG is overwritten on every run, so change this script
rather than the images. A colour is a row in CARPETS.

Field (<name>_<tile>.png, tile = col + 3 * row): one 48x48 drawing cut into nine. A gold
diamond lattice on the pile, 48px to the repeat, with a medallion in the middle of every
diamond and a knot where the lines cross. It is drawn by folding distances about the
centre, so it tiles both ways and reads the same turned or mirrored.

Border (<name>_border.png): a block with the border on all four sides, BORDER px wide. The
templates in ModBlockStateProvider#carpet cut the strips from it by position. Where a
border runs on into the next block its end is cut from the middle of the strip instead of
the corner, 8px along, so a long border repeats every 8px. main() checks that the middle is
the same on all four sides.

The gold is stitched, not flat: the medallions' petals have a bright rib crossed by darker
stitches, falling off to their edges and tips, and the trim's threads vary along TRIM.

Side (<name>_side.png): the bare pile, for the sides and the underside.

Threadbare (WORN): a carpet above, aged the way tools/gen_tapestry_textures.py ages the worn tapestries
but about half as far, so it still sits beside the clean one. It is the same drawing, so the two line up
in one rug: duller and browned by grime that lies unevenly but in no direction, with gold stitches lost
here and there from the lattice, the diamonds' outlines and the medallions' petals, down to the dark
ground they were sewn on.
Only the carpet's own colours are used. Holes were tried and dropped: a light one read as a pebble and
a dark one as a burn. The gold is worn off the border's corners, and stitches are lost along it. One
border texture would repeat those every 8px, which read as tick marks, so there are WORN_BORDERS of them
(<name>_border.png, _border_1.png and on) and the blockstate picks one by the block's position.
"""
import math
import random
from pathlib import Path

from PIL import Image

BLOCK = Path("src/main/resources/assets/dungeonblocks/textures/block")
SPAN = 3
SIZE = 16 * SPAN
BORDER = 4  # DungeonCarpetBlock's models use the same width

# the trim's threads, along each 8px of border: a step in shade from the row's own gold
TRIM = {
    1: (0, 1, 0, -1, 0, 0, 1, -1),
    2: (0, 0, -1, 0, 0, -1, 0, 0),
    3: (0, -1, 0, 1, 0, -1, 1, 0),
}

# name: pile shades (dark, mid, light), deep ground, gold (dim, mid, bright)
CARPETS = {
    "crimson_carpet": (((112, 18, 28), (124, 22, 32), (136, 28, 38)), (78, 12, 24),
                       ((156, 108, 38), (190, 140, 54), (220, 176, 84))),
    "deep_blue_carpet": (((24, 36, 88), (29, 43, 100), (36, 52, 114)), (14, 21, 58),
                         ((156, 108, 38), (190, 140, 54), (220, 176, 84))),
    "forest_green_carpet": (((20, 58, 34), (25, 67, 40), (32, 78, 48)), (11, 37, 23),
                            ((156, 108, 38), (190, 140, 54), (220, 176, 84))),
}

# name: the carpet it is a worn one of
WORN = {"threadbare_" + name: name for name in CARPETS}
LOST = 16  # runs of lost stitches in the 48x48 pattern
WORN_BORDERS = 4  # as ModBlockStateProvider's
GRIME = (70, 56, 40)


def pile(rnd, shades, x, y):
    """The bare weave: rows of tufts, alternately set, with a little wear."""
    i = 1 if (x + y) % 2 else 0
    if rnd.random() < 0.22:
        i += 1
    return shades[i]


def threads(gold):
    """The three golds with a shade between each, and one darker: six steps, dim to bright."""
    dim, mid, bright = gold
    def between(a, b):
        return tuple((p + q) // 2 for p, q in zip(a, b))
    return (tuple(int(c * 0.85) for c in dim), dim, between(dim, mid), mid, between(mid, bright), bright)


def stitched(rnd, ramp, step):
    """A gold at `step` on the ramp, a thread here and there catching the light or missing it."""
    r = rnd.random()
    step += 1 if r < 0.12 else -1 if r > 0.85 else 0
    return ramp[max(0, min(len(ramp) - 1, step))]


def field(rnd, shades, deep, gold):
    # its own dice, so the gold can change without reshuffling the pile
    gold_rnd = random.Random("gold")
    ramp = threads(gold)
    img = Image.new("RGBA", (SIZE, SIZE))
    half = SIZE // 2
    for y in range(SIZE):
        for x in range(SIZE):
            dx, dy = abs(x - half + 0.5), abs(y - half + 0.5)
            line = int(dx + dy) - half  # 0 on the lattice
            if line > 0:  # nearer the diamond centred on the pattern's corner
                dx, dy = half - dx, half - dy
            s, m, n = dx + dy, max(dx, dy), min(dx, dy)
            knot = (half - m) + n
            c = pile(rnd, shades, x, y)
            if knot <= 1:
                c = deep
            elif knot <= 3:
                c = stitched(gold_rnd, ramp, 5 if int(m + n) % 2 else 4)
            elif line == 0:
                c = gold[1]
            elif abs(line) == 1:
                c = deep
            elif s == 14:
                c = gold[0]
            elif s < 14:
                c = deep
                if s <= 1:
                    c = shades[2]
                elif s <= 3:
                    c = stitched(gold_rnd, ramp, 5)
                elif n < 1 and m < 10:  # four long petals: the rib, stitched across, dimming to the tip
                    c = stitched(gold_rnd, ramp, (4 if int(m) % 2 else 3) - (1 if m > 8 else 0))
                elif n < 2 and 5 < m < 8:
                    c = stitched(gold_rnd, ramp, 2 if int(m) % 2 else 1)
                elif m - n < 1 and m < 5:  # four short ones between
                    c = stitched(gold_rnd, ramp, 1)
                elif s <= 8:
                    c = shades[2]
            img.putpixel((x, y), c + (255,))
    return img


def border(shades, deep, gold):
    ramp = threads(gold)
    img = Image.new("RGBA", (16, 16), shades[1] + (255,))
    for y in range(16):
        for x in range(16):
            ex, ey = min(x, 15 - x), min(y, 15 - y)
            depth = min(ex, ey)
            if depth >= BORDER:
                continue
            along = x if ey <= ex else y
            if depth == 0:
                c = deep
            elif depth == 1:
                c = ramp[3 + TRIM[1][along % 8]]
            elif depth == 2:  # gold stitches on the dark, two on and two off
                c = ramp[5 + TRIM[2][along % 8]] if along % 4 in (1, 2) else deep
            else:
                c = ramp[1 + TRIM[3][along % 8]]
            img.putpixel((x, y), c + (255,))
    return img


def side(rnd, shades):
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), pile(rnd, shades, x, y) + (255,))
    return img


def aged(c, n):
    """A colour on worn cloth, about half as far gone as the tapestries': greyed, darkened, and browned by grime; n is 0-1."""
    grey = sum(c) / 3
    grime = 0.06 + 0.14 * n
    return tuple(round((ch + (grey - ch) * 0.22) * 0.92 * (1 - grime) + g * grime) for ch, g in zip(c, GRIME))


def grime_map(rnd, size):
    """How grimy each pixel is, 0-1: random heights every 8px, smoothed between, wrapping at the edges."""
    n = size // 8
    at = [[rnd.random() for _ in range(n)] for _ in range(n)]

    def height(x, y):
        i, j = x // 8, y // 8
        fx, fy = (0.5 - 0.5 * math.cos(math.pi * (v % 8) / 8) for v in (x, y))
        top = at[j][i] * (1 - fx) + at[j][(i + 1) % n] * fx
        low = at[(j + 1) % n][i] * (1 - fx) + at[(j + 1) % n][(i + 1) % n] * fx
        return top * (1 - fy) + low * fy
    return [[height(x, y) for x in range(size)] for y in range(size)]


def aged_image(img, rnd):
    size = img.size[0]
    grime = grime_map(rnd, size)
    out = Image.new("RGBA", img.size)
    for y in range(size):
        for x in range(size):
            out.putpixel((x, y), aged(img.getpixel((x, y))[:3], grime[y][x]) + (255,))
    return out


def on_a_line(x, y):
    """Whether a pixel is on one of the thin gold lines: the lattice, clear of its knots, or a diamond's outline."""
    half = SIZE // 2
    dx, dy = abs(x - half + 0.5), abs(y - half + 0.5)
    line = int(dx + dy) - half
    if line > 0:
        dx, dy = half - dx, half - dy
    return (line == 0 and half - max(dx, dy) + min(dx, dy) > 3) or dx + dy == 14


def wear_medallions(img, rnd, deep, gold):
    """Loses a stitch or two across each long petal, no two side by side, and one from two of the short
    ones. The star in the middle and the most of every petal stay, so it still reads as a medallion."""
    def lose(x, y):
        if img.getpixel((x % SIZE, y % SIZE))[:3] in gold:
            img.putpixel((x % SIZE, y % SIZE), deep + (255,))

    def out(sign, i):  # pixel i from the centre, which lies between two pixels
        return i if sign > 0 else -1 - i
    for centre in (0, SIZE // 2):
        for across, sign in ((0, 1), (0, -1), (1, 1), (1, -1)):
            first = rnd.randrange(3, 10)
            for i in [first] + ([first + 3 if first < 7 else first - 3] if rnd.random() < 0.6 else []):
                for j in rnd.choice(((-1, 0), (-2, -1), (0, 1))):
                    x, y = (j, out(sign, i)) if across else (out(sign, i), j)
                    lose(centre + x, centre + y)
        for sx, sy in rnd.sample(((1, 1), (1, -1), (-1, 1), (-1, -1)), 2):
            i = rnd.randrange(2, 5)
            lose(centre + out(sx, i), centre + out(sy, i))


def worn_field(sheet, rnd, medallion_rnd, deep, gold):
    """The field with runs of two to four stitches lost, apart from each other, then aged."""
    img = sheet.copy()
    starts = []
    for _ in range(20000):
        if len(starts) == LOST:
            break
        x, y = rnd.randrange(SIZE), rnd.randrange(SIZE)
        step = rnd.choice((1, -1))
        run = [((x + i) % SIZE, (y + i * step) % SIZE) for i in range(rnd.randrange(2, 5))]
        # measured round the edges, as the pattern repeats
        if any(sum(min((a - b) % SIZE, (b - a) % SIZE) for a, b in zip((x, y), other)) < 10 for other in starts):
            continue
        if not all(on_a_line(*cell) for cell in run):
            continue
        for cell in run:
            img.putpixel(cell, deep + (255,))
        starts.append((x, y))
    assert len(starts) == LOST
    # its own dice, so the lines and the grime stay as they are
    wear_medallions(img, medallion_rnd, deep, gold)
    return aged_image(img, rnd)


def worn_border(edge, rnd, deep, grime_seed):
    """Aged like the field, with the gold worn off the four corners, each differently, and none, one or
    two runs of stitches lost along each side. Only a real corner of the rug shows the corners: a border
    that runs on is cut from the strip's middle. Every version has the same grime, so they meet unseen."""
    img = edge.copy()
    for right, low in ((0, 0), (1, 0), (0, 1), (1, 1)):
        gone = {(1, 1)} | {(x, 1) for x in range(2, rnd.randrange(2, 5))} | {(1, y) for y in range(2, rnd.randrange(2, 5))}
        for x, y in gone:
            img.putpixel((15 - x if right else x, 15 - y if low else y), deep + (255,))
    for side_ in range(4):
        def at(along, depth):
            return ((along, depth), (15 - depth, along), (along, 15 - depth), (depth, along))[side_]
        for depth in rnd.sample((1, 2, 3), rnd.choice((0, 1, 1, 2))):
            if depth == 2:  # one whole stitch, of the two on and two off
                start, length = rnd.choice((5, 9)), 2
            else:
                length = rnd.randrange(2, 4)
                start = rnd.randrange(4, 13 - length)
            for along in range(start, start + length):
                img.putpixel(at(along, depth), deep + (255,))
    return aged_image(img, random.Random(grime_seed))


def check_border(img):
    """The strip's middle, which a long border is cut from, must be the same on all four sides."""
    for d in range(BORDER):
        top = [img.getpixel((x, d)) for x in range(16)]
        for i in range(4, 12):
            assert top[i] == img.getpixel((d, i)) == img.getpixel((15 - d, i)) == img.getpixel((i, 15 - d))


def main():
    for name in [*CARPETS, *WORN]:
        shades, deep, gold = CARPETS[WORN.get(name, name)]
        rnd = random.Random(WORN.get(name, name))
        sheet = field(rnd, shades, deep, gold)
        edge = border(shades, deep, gold)
        check_border(edge)
        plain = side(rnd, shades)
        if name in WORN:
            wear = random.Random(name)
            # crimson came first and was approved as it fell; the others are worn in other places
            dice = "medallions" if name == "threadbare_crimson_carpet" else name + " medallions"
            sheet = worn_field(sheet, wear, random.Random(dice), deep, threads(gold))
            borders = [worn_border(edge, random.Random(f"{name} {v}"), deep, name) for v in range(WORN_BORDERS)]
            edge = borders[0]
            for v in range(1, WORN_BORDERS):
                borders[v].save(BLOCK / f"{name}_border_{v}.png")
            plain = aged_image(plain, wear)
        for tile in range(SPAN * SPAN):
            x, y = 16 * (tile % SPAN), 16 * (tile // SPAN)
            sheet.crop((x, y, x + 16, y + 16)).save(BLOCK / f"{name}_{tile}.png")
        edge.save(BLOCK / f"{name}_border.png")
        plain.save(BLOCK / f"{name}_side.png")
        lum = [0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in sheet.getdata()]
        print(f"{name}: {10 + (WORN_BORDERS if name in WORN else 1)} textures (field mean luma {sum(lum) / len(lum):.1f})")
        letter = {deep: "#", **dict(zip(threads(gold), "123456"))}
        for y in range(0 if name in WORN else SIZE // 2):  # to read in a terminal; half says it all
            print("".join(letter.get(sheet.getpixel((x, y))[:3], ".") for x in range(SIZE)))


if __name__ == "__main__":
    main()
