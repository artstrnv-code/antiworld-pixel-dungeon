#!/usr/bin/env python3
"""Build read-only player assets from the canonical dumps; never rerun evolution.
Use: python tools/languages/build_library.py PATH_TO/output_large
"""
import argparse, collections, json, sqlite3, csv, pathlib, hashlib
ROOT=pathlib.Path(__file__).resolve().parents[2]
AS=ROOT/'core/src/main/assets/apd/language'; DOC=ROOT/'docs/languages'
SIGNS='swT𐍐F𐍕𐡀𐡟𐤈𐤇ᛃᛒᛟςϘΩUuũ𐍥𐡐𐡔'; DIGITS='sTwᛒᛟςΩ𐍕𐡟F'
def tsv(path,rows):
    with path.open('w',encoding='utf8',newline='') as f:
        for row in rows: f.write('\t'.join(str(x).replace('\t',' ').replace('\n',' ').replace('\r',' ') for x in row)+'\n')
def num(n):return '᛬'+''.join(DIGITS[int(c)] for c in str(n))+'᛬'
class Builder:
    def __init__(self,words,grammar,concepts):
        self.g=grammar; self.c=concepts; self.index=collections.defaultdict(list); self.audit={}
        for w in words:
            if w['status']!='dead':
                for k in w['senses']:self.index[k].append(w)
        for v in self.index.values():v.sort(key=lambda w:(w['status']=='active',w['primary'] in w['senses'],w['frequency']),reverse=True)
    def w(self,k):
        if k.startswith('#'):return num(int(k[1:]))
        if k.startswith('@'):return k[1:]
        if k not in self.index:raise ValueError('Missing live concept: '+k)
        w=max(self.index[k],key=lambda w:(w['status']=='active',w['primary']==k,w['frequency'],-len(w['glyph']),w['id']))
        self.audit[k]=w['id'];return w['glyph']
    def noun(self,x):
        if isinstance(x,str):x=(x,'nominative')
        k,case,*rest=x; n=rest[0] if rest else 'singular'
        return self.w(k)+self.g['numbers'][n]+self.g['cases'][case]
    def sentence(self,n,v,*,adj=None,tense='present',mood='indicative',pre=(),pred=None,actions=()):
        ns=[self.noun(x) for x in n]; adj=adj or {}; mods=[]
        for indexes,verb in actions:mods.extend([num(i) for i in indexes]+[self.w(verb)])
        for i,a in enumerate(ns):
            attrs=list(adj.get(i,()));assert len(attrs)<=2
            mods.extend([a]+[self.w(x) for x in attrs]+['s']*(2-len(attrs)))
        end=[self.w(x) for x in pre]+([self.w(pred)] if pred else [])+[self.w(v)+self.g['tenses'][tense]+self.g['moods'][mood]]
        return ' '.join([self.g['markers'][k][0]+' '+'᛫'.join(seq)+' '+self.g['markers'][k][1] for k,seq in [('nouns',ns),('modifiers',mods),('main',end)]])
    def title(self,*ks):return '᛫'.join(self.w(k) for k in ks)
    def definition(self,k,ns,v='wn:oewn-02609706-v',**kwargs):return self.sentence([k]+ns,v,**kwargs)

def main():
    p=argparse.ArgumentParser();p.add_argument('dump',type=pathlib.Path);a=p.parse_args();src=a.dump
    AS.mkdir(parents=True,exist_ok=True);DOC.mkdir(parents=True,exist_ok=True)
    con=sqlite3.connect(src/'history.sqlite');C={k:json.loads(v) for k,v in con.execute('select id,data from concepts')};con.close()
    tsv(AS/'concepts.tsv',((k,x['en'],x.get('ru',''),x.get('definition',''),','.join(x.get('related',[]))) for k,x in sorted(C.items())))
    aliases={'читать':'read','видеть':'see','смотреть':'look','пить':'drink','идти':'walk','ходить':'walk','бежать':'run','стоять':'stand','говорить':'speech','знать':'know','думать':'wn:oewn-05778923-n','защищать':'protect','создать':'create','создавать':'create','разрушать':'destroy','уничтожать':'destroy','лететь':'flight','спать':'sleep','проснуться':'wake','жить':'wn:oewn-02620216-v','быть':'wn:oewn-02609706-v','существовать':'wn:oewn-02609706-v','встать':'wn:oewn-00018151-v','входить':'enter','войти':'enter','уйти':'leave','уходить':'leave','сидеть':'sit','ждать':'wait','остаться':'remain','дать':'give','брать':'take','взять':'take','иметь':'own','владеть':'own','любить':'love','желать':'desire','бояться':'fear','учиться':'learn','слышать':'hear','нести':'carry','сказать':'speech','помнить':'remember','забывать':'forget','забыть':'forget','выбирать':'choice','решать':'decide','вишня':'wn:oewn-12662174-n','сад':'wn:oewn-03468764-n','парус':'wn:oewn-04135005-n','цветение':'wn:oewn-00295007-v','свеча':'wn:oewn-02951508-n','поезд':'wn:oewn-04475240-n','мужчина':'wn:oewn-10306910-n','женщина':'wn:oewn-10807146-n','бог':'wn:oewn-09528550-n','пища':'wn:oewn-00021445-n','счастье':'wn:oewn-14010908-n','искать':'wn:oewn-01318273-v','буква':'letter','ударение':'wn:oewn-07099567-n','произношение':'wn:oewn-07143400-n','звук':'wn:oewn-05726201-n','голос':'wn:oewn-07125323-n','значение':'wn:oewn-05928460-n','число':'wn:oewn-06820056-n'}
    tsv(AS/'aliases_ru.tsv',((q,k) for q,k in sorted(aliases.items()) if k in C))
    stats={}; B=None
    for year in (2700,3980):
        for lang in ('L1','L2','L3'):
            name=f'{lang}_{year}'; stem=src/f'dump_{year}'/lang
            words=json.loads(pathlib.Path(str(stem)+'_lexicon.json').read_text(encoding='utf8')); gp=pathlib.Path(str(stem)+'_grammar.json'); state=json.loads(gp.read_text(encoding='utf8')); g=state['grammar']
            tsv(AS/(name+'.tsv'),((w['id'],w['glyph'],w['phon'],w['status'],w['frequency'],w['primary'],','.join(w['senses']),w['born'],w['etymon'],w.get('borrowed_from') or '',','.join(w['parents']),w['last_change']) for w in words))
            tsv(AS/(name+'_forms.tsv'),((category,key,value) for category in ('cases','numbers','tenses','moods','references') for key,value in g[category].items()))
            (AS/(name+'_syntax.json')).write_text(json.dumps(g,ensure_ascii=False,indent=2),encoding='utf8')
            stats[name]=dict(count=len(words),active=sum(w['status']=='active' for w in words),sha256=hashlib.sha256(pathlib.Path(str(stem)+'_lexicon.json').read_bytes()).hexdigest())
            if name=='L2_3980':B=Builder(words,g,C); late=words
    assert B
    # All prose is encoded in L2; Latin IDs, English and Russian remain outside the books.
    books={}
    def book(key,heading,lines):books[key]=B.title(*heading)+'\n\n'+'\n\n'.join(lines)
    eq='wn:oewn-02670846-v'; be='wn:oewn-02609706-v'; obj='wn:oewn-00002684-n'; sound='wn:oewn-05726201-n'; meaning='wn:oewn-05928460-n'; part='wn:oewn-03898588-n'; write='writing'; hear='hear'; letter='letter'; word='word'; speech='speech'; large='wn:oewn-01385012-a'; identical='wn:oewn-01413922-a'; open_='wn:oewn-01656822-a'; stress='wn:oewn-07099567-n'; vowel='wn:oewn-07127258-n'; pron='wn:oewn-07143400-n'; voice='wn:oewn-07125323-n'; order='wn:oewn-01011813-n'; rule='wn:oewn-05854581-n'; numk='wn:oewn-06820056-n'
    # Technical metalanguage is analytic: e.g. sign of speech, first part of word.
    samples=[]
    for i,ch in enumerate(SIGNS):
        candidates=[w for w in late if w['status']=='active' and w['glyph'].startswith(ch)]
        if not candidates:candidates=[w for w in late if w['status']=='active' and ch in w['glyph']]
        w=max(candidates,key=lambda w:(w['frequency'],-len(w['glyph']),w['id'])) if candidates else None
        samples.append(num(i+1)+'᛫'+ch+('᛫'+w['glyph'] if w else ''))
    book('primer',('letter','book'),[B.sentence(['human',(letter,'object')],'learn',mood='imperative'),B.sentence([letter,(speech,'genitive'),(obj,'object')],eq),*samples,B.title('word',order),B.sentence(['child',('book','object')],'read'),B.sentence(['human',('water','object')],'drink'),B.sentence(['teacher',('word','object')],'speech'),B.sentence(['child',('word','object')],'learn'),B.title(numk),*[num(i) for i in range(10)],num(12),num(3980)])
    # Manual semantic definitions, not raw WordNet synonym chains. Each record is a complete clause.
    defs={
      'child':('human',['small','new']), 'adult':('human',['old']), 'mother':('parent',['female']), 'father':('parent',['male']), 'boy':('child',['male']), 'girl':('child',['female']), 'ancestor':('parent',['ancient']), 'primal_mother':('mother',['ancient']),
      'warrior':('human',['strong_will']), 'guard':('human',['protect']), 'teacher':('human',['know']), 'hero':('human',['strong_will','courage']), 'prisoner':('human',['helpless']), 'stranger':('human',['hidden']),
      'river':('water',['move']), 'sea':('water',[large]), 'lake':('water',['still']), 'ice':('water',['wn:oewn-05022301-n']), 'fog':('water',['air']), 'cloud':('water',['air']), 'desert':('earth',['sand']), 'dune':('sand',['high']), 'island':('earth',['water']), 'mountain':('earth',['high',large]), 'hill':('earth',['high','small']), 'valley':('earth',['depth']), 'dust':('earth',['small']), 'mud':('earth',['water']), 'ash':('earth',['burn']), 'coal':('stone',['black']), 'flame':('fire',['light']), 'ember':('fire',['small']), 'lava':('stone',['heat']), 'breeze':('wind',['weakness']), 'storm':('wind',['strength']), 'root':('plant',['depth']), 'leaf':('plant',['high']), 'seed':('plant',['small','beginning']), 'forest':('plant',[large]), 'grain':('seed',['small']), 'rock':('stone',[large]), 'crystal':('stone',['light']), 'ore':('stone',['metal']), 'gold':('metal',['brightness']), 'pillar':('stone',['high']), 'brick':('stone',['creation']), 'road':('path',['creation']), 'bridge':('path',['high']), 'street':('road',['city']), 'courtyard':('place',['house']), 'room':('place',['house']), 'village':('place',['people','small']), 'city':('place',['people',large]), 'palace':('house',['ruler',large]), 'castle':('house',['protect',large]), 'prison':('house',['prisoner']), 'temple':('house',['ritual']), 'arena':('place',['fight']), 'refuge':('place',['safety']), 'shield':('tool',['protect']), 'armor':('cloth',['protect']), 'spear':('weapon',['long']), 'arrow':('weapon',['flight','small']), 'blade':('weapon',['metal']), 'vessel':('tool',['water']), 'wheel':('tool',['move']), 'forge':('place',['metal','heat']), 'grave':('place',['death']), 'corpse':('body',['death']), 'ghost':('spirit',['death']), 'night':('time',['dark']), 'dawn':('time',['light','beginning']), 'dusk':('time',['dark','beginning']), 'year':('time',[large]), 'moment':('time',['small']), 'eternity':('time',['universal']), 'past':('time',['old']), 'future':('time',['new']), 'oath':('promise',['faith']), 'prophecy':('speech',['future','truth']), 'song':('speech',[sound]), 'warning':('speech',['danger']), 'question':('speech',['know']), 'answer':('speech',['know']), 'letter':('sign',[speech]), 'word':('sign',[meaning]), 'book':('writing',[large]), 'record':('writing',['memory']), 'history':('record',['past']), 'wisdom':('know',['truth']), 'secret':('know',['hidden']), 'spell':('speech',['magic']), 'ritual':('action',['magic']), 'curse':('magic',['pain']), 'teleport':('move',['magic']), 'stasis':('time',['stone']), 'betrayal':('action',['opposition','loyalty']), 'poverty':('state',['weakness']), 'wealth':('state',['gold']), 'war':('fight',[large]), 'courage':('state',['strength']), 'grief':('state',['loss']), 'thirst':('desire',['water']), 'hunger':('desire',['wn:oewn-00021445-n']), 'wound':('damage',['body']), 'healing':('action',['life']), 'silence':('state',['@𐡐'+B.w(sound)]), 'freedom':('state',['@𐡐'+B.w('prison')]),
    }
    # Some glosses above are explanatory sketches, not accepted if the concept is absent.
    # Only retain the supported entries, with carefully chosen basic senses.
    defs={k:(cat,ad) for k,(cat,ad) in defs.items() if k in B.index and cat in B.index and all(x in B.index or x.startswith('@') for x in ad)}
    # Stronger relational clauses override rough categorical sketches.
    custom={
      'stone':B.sentence(['stone',('earth','genitive')],be,adj={0:['wn:oewn-02565460-a']}) if 'wn:oewn-02565460-a' in B.index else B.sentence(['stone',('earth','genitive')],be),
      'teacher':B.sentence(['teacher',('child','dative'),('know','object')],'give'),
      'guard':B.sentence(['guard',('place','object')],'protect') if 'protect' in B.index else B.sentence(['guard',('place','object')],'protect'),
      'letter':B.sentence(['letter',(speech,'genitive'),('sign','object')],eq),
      'word':B.sentence(['word',(meaning,'object')],'carry'),
      'book':B.sentence(['book',('word','object','plural')],'own'),
      'river':B.sentence(['river',('water','object')],'carry'),
      'island':B.sentence(['island',('water','locative')],be),
      'root':B.sentence(['root',('plant','genitive'),('earth','locative')],be),
      'prophecy':B.sentence(['prophecy',('future','object')],'speech'),
      'warning':B.sentence(['warning',('danger','object')],'speech'),
      'question':B.sentence(['question',('answer','object')],'desire'),
      'grave':B.sentence(['grave',('corpse','object')],'own'),
      'thirst':B.sentence(['human',('water','object')],'desire'),
      'hunger':B.sentence(['human',('wn:oewn-00021445-n','object')],'desire'),
      'desert':B.sentence(['desert',('sand','object','plural')],'own'),
      'shield':B.sentence(['shield',('body','object')],'protect') if 'protect' in B.index else B.sentence(['shield',('body','object')],'protect'),
    }
    # Remove misleading reductions. Native explanations are partial and explicitly editorial.
    omit={'adult','stranger','cloud','fog','dust','ash','coal','leaf','grain','crystal','brick','courtyard','armor','spear','vessel','wheel','night','year','oath','answer','poverty','wealth','freedom','betrayal','stasis','healing','primal_mother','lake','ice','silence','hero','warrior','guard','teacher'}
    for k in omit:defs.pop(k,None)
    entries={k:B.sentence([k,(cat,'object')],eq,adj={0:ad}) for k,(cat,ad) in defs.items()};entries.update(custom)
    book('dictionary',('word','book'),[B.w(k)+'\n'+v for k,v in sorted(entries.items(),key=lambda kv:B.w(kv[0]))])
    # Comprehensive L2-only semantic index, with same-sense synonyms and related concepts separately marked.
    # Group by each live word, not by English headword; only nonempty relationships are included.
    native=[]
    for w in late:
        if w['status']!='active':continue
        syn=set();rel=set()
        for k in w['senses']:
            syn.update(x['glyph'] for x in B.index[k] if x['id']!=w['id'] and x['status']=='active' and x['glyph']!=w['glyph'])
            for r in C[k].get('related',[]):
                if r in B.index:rel.add(B.index[r][0]['glyph'])
        native.append((w['id'],w['glyph'],w['phon'],'᛫'.join(sorted(syn)[:12]),'᛫'.join(sorted(rel-{w['glyph']})[:12])))
    tsv(AS/'L2_native_index.tsv',native)
    # Historical register: same etymon across the two L2 snapshots. No meanings in another language.
    early=json.loads((src/'dump_2700/L2_lexicon.json').read_text(encoding='utf8')); old={w['id']:w for w in early};hist=[]
    for w in late:
        prev=old.get(w['id']);
        if prev and (prev['glyph']!=w['glyph'] or prev['phon']!=w['phon'] or prev['status']!=w['status']):hist.append((w['id'],prev['glyph'],prev['phon'],w['glyph'],w['phon'],w['last_change']))
    tsv(AS/'L2_history.tsv',hist)
    # Phonetics: real word pairs with identical spelling but different recorded sound; no invented sound laws.
    phonlines=[B.sentence([letter,(sound,'object')],'carry'),B.sentence(['human',(speech,'object')],hear),B.sentence([word,(pron,'object')],'own'),B.sentence([stress,(word,'genitive'),(part,'object')],eq,adj={2:['first']}),B.title('letter',vowel), 'U᛫u᛫𐍥᛫𐡔', B.title('letter',speech),'F᛫Ϙ᛫𐍕᛫ũ᛫𐡐',B.title('word',pron)]
    by=collections.defaultdict(list)
    for w in late:
        if w['status']=='active':by[w['glyph']].append(w)
    pairs=[]
    for glyph,ww in by.items():
        forms=sorted(set(w['phon'] for w in ww))
        if len(forms)>1:pairs.append((glyph,' / '.join(forms),','.join(w['id'] for w in ww)))
    tsv(AS/'L2_phonetic_examples.tsv',pairs)
    book('phonetics',('speech','letter','book'),phonlines+ [glyph for glyph,_,_ in pairs[:24]])
    # A native grammar booklet with examples; the exact paradigms are displayed without foreign glosses.
    gram=[B.sentence([word,(meaning,'object')],'carry'),B.sentence([rule,(speech,'genitive'),('word','object')],'command'),B.title('word',order),B.sentence(['human',('stone','object')],'see'),B.sentence(['human',('stone','locative')],'sit'),B.title('word','time')]
    for k,suffix in B.g['tenses'].items():gram.append(B.sentence(['human',('book','object')],'read',tense=k))
    gram.append(B.title('word',numk))
    for k,suffix in B.g['numbers'].items():gram.append(B.sentence([('human','nominative',k)],be))
    gram.append(B.title('word','choice'))
    for k,suffix in B.g['moods'].items():gram.append(B.sentence(['human',('book','object')],'read',mood=k))
    gram.append(B.title('word','place'))
    for k,suffix in B.g['cases'].items():gram.append(num(list(B.g['cases']).index(k)+1)+'᛫'+B.w('human')+suffix)
    gram.extend([B.title('word','memory'),B.sentence(['human',('book','object')],'read'),B.sentence(['@ũT᛫'+B.w('human'),('book','object')],'read',tense='past'),B.title('word','feeling') if 'feeling' in B.index else B.title('word','state') if 'state' in B.index else B.title('word','joy'),B.sentence(['human',('child','object')],'see',adj={0:['weary','loyalty'],1:['small','fear']})])
    book('grammar',('language',rule,'book'),gram)
    # Literary translations: controlled, semantic clauses (not an assertion of metrical equivalence).
    cherry='wn:oewn-12662174-n'; orchard='wn:oewn-03468764-n'; bloom='wn:oewn-00295007-v'; cold='wn:oewn-05022301-n'; candle='wn:oewn-02951508-n'; arrive='wn:oewn-02009962-v'; ask='wn:oewn-00899241-v'; lateadv='wn:oewn-00100817-r'; hour='wn:oewn-15252642-n'
    # First scene: the setting and the entrance of Dunyasha and Lopakhin, translated without modern names in the body;
    # role designations preserve the two characters without inventing an orthography for names.
    train='wn:oewn-04475240-n'; woman='wn:oewn-10807146-n'; man='wn:oewn-10306910-n'; thank='wn:oewn-00893836-v'; extinguish='wn:oewn-02767855-v'; closed='wn:oewn-01657224-a'; window='wn:oewn-04597048-n'; frost='wn:oewn-11460617-n'; rise='wn:oewn-00434185-v'
    # Transliteration of names is not canonical yet, so this short extract uses the speakers' roles.
    book('cherry_orchard',(orchard,cherry),[
        B.sentence(['room',('child','genitive')],be), B.sentence(['dawn'],be), B.sentence(['sun'],rise,tense='near_future'),
        B.sentence([(cherry,'nominative','plural')],bloom), B.sentence([(orchard,'locative'),frost],be), B.sentence([(window,'nominative','plural'),('room','genitive')],be,adj={0:[closed]}),
        B.sentence([woman,(candle,'instrumental'),('room','directional')],'enter'),B.sentence([man,('book','instrumental'),('hand','locative'),('room','directional')],'enter'),
        B.title(man),B.sentence([train],arrive,tense='past'), B.sentence([man,('@uᛃ𐍥𐍐𐍐𐍥','object')],thank),B.sentence([man,('time','object')],ask),
        B.title(woman), B.sentence([hour],be,tense='near_future',pred='#2'), B.sentence([woman,(candle,'object')],extinguish), B.sentence(['light'],be)])
    sail='wn:oewn-04135005-n'; lonely='wn:oewn-02258956-s'; blue='wn:oewn-00371931-s'; seek='wn:oewn-01318273-v'; country='wn:oewn-08562388-n'; happiness='wn:oewn-14010908-n'; bend='wn:oewn-02039764-v'; creak='wn:oewn-02176108-v'; ray='wn:oewn-11448137-n'; golden='wn:oewn-00371003-s'; want='wn:oewn-01829179-v'; rebel='wn:oewn-10323321-n'; peace='wn:oewn-07531029-n'
    # Twelve semantic lines of Lermontov's Sail; metre/rhyme deliberately not reproduced.
    book('sail',(sail,),[B.sentence([sail],be,adj={0:['white',lonely]}),B.sentence([sail,('fog','locative'),('sea','genitive')],be,adj={1:[blue]}),B.sentence([sail,(obj,'object'),(country,'locative')],seek,adj={2:['wn:oewn-00444934-s']}),B.sentence([sail,(obj,'object'),(country,'locative')],'leave',adj={2:['wn:oewn-01040830-a']}),B.sentence([('wave','nominative','plural')],'move'),B.sentence(['wind'],'wn:oewn-01045759-v'),B.sentence([('mast','nominative')],bend) if 'mast' in B.index else B.sentence([('pillar','nominative'),(sail,'genitive')],bend,actions=[([1],creak)]),B.sentence([sail,(happiness,'object')],seek,pre=('@𐡐',)),B.sentence([sail,(happiness,'ablative')],'flee',pre=('@𐡐',)),B.sentence([('wn:oewn-07421365-n','nominative'),(sail,'locative')],be,adj={0:[blue,'brightness']},pre=('below',)),B.sentence([(ray,'nominative'),('sun','genitive'),(sail,'locative')],be,adj={0:[golden]},pre=('above',)),B.sentence([sail,('storm','object')],want,adj={0:[rebel]}),B.sentence([peace,('storm','locative')],be,mood='probable')])
    for key,body in books.items():
        # All public book prose must be encoded in the canon alphabet; no Latin fallback.
        assert set(body)<=set(SIGNS+'᛫᛬᛭ \n'),(key,set(body)-set(SIGNS+'᛫᛬᛭ \n'))
        (AS/(key+'.txt')).write_text(body+'\n',encoding='utf8')
    (DOC/'editorial_audit.json').write_text(json.dumps({'selected_L2_concepts':B.audit,'counts':stats,'native_definitions':len(entries),'native_index':len(native),'history_pairs':len(hist),'phonetic_pairs':len(pairs),'books':list(books)},ensure_ascii=False,indent=2),encoding='utf8')
    print(json.dumps({'snapshots':stats,'definitions':len(entries),'native_index':len(native),'history':len(hist),'phonetic_pairs':len(pairs)},ensure_ascii=False))
if __name__=='__main__':main()
