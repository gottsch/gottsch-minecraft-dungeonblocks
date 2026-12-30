#!/usr/bin/env python3
"""Generate the Scroll Rack's rolled scroll: scroll_rack_scroll.png.

Run from the repo root. The PNG is overwritten on every run, so change this script rather than the
image. The colours are the scroll entity's own (tools/gen_scroll_textures.py), so a scroll in the rack
matches one lying on a table.

LAYOUT (32x32; the front end of the scroll is at 0 of every strip, LENGTH px long)
    (0, 0)  3 x LENGTH   lit, running down      (8, 0)  LENGTH x 3   lit, running right
    (3, 0)  3 x LENGTH   shaded, running down   (8, 3)  LENGTH x 3   shaded, running right
    (8, 8)  3 x 3        the rolled end
A scroll in the rack is turned 45 degrees, so two of its sides face up (lit) and two down (shaded).
The end is paler than the entity's: in the rack it is what you see most of.
"""
from pathlib import Path

from PIL import Image

from gen_scroll_textures import DARK, EDGE, PALE, RIBBON, RIBBON_D, ROLL_LO, SHADE

OUT = Path("src/main/resources/assets/dungeonblocks/textures/block/scroll_rack_scroll.png")
LENGTH = 15
WHITE = (253, 237, 227)  # the brightest of the entity's roll

# along the scroll from its front: the rim, the ribbon, then the paper
LIT = [EDGE, RIBBON, RIBBON, EDGE, PALE] + [WHITE] * (LENGTH - 5)
SHADED = [SHADE, RIBBON_D, RIBBON_D, SHADE] + [ROLL_LO] * (LENGTH - 4)
END = [[ROLL_LO, PALE, ROLL_LO],
       [PALE, DARK, PALE],
       [ROLL_LO, PALE, ROLL_LO]]


def main():
    img = Image.new("RGBA", (32, 32))
    for i in range(LENGTH):
        for w in range(3):
            img.putpixel((w, i), LIT[i] + (255,))
            img.putpixel((3 + w, i), SHADED[i] + (255,))
            img.putpixel((8 + i, w), LIT[i] + (255,))
            img.putpixel((8 + i, 3 + w), SHADED[i] + (255,))
    for y in range(3):
        for x in range(3):
            img.putpixel((8 + x, 8 + y), END[y][x] + (255,))
    img.save(OUT)
    print(OUT)


if __name__ == "__main__":
    main()
