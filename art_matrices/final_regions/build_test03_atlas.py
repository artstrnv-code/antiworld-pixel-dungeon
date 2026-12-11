"""Rebuild TEST03 overlays from the original matrices and sand atlas. Pillow required."""
from pathlib import Path
from PIL import Image
import json
root=Path(__file__).resolve().parent
project=root.parent.parent
atlas_path=project/'core/src/main/assets/environment/tiles_final_desert.png'
D=json.loads((root/'matrices.json').read_text(encoding='utf-8'))
palette={k:tuple(bytes.fromhex(v)) for k,v in D['palette'].items()}
im=Image.open(atlas_path).convert('RGBA'); width=im.width//16

def xy(i):return i%width*16,i//width*16

def tile(i):
    x,y=xy(i);return im.crop((x,y,x+16,y+16))

def write(i,frame):im.paste(frame,xy(i))

def matrix(name,idx):
    a=D['assets'][name];out=Image.new('RGBA',tuple(a['frame_size']))
    out.putdata([palette[c] for row in a['frames'][idx] for c in row]);return out.resize((16,16),Image.Resampling.NEAREST)

# The mirage is a transparent overlay; the map tile itself must be opaque.
for i in range(3):
    base=tile(320+i);base.alpha_composite(matrix('frozen_mirages',i));write(340+i,base)
# Build visibly distinct burial depths using existing dune/sand motifs, not crypt/rock.
for i in range(4):
    sand,dune=tile(320+i),tile(324+i)
    write(343+i,Image.blend(sand,dune,.35))
    write(347+i,Image.blend(sand,dune,.8))
    wall=dune.copy();pixels=wall.load()
    for y in range(16):
        for x in range(16):
            r,g,b,a=pixels[x,y];shade=0.72 if y>=12 else 1.12 if y<=2 else .94
            pixels[x,y]=tuple(min(255,round(v*shade)) for v in (r,g,b))+(255,)
    write(351+i,wall)
for i in range(340,355):assert tile(i).getchannel('A').getextrema()==(255,255),i
im.save(atlas_path)
print('PASS 15 opaque atlas tiles (3 mirages, 12 burial)')
