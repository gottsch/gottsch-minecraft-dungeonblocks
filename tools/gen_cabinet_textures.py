#!/usr/bin/env python3
"""Generate the Library Cabinet's front: library_cabinet.png, the shelves inside, and
library_cabinet_doors.png, the doors over them, and both in spruce. The rest of it is the Grand Bookcase's.

Run from the repo root. Every PNG is overwritten on every run, so change this script rather
than the images. The dark oak comes from gen_bookcase_textures.py; run this again if it changes.

The doors fill the middle 10x10, inside the 3px a bookcase's frame takes. Round them is plain
rail and stile, which shows only where the cabinet joins another case and has no frame there. The doors'
brass pulls are in the model.
"""
import random
from pathlib import Path

from PIL import Image

from gen_bookcase_textures import FRAME, GAP, VOID, W0, W1, W2, W3, W4, grain, in_spruce

OUT = Path("src/main/resources/assets/dungeonblocks/textures/block")
LAST = 15 - FRAME


def surround(rnd):
    img = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            if y == 0:
                c = W4  # a ledge, lit from above
            elif y == 15:
                c = W1
            else:
                c = grain(rnd, W2 if y in (1, 14) or x in (0, 15) else W3)
            img.putpixel((x, y), c)
    return img


def doors(img, rnd):
    # a sunk panel in each door, and a stile each where they meet, the right one in shadow
    columns = (W0, W2, W2, W4, W3, W1, W0, W2, W2, W4)
    for y in range(FRAME, LAST + 1):
        for i, base in enumerate(columns):
            if y in (FRAME, LAST):  # the doors' rails
                c = W4 if y == FRAME else W1
            elif y == FRAME + 1 and base in (W0, W2, W4):
                c = W0  # the panel is sunk: shadowed above
            elif y == LAST - 1 and base in (W0, W2, W4):
                c = W4  # and lit below
            else:
                c = base if base in (W0, W4) else grain(rnd, base)
            img.putpixel((FRAME + i, y), c)


def inside(img, rnd):
    for y in range(FRAME, LAST + 1):
        for x in range(FRAME, LAST + 1):
            if x in (FRAME, LAST) and y != 8:  # the case throws its shadow on the ends
                c = VOID
            elif y == 8:  # the shelf, its edge lit
                c = grain(rnd, W3)
            elif y == LAST:
                c = W1
            elif y in (FRAME, 9):  # under the top and the shelf
                c = VOID
            else:
                c = GAP if rnd.random() < 0.8 else W0
            img.putpixel((x, y), c)


def main():
    keys = {VOID: " ", GAP: ":", W0: ".", W1: "-", W2: "o", W3: "O", W4: "#"}
    for name, draw in (("library_cabinet", inside), ("library_cabinet_doors", doors)):
        img = surround(random.Random("cabinet"))  # alike in both
        draw(img, random.Random(name))
        img.save(OUT / f"{name}.png")
        in_spruce(img).save(OUT / f"spruce_{name}.png")
        for y in range(16):  # to read in a terminal
            print("".join(keys[img.getpixel((x, y))] for x in range(16)))
        print()


if __name__ == "__main__":
    main()
