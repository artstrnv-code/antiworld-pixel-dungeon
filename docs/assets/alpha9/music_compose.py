"""Original APD themes. MIDI arrangements + offline loop render using FluidSynth.
Requires numpy, mido, libfluidsynth, ffmpeg and a GM soundfont.
No samples or melodies from SPD are used.
"""
from pathlib import Path
import ctypes as C, numpy as np, mido, os, subprocess
OUT=Path(__file__).resolve().parent
SR=44100
SF=os.environ.get('APD_SOUNDFONT','/usr/share/sounds/sf2/TimGM6mb.sf2')
LIB=C.CDLL('libfluidsynth.so.3')
def api(n,ret,*args):
 f=getattr(LIB,n); f.restype=ret; f.argtypes=args; return f
P=C.c_void_p; I=C.c_int; D=C.c_double; S=C.c_char_p; F=C.c_float
new_settings=api('new_fluid_settings',P); setnum=api('fluid_settings_setnum',I,P,S,D); setint=api('fluid_settings_setint',I,P,S,I)
new_synth=api('new_fluid_synth',P,P); load=api('fluid_synth_sfload',I,P,S,I); program=api('fluid_synth_program_change',I,P,I,I); cc=api('fluid_synth_cc',I,P,I,I,I); on=api('fluid_synth_noteon',I,P,I,I,I); off=api('fluid_synth_noteoff',I,P,I,I); write=api('fluid_synth_write_float',I,P,I,P,I,I,P,I,I); delete=api('delete_fluid_synth',None,P); delsettings=api('delete_fluid_settings',None,P)
def render(name,bpm,bars,notes,patches):
 beat=60/bpm; length=round(bars*4*beat*SR)
 mid=mido.MidiFile(ticks_per_beat=480); meta=mido.MidiTrack(); mid.tracks.append(meta); meta.append(mido.MetaMessage('track_name',name)); meta.append(mido.MetaMessage('set_tempo',tempo=mido.bpm2tempo(bpm)))
 for ch in sorted({n[0] for n in notes}):
  tr=mido.MidiTrack(); mid.tracks.append(tr)
  if ch!=9:
   pr,vol,pan=patches[ch]; tr.append(mido.Message('program_change',channel=ch,program=pr)); tr.append(mido.Message('control_change',channel=ch,control=7,value=vol)); tr.append(mido.Message('control_change',channel=ch,control=10,value=pan))
  ev=[]
  for c,t,p,d,v in notes:
   if c==ch: ev.extend([(round(t*480),1,p,v),(round((t+d)*480),0,p,0)])
  last=0
  for tick,typ,p,v in sorted(ev):
   tr.append(mido.Message('note_on' if typ else 'note_off',channel=ch,note=p,velocity=v,time=tick-last)); last=tick
  tr.append(mido.MetaMessage('end_of_track',time=bars*4*480-last))
 mid.save(OUT/(name+'.mid'))
 settings=new_settings(); setnum(settings,b'synth.sample-rate',SR); setnum(settings,b'synth.gain',.65); setint(settings,b'synth.reverb.active',1); setint(settings,b'synth.chorus.active',1); synth=new_synth(settings)
 assert load(synth,SF.encode(),1)>=0
 for ch,(pr,vol,pan) in enumerate(patches):
  program(synth,ch,pr); cc(synth,ch,7,vol); cc(synth,ch,10,pan); cc(synth,ch,91,65 if name=='apd_mirror_room' else 24)
 cc(synth,9,7,64); cc(synth,9,91,15)
 ev=[]
 for loop in range(2):
  for c,t,p,d,v in notes:
   ev.extend([(loop*length+round(t*beat*SR),1,c,p,v),(loop*length+round((t+d)*beat*SR),0,c,p,0)])
 result=np.zeros((length*2,2),dtype=np.float32); last=0
 def segment(end):
  global dummy
  if end<=last:return
  ptr=result.ctypes.data+last*8
  write(synth,end-last,ptr,0,2,ptr,1,2)
 for pos,typ,c,p,v in sorted(ev):
  segment(pos); last=pos
  (on(synth,c,p,v) if typ else off(synth,c,p))
 segment(length*2); delete(synth); delsettings(settings)
 x=result[length:].copy(); del result
 x=mirror_effects(x,name,bpm,bars)
 # very short endpoint conditioning prevents digital clicks without a perceptible fade.
 n=128; x[:n]*=np.linspace(0,1,n)[:,None]; x[-n:]*=np.linspace(1,0,n)[:,None]
 rms=np.sqrt(np.mean(x*x)); target=.080 if name=='apd_mirror_room' else .135
 x*=min(target/max(rms,1e-8),.89/max(np.abs(x).max(),1e-8));
 subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac','2','-i','pipe:0','-c:a','libvorbis','-q:a','5',str(OUT/(name+'.ogg'))],input=x.tobytes(),check=True); print(name,len(x)/SR,'seconds',len(notes),'notes','peak',np.abs(x).max(),'RMS',np.sqrt(np.mean(x*x)),flush=True)

def mirror_effects(x,name,bpm,bars):
    """Sparse, beat-synced signal damage; preserve musical phrases and loop length."""
    beat=60/bpm; y=x.copy(); N=len(x)
    if name=='apd_mirror_room':
        # Reflect only the bright frequencies, like small resonances in glass.
        from scipy.signal import butter, sosfilt
        high=sosfilt(butter(2,1800,fs=SR,btype='highpass',output='sos'),x,axis=0).astype(np.float32)
        for delay,gain in ((.103,.17),(.219,.11),(.337,.06)):
            y+=gain*np.roll(high[:,::-1],round(delay*SR),axis=0)
    else:
        # Momentary buffer stutters at selected phrase endings, with anti-click edges.
        positions=[7,15,23,31] if name=='apd_you_phase1' else [3,7,11,15,19,23,27,31]
        for b in positions:
            pos=round((4*b+3.5)*beat*SR); step=round(beat*SR/8)
            clip=x[pos-step:pos].copy(); env=np.minimum(1,np.minimum(np.arange(step),np.arange(step)[::-1])/90)[:,None]
            for k in range(3):
                a=pos+k*step; z=min(a+step,N); n=z-a
                if n<=0: continue
                st=clip[::-1] if k==1 else clip
                strength=.30 if name=='apd_you_phase1' else .58
                if name=='apd_you_phase2' and k==2: st=np.repeat(st[::5],5,axis=0)[:step]
                y[a:z]=y[a:z]*(1-strength*env[:n])+st[:n]*strength*env[:n]
    return y

# Original 8-bar themes, with distinct verse, development and return sections.
def phrase(*rows):
    return [[tuple(map(float, v.split(':'))) for v in row.split()] for row in rows]
GLASS=phrase(
 '0:81:1.4 2:77:.6 3:76:.7','0:74:1.7 2.5:69:.8',
 '0:76:.75 1.25:79:.75 2.5:82:1','0:81:1.4 2:73:.6 3:76:.6',
 '0:84:1.2 1.75:81:.65 3:77:.7','0:79:1.5 2:76:.65 3:74:.65',
 '0:77:.8 1.5:74:.7 2.75:70:1','0:73:1.4 2:76:.6 3:81:.7')
ROCK=phrase(
 '0:74:.7 1:74:.35 1.5:77:.35 2:81:1.2 3.5:79:.35',
 '0:77:.85 1.5:76:.35 2:74:1.5',
 '0:70:.65 1:74:.65 2:77:.65 3:82:.65',
 '0:81:1.2 1.5:79:.35 2:76:.7 3:73:.7',
 '0:74:.55 .75:77:.55 1.5:81:.45 2:86:1.45',
 '0:84:.65 1:81:.65 2:79:.65 3:77:.65',
 '0:79:.75 1:82:.75 2:86:.75 3:84:.75',
 '0:81:.9 1.25:76:.55 2:73:.55 3:74:.8')
MAJOR=phrase(
 '0:74:.65 1:74:.35 1.5:78:.35 2:81:1.2 3.5:83:.35',
 '0:85:.8 1.25:83:.55 2:81:1.6',
 '0:83:.7 1:79:.7 2:74:.7 3:78:.7',
 '0:76:.7 1:78:.7 2:81:1.5',
 '0:86:.65 1:85:.35 1.5:83:.35 2:81:1.3',
 '0:78:.7 1:81:.7 2:85:.7 3:88:.7',
 '0:86:.8 1.25:83:.6 2:81:.7 3:79:.7',
 '0:76:.6 1:73:.6 2:74:1.65')
# Root, upper harmony. D minor versus bright D major with borrowed colors.
MIN=[(38,[50,57,65,69]),(34,[50,53,58,69]),(43,[55,58,62,65]),(45,[49,55,57,64]),(38,[50,57,65,72]),(41,[53,57,60,64]),(43,[55,58,62,67]),(45,[49,55,57,64])]
MAJ=[(38,[50,54,57,64]),(45,[49,57,61,64]),(43,[55,59,62,66]),(40,[52,55,59,66]),(47,[54,59,62,66]),(42,[54,57,61,69]),(43,[55,59,62,69]),(45,[49,55,57,64])]
GLP=[(8,92,56),(10,76,85),(14,67,33),(98,54,68),(48,43,64),(46,54,42),(11,56,91),(97,38,18)]
RKP=[(29,94,64),(30,87,22),(30,87,106),(34,99,64),(48,51,64),(81,59,78),(28,64,39),(52,50,64)]
MJP=[(81,92,62),(10,74,88),(29,72,25),(34,95,64),(48,48,64),(8,64,37),(80,55,92),(52,45,64)]

def arrange(mode,bars):
    notes=[]
    def add(ch,t,p,d,v):
        d=min(d,bars*4-t-.02)
        if d>0: notes.append((ch,t,int(p),d,int(v)))
    for b in range(bars):
        sec,j=divmod(b,8); t=b*4
        root, chord=(MAJ if mode==2 else MIN)[j]
        melody=(GLASS,ROCK,MAJOR)[mode][j]
        if mode==0:
            # Glass percussion, quiet harmonic bed and widely spaced resonant reflections.
            add(4,t,root,3.8,43); add(3,t,root+12,3.8,47)
            for k,p in enumerate(chord[1:]): add(3,t+.18*k,p,3.65-.18*k,40)
            for k,(off,p,d) in enumerate(melody):
                if sec==2 and k==1: continue
                add(0,t+off,p-(12 if sec==2 else 0),d,75 if k==0 else 65)
                add(1,t+off+.375,p+12,d*.6,43)
                if k==0: add(2,t+off,p-12,d,48)
            if sec in (1,3):
                for k,off in enumerate((.5,1.25,2.25,3.5)):
                    add(5,t+off,chord[k]+24,.6,46+4*(k==0))
            if j in (1,3,6): add(6,t+2.7,chord[2]+24,.65,53)
            if j in (3,7):
                for k in range(3): add(7,t+3.25+k*.17,84+k*2,.1,35)
        else:
            # Power chords are doubled and staggered slightly for a stereo rock rhythm.
            offsets=(0,.5,1.5,2,2.75,3.5) if sec!=1 else (0,1.5,2.5,3.5)
            for k,off in enumerate(offsets):
                d=.22 if k%3==1 else .42
                if mode==1:
                    for p in (root,root+7,root+12):
                        add(1,t+off,p,d,93 if k%3==0 else 72)
                        add(2,t+off+.022,p,d*.96,87 if k%3==0 else 68)
                else:
                    for p in (root,root+7): add(2,t+off,p,d,73)
            for k in range(8):
                p=root+[0,0,12,0,7,0,12,7][k]
                add(3,t+k*.5,p,.4,88 if k in (0,4) else 70)
            for p in chord[1:]: add(4,t,p,3.85,49)
            for k,(off,p,d) in enumerate(melody):
                shift=-12 if sec==2 else (12 if sec==3 and j in (4,5) and p<83 else 0)
                add(0,t+off,p+shift,d,98 if k==0 else 87)
                if sec in (1,3) or mode==2:
                    add(5,t+off+.125,p+shift-12,d*.78,61)
                if mode==2 and k==0: add(1,t+off,p+12,d*.72,69)
            if mode==2:
                for k in range(8): add(6,t+k*.5,chord[(k+1)%4]+12,.2,49+9*(k%4==0))
                if j in (3,7):
                    for k in range(5): add(1,t+3+k*.125,86-(k%2)*7,.10,70)
            elif sec==2:
                for k in range(4): add(6,t+k,chord[k]+12,.65,58)
            for off in (0,1.5,2,2.75,3.5) if sec!=1 else (0,2,3.5): add(9,t+off,36,.13,104 if off==0 else 83)
            for off in (1,3): add(9,t+off,38,.14,105)
            for k in range(8): add(9,t+k*.5,42 if k!=7 else 46,.10,65 if k%2==0 else 48)
            if j in (0,4): add(9,t,49,.4,94)
            if j==7:
                for k,p in enumerate((47,45,43,41)): add(9,t+3+k*.25,p,.10,76+k*6)
    return notes

if __name__=='__main__':
    for mode,(name,bpm,bars,patches) in enumerate([
        ('apd_mirror_room',86,32,GLP),('apd_you_phase1',142,32,RKP),('apd_you_phase2',154,32,MJP)]):
        render(name,bpm,bars,arrange(mode,bars),patches)
        subprocess.run(['ffmpeg','-v','error','-y','-i',str(OUT/(name+'.ogg')),'-c:a','libmp3lame','-b:a','192k',str(OUT/(name+'.mp3'))],check=True)
