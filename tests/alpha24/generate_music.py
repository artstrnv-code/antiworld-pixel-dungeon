"""Original, sample-free looping ambient scores. Requires numpy, scipy, ffmpeg."""
from pathlib import Path
import numpy as np
from scipy.signal import butter, sosfilt
import subprocess

RATE=44100
SECONDS=84
N=RATE*SECONDS
T=np.arange(N,dtype=np.float64)/RATE
TAU=2*np.pi
OUT=Path(__file__).resolve().parents[2]/'core/src/main/assets/music'

def osc(freq,phase=0):
    # Integer cycles over the whole loop avoid phase discontinuities.
    return np.sin(TAU*round(freq*SECONDS)*T/SECONDS+phase)

def noise(rng,lo,hi):
    raw=rng.standard_normal(N)
    sos=butter(2,[lo,hi],fs=RATE,btype='bandpass',output='sos')
    pad=RATE*4
    result=sosfilt(sos,np.r_[raw[-pad:],raw])[pad:]
    return result/max(1e-8,result.std())

def note(track,start,freq,amp,duration,decay,pan,partials):
    n=int(duration*RATE); t=np.arange(n)/RATE
    env=(1-np.exp(-t*30))*np.exp(-t/decay)*np.minimum(1,(duration-t)*3)
    signal=np.zeros(n)
    for ratio,vol in partials:
        signal+=vol*np.sin(TAU*freq*ratio*t)*np.exp(-t*(ratio-1)*.12)
    signal*=amp*env
    # Wrap events and their soft echoes into the next iteration of the loop.
    for delay,gain,p in [(0,1,pan),(.31,.24,1-pan),(.73,.15,pan),(1.41,.09,1-pan)]:
        idx=(int((start+delay)*RATE)+np.arange(n))%N
        track[idx,0]+=signal*gain*np.sqrt(1-p)
        track[idx,1]+=signal*gain*np.sqrt(p)

def compose(city):
    rng=np.random.default_rng(2401 if city else 2402)
    track=np.zeros((N,2),dtype=np.float64)
    # Slow chord swells and spacious, independently moving channels.
    root=55 if city else 49
    for i,ratio in enumerate([1,1.5,2,2.4 if city else 2.12,3]):
        wave=osc(root*ratio,i*.7)+.16*osc(root*ratio*2,i*1.2)
        env=.55+.36*osc((i%3+1)/SECONDS,i*1.8)
        amp=.040/(1+i*.35)
        track[:,0]+=amp*wave*env*(.8+.2*osc(1/SECONDS,i))
        track[:,1]+=amp*wave*env*(.8+.2*osc(1/SECONDS,i+2))
    for channel in range(2):
        track[:,channel]+=(.013 if city else .017)*noise(rng,45,290)*(.8+.2*osc(3/SECONDS,channel))
        track[:,channel]+=(.006 if city else .011)*noise(rng,420,2300)*(.7+.3*osc(5/SECONDS,channel+1))
    if city:
        # A submerged bell melody with irregular water drops, in a minor mode.
        for st,semi in [(3,0),(12,3),(20,7),(30,5),(39,3),(48,0),(58,-2),(69,7),(78,3)]:
            note(track,st,220*2**(semi/12),.083,8,2.3,.3+.4*rng.random(),[(1,1),(2.02,.3),(2.76,.18),(4.05,.12)])
        for st in rng.uniform(0,SECONDS,43):
            note(track,st,rng.uniform(510,1400),.022,.9,.19,rng.random(),[(1,1),(1.49,.16)])
    else:
        # A creeping, irregular pulse, wooden plucks and rustling foliage.
        for st,semi in [(2,0),(5,6),(11,7),(16,3),(24,0),(28,-2),(35,6),(42,3),(49,7),(56,0),(63,6),(72,-2),(78,3)]:
            note(track,st,147*2**(semi/12),.080,4,1.2,.2+.6*rng.random(),[(1,1),(2,.35),(3.01,.15),(5,.07)])
        for st in rng.uniform(0,SECONDS,28):
            note(track,st,rng.uniform(56,95),.060,1.8,.45,rng.random(),[(1,1),(2.02,.21),(3,.08)])
        for st in rng.uniform(0,SECONDS,19):
            note(track,st,rng.uniform(760,1250),.013,1.3,.35,rng.random(),[(1,1),(2.13,.12)])
    track*=.68/np.max(np.abs(track))
    name='apd_city_of_tears' if city else 'apd_gardeners_tower'
    # The last/first sample difference should be comparable to adjacent samples.
    assert np.max(np.abs(track[0]-track[-1])) < .02
    subprocess.run(["ffmpeg","-v","error","-y","-f","f32le","-ar",str(RATE),"-ac","2","-i","pipe:0","-c:a","libvorbis","-q:a","5",str(OUT/(name+".ogg"))],input=track.astype("<f4").tobytes(),check=True)
    print(name,track.shape,'peak',float(np.max(np.abs(track))), 'seam',float(np.max(np.abs(track[0]-track[-1]))))

if __name__=='__main__':
    compose(True)
    compose(False)
