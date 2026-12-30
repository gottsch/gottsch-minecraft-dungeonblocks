#!/usr/bin/env python3
"""Generate the amphora's entity texture (textures/entity/amphora.png).

Run from the repo root. The PNG is overwritten on every run, so change this script rather than
the image.

The amphora is painted box by box on the UV layout of AmphoraModel, as the cinerary urns are
(it borrows their painting helpers from gen_cinerary_urn_textures.py): each box lit by height,
rounded by column, its top shaded where the box above stands on it. Terracotta, a little paler
than the urn's so the two read apart, with a dark band painted round the body and a row of
terracotta dots in it, to break up the colour (incised rings, tried first, read as a toy top).
The handles share one set of UVs. It breaks into plain pot_shard.png, as the terracotta pots do.
"""
from pathlib import Path

import numpy as np
from PIL import Image

from gen_cinerary_urn_textures import cap, grain, paint, side

ENTITY = Path("src/main/resources/assets/dungeonblocks/textures/entity")

BASE = np.array((186.0, 114.0, 78.0))
SHADOW = np.array((72.0, 42.0, 30.0))

# name: (u, v, width, height, depth, brightness at the top, at the bottom of the sides)
BOXES = {
    "belly": (0, 0, 8, 6, 8, 1.06, 0.84),
    "foot": (0, 14, 6, 2, 6, 0.78, 0.72),
    "neck": (24, 22, 2, 3, 2, 0.90, 0.80),
    "shoulder": (0, 28, 6, 1, 6, 1.10, 1.06),
    "rim": (24, 28, 4, 1, 4, 1.08, 1.08),
    "handle_arm": (32, 0, 2, 1, 2, 1.06, 1.06),
    "handle_drop": (32, 4, 1, 2, 2, 0.96, 0.88),
}
# the painted band round the belly: its rows on the belly's sides, and its colour (the black
# urn's glaze), with a row of terracotta dots through it so it isn't a flat stripe
BAND_ROWS = (2, 3)
BAND = np.array((60, 46, 40))
# the width of the box standing on each box's top, where the top shows (below the belly each box
# is narrower than the one above it, so its top is hidden)
INNER = {"belly": 6, "shoulder": 2}


def amphora():
    rng = np.random.default_rng(1206)
    tex = np.zeros((64, 64, 4))
    for name, (u, v, w, h, d, top, bottom) in BOXES.items():
        paint(tex, u + d, v, cap(rng, w, d, INNER.get(name, 0), top), BASE, SHADOW)
        paint(tex, u + d + w, v, np.full((d, w), 0.56) * grain(rng, (d, w)), BASE, SHADOW)
        x = u
        for face_w in (d, w, d, w):
            shades = side(rng, face_w, h, top, bottom)
            paint(tex, x, v + d, shades, BASE, SHADOW)
            if name == "belly":
                for row in BAND_ROWS:
                    for col in range(face_w):
                        lit = shades[row, col]
                        dot = row == BAND_ROWS[0] and col % 3 == 1
                        colour = BASE * lit * 0.9 if dot else BAND * lit
                        tex[v + d + row, x + col, :3] = np.clip(colour, 0.0, 255.0)
            x += face_w
    Image.fromarray(np.round(tex).astype(np.uint8), "RGBA").save(ENTITY / "amphora.png")


if __name__ == "__main__":
    amphora()
    print("wrote amphora.png")
