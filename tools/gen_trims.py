"""Makes everything the three ingots need to be armor trim materials, for both loaders.

usage: gen_trims.py <rose gold equipment checkout, same branch> <minecraft version>
Run again after changing a palette here, or after Rose Gold Equipment changes its armor item files.

A palette is 8 colours, light to dark. The second one of each is for the ingot's own armor, where the normal one would
hardly show (the game does the same for iron on iron). The icons of other armors can only be extended by replacing the
whole file, so assets/minecraft/items and assets/rosegoldequipment/items are Rose Gold Equipment's files plus our three.
"""
import json, os, re, sys
from PIL import Image
RGE, V = sys.argv[1], sys.argv[2]
HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__))); ID = 'witherrosegold'; NEW = V in ('26.3', '26.4')
PAL = {
    'wither_rose_gold':   ('Wither Rose Gold Material',   '#D09BCB', 'fdf3fb f0d6ed e2bbdd d09bcb c080bb a45f9f 85488a 6c3669'),
    'deep_rose_gold':     ('Deep Rose Gold Material',     '#A3DDC8', 'f2fbf6 d9f2e6 c0ead8 a3ddc8 7ac9b5 56b5a5 3d8a80 2d625e'),
    'creaking_rose_gold': ('Creaking Rose Gold Material', '#F2B492', 'fdf9ef f9ead8 f6d4b9 f2b492 e88a67 d56243 a24a3c 6e3434'),
}
rgb = lambda s: [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in s.split()]
def darker(p):
    return [tuple(int(c * .86) for c in x) for x in p[2:] + [tuple(int(c * f) for c in p[7]) for f in (.72, .5)]]
def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f: json.dump(data, f, indent=2, ensure_ascii=False); f.write('\n')
load = lambda p: json.load(open(p))
PATTERNS = 'sentry dune coast wild ward eye vex tide snout rib spire wayfinder shaper silence raiser host flow bolt'.split()

for loader in ('neoforge', 'fabric'):
    R = f'{HERE}/{loader}/src/main/resources/'; A = R + f'assets/{ID}/'
    src = f'{RGE}/{loader}/src/main/resources/assets/'
    gen = f'{RGE}/{loader}/src/' + ('generated/resources' if loader == 'neoforge' else 'main/generated') + '/assets/rosegoldequipment/'
    folder = 'palettes/trim' if NEW else 'trims/color_palettes'; ref = lambda n: f'{ID}:' + ('trim/' if NEW else 'trims/color_palettes/') + n
    os.makedirs(A + 'textures/' + folder, exist_ok=True)
    for name, (_, _, colours) in PAL.items():
        for n, p in ((name, rgb(colours)), (name + '_darker', darker(rgb(colours)))):
            im = Image.new('RGBA', (8, 1)); [im.putpixel((x, 0), (*c, 255)) for x, c in enumerate(p)]; im.save(A + f'textures/{folder}/{n}.png')

    for name, (_, colour, _) in PAL.items():
        d = {'description': {'color': colour, 'translate': f'trim_material.{ID}.{name}'}}
        if NEW: d['palette_id'] = ref(name)
        else: d = {'asset_name': name, 'override_armor_assets': {f'{ID}:{name}': name + '_darker'}, **d}
        write(R + f'data/{ID}/trim_material/{name}.json', d)
        if NEW:
            e = load(A + f'equipment/{name}.json'); e['trim_overrides'] = [{'palette': ref(name + '_darker'), 'when': {'material': f'{ID}:{name}'}}]
            write(A + f'equipment/{name}.json', e)
    write(R + 'data/minecraft/tags/item/trim_materials.json', {'values': [f'{ID}:{n}_ingot' for n in PAL]})
    lang = load(A + 'lang/en_us.json'); lang.update({f'trim_material.{ID}.{n}': t for n, (t, _, _) in PAL.items()}); write(A + 'lang/en_us.json', lang)

    perm = {n + s: ref(n + s) for n in PAL for s in ('', '_darker')}
    atlas = lambda textures: {'sources': [{'type': 'minecraft:paletted_permutations', 'palette_key': 'minecraft:trim_base' if NEW else 'minecraft:trims/color_palettes/trim_palette', 'permutations': perm, 'textures': textures}]}
    write(R + 'assets/minecraft/atlases/items.json', atlas([f'minecraft:trims/items/{p}_trim' for p in ('helmet', 'chestplate', 'leggings', 'boots')]))
    if not NEW: write(R + 'assets/minecraft/atlases/armor_trims.json', atlas([f'minecraft:trims/entity/{l}/{p}' for p in PATTERNS for l in ('humanoid', 'humanoid_leggings')]))

    # ---- icons: a case and a model for every armor piece that has a rose gold one ----
    def icons(items, models, out, own=None):
        for f in sorted(os.listdir(items)):
            if not re.search(r'_(helmet|chestplate|leggings|boots)\.json$', f): continue
            piece = f[:-5]; d = load(items + f); cases = d['model'].get('cases')
            if not cases: continue
            cases[:] = [c for c in cases if not str(c['when']).startswith(ID + ':')]
            rose = next(c for c in cases if c['when'] == 'rosegoldequipment:rose_gold')
            model = load(models + rose['model']['model'].split(':item/')[1] + '.json'); layer = max(model['textures'])
            for n in PAL:
                c = json.loads(json.dumps(rose)); c['when'] = f'{ID}:{n}'; c['model']['model'] = f'{ID}:item/{piece}_{n}_trim'; cases.append(c)
                m = json.loads(json.dumps(model)); kind = piece.rsplit('_', 1)[1]
                same = piece.startswith(n.replace('_gold', '_golden'))
                m['textures'][layer] = f'minecraft:trims/items/{kind}_trim_{n}' + ('_darker' if same else '')
                write(A + f'models/item/{piece}_{n}_trim.json', m)
            write(out + f, d)
    icons(src + 'minecraft/items/', src + 'rosegoldequipment/models/item/', R + 'assets/minecraft/items/')
    icons(gen + 'items/', gen + 'models/item/', R + 'assets/rosegoldequipment/items/')
    icons(A + 'items/', A + 'models/item/', A + 'items/')
