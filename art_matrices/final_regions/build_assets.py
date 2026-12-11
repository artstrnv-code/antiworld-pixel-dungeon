"""Render canonical matrices and validate round-trip. Requires Pillow, not the design script."""
import json
from pathlib import Path
from PIL import Image,ImageDraw,ImageFont
ROOT=Path(__file__).resolve().parent
D=json.loads((ROOT/'matrices.json').read_text(encoding='utf-8')); P={k:tuple(bytes.fromhex(v)) for k,v in D['palette'].items()}
assert len(set(P.values()))==len(P)
manifest={}; images={}; total=0
for name,a in D['assets'].items():
    w,h=a['frame_size'];n=len(a['frames']);strip=Image.new('RGBA',(w*n,h)); frames=[]
    assert all(0<=i<n for an in a['animations'].values() for i in an['frames'])
    assert sorted(i for an in a['animations'].values() for i in an['frames'])==list(range(n))
    for i,rows in enumerate(a['frames']):
        assert len(rows)==h and all(len(row)==w for row in rows)
        pixels=[P[k] for row in rows for k in row];im=Image.new('RGBA',(w,h));im.putdata(pixels);assert im.getbbox() is not None
        if a['group'] in ('sprites','effects','items'): assert any(p[3]==0 for p in pixels)
        strip.paste(im,(i*w,0));frames.append(im)
    folder=ROOT/'png'/a['group'];folder.mkdir(parents=True,exist_ok=True);path=folder/(name+'.png');strip.save(path)
    check=Image.open(path).convert('RGBA')
    for i,im in enumerate(frames):assert check.crop((i*w,0,(i+1)*w,h)).tobytes()==im.tobytes()
    manifest[name]={k:a[k] for k in ('group','frame_size','anchor','animations','note')};manifest[name].update({'path':path.relative_to(ROOT).as_posix(),'frame_count':n,'layout':'horizontal strip','distinct_frames':len(set(im.tobytes() for im in frames))});images[name]=frames;total+=n
(ROOT/'manifest.json').write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding='utf-8')
# Readable preview with native pixel edges; individual strips are separately included.
W,H=1250,1120
im=Image.new('RGB',(W,H),'#28252e');d=ImageDraw.Draw(im)
fontpath='/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf'
try: font=ImageFont.truetype(fontpath,15);big=ImageFont.truetype(fontpath,23);small=ImageFont.truetype(fontpath,12)
except OSError:font=big=small=ImageFont.load_default()
def text(x,y,t,f=font,color='#e7dfd3'):d.text((x,y),t,font=f,fill=color)
def show(name,i,x,y,s):
    frame=images[name][i];frame=frame.resize((frame.width*s,frame.height*s),Image.Resampling.NEAREST);im.paste(frame,(x,y),frame)
text(24,18,'APD / FINAL REGIONS — GRAPHIC MATRICES 01',big)
text(24,53,'01   Ancient Djinn   /   80 × 96 px, 5 × 5 proposed footprint',font,'#e9bf78')
for i,(label,idx) in enumerate([('Idle',0),('Move',5),('Cast',9),('Laser',14),('Hurt',16),('Surrender',21)]):
    x=24+i*202;d.rectangle((x,83,x+185,291),fill='#332d36');show('ancient_djinn',idx,x+12,85,2);text(x+12,298,label)
text(24,337,'02   The Betrayer   /   16 × 24 px',font,'#e9bf78')
for i,(label,idx) in enumerate([('Petrified',0),('Released',3),('Summon',7),('Strike',11),('Vanish',17),('Last words',21),('Death',24)]):
    x=24+i*172;d.rectangle((x,365,x+150,480),fill='#332d36');show('paradise_betrayer',idx,x+43,370,4);text(x+12,487,label)
text(24,530,'03   Desert & crypt   /   terrain, props, items',font,'#e9bf78')
items=[('desert_sand',0,'Sand'),('frozen_dune',0,'Frozen dune'),('crypt_floor',0,'Crypt floor'),('crypt_wall',1,'Crypt wall'),('crypt_sand',1,'Sand cover'),('crypt_entrance',0,'Entrance'),('frozen_mirages',0,'Mirage'),('desert_edible_root',0,'Edible root'),('prophecy_tablets',1,'Tablet'),('prophecy_research_note',0,'Research note')]
for i,(name,idx,label) in enumerate(items):
    x=24+i*121;d.rectangle((x,558,x+111,660),fill='#332d36');f=images[name][idx];s=3 if f.width==32 else 4;show(name,idx,x+(112-f.width*s)//2,560+(96-f.height*s)//2,s);text(x,667,label,small)
text(24,708,'04   Telegraphs (amber) / active attacks (sand or cyan)',font,'#e9bf78')
for i,(k,active,label) in enumerate([('vortex','djinn_sand_vortex','Vortex'),('wind','djinn_wind','Wind'),('projectile','djinn_magic_projectile','Projectile'),('laser','djinn_laser_segment','Laser'),('avalanche','desert_avalanche','Avalanche')]):
    x=24+i*242;d.rectangle((x,737,x+220,900),fill='#332d36');show('warn_'+k,0,x+14,783,4);f=images[active][2];s=3 if f.width==32 else 4;show(active,2,x+109,783-(f.height*s-64)//2,s);text(x+10,909,label);text(x+10,749,'WARN',small,'#ffbd67');text(x+111,749,'ACTIVE',small,'#9ddcd9')
text(24,956,'All previews use nearest-neighbor scaling. Source of truth: matrices.json / matrices.txt.',font)
text(24,985,f'{len(manifest)} resources / {total} frames / explicit RGBA palette / horizontal sprite strips',font)
text(24,1016,'Game logic, atlas binding, timing by game turns, font and music are not included.',font,'#bfb1bf')
im.save(ROOT/'PREVIEW.png')
print(f'OK: {len(manifest)} resources / {total} frames; exact pixel round-trip verified')
