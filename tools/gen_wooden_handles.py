"""Makes the built-in "Wooden Handles" resource pack (src/main/resources/resourcepacks/wooden_handles) for both loaders.

usage: gen_wooden_handles.py <rose gold equipment checkout, same branch>
Run again after repainting a tool, or its handle stays as it was in the pack.

A tool pixel is handle where Rose Gold Equipment's own wooden handles pack differs from its normal tool; those pixels are
copied over. Done to the tool, its pull-out shine frames, and left out of the Deep Rose Sword's charge sheen, so that
doesn't colour the wood. The Deep Rose Bow stays as it is (Jake).
"""
import glob, json, os, shutil, sys
from PIL import Image
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); ID = 'witherrosegold'
TOOLS = ['sword', 'pickaxe', 'shovel', 'axe', 'hoe', 'spear', 'spear_in_hand']
load = lambda p: Image.open(p).convert('RGBA')

for loader in ('neoforge', 'fabric'):
    R = f'{sys.argv[1]}/{loader}/src/main/resources/'; RP = R + 'resourcepacks/wooden_handles/'
    M = f'{HERE}/{loader}/src/main/resources/'; T = M + f'assets/{ID}/textures/item/'
    P = M + 'resourcepacks/wooden_handles/'; O = P + f'assets/{ID}/textures/item/'
    shutil.rmtree(P, ignore_errors=True); os.makedirs(O)
    meta = json.load(open(RP + 'pack.mcmeta')); meta['pack']['description'] = 'Wither, Deep and Creaky Rose tools with normal wooden handles'
    with open(P + 'pack.mcmeta', 'w') as f: json.dump(meta, f, indent=2); f.write('\n')
    for tool in TOOLS:
        normal, wood = [load(d + f'assets/rosegoldequipment/textures/item/rose_golden_{tool}.png') for d in (R, RP)]
        handle = [(x, y) for y in range(normal.height) for x in range(normal.width) if normal.getpixel((x, y)) != wood.getpixel((x, y))]
        for metal in ('wither', 'deep', 'creaking'):
            name = f'{metal}_rose_golden_{tool}'
            for f in [T + name + '.png'] + sorted(glob.glob(T + name + '_pullout_[0-9].png')):
                im = load(f); assert im.size == normal.size, f
                for p in handle:
                    assert im.getpixel(p)[3], (f, p, 'the tool no longer has the shape of the rose gold one')
                    im.putpixel(p, wood.getpixel(p))
                im.save(O + os.path.basename(f))
            for f in glob.glob(T + name + '_echo_[0-9].png'):   # the sheen: animated, frames below each other
                im = load(f)
                for top in range(0, im.height, normal.height):
                    for x, y in handle: im.putpixel((x, top + y), (0, 0, 0, 0))
                im.save(O + os.path.basename(f)); shutil.copy(f + '.mcmeta', O)
    icon = Image.new('RGBA', (128, 128))
    for name, at in (('deep_rose_golden_shovel', (60, 0)), ('creaking_rose_golden_axe', (0, 60)), ('wither_rose_golden_pickaxe', (0, 0)), ('deep_rose_golden_sword', (60, 60))):
        icon.alpha_composite(load(O + name + '.png').resize((64, 64), Image.NEAREST), at)
    icon.save(P + 'pack.png')
