"""Render the original editable APD Walking City score to MIDI/OGG/MP3.
Dependencies: numpy, mido, FluidSynth 3, GM soundfont, ffmpeg. No game runtime dependency.
"""
from pathlib import Path
import ctypes as C
import os, re, subprocess, argparse
import numpy as np
import mido

HERE = Path(__file__).resolve().parent
RATE, BPM, BARS, BEATS, CELLS = 44100, 84, 32, 3, 6
TICKS = 480
# Channel, General MIDI program, volume, pan, base velocity.
PARTS = {'lead': (0, 23, 88, 52, 79),  # bandoneon / tango accordion
         'counter': (1, 8, 67, 88, 57), # celesta
         'harmony': (2, 49, 61, 71, 52), # slow strings
         'bass': (3, 45, 90, 43, 75), # pizzicato strings
         'gears': (9, 0, 49, 64, 48)} # side stick, closed hi-hat

def pitch(token):
    match = re.fullmatch(r'([A-G])([#b]?)(-?\d+)', token)
    if not match:
        raise ValueError(f'Invalid note: {token}')
    name, sharp, octave = match.groups()
    result = (int(octave)+1)*12 + dict(C=0,D=2,E=4,F=5,G=7,A=9,B=11)[name] + (1 if sharp=='#' else -1 if sharp=='b' else 0)
    if not 0 <= result <= 127:
        raise ValueError(token)
    return result

def load_score():
    """Read exactly 32 bars per part; translate notes/holds into MIDI events."""
    sections = {}
    for line in (HERE/'score.matrix.txt').read_text(encoding='utf-8').splitlines():
        line = line.strip()
        if not line or line.startswith('#'): continue
        if line.startswith('['):
            part = line[1:-1]
            if part in sections: raise ValueError('Duplicate part: '+part)
            sections[part] = []
        else:
            cells = line.split()
            if len(cells) != CELLS: raise ValueError(line)
            sections[part].append(cells)
    if set(sections) != set(PARTS): raise ValueError('Unexpected parts')
    notes = []
    for name, rows in sections.items():
        if len(rows) != BARS: raise ValueError(name+' has wrong bar count')
        ch, _, _, _, base = PARTS[name]
        cells = [cell for row in rows for cell in row]
        for i, token in enumerate(cells):
            if token == '~':
                if i == 0 or cells[i-1] == '.': raise ValueError('Hold after rest')
                continue
            if token == '.': continue
            end = i+1
            while end < len(cells) and cells[end] == '~': end += 1
            # Slightly softer weak beats and the empty-city middle section.
            vel = base + (5 if i%6 == 0 else -3 if i%2 else 0) - (7 if 16 <= i//6 < 24 else 0)
            # Tiny gap between attacks; long strings are allowed to breathe.
            duration = (end-i)*.5 - (.025 if name=='harmony' else .055)
            for n in token.split('+'):
                notes.append((ch, i*.5, pitch(n), duration, vel))
    return notes

def write_midi(notes, dest):
    mid = mido.MidiFile(ticks_per_beat=TICKS)
    meta = mid.add_track('Walking City')
    meta.append(mido.MetaMessage('set_tempo', tempo=mido.bpm2tempo(BPM)))
    meta.append(mido.MetaMessage('time_signature', numerator=3, denominator=4))
    meta.append(mido.MetaMessage('key_signature', key='Dm'))
    meta.append(mido.MetaMessage('end_of_track', time=BARS*BEATS*TICKS))
    for name, (ch, pr, vol, pan, _) in PARTS.items():
        track = mid.add_track(name)
        if ch != 9: track.append(mido.Message('program_change', channel=ch, program=pr))
        for control, value in [(7,vol),(10,pan)]:
            track.append(mido.Message('control_change', channel=ch, control=control, value=value))
        ev=[]
        for c, start, p, duration, vel in notes:
            if c==ch:
                ev.extend([(round(start*TICKS),1,p,vel),(round((start+duration)*TICKS),0,p,0)])
        last=0
        for tick, on, p, vel in sorted(ev):
            track.append(mido.Message('note_on' if on else 'note_off', channel=ch, note=p, velocity=vel, time=tick-last))
            last=tick
        track.append(mido.MetaMessage('end_of_track', time=BARS*BEATS*TICKS-last))
    mid.save(dest)

def render(notes, sf):
    lib=C.CDLL(os.environ.get('APD_FLUIDSYNTH','libfluidsynth.so.3'))
    P,I,D,S=C.c_void_p,C.c_int,C.c_double,C.c_char_p
    def bind(name, result, *args):
        f=getattr(lib,name); f.restype=result; f.argtypes=args; return f
    new=bind('new_fluid_settings',P)
    num=bind('fluid_settings_setnum',I,P,S,D)
    integer=bind('fluid_settings_setint',I,P,S,I)
    create=bind('new_fluid_synth',P,P)
    load=bind('fluid_synth_sfload',I,P,S,I)
    program=bind('fluid_synth_program_change',I,P,I,I)
    cc=bind('fluid_synth_cc',I,P,I,I,I)
    on=bind('fluid_synth_noteon',I,P,I,I,I)
    off=bind('fluid_synth_noteoff',I,P,I,I)
    write=bind('fluid_synth_write_float',I,P,I,P,I,I,P,I,I)
    delete=bind('delete_fluid_synth',None,P)
    delsettings=bind('delete_fluid_settings',None,P)
    settings=new(); num(settings,b'synth.sample-rate',RATE); num(settings,b'synth.gain',.65)
    integer(settings,b'synth.reverb.active',1); integer(settings,b'synth.chorus.active',1)
    synth=create(settings)
    try:
        if load(synth,os.fsencode(sf),1)<0: raise RuntimeError('Cannot load soundfont')
        for name,(ch,pr,vol,pan,_) in PARTS.items():
            if ch!=9: program(synth,ch,pr)
            for ctl,val in [(7,vol),(10,pan),(91,38 if ch!=9 else 15)]: cc(synth,ch,ctl,val)
        length=round(BARS*BEATS*60/BPM*RATE)
        # Render two consecutive repetitions so the retained loop includes the previous tail.
        out=np.zeros((length*2,2),np.float32); events=[]
        for loop in range(2):
            for ch,t,p,d,v in notes:
                events += [(loop*length+round(t*60/BPM*RATE),1,ch,p,v), (loop*length+round((t+d)*60/BPM*RATE),0,ch,p,0)]
        last=0
        def segment(end):
            if end>last:
                ptr=out.ctypes.data+last*8
                if write(synth,end-last,ptr,0,2,ptr,1,2)!=0: raise RuntimeError('FluidSynth rendering failed')
        for pos,typ,ch,p,v in sorted(events):
            segment(pos); last=pos
            if typ: on(synth,ch,p,v)
            else: off(synth,ch,p)
        segment(length*2)
    finally:
        delete(synth); delsettings(settings)
    x=out[length:].copy()
    # Level-match without clipping; 4 ms seam conditioning, not a musical fade.
    x*=min(.095/max(float(np.sqrt(np.mean(x*x))),1e-9),.85/max(float(np.max(np.abs(x))),1e-9))
    n=176; x[:n]*=np.linspace(0,1,n)[:,None]; x[-n:]*=np.linspace(1,0,n)[:,None]
    assert np.isfinite(x).all()
    return x

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--soundfont',default=os.environ.get('APD_SOUNDFONT','/usr/share/sounds/sf2/TimGM6mb.sf2'))
    parser.add_argument('--output',type=Path,default=HERE)
    args=parser.parse_args(); args.output.mkdir(parents=True,exist_ok=True)
    notes=load_score(); write_midi(notes,args.output/'apd_walking_city.mid')
    x=render(notes,args.soundfont)
    for ext, codec in [('ogg',['-c:a','libvorbis','-q:a','5']),('mp3',['-c:a','libmp3lame','-q:a','2'])]:
        subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(RATE),'-ac','2','-i','pipe:0',*codec,str(args.output/f'apd_walking_city.{ext}')],input=x.astype('<f4').tobytes(),check=True)
    print(f'{len(notes)} notes; {len(x)/RATE:.6f} seconds; peak={np.abs(x).max():.6f}; RMS={np.sqrt(np.mean(x*x)):.6f}')
if __name__=='__main__': main()
