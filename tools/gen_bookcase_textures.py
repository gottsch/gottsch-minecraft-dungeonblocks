#!/usr/bin/env python3
"""Generate the Grand Bookcase's textures: the books, the frame, and the case's plain wood.

Run from the repo root. Every PNG is overwritten on every run, so change this script
rather than the images.

Books (grand_bookcase_<layer>_<column>.png): shelves 48px long, one drawing per layer cut
into three, so spines and shelf boards run on across block edges. Layers 0 and 2 hold two
rows of ordinary books, layer 1 a single row of tall folios. Every block ends in a shelf
board, so the cornice and plinth always fall in the same place whatever the height.

Frame (grand_bookcase_frame.png): cornice along the top, plinth along the bottom, uprights
at the sides, each FRAME px. ModBlockStateProvider#bookcase cuts strips from it by position;
where an upright runs on into the block above, its end is cut 8px along, from the middle.

Side (grand_bookcase_side.png) is a sunk panel between stiles, for the ends and back. It has
no rails, so it runs on up a tall case. Top (grand_bookcase_top.png) is plain boards.

Each is written again in spruce (spruce_grand_bookcase_*.png): the same drawing, its dark oak
swapped shade for shade (in_spruce). The panelling, ceiling and cabinet scripts do the same.
"""
import random
from pathlib import Path

from PIL import Image

BLOCK = Path("src/main/resources/assets/dungeonblocks/textures/block")
WIDTH = 48
FRAME = 3  # GrandBookcaseBlock's models use the same width

# dark oak, darkest to brightest
VOID = (22, 14, 9)
GAP = (33, 21, 12)
W0, W1, W2, W3, W4 = (46, 29, 14), (59, 37, 18), (71, 46, 23), (86, 57, 30), (108, 74, 41)
# the same seven in spruce, near its vanilla planks
SPRUCE = dict(zip((VOID, GAP, W0, W1, W2, W3, W4), (
    (44, 30, 17), (60, 42, 24), (88, 63, 34), (100, 76, 45), (120, 89, 52), (136, 103, 60), (162, 126, 78))))
GILT = (190, 146, 64)
GILT_DIM = (142, 104, 46)
PAPER = (196, 178, 138)
PAPER_DIM = (160, 141, 104)

# covers: (shadow, body, light)
COVERS = [
    ((74, 16, 22), (110, 26, 32), (140, 44, 46)),    # crimson
    ((24, 44, 30), (36, 66, 44), (54, 88, 60)),      # green
    ((24, 32, 58), (36, 48, 84), (56, 70, 110)),     # navy
    ((64, 38, 20), (94, 58, 32), (122, 80, 48)),     # tan leather
    ((44, 27, 18), (66, 42, 28), (88, 60, 42)),      # brown leather
    ((104, 74, 30), (138, 102, 46), (166, 128, 66)), # ochre
    ((50, 26, 48), (74, 40, 70), (98, 60, 92)),      # plum
    ((34, 34, 38), (52, 52, 58), (74, 74, 80)),      # black
]


def in_spruce(img):
    """The image with its dark oak turned to spruce, and everything else left as it is."""
    out = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            c = img.getpixel((x, y))
            out.putpixel((x, y), SPRUCE.get(c[:3], c[:3]) + c[3:])
    return out


class Shelf:
    """One row of books: `space` px of height above a 2px board, its top at `top`."""

    def __init__(self, img, rnd, top, space):
        self.img, self.rnd, self.top, self.space = img, rnd, top, space
        self.last = None

    def put(self, x, up, c):
        """A pixel `up` px above the board."""
        self.img.putpixel((x, self.top + self.space - 1 - up), c + (255,))

    def cover(self):
        c = self.rnd.choice([c for c in COVERS if c is not self.last])
        self.last = c
        return c

    def upright(self, x, w, h):
        shadow, body, light = self.cover()
        # gilt sparingly on the small books, where two bands each would turn a shelf to gold
        style = self.rnd.choice(("bands", "bands", "label", "plain") if h > 8 else ("one", "one", "bands", "plain", "plain"))
        for up in range(h):
            for i in range(w):
                c = shadow if i == w - 1 else light if i == 0 else body
                if style != "plain" and up in ((h - 2,) if style == "one" else (1, h - 2)):
                    c = GILT if i < w - 1 else GILT_DIM
                elif style == "bands" and h > 8 and up == h // 2:
                    c = shadow
                if style == "label" and h > 8 and h - 6 <= up <= h - 5 and 0 < i < w - 1:
                    c = PAPER if up == h - 5 else PAPER_DIM
                if up == h - 1 and i == w - 1:
                    c = shadow
                self.put(x + i, up, c)

    def leaning(self, x, w, h):
        """A book fallen back to the left against the one before it; takes w + 2 px."""
        shadow, body, light = self.cover()
        for up in range(h):
            at = x + 2 - min(2, up * 3 // h)
            for i in range(w):
                c = shadow if i == w - 1 else light if i == 0 else body
                self.put(at + i, up, GILT_DIM if up in (2, h - 3) else c)

    def stack(self, x, w):
        """Books lying flat, pages or spine out."""
        up = 0
        for n in range(max(1, self.space // 2 - 1)):
            shadow, body, light = self.cover()
            inset = self.rnd.randrange(2) if n else 0
            pages = self.rnd.random() < 0.4
            for i in range(w - inset):
                self.put(x + i, up, shadow)
                self.put(x + i, up + 1, (PAPER_DIM if pages else light) if 0 < i < w - inset - 1 else body)
            up += 2

    def fill(self):
        rnd, x, since = self.rnd, 0, 0
        tall = self.space > 8
        while x < WIDTH:
            left = WIDTH - x
            since += 1
            if since > 5 and left > 9 and rnd.random() < 0.45:
                since = 0
                if tall:
                    self.leaning(x, 3, self.space - 3)
                    x += 5
                else:
                    self.stack(x, 7)
                    x += 7
                continue
            w = rnd.choice((3, 3, 4, 4, 5) if tall else (2, 2, 3, 3, 4))
            if left - w < 2:
                w = left  # never a one-pixel book at the end
            self.upright(x, w, self.space - rnd.choice((1, 1, 2, 3) if tall else (0, 1, 1, 2)))
            x += w
        for i in range(WIDTH):
            y = self.top + self.space
            self.img.putpixel((i, y), (W4 if rnd.random() < 0.3 else W3) + (255,))
            self.img.putpixel((i, y + 1), (W0 if rnd.random() < 0.3 else W1) + (255,))


def books(rnd, rows):
    img = Image.new("RGBA", (WIDTH, 16), GAP + (255,))
    top = 0
    for space in rows:
        for x in range(WIDTH):  # the board above throws its shadow on the back
            img.putpixel((x, top), VOID + (255,))
        Shelf(img, rnd, top, space).fill()
        top += space + 2
    assert top == 16
    return img


def grain(rnd, base):
    ramp = (W0, W1, W2, W3, W4)
    i = ramp.index(base)
    r = rnd.random()
    return ramp[max(0, min(4, i + (1 if r < 0.12 else -1 if r > 0.82 else 0)))]


def frame(rnd):
    img = Image.new("RGBA", (16, 16), W2 + (255,))
    for y in range(16):
        for x in range(16):
            if y == 0:
                c = W4
            elif y == 1:  # dentils
                c = W3 if x % 4 < 2 else W0
            elif y == 2:
                c = grain(rnd, W1)
            elif y == 13:
                c = W4 if rnd.random() < 0.3 else W3
            elif y > 13:
                c = grain(rnd, W2 if y == 14 else W1)
            else:
                side = min(x, 15 - x)
                c = (W1, W3, W0)[side] if side < FRAME else W2
                if side == 1:
                    c = grain(rnd, W3)
            img.putpixel((x, y), c + (255,))
    return img


def side(rnd):
    """Long vertical grain: a shade per column, broken now and then."""
    img = Image.new("RGBA", (16, 16))
    for x in range(16):
        edge = min(x, 15 - x)
        base = W3 if edge < 2 else W0 if x == 2 else W4 if x == 13 else rnd.choice((W1, W2, W2))
        for y in range(16):
            img.putpixel((x, y), (grain(rnd, base) if edge != 2 else base) + (255,))
    return img


def top(rnd):
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        base = W0 if y % 8 == 7 else rnd.choice((W2, W2, W3))
        for x in range(16):
            img.putpixel((x, y), (base if base == W0 else grain(rnd, base)) + (255,))
    return img


def main():
    rnd = random.Random("grand_bookcase")
    for layer, rows in enumerate(((6, 6), (14,), (6, 6))):
        sheet = books(rnd, rows)
        for column in range(WIDTH // 16):
            part = sheet.crop((16 * column, 0, 16 * column + 16, 16))
            part.save(BLOCK / f"grand_bookcase_{layer}_{column}.png")
            in_spruce(part).save(BLOCK / f"spruce_grand_bookcase_{layer}_{column}.png")
        data = [sheet.getpixel((x, y))[:3] for y in range(16) for x in range(WIDTH)]
        print(f"layer {layer}: mean luma {sum(0.299 * r + 0.587 * g + 0.114 * b for r, g, b in data) / len(data):.1f}")
        keys = {VOID: " ", GAP: " ", GILT: "$", GILT_DIM: "s", PAPER: "=", PAPER_DIM: "-", W3: "_", W4: "_", W0: "~", W1: "~"}
        for n, (dark, body, light) in enumerate(COVERS):
            keys.update({dark: "|", body: "crgnbtoypk"[n] if n < 10 else "?", light: "crgnbtoypk"[n].upper()})
        for y in range(16):  # to read in a terminal
            print("".join(keys.get(c, "?") for c in data[y * WIDTH:(y + 1) * WIDTH]))
    for name, fn in (("frame", frame), ("side", side), ("top", top)):
        img = fn(random.Random(name))
        img.save(BLOCK / f"grand_bookcase_{name}.png")
        in_spruce(img).save(BLOCK / f"spruce_grand_bookcase_{name}.png")


if __name__ == "__main__":
    main()
