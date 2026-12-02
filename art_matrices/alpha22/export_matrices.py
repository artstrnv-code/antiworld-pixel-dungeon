"""Rebuild exact PNG assets from editable matrices and RGBA palettes. Requires Pillow."""
from pathlib import Path
from PIL import Image
import json
HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[1]
for a in json.loads((HERE/'manifest.json').read_text()):
    lines=(ROOT/a['matrix']).read_text().splitlines()
    w,h=map(int,lines[0].split())
    palette={k:tuple(bytes.fromhex(v[1:])) for k,v in json.loads((ROOT/a['palette']).read_text()).items()}
    rows=[line.split() for line in lines[1:]]
    assert len(rows)==h and all(len(r)==w for r in rows), a['name']
    im=Image.new('RGBA',(w,h)); im.putdata([palette[t] for row in rows for t in row])
    p=ROOT/a['path']; p.parent.mkdir(parents=True,exist_ok=True); im.save(p)
