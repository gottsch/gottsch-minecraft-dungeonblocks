"""
Generates block/black_campfire_fire - the brazier's black flames.

Vanilla's campfire_fire, frame for frame, with its colours turned inside out. A fire is brightest at
its heart; this one is near-black there and only its edges glow, a cold violet, so that it stands out
against dark stone as well as light. Each shade is placed by its rank in luma among the shades of the
strip, so the flames keep their shape and animation. The animation file is vanilla's too.

Run from the repo root:
    python tools/gen_black_fire_texture.py
"""
import io
import os
import zipfile

from PIL import Image

OUT = "src/main/resources/assets/dungeonblocks/textures/block/black_campfire_fire.png"
SOURCE = "assets/minecraft/textures/block/campfire_fire.png"
VANILLA_JAR = os.path.expanduser(
    "~/.gradle/caches/forge_gradle/minecraft_repo/versions/1.20.1/client-extra.jar")

# from the flame's edge (vanilla's darkest shade) to its heart (vanilla's brightest)
RAMP = [(136, 92, 198), (56, 35, 92), (31, 20, 50), (20, 14, 32), (12, 9, 20)]


def luma(c):
    return 0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]


def ramp(t):
    x = t * (len(RAMP) - 1)
    i = min(int(x), len(RAMP) - 2)
    return tuple(round(a + (b - a) * (x - i)) for a, b in zip(RAMP[i], RAMP[i + 1]))


def main():
    with zipfile.ZipFile(VANILLA_JAR) as jar:
        image = Image.open(io.BytesIO(jar.read(SOURCE))).convert("RGBA")
        meta = jar.read(SOURCE + ".mcmeta")
    shades = sorted({p[:3] for p in image.getdata() if p[3]}, key=luma)
    recolour = {s: ramp(i / max(1, len(shades) - 1)) for i, s in enumerate(shades)}
    image.putdata([recolour[p[:3]] + (p[3],) if p[3] else (0, 0, 0, 0) for p in image.getdata()])
    image.save(OUT)
    with open(OUT + ".mcmeta", "wb") as f:
        f.write(meta)
    print(f"{OUT}: {image.size}, {len(shades)} shades")


if __name__ == "__main__":
    main()
