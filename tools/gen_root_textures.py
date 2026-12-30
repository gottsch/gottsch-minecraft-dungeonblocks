#!/usr/bin/env python3
"""Generate the Thick Root's bark and cut-end textures; the Gnarled Root uses the same two.

Run from the repo root. Both PNGs are overwritten on every run, so change this script
rather than the images.

The palette is the hanging roots' (vanilla hanging_roots / rooted_dirt, which the mod's
Roots block already uses), so a thick root reads as the same root grown large. The bark is
heavier than those, though: its mean luma sits near 90, between mangrove log (69) and rooted
dirt (113), so a root pushing through a tufa wall (about 92) has the wall's weight.

Bark (thick_root.png): twisted fibres running the length of the root. Each pixel's shade comes
from a ridge function across the fibres, whose phase drifts along the length; every drift term
has a whole number of cycles in 16px, so the texture tiles both ways and a column of roots has
no seam. A few dark scars and clinging soil specks break the ridges up.

Cut end (thick_root_top.png): rings round a slightly off-centre pith, warped so they are not
compass-drawn, a 1px bark rim and one radial crack.
"""
import math
import random
from pathlib import Path

from PIL import Image

BLOCK = Path("src/main/resources/assets/dungeonblocks/textures/block")

# darkest to brightest
CREVICE = (66, 45, 30)
DARK = (89, 61, 41)
MID = (108, 73, 47)
BARK = (121, 85, 58)
RIDGE = (150, 108, 74)
LIGHT = (173, 125, 101)
PALE = (187, 151, 137)
SOIL = (78, 63, 39)

BARK_SHADES = [CREVICE, DARK, MID, BARK, RIDGE]
TAU = 2 * math.pi


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def bark(rnd):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    for y in range(16):
        for x in range(16):
            # drift of the fibres along the root: whole cycles in 16px, both axes
            drift = (1.8 * math.sin(TAU * y / 16 + 0.8 * math.sin(TAU * x / 16))
                     + 0.5 * math.sin(TAU * 2 * y / 16 + 1.7))
            v = math.cos(TAU * 3 * (x - drift) / 16)
            v += 0.2 * math.sin(TAU * 2 * y / 16 + TAU * x / 16)
            v += rnd.uniform(-0.12, 0.12)
            # the crevice is a narrow band at the bottom of the ridge, the crown a wider one
            i = 0 if v < -0.8 else 1 if v < -0.4 else 2 if v < 0.15 else 3 if v < 0.7 else 4
            px[x, y] = BARK_SHADES[i] + (255,)
    # scars: short dark slashes across a fibre
    for _ in range(3):
        x, y = rnd.randrange(16), rnd.randrange(16)
        for d in range(rnd.choice((2, 3))):
            px[(x + d) % 16, y] = CREVICE + (255,)
        px[x % 16, (y + 1) % 16] = DARK + (255,)
    # soil clinging in the crevices
    for _ in range(5):
        x, y = rnd.randrange(16), rnd.randrange(16)
        if px[x, y][:3] in (CREVICE, DARK):
            px[x, y] = SOIL + (255,)
    return img


def end(rnd):
    img = Image.new("RGBA", (16, 16))
    px = img.load()
    cx, cy = 7.2, 8.1
    crack = rnd.uniform(0, TAU)
    for y in range(16):
        for x in range(16):
            dx, dy = x + 0.5 - cx, y + 0.5 - cy
            r = math.hypot(dx, dy)
            a = math.atan2(dy, dx)
            r += 0.45 * math.sin(3 * a + 1.1) + 0.3 * math.sin(5 * a)
            edge = min(x, y, 15 - x, 15 - y)
            if edge == 0 or r > 7.6:
                c = CREVICE if rnd.random() < 0.3 else DARK
            elif r > 6.6:
                c = MID if rnd.random() < 0.8 else DARK
            elif r < 1.2:
                c = BARK
            else:
                c = (LIGHT, RIDGE, PALE, RIDGE)[int(r / 1.5) % 4]
            # one radial crack from the pith toward the rim
            diff = (a - crack + math.pi) % TAU - math.pi
            if 1.5 < r < 6.6 and abs(diff) * r < 0.5:
                c = DARK
            px[x, y] = c + (255,)
    return img


def main():
    rnd = random.Random(1907)
    for name, fn in (("thick_root", bark), ("thick_root_top", end)):
        img = fn(rnd)
        img.save(BLOCK / f"{name}.png")
        mean = sum(luma(p) for p in img.getdata()) / 256
        print(f"{name}.png  (mean luma {mean:.1f})")


if __name__ == "__main__":
    main()
