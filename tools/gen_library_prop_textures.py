#!/usr/bin/env python3
"""Generate the library props' textures: brass, the globe's map, the library ladder's stiles, and the
flat inventory icons of the two ladders.

Run from the repo root, before tools/gen_bbmodels.py, which embeds these. Every PNG is overwritten
on every run, so change this script rather than the images. The wood is vanilla's planks.

globe.png is 32x32: the four sides of the ball in a strip, 8px each and in the order they pass a
viewer (north, west, south, east), so the coasts run on round it; then the two poles below.
"""
import random
from pathlib import Path

from PIL import Image

TEXTURES = Path("src/main/resources/assets/dungeonblocks/textures")
GILT, GILT_MID, GILT_DIM = (190, 146, 64), (168, 126, 52), (142, 104, 46)
SPRUCE = ((97, 75, 46), (114, 84, 48), (130, 97, 58))
DARK_OAK = ((58, 36, 17), (62, 41, 18), (79, 50, 24))
IRON = ((38, 40, 46), (58, 60, 68))
SEA, SHALLOW = ((38, 72, 88), (43, 80, 96)), (62, 104, 114)
LAND = ((168, 142, 88), (152, 126, 74), (124, 116, 66))
ICE = ((212, 208, 192), (196, 194, 180))

# land is #, and the strip wraps: column 31 meets column 0
MAP = ("....#####......##########.......",
       "...#######...#############..##..",
       "....#####....############..####.",
       ".....###......####.#####....##..",
       "......##......#####..##.........",
       ".......####....####...#...###...",
       ".......####.....##.......#####..",
       "........##......#.........###...")

def noise(rnd, tones, weights):
    return rnd.choices(tones, weights)[0]


def fill(img, x0, y0, x1, y1, pick):
    for y in range(y0, y1):
        for x in range(x0, x1):
            img.putpixel((x, y), pick(x - x0, y - y0) + (255,))


def globe():
    assert len(MAP) == 8 and all(len(r) == 32 for r in MAP)
    rnd = random.Random("globe")
    img = Image.new("RGBA", (32, 32), SEA[0] + (255,))

    def strip(x, y):
        if MAP[y][x] == "#":
            return noise(rnd, LAND, (5, 3, 2))
        near = any(MAP[yy][xx % 32] == "#" for yy, xx in ((y, x - 1), (y, x + 1), (max(y - 1, 0), x), (min(y + 1, 7), x)))
        return SHALLOW if near else rnd.choice(SEA)

    def pole(x, y):
        far = max(abs(x - 3.5), abs(y - 3.5))
        return rnd.choice(ICE) if far < 2 or far < 3 and rnd.random() < 0.6 else rnd.choice(SEA)

    fill(img, 0, 0, 32, 8, strip)
    fill(img, 0, 8, 8, 16, pole)
    fill(img, 8, 8, 16, 16, pole)
    return img


def brass():
    rnd = random.Random("brass")
    img = Image.new("RGBA", (16, 16))
    fill(img, 0, 0, 16, 16, lambda x, y: noise(rnd, (GILT, GILT_MID, GILT_DIM), (4, 4, 1)))
    return img


def brass_stile():
    """Columns lit and shadowed by turns, so a 2px stile reads as a round bar, with a collar at each rung."""
    rnd = random.Random("stile")
    img = Image.new("RGBA", (16, 16))
    fill(img, 0, 0, 16, 16, lambda x, y: noise(rnd, (GILT, GILT_MID), (5, 1)) if x % 2 else
         noise(rnd, (GILT_MID, GILT_DIM), (1, 4)))
    for y in (1, 5, 9, 13):
        fill(img, 0, y, 16, y + 1, lambda x, _: (214, 174, 92) if x % 2 else GILT)
    return img


def ladder_icon(wood):
    """The ladder from in front, as blockbench/library_ladder.bbmodel stands: rail, rungs, castors."""
    rnd = random.Random("ladder")
    img = Image.new("RGBA", (16, 16))
    fill(img, 0, 2, 16, 3, lambda x, y: GILT if x % 5 else GILT_MID)
    for x0 in (1, 13):
        fill(img, x0, 0, x0 + 2, 14, lambda x, y: GILT if x == 0 else GILT_DIM)
        fill(img, x0, 14, x0 + 2, 16, lambda x, y: IRON[(x, y) == (0, 0)])
    for y0 in (1, 5, 9, 13):
        fill(img, 3, y0, 13, y0 + 1, lambda x, y: noise(rnd, wood, (0, 1, 3)))
    return img


def main():
    for name, img in (("block/globe", globe()), ("block/brass", brass()), ("block/brass_stile", brass_stile()),
                      ("item/library_ladder", ladder_icon(SPRUCE)),
                      ("item/dark_oak_library_ladder", ladder_icon(DARK_OAK))):
        img.save(TEXTURES / f"{name}.png")
        print(f"{name}.png: written")


if __name__ == "__main__":
    main()
