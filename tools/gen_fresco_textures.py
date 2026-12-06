"""
Generates the fresco textures, a fresh and a faded one per scene:

    block/<scene>_fresco            64x48: 4 blocks wide, 3 tall, 16 texels a block
    block/faded_<scene>_fresco
    item/<scene>_fresco, item/faded_<scene>_fresco   16x16 icons: the panel shrunk, 4:3 kept

A fresco is a TapestryBlock (FrescoBlock) with a flat painted panel instead of cloth on a rod:
its part models each take their 16x16 window of the one sprite, exactly as the tapestries do, so
the scene is drawn whole here and never sliced by hand. Generated PNGs are overwritten on every
run: fix this script rather than hand-editing them. Run from the repo root:

    python tools/gen_fresco_textures.py

THE LOOK
--------
Painted plaster in the catacombs' "linear style": a cream ground framed by a broad band of red
ochre, a thin plaster gap and a thin green line, with the figures painted freely on the ground in
a few earth colours, blue and green. Each colour is laid flat and then given a darker shade on its
lower right and a lighter one on its upper left, so a figure has form without the brushwork of a
real painting (cartoon shorthand reads as a child's drawing - memory tapestry/necromancer notes).
The plaster is mottled pixel by pixel so the ground is never a flat fill.

FADED
-----
The same painting, centuries on: every colour pulled toward the plaster and greyed, water stains
running down from the top edge, and patches where the paint layer has flaked off to the rough
grey-tan plaster under it - in the ground and the frame, never across a figure, so the scene
still reads.

SCENES
------
- lich, mummy, demon: the evil ones for Dungeons2's catacombs, each on its own Pompeian ground
  (black, Egyptian ochre, smoke over fire) so a gallery of them doesn't read as one colour. See
  each scene function's docstring.
- peacock: a peacock in profile walking left, its long tail trailing behind it with eyespots,
  between two vine scrolls rising from the ground line with leaves and red flowers - the bird of
  paradise and immortality, the commonest catacomb motif after the Good Shepherd.
"""
import random

from PIL import Image, ImageDraw

BLOCK = "src/main/resources/assets/dungeonblocks/textures/block/"
ITEM = "src/main/resources/assets/dungeonblocks/textures/item/"
W, H = 64, 48

PLASTER = (226, 214, 188)
PLASTER_D = (212, 198, 170)
ROUGH = (168, 154, 128)          # the arriccio under the paint, where it has flaked away
OCHRE_RED, OCHRE_RED_D = (168, 72, 50), (132, 54, 40)
LINE_GREEN = (98, 124, 90)
BLUE, BLUE_D, BLUE_L = (44, 78, 146), (30, 52, 104), (84, 122, 186)
TEAL = (52, 120, 118)
TAIL, TAIL_D, TAIL_L = (64, 112, 66), (42, 80, 48), (98, 146, 86)
EYE_GOLD, EYE_BLUE = (206, 166, 70), (38, 62, 128)
YELLOW_OCHRE = (196, 146, 72)
BROWN, BROWN_D = (118, 82, 52), (84, 58, 38)
LEAF, LEAF_D = (86, 124, 68), (60, 92, 50)
FLOWER = (178, 60, 48)
GROUND, GROUND_D = (150, 128, 92), (122, 102, 72)


def frame(img, band=OCHRE_RED, band_d=OCHRE_RED_D, line=LINE_GREEN):
    d = ImageDraw.Draw(img)
    d.rectangle((0, 0, W - 1, H - 1), outline=band)
    d.rectangle((1, 1, W - 2, H - 2), outline=band)
    d.line((1, H - 2, W - 2, H - 2), fill=band_d)              # the band's lower edge, shaded
    d.rectangle((3, 3, W - 4, H - 4), outline=line)


def plaster(rnd, base=PLASTER, mottle=PLASTER_D):
    """The painted ground: one colour, mottled pixel by pixel so it is never a flat fill."""
    img = Image.new("RGBA", (W, H), base + (255,))
    for y in range(H):
        for x in range(W):
            if rnd.random() < 0.18:
                img.putpixel((x, y), mottle + (255,))
    return img


class _Solid:
    """An ImageDraw onto a mask whose shapes fill with 255 unless told otherwise: ImageDraw's own
    default only outlines an ellipse or rectangle, which left half of every figure unpainted."""

    def __init__(self, draw):
        self._draw = draw

    def __getattr__(self, name):
        method = getattr(self._draw, name)
        return lambda *args, **kwargs: method(*args, **{"fill": 255, **kwargs})


def figure(img, fig, draw, colour, dark=None, light=None, solid=True):
    """Paint a shape: `draw` draws it onto a mask; it is filled with `colour`, given form with
    shade(), and added to the figure mask (what fading must never flake) when `solid`."""
    mask = Image.new("L", (W, H), 0)
    draw(_Solid(ImageDraw.Draw(mask)))
    for y in range(H):
        for x in range(W):
            if mask.getpixel((x, y)):
                img.putpixel((x, y), colour + (255,))
    if dark:
        shade(img, mask, dark, light)
    if solid:
        fig.paste(255, mask=mask)
    return mask


def mirror(points):
    return [(W - 1 - x, y) for x, y in points]


def shade(img, mask, dark, light):
    """Give the shape in `mask` a darker lower-right edge and a lighter upper-left one."""
    out = []
    for y in range(H):
        for x in range(W):
            if not mask.getpixel((x, y)):
                continue
            if x + 1 < W and y + 1 < H and (not mask.getpixel((x + 1, y)) or not mask.getpixel((x, y + 1))):
                out.append((x, y, dark))
            elif x > 0 and y > 0 and (not mask.getpixel((x - 1, y)) or not mask.getpixel((x, y - 1))):
                if light:
                    out.append((x, y, light))
    for x, y, c in out:
        img.putpixel((x, y), c + (255,))


def vine(d, f, x0, y0, side, rnd):
    """A vine scroll rising from the ground line at x0 and curling over toward `side`."""
    pts = []
    x, y = x0, y0
    for i in range(16):
        pts.append((x, y))
        y -= 1
        if i > 6 and i % 2 == 0:
            x += side
    for i in range(5):
        x += side
        pts.append((x, y))
        if i % 2:
            y += 1
    d.line(pts, fill=BROWN, width=1)
    f.line(pts, fill=255, width=1)
    for i, (px, py) in enumerate(pts):
        if i % 3 == 1:
            lx = px + (1 if i % 6 == 1 else -1)
            d.rectangle((min(px, lx), py - 1, max(px, lx), py), fill=LEAF)
            d.point((lx, py), fill=LEAF_D)
            f.rectangle((min(px, lx), py - 1, max(px, lx), py), fill=255)
        if i % 5 == 3:
            fx = px + (-2 if i % 2 else 2)
            d.point([(fx, py), (fx, py - 1), (fx + 1, py - 1)], fill=FLOWER)
            f.point([(fx, py), (fx, py - 1), (fx + 1, py - 1)], fill=255)
    # the curl at the end
    ex, ey = pts[-1]
    d.point([(ex + side, ey + 1), (ex + side, ey + 2), (ex, ey + 2)], fill=BROWN)


def peacock_scene():
    """Returns the painted panel (without the frame) and the mask of figure pixels."""
    rnd = random.Random("peacock")
    img = plaster(rnd)
    d = ImageDraw.Draw(img)
    fig = Image.new("L", (W, H), 0)
    f = ImageDraw.Draw(fig)

    # the ground line, with a few tufts
    d.rectangle((7, 38, 56, 39), fill=GROUND)
    d.line((7, 39, 56, 39), fill=GROUND_D)
    for x in (10, 15, 47, 53):
        d.point([(x, 37), (x - 1, 36), (x + 1, 36)], fill=LEAF)

    vine(d, f, 9, 37, 1, rnd)
    vine(d, f, 57, 37, -1, rnd)

    # the tail: a long wedge trailing down and back from the rump, feathers drawn along it
    tail = Image.new("L", (W, H), 0)
    ImageDraw.Draw(tail).polygon([(31, 25), (36, 23), (50, 30), (52, 36), (46, 37), (33, 31)], fill=255)
    for y in range(H):
        for x in range(W):
            if tail.getpixel((x, y)):
                img.putpixel((x, y), (TAIL if (x + y) % 3 else TAIL_D) + (255,))
    shade(img, tail, TAIL_D, TAIL_L)
    for ex, ey in ((40, 28), (45, 31), (48, 34), (43, 34), (37, 30)):
        d.point([(ex, ey - 1), (ex - 1, ey), (ex + 1, ey), (ex, ey + 1)], fill=EYE_GOLD)
        d.point((ex, ey), fill=EYE_BLUE)
    fig.paste(255, mask=tail)

    # the legs, under the body
    for lx in (25, 28):
        d.line((lx, 31, lx, 37), fill=BROWN_D)
        d.point((lx - 1, 37), fill=BROWN_D)
    f.line((25, 31, 25, 37), fill=255)
    f.line((28, 31, 28, 37), fill=255)

    # the body, neck and head in blue
    body = Image.new("L", (W, H), 0)
    b = ImageDraw.Draw(body)
    b.ellipse((20, 23, 33, 32), fill=255)
    b.line([(23, 25), (22, 22), (21, 19), (20, 16)], fill=255, width=3)
    b.ellipse((17, 12, 22, 16), fill=255)
    for y in range(H):
        for x in range(W):
            if body.getpixel((x, y)):
                img.putpixel((x, y), BLUE + (255,))
    shade(img, body, BLUE_D, BLUE_L)
    # the folded wing, teal-green over the blue
    d.ellipse((25, 25, 32, 30), fill=TEAL)
    d.line((26, 30, 32, 28), fill=TAIL_D)
    fig.paste(255, mask=body)

    # beak, eye, crest
    d.point([(16, 14), (15, 14)], fill=YELLOW_OCHRE)
    d.point((18, 13), fill=PLASTER)
    d.point((18, 14), fill=BROWN_D)
    for cx, cy in ((18, 9), (20, 9), (22, 10)):
        d.line((cx, cy + 1, 19 + (cx - 18) // 2, 12), fill=BLUE_D)
        d.point((cx, cy), fill=EYE_GOLD)
        f.point((cx, cy), fill=255)
    frame(img)
    return img, fig


def faded(img, fig, rnd):
    """The painting centuries on: paint pulled toward the plaster, stains, flaked patches."""
    out = img.copy()
    for y in range(H):
        for x in range(W):
            r, g, b, a = out.getpixel((x, y))
            grey = (r + g + b) / 3
            r, g, b = (0.55 * v + 0.25 * grey + 0.20 * p for v, p in zip((r, g, b), PLASTER))
            out.putpixel((x, y), (round(r), round(g), round(b), a))
    # water stains: faint, short, broken runs from the top edge that thin out as they go - solid
    # full-length streaks read as painted stripes (the rust stage notes)
    for _ in range(4):
        x = rnd.randrange(4, W - 4)
        length = rnd.randrange(5, 12)
        for y in range(1, length):
            if rnd.random() < 0.25 + 0.5 * y / length:
                continue
            x += rnd.choice([0, 0, 0, 1, -1])
            r, g, b, a = out.getpixel((x, y))
            k = 0.93 + 0.05 * y / length
            out.putpixel((x, y), (round(r * k), round(g * k * 0.98), round(b * k * 0.94), a))
    # flaked patches, never over a figure
    for _ in range(9):
        cx, cy = rnd.randrange(W), rnd.randrange(H)
        for _ in range(rnd.randrange(6, 18)):
            x = max(0, min(W - 1, cx + rnd.randint(-3, 3)))
            y = max(0, min(H - 1, cy + rnd.randint(-2, 2)))
            if not fig.getpixel((x, y)):
                out.putpixel((x, y), (ROUGH if rnd.random() < 0.8 else PLASTER_D) + (255,))
    return out


def icon(img):
    """The whole panel at 16x12, box-filtered, centred - a flat item icon."""
    out = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    out.alpha_composite(img.resize((16, 12), Image.BOX), (0, 2))
    return out


# -- lich --------------------------------------------------------------------------------------

BLACK_GROUND, BLACK_MOTTLE = (40, 36, 38), (48, 43, 45)
FLOOR, FLOOR_L = (58, 52, 50), (76, 68, 64)
ROBE, ROBE_D, ROBE_L = (92, 52, 96), (62, 34, 66), (126, 80, 128)
BONE, BONE_D = (214, 206, 178), (168, 160, 136)
SOCKET = (30, 26, 28)
SOUL_GREEN, SOUL_GREEN_D, GLOW = (130, 226, 130), (70, 160, 90), (42, 92, 58)
GOLD, GOLD_D = (200, 160, 66), (150, 112, 40)
STAFF, STAFF_D = (100, 74, 50), (70, 52, 36)


def rising_skeleton(img, fig, x0):
    """A skeleton clawing up out of the floor at x0: skull, arms raised, ribs, the rest still below."""
    d = ImageDraw.Draw(img)
    figure(img, fig, lambda m: m.rectangle((x0 + 2, 27, x0 + 5, 30)), BONE, BONE_D)
    d.point([(x0 + 3, 28), (x0 + 5, 28)], fill=SOCKET)
    d.line((x0 + 3, 30, x0 + 4, 30), fill=BONE_D)
    figure(img, fig, lambda m: m.line([(x0 + 1, 33), (x0, 30), (x0 - 1, 26)], fill=255), BONE)
    figure(img, fig, lambda m: m.line([(x0 + 6, 33), (x0 + 7, 30), (x0 + 8, 26)], fill=255), BONE)
    d.point([(x0 - 2, 25), (x0 - 1, 25), (x0 + 8, 25), (x0 + 9, 25)], fill=BONE_D)   # fingers
    for y in (32, 34, 36):
        figure(img, fig, lambda m, y=y: m.line((x0 + 1, y, x0 + 6, y), fill=255), BONE)
    figure(img, fig, lambda m: m.line((x0 + 3, 31, x0 + 3, 37), fill=255), BONE_D)
    d.line((x0 - 1, 37, x0 + 8, 37), fill=FLOOR_L)                                       # turned earth


def lich_scene():
    """A crowned lich in a ragged robe, arms raised over green soul-fire, a skull-topped staff in
    one hand, the dead clawing up out of the floor on either side. Black ground, as Pompeii's
    black rooms were painted."""
    rnd = random.Random("lich")
    img = plaster(rnd, BLACK_GROUND, BLACK_MOTTLE)
    d = ImageDraw.Draw(img)
    fig = Image.new("L", (W, H), 0)

    d.rectangle((4, 38, 59, 43), fill=FLOOR)
    d.line((4, 38, 59, 38), fill=FLOOR_L)
    # the soul-fire halo behind it: a dithered ring of green
    for y in range(4, 38):
        for x in range(4, 60):
            dist = ((x - 31.5) ** 2 + (y - 19) ** 2) ** 0.5
            if 13 <= dist <= 15 and (x + y) % 2 == 0:
                img.putpixel((x, y), GLOW + (255,))
            elif 15 < dist <= 17 and (x + y) % 3 == 0:
                img.putpixel((x, y), (34, 62, 44, 255))
    # green flames licking along the floor
    for x in range(6, 58):
        if rnd.random() < 0.35:
            h = rnd.randint(1, 3)
            d.line((x, 37, x, 37 - h), fill=SOUL_GREEN_D)
            img.putpixel((x, 37 - h), SOUL_GREEN + (255,))
    rising_skeleton(img, fig, 8)
    rising_skeleton(img, fig, 49)

    # the staff, then the lich in front of it
    figure(img, fig, lambda m: m.line((46, 8, 46, 38), fill=255), STAFF, STAFF_D)
    figure(img, fig, lambda m: m.rectangle((45, 4, 47, 7)), BONE, BONE_D)
    d.point([(45, 5), (47, 5)], fill=SOCKET)
    img.putpixel((46, 4), SOUL_GREEN + (255,))
    hem = [(20, 38)] + [(x, 38 if (x // 2) % 2 else 36) for x in range(21, 43)] + [(43, 38)]
    figure(img, fig, lambda m: m.polygon([(27, 17), (36, 17), (39, 28)] + hem[::-1] + [(24, 28)], fill=255),
           ROBE, ROBE_D, ROBE_L)
    figure(img, fig, lambda m: m.polygon([(28, 18), (24, 20), (16, 11), (18, 9), (26, 16)], fill=255),
           ROBE, ROBE_D, ROBE_L)
    figure(img, fig, lambda m: m.polygon([(35, 18), (39, 20), (45, 16), (44, 13), (36, 16)], fill=255),
           ROBE, ROBE_D, ROBE_L)
    figure(img, fig, lambda m: m.rectangle((15, 7, 17, 9)), BONE, BONE_D)
    figure(img, fig, lambda m: m.rectangle((44, 13, 46, 15)), BONE, BONE_D)
    for x, y in ((16, 6), (15, 5), (16, 4), (17, 5), (16, 5)):                  # fire in its hand
        img.putpixel((x, y), (SOUL_GREEN if (x, y) != (16, 5) else (200, 250, 190)) + (255,))
    # the ribcage showing where the robe hangs open
    figure(img, fig, lambda m: m.polygon([(30, 18), (33, 18), (32, 27), (31, 27)], fill=255), SOCKET)
    for y in (19, 21, 23, 25):
        d.line((30 + (y - 19) // 4, y, 33 - (y - 19) // 4, y), fill=BONE_D)
    # hood, skull, crown
    figure(img, fig, lambda m: m.ellipse((26, 7, 37, 19)), ROBE_D, None)
    figure(img, fig, lambda m: m.ellipse((28, 9, 35, 17)), BONE, BONE_D)
    d.rectangle((29, 12, 30, 13), fill=SOCKET)
    d.rectangle((33, 12, 34, 13), fill=SOCKET)
    d.point([(30, 12), (33, 12)], fill=SOUL_GREEN)
    d.point((31, 14), fill=SOCKET)
    d.point([(29, 16), (31, 16), (33, 16)], fill=SOCKET)
    d.line((28, 9, 35, 9), fill=GOLD)
    d.point([(28, 8), (31, 7), (32, 7), (31, 8), (32, 8), (35, 8)], fill=GOLD)
    d.point([(28, 7), (35, 7)], fill=GOLD_D)
    frame(img, line=YELLOW_OCHRE)
    return img, fig


# -- mummy -------------------------------------------------------------------------------------

EGYPT_GROUND, EGYPT_MOTTLE = (198, 160, 98), (188, 150, 90)
SAND, SAND_D = (150, 110, 62), (126, 92, 50)
LAPIS, LAPIS_D = (44, 70, 140), (30, 48, 100)
CASE_GOLD, CASE_GOLD_D, CASE_GOLD_L = (204, 160, 64), (150, 110, 40), (232, 196, 104)
WRAP, WRAP_D, WRAP_L, WRAP_SEAM = (206, 196, 166), (150, 138, 108), (228, 220, 194), (172, 160, 128)
EGYPT_RED = (150, 54, 38)
INK = (44, 36, 30)
EMBER = (226, 70, 40)
ALABASTER, ALABASTER_D = (220, 210, 182), (176, 164, 136)
GLYPHS = [
    [".#.", "#.#", ".#.", ".#.", "###"],     # ankh, upside down reads as nothing - drawn upright below
    ["...", "###", "#.#", "###", "..."],      # eye
    [".#.", "##.", ".##", ".#.", "#.#"],      # bird
    ["#.#", ".#.", "#.#", ".#.", "#.#"],      # water
    [".#.", ".#.", ".#.", ".#.", "###"],      # staff
]


def mummy_scene():
    """A mummy lurching out of its painted sarcophagus with its arms out, one eye burning, past
    two canopic jars, under a band of hieroglyphs. Egyptian ochre ground."""
    rnd = random.Random("mummy")
    img = plaster(rnd, EGYPT_GROUND, EGYPT_MOTTLE)
    d = ImageDraw.Draw(img)
    fig = Image.new("L", (W, H), 0)

    d.rectangle((4, 38, 59, 43), fill=SAND)
    d.line((4, 39, 59, 39), fill=SAND_D)
    # the hieroglyph band
    d.rectangle((4, 4, 59, 11), fill=(214, 182, 120))
    d.line((4, 11, 59, 11), fill=EGYPT_RED)
    inks = [LAPIS, EGYPT_RED, INK]
    for i, x in enumerate(range(6, 57, 5)):
        glyph = GLYPHS[rnd.randrange(len(GLYPHS))]
        if glyph is GLYPHS[0]:
            glyph = glyph[::-1]
        for gy, row in enumerate(glyph):
            for gx, c in enumerate(row):
                if c == "#":
                    img.putpixel((x + gx, 5 + gy), inks[i % 3] + (255,))

    # the sarcophagus, standing open-mouthed at the right
    figure(img, fig, lambda m: (m.ellipse((42, 13, 54, 22)), m.rectangle((43, 18, 53, 38))),
           CASE_GOLD, CASE_GOLD_D, CASE_GOLD_L)
    for x in range(43, 54, 2):                                                  # the headdress
        d.line((x, 14, x, 21), fill=LAPIS)
    figure(img, fig, lambda m: m.ellipse((45, 14, 51, 21)), CASE_GOLD, CASE_GOLD_D)
    d.line((46, 17, 47, 17), fill=INK)
    d.line((49, 17, 50, 17), fill=INK)
    d.point([(45, 17), (51, 17)], fill=LAPIS)
    for y, c in ((23, EGYPT_RED), (24, LAPIS), (25, CASE_GOLD_L), (26, LAPIS)):  # collar
        d.line((44, y, 52, y), fill=c)
    d.line((45, 29, 51, 31), fill=CASE_GOLD_D)                                  # crossed arms
    d.line((45, 31, 51, 29), fill=CASE_GOLD_D)
    for y in range(33, 38, 2):
        d.point((48, y), fill=LAPIS)

    # two canopic jars, a jackal's head and a man's
    for x0, head in ((6, "jackal"), (11, "man")):
        figure(img, fig, lambda m, x0=x0: m.ellipse((x0, 31, x0 + 4, 38)), ALABASTER, ALABASTER_D)
        if head == "jackal":
            figure(img, fig, lambda m, x0=x0: m.rectangle((x0 + 1, 28, x0 + 3, 30)), INK)
            d.point([(x0 + 1, 27), (x0 + 3, 27)], fill=INK)
        else:
            figure(img, fig, lambda m, x0=x0: m.rectangle((x0 + 1, 28, x0 + 3, 30)), LAPIS, LAPIS_D)
            d.point((x0 + 2, 29), fill=CASE_GOLD)

    # the mummy
    def mummy(m):
        m.ellipse((22, 12, 28, 19))
        m.polygon([(21, 18), (29, 18), (30, 29), (20, 29)])
        m.polygon([(21, 29), (24, 29), (20, 38), (17, 38)])                     # the leg stepping out
        m.rectangle((25, 29, 28, 38))
        m.rectangle((12, 19, 22, 21))                                           # arms reaching left
        m.rectangle((13, 22, 22, 24))
    mask = figure(img, fig, mummy, WRAP, WRAP_D, WRAP_L)
    for y in range(H):
        for x in range(W):
            if mask.getpixel((x, y)) and (y + x // 3) % 3 == 0:     # wrapped bands, stepping
                img.putpixel((x, y), WRAP_SEAM + (255,))
    d.line((14, 25, 14, 28), fill=WRAP)                                         # a loose bandage
    d.point([(15, 29), (15, 30)], fill=WRAP_D)
    d.line((22, 15, 25, 15), fill=INK)                                          # the eye slit
    d.point((23, 15), fill=EMBER)
    frame(img, band=LAPIS, band_d=LAPIS_D, line=EGYPT_RED)
    return img, fig


# -- demon -------------------------------------------------------------------------------------

SMOKE_TOP, SMOKE_LOW = (44, 26, 26), (138, 58, 30)
CRIMSON, CRIMSON_D, CRIMSON_L = (164, 40, 34), (110, 24, 24), (206, 76, 54)
LEG, HOOF = (120, 30, 28), (36, 28, 28)
WING, WING_RIB = (58, 24, 30), (28, 14, 16)
HORN, HORN_D = (222, 204, 164), (170, 150, 110)
FLAME_Y, FLAME_O, FLAME_R = (246, 200, 90), (226, 120, 44), (170, 52, 30)
SOUL, SOUL_D = (184, 208, 214), (136, 160, 170)
IRON = (62, 58, 64)


SOUL_SHAPE = ["#...#",
              "#.#.#",
              ".###.",
              ".###.",
              "..#..",
              "..+..",
              "...+."]


def soul(img, fig, x0, y0):
    """A small pale ghost with its arms thrown up beside its head, trailing off into a wisp."""
    for gy, row in enumerate(SOUL_SHAPE):
        for gx, c in enumerate(row):
            if c != ".":
                img.putpixel((x0 + gx, y0 + gy), (SOUL if c == "#" else SOUL_D) + (255,))
                fig.putpixel((x0 + gx, y0 + gy), 255)


def demon_scene():
    """A horned, bat-winged demon over a pit of fire, a trident in one hand and a struggling soul
    in the other, two more souls fleeing. Smoke darkening upward from the firelight."""
    rnd = random.Random("demon")
    img = Image.new("RGBA", (W, H))
    for y in range(H):
        t = y / (H - 1)
        base = tuple(round(a + (b - a) * t * t) for a, b in zip(SMOKE_TOP, SMOKE_LOW))
        for x in range(W):
            k = rnd.choice([0.94, 1.0, 1.0, 1.0, 1.05])
            img.putpixel((x, y), tuple(min(255, round(c * k)) for c in base) + (255,))
    d = ImageDraw.Draw(img)
    fig = Image.new("L", (W, H), 0)

    # the wings, behind everything; ribs from the shoulder out to each scallop
    left = [(28, 17), (9, 6), (6, 12), (9, 14), (8, 19), (12, 20), (13, 25), (18, 23), (27, 22)]
    for pts in (left, mirror(left)):
        figure(img, fig, lambda m, pts=pts: m.polygon(pts, fill=255), WING, WING_RIB)
        for tip in pts[1:8:2]:
            d.line((pts[0], tip), fill=WING_RIB)

    # the fire, rising from the bottom over the floor
    for x in range(4, 60):
        h = 5 + round(3 * abs(((x * 7) % 11) - 5) / 5) + rnd.randint(0, 3)
        for y in range(43 - h, 44):
            depth = (y - (43 - h)) / h
            c = FLAME_R if depth < 0.3 else FLAME_O if depth < 0.65 else FLAME_Y
            img.putpixel((x, y), c + (255,))
    soul(img, fig, 7, 24)
    soul(img, fig, 52, 26)

    # the trident, then the demon
    figure(img, fig, lambda m: (m.line((22, 7, 22, 38), fill=255), m.line((20, 7, 24, 7), fill=255),
                                m.line((20, 4, 20, 7), fill=255), m.line((24, 4, 24, 7), fill=255),
                                m.line((22, 4, 22, 7), fill=255)), IRON)
    legs = [(28, 29), (31, 29), (30, 34), (29, 38), (26, 38), (28, 34)]
    for pts in (legs, mirror(legs)):
        figure(img, fig, lambda m, pts=pts: m.polygon(pts, fill=255), LEG, CRIMSON_D)
    d.line((26, 38, 29, 38), fill=HOOF)
    d.line((34, 38, 37, 38), fill=HOOF)
    figure(img, fig, lambda m: m.polygon([(26, 16), (37, 16), (38, 20), (35, 26), (34, 29), (29, 29), (28, 26), (25, 20)],
                                         fill=255), CRIMSON, CRIMSON_D, CRIMSON_L)
    figure(img, fig, lambda m: m.polygon([(27, 17), (25, 18), (21, 27), (23, 28), (27, 21)], fill=255),
           CRIMSON, CRIMSON_D, CRIMSON_L)
    figure(img, fig, lambda m: m.polygon(mirror([(27, 17), (25, 18), (21, 27), (23, 28), (27, 21)]), fill=255),
           CRIMSON, CRIMSON_D, CRIMSON_L)
    d.line((28, 20, 30, 21), fill=CRIMSON_D)                                    # the chest's two halves
    d.line((35, 20, 33, 21), fill=CRIMSON_D)
    d.line((31, 23, 31, 26), fill=CRIMSON_D)
    figure(img, fig, lambda m: m.rectangle((21, 26, 23, 28)), CRIMSON_D)       # the fist on the trident
    soul(img, fig, 39, 27)                                                      # the soul in its grip
    figure(img, fig, lambda m: m.rectangle((40, 26, 42, 28)), CRIMSON_D)
    # the head, horns, eyes, fangs
    figure(img, fig, lambda m: m.ellipse((28, 8, 35, 16)), CRIMSON, CRIMSON_D, CRIMSON_L)
    horn = [(29, 9), (27, 6), (25, 3), (26, 3), (28, 5), (30, 8)]
    for pts in (horn, mirror(horn)):
        figure(img, fig, lambda m, pts=pts: m.polygon(pts, fill=255), HORN, HORN_D)
    d.point([(30, 11), (33, 11)], fill=FLAME_Y)
    d.line((30, 14, 33, 14), fill=WING_RIB)
    d.point([(30, 15), (33, 15)], fill=HORN)
    frame(img, band=(36, 30, 30), band_d=(22, 18, 18), line=FLAME_O)
    return img, fig


SCENES = {"peacock": peacock_scene, "lich": lich_scene, "mummy": mummy_scene, "demon": demon_scene}


def main():
    for name, draw in SCENES.items():
        rnd = random.Random(name + "_faded")
        img, fig = draw()
        img.save(BLOCK + f"{name}_fresco.png")
        icon(img).save(ITEM + f"{name}_fresco.png")
        old = faded(img, fig, rnd)
        old.save(BLOCK + f"faded_{name}_fresco.png")
        icon(old).save(ITEM + f"faded_{name}_fresco.png")
        print(f"wrote {name}_fresco.png, faded_{name}_fresco.png")


if __name__ == "__main__":
    main()
