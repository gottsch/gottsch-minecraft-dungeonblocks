#!/usr/bin/env python3
"""Generate the parquet floors: <name>_<tile>.png, the nine slices of a 48x48 herringbone.

Run from the repo root. Every PNG is overwritten on every run, so change this script rather
than the images. Another wood is another row in WOODS.

Boards are 4px by 12px, laid in a herringbone that repeats every 24px. Every board of the 48 in
the pattern has its own shade and grain, so the floor repeats every three blocks. TILE is
col + 3 * row, as PatternTileBlock#tileAt.
"""
import random
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/dungeonblocks/textures/block")
SIZE, W, K = 48, 4, 3  # the pattern, a board's width, and its length in widths
N = SIZE // W
# joint, then the board shades darkest to brightest, near each wood's vanilla planks
WOODS = {"spruce_parquet": ((66, 47, 25), (90, 66, 37), (103, 77, 45), (115, 86, 50), (127, 96, 57), (139, 107, 66)),
         "dark_oak_parquet": ((26, 16, 8), (43, 27, 13), (53, 33, 16), (63, 41, 19), (74, 48, 24), (86, 58, 29))}


def board(px, py):
    """The board under a pixel, (across?, column, row), and the pixel's place (along, over) on it."""
    i, j = px // W, py // W
    d = (i - j) % (2 * K)
    if d < K:  # lies along x
        return (True, (i - d) % N, j), (d * W + px % W, py % W)
    run = 2 * K - 1 - d  # lies along y
    return (False, i, (j - run) % N), (run * W + py % W, px % W)


def pattern(name, colours):
    joint, *ramp = colours
    img = Image.new("RGBA", (SIZE, SIZE))
    for y in range(SIZE):
        for x in range(SIZE):
            which, (along, over) = board(x, y)
            rnd = random.Random(f"{name}{which}")
            tone = rnd.choice((1, 1, 2, 2, 2, 3))
            # streaks down the board: a start and length on each of its three rows of wood
            streaks = [(rnd.randrange(0, 9), rnd.randrange(3, 7), rnd.choice((-1, -1, 1))) for _ in range(3)]
            if along == K * W - 1 or over == W - 1:
                c = joint
            else:
                start, length, step = streaks[over]
                shade = tone + (step if start <= along < start + length else 0)
                if over == 0 and along % 5 != 3:  # the lit edge, broken so it is not a stripe
                    shade += 1
                c = ramp[max(0, min(len(ramp) - 1, shade))]
            img.putpixel((x, y), c + (255,))
    return img


def check(img, joint, slices):
    """Every board is one whole 11x3 piece of wood, ringed by joint, across block edges and the repeat."""
    floor = Image.new("RGBA", (SIZE * 2, SIZE * 2))  # laid as the game lays it, by position
    for bx in range(6):
        for bz in range(6):
            floor.paste(slices[bx % 3 + 3 * (bz % 3)], (16 * bx, 16 * bz))
    wood = {(x, y) for x in range(SIZE * 2) for y in range(SIZE * 2) if floor.getpixel((x, y))[:3] != joint}
    whole = 0
    while wood:
        todo, piece = [wood.pop()], []
        while todo:
            x, y = todo.pop()
            piece.append((x, y))
            for q in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)):
                if q in wood:
                    wood.remove(q)
                    todo.append(q)
        xs, ys = [p[0] for p in piece], [p[1] for p in piece]
        if min(xs) == 0 or min(ys) == 0 or max(xs) == SIZE * 2 - 1 or max(ys) == SIZE * 2 - 1:
            continue  # cut by the edge of the test floor
        size = (max(xs) - min(xs) + 1, max(ys) - min(ys) + 1)
        assert size in ((11, 3), (3, 11)) and len(piece) == 33, (size, len(piece))
        whole += 1
    return whole


def main():
    for name, colours in WOODS.items():
        img = pattern(name, colours)
        slices = [img.crop((16 * (t % 3), 16 * (t // 3), 16 * (t % 3) + 16, 16 * (t // 3) + 16)) for t in range(9)]
        whole = check(img, colours[0], slices)
        for t, tile in enumerate(slices):
            tile.save(OUT / f"{name}_{t}.png")
        data = [img.getpixel((x, y)) for x in range(SIZE) for y in range(SIZE)]
        luma = sum(0.299 * p[0] + 0.587 * p[1] + 0.114 * p[2] for p in data) / len(data)
        print(f"{name}: 9 textures, {whole} whole boards on a 6x6 floor, mean luma {luma:.1f}")
        for y in range(24):  # to read in a terminal
            print("".join(" .-+o#"[colours.index(img.getpixel((x, y))[:3])] for x in range(SIZE)))


if __name__ == "__main__":
    main()
