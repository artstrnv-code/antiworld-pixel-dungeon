"""Build ALPHA28's original sound effects and glow overlay; never modify base art.
Run from any directory with Python, numpy, scipy, Pillow and ffmpeg installed.
"""
from pathlib import Path
import subprocess
import tempfile
import numpy as np
from scipy.signal import butter, sosfilt
from scipy.io.wavfile import write
from PIL import Image

ROOT = Path(__file__).resolve().parents[2] / 'core/src/main/assets'
RATE = 44100
rng = np.random.default_rng(28028)

def time(d):
    return np.arange(round(RATE*d))/RATE

def noise(t, lo, hi):
    return sosfilt(butter(2, [lo,hi], fs=RATE, btype='bandpass', output='sos'), rng.normal(0,1,len(t)))

def modes(t, frequencies, decay, gains):
    return sum(g*np.sin(2*np.pi*f*t)*np.exp(-t/d) for f,d,g in zip(frequencies,decay,gains))

def sweep(t, a,b):
    return np.sin(2*np.pi*(a*t+(b-a)*t*t/(2*t[-1])))

def metal(d=.64):
    t=time(d)
    return (.55*modes(t,[105,217,473,827,1369,2203,3541],[.10,.15,.25,.18,.15,.10,.05],[1,.6,.6,.45,.32,.25,.15])
            + .8*noise(t,120,6300)*np.exp(-t/.019))

def add_at(dst, src, seconds, gain=1):
    i=round(seconds*RATE); n=min(len(src),len(dst)-i)
    if n>0: dst[i:i+n]+=src[:n]*gain

def reverb(x):
    y=x.copy()
    for ms,g in [(29,.10),(53,.07),(89,.045),(127,.03)]: add_at(y,x,ms/1000,g)
    return y

def emit(name,x,peak):
    x=reverb(x); x-=np.mean(x)
    # End ramps avoid clicks; retain a small headroom for layered sounds.
    n=min(round(.006*RATE),len(x)//2); x[:n]*=np.linspace(0,1,n)
    n=min(round(.07*RATE),len(x)//2); x[-n:]*=np.linspace(1,0,n)
    x=x*peak/max(1e-9,np.max(np.abs(x)))
    with tempfile.TemporaryDirectory() as d:
        p=Path(d)/'sample.wav'; write(p,RATE,(x*32767).astype(np.int16))
        subprocess.run(['ffmpeg','-hide_banner','-loglevel','error','-y','-i',str(p),'-c:a','libmp3lame','-b:a','96k',str(ROOT/'sounds'/f'apd_forge_{name}.mp3')],check=True)

# A heavy hammer, a metal drag for the windup, and distinct elemental attacks.
emit('hammer',metal(.74),.88)
t=time(.44); emit('windup', (noise(t,180,2900)*.8+sweep(t,160,90)*.13)*np.sin(np.pi*t/.44)**1.4,.52)
t=time(.54); emit('fire',noise(t,100,3600)*np.exp(-t/.20)*(.6+.4*np.sin(2*np.pi*21*t)**2)+.12*sweep(t,95,40)*np.exp(-t/.11),.72)
t=time(.43); emit('shock',(noise(t,450,7800)*.6+sweep(t,740,170)*.23)*np.exp(-t/.14)*(0.5+0.5*np.sign(np.sin(2*np.pi*47*t))),.68)
t=time(.58); emit('frost',modes(t,[817,1379,2357,3689],[.19,.18,.14,.11],[.4,.25,.15,.1])+noise(t,1700,8000)*np.exp(-t/.11)*.65,.57)
t=time(.62); emit('gas',noise(t,480,4400)*np.sin(np.pi*t/.62)**1.5*(.7+.3*np.sin(2*np.pi*12*t)),.46)
t=time(.65); rain=np.zeros_like(t)
for start,gain in [(0,.45),(.08,.55),(.19,.7),(.28,.4)]: add_at(rain,metal(.32),start,gain)
emit('rain',rain,.76)
t=time(.46); heat=noise(t,340,5400)*np.exp(-t/.17)*.45
for start in [.02,.08,.14,.25]:
    u=time(.08);add_at(heat,sweep(u,410,230)*np.exp(-u/.02),start,.12)
emit('heat',heat,.45)
t=time(1.14); emit('melt',noise(t,100,3200)*np.sin(np.pi*t/1.14)**1.2*.75+sweep(t,180,55)*np.exp(-t/.35)*.23,.72)
t=time(1.12); emit('emerge',sweep(t,75,235)*np.sin(np.pi*t/1.12)**1.3*.4+noise(t,220,4200)*np.sin(np.pi*t/1.12)**2*.7,.72)
t=time(1.05); collapse=metal(1.05)*.75;add_at(collapse,metal(.51),.17,.35);add_at(collapse,metal(.42),.38,.25);emit('collapse',collapse,.78)

# Keep the original pink molten metal and blue dream colors; only edit emission.
# Atlas tile 0: stronger metal. Tile 1: previous dream glow, compensated for global alpha.
# Tiles 2..16: floor spill from N/E/S/W (bits 1/2/4/8).
old=Image.open(ROOT/'environment/forge_glow.png').convert('RGBA')
atlas=Image.new('RGBA',(256,32),(0,0,0,0))
metal=np.array(old.crop((0,0,16,16)))
metal[:,:,3]=np.minimum(255,np.rint(metal[:,:,3].astype(float)*1.11)).astype('uint8')
atlas.paste(Image.fromarray(metal),(0,0))
dream=np.array(old.crop((16,0,32,16)))
dream[:,:,3]=np.rint(dream[:,:,3].astype(float)*.19/.32).astype('uint8')
atlas.paste(Image.fromarray(dream),(16,0))
y,x=np.indices((16,16)); edges=[y,15-x,15-y,x]
for mask in range(1,16):
    # Maximum rather than sum avoids over-bright intersections.
    opacity=np.maximum.reduce([np.maximum(0,1-edge/13)**2 for bit,edge in enumerate(edges) if mask&(1<<bit)])
    pixels=np.zeros((16,16,4),dtype=np.uint8)
    pixels[:,:,:3]=(255,95,165);pixels[:,:,3]=np.rint(95*opacity).astype('uint8')
    i=mask+1;atlas.paste(Image.fromarray(pixels),((i%16)*16,(i//16)*16))
atlas.save(ROOT/'environment/apd_forge_heat_glow.png')
