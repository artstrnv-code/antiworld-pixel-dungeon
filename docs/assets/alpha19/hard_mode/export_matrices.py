"""Export the resolved APD pixel matrices exactly as authored; requires Pillow."""
from pathlib import Path
from collections import defaultdict
import json
from PIL import Image
ROOT=Path(__file__).resolve().parent
palettes=json.loads((ROOT/'palettes.json').read_text(encoding='utf8'))
meta=json.loads((ROOT/'frames.json').read_text(encoding='utf8'))
frames=defaultdict(list)
for line in (ROOT/'matrices.txt').read_text(encoding='utf8').splitlines():
    if not line or line.startswith('#'):continue
    if line.startswith('['):
        group,name=line[1:-1].split(); rows=[];frames[group].append((name,rows))
    else:
        assert len(line)==16 and set(line)<=palettes[group].keys(),(group,name,line)
        rows.append(line)
for group,entries in frames.items():
    assert [n for n,_ in entries]==meta[group]['names']
    assert all(len(rows)==16 for _,rows in entries)
    assert all(0<=i<len(entries) for seq in meta[group]['animations'].values() for i in seq)
    pal=palettes[group]; symbols=list(pal)
    data=[[symbols.index(c) for _,rows in entries for c in rows[y]] for y in range(16)]
    obj={'width':16*len(entries),'height':16,'frame_width':16,'frame_height':16,'palette':{str(i):pal[c] for i,c in enumerate(symbols)},'pixels':data}
    decoded=[tuple(bytes.fromhex(obj['palette'][str(p)])) for row in data for p in row]
    atlas=Image.new('RGBA',(obj['width'],16));atlas.putdata(decoded);atlas.save(ROOT/f'{group}.png')
    (ROOT/f'{group}_matrix.json').write_text(json.dumps(obj,separators=(',',':')),encoding='utf8')
    assert list(Image.open(ROOT/f'{group}.png').getdata())==decoded
    assert all(any(c!='.' for row in rows for c in row) for _,rows in entries)
print(f'Validated {len(frames)} sheets / {sum(len(v) for v in frames.values())} frames / {sum(len(v) for v in frames.values())*256} pixels')
