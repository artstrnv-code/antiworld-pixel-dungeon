"""Authoring source for pixel matrices. All shapes are integer pixel art; no resampling.
Run once to regenerate matrices.json. build_assets.py renders the canonical matrices.
"""
from PIL import Image, ImageDraw
import json, random, math
from pathlib import Path
ROOT=Path(__file__).resolve().parent
# One shared, explicit RGBA palette. Dot is transparent.
P={'.':'00000000','k':'211c29ff','K':'352b38ff','q':'50404aff','g':'6c5960ff','G':'897574ff','h':'aa9690ff','H':'ccbbb0ff','b':'503839ff','B':'78503dff','c':'a36d46ff','C':'c5955cff','d':'e3b978ff','D':'f4d895ff','e':'fff0c0ff','j':'5c7150ff','J':'94a766ff','r':'713d43ff','R':'b65c55ff','o':'f18c4aff','O':'ffb64fff','y':'ffe06bff','v':'4b416cff','V':'72669cff','m':'a294c8ff','M':'d9c9eaff','n':'315668ff','N':'4d889aff','t':'79bfc6ff','a':'b4e5dfff','A':'e8fff0ff','s':'423e48ff','S':'625b65ff','l':'847b80ff','L':'a6a0a0ff','i':'e9e2d8ff','x':'f4f0eaff','f':'727051ff','p':'bdab83ff','z':'9d805dff','Z':'bfa073ff'}
RGBA={k:tuple(bytes.fromhex(v)) for k,v in P.items()}; REV={v:k for k,v in RGBA.items()}
assets={}
class Canvas:
    def __init__(self,w=16,h=16,bg='.'):
        self.im=Image.new('RGBA',(w,h),RGBA[bg]); self.d=ImageDraw.Draw(self.im)
    def poly(self,pts,c): self.d.polygon(pts,fill=RGBA[c])
    def rect(self,xy,c): self.d.rectangle(xy,fill=RGBA[c])
    def line(self,pts,c,w=1): self.d.line(pts,fill=RGBA[c],width=w)
    def dot(self,x,y,c): self.d.point((x,y),fill=RGBA[c])
    def ellipse(self,xy,c): self.d.ellipse(xy,fill=RGBA[c])
    def rows(self):
        return [''.join(REV[self.im.getpixel((x,y))] for x in range(self.im.width)) for y in range(self.im.height)]
def add(name, group, frames, anim, anchor=None, note=''):
    assert name not in assets
    w,h=frames[0].im.size
    assert all(c.im.size==(w,h) for c in frames)
    assets[name]={'group':group,'frame_size':[w,h],'anchor':anchor or [w//2,h-1],'animations':anim,'note':note,'frames':[c.rows() for c in frames]}
def loop(n,rate=6): return {'loop':{'frames':list(range(n)),'fps':rate,'loop':True}}
# Djinn: 5x5 footprint, raised sprite 80x96, origin at lower centre.
# Gold cuffs, dark violet contour, warm sand body, cool magic only at casts.
def djinn(mode, f=0):
    c=Canvas(80,96); bob=[0,-1,-2,-1][f%4] if mode=='idle' else 0
    # curling sand tail, layered angular silhouette
    shift=[0,3,5,2][f%4] if mode in ('idle','move','cast') else 0
    c.poly([(33,47),(49,47),(56,58),(51,69),(40,76),(36+shift,82),(47+shift,86),(58+shift,80),(62+shift,83),(55+shift,92),(42,94),(24,89),(21,82),(27,72),(32,66),(27,59)],'k')
    c.poly([(35,49),(47,49),(53,58),(48,67),(37,75),(32+shift,82),(43+shift,89),(53+shift,88),(57+shift,84),(53,91),(42,92),(27,87),(24,82),(31,72),(35,65),(30,59)],'B')
    c.poly([(36,53),(47,54),(50,60),(44,67),(33,75),(29,82),(34,86),(43,89),(32,87),(28,82),(34,73),(39,65)],'C')
    c.line([(38,56),(44,61),(40,67),(32,76),(31,81)],'d',2)
    c.line([(35,87),(43,90),(51,89)],'c')
    # shoulders / chest
    def p(pts,col): c.poly([(x,y+bob) for x,y in pts],col)
    def r(xy,col): x,y,X,Y=xy;c.rect((x,y+bob,X,Y+bob),col)
    def ln(pts,col,w=1):c.line([(x,y+bob) for x,y in pts],col,w)
    p([(26,19),(34,17),(46,17),(54,20),(58,28),(54,41),(49,52),(43,60),(37,60),(31,52),(25,41),(22,29)],'k')
    p([(28,21),(36,20),(44,20),(52,22),(55,29),(51,40),(47,51),(41,57),(38,56),(33,49),(29,39),(25,29)],'c')
    p([(28,24),(34,22),(39,27),(38,39),(33,42),(29,36)],'C'); p([(43,26),(48,22),(53,26),(51,35),(47,41),(42,39)],'B')
    ln([(39,29),(39,42),(42,47)],'d',2); ln([(31,43),(35,48),(40,49),(46,46)],'B',2)
    # diagonal embroidered vest, belt
    p([(28,22),(32,20),(49,44),(46,49),(42,47)],'v'); ln([(30,23),(45,43),(47,45)],'m')
    p([(32,49),(47,49),(49,53),(43,57),(37,57),(31,53)],'k'); p([(33,50),(46,50),(46,53),(40,55),(34,53)],'d'); r((38,50,42,54),'B'); r((39,51,41,53),'t')
    # arms, from shoulder to gesture. End points vary by animation.
    if mode in ('cast','laser'): ends=[(12,15),(8,30),(12,46),(18,50)] if mode=='cast' else [(10,29),(7,29),(6,29),(12,30)]; left=ends[f%4]; right=(68-left[0]+8,left[1])
    elif mode=='surrender': left=[(15,37),(20,45),(24,52),(28,54)][f%4];right=(80-left[0],left[1])
    elif mode=='hurt': left=(9+f*3,34+f*4);right=(70-f*3,37+f*3)
    else: left=(12,43+f%2);right=(67,43-(f%2))
    for side,end in [(-1,left),(1,right)]:
        sx=27 if side<0 else 53; sy=27+bob; ex,ey=end;ey+=bob; mx=sx+side*10; my=34+bob if mode!='laser' else 29+bob
        c.line([(sx,sy),(mx,my),(ex,ey)],'k',11);c.line([(sx,sy),(mx,my),(ex,ey)],'c',8);c.line([(sx,sy-2),(mx,my-2),(ex,ey-2)],'d',2)
        # wrist cuff and palm
        cx=int((ex*3+mx)/4);cy=int((ey*3+my)/4)
        c.rect((cx-4,cy-4,cx+4,cy+4),'k');c.rect((cx-3,cy-3,cx+3,cy+3),'D');c.line([(cx-2,cy+2),(cx+2,cy+2)],'B');c.dot(cx,cy,'t')
        c.ellipse((ex-4,ey-4,ex+4,ey+4),'k');c.ellipse((ex-3,ey-3,ex+3,ey+3),'C');c.line([(ex-2,ey-2),(ex+2,ey-2)],'d')
        if mode in ('cast','laser') and f in (1,2):
            c.poly([(ex,ey-7),(ex+5,ey),(ex,ey+7),(ex-5,ey)],'N');c.poly([(ex,ey-4),(ex+3,ey),(ex,ey+4),(ex-3,ey)],'a');c.dot(ex,ey,'A')
    # face / turban
    p([(29,8),(33,4),(46,4),(51,8),(52,17),(49,23),(45,27),(40,28),(35,26),(30,21)],'k')
    p([(32,12),(48,12),(48,20),(44,25),(39,26),(34,23),(32,20)],'C');p([(41,14),(48,14),(47,21),(43,24),(41,23)],'B')
    p([(28,13),(29,8),(34,5),(38,2),(45,3),(51,7),(53,12),(48,15),(32,15)],'k');p([(30,12),(31,8),(37,5),(43,4),(49,8),(51,12),(46,13),(33,13)],'D')
    ln([(32,8),(38,10),(47,7)],'C',2);ln([(32,12),(40,13),(49,10)],'e');p([(40,5),(43,8),(40,12),(37,8)],'n');r((39,7,41,9),'a')
    # eyes and expression
    if mode=='surrender' and f>=2: ln([(34,17),(37,18)],'k');ln([(43,18),(46,17)],'k')
    else: r((34,16,37,17),'k');r((43,16,46,17),'k');r((35,16,36,16),'A' if mode in ('laser','cast') else 'y');r((44,16,45,16),'A' if mode in ('laser','cast') else 'y')
    ln([(40,17),(39,20),(41,20)],'B');ln([(37,22),(43,22)],'k');p([(36,23),(40,25),(44,23),(43,27),(40,29),(37,27)],'q')
    if mode=='hurt': c.line([(30,31),(37,35),(32,40)],'o' if f==0 else 'R',2)
    return c
frames=[];anim={}
for name,n,fps,lp in [('idle',4,5,True),('move',4,8,True),('cast',4,8,False),('laser',4,9,False),('hurt',2,7,False),('surrender',4,4,False)]:
    start=len(frames);frames.extend(djinn(name,i) for i in range(n));anim[name]={'frames':list(range(start,start+n)),'fps':fps,'loop':lp}
add('ancient_djinn','sprites',frames,anim,[40,94],'5x5 proposed collision footprint; anchor is lower centre, sprite includes 16 px raised height. Surrender is not death.')
# Betrayer: two phases, petrified and released, invisible shimmer, last expression.
def traitor(mode,f):
    c=Canvas(16,24); stone=mode=='stone'; sh=0 if stone else [0,-1,0,1][f%4]
    def p(pts,col):c.poly([(x,y+sh) for x,y in pts],col)
    def r(xy,col):x,y,X,Y=xy;c.rect((x,y+sh,X,Y+sh),col)
    robe='S' if stone else 'v'; shade='s' if stone else 'K'; trim='l' if stone else 'd'; skin='L' if stone else 'H'
    p([(5,8),(10,8),(13,12),(13,17),(14,21),(11,23),(4,23),(1,21),(3,17),(3,12)],'k')
    p([(5,10),(10,10),(12,13),(11,17),(13,21),(9,22),(4,22),(3,21),(5,16),(4,13)],robe)
    p([(7,11),(9,12),(9,20),(6,22),(5,21)],shade);r((6,12,6,20),trim);r((9,13,9,20),trim)
    p([(4,3),(6,1),(10,1),(12,4),(12,8),(9,11),(6,10),(4,8)],'k');p([(5,4),(10,3),(11,5),(10,8),(8,9),(6,8)],skin)
    p([(4,4),(5,2),(10,2),(12,5),(10,5),(8,4),(6,5)],shade);r((6,5,6,6),'k');r((9,5,9,6),'k');r((7,8,9,8),'q')
    if stone:
        c.line([(4,12),(6,15),(5,19),(8,20)],'q');c.line([(10,3),(8,5),(9,8)],'s');c.dot(10,6,'t' if f else 'N');c.dot(2,20,'t')
    if mode=='cast':p([(3,12),(1,9),(0,9),(0,12),(3,16)],'k');r((0,8,2,10),'t' if f%2 else 'a');r((13,10,15,12),'a')
    if mode=='attack':c.line([(11,13),(15,6 if f%2 else 10)],'k',3);c.line([(11,13),(15,6 if f%2 else 10)],'H')
    if mode=='last':r((6,5,7,6),'r' if f>=2 else 'k');r((9,6,10,7),'k');r((7,8,10,9),'r' if f>=2 else 'q')
    if mode=='death':
        # collapse with face and silhouette sinking, final frame is rubble/cloth
        if f>=2:
            c=Canvas(16,24);c.poly([(2,21),(4,18),(8,19),(10,16),(12,19),(14,21),(12,23),(3,23)],'k');c.poly([(3,21),(5,19),(8,20),(10,18),(12,21),(10,22),(4,22)],'v');c.rect((9,19,11,20),'H');c.dot(7,21,'d')
        elif f==1:
            c.im=c.im.crop((0,4,16,24));base=Image.new('RGBA',(16,24));base.paste(c.im,(0,4));c.im=base
    if mode=='vanish':
        # discrete dither, not runtime invisibility state
        for y in range(24):
            for x in range(16):
                if (x+2*y+f)%4 < f: c.im.putpixel((x,y),RGBA['.'])
    return c
frames=[];anim={}
for name,n,fps,lp in [('stone',2,3,True),('idle',4,5,True),('cast',4,8,False),('attack',4,10,False),('vanish',4,9,False),('last',4,4,False),('death',3,5,False)]:
    st=len(frames);frames.extend(traitor(name,i) for i in range(n));anim[name]={'frames':list(range(st,st+n)),'fps':fps,'loop':lp}
add('paradise_betrayer','sprites',frames,anim,[8,23],'Stone phase, released phase, summoning, vanish and last words. Death after dialogue.')
# Tile sets. Textures use low contrast; hazards will be separately composited.
def sand(i):
    c=Canvas(bg='Z');rng=random.Random(3640+i)
    for _ in range(23):
        x,y=rng.randrange(16),rng.randrange(16);c.dot(x,y,rng.choice(['z','C','d','p']))
    for x,y in [(2,5),(10,11)]: c.line([(x,y),(x+2,y)],'p')
    return c
add('desert_sand','environment',[sand(i) for i in range(4)],{'variants':{'frames':[0,1,2,3],'fps':0,'loop':False}})
def dune(i):
    c=sand(i);o=i%3
    c.poly([(0,11-o),(3,7-o),(7,3+o),(11,2+o),(15,4+o),(15,13),(11,11),(5,12),(0,15)],'c')
    c.poly([(0,11-o),(3,7-o),(7,3+o),(11,2+o),(15,4+o),(15,6+o),(10,4+o),(7,6+o),(3,10-o),(0,13-o)],'D')
    c.line([(2,12),(5,9),(9,7),(13,8)],'C',2);c.line([(7,13),(11,12),(15,13)],'B');c.dot(12,5,'t');c.dot(7,6,'a')
    return c
add('frozen_dune','environment',[dune(i) for i in range(4)],{'variants':{'frames':[0,1,2,3],'fps':0,'loop':False}},note='Terrain variants, not animation. Continuous dunes are generated in world code.')
def crypt(i,kind):
    if kind=='sand':
        c=Canvas(bg='q');c.poly([(0,1),(5,0),(10,2),(15,1),(15,14),(9,15),(3,13),(0,15)],'z');rng=random.Random(i+381)
        for _ in range(28):c.dot(rng.randrange(16),rng.randrange(16),rng.choice(['C','Z','q','p']))
    elif kind=='wall':
        c=Canvas(bg='k');
        for y in (0,6,12):
            for x in range(-4 if y==6 else 0,16,8):
                c.rect((x,y,min(x+6,15),min(y+4,15)),'S');c.line([(x,y),(min(x+6,15),y)],'l');c.dot(x+2,y+2,'q')
        if i%2: c.line([(9,0),(9,4),(7,6),(7,10),(5,12)],'k')
    else:
        c=Canvas(bg='s');rng=random.Random(i+39)
        for y in (0,8):
            for x in (0,8):c.rect((x+1,y+1,x+7,y+7),'q' if (x+y+i)%3 else 'S');c.line([(x+1,y+1),(x+7,y+1)],'g')
        for _ in range(8):c.dot(rng.randrange(16),rng.randrange(16),'G')
    return c
for name,kind in [('crypt_floor','floor'),('crypt_wall','wall'),('crypt_sand','sand')]:add(name,'environment',[crypt(i,kind) for i in range(4)],{'variants':{'frames':[0,1,2,3],'fps':0,'loop':False}})
def entrance():
    c=Canvas(32,32);c.poly([(0,31),(0,20),(4,17),(4,8),(11,2),(20,2),(27,8),(27,17),(31,20),(31,31)],'k');c.poly([(2,31),(2,21),(6,18),(6,9),(12,4),(19,4),(25,9),(25,18),(29,21),(29,31)],'z');c.poly([(9,28),(9,12),(13,8),(18,8),(22,12),(22,28)],'k');c.line([(7,18),(7,10),(12,5),(19,5),(24,10),(24,18)],'D',2);c.line([(10,28),(21,28)],'g',2);c.line([(11,25),(20,25)],'q');c.line([(12,22),(19,22)],'S');c.poly([(0,28),(7,25),(12,29),(20,30),(27,26),(31,28),(31,31),(0,31)],'C');return c
add('crypt_entrance','environment',[entrance()],{'static':{'frames':[0],'fps':0,'loop':False}},[16,31],'2x2 decorative entrance; passability supplied by level logic.')
# Frozen mirage as static optical fragments, not real mobs or terrain.
def mirage(kind):
    c=Canvas(32,32)
    if kind==0: # distant palms and pool
        c.ellipse((3,22,28,29),'n');c.ellipse((6,23,25,27),'N');c.line([(8,25),(20,25)],'a');c.line([(11,23),(13,10)],'t',2);c.poly([(13,10),(4,11),(8,7),(13,8),(17,4),(17,8),(24,8),(19,11),(24,14),(16,12)],'N')
    elif kind==1:
        c.poly([(4,27),(4,13),(10,7),(22,7),(28,13),(28,27),(22,27),(22,15),(19,12),(13,12),(10,15),(10,27)],'N');c.line([(4,12),(10,7),(22,7),(28,12)],'a');c.line([(7,16),(7,24)],'t')
    else:
        c.poly([(6,24),(9,19),(9,12),(13,8),(19,8),(23,12),(23,19),(26,24)],'n');c.poly([(12,11),(16,9),(20,11),(20,17),(16,21),(12,17)],'t');c.line([(5,25),(27,25)],'N')
    for y in range(32):
        for x in range(32):
            if (x+2*y)%4==0: c.im.putpixel((x,y),RGBA['.'])
    return c
add('frozen_mirages','environment',[mirage(i) for i in range(3)],{'variants':{'frames':[0,1,2],'fps':0,'loop':False}},[16,29],'Static variants, visual only; no behavior implied.')
# Props and items.
def root():
    c=Canvas();c.poly([(6,2),(9,2),(10,6),(13,8),(12,10),(9,9),(8,14),(6,15),(4,13),(5,9),(2,10),(1,8),(4,6)],'k');c.poly([(6,5),(8,5),(9,8),(7,13),(6,14),(5,12),(7,8),(3,8)],'C');c.line([(7,4),(5,1)],'j',2);c.line([(8,4),(11,1)],'J',2);c.dot(7,10,'d');return c
add('desert_edible_root','items',[root()],{'static':{'frames':[0],'fps':0,'loop':False}})
def tablet(i):
    c=Canvas();c.poly([(3,1),(12,1),(14,3),(14,13),(12,15),(2,15),(1,13),(1,3)],'k');c.poly([(3,2),(11,2),(13,4),(13,12),(11,14),(3,14),(2,12),(2,4)],['G','p','C'][i%3]);c.line([(3,3),(11,3),(12,4)],'H');c.line([(3,13),(11,13)],'q');
    for y in (5,8,11):
        c.line([(4,y),(4,y+1)],'q');c.dot(6,y,'q');c.line([(8,y),(10,y),(10,y+1)],'q')
    if i==1:c.poly([(10,1),(14,1),(14,6),(11,5),(9,3)],'.')
    if i==2:c.line([(9,2),(7,6),(8,9),(6,14)],'q')
    return c
add('prophecy_tablets','items',[tablet(i) for i in range(3)],{'variants':{'frames':[0,1,2],'fps':0,'loop':False}},note='Decorative scratches only, no actual text; content rendered separately.')
def note():
    c=Canvas();c.poly([(2,2),(12,2),(14,4),(13,14),(3,14),(1,12)],'k');c.poly([(3,3),(11,3),(13,5),(12,13),(3,13),(2,11)],'D');c.line([(4,5),(10,5)],'B');c.line([(4,7),(11,7)],'B');c.line([(4,9),(8,9)],'B');c.line([(5,11),(10,11)],'c');c.dot(11,4,'e');return c
add('prophecy_research_note','items',[note()],{'static':{'frames':[0],'fps':0,'loop':False}})
# 16x16 tile overlay warnings. Border dashes are intentionally bright and non-filled.
def warning(kind,f):
    c=Canvas(); color='O' if f%2==0 else 'y'
    for j in (1,5,9,13):
        c.line([(j,0),(min(j+1,15),0)],color);c.line([(j,15),(min(j+1,15),15)],color);c.line([(0,j),(0,min(j+1,15))],color);c.line([(15,j),(15,min(j+1,15))],color)
    if kind=='vortex':c.line([(4,8),(5,5),(10,5),(12,8),(10,11),(6,11),(5,9),(8,7),(9,8)],color)
    elif kind=='wind':c.line([(3,8),(12,8),(8,4)],color,2);c.line([(12,8),(8,12)],color,2)
    elif kind=='projectile':c.line([(2,8),(5,8)],color);c.line([(7,8),(9,8)],color);c.poly([(11,5),(14,8),(11,11)],color)
    elif kind=='laser':c.line([(0,7),(15,7)],color);c.line([(0,9),(15,9)],color);c.dot(7,8,'y')
    else:c.line([(3,5),(7,8),(3,11)],color,2);c.line([(8,5),(12,8),(8,11)],color,2)
    return c
for kind in ['vortex','wind','projectile','laser','avalanche']:
    add('warn_'+kind,'effects',[warning(kind,i) for i in range(2)],loop(2,4),[8,8],'Warning only. For directional patterns default points east; transform to match forecast.')
# Active hazard frames, separately rendered from telegraph.
def vortex(f):
    c=Canvas(32,32);colors=['B','c','C','d','D'];
    for i in range(6):
        y=5+i*4;w=13-i*2;cx=16+int(2*math.sin((f+i)*math.pi/3));c.line([(cx-w,y),(cx-w+3,y-2),(cx+w-3,y-2),(cx+w,y),(cx+w-3,y+2),(cx-w+3,y+2),(cx-w,y)],colors[min(i,4)],2);c.line([(cx-w+2,y),(cx+1,y),(cx+4,y-1)],'e' if i%2==f%2 else 'C')
    for i in range(8):
        x=(i*7+f*3)%30+1;y=(i*11+f*5)%29+1;c.dot(x,y,'d')
    return c
add('djinn_sand_vortex','effects',[vortex(i) for i in range(6)],loop(6,10),[16,16])
def wind(f):
    c=Canvas();
    for i,y in enumerate((3,7,12)):
        x=(f*3+i*5)%10;c.line([(x,y),(min(15,x+5),y),(min(15,x+7),y-1)],'t');c.line([(max(0,x-3),y+1),(min(15,x+3),y+1)],'a');c.dot((x+9)%16,y,'A')
    return c
add('djinn_wind','effects',[wind(i) for i in range(6)],loop(6,10),[8,8])
def orb(f):
    c=Canvas();c.line([(1,8),(5,8)],'N',2);c.line([(2+(f%3),6),(6,6)],'t');c.poly([(10,2),(13,5),(15,8),(12,12),(9,14),(5,11),(4,7),(6,4)],'n');c.ellipse((6,4,13,11),'N');c.ellipse((7,5,12,10),'t');c.ellipse((8,6,11,9),'A');c.dot(12,4+f%3,'a');return c
add('djinn_magic_projectile','effects',[orb(i) for i in range(4)],loop(4,12),[8,8])
def beam(f,cap):
    c=Canvas();left=0;right=15 if not cap else 11
    c.rect((left,4,right,11),'n');c.rect((left,5,right,10),'N');c.rect((left,6,right,9),'t');c.rect((left,7,right,8),'A');
    if cap:c.poly([(11,4),(15,8),(11,11)],'t');c.poly([(11,7),(14,8),(11,9)],'A')
    for x in range((f*3)%6,16,6):c.dot(x,3,'a');c.dot((x+2)%16,12,'t')
    return c
for cap in [False,True]:add('djinn_laser_'+('tip' if cap else 'segment'),'effects',[beam(i,cap) for i in range(4)],loop(4,12),[8,8],'East-facing segment; tile repetition or rotation chosen by actual hit path.')
def avalanche(f):
    c=Canvas();
    for y in range(2,15):
        edge=(y*3+f*2)%6+8
        c.line([(max(0,edge-10),y),(edge,y)],'C' if y%3 else 'd',1)
        c.dot(max(0,edge-4),y,'D');c.dot(min(15,edge+1),y,'B')
    for i in range(5): c.dot((i*5+f*3)%16,(i*3+f)%16,'e')
    return c
add('desert_avalanche','effects',[avalanche(i) for i in range(6)],loop(6,10),[8,8])
def burst(f):
    c=Canvas();r=2+f*2
    for i in range(8):
        a=i*math.pi/4; x=round(8+r*math.cos(a));y=round(8+r*math.sin(a));x1=round(8+(r-2)*math.cos(a));y1=round(8+(r-2)*math.sin(a));c.line([(x1,y1),(x,y)],'a' if f<2 else 'N')
    if f<2:c.ellipse((6,6,10,10),'A')
    return c
add('djinn_magic_impact','effects',[burst(i) for i in range(4)],{'impact':{'frames':[0,1,2,3],'fps':12,'loop':False}},[8,8])
# All frame data explicitly serialized, no reliance on drawing source for runtime.
result={'version':1,'palette':P,'assets':assets,'tile_pixels':16,'encoding':'RGBA hex, one palette key per pixel, rows top to bottom'}
(ROOT/'matrices.json').write_text(json.dumps(result,ensure_ascii=False,indent=2),encoding='utf-8')
with (ROOT/'matrices.txt').open('w',encoding='utf-8') as out:
    for k,v in P.items():out.write(f'{k} = #{v}\n')
    for name,a in assets.items():
        out.write(f'\n[{name}] {a["frame_size"]}\n')
        for i,rows in enumerate(a['frames']):out.write(f'frame {i}\n'+'\n'.join(rows)+'\n')
print(len(assets),sum(len(a['frames']) for a in assets.values()))
