"""Manual pixel edits of SPD sprites, plus original pixel matrices. No image generation.
Usage: python draw_sprites.py /path/to/APD_ALPHA5_2_SOURCE.zip
"""
from PIL import Image, ImageDraw, ImageFont
from io import BytesIO
from pathlib import Path
import zipfile, sys, json
OUT=Path(__file__).resolve().parent
Z=zipfile.ZipFile(sys.argv[1] if len(sys.argv)>1 else OUT.parent/'APD_ALPHA5_2_SOURCE.zip')
S=16
T=(0,0,0,0)
def rgb(s): return tuple(bytes.fromhex(s))+ (255,)
def blank(): return Image.new('RGBA',(S,S))
def src(name,w,h,i):
    n=next(n for n in Z.namelist() if n.endswith('/sprites/'+name+'.png'))
    im=Image.open(BytesIO(Z.read(n))).convert('RGBA'); x=i%(im.width//w)*w; y=i//(im.width//w)*h
    f=blank(); f.paste(im.crop((x,y,x+w,y+h)),((16-w)//2,16-h)); return f
# All palette entries are explicitly chosen, not sampled from generated art.
ICE=['172c41','25445f','396781','5e9cb5','92d5e1','e0fbff']
STONE=['20252f','373b48','505765','737e87','9aa6ad','c8d0cf']
STEEL=['151e2a','303d4d','4e6174','74899a','aabcc8','e1e9e8']
BONE=['182b40','33475c','54758c','8aabba','b8dce0','e9f8f5']
def recolor(im,palette, kind):
    f=blank(); colors=[rgb(c) for c in palette]
    for y in range(16):
        for x in range(16):
            r,g,b,a=im.getpixel((x,y))
            if not a: continue
            if kind=='rat' and r>g*1.4 and r>130: v=colors[5] if r>235 else colors[4]
            elif kind=='gnoll' and r>220 and g<150: v=rgb('c1eaf0')
            else:
                l=(r*3+g*6+b)//10
                thresholds={'rat':[35,65,90,115,145], 'gnoll':[30,65,85,115,150], 'crab':[25,65,90,125,165], 'bone':[25,120,155,190,220]}[kind]
                v=colors[sum(l>=q for q in thresholds)]
            f.putpixel((x,y),v)
    return f

def pts(im, coords, color):
    for x,y in coords:
        assert 0<=x<16 and 0<=y<16
        im.putpixel((x,y),rgb(color))

def lines(im, seq, color): ImageDraw.Draw(im).line(seq,fill=rgb(color),width=1)
def pixelmap(rows,palette):
    assert len(rows)<=16 and all(len(row)<=16 for row in rows)
    f=blank()
    for y,row in enumerate(rows):
        for x,c in enumerate(row):
            if c!='.': f.putpixel((x,y),rgb(palette[c]))
    return f

I={'o':'172c41','d':'25445f','m':'396781','b':'5e9cb5','l':'92d5e1','w':'e0fbff','s':'c5d2d8','k':'303d4d','p':'5970b8','g':'8bc9ae'}
META={}
PREVIEW=[]
def sheet(name,frames,anims,fps=None):
    a=Image.new('RGBA',(16*len(frames),16));
    for i,f in enumerate(frames):
        assert f.size==(16,16); assert set(f.getchannel('A').getdata())<={0,255}
        a.paste(f,(16*i,0))
    a.save(OUT/(name+'.png')); META[name]={'frame_width':16,'frame_height':16,'count':len(frames),'animations':anims,'fps':fps or {}}
    PREVIEW.append((name,frames,anims))
    return frames
# Rat: original 15 poses, plus two explicit icy casting poses.
rat=[]
for i in range(15):
    f=recolor(src('rat',16,15,i),ICE,'rat')
    if i<12:
        # Draw a small ice crest attached to the top edge of the back.
        candidates=[(x,y) for x in range(3,9) for y in range(2,10) if f.getpixel((x,y))[3] and not f.getpixel((x,y-1))[3]]
        if candidates:
            x,y=min(candidates,key=lambda p:(p[1],p[0]));
            pts(f,[(x,y-1)],'92d5e1'); pts(f,[(x,y)],'e0fbff')
            if x>1: pts(f,[(x-1,y)],'396781')
    rat.append(f)
f=rat[2].copy(); pts(f,[(8,0),(7,1),(9,1),(8,2)],'92d5e1');pts(f,[(8,1)],'e0fbff');rat.append(f)
f=rat[3].copy();pts(f,[(3,0),(11,0),(7,2)],'e0fbff');pts(f,[(3,1),(11,1),(7,3)],'5e9cb5');rat.append(f)
sheet('frozen_rat',rat,{'idle':[0,0,0,1],'run':[6,7,8,9,10],'melee':[2,3,4,5,0],'cast':[15,16,0],'die':[11,12,13,14]}, {'idle':2,'run':6,'melee':12,'cast':7,'die':10})
# Trickster: no movement; the three dart poses differ by tip colour.
tr=[recolor(src('gnoll',12,15,i),STONE,'gnoll') for i in [42,43,44,45,50,51,52]]
for j in range(4):
    f=tr[j]; pts(f,[(5,5)],'a8b7bd');
    if f.getpixel((5,6))[3]: pts(f,[(5,6)],'373b48')
for c in ['a4edff','e1c65f','bf8ce3']:
    f=tr[2].copy(); lines(f,[(11,9),(14,8)],'303d4d');pts(f,[(12,9),(13,8)],'b5bbc0');pts(f,[(14,8)],c);tr.append(f)
sheet('petrified_trickster',tr,{'idle':[0,0,1,0],'frost_dart':[7,3,0],'paralytic_dart':[8,3,0],'hallucinogenic_dart':[9,3,0],'die':[4,5,6]}, {'idle':2,'frost_dart':10,'paralytic_dart':10,'hallucinogenic_dart':10,'die':10})
# Steel crab: retain raised claw and sweep; manually sharpen edges and add glint.
cr=[recolor(src('crab',16,16,i),STEEL,'crab') for i in range(32,46)]
for i,f in enumerate(cr):
    if i<10:
        edge=[(x,y) for y in range(1,10) for x in range(1,15) if f.getpixel((x,y))[3] and f.getpixel((x,y))[0]>60 and not f.getpixel((x,y-1))[3]]
        for x,y in edge[::3]: pts(f,[(x,y)],'c4d5df')
f=cr[8].copy();pts(f,[(11,1),(10,2),(12,2),(11,3)],'e1e9e8');pts(f,[(11,2)],'ffffff');cr.append(f)
f=cr[9].copy();
# White arc is a separate hand-drawn sweep overlay, never baked into idle.
for x,y,c in [(13,3,'74899a'),(14,4,'aabcc8'),(15,5,'e1e9e8'),(15,6,'e1e9e8'),(14,7,'aabcc8'),(13,8,'74899a')]: pts(f,[(x,y)],c)
cr.append(f)
sheet('steel_crab',cr,{'idle':[0,1,0,2],'run':[3,4,5,6],'windup':[7,8,14,8],'sweep':[15,9,0],'die':[10,11,12,13]}, {'idle':5,'run':10,'windup':5,'sweep':12,'die':12})
# Chained NPC: frame-by-frame fixed chains with limited icy highlights. No walking.
base=recolor(src('skeleton',12,15,0),BONE,'bone')
chains=[[(1,4),(2,5),(3,5),(4,6),(5,7),(6,8)],[(14,4),(13,5),(12,5),(11,6),(10,7),(9,8)],[(1,11),(2,12),(3,12),(4,11),(5,10)],[(14,11),(13,12),(12,12),(11,11),(10,10)]]
def chained(f,stage):
    for j,seq in enumerate(chains):
        for k,(x,y) in enumerate(seq):
            pts(f,[(x,y)],'92d5e1' if (k+j+stage)%2 else '396781')
        pts(f,[seq[0]],'25445f')
    return f
npc=[chained(base.copy(),i) for i in [0,1]]
f=chained(recolor(src('skeleton',12,15,2),BONE,'bone'),0);npc.append(f)
for i in [10,11,12,13]:
    f=recolor(src('skeleton',12,15,i),BONE,'bone');
    if i<12: f=chained(f,i%2)
    npc.append(f)
sheet('chained_skeleton_npc',npc,{'idle':[0,0,0,1],'talk':[0,2,0],'die':[3,4,5,6]}, {'idle':2,'talk':4,'die':8})
# Ally: separate from quest NPC, icy bones and blue chest mark. Stationary in combat.
ally=[recolor(src('skeleton',12,15,i),BONE,'bone') for i in range(17)]
for i,f in enumerate(ally):
    if i<10 or i>=14:
        for x,y in [(7,9),(8,9)]:
            if f.getpixel((x,y))[3]: pts(f,[(x,y)],'92d5e1')
for k in range(3):
    f=ally[0].copy()
    for y in range(16):
        for x in range(16):
            if f.getpixel((x,y))[3] and ((x+y+2*k)%3==0 or (k==2 and y<8)):
                f.putpixel((x,y),rgb('e0fbff') if k==0 else T)
    ally.append(f)
sheet('forget_me_not_skeleton',ally,{'idle':[0,0,1,2,3,0],'attack':[14,15,16,0],'die':[10,11,12,13],'summon':[19,18,17,0],'recall':[17,18,19]}, {'idle':5,'attack':15,'die':12,'summon':10,'recall':10})
# Frozen king: preserve the recognizable golden crown and silhouette behind ice facets.
k=src('ratking',16,16,0); f=blank()
for y in range(16):
    for x in range(16):
        r,g,b,a=k.getpixel((x,y))
        if a: f.putpixel((x,y),(int(r*.63+36),int(g*.66+48),int(b*.64+65),255))
# Ice shell, drawn around original rat; interior remains readable.
for seq in [[(2,14),(1,12),(1,5),(3,2),(5,1),(11,1),(14,4),(14,12),(12,14),(2,14)],[(3,4),(4,3),(5,3)],[(13,5),(13,10)],[(3,12),(4,13),(7,13)]]: lines(f,seq,'5e9cb5')
pts(f,[(2,5),(3,3),(5,2),(6,2),(13,4),(13,6),(4,13)],'b5e9ee');pts(f,[(3,5),(12,11),(4,12)],'396781')
sheet('frozen_rat_king',[f],{'idle':[0]})
# Items: manually specified compact pixel matrices, no source resizing.
P={**I,'a':'2a4860','n':'456ab6','v':'789be5','h':'c2e1ff','y':'d7be65','r':'3e6b55','t':'79aa73','z':'f1f2d9'}
flower=pixelmap([
'................','.....on.........','....onvo.on.....','...onvhyovvo....','....ohyvhyvo....','...onvhyvhno....','...onvovhno.....','.....ohto.......','......ro........','.....otro.......','....otrrto......','...otroto.......','....ooro........','.....ro.........','....or..........','................'],P)
flower2=flower.copy();pts(flower2,[(5,3),(8,4),(10,4),(8,6)],'e0fbff')
flower3=flower2.copy();pts(flower3,[(4,2),(11,3),(3,7),(12,6)],'92d5e1')
petal=pixelmap(['................','................','................','.......oo.......','......ovho......','.....ovhvo......','....ovhvno......','....ovvno.......','.....ono........','......o.........','................'],P)
sheet('forget_me_not',[flower,flower2,flower3],{'uncharged':[0],'charged':[1],'active':[2]})
sheet('forget_me_not_petal',[petal],{'icon':[0]})
# Container: skull embedded in a thick ice base. Open frame is cracked empty shell.
skull=pixelmap(['................','................','.....ooooo......','...oolbbmmoo....','..olwllbmmdo....','..ollssskmdo....','..olskkskmdo....','..obskkskmdo....','..obssksbmdo....','..obksksbmdo....','...omssbmdo.....','...omdbmddo.....','..omlbbmddoo....','.olbbmmmmddo....','..ooooooooo.....','................'],I)
opened=pixelmap(['................','................','................','................','................','................','...oo......oo...','..olbo....obdo..','..olbmo..obmdo..','..obmdo..omddo..','...omdooooddo...','..omlbbmddo.....','..olbbmddoo.....','...ooooooo......','................','................'],I)
crack=skull.copy();lines(crack,[(8,3),(7,4),(8,5),(7,6)],'25445f');pts(crack,[(9,3),(9,5)],'e0fbff')
sheet('frozen_skull',[skull,crack,opened],{'closed':[0],'dig':[0,1,2],'opened':[2]}, {'dig':6})
# Chain links for 8 directions (horizontal, vertical, diagonal), with glint frames.
chain=pixelmap(['................','................','................','................','................','................','..obbo..obbo....','.ol..boob..lo...','..obbo..obbo....','................','................','................','................','................','................','................'],I)
diag=pixelmap(['................','................','................','................','..........obo...','.........ol.bo..','........ob.bo...','.......obbo.....','.....obbo.......','....ob.lo.......','...ol.bo........','....obo.........','................','................','................','................'],I)
sheet('ice_chain',[chain,chain.transpose(Image.Transpose.ROTATE_90),diag,diag.transpose(Image.Transpose.FLIP_LEFT_RIGHT)],{'horizontal':[0],'vertical':[1],'diagonal_up':[2],'diagonal_down':[3]})
# Small trap inserts and warning / attack effect. Overlay art on original floor.
trapbase=['................','................','................','................','.....oooooo.....','....oddddddo....','...odbbbbbbdo...','...odboooobdo...','...odb....bdo...','...odboooobdo...','....oddddddo....','.....oooooo.....','................','................','................','................']
traps=[]
for marks in [[(7,5),(7,6),(7,7),(7,8),(7,9),(6,7),(8,7),(5,7),(9,7)],[(6,6),(8,6),(6,7),(8,7),(7,8),(6,9),(8,9)],[(5,9),(6,8),(6,7),(8,8),(9,6),(9,7),(10,8)]]:
 f=pixelmap(trapbase,I);pts(f,marks,'92d5e1');pts(f,[marks[0]],'e0fbff');traps.append(f)
sheet('ice_traps',traps,{'chill':[0],'freeze':[1],'shards':[2]})
icicle=pixelmap(['.......oo.......','......olwo......','......olbo......','......obbo......','.......lbo......','.......lbo......','.......bo.......','.......bo.......','.......o........','................','................','................','................','................','................','................'],I)
fall=blank();fall.paste(icicle,(0,5));impact=blank();pts(impact,[(3,11),(5,10),(7,9),(8,10),(10,11),(12,10)],'92d5e1');pts(impact,[(6,12),(8,12),(9,13),(4,13),(11,13)],'e0fbff')
sheet('icicle_fx',[icicle,fall,impact],{'fall':[0,1,2]}, {'fall':12})
# Three different dart projectiles, based on the same pixel silhouette.
darts=[]
for tip in ['a4edff','e1c65f','bf8ce3']:
 f=blank();lines(f,[(3,11),(11,3)],'303d4d');lines(f,[(4,11),(11,4)],'c6b99b');pts(f,[(11,3),(12,3),(12,4)],tip);pts(f,[(3,10),(4,12)],'74899a');darts.append(f)
sheet('quest_darts',darts,{'frost':[0],'paralytic':[1],'hallucinogenic':[2]})
(OUT/'frames.json').write_text(json.dumps(META,indent=2,ensure_ascii=False),encoding='utf-8')
# Preview on neutral background, exact nearest-neighbor enlargement only.
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11)
labels={'frozen_rat':'Оледенелая крыса','petrified_trickster':'Окаменелый трикстер','steel_crab':'Стальной краб','chained_skeleton_npc':'Прикованный скелет','forget_me_not_skeleton':'Скелет Незабудки','frozen_rat_king':'Заледенелый Король крыс','forget_me_not':'Незабудка','forget_me_not_petal':'Лепесток','frozen_skull':'Вмёрзший череп','ice_chain':'Ледяная цепь','ice_traps':'Ледяные ловушки','icicle_fx':'Сосулька','quest_darts':'Дротики'}
W=1120; cell=68; cols=16; sections=[]
for name,fs,an in PREVIEW: sections.append((name,fs,an,28+((len(fs)+cols-1)//cols)*86))
can=Image.new('RGB',(W,55+sum(x[3] for x in sections)),'#242932');d=ImageDraw.Draw(can);d.text((16,12),'APD / ALPHA 6 — спрайты 16 × 16',font=font,fill='#e4eef3');y=50
for name,fs,an,h in sections:
 d.text((16,y),f'{labels[name]}  ·  {len(fs)} кадр.',font=font,fill='#d9e8ef');y+=24
 for i,f in enumerate(fs):
  x=16+(i%cols)*cell; yy=y+(i//cols)*86
  d.rectangle((x,yy,x+63,yy+63),fill='#3b424c')
  u=f.resize((64,64),Image.Resampling.NEAREST);can.paste(u,(x,yy),u);d.text((x+4,yy+65),str(i),font=small,fill='#a8b7c4')
 y+=h-24
can.save(OUT.parent/'APD_ALPHA6_sprites_preview.png')
# Animated contact sheet previews, showing a representative action loop per character.
loops=[('frozen_rat','cast'),('petrified_trickster','frost_dart'),('steel_crab','windup'),('forget_me_not_skeleton','attack'),('chained_skeleton_npc','talk'),('frozen_skull','dig')]
lookup={n:(f,a) for n,f,a in PREVIEW}; canvases=[]
for t in range(24):
 c=Image.new('RGB',(600,380),'#242932');dd=ImageDraw.Draw(c)
 for i,(n,a) in enumerate(loops):
  fs,an=lookup[n]; seq=an[a]+(an['sweep'] if n=='steel_crab' else []); idx=seq[(t//2)%12] if (t//2)%12<len(seq) else seq[0]
  x=(i%3)*200+36;y=(i//3)*190+12
  u=fs[idx].resize((128,128),Image.Resampling.NEAREST);dd.rectangle((x,y,x+127,y+127),fill='#3b424c');c.paste(u,(x,y),u)
  dd.text((x-22,y+137),labels[n],font=small,fill='#d9e8ef')
 canvases.append(c)
canvases[0].save(OUT.parent/'APD_ALPHA6_animations.gif',save_all=True,append_images=canvases[1:],duration=125,loop=0,disposal=2)
print('frames',sum(m['count'] for m in META.values()),'sheets',len(META))
