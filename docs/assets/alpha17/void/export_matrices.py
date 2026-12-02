"""Render the hand-authored pixel matrices exactly; no procedural drawing."""
from pathlib import Path
from collections import defaultdict
import json
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent
PALETTE = {'.':'00000000','o':'181522ff','v':'413956ff','m':'71628dff','k':'272132ff','H':'e7e0ffff','r':'8e5bd0ff','l':'bfa2efff','s':'55545fff','t':'92909aff','d':'6c6978ff'}
frames = defaultdict(list)
for line in (ROOT/'matrices.txt').read_text(encoding='utf-8').splitlines():
    if not line or line.startswith('#'):
        continue
    if line.startswith('['):
        group, name = line[1:-1].split()
        rows = []
        frames[group].append((name, rows))
    else:
        assert len(line) == 16 and set(line) <= PALETTE.keys(), (group, name, line)
        rows.append(line)
animations = {'vanishing':{'idle':[0,1],'run':[2,3],'attack':[4,5,0],'hurt':[6,0],'vanish':[7,8,9,10]},'void_portal':{'idle':[0,1,2,3]},'void_statue':{'mob':[0],'item':[1]}}
meta = {}
for group, entries in frames.items():
    atlas = Image.new('RGBA',(16*len(entries),16))
    for idx,(name,rows) in enumerate(entries):
        assert len(rows)==16,(group,name,len(rows))
        frame = Image.new('RGBA',(16,16))
        frame.putdata([tuple(bytes.fromhex(PALETTE[c])) for row in rows for c in row])
        atlas.paste(frame,(idx*16,0))
    atlas.save(ROOT/f'{group}.png')
    # Numeric RGBA palette-index matrix, compatible with the documented APD source format.
    symbols=list(PALETTE)
    obj={'width':atlas.width,'height':atlas.height,'frame_width':16,'frame_height':16,'palette':{str(i):PALETTE[c] for i,c in enumerate(symbols)},'pixels':[[symbols.index(c) for _,rows in entries for c in rows[y]] for y in range(16)]}
    (ROOT/f'{group}_matrix.json').write_text(json.dumps(obj,separators=(',',':')),encoding='utf-8')
    decoded=[tuple(bytes.fromhex(obj['palette'][str(p)])) for row in obj['pixels'] for p in row]
    assert decoded==list(Image.open(ROOT/f'{group}.png').getdata())
    meta[group]={'file':f'{group}.png','frame_width':16,'frame_height':16,'columns':len(entries),'frames':len(entries),'names':[n for n,_ in entries],'animations':animations[group]}
(ROOT/'frames.json').write_text(json.dumps(meta,indent=2),encoding='utf-8')
# Contact sheet: nearest-neighbor enlargement for inspection only.
scale=5; cell=100; width=1120; height=390
preview=Image.new('RGB',(width,height),'#201e2a'); d=ImageDraw.Draw(preview)
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
heading=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
for y,(group,entries) in zip([10,138,266],frames.items()):
    d.text((12,y),group,fill='#e8e2f0',font=heading)
    atlas=Image.open(ROOT/f'{group}.png')
    for i,(name,_) in enumerate(entries):
        x=12+i*cell; top=y+22
        for a in range(0,80,10):
            for b in range(0,80,10):
                d.rectangle((x+a,top+b,x+a+9,top+b+9),fill=('#302d3b' if (a+b)%20==0 else '#3b3746'))
        im=atlas.crop((i*16,0,(i+1)*16,16)).resize((80,80),Image.Resampling.NEAREST)
        preview.paste(im,(x,top),im); d.text((x,top+84),f'{i} {name}',fill='#ded7e7',font=font)
preview.save(ROOT/'preview.png')
print('Verified:',sum(len(e) for e in frames.values()),'frames, exact PNG/JSON round trip')
