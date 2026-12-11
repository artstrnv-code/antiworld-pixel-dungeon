#!/usr/bin/env python3
"""Original regional scores: explicit half-beat matrices, MIDI, OGG and iOS MP3.
Requires numpy, mido, libfluidsynth, ffmpeg, a GM soundfont. Reuses Walking City renderer.
"""
import argparse, importlib.util, os, subprocess
from pathlib import Path
import numpy as np
HERE=Path(__file__).resolve().parent;ROOT=HERE.parents[3]
spec=importlib.util.spec_from_file_location('renderer',HERE.parent/'walking_city/render_music.py');R=importlib.util.module_from_spec(spec);spec.loader.exec_module(R)
# Tempo; instruments; four chord/bass pairs; four lead motifs. 16 bars, A A' B A''.
SCORES={
'walking_castle':(108,(61,23,48,43),'D3+F3+A3 Bb2+D3+F3 G2+Bb2+D3 A2+C#3+E3','D2 Bb1 G1 A1',['D4 . F4 A4 . F4 E4 .','Bb3 . D4 F4 . D4 C4 .','G3 . Bb3 D4 . Bb3 A3 .','A3 . C#4 E4 . C#4 A3 .']),
'paradise_city':(78,(8,73,89,46),'F3+A3+C4+E4 C3+E3+G3+D4 D3+F3+A3+C4 Bb2+D3+F3+A3','F2 C2 D2 Bb1',['A5 ~ G5 . E5 . C5 ~','G5 ~ E5 . D5 . G4 ~','F5 ~ A5 . C6 . A5 ~','D5 ~ F5 . A5 . F5 ~']),
'betrayer':(94,(71,46,48,42),'E3+G3+B3 C3+E3+G3 A2+C3+E3 B2+D#3+F#3','E2 C2 A1 B1',['B4 ~ A4 G4 . F#4 E4 .','G4 ~ E4 D4 . C4 E4 .','E4 . A4 G4 F#4 . E4 .','D#4 ~ F#4 A4 . B4 ~ .']),
'enchanted_desert':(66,(77,46,91,43),'D3+A3 Eb3+Bb3 C3+G3 D3+A3','D2 Eb2 C2 D2',['D5 ~ . Eb5 D5 ~ . .','A4 ~ . Bb4 A4 ~ . .','F5 ~ Eb5 D5 . . . .','C5 ~ . A4 G4 ~ . .']),
'ancient_crypt':(56,(14,68,89,42),'C3+G3 Db3+Ab3 Bb2+F3 C3+G3','C2 Db2 Bb1 C2',['C5 ~ ~ . . . G4 ~','Db5 ~ . . . Ab4 ~ .','Eb5 . . D5 . . C5 ~','G4 ~ ~ . . . . .']),
'ancient_djinn':(122,(68,55,48,43),'D3+F3+A3 Eb3+G3+Bb3 G2+Bb2+D3 A2+C#3+E3','D2 Eb2 G1 A1',['D5 Eb5 F5 A5 G5 F5 Eb5 D5','Eb5 G5 Bb5 A5 G5 F5 Eb5 .','G4 Bb4 D5 F5 Eb5 D5 Bb4 .','A4 C#5 E5 G5 F5 E5 C#5 A4'])}
def main():
 p=argparse.ArgumentParser();p.add_argument('--soundfont',default=os.environ.get('APD_SOUNDFONT','/usr/share/sounds/sf2/TimGM6mb.sf2'));a=p.parse_args();report=[]
 for name,(bpm,programs,chords,bass,motifs) in SCORES.items():
  R.BPM=bpm;R.BEATS=4;R.BARS=16;R.CELLS=8
  R.PARTS={k:(i,programs[i],(85,64,65,82)[i],(55,90,69,40)[i],(76,54,51,68)[i]) for i,k in enumerate(('lead','counter','harmony','bass'))};R.PARTS['percussion']=(9,0,52,64,58)
  tracks={k:[] for k in R.PARTS};loud=name in ('walking_castle','ancient_djinn','betrayer');chords=chords.split();bass=bass.split()
  for bar in range(16):
   j=bar%4;c=chords[j];n=c.split('+');lead=motifs[j].split();root=bass[j]
   if 8<=bar<12:lead=lead[:4]+['.']*4 if not loud else [x if x!='~' else '.' for x in lead[::-1]]
   if bar==15:lead=lead[:4]+[n[0][:-1]+str(int(n[0][-1])+1),'~','.','.']
   tracks['lead'].append(lead);tracks['harmony'].append([c]+['~']*7)
   counter=['.']*8
   for k in ([1,3,5,7] if loud else [2,6]):
    pitch=n[(k//2+bar)%len(n)];counter[k]=pitch[:-1]+str(int(pitch[-1])+1)
   tracks['counter'].append(counter);tracks['bass'].append([root,'.',root,'.',root,'~',root,'.'] if loud else [root,'~','~','~',root,'~','~','~'])
   tracks['percussion'].append(['C2','.','F#2','.','D2','.','F#2','.'] if loud else ['.']*8)
  notes=[]
  for k,bars in tracks.items():
   ch,_,_,_,vel=R.PARTS[k];flat=[n for row in bars for n in row];i=0
   while i<len(flat):
    token=flat[i];end=i+1
    if token in ('.','~'):i+=1;continue
    while end<len(flat) and flat[end]=='~':end+=1
    for pitch in token.split('+'):notes.append((ch,i*.5,R.pitch(pitch),(end-i)*.5-.045,vel+(4 if i%8==0 else 0)))
    i=end
  stem='apd_'+name
  with (HERE/(stem+'.matrix.txt')).open('w',encoding='utf8') as f:
   f.write(f'# {name}; BPM {bpm}; 4/4; 16 bars; half-beat cells\n')
   for k,bars in tracks.items():f.write('['+k+']\n'+'\n'.join(' '.join(row) for row in bars)+'\n')
  R.write_midi(notes,HERE/(stem+'.mid'));x=R.render(notes,a.soundfont)
  for dest,codec in [(ROOT/'core/src/main/assets/music'/(stem+'.ogg'),['-c:a','libvorbis','-q:a','4']),(ROOT/'ios/assets/music'/(stem+'.mp3'),['-c:a','libmp3lame','-q:a','3'])]:
   subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(R.RATE),'-ac','2','-i','pipe:0',*codec,str(dest)],input=x.astype('<f4').tobytes(),check=True)
  report.append((stem,len(notes),len(x)/R.RATE,float(np.abs(x).max())));print(report[-1],flush=True)
 (HERE/'render_report.txt').write_text('\n'.join(map(str,report))+'\n',encoding='utf8')
if __name__=='__main__':main()
