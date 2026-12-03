"""Validate generated assets and registration without requiring the game engine."""
from pathlib import Path
import re
import subprocess
import numpy as np
from PIL import Image
root=Path(__file__).resolve().parents[2]
a=root/'core/src/main/assets'
j=root/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
assets=(j/'Assets.java').read_text()
expected=re.findall(r'String (FORGE_\w+) = "(sounds/apd_forge_[a-z]+\.mp3)";',assets)
assert len(expected)==11
all_sounds=assets.split('String[] all = new String[]{',1)[1].split('};',1)[0]
for name,path in expected:
    assert name in all_sounds
    assert name in (j/'effects/ForgeSfx.java').read_text()
    pcm=subprocess.check_output(['ffmpeg','-v','error','-i',str(a/path),'-f','f32le','-ac','1','-ar','44100','-'])
    data=np.frombuffer(pcm,dtype=np.float32)
    assert 0.3<len(data)/44100<1.3 and np.isfinite(data).all()
    assert .1<np.max(np.abs(data))<1, (path,np.max(np.abs(data)))
    print(f'{path}: {len(data)/44100:.2f}s, peak {np.max(np.abs(data)):.3f}')
atlas=Image.open(a/'environment/apd_forge_heat_glow.png').convert('RGBA')
assert atlas.size==(256,32)
y,x=np.indices((16,16)); edges=[y,15-x,15-y,x]
for mask in range(1,16):
    idx=mask+1; x0=16*(idx%16);y0=16*(idx//16)
    actual=np.array(atlas.crop((x0,y0,x0+16,y0+16)))[:,:,3]
    expected=np.rint(95*np.maximum.reduce([np.maximum(0,1-edge/13)**2 for bit,edge in enumerate(edges) if mask&(1<<bit)]))
    assert np.array_equal(actual,expected)
print('11 audio assets decoded without clipping; 15 directional spill masks verified.')
