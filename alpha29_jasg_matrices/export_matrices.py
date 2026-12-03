from pathlib import Path
import json
from PIL import Image
root=Path(__file__).parent
for name,m in json.loads((root/'manifest.json').read_text()).items():
 p=root/name; pal=json.loads((p/'palette.json').read_text()); w,h,c,n=[m[k] for k in ('frame_width','frame_height','columns','frames')]
 out=Image.new('RGBA',(w*c,h*((n+c-1)//c)))
 for i in range(n):
  f=Image.new('RGBA',(w,h)); data=[tuple(pal[t]) for t in (p/f'{i:03d}.txt').read_text().split()]; assert len(data)==w*h; f.putdata(data); out.paste(f,((i%c)*w,(i//c)*h))
 out.save(p/m['image'])
