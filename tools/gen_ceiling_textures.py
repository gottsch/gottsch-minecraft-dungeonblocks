#!/usr/bin/env python3
"""Generate the coffered ceiling's underside: dark_oak_coffered_ceiling.png, and the same in spruce.
Its sides and top are vanilla's planks.

Run from the repo root. Both PNGs are overwritten on every run, so change this script rather than the
images. The dark oak comes from gen_bookcase_textures.py; run this again if it changes.

One coffer to a block, so it fits a room of any size: half a beam round the edge, which the next
block completes, then two steps up to the panel, shadowed left and above and lit right and below as
the panelling is, and a gilt boss in the middle. All but the beams is a shade lighter than the
panelling's, as the game draws the underside of a block at half brightness.
"""
import random
from pathlib import Path

from PIL import Image

from gen_bookcase_textures import GILT, GILT_DIM, W0, W1, W2, W3, W4, grain, in_spruce

OUT = Path("src/main/resources/assets/dungeonblocks/textures/block/dark_oak_coffered_ceiling.png")


def main():
    rnd = random.Random("coffer")
    img = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            depth = min(x, 15 - x, y, 15 - y)
            shadowed = depth in (x, y)  # the left and upper sides, and the corners they share
            if depth == 0:
                c = grain(rnd, W3)
            elif depth == 1:
                c = W4 if rnd.random() < 0.75 else W3  # the beam's edge
            elif depth in (2, 4):
                c = W1 if shadowed else W4 if depth == 2 else W3
            elif depth == 3:
                c = grain(rnd, W3)
            elif depth == 7:
                c = GILT if y == 7 else GILT_DIM
            elif depth == 6:
                c = W1  # the boss's shadow, which sets it off
            else:
                c = grain(rnd, W2)
            img.putpixel((x, y), c)
    img.save(OUT)
    in_spruce(img).save(OUT.with_name("spruce_coffered_ceiling.png"))
    keys = {W0: " ", W1: ".", W2: "-", W3: "o", W4: "#", GILT: "$", GILT_DIM: "s"}
    for y in range(32):  # two by two, to read in a terminal
        print("".join(keys[img.getpixel((x % 16, y % 16))] for x in range(32)))
    data = [img.getpixel((x, y)) for x in range(16) for y in range(16)]
    print(f"mean luma {sum(0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in data) / 256:.1f}")


if __name__ == "__main__":
    main()
