#!/usr/bin/env python3
"""Generate the wood panelling's sides: dark_oak_panelling_<part>.png and the same in spruce, a part
per PanellingBlock UP and DOWN. Its top and underside are the Grand Bookcase's.

Run from the repo root. Every PNG is overwritten on every run, so change this script rather
than the images. The dark oak, the cornice and the plinth come from gen_bookcase_textures.py,
so the trim runs on along a bookcase; run this again if they change there.

  bottom  dado rail, square panel, plinth
  middle  a raised panel, in a sunk frame that runs on above and below
  top     cornice, a raised panel, the head of the sunk frame
  single  cornice, square panel, plinth

Each panel is sunk between 2px stiles, so two blocks make a 4px one, with a raised field in
it. The field is a block's own, so a wall stacks them: only the sinking round them runs on.
The rail the frame stands on is the top of the bottom block: a middle block then
needs no foot, and need not know what lies two below it.
"""
import random
from pathlib import Path

from PIL import Image

from gen_bookcase_textures import W0, W1, W2, W3, W4, frame, grain, in_spruce

OUT = Path("src/main/resources/assets/dungeonblocks/textures/block")
PARTS = {"bottom": (True, False), "middle": (True, True), "top": (False, True), "single": (False, False)}  # up, down


def side(up, down):
    trim = frame(random.Random("frame"))  # as gen_bookcase_textures draws it
    rnd = random.Random("panelling")
    boards = [rnd.choice((W1, W1, W2)) for _ in range(16)]  # a shade per column, alike in every part
    # the sunk panel's first and last rows; past the block where it runs on
    head = -1 if up and down else 4
    foot = 16 if down else 12
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            if not up and y < 3 or not down and y > 12:
                img.putpixel((x, y), trim.getpixel((x, y)))
                continue
            if up and not down and y < 4:  # the sunk frame's foot, then the dado rail
                c = (W4, grain(rnd, W3), W4, W1)[y]
            elif x < 2 or x > 13 or y < head:  # stiles, and the rail under the cornice
                c = grain(rnd, W3) if x not in (0, 15) else W2
            elif x == 2 or y == head:  # the sinking: shadowed left and above, lit right and below
                c = W0
            elif x == 13 or y == foot:
                c = W4
            else:
                # the raised field, 1px in: lit left and above, shadowed right and below
                left, right, above, below = x == 4, x == 11, y == head + 2, y == foot - 2
                inside = 4 <= x <= 11 and head + 2 <= y <= foot - 2
                if not inside:
                    c = W1
                elif left or above:
                    c = W3
                elif right or below:
                    c = W1
                else:
                    c = grain(rnd, W2 if boards[x] == W2 else W1) if boards[x] == W1 else grain(rnd, W2)
            img.putpixel((x, y), c + (255,))
    return img


def main():
    keys = {W0: " ", W1: ".", W2: "-", W3: "o", W4: "#"}
    images = {}
    for part, (up, down) in PARTS.items():
        images[part] = img = side(up, down)
        img.save(OUT / f"dark_oak_panelling_{part}.png")
        in_spruce(img).save(OUT / f"spruce_panelling_{part}.png")
        data = [img.getpixel((x, y)) for x in range(16) for y in range(16)]
        print(f"{part}: mean luma {sum(0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in data) / 256:.1f}")
    for part in ("top", "middle", "bottom"):  # a wall three high and two wide, to read in a terminal
        for y in range(16):
            print("".join(keys[images[part].getpixel((x % 16, y))[:3]] for x in range(32)))


if __name__ == "__main__":
    main()
