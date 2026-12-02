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
# Each theme uses a distinct, original four-bar motif with a varied answer.
# Notes are MIDI pitches. Phrase rows contain (offset in beats, pitch, duration).
def phrase(*rows):
 return [[tuple(map(float,t.split(':'))) for t in r.split()] for r in rows]
FROZEN=phrase('0:74:1.5 2:77:.75 3:76:.8','0:69:1.25 1.75:72:.6 3:70:.65','0:74:1.5 2.5:81:.55 3.25:79:.55','0:77:1.1 1.5:76:.7 2.5:69:1.2', '0:72:1.2 2:76:.7 3:77:.7','0:79:1.5 2:77:.7 3:72:.7','0:70:1.4 2:74:.75 3:77:.65','0:76:1.25 2:73:.8 3:69:.7')
GOLEM=phrase('0:50:.7 1:50:.4 1.5:53:.4 2:51:.8 3:50:.8','0:46:1.2 1.5:48:.4 2:50:1.5','0:55:.7 1:53:.7 2:51:.7 3:50:.7','0:49:1.4 2:45:.7 3:49:.7','0:62:.65 1:65:.65 2:63:.8 3:62:.65','0:58:1.2 1.5:60:.4 2:62:1.6','0:67:.7 1:65:.7 2:63:.7 3:62:.7','0:61:1.2 1.5:57:.7 2.5:61:.7')
RATS=phrase('0:67:.45 .75:70:.3 1.25:69:.3 2:67:.65 3:62:.65','0:65:.65 1:69:.45 2:72:.55 3:69:.6','0:70:.5 .75:74:.35 1.5:72:.35 2:70:.8 3:67:.6','0:69:.65 1:66:.45 2:62:1.15','0:74:.45 .75:75:.35 1.5:74:.35 2:70:.65 3:67:.65','0:72:.6 1:69:.6 2:65:.6 3:69:.6','0:67:.5 .75:70:.35 1.5:72:.35 2:74:.65 3:70:.6','0:69:.55 1:66:.55 2:67:1.4')
MULTI=phrase('0:74:.4 .5:77:.4 1:76:.4 1.5:74:.35 2:69:.65 3:72:.65','0:73:.4 .5:76:.4 1:79:.4 1.5:76:.4 2:73:.65 3:69:.65','0:70:.4 .5:74:.4 1:77:.4 1.5:74:.4 2:72:.65 3:70:.65','0:69:.4 .5:73:.4 1:76:.4 1.5:79:.4 2:77:.65 3:73:.65','0:81:.4 .5:77:.4 1:76:.4 1.5:74:.4 2:77:.65 3:81:.65','0:79:.4 .5:76:.4 1:73:.4 1.5:69:.4 2:76:.65 3:73:.65','0:82:.4 .5:81:.4 1:77:.4 1.5:74:.4 2:76:.65 3:77:.65','0:76:.4 .5:73:.4 1:69:.4 1.5:73:.4 2:74:1.45')
THEMES=[
 ('frozen_sewers',72,24,FROZEN,[(38,[50,57,65]),(34,[53,58,65]),(43,[55,62,70]),(45,[49,57,64]),(36,[48,55,64]),(41,[53,60,69]),(34,[50,58,65]),(45,[49,57,64])],[(10,48,55),(8,35,80),(89,47,64),(42,40,58),(14,30,90)]),
 ('ice_golem',104,24,GOLEM,[(38,[50,57,62]),(34,[46,53,58]),(43,[55,58,62]),(33,[45,49,57]),(38,[50,57,65]),(34,[46,53,62]),(43,[55,58,63]),(33,[45,49,57])],[(60,78,62),(42,69,58),(48,52,70),(47,74,63),(14,36,88)]),
 ('rat_city',92,24,RATS,[(43,[55,62,70]),(41,[53,60,69]),(39,[51,58,67]),(38,[50,57,66]),(43,[55,62,70]),(36,[48,55,63]),(39,[51,58,67]),(38,[50,57,66])],[(71,64,73),(45,68,44),(24,55,84),(42,52,55),(11,27,93)]),
 ('multirat',132,24,MULTI,[(38,[50,57,65]),(45,[49,57,64]),(34,[50,58,65]),(45,[49,57,67]),(38,[50,57,65]),(45,[49,57,64]),(34,[50,58,65]),(45,[49,57,64])],[(68,75,70),(45,76,48),(24,62,83),(42,72,55),(60,49,90)])]

def arrange(name,bpm,bars,melody,harmony,patches):
 notes=[]
 def add(ch,t,p,d,v):
  # prevent crossing the loop boundary; effects tails wrap in rendering.
  d=min(d,bars*4-t-.025)
  if d>0: notes.append((ch,t,int(p),d,int(v)))
 for b in range(bars):
  sec=b//8; j=b%8; root,chord=harmony[j]; t=b*4
  boss=name in ('ice_golem','multirat'); cold=name in ('frozen_sewers','ice_golem')
  if name=='frozen_sewers':
   add(3,t,root,3.9,40); add(2,t,chord[0],3.8,37); add(2,t+.2,chord[1],3.65,28)
   for k,p in enumerate([chord[1]+12,chord[2]+12,chord[0]+12]):
    add(1,t+.5+k*1.15,p,.8,45-k*5)
   if j in (1,5,7): add(4,t+2.75,chord[2]+24,.5,33)
  elif name=='rat_city':
   for k,p in enumerate([root,root+12,root+7,root+12]): add(1,t+k,p,.6,62 if k==0 else 47)
   for k,p in enumerate([chord[0],chord[2],chord[1],chord[2]]): add(2,t+.5+k,p,.38,52 if k%2==0 else 42)
   add(3,t,root,2.8,47)
   for k in [1,3]: add(9,t+k,37,.1,39)
   if j%2==0: add(4,t+3.25,chord[2]+12,.4,43)
  else:
   for k in range(8):
    p=[root,root,root+7,root,root+12,root,root+7,root+1 if j in (3,7) else root][k]
    add(1,t+k*.5,p,.33,72 if k in (0,4) else 52)
    if name=='multirat': add(2,t+k*.5,chord[[0,1,2,1,0,2,1,2][k]],.24,53+(k%2)*10)
   for k in (0,2.5):
    for p in chord: add(3,t+k,p,1.1,46)
   for k in (0,2): add(9,t+k,36,.14,85 if k==0 else 71)
   for k in (1,3): add(9,t+k,41 if cold else 38,.14,74)
   for k in range(8): add(9,t+k*.5,42,.08,38+(k%2)*9)
   if j in (0,4): add(9,t,49,.3,65)
   if j==7:
    for k in range(4): add(9,t+3+k*.25,45+k%2*2,.08,55+k*5)
   if name=='ice_golem' and j%2==0: add(4,t+2,chord[2]+24,.55,44)
   if name=='multirat' and j in (1,3,5,7): add(4,t+2,chord[2],1.3,65)
  # A / B / A' form: middle section shifts lead down or up with a contrasting timbre.
  lead=0
  for k,p,d in melody[j]:
   if name=='frozen_sewers' and sec==1:
    if k==3: continue
    add(0,t+k,p-12,d,48)
    add(1,t+k+.25,p,d*.65,30)
   elif name=='rat_city' and sec==1:
    add(2,t+k,p-12,d,64)
    if k in (0,2): add(0,t+k+.5,p,d*.55,47)
   else:
    octv=12 if (name=='ice_golem' and sec==2 and j<4) else 0
    add(lead,t+k,p+octv,d,66 if not boss else 84)
    if boss and sec==1: add(4,t+k,p-12,d*.9,65)
    if sec==2 and k in (0,2) and name!='frozen_sewers': add(4,t+k,p-12,d*.8,48)
  if name=='frozen_sewers' and sec==2 and j in (0,2,4,6): add(4,t+1.5,chord[2]+12,.65,33)
 return notes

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
  program(synth,ch,pr); cc(synth,ch,7,vol); cc(synth,ch,10,pan); cc(synth,ch,91,45 if name=='frozen_sewers' else 25)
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
 rms=np.sqrt(np.mean(x*x)); target=.085 if name in ('frozen_sewers','rat_city') else .115
 x*=min(target/max(rms,1e-8),.89/max(np.abs(x).max(),1e-8));
 subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac','2','-i','pipe:0','-c:a','libvorbis','-q:a','5',str(OUT/(name+'.ogg'))],input=x.tobytes(),check=True); print(name,len(x)/SR,'seconds',len(notes),'notes','peak',np.abs(x).max(),'RMS',np.sqrt(np.mean(x*x)),flush=True)
if __name__=='__main__':
 for name,bpm,bars,mel,harm,patches in THEMES: render(name,bpm,bars,arrange(name,bpm,bars,mel,harm,patches),patches)
