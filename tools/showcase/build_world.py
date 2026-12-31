"""Builds the showcase world: a cherry grove garden with every Wither, Deep and Creaking Rose Gold item, tool, armor
set and armor trim on posed armor stands. Used by .github/workflows/showcase-world.yml:
  python build_world.py pack <run folder>     writes server.properties and the terrain functions, before the server starts
  python build_world.py build                 talks to the running server (RCON) and builds everything
  python build_world.py shots <file>          camera positions for the screenshots (gametest ShowcaseCamera)
Everything is placed relative to a "wing": u = steps away from the middle, v = steps to the right of its path."""
import json, math, os, random, re, socket, struct, sys, time
G=63                      # ground block level (the player stands on G+1)
M='witherrosegold'
R=random.Random(7)
PATTERNS=['sentry','dune','coast','wild','ward','eye','vex','tide','snout','rib','spire','wayfinder','shaper','silence','raiser','host','flow','bolt']
NAMES=dict(sentry='Sentry',dune='Dune',coast='Coast',wild='Wild',ward='Ward',eye='Eye',vex='Vex',tide='Tide',snout='Snout',rib='Rib',spire='Spire',wayfinder='Wayfinder',shaper='Shaper',silence='Silence',raiser='Raiser',host='Host',flow='Flow',bolt='Bolt')
MAT=lambda m:'rosegoldequipment:rose_gold' if m=='rose_gold' else 'minecraft:'+m
TOOLS=['sword','spear','pickaxe','axe','shovel','hoe']
def noise(x,z,s,seed):
    def h(i,j): return random.Random(f'{seed},{i},{j}').random()
    fx,fz=x/s,z/s; i,j=math.floor(fx),math.floor(fz); a,b=fx-i,fz-j; a,b=a*a*(3-2*a),b*b*(3-2*b)
    return (h(i,j)*(1-a)+h(i+1,j)*a)*(1-b)+(h(i,j+1)*(1-a)+h(i+1,j+1)*a)*b

# ---- wings -------------------------------------------------------------------------------------------------------
class Wing:
    def __init__(s,d,mat,title,bonus,color,trims,pal,extra): s.d,s.mat,s.title,s.bonus,s.color,s.trims,s.p,s.extra=d,mat,title,bonus,color,trims,pal,extra
    def at(s,u,v): return {'n':(v,-u),'e':(u,v),'w':(-u,-v)}[s.d]
    def dir(s,du,dv): return s.at(du,dv)          # as a direction
    def face(s,du,dv):
        x,z=s.dir(du,dv); return {(0,-1):'north',(0,1):'south',(1,0):'east',(-1,0):'west'}[(x,z)]
    def yaw(s,du,dv): x,z=s.dir(du,dv); return round(math.degrees(math.atan2(-x,z)),1)
WINGS=[
 Wing('n','wither','Wither Rose Gold','Set bonus: Wither Rosey','#E9A8E4',['gold','quartz','emerald','amethyst','netherite','diamond','redstone','lapis','copper','iron','resin','rose_gold'],
  dict(path='calcite',edge='purpur_block',ped='purpur_pillar',floor='polished_blackstone_bricks',wall='quartz_bricks',pillar='purpur_pillar',cap='amethyst_block',frame='chiseled_quartz_block',lamp='lantern',hedge='flowering_azalea_leaves[persistent=true]',plant='wither_rose',under='soul_soil',sign='cherry'),['wither_rose_gold_ingot','wither_rose_smithing_template','piezoshard']),
 Wing('w','deep','Deep Rose Gold','Set bonus: Deepsight','#9FE8D6',['copper','redstone','gold','netherite','amethyst','quartz','resin','diamond','lapis','emerald','iron','rose_gold'],
  dict(path='polished_deepslate',edge='prismarine_bricks',ped='dark_prismarine',floor='deepslate_tiles',wall='deepslate_bricks',pillar='dark_prismarine',cap='sea_lantern',frame='prismarine_bricks',lamp='soul_lantern',hedge='azalea_leaves[persistent=true]',plant='warped_fungus',under='warped_nylium',sign='warped'),['deep_rose_gold_ingot','deep_rose_smithing_template','!deep_vision']),
 Wing('e','creaking','Creaking Rose Gold','Set bonus: Creaky','#FFC2A3',['emerald','amethyst','lapis','diamond','netherite','quartz','gold','redstone','iron','copper','resin','rose_gold'],
  dict(path='pale_oak_planks',edge='resin_bricks',ped='chiseled_resin_bricks',floor='stripped_pale_oak_wood',wall='pale_oak_planks',pillar='resin_bricks',cap='ochre_froglight',frame='stripped_pale_oak_wood',lamp='lantern',hedge='pale_oak_leaves[persistent=true]',plant='open_eyeblossom',under='pale_moss_block',sign='pale_oak'),['creaking_rose_gold_ingot','creaking_rose_smithing_template','!creaking'])]
# poses: head, body, left arm, right arm, left leg, right leg (degrees)
POSES=[
 ((0,-8,0),(0,0,0),(-15,0,-12),(-95,-12,0),(-10,0,-4),(12,0,4)),        # sword pointed forward
 ((-12,20,0),(0,6,0),(20,0,-18),(-155,0,18),(-14,0,-5),(16,0,5)),       # raised overhead
 ((8,0,0),(0,0,0),(-62,42,0),(-62,-42,0),(0,0,-3),(0,0,3)),             # both hands on the handle
 ((0,30,0),(0,10,0),(-20,0,-35),(-40,0,30),(-22,0,0),(22,0,0)),         # striding
 ((-6,-25,4),(0,-10,0),(-100,20,0),(-30,0,12),(5,0,-8),(-8,0,8)),       # pointing
 ((14,0,0),(6,0,0),(10,0,-10),(-70,-20,0),(-60,12,0),(28,0,0)),         # lunge
 ((0,-18,0),(0,0,0),(0,0,-55),(-20,0,14),(0,0,-6),(0,0,6)),             # hand out
 ((-18,0,0),(-4,0,0),(-140,0,-22),(-140,0,22),(-6,0,-6),(6,0,6)),       # cheer
 ((4,22,-4),(0,8,0),(-48,30,0),(-105,25,0),(-12,0,0),(14,0,2)),         # guard
 ((0,-35,0),(0,-14,0),(24,0,-14),(-80,-35,0),(20,0,-4),(-20,0,4)),      # looking back
 ((10,12,0),(4,0,0),(-35,25,0),(-125,-10,0),(-28,0,-3),(18,0,3)),       # about to swing
 ((-8,0,8),(0,0,0),(-12,0,-70),(-15,0,10),(0,0,-10),(-4,0,3)),          # wave
 ((0,0,0),(0,0,0),(-8,0,-8),(-178,0,8),(0,0,-2),(0,0,2)),               # salute with the tool
 ((16,-10,0),(8,0,0),(-75,10,0),(-50,-15,0),(-35,0,0),(35,0,0)),        # charge
 ((-4,15,0),(0,0,0),(-90,0,-40),(-60,0,20),(-5,0,-5),(8,0,5)),          # offering
 ((0,40,0),(0,20,0),(15,0,-22),(-118,40,0),(-18,0,0),(20,0,0)),         # side swing
 ((6,-5,0),(0,0,0),(-55,60,0),(-20,0,6),(0,0,-4),(0,0,4)),              # hand on chest
 ((-15,-15,0),(-3,0,0),(-30,0,-30),(-165,-20,0),(-20,0,-8),(24,0,8))]   # victory
def pose(p): return '{'+','.join(f'{n}:[{a}f,{b}f,{c}f]' for n,(a,b,c) in zip(('Head','Body','LeftArm','RightArm','LeftLeg','RightLeg'),p))+'}'
def it(id,comp='',n=1): return f'{{id:"{id}",count:{n}'+(f',components:{{{comp}}}' if comp else '')+'}'
def stand(x,y,z,yaw,mat,ps,hand=None,off=None,trim=None,small=False,tag='',name=None):
    tr=f'"minecraft:trim":{{pattern:"minecraft:{trim[0]}",material:"{MAT(trim[1])}"}}' if trim else ''
    eq=[f'{s}:'+it(f'{M}:{mat}_rose_golden_{n}',tr) for s,n in(('head','helmet'),('chest','chestplate'),('legs','leggings'),('feet','boots'))]
    if hand: eq.append('mainhand:'+it(f'{M}:{mat}_rose_golden_{hand}'))
    if off: eq.append('offhand:'+it(off if ':' in off else f'{M}:{mat}_rose_golden_{off}'))
    return (f'summon minecraft:armor_stand {x} {y} {z} {{ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[{yaw}f,0f],Pose:{pose(ps)},equipment:{{{",".join(eq)}}}'
            +(',Small:1b' if small else '')+',Tags:["showcase"]}')
def text(x,y,z,yaw,lines,scale,color):
    t='['+','.join(json.dumps(dict(text=l+('\n' if i<len(lines)-1 else ''),color=c,bold=b)) for i,(l,c,b) in enumerate(lines))+']'
    return (f'summon minecraft:text_display {x} {y} {z} {{billboard:"fixed",Rotation:[{yaw}f,0f],text:{t},background:0,shadow:1b,'
            f'transformation:{{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[{scale}f,{scale}f,{scale}f]}},Tags:["showcase"]}}')
FACE={'down':0,'up':1,'north':2,'south':3,'west':4,'east':5}

def footprint(x,z):
    """distance outside the garden (0 = inside)"""
    d=math.hypot(x,z)-15
    for w in WINGS:
        a,b=(w.at(1,0),w.at(0,1)); u=x*a[0]+z*a[1]; v=x*b[0]+z*b[1]
        box=lambda u0,u1,hv:math.hypot(max(u0-u,u-u1,0),max(abs(v)-hv,0))
        d=min(d,box(8,47,9),box(36,47,13))
    d=min(d,math.hypot(max(abs(x)-3,0),max(-z,z-30,0)))          # the entrance path to the south
    return max(d,0)
HM={}
def height(x,z):
    if (x,z) not in HM:
        d=footprint(x,z); r=math.hypot(x,z+8)
        if d<=2: h=0
        else:
            k=min(1,(d-2)/20); k=k*k*(3-2*k); e=min(1,max(0,(112-r)/34)); e=e*e*(3-2*e)
            h=(2+11*noise(x,z,26,1)+5*noise(x,z,11,2))*k*e
        HM[x,z]=int(round(h))
    return HM[x,z]
RAD=112
def terrain():
    """hills round the garden, as rows of equal height; trees and flowers on them"""
    out=[]
    for z in range(-RAD-8,RAD-7):
        x=-RAD
        while x<=RAD:
            h=height(x,z); e=x
            while e+1<=RAD and height(e+1,z)==h: e+=1
            if h>0:
                if h>3: out.append(f'fill {x} {G} {z} {e} {G+h-3} {z} stone')
                out.append(f'fill {x} {max(G,G+h-2)} {z} {e} {G+h-1} {z} dirt'); out.append(f'fill {x} {G+h} {z} {e} {G+h} {z} grass_block')
            x=e+1
    return out
def plants():
    out=[]; trees=[]
    tries=0
    while len(trees)<150 and tries<9000:
        tries+=1; x,z=R.randint(-RAD+6,RAD-6),R.randint(-RAD,RAD-12); d=footprint(x,z)
        if d<6.5 or any((x-a)**2+(z-b)**2<64 for a,b in trees): continue
        trees.append((x,z))
    trees+=[(12,12),(-12,12),(13,-13),(-13,-13),(8,25),(-8,25)]
    for x,z in trees: out.append(f'place feature minecraft:cherry_bees_005 {x} {G+height(x,z)+1} {z}')
    for _ in range(5200):
        x,z=R.randint(-RAD+4,RAD-4),R.randint(-RAD,RAD-12); d=footprint(x,z)
        if d<1.5: continue
        y=G+height(x,z)+1; q=R.random()
        b=(f'pink_petals[flower_amount={R.randint(1,4)},facing={R.choice(["north","south","east","west"])}]' if q<.62 else 'short_grass' if q<.88 else R.choice(['allium','pink_tulip','lily_of_the_valley','oxeye_daisy','azure_bluet']))
        out.append(f'execute if block {x} {y} {z} air run setblock {x} {y} {z} {b}')
    return out

# ---- what gets built over RCON -------------------------------------------------------------------------------------
def plaza():
    o=[]
    for x in range(-15,16):
        for z in range(-15,16):
            r=math.hypot(x,z)
            if r<=12.4:
                b='calcite' if r>11.4 else 'polished_diorite' if r>8.4 else 'cherry_planks' if r>7.4 else 'smooth_quartz' if r>4.4 else 'stripped_cherry_wood'
                o.append(f'setblock {x} {G} {z} {b}')
    for z in range(12,31): 
        for x in range(-2,3): o.append(f'setblock {x} {G} {z} '+('calcite' if abs(x)==2 else R.choice(['polished_diorite','smooth_quartz','cherry_planks'])))
        if z%4==0 and z>12:
            for x in(-3,3): o+= [f'setblock {x} {G+1} {z} cherry_fence',f'setblock {x} {G+2} {z} cherry_fence',f'setblock {x} {G+3} {z} lantern']
    # the three sets together, in the middle
    for x,h,m in ((0,2,'wither'),(-3,1,'deep'),(3,1,'creaking')):
        w=[w for w in WINGS if w.mat==m][0]
        for dx in(-1,0,1):
            for dz in(-1,0,1): o.append(f'setblock {x+dx} {G+1} {dz} {w.p["edge"]}') if h>1 or (dx,dz)==(0,0) else None
        o.append(f'setblock {x} {G+h} 0 {w.p["cap"]}')
    o.append(stand(.5,G+3,.5,0,'wither',POSES[1],'sword'))
    o.append(stand(-2.5,G+2,.5,-14,'deep',POSES[13],'spear')); o.append(stand(3.5,G+2,.5,14,'creaking',POSES[8],'axe'))
    o.append(text(.5,G+7.2,.5,0,[('Wither Rose Gold Supplements','#F6D3F2',True),('for Rose Gold Equipment','#FFE3DA',False)],2.2,''))
    for x,z in((12,12),(-12,12),(13,-13),(-13,-13)): pass
    return o
def wing(w):
    o=[]; p=w.p
    def sb(u,v,y,b): x,z=w.at(u,v); o.append(f'setblock {x} {y} {z} {b}')
    def fl(u1,v1,y1,u2,v2,y2,b):
        x1,z1=w.at(u1,v1); x2,z2=w.at(u2,v2); o.append(f'fill {min(x1,x2)} {y1} {min(z1,z2)} {max(x1,x2)} {y2} {max(z1,z2)} {b}')
    fl(12,-2,G,36,2,G,p['path']); fl(12,-3,G,36,-3,G,p['edge']); fl(12,3,G,36,3,G,p['edge'])
    # avenue: 18 trims, one of every pattern
    for i in range(18):
        side=-1 if i%2==0 else 1; u=12+(i//2)*3; v=side*5
        pat,mat=PATTERNS[i],w.trims[(i*5+i//12)%12]
        sb(u,v,G,p['under']); sb(u,v,G+1,p['ped'])
        x,z=w.at(u,v); hand=TOOLS[i%6]
        o.append(stand(x+.5,G+2,z+.5,w.yaw(0,-side),w.mat,POSES[i],hand,trim=(pat,mat)))
        mname=dict(rose_gold='Rose Gold').get(mat,mat.capitalize())
        sx,sz=w.at(u,side*4); o.append(f'setblock {sx} {G+1} {sz} {p["sign"]}_wall_sign[facing={w.face(0,-side)}]{{front_text:{{{"has_glowing_text:1b,color:'white'" if w.mat=="deep" else "color:'black'"},messages:["","{NAMES[pat]} trim","{mname}",""]}}}}')
    for u in range(12,37):
        for s in(-1,1):
            sb(u,s*7,G,'grass_block'); sb(u,s*7,G+1,p['hedge'])
            if u%6==0: sb(u,s*7,G+2,p['hedge'])
    for u in (13,20,28,35):
        for s in(-1,1): sb(u,s*3,G+1,p['edge']); sb(u,s*3,G+2,p['lamp'])
    # stage: raised floor, back wall, frames
    fl(37,-11,G,46,11,G,p['floor']); fl(38,-11,G+1,46,11,G+1,p['floor'])
    fl(37,-3,G+1,37,3,G+1,{'wither':'purpur_stairs','deep':'prismarine_brick_stairs','creaking':'resin_brick_stairs'}[w.mat]+f'[facing={w.face(1,0)}]')
    fl(37,-11,G+1,37,-4,G+1,p['hedge']); fl(37,4,G+1,37,11,G+1,p['hedge'])
    fl(46,-11,G+2,46,11,G+10,p['wall'])
    for v in(-11,-7,7,11):
        fl(45,v,G+2,45,v,G+11,p['pillar']+('[axis=y]' if 'pillar' in p['pillar'] else '')); sb(45,v,G+12,p['cap'])
    fl(46,-11,G+11,46,11,G+11,p['edge']); sb(46,0,G+12,p['cap'])
    frames=[f'{w.mat}_rose_golden_{t}' for t in TOOLS]+w.extra+[f'{w.mat}_rose_golden_{t}' for t in('horse_armor','nautilus_armor')]+['rose']
    for i,n in enumerate(frames):
        r,c=divmod(i,6); v=-5+2*c; y=G+8-2*r; x,z=w.at(45.42,v); sb(46,v,y,p['frame'])
        item=(it('minecraft:potion',f'"minecraft:potion_contents":{{potion:"{M}:{n[1:]}"}}') if n[0]=='!' else it('rosegoldequipment:rose_gold_ingot') if n=='rose' else it(f'{M}:{n}'))
        o.append(f'summon minecraft:item_display {x+.5} {y+.5} {z+.5} {{item:{item},item_display:"fixed",Rotation:[{w.yaw(1,0)}f,0f],brightness:{{sky:15,block:15}},'
                 f'transformation:{{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[1.25f,1.25f,1.25f]}},Tags:["showcase"]}}')
    # full sets, untrimmed
    for v,h,ps,hand,off in((0,2,POSES[2],'sword',None),(-3,1,POSES[5],'spear',None),(3,1,POSES[10],'pickaxe',None)):
        for k in range(h): sb(42,v,G+2+k,p['ped'] if k==0 else p['cap'])
        x,z=w.at(42,v); o.append(stand(x+.5,G+2+h,z+.5,w.yaw(-1,0)+(0 if v==0 else (12 if v<0 else -12)),w.mat,ps,hand,off))
    for v,ps,hand in((-1.6,POSES[7],'hoe'),(1.6,POSES[11],'shovel')):
        x,z=w.at(40,v); o.append(stand(x+.5,G+2,z+.5,w.yaw(-1,0),w.mat,ps,hand,small=True))
    # the horse
    hx,hz=w.at(41,-8); fl(39,-10,G+1,43,-6,G+1,p['under'] if p['under']!='soul_soil' else 'grass_block')
    o.append(f'summon minecraft:horse {hx+.5} {G+2} {hz+.5} {{NoAI:1b,Tame:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,Variant:{dict(wither=0,deep=4,creaking=1)[w.mat]},Rotation:[{w.yaw(-1,0)+25}f,0f],equipment:{{body:{it(f"{M}:{w.mat}_rose_golden_horse_armor")},saddle:{it("minecraft:saddle")}}},Tags:["showcase"]}}')
    # the nautilus, floating over a small pool so its armor shows clearly
    fl(39,6,G+1,43,10,G+1,p['edge']); fl(40,7,G,42,9,G,'sea_lantern'); fl(40,7,G+1,42,9,G+1,'water')
    fl(39,6,G+2,43,10,G+2,p['edge']); fl(40,7,G+2,42,9,G+2,'water')
    sb(40,7,G+3,'lily_pad'); sb(42,9,G+3,'lily_pad')
    nx,nz=w.at(41,8); o.append(f'summon minecraft:nautilus {nx+.5} {G+3.5} {nz+.5} {{NoAI:1b,Silent:1b,Invulnerable:1b,PersistenceRequired:1b,NoGravity:1b,Rotation:[{w.yaw(-1,0)+35}f,0f],equipment:{{body:{it(f"{M}:{w.mat}_rose_golden_nautilus_armor")},saddle:{it("minecraft:saddle")}}},Tags:["showcase"]}}')
    # planting and titles
    for u in(39,44):
        for v in(-5,5): sb(u,v,G+1,p['under']); sb(u,v,G+2,p['plant'])
    x,z=w.at(45,0); o.append(text(x+.5-w.at(1,0)[0]*.0,G+9.75,z+.5,w.yaw(-1,0),[(w.title,w.color,True)],3.2,''))
    x,z=w.at(12,0)
    o.append(text(x+.5,G+5.4,z+.5,w.yaw(-1,0),[(w.title,w.color,True),(w.bonus,'#FFFFFF',False)],1.9,''))
    return o
SETUP=['gamerule advance_time false','gamerule advance_weather false','gamerule spawn_mobs false','gamerule mob_griefing false','gamerule random_tick_speed 0','gamerule respawn_radius 0','gamerule send_command_feedback false','time set 2500','weather clear','difficulty peaceful']

class Rcon:
    def __init__(s,port=25575,pw='showcase'):
        s.s=socket.create_connection(('127.0.0.1',port),timeout=600); s.i=0; s.send(3,pw)
    def send(s,t,b):
        s.i+=1; d=struct.pack('<ii',s.i,t)+b.encode()+b'\0\0'; s.s.sendall(struct.pack('<i',len(d))+d)
        n=struct.unpack('<i',s.rd(4))[0]; return s.rd(n)[8:-2].decode('utf-8','replace')
    def rd(s,n):
        b=b''
        while len(b)<n:
            c=s.s.recv(n-len(b)); assert c,'server closed the connection'; b+=c
        return b
    def __call__(s,c): return s.send(2,c)
BADREPLY=re.compile(r'Unknown|Incorrect|Expected|error|Invalid|Failed|Unable|not loaded|Could not|<--\[HERE\]|Can\'t|No such|too ',re.I)

def shots():
    s=[('01_overview',0,G+34,52,180,38),('02_plaza',0.5,G+4,15,180,8),('03_plaza_close',.5,G+3.4,6.2,180,2)]
    for i,w in enumerate(WINGS):
        def cam(n,u,v,y,du,dv,pitch): x,z=w.at(u,v); s.append((f'{i+4:02d}_{w.mat}_{n}',x+.5,G+y,z+.5,w.yaw(du,dv),pitch))
        cam('a_avenue',9,0,4.5,1,0,10); cam('b_stage',33,0,4.5,1,0,0); cam('c_heroes',37,0,3.6,1,0,-6)
        for k,(u,sd) in enumerate(((15,-1),(24,-1),(33,-1),(15,1),(24,1),(33,1))): cam(f'd_trims{k+1}',u,-sd*1.5,2.4,0,sd,-4)
        cam('e_horse',36.5,-6,4,1,0,8); cam('f_nautilus',36.6,8.6,4.2,1,0,6); cam('g_wall',40.5,0,8.4,1,0,0)
    s.append(('99_grove',30,G+16,40,150,12)); return s
if __name__=='__main__':
    cmd=sys.argv[1]
    if cmd=='finish':                        # allow commands in the finished world
        import gzip
        p=f'{sys.argv[2]}/level.dat'; d=gzip.decompress(open(p,'rb').read()); k=b'\x01\x00\x0dallowCommands'; i=d.find(k)
        print('allowCommands found' if i>=0 else 'NO allowCommands in level.dat: '+str(re.findall(rb'[A-Za-z_]{6,}',d))[:1500])
        if i>=0: d=d[:i+len(k)]+b'\x01'+d[i+len(k)+1:]; open(p,'wb').write(gzip.compress(d))
    if cmd=='pack':
        run=sys.argv[2]; f=f'{run}/world/datapacks/showcase/data/showcase/function'; os.makedirs(f,exist_ok=True)
        fmt=sys.argv[3].split('.'); a=[int(x) for x in fmt]
        json.dump({'pack':{'description':'builds the showcase','min_format':a,'max_format':a}},open(f'{run}/world/datapacks/showcase/pack.mcmeta','w'))
        t=terrain(); n=12000; parts=[t[i:i+n] for i in range(0,len(t),n)]
        for i,p in enumerate(parts): open(f'{f}/terrain_{i}.mcfunction','w').write('\n'.join(p)+'\n')
        pl=plants(); open(f'{f}/plants.mcfunction','w').write('\n'.join(pl)+'\n'); print('terrain commands',len(t),'in',len(parts),'| plants',len(pl))
        gen=dict(biome='minecraft:cherry_grove',features=True,lakes=False,layers=[dict(block='minecraft:bedrock',height=1),dict(block='minecraft:stone',height=G+64-4),dict(block='minecraft:dirt',height=3),dict(block='minecraft:grass_block',height=1)],structure_overrides=[])
        open(f'{run}/eula.txt','w').write('eula=true\n')
        open(f'{run}/server.properties','w').write('\n'.join(['level-name=world','level-type=minecraft\\:flat','level-seed=20261231','generate-structures=false','gamemode=creative','difficulty=peaceful','online-mode=false','enable-rcon=true','rcon.password=showcase','rcon.port=25575','max-tick-time=-1','allow-flight=true','spawn-protection=0','view-distance=6','sync-chunk-writes=false','motd=showcase','generator-settings='+json.dumps(gen)])+'\n')
    elif cmd=='shots':
        open(sys.argv[2],'w').write('\n'.join(' '.join(str(v) for v in s) for s in shots())+'\n')
    elif cmd=='build':
        for _ in range(120):
            try: rc=Rcon(); break
            except OSError: time.sleep(3)
            if 'BUILD FAILED' in open('server.log',errors='replace').read(): sys.exit('the server did not start')
        bad=0
        def do(c,quiet=False):
            global bad
            r=rc(c)
            if BADREPLY.search(r) and not quiet and 'Could not set the block' not in r: bad+=1; print('!!',c[:260],'\n   ->',r[:300])
            return r
        for c in SETUP: do(c)
        lo,hi=-(RAD+12)//16-1,(RAD+12)//16+1
        for a in range(lo,hi+1,8):
            for b in range(lo,hi+1,8): print(do(f'forceload add {a*16} {b*16} {min(a+7,hi)*16} {min(b+7,hi)*16}'))
        time.sleep(25)
        for y in range(G+1,G+50,20):             # the flat world's own trees and flowers
            for x in range(-RAD-4,RAD+5,40):
                for z in range(-RAD-12,RAD+5,40): do(f'fill {x} {y} {z} {min(x+39,RAD+5)} {y+19} {min(z+39,RAD+5)} air',True)
        for x in range(-RAD-4,RAD+5,120):          # and the dirt its trees stood on
            for z in range(-RAD-12,RAD+5,120): do(f'fill {x} {G} {z} {min(x+119,RAD+5)} {G} {min(z+119,RAD+5)} grass_block replace dirt',True)
        i=0
        while os.path.exists(f'{sys.argv[2]}/world/datapacks/showcase/data/showcase/function/terrain_{i}.mcfunction'): print(do(f'function showcase:terrain_{i}')); time.sleep(3); i+=1
        cmds=plaza()
        for w in WINGS: cmds+=wing(w)
        for c in cmds: do(c)
        print(do('function showcase:plants')); time.sleep(5)
        do('kill @e[type=item]',True); do('kill @e[type=bee]',True)
        do(f'setworldspawn 0 {G+1} 20 180 0'); 
        for t in ('armor_stand','item_display','horse','nautilus','text_display'): print(t,do(f'execute if entity @e[type={t},tag=showcase]',True))
        do('forceload remove all'); do('datapack disable "file/showcase"',True); print(do('save-all flush')); print('commands',len(cmds),'problems',bad); do('stop')
