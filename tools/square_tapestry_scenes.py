"""
The scenes of the 3x3 tapestries, drawn at 96x96 (32 texels a block) for gen_tapestry_textures.py,
which adds the border, fringe, weave and wear. Each function returns the image and the mask of its
figure pixels, which wear must never hole.

They are square, so they are built about the middle, x 47|48: draw the left half and `mirror` it, then
add what differs. Shading is stepped or dithered, never blended, as the necromancer's is.
"""
import math
import random

from PIL import Image, ImageDraw

SIZE = 96
X0, Y0, X1, Y1 = 6, 6, 89, 83  # the scene, inside the border
BAYER = ((0, 8, 2, 10), (12, 4, 14, 6), (3, 11, 1, 9), (15, 7, 13, 5))


class Cloth:
    def __init__(self):
        self.img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
        self.fig = Image.new("L", (SIZE, SIZE), 0)
        self.d, self.f = ImageDraw.Draw(self.img), ImageDraw.Draw(self.fig)
        self.px = self.img.load()

    def both(self, method, shape, fill, width=None):
        extra = {} if width is None else {"width": width}
        getattr(self.d, method)(shape, fill=fill, **extra)
        getattr(self.f, method)(shape, fill=255, **extra)

    def poly(self, points, fill):
        self.both("polygon", points, fill)

    def line(self, points, fill, width=1):
        self.both("line", points, fill, width)

    def disc(self, cx, cy, r, fill, figure=True):
        for y in range(math.floor(cy - r), math.ceil(cy + r) + 1):
            for x in range(math.floor(cx - r), math.ceil(cx + r) + 1):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    self.put(x, y, fill, figure)

    def put(self, x, y, c, figure=True):
        if X0 <= x <= X1 and Y0 <= y <= Y1:
            self.px[x, y] = c + (255,)
            if figure:
                self.fig.putpixel((x, y), 255)

    def steps(self, tones, t):
        """A dithered fill of the scene: `t(x, y)` from 0, the first tone, to 1, the last."""
        for y in range(Y0, Y1 + 1):
            for x in range(X0, X1 + 1):
                at = min(max(t(x, y), 0), 1) * (len(tones) - 1)
                i = min(int(at), len(tones) - 2)
                self.px[x, y] = (tones[i + 1] if (at - i) * 16 > BAYER[y % 4][x % 4] + 0.5 else tones[i]) + (255,)

    def mirror(self):
        """The left half, turned over onto the right."""
        half = SIZE // 2
        for image in (self.img, self.fig):
            image.paste(image.crop((0, 0, half, SIZE)).transpose(Image.FLIP_LEFT_RIGHT), (half, 0))


GOLD, GOLD_D, GOLD_L = (190, 144, 58), (132, 92, 34), (232, 196, 110)
C = 47.5  # the middle, across


def celestial_scene():
    """The heavens: a sun with a face in a wheel of the moon's phases, its rays straight and waved by
    turns, on a starred blue field with a star at each corner."""
    c = Cloth()
    rnd = random.Random(21)
    cy = 44.5
    c.steps([(44, 62, 116), (32, 46, 94), (24, 34, 74), (18, 25, 56)],
            lambda x, y: (math.hypot(x - C, y - cy) - 8) / 46)
    for _ in range(70):
        x, y = rnd.randint(X0, X1), rnd.randint(Y0, Y1)
        c.put(x, y, rnd.choice(((150, 160, 190), (110, 122, 160), (206, 196, 150))), False)

    # the wheel: a dark band between gold rings, with the twelve hours marked
    band, band_l = (20, 20, 44), (34, 34, 66)
    for y in range(Y0, Y1 + 1):
        for x in range(X0, X1 + 1):
            r = math.hypot(x - C, y - cy)
            if 25.5 <= r <= 38.4:
                gold = r < 26.6 or r > 37.3
                tone = (GOLD_L if y < cy - abs(x - C) * 0.4 else GOLD if y < cy + 18 else GOLD_D) if gold else \
                    band_l if (x + y) % 4 == 0 else band
                c.put(x, y, tone)
    # eight moons in it, new at the foot and full at the top
    for k in range(8):
        a = math.radians(90 + 45 * k)  # clockwise from the foot
        mx, my = round(C + 32 * math.cos(a) - 0.5) + 0.5, round(cy + 32 * math.sin(a) - 0.5) + 0.5
        lit = 1 - abs(k - 4) / 4  # 0 new, 1 full
        for y in range(int(my - 5), int(my + 6)):
            for x in range(int(mx - 5), int(mx + 6)):
                if math.hypot(x - mx, y - my) > 4.75:
                    continue
                half = math.sqrt(max(0, 4.75 ** 2 - (y - my) ** 2))
                edge = half * (1 - 2 * lit)
                on = (x - mx) >= edge if k < 4 else (mx - x) >= edge
                c.put(x, y, ((236, 228, 200) if (x * 3 + y * 5) % 11 else (200, 190, 160)) if on and lit else (58, 60, 92))
    # and a stud between each two
    for k in range(8):
        a = math.radians(22.5 + 45 * k)
        c.disc(C + 32 * math.cos(a), cy + 32 * math.sin(a), 1.2, GOLD_L)

    # the sun's rays
    for k in range(16):
        a = math.radians(22.5 * k)
        reach = 23.5 if k % 2 == 0 else 20
        for step in range(22, int(reach * 2) + 1):
            r = step / 2
            wide = (1 - (r - 11) / (reach - 10)) * (2.6 if k % 2 == 0 else 1.9)
            sway = 0 if k % 2 == 0 else math.sin((r - 11) * 0.75) * 1.3
            for s in range(-6, 7):
                across = s / 2
                if abs(across) <= wide:
                    x = C + r * math.cos(a) - (across + sway) * math.sin(a)
                    y = cy + r * math.sin(a) + (across + sway) * math.cos(a)
                    c.put(round(x), round(y), (GOLD_L if across < 0 else GOLD) if k % 2 == 0 else (206, 104, 40))
    # its disc and face
    c.disc(C, cy, 12.6, GOLD_D)
    c.disc(C, cy, 11.6, (226, 180, 82))
    for y in range(30, 60):  # shaded round the lower right
        for x in range(34, 62):
            if math.hypot(x - C, y - cy) <= 11.6 and math.hypot(x - C + 3, y - cy + 3) > 11.4:
                c.put(x, y, (204, 150, 58))
    ink, blush, light = (96, 54, 26), (216, 128, 62), (246, 214, 128)
    for sx in (-1, 1):
        def at(dx, dy, tone):
            c.put(round(C + sx * dx), round(cy + dy), tone)
        for dx, dy in ((2.5, -5), (3.5, -6), (4.5, -6), (5.5, -6), (6.5, -5)):  # brow
            at(dx, dy, ink)
        for dx in (3.5, 4.5, 5.5):  # heavy-lidded eye
            at(dx, -3, ink)
            at(dx, -2, (250, 240, 210))
        at(4.5, -2, ink)
        for dx, dy in ((6.5, 2), (7.5, 2), (6.5, 3), (7.5, 3)):
            at(dx, dy, blush)
        at(0.5, 6, ink)
        at(1.5, 6, ink)
        at(2.5, 6, ink)
        at(3.5, 5, ink)
        at(0.5, 7, (190, 88, 50))
        at(1.5, 7, (190, 88, 50))
        at(1.5, 3, ink)  # nostril
    for dy in range(-4, 3):  # nose, lit one side
        c.put(47, round(cy + dy), light)
        c.put(48, round(cy + dy), (196, 140, 58))

    # a long star in each corner
    for sx, sy in ((13, 13), (82, 13), (13, 76), (82, 76)):
        for k in range(6, -1, -1):
            tone = GOLD if k > 3 else GOLD_L
            for dx, dy in ((k, 0), (-k, 0), (0, k), (0, -k)):
                c.put(sx + dx, sy + dy, tone)
        for k in (1, 2):
            for dx, dy in ((k, k), (-k, k), (k, -k), (-k, -k)):
                c.put(sx + dx, sy + dy, GOLD if k == 1 else GOLD_D)
        c.put(sx, sy, (255, 244, 200))
    return c.img, c.fig


def tree_of_life_scene():
    """The tree of life: a gold tree spreading curled branches over a crimson field, heavy with leaves
    and fruit, its roots knotted beneath the ground, a pair of birds in it and a pair of hinds below."""
    c = Cloth()
    rnd = random.Random(8)
    c.steps([(118, 28, 34), (102, 22, 30), (84, 16, 26)], lambda x, y: math.hypot(x - C, (y - 38) * 1.1) / 58)
    for y in range(Y0, Y1 + 1):  # the field's figure, a small lozenge
        for x in range(X0, X1 + 1):
            if (x + y) % 8 == 0 and (x - y) % 8 == 0:
                c.put(x, y, (146, 52, 44), False)
    bark, bark_l, bark_d = (168, 118, 52), (218, 172, 86), (108, 70, 32)
    # the ground, with the earth cut away beneath it
    for x in range(X0, X1 + 1):
        top = 67 - round(3 * math.cos((x - C) / 42 * math.pi / 2))
        for y in range(top, Y1 + 1):
            c.put(x, y, (74, 112, 48) if y == top else (52, 84, 40) if y < top + 3 else
                  (58, 36, 28) if (x * 5 + y * 3) % 9 else (78, 50, 36), y < top + 3)

    def limb(points, w0, w1):
        """A tapering branch along a smooth curve through the points, lit above and to the left."""
        path = []
        pts = [points[0], *points, points[-1]]
        for i in range(1, len(pts) - 2):
            p0, p1, p2, p3 = pts[i - 1:i + 3]
            for s in range(24):
                t = s / 24
                path.append(tuple(0.5 * (2 * p1[n] + (p2[n] - p0[n]) * t + (2 * p0[n] - 5 * p1[n] + 4 * p2[n] - p3[n]) * t * t
                                         + (3 * p1[n] - p0[n] - 3 * p2[n] + p3[n]) * t ** 3) for n in (0, 1)))
        for off, tone in ((0.7, bark_d), (0, bark), (-0.5, bark_l)):
            for i, (x, y) in enumerate(path):
                r = (w0 + (w1 - w0) * i / len(path)) / 2
                c.disc(x + off, y + off, max(0.5, r - (0.9 if tone == bark_l else 0)), tone)
        return path

    leaf, leaf_d, leaf_l = (74, 122, 52), (44, 82, 40), (128, 168, 74)

    def leaves(x, y, angle):
        """One pointed leaf, two-toned along its rib."""
        for s in range(0, 13):
            along = s / 2
            wide = 1.9 * math.sin(math.pi * min(1, (along + 0.6) / 6.8))
            for q in range(-4, 5):
                if abs(q / 2) <= wide:
                    px = x + along * math.cos(angle) - q / 2 * math.sin(angle)
                    py = y + along * math.sin(angle) + q / 2 * math.cos(angle)
                    c.put(round(px), round(py), leaf_d if q > 0 else leaf_l if q < -1 else leaf)

    limbs = [
        ([(45, 50), (37, 45), (25, 46), (16, 52), (12, 47), (16, 43), (19, 46)], 4, 1.4),
        ([(46, 44), (38, 36), (27, 33), (16, 35), (11, 29), (16, 25), (20, 29)], 4, 1.4),
        ([(46, 36), (40, 26), (31, 20), (22, 19), (18, 13), (24, 10), (27, 14)], 4, 1.4),
    ]
    roots = [([(44, 64), (36, 69), (25, 70), (15, 75), (11, 80)], 4, 1.2),
             ([(45, 66), (39, 74), (29, 76), (24, 81)], 3.4, 1.2),
             ([(47, 66), (44, 75), (38, 81)], 3, 1.2)]
    for r in roots:
        limb(*r)
    for points, w0, w1 in limbs:
        path = limb(points, w0, w1)
        for i in range(26, len(path) - 40, 13):  # leaves by turns above and below
            (x, y), (nx, ny) = path[i], path[i + 1]
            a = math.atan2(ny - y, nx - x) + (0.95 if i // 13 % 2 else -0.95)
            leaves(x + 2 * math.cos(a), y + 2 * math.sin(a), a)
    for x, y in ((19, 57), (31, 52), (22, 40), (34, 41), (28, 27), (12, 20), (37, 20), (30, 9)):  # fruit
        c.disc(x, y, 2.3, (150, 70, 22))
        c.disc(x - 0.4, y - 0.4, 1.7, (232, 150, 48))
        c.put(x - 1, y - 1, (252, 220, 140))
    # the trunk's left half, flared into the roots
    c.poly([(47, 28), (45, 34), (43, 48), (43, 58), (38, 66), (47, 68)], bark)
    c.line([(45, 34), (43, 48), (43, 58), (39, 65)], bark_l)
    c.line([(46, 40), (46, 52), (45, 62)], bark_d)
    # a bird on the second branch, facing in
    blue, blue_d, blue_l = (62, 112, 158), (36, 70, 112), (130, 178, 204)
    c.poly([(25, 30), (22, 27), (15, 31), (13, 29), (20, 23), (24, 21), (29, 22), (30, 27)], blue)
    c.disc(29.5, 20.5, 2.6, blue)
    c.poly([(23, 24), (27, 25), (24, 28), (17, 29)], blue_d)
    c.line([(24, 22), (28, 19), (30, 18)], blue_l)
    c.line([(32, 21), (33, 21)], GOLD_L)
    c.put(30, 20, (20, 18, 26))
    c.line([(26, 30), (26, 32)], GOLD_D)
    # a hind on the grass, its head up under the boughs: a deep chest, a tucked belly, long thin legs
    hide, hide_d, hide_l = (222, 192, 142), (164, 122, 78), (246, 228, 190)
    c.poly([(14, 55), (17, 53), (24, 54), (29, 53), (32, 55), (31, 59), (27, 60), (21, 58), (17, 59), (14, 58)], hide)
    c.poly([(28, 55), (31, 49), (33, 49), (33, 56)], hide)  # neck
    c.poly([(31, 47), (34, 47), (38, 50), (37, 51), (33, 51), (31, 50)], hide)  # head, tapering to the muzzle
    c.poly([(31, 48), (27, 46), (28, 48), (31, 50)], hide_d)  # ears, laid back
    c.line([(32, 47), (30, 44)], hide)
    for leg, tone in (([(17, 58), (19, 62), (18, 67)], hide_d), ([(28, 59), (27, 63), (28, 67)], hide_d),
                      ([(15, 57), (16, 61), (14, 67)], hide), ([(31, 58), (32, 62), (32, 67)], hide)):
        c.line(leg, tone)
    c.line([(14, 55), (12, 57), (12, 58)], hide_l)  # scut
    c.line([(17, 53), (24, 54), (28, 53), (31, 49)], hide_l)
    c.line([(18, 59), (21, 58), (27, 60)], hide_d)
    c.put(34, 48, (30, 22, 20))
    c.put(38, 50, (60, 40, 34))
    for x, y in ((17, 55), (20, 56), (23, 56), (26, 56)):
        c.put(x, y, hide_l)
    c.mirror()
    # the crown of the tree, over the join
    limb([(47.5, 32), (47.5, 22), (47.5, 14)], 3.4, 1.6)
    for y in (25, 20, 15):
        for a in (-2.45, -0.69):
            leaves(C + 2 * math.cos(a), y + 2 * math.sin(a), a)
    leaves(C, 13, -math.pi / 2)
    # flowers in the grass
    for _ in range(26):
        x = rnd.randint(X0, X1)
        y = 67 - round(3 * math.cos((x - C) / 42 * math.pi / 2)) + rnd.randint(0, 2)
        if c.px[x, y][:3] in ((74, 112, 48), (52, 84, 40)):
            c.put(x, y, rnd.choice(((236, 220, 180), (232, 150, 48), (206, 84, 90))))
    return c.img, c.fig


def shadow_king_scene():
    """The shadow king: a crowned figure of darkness enthroned, only its eyes alight, a great sword
    grounded before it, between two braziers of black fire. Lesser shadows crowd its steps."""
    c = Cloth()
    rnd = random.Random(66)
    # the hall: violet light behind the throne, dying away to the walls
    c.steps([(150, 112, 172), (118, 80, 144), (86, 56, 112), (60, 38, 84), (42, 26, 60), (30, 18, 44)],
            lambda x, y: math.hypot((x - C) * 1.15, y - 34) / 48)
    pillar, pillar_l, pillar_d = (78, 70, 92), (112, 102, 126), (48, 42, 60)
    # a pillar at the side, and the springing of a pointed vault
    c.d.rectangle((10, 20, 17, 70), fill=pillar)
    c.d.rectangle((15, 20, 17, 70), fill=pillar_l)
    c.d.rectangle((10, 20, 11, 70), fill=pillar_d)
    c.d.rectangle((8, 16, 19, 19), fill=pillar_l)
    c.d.line((8, 19, 19, 19), fill=pillar_d)
    for y in range(26, 68, 8):
        c.d.line((10, y, 17, y), fill=pillar_d)
    for k in range(60):
        t = k / 59
        x, y = 18 + 29.5 * t, 16 - 9 * math.sin(t * math.pi / 2)
        for w in range(3):
            c.put(round(x), round(y) + w, (pillar_l, pillar, pillar_d)[w], False)
        for up in range(Y0, round(y)):
            c.put(round(x), up, (26, 18, 38), False)
    c.d.rectangle((X0, Y0, 18, 15), fill=(26, 18, 38))
    # the floor and the dais: three steps with a blood-red runner down the middle
    c.d.rectangle((X0, 68, 47, Y1), fill=(38, 30, 50))
    for y in range(70, Y1 + 1, 4):
        c.d.line((X0, y, 47, y), fill=(56, 46, 70))
    for i, (x, y) in enumerate(((30, 65), (25, 70), (20, 75))):
        c.both("rectangle", (x, y, 47, y + 4), (92, 84, 106))
        c.line([(x, y), (47, y)], (134, 124, 148))
        c.line([(x, y + 4), (47, y + 4)], (56, 48, 68))
    c.both("rectangle", (39, 65, 47, Y1), (122, 24, 38))
    c.line([(39, 65), (39, Y1)], GOLD)
    for y in (69, 74, 79):
        c.line([(40, y), (47, y)], (78, 14, 28))
    # the throne: a tall back of iron with a spired top, and an arm
    iron, iron_l, iron_d = (54, 48, 66), (104, 96, 122), (28, 24, 38)
    c.poly([(31, 66), (31, 24), (33, 13), (35, 22), (39, 20), (41, 10), (43, 18), (47, 16), (47, 66)], iron)
    c.line([(31, 66), (31, 24), (33, 13)], iron_l)
    c.line([(35, 22), (39, 20), (41, 10)], iron_l)
    c.line([(43, 18), (47, 16)], iron_l)
    c.line([(34, 64), (34, 26), (47, 22)], iron_d)
    c.both("rectangle", (27, 48, 34, 51), iron)
    c.line([(27, 48), (34, 48)], iron_l)
    c.both("rectangle", (28, 52, 31, 65), iron)
    c.line([(28, 52), (28, 65)], iron_l)
    c.disc(28.5, 47.5, 1.8, iron_l)
    # the king. Near-black, so its rim of violet light is what draws it
    dark, fold, rim, rim_l = (14, 10, 20), (34, 24, 48), (128, 80, 170), (186, 140, 222)
    body = [(47, 33), (43, 34), (37, 36), (34, 40), (33, 47), (35, 53), (33, 60), (31, 69), (47, 71)]
    c.poly(body, dark)
    c.line(body[1:8], rim)
    c.line([(43, 34), (37, 36), (34, 40)], rim_l)
    for line in ([(41, 40), (39, 52), (36, 68)], [(45, 50), (43, 60), (42, 69)], [(38, 42), (37, 50)]):
        c.line(line, fold)
    for x in (32, 34, 37, 40, 44):  # its hem runs to smoke
        c.line([(x, 69), (x + rnd.randint(-1, 1), 70 + rnd.randint(1, 3))], dark)
    c.poly([(47, 33), (42, 33), (41, 29), (41, 25), (43, 22), (47, 21)], dark)  # the head
    c.line([(42, 33), (41, 29), (41, 25)], rim)
    # the crown
    c.poly([(47, 23), (41, 24), (39, 16), (42, 20), (44, 14), (46, 19), (47, 12)], GOLD)
    c.line([(41, 24), (39, 16)], GOLD_L)
    c.line([(43, 20), (44, 14)], GOLD_L)
    c.line([(41, 24), (47, 23)], GOLD_D)
    c.put(44, 21, (196, 60, 200))
    # eyes, the brightest thing in the cloth
    for x, y, tone in ((43, 27, (214, 120, 255)), (44, 28, (255, 240, 255)), (45, 28, (240, 190, 255)), (43, 28, (170, 70, 220))):
        c.put(x, y, tone)
    # a forearm to the sword's hilt
    c.poly([(36, 44), (42, 47), (47, 46), (47, 50), (41, 51), (36, 49)], fold)
    c.line([(36, 44), (42, 47), (46, 46)], rim)

    # a brazier of black fire: near-black at the heart and violet at the edge, as the block's is
    # drawn as three tongues: how far each stands from the middle, its height and its half width
    tongues = ((-4, 11, 2.6), (0, 22, 3.8), (4, 14, 2.8))

    def edge(x, y):
        """How far into the fire a point is: 0 at the heart of a tongue, 1 at its edge, more outside."""
        near = 9
        for dx, tall, half in tongues:
            t = (48 - y) / tall
            if 0 <= t <= 1:
                wide = half * (1 - t) ** 0.6 * (1 + 0.5 * t * (1 - t))
                near = min(near, abs(x - (21 + dx * (1 - 0.25 * t) + 1.3 * math.sin(t * 5 + dx) * t)) / max(wide, 0.35))
        return near

    for y in range(24, 49):
        for x in range(12, 31):
            e = edge(x, y)
            if e <= 1.25:
                c.put(x, y, (18, 10, 26) if e < 0.55 else (78, 36, 116) if e < 0.85 else (172, 100, 230))
    for x, y in ((17, 30), (25, 26), (20, 23), (15, 33), (27, 30)):
        c.put(x, y, (196, 130, 240))
    bowl, bowl_l = (96, 84, 104), (158, 146, 168)
    c.poly([(13, 49), (28, 49), (25, 54), (16, 54)], bowl)
    c.line([(13, 49), (28, 49)], bowl_l)
    c.line([(16, 54), (25, 54)], iron_d)
    c.line([(20, 55), (20, 69)], bowl_l)
    c.line([(21, 55), (21, 69)], bowl)
    c.line([(20, 63), (16, 70)], bowl)
    c.line([(21, 63), (25, 70)], bowl)
    c.mirror()

    # the sword, point down, across the join
    steel, steel_l, steel_d = (150, 148, 166), (214, 212, 226), (92, 88, 108)
    c.both("rectangle", (46, 51, 49, 74), steel)
    c.line([(46, 51), (46, 74)], steel_l)
    c.line([(49, 51), (49, 74)], steel_d)
    c.poly([(46, 75), (49, 75), (48, 78), (47, 78)], steel)
    c.both("rectangle", (41, 49, 54, 50), GOLD)
    c.line([(41, 49), (54, 49)], GOLD_L)
    c.both("rectangle", (47, 43, 48, 48), (70, 40, 34))
    c.disc(C, 41.5, 1.6, GOLD_L)
    for x in (45, 46, 49, 50):  # its fingers over the grip
        c.line([(x, 45), (x, 47)], fold if x in (45, 50) else rim)

    # the lesser shadows, hunched along the floor and no two alike
    for x, top, lean, size in ((9, 69, 1, 5), (18, 73, 0, 6), (30, 77, 1, 4), (66, 77, -1, 4), (77, 72, 0, 6), (87, 70, -1, 5)):
        c.poly([(x - size, Y1), (x - size + 1, top + 5), (x - 2 + lean, top), (x + 2 + lean, top), (x + size - 1, top + 5), (x + size, Y1)], dark)
        c.line([(x - size, Y1), (x - size + 1, top + 5), (x - 2 + lean, top), (x + 2 + lean, top)], (92, 58, 124))
        for dx in (-1, 1):
            c.put(x + lean + dx, top + 3, (226, 160, 255))
    return c.img, c.fig
