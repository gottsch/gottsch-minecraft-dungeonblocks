#!/usr/bin/env python3
"""Generate the desks' tops: <wood>_desk_top.png, a leather writing surface in a wooden border.

Run from the repo root. Both PNGs are overwritten on every run, so change this script rather
than the images. The wood is vanilla's planks palette; the leather is the same on both.

2px of wood all round, then a line of gilt, then green leather. blockbench/desk.bbmodel cuts it
in three along the desk: the ends as drawn where a desk stops, or a piece from the middle where
it runs on, so rows 0-2 and 13-15 must be alike along their middle. The gilt line is also
sampled for the drawer pulls.
"""
import random
from pathlib import Path

from PIL import Image

BLOCK = Path("src/main/resources/assets/dungeonblocks/textures/block")
WOODS = {  # dark, mid, light
    "dark_oak": ((52, 33, 15), (66, 43, 20), (82, 54, 27)),
    "spruce": ((92, 66, 36), (114, 84, 48), (130, 98, 58)),
}
LEATHER = ((30, 54, 38), (36, 64, 44), (42, 73, 51))
GILT = ((168, 126, 52), (190, 146, 64))


def top(wood):
    rnd = random.Random("desk")
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            edge = min(x, y, 15 - x, 15 - y)
            if edge < 2:
                c = wood[2] if edge == 0 else wood[1]
                if rnd.random() < 0.2:
                    c = wood[0] if edge else wood[1]
            elif edge == 2:
                c = GILT[1] if (x + y) % 2 else GILT[0]
            else:
                c = rnd.choice(LEATHER + (LEATHER[1],) * 3)
            img.putpixel((x, y), c + (255,))
    return img


for name, wood in WOODS.items():
    top(wood).save(BLOCK / f"{name}_desk_top.png")
    print(f"{name}_desk_top.png")
