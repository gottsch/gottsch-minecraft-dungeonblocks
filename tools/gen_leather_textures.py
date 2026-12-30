#!/usr/bin/env python3
"""Generate the armchairs' leather: armchair_leather.png, plain, and armchair_leather_tufted.png, buttoned.

Run from the repo root. Both PNGs are overwritten on every run, so change this script rather than
the images. The green is the desks' and chairs' (gen_desk_textures.py).

This is the first version, which the user chose over a smooth oxblood and a smooth green with brass
buttons. The display case is lined with the plain one.

Plain has a seam down its first and last columns: chairs joined into a settee show it between one
seat cushion and the next, and a lone chair's arms hide it. Tufted repeats every 8px, so a settee's
back runs on from block to block.
"""
import random
from pathlib import Path

from PIL import Image

BLOCK = Path("src/main/resources/assets/dungeonblocks/textures/block")
LEATHER = ((30, 54, 38), (36, 64, 44), (42, 73, 51))
CREASE, SHINE, BUTTON = (25, 45, 32), (50, 84, 59), (18, 33, 24)


def draw(pixel):
    img = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), pixel(x, y))
    return img


def main():
    rnd = random.Random("leather")

    def worn():
        return rnd.choice(LEATHER + (LEATHER[1],) * 3)

    def plain(x, y):
        return CREASE if x in (0, 15) else worn()

    def tufted(x, y):
        down, up = (x - y) % 8, (x + y) % 8  # the creases, crossing at every button
        if down == up == 0:
            return BUTTON
        if down == 0 or up == 0:
            return CREASE
        return SHINE if (x - y + 1) % 8 == 0 and up in (2, 3, 4) else worn()  # light on each pad's upper edge

    for name, pixel in (("armchair_leather", plain), ("armchair_leather_tufted", tufted)):
        img = draw(pixel)
        img.save(BLOCK / f"{name}.png")
        keys = {LEATHER[0]: ".", LEATHER[1]: ".", LEATHER[2]: ".", CREASE: "x", SHINE: "+", BUTTON: "O"}
        print(name)
        for y in range(16):
            print("".join(keys[img.getpixel((x, y))] for x in range(16)))


if __name__ == "__main__":
    main()
