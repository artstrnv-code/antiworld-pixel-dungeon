"""Deterministic pixel construction; no image generation or interpolation.
The cave tile layout is inherited from SPD; the droids are new indexed sprites.
"""
from PIL import Image, ImageDraw
from pathlib import Path
import json, random
root=Path(__file__).resolve().parents[2]
assets=root/'core/src/main/assets'; matrices=Path(__file__).parent
P=['#1c1d22','#36353a','#535459','#747779','#989e99','#c5c7b1','#fff0c2','#663137','#a33932','#f95a42','#ffd181','#343b36','#596047','#89905e']
def color(i):return P[i]
def canvas(n):return Image.new('RGBA',(n,n))
def droid(n,kind,frame):
    im=canvas(n);d=ImageDraw.Draw(im);s=n/16;dy=1 if kind in ('linear','aimed') and frame%2==1 else 0
    def box(x,y,w,h,c): d.rectangle((round(x*s),round((y+dy)*s),round((x+w)*s)-1,round((y+dy+h)*s)-1),fill=color(c))
    def poly(points,c): d.polygon([(round(x*s),round((y+dy)*s)) for x,y in points],fill=color(c))
    if frame>=4:
        for x,y in ((3,11),(6,12),(10,10),(12,13),(8,8)):
            if frame==4 or (x+y)%2==0:box(x,y,2,1,2);box(x,y,1,1,4)
        if frame==4:box(7,7,2,2,9);box(8,6,1,4,10);box(6,8,4,1,10)
        return im
    # Stepped circular silhouette, light upper-left steel, deep shadow at bottom.
    poly([(5,1),(10,1),(10,2),(12,2),(12,3),(13,3),(13,5),(14,5),(14,11),(13,11),(13,13),(11,13),(11,14),(5,14),(5,13),(3,13),(3,11),(2,11),(2,5),(3,5),(3,3),(5,3)],0)
    poly([(5,2),(10,2),(10,3),(12,3),(12,5),(13,5),(13,10),(12,10),(12,12),(10,12),(10,13),(5,13),(5,12),(4,12),(4,10),(3,10),(3,5),(4,5),(4,3),(5,3)],2)
    poly([(5,3),(10,3),(10,4),(12,4),(12,8),(11,8),(11,10),(9,11),(5,11),(4,9),(4,5)],3)
    box(6,3,4,1,4);box(5,4,2,1,5);box(4,5,1,2,4)
    # A turning seam on the roller, or a fixed optic band on flying units.
    if kind=='rolling':
        x=[5,7,9,7][frame];box(x,4,1,8,1);box(x+1,5,1,6,4)
        box(6,7,5,3,0);box(7,8,3,1,8);box(8,8,1,1,10 if frame==2 else 9)
    else:
        box(4,6,8,5,1);box(5,7,6,3,0);box(6,7,4,2,7);box(7,8,2,1,9);box(8,7,1,1,10 if frame in (2,3) else 9)
        if kind in ('linear','aimed'):
            box(3,8,1,3,4);box(12,8,1,3,4);box(6,12,4,1,1);box(6,13,4,1,13 if frame%2==0 else 12)
        if kind in ('aimed','scatter','guardian'):
            box(5,4,1,1,6);box(10,4,1,1,4);box(6,11,4,1,1)
        if kind in ('scatter','guardian'):
            for x,y in [(4,5),(11,5),(4,11),(11,11)]:box(x,y,1,1,9 if frame in (2,3) else 7)
            box(7,5,2,1,4);box(7,10,2,1,4)
    if kind=='guardian':
        # Native 80px panel detailing, not a scaled sprite: seams, optic aperture, mineral deposits.
        d=ImageDraw.Draw(im);d.line([(19,25),(26,18),(49,18),(59,25)],fill=color(4),width=1)
        d.line([(19,53),(27,62),(48,62),(57,55)],fill=color(1),width=2)
        for x,y in [(26,21),(50,21),(20,35),(60,35),(27,57),(50,57)]:
            d.rectangle((x,y,x+2,y+2),fill=color(0));d.point((x,y),fill=color(5))
        d.rectangle((27,32,52,48),fill=color(0));d.rectangle((29,34,50,46),fill=color(7));d.rectangle((32,37,47,43),fill=color(8));d.rectangle((35,39,44,41),fill=color(10 if frame in (2,3) else 9))
        d.line([(29,34),(50,34)],fill=color(4),width=1)
        for x,y in [(16,46),(19,48),(22,51),(54,54),(58,51),(60,49),(25,14),(28,13)]:d.rectangle((x,y,x+2,y+1),fill=color(12))
    return im

def terminal(frame):
    im=canvas(16);d=ImageDraw.Draw(im)
    d.polygon([(3,2),(12,2),(13,4),(13,11),(11,11),(11,14),(5,14),(5,11),(3,11)],fill=P[0]);d.rectangle((4,3,12,10),fill=P[2]);d.rectangle((5,4,11,8),fill=P[11]);d.rectangle((6,5,10,7),fill=P[12]);d.line([(6,5),(6,6),(7,6),(7,7),(8,7)],fill=P[6]);d.point((10,7),fill=P[6] if frame%2 else P[13]);d.rectangle((6,11,10,13),fill=P[1]);d.line([(5,10),(11,10)],fill=P[4]);return im

def save(name,frames,dest):
    w,h=frames[0].size;im=Image.new('RGBA',(w*len(frames),h));
    for i,f in enumerate(frames):im.paste(f,(w*i,0))
    im.save(dest)
    # Indexed text includes all source pixels and alpha, no lossy conversion.
    colors=list(dict.fromkeys(im.getdata())); idx={c:i for i,c in enumerate(colors)};digits=max(2,len(f'{len(colors)-1:X}'))
    (matrices/(name+'.palette.json')).write_text(json.dumps({f'{i:0{digits}X}':c for i,c in enumerate(colors)},indent=2))
    (matrices/(name+'.matrix.txt')).write_text('\n'.join(' '.join(f'{idx[im.getpixel((x,y))]:0{digits}X}' for x in range(im.width)) for y in range(im.height))+'\n')
    return im

sprites=[]
for kind,n in [('rolling',16),('linear',16),('aimed',16),('scatter',24),('guardian',80),('terminal',16)]:
    frames=[terminal(i) if kind=='terminal' else droid(n,kind,i) for i in range(6)]
    sprites.append((kind,save('alien_'+kind,frames,assets/'sprites'/('alien_'+kind+'.png'))))
# Preserve SPD's tile indices and exact transparency; mineral tint on cave atlas.
base=Image.open(assets/'environment/tiles_caves.png').convert('RGBA');out=base.copy()
for y in range(base.height):
    for x in range(base.width):
        r,g,b,a=base.getpixel((x,y));v=(r*3+g*5+b*2)//10
        if a:out.putpixel((x,y),(min(255,int(v*1.11)+5),min(255,int(v*.97)+4),min(255,int(v*.86)+6),a))
# Distinct floor variants and embedded fossil shards.
for tile in (1,7):
    x=(tile%16)*16;y=(tile//16)*16;d=ImageDraw.Draw(out)
    for xx,yy in [(4,5),(5,4),(6,4),(7,5),(8,6),(7,7),(5,8),(4,9)]:d.point((x+xx,y+yy),fill='#a69772')
    d.point((x+6,y+5),fill='#d2bf8d');d.point((x+10,y+11),fill='#676e50')
# Shelf is a dedicated 16x16 visual at index 274.
shelf=canvas(16);d=ImageDraw.Draw(shelf);d.rectangle((0,0,15,15),fill='#29292b');d.rectangle((1,1,14,13),fill='#45484b');d.rectangle((2,2,13,4),fill='#8b8e87');d.rectangle((2,5,13,7),fill='#26292c');d.rectangle((2,8,13,10),fill='#757b79');d.rectangle((2,11,13,12),fill='#35393a');d.line((1,1,1,14),fill='#a3a39b');d.line((14,1,14,14),fill='#151719');d.point((3,3),fill='#c4bb9c');d.point((12,9),fill='#b8af8c');out.paste(shelf,(2*16,17*16))
save('tiles_alien',[out],assets/'environment/tiles_alien.png')
# Preview uses nearest-neighbor only.
preview=Image.new('RGBA',(660,420),'#28282e');d=ImageDraw.Draw(preview)
for i,(kind,im) in enumerate(sprites):
    n=im.height; scale=3 if n==80 else 4;f=im.crop((0,0,n,n)).resize((n*scale,n*scale),Image.Resampling.NEAREST)
    if kind=='guardian':x,y=390,20
    else:x,y=20+(i%3)*118,15+(i//3)*133
    preview.alpha_composite(f,(x,y));d.text((x,y+f.height+4),kind,fill='white')
for i,t in enumerate((0,1,16,17,274)):
    f=out.crop((t%16*16,t//16*16,t%16*16+16,t//16*16+16)).resize((64,64),Image.Resampling.NEAREST);preview.alpha_composite(f,(20+72*i,332))
preview.save(matrices/'preview.png')
