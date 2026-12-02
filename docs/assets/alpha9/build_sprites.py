from PIL import Image,ImageDraw,ImageFont
from pathlib import Path
from io import BytesIO
import zipfile,json,math,shutil

OUT=Path('/mnt/data/APD_ALPHA9_manual_sprites')
Z=zipfile.ZipFile('/mnt/data/APD_ALPHA8_1_SOURCE.zip')
ROOT='SPD_Fork_DEV3_1/core/src/main/assets/'
P={'.':(0,0,0,0),'k':'171824','d':'28263d','s':'41455e','m':'656d88','l':'8d9fb4','c':'b6dce3','w':'effaff','p':'a981bc','v':'684d89','g':'65d8da','r':'e18cae','a':'b0db78','b':'485c79','n':'252c48','o':'363e55','t':'566982','u':'7596ae','h':'c8c4da'}
P={k:tuple(bytes.fromhex(v))+(255,) if isinstance(v,str) else v for k,v in P.items()}
manifest={}; allsets={}
def read(n):return Image.open(BytesIO(Z.read(ROOT+n))).convert('RGBA')
def canvas():return Image.new('RGBA',(16,16))
def pixel_art(rows):
    # Each character is one explicitly authored pixel. Short rows are centered.
    assert len(rows)<=16
    im=canvas(); y0=16-len(rows)
    for y,row in enumerate(rows):
        assert len(row)<=16,(row,len(row))
        x0=(16-len(row))//2
        for x,k in enumerate(row):im.putpixel((x+x0,y+y0),P[k])
    return im

def tile(rows):
    assert len(rows)==16 and all(len(r)==16 for r in rows),[(len(r),r) for r in rows]
    return pixel_art(rows)
def edits(im,coords):
    im=im.copy()
    for x,y,k in coords:
        assert 0<=x<16 and 0<=y<16
        im.putpixel((x,y),P[k])
    return im

def sheet(name,frames,groups=None,cols=16):
    cols=min(cols,len(frames)); rows=math.ceil(len(frames)/cols)
    im=Image.new('RGBA',(16*cols,16*rows))
    for i,f in enumerate(frames):
        assert f.size==(16,16)
        im.paste(f,((i%cols)*16,(i//cols)*16))
    im.save(OUT/(name+'.png'));allsets[name]=frames
    manifest[name]={'file':name+'.png','frame_width':16,'frame_height':16,'columns':cols,'frames':len(frames),'animations':groups or {}}

# Palette groups manually selected for the original sprites. No generated imagery.
MAPS={
'snake':{'d':'000000 386800','s':'67b500','m':'7bd900','c':'ffe565','l':'ccb751','r':'ff0000'},
 'thief':{'k':'040f06 07270e 152b1c','d':'063a0d 1e3e28 22452d','s':'0a5f12 264d32 2a643c 4b4035','m':'287a3a 65564b 75685e 796656 7e6b5e','l':'339c43 887360 938275 97806b a38a78','c':'b59a86','w':'ffffff'},
 'warlock':{'k':'000000 1f0d03 1f0640','d':'290852 3d1602 3b116c','v':'592880 662d91','s':'52775c 7d4b19','m':'78987f a3a3a3','l':'91ae99 a6c0ab afc5b4 cecece','c':'c8d5c8 ceddd1 e2e2de','w':'e5e5e5 ffffff'},
 'ghoul':{'k':'000000 2f2f2f 311c0c','d':'3f2410 4f2d14','s':'4a5962 626262 693b1a','m':'697b83 8fa0a5','l':'9aaaa8 a7b3b6 bac5c1','c':'bcccca c6d0cf d3d3d3','w':'dae0de'},
 'eye':{'k':'301c49 790000','d':'4b2e6e 52366f 5a5841','v':'6b459a 714f93','m':'747254 916ab9 99977a 9c8493','l':'ae8ad4 b297b9 b8a7c9 b3b299 b3af80 bc8080','c':'c8ace3 c8b5dc ccc9a3 d7d6b8 d9c5e3 dbd9a3','w':'e4d6f1 e6e4d1 ffffff','r':'e68080 db4d00'},
 'bee':{'k':'000000 312c2a','d':'4d4743 704522','v':'8a662b','p':'b79643 c19040','g':'ffef00 ffff78','l':'baa58f'},
}
MAP={n:{tuple(bytes.fromhex(h)):P[k] for k,hs in m.items() for h in hs.split()} for n,m in MAPS.items()}
# Hero palettes: use a fixed silver ramp, with a class-specific coloured middle tone.
# Original pixel coordinates and all animation poses are preserved; no resampling.
def recolor(px,name):
    r,g,b,a=px
    if a<80:return P['.']
    if name=='ghost':
        if max(r,g,b)<40:return P['k']
        return P['w'] if a>230 else P['l'] if a>170 else P['s']
    if (r,g,b) in MAP.get(name,{}):return MAP[name][(r,g,b)]
    v=(r*3+g*6+b)//10
    if v<24:return P['k']
    if v<48:return P['d']
    if v<82:return P['s']
    if v<120:return P['v' if name in ('mage','duelist','rogue') else 'm']
    if v<163:return P['m' if name!='huntress' else 'b']
    if v<198:return P['l']
    if v<230:return P['c']
    return P['w']
def base_frame(name,w,h,i,tier=0):
    src=read('sprites/'+name+'.png'); x=i*w;y=tier*h
    f=src.crop((x,y,x+w,y+h)); im=canvas(); ox=(16-w)//2; oy=16-h
    # Eyes use an 18 px native cell. Trim top/bottom by one pixel; no scaling.
    if h==18:oy=-1
    for yy in range(h):
        for xx in range(w):
            dy=yy+oy
            if 0<=dy<16:im.putpixel((xx+ox,dy),recolor(f.getpixel((xx,yy)),name))
    return im

def ripple(im,phase=0):
    # Authored displacement for each scanline; not random. Pixel positions only.
    offsets=([0,0,1,1,0,-1,-2,-1,0,1,2,1,0,-1,0,0], [0,-1,-1,0,1,2,1,0,-1,-2,-1,0,1,1,0,0])[phase%2]
    out=canvas()
    for y,dx in enumerate(offsets):
        for x in range(16):
            if 0<=x+dx<16:out.putpixel((x+dx,y),im.getpixel((x,y)))
    return out

def droplet(im, x,y):return edits(im,[(x,y,'s'),(x,y+1,'c')])
puddle=pixel_art(['...s...','..slm..','..dsc..','.dmlsmd.','ksmccslmk','dssmmssdd'])
# Manually authored locations for liquid drips and reflection glints in individual poses.
# Original motion frames retained, including death poses.
spec=[('snake','amalgam_snake',12,11,14,{'idle':[0,1,2,3],'run':[4,5,6,7],'attack':[8,9,10,9,0],'die':[11,12,13,15]},[(10,8),(10,8),(9,8),(10,8),(6,12),(5,12),(7,12),(6,12),(10,8),(10,7),(11,7)]),
('thief','amalgam_thief',12,13,13,{'idle':[0,1],'run':[0,2,3,4],'attack':[10,11,12,0],'die':[5,6,7,8,9,14]},[(4,11),(4,10),(4,11),(3,11),(5,11),None,None,None,None,None,(4,11),(4,11),(5,11)]),
('warlock','amalgam_warlock',12,15,11,{'idle':[0,1],'run':[0,2,3,4],'attack':[0,5,6],'die':[7,8,9,10,12]},[(3,12),(4,12),(3,11),(4,11),(3,11),(3,12),(4,12)]),
('ghoul','amalgam_ghoul',12,14,14,{'idle':[0,1],'run':[2,3,4,5,6,7],'attack':[0,8,9],'crumple':[0,10,11,12],'die':[0,10,11,12,13,15]},[(4,11),(4,11),(4,10),(4,10),(4,11),(4,11),(5,10),(5,11),(4,11),(3,11)]),
('eye','amalgam_eye',16,18,10,{'idle':[0,1,2],'run':[5,6],'charge':[3,4],'attack':[4,3],'die':[7,8,9,11]},[(7,13),(8,13),(7,13),(8,13),(7,13),(8,13),(7,13)]),
('ghost','amalgam_ghost',14,15,8,{'idle':[0,1],'run':[0,1],'attack':[0,2,3],'die':[0,4,5,6,7,9]},[(5,11),(6,11),(5,10),(6,10)]),
('bee','amalgam_bee',16,16,11,{'idle':[0,1,2],'run':[0,1,2],'attack':[3,4,5,6],'die':[7,8,9,10,12]},[(6,12),(7,12),(7,12),(9,12),(10,12),(9,12),(10,12)])]
for src,n,w,h,count,groups,drips in spec:
    frames=[base_frame(src,w,h,i) for i in range(count)]
    for i,pos in enumerate(drips):
        if pos:frames[i]=droplet(frames[i],*pos)
    if src=='eye':
        # Central dark pupil and pink iris stay identifiable.
        for i in [0,1,2,5,6]:
            frames[i]=edits(frames[i],[(10,6,'r'),(11,6,'k')])
    if src=='bee':
        for i in groups['attack']:frames[i]=edits(frames[i],[(5,13,'a'),(5,14,'a')])
    frames += [ripple(frames[0]),puddle.copy()];groups['hurt']=[count,0]
    sheet(n,frames,groups)

# Six class forms, based on the class-specific equipment tier of the vanilla hero.
# 21 original frames + 2 explicitly displaced hit frames.
classes=['warrior','mage','rogue','huntress','duelist','cleric']
for name in classes:
    fs=[base_frame(name,12,15,i,6) for i in range(21)]
    for i in [0,1,2,3,4,5,6,7,13,14,15,16,17,18,19,20]:
        fs[i]=edits(fs[i],[(4,13,'s'),(4,14,'m'),(11,12,'l')])
    # Distinct class accents, hand-selected; class equipment remains recognizable.
    accents={'warrior':[(5,8,'c'),(6,9,'w')], 'mage':[(5,10,'p'),(6,11,'v')], 'rogue':[(6,7,'p'),(7,7,'v')], 'huntress':[(5,9,'g'),(4,10,'b')], 'duelist':[(5,10,'p'),(6,10,'h')], 'cleric':[(7,9,'w'),(6,10,'w'),(7,10,'w'),(8,10,'w'),(7,11,'w')]}
    for i in [0,1,13,14,15]:fs[i]=edits(fs[i],accents[name])
    fs += [ripple(fs[0],0),ripple(fs[0],1)]
    sheet('you_'+name,fs,{'idle':[0,1],'run':[2,3,4,5,6,7],'attack':[13,14,15,0],'cast':[16,17,16,17],'leap':[18],'hurt':[21,22,0],'die':[8,9,10,11,12]})

# Independently authored 16x16 matrices for the melting boss and distortions.
forms=[pixel_art(r) for r in [
['....kkk....','...kscwk...','..kswwlsk..','..kcwddmk..','..klkddsk..','.ksmkkslm..','.ksclvssk..','kmlskdclsmk','ksskmdksclk','kd.kclmkslk','...kscsk...','..kslkmsk..','.ksmk..slk.','ksmkddkclsk','dssmmssmsdd'],
['....kk.....','...ksck.k..','..kscwlks..','.kswlkdmm..','.kclddksk..','..kmdvlsmk.','.kslkkcsmk.','ksmckdlsmk.','kdkclskdclk','..kswkkmslk','..klsdksm..','.ksmk..csk.','ksmk..kslsk','dsmmsssmssd'],
['......kk....','...k.kclk...','..kskswwk...','..klwlkdk...','.ksmkkdmclk.','.klkdsclsmk.','..ksclkkms..','ksmkkdcwlsk.','kclskkswldk.','.kskmlskmck.','..kmclkkmk..','.kslk..ksmk.','ksmk..kslmk.','dssmccsmsdd.'],
['...kk.......','..kswkk.....','..kcwlmk....','.kslkdclsk..','..kkdkslmk..','.kslckdmclk.','ksmkkscwsdk.','kclk..kslmk.','ksmkkdclsk..','.kslclksmck.','..ksmkksmk..','.ksmk..clsk.','kslk..ksmlsk','dssmccssmsdd'],
['....kkk....','...kslck...','..kscwlsk..','..kldkdmk..','.ksmkscsk..','.kclkddsmk.','ksmkclksmck','kdkclskdclk','..kswkkmslk','..klsdksm..','.ksmk..csk.','ksmk..kslsk','dsmmsssmssd'],
['....kkk....','...kslck...','..kscllsk..','..krwrksk..','.kskwklsmk.','.kclksksmk.','kskrwwrksmk','klskwkskrwk','ksmkrskskwk','.kslksmk...','..kclsmk...','.ksmk..csk.','ksmk..kslsk','dssmccsmsdd'],
['....kkk....','...kscsk...','..kslclsk..','.kskdkkmsk.','.kdkwwkdkk.','kskwwkwksmk','kskdddddksk','kckdddddklk','kskwkwwksmk','.kslkkksmk.','..kclsmk...','.ksmk..csk.','ksmk..kslsk','dssmccsmsdd'],
['....k......','...ksk.....','..ksclkk...','..kcldsmk..','.ksmkkclsk.','.kclksmssk.','ksmkclksmck','kdkclskdclk','.ksmmkkmslk','..klsdksm..','.ksmk..csk.','ksmk..kslsk','dsmmsssmssd']]]
# Individually placed glitch pixels on the 4 unstable forms.
for i,patch in enumerate([[(1,5,'g'),(2,5,'g'),(12,8,'p'),(13,8,'p')],[(0,9,'p'),(1,9,'p'),(13,4,'g')],[(1,3,'p'),(12,7,'g'),(13,7,'g')],[(0,7,'g'),(1,7,'g'),(13,10,'p'),(14,10,'p')]]):forms[i]=edits(forms[i],patch)
fs=forms[:4]+[ripple(forms[4],0),ripple(forms[4],1),forms[5],forms[6],forms[7],puddle]
sheet('you_phase2',fs,{'idle':[0,1,2,3],'run':[1,2,3,0],'attack':[2,3,1],'hurt_ripple':[4,5,0],'hurt_eyes':[6,0],'hurt_teeth':[7,0],'die':[8,9]},cols=10)

# Environment: explicit 16-pixel rows and per-pixel crack edits.
floor=tile(['oooooooooooooooo','otttttttttttuutb','ottttttttttucutb','otttttttttucuttb','ottttttttucutttb','otttttttucuttttb','ottttttucutttttb','otttttucuttttttb','ottttucutttttttb','otttucuttttttttb','ottucuttttttttub','otucuttttttttutb','oucuttttttttuttb','ocuttttttttutttb','obbbbbbbbbbbbbbb','nnnnnnnnnnnnnnnn'])
floor2=edits(floor,[(10,2,'w'),(9,3,'c'),(8,4,'w'),(7,5,'c'),(6,6,'c'),(5,7,'w')])
crack=[(8,0,'k'),(8,1,'k'),(7,2,'k'),(7,3,'k'),(6,4,'k'),(7,5,'k'),(7,6,'k'),(8,7,'k'),(8,8,'k'),(9,9,'k'),(9,10,'k'),(10,11,'k'),(10,12,'k'),(11,13,'k'),(11,14,'k'),(12,15,'k'),(6,6,'d'),(5,6,'d'),(4,7,'d'),(3,7,'d'),(2,8,'d'),(1,8,'d'),(0,9,'d'),(9,7,'d'),(10,6,'d'),(11,5,'d'),(12,5,'d'),(13,4,'d'),(14,3,'d'),(15,3,'d'),(8,9,'c'),(7,8,'c'),(7,7,'c'),(6,5,'c')]
floor_cracked=edits(floor2,crack)
wall=tile(['kkkkkkkkkkkkkkkk','slllllllllllllls','mcccccccccccccms','smmmmmmmmmmmmmss','ksttttttttttttsk','ksttttttttucutsk','kstttttttucuttsk','ksttttttucutttsk','kstttttucuttttsk','ksttttucutttttsk','kstttucuttttttsk','ksttucutttttttsk','kstucuttttttttsk','ksbbbbbbbbbbbbsk','smmmmmmmmmmmmmms','kkkkkkkkkkkkkkkk'])
wall_cracked=edits(wall,[(x,y,k) for x,y,k in crack if 1<x<14 and 3<y<14])
pit=tile(['dddddddddddddddd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dkkkkkkkkkkkkkkd','dddddddddddddddd'])
edge=tile(['oooooooooooooooo','ottttttttttttttb','otttttttucuttttb','ottttttucutttttb','otttttucuttttttb','ottttucuttttlllk','otttucutttllsddk','ottucuttllsddkkk','otucutllsddkkkkk','ocutllsddkkkkkkk','outlsddkkkkkkkkk','ollsdkkkkkkkkkkk','olsdkkkkkkkkkkkk','osdkkkkkkkkkkkkk','odkkkkkkkkkkkkkk','dkkkkkkkkkkkkkkk'])
door=tile(['kkkkkkkkkkkkkkkk','slllllllllllllls','sccccccccccccccs','kstttttkstttttsk','kstttutkstttutsk','ksttuctksttuctsk','kstucutkstucutsk','kstcutlkstcutlsk','kstttcwkwcttttsk','ksttttlkltttttsk','ksttutlkltutttsk','kstucttkstucttsk','kscutttkscutttsk','ksbbbbbkbbbbbbsk','smmmmmmmmmmmmmms','kkkkkkkkkkkkkkkk'])
opening=tile(['kkkkkkkkkkkkkkkk','slllllllllllllls','sccccccccccccccs','ksskkkkkkkkkkssk','ksckddddddddkcsk','ksckddddddddkcsk','ksckddddddddkcsk','ksckddddddddkcsk','ksckddddddddkcsk','ksckddddddddkcsk','kscknnnnnnnnkcsk','ksckbbbbbbbbkcsk','ksckttttttttkcsk','kscmmmmmmmmmmcsk','smccccccccccccms','kkkkkkkkkkkkkkkk'])
mirror=pixel_art(['....kkkk....','...ksllsk...','..kscwwlsk..','.kscclllmsk.','.kcwllmmmsk.','kscwllmcmslk','kswllmcwmslk','ksllmcwlmslk','kslmcllmmslk','.kslmgpmsk..','.ksmllgmsk..','..ksllmsk...','...ksmsk....','....kmk.....','..ksccmsk...','..kkkkkkk...'])
shards=pixel_art(['.......k....','......klk...','.....kcwk...','.....kclk...','..k..kclk.k.','.ksk.kllkksk','.kclkkmskclk','..ksksskslk.','.ksmclmclmsk','ksmmsclmsmsk','kssssmmssssk','dkkkkkkkkkkd'])
stairs=tile(['oooooooooooooooo','ottttttttttttttb','ottttttttttttttb','ottkkkkkkkkkkttb','ottkddddddddkttb','ottksllllllskttb','ottkbbbbbbbbkttb','ottksllllllskttb','ottkbbbbbbbbkttb','ottksllllllskttb','ottkbbbbbbbbkttb','ottksllllllskttb','ottkbbbbbbbbkttb','ottkkkkkkkkkkttb','obbbbbbbbbbbbbbb','nnnnnnnnnnnnnnnn'])
water=tile(['bbbbbbbbbbbbbbbb','btttttuuuttttttb','btttuuttuuuttttb','bttutttttttutttb','bttttttttttttttb','btttttttttuuttub','btttttttttuuttub','bttttttttttttttb','btttuuuttttttttb','bttutttuuttttttb','bttttttttttttttb','bttttttttttttttb','btttttttuuuttttb','bttttttutttuutub','bttttttttttttttb','bbbbbbbbbbbbbbbb'])
# Tile variants share the same 16x16 geometry. Rotations are pixel permutations.
from PIL.Image import Transpose
pit=tile(['kkkkkkkkkkkkkkkk']*16)
# One straight fractured ledge, rotated for the other three sides.
ledge=tile(['oooooooooooooooo','ottttttttttttttb','otttttttucuttttb','ottttttucutttttb','otttttucuttttttb','ottttucutttttttb','otttucuttttttttb','ottucutttttttttb','otucuttttttttttb','ocuttttttttttttb','lllllllsllllllls','sdddddsddssdddds','dkkkkkkkkdkkkkkd','kkkkkkkkkkkkkkkk','kkkkkkkkkkkkkkkk','kkkkkkkkkkkkkkkk'])
locked=edits(door,[(6,7,'d'),(7,7,'d'),(8,7,'d'),(9,7,'d'),(6,8,'s'),(7,8,'w'),(8,8,'w'),(9,8,'s'),(6,9,'s'),(7,9,'k'),(8,9,'k'),(9,9,'s'),(6,10,'d'),(7,10,'d'),(8,10,'d'),(9,10,'d')])
plain=tile(['oooooooooooooooo','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','ottttttttttttttb','obbbbbbbbbbbbbbb','nnnnnnnnnnnnnnnn'])
assets=[floor,floor2,floor_cracked,wall,wall_cracked,pit,edge,edge.transpose(Transpose.ROTATE_90),edge.transpose(Transpose.ROTATE_180),edge.transpose(Transpose.ROTATE_270),door,opening,mirror,shards,stairs,water,ledge,ledge.transpose(Transpose.ROTATE_90),ledge.transpose(Transpose.ROTATE_180),ledge.transpose(Transpose.ROTATE_270),locked,plain]
sheet('mirror_tiles',assets,cols=8)
manifest['mirror_tiles']['tiles']={str(i):n for i,n in enumerate(['floor','floor_glint','floor_cracked','wall','wall_cracked','chasm','chasm_corner_ne','chasm_corner_nw','chasm_corner_sw','chasm_corner_se','door_closed','door_open','entrance_mirror','shards','stairs','water','ledge_n','ledge_w','ledge_s','ledge_e','door_locked','floor_plain'])}
# Additional standalone prop and animation. Mirror surface changes only, frame stays fixed.
sheet('entrance_mirror',[mirror,edits(mirror,[(4,5,'g'),(5,5,'g'),(9,8,'p'),(10,8,'p')]),edits(mirror,[(6,7,'g'),(7,7,'p'),(8,7,'p'),(10,9,'g')])],{'idle':[0,1,2,1]})
# Assemble native-size atlas and an enlarged, labelled preview. Neither is resampled except NEAREST for preview.
(OUT/'frames.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
# A native atlas using a uniform 16-cell row and a manifest with the start indices.
flat=[]
for n,fs in allsets.items():
    manifest[n]['atlas_start']=len(flat);flat.extend(fs)
atlas=Image.new('RGBA',(256,16*math.ceil(len(flat)/16)))
for i,f in enumerate(flat):atlas.paste(f,((i%16)*16,(i//16)*16))
atlas.save(OUT/'mirror_all_atlas.png')
(OUT/'frames.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
# Preview shows representative frames and actual map tile adjacency.
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',16)
small=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
font2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',20)
pr=Image.new('RGB',(1000,1120),'#202330');d=ImageDraw.Draw(pr)
d.text((24,16),'APD / ALPHA 9 — Зазеркалье',font=font2,fill='#effaff')
def display(f,x,y,z=4):
    s=f.resize((16*z,16*z),Image.Resampling.NEAREST);pr.paste(s,(x,y),s)
for i,f in enumerate(assets[:16]):
    x=24+(i%8)*119;y=53+(i//8)*94;display(f,x,y)
    d.text((x,y+65),manifest['mirror_tiles']['tiles'][str(i)].replace('chasm_corner_','corner '),font=small,fill='#b6dce3')
labels=['Змея','Вор','Гнолл-колдун','Упырь','Злоглаз','Призрак','Пчела']
d.text((24,250),'Амальгама — покой / движение / атака / рябь / смерть',font=font2,fill='#effaff')
for j,(src,n,*_) in enumerate(spec):
    x=24+(j%4)*244;y=282+(j//4)*108
    d.text((x,y),labels[j],font=font,fill='#d1dae4')
    g=manifest[n]['animations'];fs=allsets[n]
    ids=[g['idle'][0],g['run'][-1],g['attack'][-2],g['hurt'][0],g['die'][-1]]
    for i,idx in enumerate(ids):display(fs[idx],x+i*46,y+26,2)
d.text((24,511),'«Ты» — формы первой фазы',font=font2,fill='#effaff')
for j,n in enumerate(classes):
    x=24+(j%3)*325;y=550+(j//3)*111;d.text((x,y),['Воин','Маг','Разбойник','Охотница','Дуэлянт','Клирик'][j],font=font,fill='#d1dae4')
    for i,idx in enumerate([0,3,14,21]):display(allsets['you_'+n][idx],x+i*75,y+24,4)
d.text((24,780),'«Ты» — распад, рябь, глаза и зубы',font=font2,fill='#effaff')
for i,f in enumerate(fs if False else allsets['you_phase2']):display(f,24+(i%10)*96,817,5)
# Native scale map sample.
d.text((24,922),'Пример стыковки тайлов (не скриншот игры)',font=font,fill='#d1dae4')
layout=[[3,3,3,11,3,4,3,3,3,3,3,3,3,3],[3,0,21,0,2,21,16,16,0,21,1,0,0,3],[3,0,12,21,0,6,5,5,0,2,0,13,21,3],[3,1,21,0,0,5,5,5,0,0,21,0,1,3],[3,3,3,0,3,3,3,3,3,3,3,3,3,3]]
for y,row in enumerate(layout):
    for x,i in enumerate(row):display(assets[i],24+x*32,950+y*32,2)
pr.save('/mnt/data/APD_ALPHA9_manual_preview.png')
# Validate every nonempty frame and each referenced animation index.
for n,fs in allsets.items():
    for f in fs:
        assert f.size==(16,16) and f.mode=='RGBA' and f.getbbox(),n
        assert set(f.getchannel('A').getdata())<= {0,255},n
    for key,ids in manifest[n]['animations'].items():assert all(0<=i<len(fs) for i in ids),(n,key)
print('Validated:',len(allsets),'sheets,',len(flat),'frames')

# Frame contact sheet, labelled with exact index; all native pixels enlarged 4x.
height=sum(38+math.ceil(len(v)/12)*86 for v in allsets.values())+24
contact=Image.new('RGB',(1000,height),'#202330'); cd=ImageDraw.Draw(contact); y=12
for n,frames in allsets.items():
    cd.text((16,y),n,font=font,fill='#effaff');y+=32
    for i,f in enumerate(frames):
        x=16+(i%12)*82;yy=y+(i//12)*86
        cd.rectangle((x,yy,x+63,yy+63),fill='#2e3342')
        big=f.resize((64,64),Image.Resampling.NEAREST);contact.paste(big,(x,yy),big)
        cd.text((x,yy+65),str(i),font=small,fill='#b6dce3')
    y+=math.ceil(len(frames)/12)*86+6
contact.save('/mnt/data/APD_ALPHA9_manual_frames.png')
