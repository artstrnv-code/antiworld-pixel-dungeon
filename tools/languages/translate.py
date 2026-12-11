#!/usr/bin/env python3
"""Offline, ambiguity-preserving APD historical language workbench (stdlib only)."""
from pathlib import Path
from collections import defaultdict
import argparse,json,re,sys
AS=Path(__file__).resolve().parents[2]/'core/src/main/assets/apd/language'
SNAPS=tuple(f'L{i}_{y}' for y in (2700,3980) for i in (1,2,3))
DIGITS='sTwᛒᛟςΩ𐍕𐡟F'
TOKENS=re.compile(fr'᛬[{DIGITS}]+᛬|᛭᛫|᛫᛭|᛭᛬|᛬᛭|᛬᛫|᛫᛬(?![{DIGITS}]+᛬)|᛭᛭|᛬᛬|[^\s᛫᛬᛭]+|[᛫᛬᛭]')
PARTICLES={'s':'neutral state / zero','𐡐':'negation','ũw':'and','𐡐w':'opposition / alternative','𐡐ᛃ':'after completion','𐡀U':'condition / cause','T':'duration','TUs':'ability','U':'interjection','ũT':'same / repeat / clarification','Tu':'current / relative link','ũ':'purpose'}
def rows(file):
    with (AS/file).open(encoding='utf8') as f:
        for line in f:yield line.rstrip('\r\n').split('\t')
def norm(s):return s.strip().lower().replace('ё','е')
def number(s):return ''.join(str(DIGITS.index(c)) for c in s[1:-1]) if len(s)>2 and s[0]==s[-1]=='᛬' and all(c in DIGITS for c in s[1:-1]) else None
class Lexicon:
    def __init__(self,snap):
        if snap not in SNAPS:raise ValueError(snap)
        self.snap=snap;self.concepts={};self.names=defaultdict(set);self.words={};self.glyphs=defaultdict(list);self.sounds=defaultdict(list);self.senses=defaultdict(list)
        self.g=json.loads((AS/(snap+'_syntax.json')).read_text(encoding='utf8'))
        for id,en,ru,definition,related in rows('concepts.tsv'):
            self.concepts[id]=dict(id=id,en=en,ru=ru,definition=definition,related=related.split(',') if related else [])
            for n in re.split(r'; |/',en+'; '+ru)+[id]:
                if n.strip():self.names[norm(n)].add(id)
        for q,k in rows('aliases_ru.tsv'):self.names[norm(q)].add(k)
        for a in rows(snap+'.tsv'):
            id,glyph,phon,status,freq,primary,senses,born,etymon,donor,parents,last=a
            w=dict(id=id,glyph=glyph,phon=phon,status=status,frequency=float(freq),primary=primary,senses=senses.split(',') if senses else [],born=int(born),etymon=etymon,donor=donor,parents=parents.split(',') if parents else [],last_change=int(last));self.words[id]=w;self.glyphs[glyph].append(w);self.sounds[phon].append(w)
            for k in w['senses']:self.senses[k].append(w)
    @staticmethod
    def rank(w,k=''):return (0 if w['status']=='active' else 1 if w['status']=='archaic' else 2,w['primary']!=k,-w['frequency'],w['id'])
    def lookup(self,q):
        q=q.strip(); out={}
        if q in self.words:out[q]=self.words[q]
        for w in self.glyphs[q]+self.sounds[q]+[w for k in self.names[norm(q)] for w in self.senses[k]]:out[w['id']]=w
        return sorted(out.values(),key=lambda w:self.rank(w,q))
    def detail(self,w):return dict(**w,meanings=[self.concepts[k] for k in w['senses']])
    def choose(self,q):
        if q in self.words and self.words[q]['status']!='dead':return self.words[q]
        ids={q} if q in self.concepts else self.names[norm(q)]
        if len(ids)>1:raise ValueError('Ambiguous meaning: '+q+'; use one sense ID: '+', '.join(sorted(ids)))
        if len(ids)==1:
            k=next(iter(ids));ws=sorted(self.senses[k],key=lambda w:self.rank(w,k))
            if ws:return ws[0]
        ws=[w for w in self.lookup(q) if w['status']!='dead']
        if len(ws)==1:return ws[0]
        raise ValueError(('Unknown word: ' if not ws else 'Ambiguous word; choose ID: ')+q)
    def readings(self,token,section=''):
        out={}
        def add(base,label):
            for w in self.glyphs[base]:
                if w['status']!='dead':out[(w['id'],label)]=dict(word=self.detail(w),morphology=label)
        add(token,'base')
        if token.startswith('𐡐') and len(token)>1:add(token[1:],'negative')
        types=[]
        if section not in ('main','actions'):types.append(('numbers','cases'))
        if section in ('main','actions','modifiers',''):types.append(('tenses','moods'))
        for a,b in types:
            for k,v in self.g[a].items():
                for k2,v2 in self.g[b].items():
                    suffix=v+v2
                    if suffix and token.endswith(suffix) and len(token)>len(suffix):
                        base=token[:-len(suffix)]; add(base,k+' + '+k2)
                        if base.startswith('𐡐') and len(base)>1:add(base[1:],'negative + '+k+' + '+k2)
        if not out:
            for w in self.sounds[token]:
                if w['status']!='dead':out[(w['id'],'phonetic')]=dict(word=self.detail(w),morphology='phonetic')
        return list(out.values())
    def analyse(self,text):
        section=''; result=[]; order=self.g['sections'];markers=self.g['markers']; refs=self.g['references']; expected=0;errors=[]
        for t in TOKENS.findall(text):
            if t=='᛫':continue
            if section and t==markers[section][1]:section='';expected=(expected+1)%len(order);continue
            starts=[k for k in order if markers[k][0]==t]
            if starts:
                if section or starts[0]!=order[expected]:errors.append('unexpected start '+starts[0])
                section=starts[0];expected=order.index(section);continue
            n=number(t)
            if n is not None:result.append(dict(token=t,section=section,index=n,role='discourse' if section=='nouns' else 'local argument / discourse' if section in ('actions','modifiers') else 'number / reference'));continue
            parts=[k+' / '+n+' / '+c for k,v in refs.items() for n,nv in self.g['numbers'].items() for c,cv in self.g['cases'].items() if t==v+nv+cv]
            collective=[c for c,cv in self.g['cases'].items() if t==self.g['numbers']['universal']+cv]
            r=self.readings(t,section);result.append(dict(token=t,section=section,particle=PARTICLES.get(t),references=parts,collective=collective,readings=r,unknown=not(r or parts or collective or t in PARTICLES)))
        if section:errors.append('unclosed '+section)
        return dict(snapshot=self.snap,tokens=result,section_errors=errors)
    def build(self,subject,object,verb,tense='present',mood='indicative',number='singular',subject_states=(),object_states=()):
        nouns=[self.choose(subject)['glyph']+self.g['numbers'][number]+self.g['cases']['nominative']]
        if object:nouns.append(self.choose(object)['glyph']+self.g['cases']['object'])
        states=[]
        for i,n in enumerate(nouns):
            a=list(subject_states if i==0 else object_states)
            if len(a)>self.g['feelings_per_noun']:raise ValueError('too many states')
            states.extend([n]+[self.choose(q)['glyph'] for q in a]+['s']*(self.g['feelings_per_noun']-len(a)))
        main=[self.choose(verb)['glyph']+self.g['tenses'][tense]+self.g['moods'][mood]]
        contents={'nouns':nouns,'feelings':states,'modifiers':states,'main':main,'actions':[]}
        return ' '.join(self.g['markers'][k][0]+' '+'᛫'.join(contents[k])+' '+self.g['markers'][k][1] for k in self.g['sections'])
    def convert(self,q,target):
        # Preserve source ambiguity and return same-concept target candidates; not sound guessing.
        return [dict(source=self.detail(w),target={k:[target.detail(t) for t in sorted(target.senses[k],key=lambda w:target.rank(w,k))] for k in w['senses']}) for w in self.lookup(q)]
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--snapshot',choices=SNAPS,default='L2_3980');s=p.add_subparsers(dest='cmd',required=True)
    x=s.add_parser('lookup');x.add_argument('query');x.add_argument('--limit',type=int,default=20)
    x=s.add_parser('analyse');x.add_argument('text',nargs='?');x.add_argument('--file',type=Path)
    x=s.add_parser('build');x.add_argument('subject');x.add_argument('object');x.add_argument('verb');x.add_argument('--tense',default='present');x.add_argument('--mood',default='indicative');x.add_argument('--number',default='singular');x.add_argument('--subject-state',action='append',default=[]);x.add_argument('--object-state',action='append',default=[])
    x=s.add_parser('convert');x.add_argument('query');x.add_argument('target',choices=SNAPS)
    x=s.add_parser('book');x.add_argument('name',choices=('primer','dictionary','grammar','phonetics','cherry_orchard','sail'))
    a=p.parse_args();sys.stdout.reconfigure(encoding='utf-8')
    if a.cmd=='book':print((AS/(a.name+'.txt')).read_text(encoding='utf8'));return
    d=Lexicon(a.snapshot)
    if a.cmd=='lookup':
        ws=d.lookup(a.query);result=dict(total=len(ws),results=[d.detail(w) for w in ws[:max(0,a.limit)]])
    elif a.cmd=='analyse':result=d.analyse(a.file.read_text(encoding='utf8') if a.file else a.text if a.text is not None else sys.stdin.read())
    elif a.cmd=='build':result=dict(snapshot=d.snap,glyph=d.build(a.subject,a.object,a.verb,a.tense,a.mood,a.number,a.subject_state,a.object_state))
    else:result=d.convert(a.query,Lexicon(a.target))
    print(json.dumps(result,ensure_ascii=False,indent=2))
if __name__=='__main__':
    try:main()
    except (ValueError,KeyError) as e:sys.exit(str(e))
