import sys,json,unittest,collections,os
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2];sys.path.insert(0,str(ROOT/'tools/languages'))
from translate import Lexicon,AS,SNAPS,TOKENS,number,rows
class LanguageTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):cls.l=Lexicon('L2_3980');cls.a=Lexicon('L1_2700')
    def test_counts(self):
        expected=[32533,32517,32481,47600,47491,47480]
        for k,n in zip(SNAPS,expected):self.assertEqual(sum(1 for _ in rows(k+'.tsv')),n)
        self.assertEqual(len(self.l.concepts),40389);self.assertEqual(len(self.l.words),47491)
        self.assertEqual(sum(w['status']=='active' for w in self.l.words.values()),33803)
    def test_lookup(self):
        self.assertTrue(any(w['glyph']=='wU' for w in self.l.lookup('человек')))
        self.assertTrue(any(w['phon']=='uszzi' for w in self.l.lookup('бог')))
        self.assertGreater(len(self.a.lookup('hu')),1)
        self.assertEqual(self.l.choose('human')['glyph'],'wU')
        self.assertTrue(self.l.lookup('пить'))
    def test_build_and_parse(self):
        for k in SNAPS:
            d=Lexicon(k);s=d.build('human','water','drink','future');a=d.analyse(s)
            self.assertFalse(a['section_errors'],(k,a['section_errors']));self.assertFalse(any(t.get('unknown') for t in a['tokens']),k)
    def test_number(self):
        self.assertEqual(number('᛬Tw᛬'),'12');self.assertEqual(TOKENS.findall('wU᛫᛬T᛬᛫s'),['wU','᛫','᛬T᛬','᛫','s'])
    def test_prophecy(self):
        # In-game data contains only native glyphs, not a Russian reference translation.
        records=json.loads((AS.parent/'prophecy_records.json').read_text(encoding='utf8'));self.assertGreaterEqual(len(records),36)
        for i,r in enumerate(records[:36]):
            d=self.a if i<18 else self.l; a=d.analyse(r['text']);self.assertFalse(a['section_errors'],(i,a['section_errors']));self.assertFalse(any(t.get('unknown') for t in a['tokens']),(i,[t['token'] for t in a['tokens'] if t.get('unknown')]))
    def test_books(self):
        allowed=set('swT𐍐F𐍕𐡀𐡟𐤈𐤇ᛃᛒᛟςϘΩUuũ𐍥𐡐𐡔᛫᛬᛭ \n')
        for name in ('primer','dictionary','grammar','phonetics','cherry_orchard','sail'):
            text=(AS/(name+'.txt')).read_text(encoding='utf8');self.assertLessEqual(set(text),allowed);self.assertIn('᛭᛫',text)
            # Titles and paradigm tables are not clauses; check the complete ones.
            for line in text.splitlines():
                if '᛭᛫' in line:self.assertFalse(self.l.analyse(line)['section_errors'],name)
        self.assertEqual(sum(1 for _ in rows('L2_native_index.tsv')),33803)
        self.assertEqual(sum(1 for _ in rows('L2_history.tsv')),30811)
        self.assertEqual(sum(1 for _ in rows('L2_phonetic_examples.tsv')),451)
    def test_cross(self):
        result=self.l.convert('L2:008217',self.a)
        self.assertEqual(len(result),1)
        for sense,ww in result[0]['target'].items():
            self.assertTrue(all(sense in w['senses'] for w in ww))
if __name__=='__main__':unittest.main(verbosity=2)
