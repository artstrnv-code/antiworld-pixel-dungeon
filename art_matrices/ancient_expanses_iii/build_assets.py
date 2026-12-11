"""Rebuild the new city atlas from existing native terrain and authored matrices.
Requires Pillow. The item atlas is patched only in the reserved chest slot.
"""
from pathlib import Path
from PIL import Image
import json
root=Path(__file__).resolve().parents[2]
pack=json.loads(Path(__file__).with_name('ancient_expanses_iii_matrices.json').read_text(encoding='utf-8'))
for name,asset in pack['assets'].items():
    w,h=asset['size']; cols=asset['columns']; frames=asset['frames']; palette=asset['palette']
    out=Image.new('RGBA',(cols*w,((len(frames)+cols-1)//cols)*h))
    for i,frame in enumerate(frames):
        assert len(frame)==h and all(len(row)==w for row in frame)
        for y,row in enumerate(frame):
            for x,ch in enumerate(row):out.putpixel((i%cols*w+x,i//cols*h+y),tuple(palette[ch]))
    out.save(root.parent/asset['path'])
a=root/'core/src/main/assets';env=a/'environment'
atlas=Image.open(env/'tiles_ancient_sewers.png').convert('RGBA')
arch=Image.open(env/'walking_city_architecture.png').convert('RGBA')
for i in range(6):
    idx=304+i; t=arch.crop((16*i,0,16*i+16,16))
    if i==3:
        wall=arch.crop((32,0,48,16));wall.alpha_composite(t);t=wall
    atlas.paste(t,(idx%16*16,idx//16*16))
door=Image.open(env/'walking_city_stasis_door.png').convert('RGBA')
atlas.paste(door.crop((0,0,16,16)),(310%16*16,310//16*16));atlas.save(env/'tiles_walking_city.png')
items=Image.open(a/'sprites/items.png').convert('RGBA');chest=Image.open(env/'walking_city_stasis_chest.png').convert('RGBA').crop((0,0,16,16))
box=(0,61*16,16,62*16);current=items.crop(box)
assert not current.getchannel('A').getbbox() or current.tobytes()==chest.tobytes(), 'Chest slot occupied by unrelated art'
items.paste(chest,(0,61*16));items.save(a/'sprites/items.png')

# Explicit terrain indices for separate street/interior and sky features.
surface=Image.open(env/'city_surfaces_v2.png').convert('RGBA')
def terrain_cell(atlas, index, frame):
    atlas.paste(surface.crop((16*frame,0,16*frame+16,16)),(index%16*16,index//16*16))
city=Image.open(env/'tiles_walking_city.png').convert('RGBA')
for index,frame in [(304,0),(305,1),(308,2),(311,3),(312,4),(318,10)]: terrain_cell(city,index,frame)
city.save(env/'tiles_walking_city.png')
paradise=Image.open(env/'tiles_ancient_sewers.png').convert('RGBA')
for index,frame in [(313,5),(314,6),(315,7),(316,8),(317,9)]:terrain_cell(paradise,index,frame)
paradise.save(env/'tiles_paradise_city.png')
