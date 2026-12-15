"""Makes the animated shine overlay for the worn armor: wither_rose_gold_shine_0..15.png (+ wither_rose_gold_shine.png
= frame 0) next to each wither_rose_gold.png. Only sparkle pixels are filled in; everything else is transparent, so the
base armor texture can be repainted freely - rerun this only if the armor's shape changes.
A glint band sweeps diagonally across the brighter (facet) pixels, and a few pixels twinkle on their own.

python tools/make_shine_frames.py <folder with humanoid/, humanoid_leggings/, humanoid_baby/>"""
import os, random, sys
from PIL import Image

FRAMES = 16
CORE, MID, EDGE = (255, 255, 255, 255), (255, 214, 248, 255), (247, 168, 238, 255)

def frames_for(base_png):
    base = Image.open(base_png).convert('RGBA'); W, H = base.size; px = base.load()
    solid = [(x, y) for y in range(H) for x in range(W) if px[x, y][3] > 0]
    lum = {p: 0.299*px[p][0] + 0.587*px[p][1] + 0.114*px[p][2] for p in solid}
    cut = sorted(lum.values())[len(lum) * 55 // 100]          # facets: the brighter ~45%
    rnd = random.Random(base_png.count('/') * 7 + W)          # stable between runs
    twinkles = [(p, rnd.randrange(FRAMES)) for p in rnd.sample(solid, max(6, len(solid) // 60))]
    span = W + H + 12
    out = []
    for f in range(FRAMES):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); o = im.load()
        pos = -6 + span * f / FRAMES                            # band position along x+y
        for (x, y) in solid:
            if lum[(x, y)] < cut: continue
            d = abs((x + y) - pos)
            if d < 0.6: o[x, y] = CORE
            elif d < 1.6: o[x, y] = MID
            elif d < 2.4 and (x + y + f) % 2 == 0: o[x, y] = EDGE
        for (x, y), ph in twinkles:
            k = (f - ph) % FRAMES
            if k == 0: o[x, y] = CORE
            elif k in (1, FRAMES - 1): o[x, y] = MID
        out.append(im)
    return out

if __name__ == '__main__':
    root = sys.argv[1]
    for layer in ['humanoid', 'humanoid_leggings', 'humanoid_baby']:
        base = os.path.join(root, layer, 'wither_rose_gold.png')
        if not os.path.exists(base): continue
        fr = frames_for(base)
        for i, im in enumerate(fr): im.save(os.path.join(root, layer, f'wither_rose_gold_shine_{i}.png'))
        fr[0].save(os.path.join(root, layer, 'wither_rose_gold_shine.png'))
        print(layer, len(fr), 'frames')
