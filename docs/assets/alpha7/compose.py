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
  program(synth,ch,pr); cc(synth,ch,7,vol); cc(synth,ch,10,pan); cc(synth,ch,91,45 if name=='gehenna_prison' else 25)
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
 # very short endpoint conditioning prevents digital clicks without a perceptible fade.
 n=128; x[:n]*=np.linspace(0,1,n)[:,None]; x[-n:]*=np.linspace(1,0,n)[:,None]
 rms=np.sqrt(np.mean(x*x)); target=.085 if name=='gehenna_prison' else .115
 x*=min(target/max(rms,1e-8),.89/max(np.abs(x).max(),1e-8));
 subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac','2','-i','pipe:0','-c:a','libvorbis','-q:a','5',str(OUT/(name+'.ogg'))],input=x.tobytes(),check=True); print(name,len(x)/SR,'seconds',len(notes),'notes','peak',np.abs(x).max(),'RMS',np.sqrt(np.mean(x*x)),flush=True)

# Original phrases in beats: offset, MIDI pitch, duration. E Phrygian / E minor.
def phrase(*rows):
    return [[tuple(map(float,n.split(':'))) for n in row.split()] for row in rows]

PRISON_A = phrase(
    '0:64:1.25 2:65:.65 3:67:.75',
    '0:62:1.5 2.5:60:.95',
    '0:64:1.1 1.5:71:.8 3:69:.65',
    '0:67:1.5 2:65:.7 3:64:.8',
    '0:60:1.5 2:64:.8 3:65:.6',
    '0:67:1.25 2:69:.65 3:67:.7',
    '0:65:1.1 1.5:62:1.1 3:60:.7',
    '0:59:1.25 2:63:.65 3:64:.8')
PRISON_B = phrase(
    '0:72:1.8 2.5:71:.7',
    '0:69:1.1 1.5:67:1.4',
    '0:65:1.7 2.5:67:.7',
    '0:64:2.2',
    '0:69:.8 1.5:72:1.2 3:74:.65',
    '0:71:1.3 2:67:1.4',
    '0:65:.7 1:64:.7 2:60:1.2',
    '0:63:1.25 2:59:1.2')

# Japanese-inspired minor-pentatonic / in-scale gestures, not a traditional tune.
BOSS_A = phrase(
    '0:76:.42 .5:77:.42 1:76:.42 1.5:71:.4 2:72:.7 3:76:.75',
    '0:77:.72 1:81:.42 1.5:77:.42 2:76:.6 3:72:.7',
    '0:71:.4 .5:72:.4 1:76:.85 2:77:.4 2.5:76:.4 3:71:.65',
    '0:72:.7 1:69:.7 2:65:.4 2.5:69:.4 3:71:.8',
    '0:81:.7 1:84:.4 1.5:81:.4 2:77:.7 3:76:.7',
    '0:77:.4 .5:76:.4 1:72:.7 2:76:.4 2.5:77:.4 3:81:.7',
    '0:84:.45 .75:81:.4 1.5:77:.4 2:76:.7 3:72:.65',
    '0:71:.7 1:72:.4 1.5:71:.4 2:65:.7 3:64:.8')
BOSS_B = phrase(
    '0:69:.8 1.5:72:.4 2:77:1.4',
    '0:76:.7 1:72:.7 2:71:1.4',
    '0:77:.4 .5:81:.4 1:84:.7 2:81:.4 2.5:77:.4 3:76:.7',
    '0:72:1.3 2:71:.4 2.5:69:.4 3:71:.6',
    '0:72:.4 .5:76:.4 1:77:.7 2:81:.7 3:84:.7',
    '0:81:.7 1:77:.7 2:76:.4 2.5:72:.4 3:71:.7',
    '0:77:.7 1:76:.4 1.5:72:.4 2:71:.7 3:69:.7',
    '0:65:.7 1:69:.7 2:71:1.5')

# GM instrument, volume, stereo pan.
PRISON_PATCHES = [(14,65,72),(42,65,45),(46,55,80),(48,51,58),(112,46,92),(70,50,32)]
BOSS_PATCHES = [(77,85,66),(107,83,44),(116,82,60),(42,72,73),(111,65,88),(117,55,24)]
PRISON_HARM = [(40,[52,59,64]),(41,[53,60,65]),(36,[48,55,64]),(40,[52,59,67]),(36,[48,55,64]),(38,[50,57,65]),(41,[53,60,69]),(35,[47,54,63])]
BOSS_HARM = [(40,[52,59,64]),(41,[53,60,65]),(40,[52,59,64]),(36,[48,55,60]),(45,[57,64,69]),(41,[53,60,65]),(36,[48,55,60]),(40,[52,59,65])]

def arrange(boss=False):
    notes=[]; bars=32
    def add(ch,t,p,d,v):
        d=min(d,bars*4-t-.035)
        if d>0: notes.append((ch,t,int(p),d,int(v)))
    for b in range(bars):
        sec,j=divmod(b,8); t=b*4
        root, chord=(BOSS_HARM if boss else PRISON_HARM)[j]
        mel=(BOSS_B if sec==2 else BOSS_A) if boss else (PRISON_B if sec==2 else PRISON_A)
        if not boss:
            # Slow sustained pedal, a sparse bell melody, irregular chain-like metallic strokes.
            add(1,t,root,3.8,49 if sec==2 else 43)
            for i,p in enumerate(chord[:2]): add(3,t+i*.3,p,3.6-i*.3,35 if sec!=2 else 46)
            if sec!=0 or j%2==0:
                for k,p in enumerate([chord[1],chord[0]+12,chord[2]+12]):
                    add(2,t+.5+k*1.25,p,.65,43-k*3)
            for k in ([.75,2.75] if j in (1,5) else [3.25] if j in (3,7) else []):
                add(4,t+k,59+(j%3)*5,.17,40)
                add(9,t+k,54,.13,30)
            if j in (0,4): add(9,t,41,.25,42 if sec!=2 else 56)
            for k,p,d in mel[j]:
                lead=5 if sec==2 else 0
                add(lead,t+k,p-12 if sec==2 else p,d,58 if sec!=0 else 54)
                if sec==3 and k==0: add(2,t+k+.5,p+12,.7,33)
            if sec in (1,3) and j in (2,6): add(5,t+2,chord[1],1.6,40)
        else:
            # Taiko accents, koto ostinato, short flute calls and a contrasting half-time bridge.
            for k in range(8):
                p=[chord[0],chord[1],chord[2],chord[1],chord[0],chord[2],chord[1],chord[0]][k]
                if sec!=2 or k%2==0: add(1,t+k*.5,p+(12 if sec==3 and k%2 else 0),.29,72 if k in (0,3,6) else 54)
            for k in ([0,1.5,2,3.25] if sec!=2 else [0,2.5]):
                add(2,t+k,42 if k==0 else 48,.23,97 if k==0 else 77)
                add(9,t+k,41 if k==0 else 45,.15,78 if k==0 else 62)
            if sec in (1,3):
                for k in [.5,1,2.5,3]: add(5,t+k,53,.14,53)
                add(9,t+3.5,42,.1,49)
            add(3,t,root,1.4 if sec!=2 else 3.8,65)
            if sec!=2: add(3,t+2,root+12,.9,55)
            for k,p,d in mel[j]:
                add(0,t+k,p if sec!=2 else p-12,d,86 if sec!=2 else 73)
                if sec==3 and k in (0,2): add(4,t+k,p-12,d*.85,67)
            if j==7:
                for k in range(4): add(2,t+3+k*.25,45+k%2*5,.12,73+k*4)
    return notes

if __name__=='__main__':
    for name,bpm,boss,patch in [('gehenna_prison',80,False,PRISON_PATCHES),('harikoto',144,True,BOSS_PATCHES)]:
        render(name,bpm,32,arrange(boss),patch)
        subprocess.run(['ffmpeg','-v','error','-y','-i',str(OUT/(name+'.ogg')),'-c:a','libmp3lame','-q:a','2',str(OUT/(name+'.mp3'))],check=True)
