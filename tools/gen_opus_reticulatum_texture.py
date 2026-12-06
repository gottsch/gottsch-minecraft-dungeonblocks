"""
Generates opus_reticulatum.png, Roman masonry for the Catacombs' level 1: a wall of small square
tufa stones set on the diagonal, so their joints make a net of diamonds. The net repeats every 8px
both ways, so one 16px texture tiles with no seam. Each stone takes its own tone from the hewn
tufa ramp (keyed by where its centre falls in the tile, so a stone cut by the tile's edge is the
same stone on the other side), is lit along its upper-left edge and shaded along its lower-right,
and is grained pixel by pixel. Joints are tufa's dark pit colour, as on the Large Tufa Bricks, so
the block sits with them.

Deterministic (a fixed seed). Hand edits to the generated PNGs will be overwritten.
Run from the repo root:  python tools/gen_opus_reticulatum_texture.py
"""
import random

from PIL import Image

TEX = "src/main/resources/assets/dungeonblocks/textures/block/"

# ---------------------------------------------------------------------------------------------
# opus reticulatum
# ---------------------------------------------------------------------------------------------

# hewn tufa's ramp (see TUFA_SHADE in gen_deepslate_brick_textures.py): lit, face, joint
TUFA = [(110, 104, 89), (118, 111, 95), (126, 119, 102), (134, 126, 108)]
TUFA_LIT = 1.12
TUFA_SHADOW = 0.80
JOINT = (66, 61, 51)
NET = 8


def scale(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


def reticulatum():
    rng = random.Random(3301)
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    tones = {}
    for y in range(16):
        for x in range(16):
            u, v = (x + y) % NET, (x - y) % NET
            if u == 0 or v == 0:
                px[x, y] = JOINT + (255,)
                continue
            # the stone's centre, folded into the tile: the same stone on both sides of an edge
            a, b = (x + y) // NET, (x - y) // NET
            cu, cv = NET * a + NET // 2, NET * b + NET // 2
            key = (((cu + cv) // 2) % 16, ((cu - cv) // 2) % 16)
            if key not in tones:
                tones[key] = rng.choice(TUFA)
            c = tones[key]
            if u == 1:
                c = scale(c, TUFA_LIT)            # upper-left edge, toward the light
            elif u == NET - 1:
                c = scale(c, TUFA_SHADOW)         # lower-right edge
            elif v == NET - 1:
                c = scale(c, 1.05)                # upper-right edge
            elif v == 1:
                c = scale(c, 0.92)                # lower-left edge
            c = scale(c, rng.choice([0.95, 1.0, 1.0, 1.0, 1.04]))
            px[x, y] = c + (255,)
    im.save(TEX + "opus_reticulatum.png")


if __name__ == "__main__":
    reticulatum()
    print("wrote opus_reticulatum.png")
