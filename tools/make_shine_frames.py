"""Makes the worn armor's two shine overlays next to each <material>.png (Deep and Creaking only get the glint) (only sparkle pixels, the rest
transparent, so the base texture can be repainted freely - rerun only if the armor's shape changes):
  wither_rose_gold_glint_0..24.png    a glint band sweeping diagonally across the brighter (facet) pixels; frame 24
                                      is empty (shown between sweeps). client/CrystalArmor times it.
  wither_rose_gold_twinkle_0..15.png  scattered pixels slowly brightening and fading (6-frame fade each).
  wither_rose_gold_glint.png / wither_rose_gold_twinkle.png = frame 0 (what the equipment JSON names).

python tools/make_shine_frames.py <folder with humanoid/, humanoid_leggings/, humanoid_baby/>"""
import os, random, sys
from PIL import Image

GLINT_FRAMES, TWINKLE_FRAMES = 24, 16
CORE, MID, EDGE, FAINT = (255, 255, 255, 255), (255, 214, 248, 255), (247, 168, 238, 255), (226, 150, 220, 255)
# glint colours per material: core, middle, edge. Only Wither Rose Gold also twinkles.
MATERIALS = {'wither_rose_gold': (CORE, MID, EDGE),
             'deep_rose_gold': ((255, 255, 255, 255), (224, 255, 242, 255), (176, 236, 216, 255)),
             'creaking_rose_gold': ((255, 252, 244, 255), (255, 228, 214, 255), (250, 196, 182, 255))}
FADE = [FAINT, EDGE, MID, CORE, MID, EDGE]          # one twinkle, brightening then fading

def load(base_png):
    base = Image.open(base_png).convert('RGBA'); W, H = base.size; px = base.load()
    solid = [(x, y) for y in range(H) for x in range(W) if px[x, y][3] > 0]
    lum = {p: 0.299*px[p][0] + 0.587*px[p][1] + 0.114*px[p][2] for p in solid}
    return W, H, solid, lum

def glint(W, H, solid, lum, colors):
    CORE, MID, EDGE = colors
    cut = sorted(lum.values())[len(lum) * 55 // 100]
    span = W + H + 12; out = []
    for f in range(GLINT_FRAMES):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); o = im.load()
        pos = -6 + span * f / GLINT_FRAMES
        for (x, y) in solid:
            if lum[(x, y)] < cut: continue
            d = abs((x + y) - pos)
            if d < 0.6: o[x, y] = CORE
            elif d < 1.6: o[x, y] = MID
            elif d < 2.4 and (x + y + f) % 2 == 0: o[x, y] = EDGE
        out.append(im)
    out.append(Image.new('RGBA', (W, H), (0, 0, 0, 0)))   # between sweeps
    return out

def twinkle(W, H, solid, seed):
    rnd = random.Random(seed)
    picks = [(p, rnd.randrange(TWINKLE_FRAMES)) for p in rnd.sample(solid, max(12, len(solid) // 24))]
    out = []
    for f in range(TWINKLE_FRAMES):
        im = Image.new('RGBA', (W, H), (0, 0, 0, 0)); o = im.load()
        for (x, y), ph in picks:
            k = (f - ph) % TWINKLE_FRAMES
            if k < len(FADE): o[x, y] = FADE[k]
        out.append(im)
    return out

if __name__ == '__main__':
    root = sys.argv[1]
    for name, colors in MATERIALS.items():
        for layer in ['humanoid', 'humanoid_leggings', 'humanoid_baby']:
            base = os.path.join(root, layer, name + '.png')
            if not os.path.exists(base): continue
            W, H, solid, lum = load(base)
            sets = [('glint', glint(W, H, solid, lum, colors))]
            if name == 'wither_rose_gold': sets.append(('twinkle', twinkle(W, H, solid, W * 31 + len(solid))))
            for kind, frames in sets:
                for i, im in enumerate(frames): im.save(os.path.join(root, layer, f'{name}_{kind}_{i}.png'))
                frames[0].save(os.path.join(root, layer, f'{name}_{kind}.png'))
            print(name, layer, 'done')
