package com.shatteredpixel.shatteredpixeldungeon.content;

import java.io.*;
import java.util.*;
import java.util.regex.*;

/** Read-only language constructor. No game, UI, network or RNG dependencies. */
public final class AncientLexicon {
    public static final String ALPHABET="swT𐍐F𐍕𐡀𐡟𐤈𐤇ᛃᛒᛟςϘΩUuũ𐍥𐡐𐡔";
    private static final String DIGITS="sTwᛒᛟςΩ𐍕𐡟F";
    private static final Pattern TOKENS=Pattern.compile("᛬["+DIGITS+"]+᛬|᛭᛫|᛫᛭|᛭᛬|᛬᛭|᛬᛫|᛫᛬(?!["+DIGITS+"]+᛬)|᛭᛭|᛬᛬|[^\\s᛫᛬᛭]+|[᛫᛬᛭]");
    public static final class Concept {
        public final String id,en,ru,definition;
        Concept(String[] a){id=a[0];en=a[1];ru=a[2];definition=a[3];}
        public String gloss(){return ru.isEmpty()?"EN: "+en:ru;}
    }
    public static final class Word {
        public final String id,glyph,phon,status,primary,etymon,donor;
        public final String[] senses; public final double frequency; public final int born;
        Word(String[] a){id=a[0];glyph=a[1];phon=a[2];status=a[3];frequency=Double.parseDouble(a[4]);primary=a[5];senses=a[6].isEmpty()?new String[0]:a[6].split(",");born=Integer.parseInt(a[7]);etymon=a[8];donor=a[9];}
        public boolean live(){return !status.equals("dead");}
    }
    public static final class Reading {
        public final Word word;public final String morphology;
        Reading(Word w,String m){word=w;morphology=m;}
    }
    private final Map<String,Concept> concepts=new HashMap<>();
    private final Map<String,List<String>> conceptsByName=new HashMap<>();
    private final Map<String,List<Word>> glyphs=new HashMap<>(), sounds=new HashMap<>(), bySense=new HashMap<>();
    private final Map<String,Word> byId=new HashMap<>();
    private final Map<String,Map<String,String>> forms=new LinkedHashMap<>();
    private final String[] sections;
    private final Map<String,String[]> markers;
    public final String snapshot;
    public int size(){return byId.size();}
    public AncientLexicon(String snapshot,Reader conceptReader,Reader wordReader,Reader formReader,String[] sections,Map<String,String[]> markers)throws IOException{
        this.snapshot=snapshot;this.sections=sections.clone();this.markers=markers;
        try(BufferedReader r=new BufferedReader(conceptReader)){String line;while((line=r.readLine())!=null){String[] a=line.split("\t",-1);if(a.length<4)throw new IOException("concept row");Concept c=new Concept(a);concepts.put(c.id,c);for(String n:(c.en+"; "+c.ru).split("; |/"))if(!n.trim().isEmpty())index(conceptsByName,normalize(n),c.id);index(conceptsByName,normalize(c.id),c.id);}}
        try(BufferedReader r=new BufferedReader(wordReader)){String line;while((line=r.readLine())!=null){String[] a=line.split("\t",-1);if(a.length<10)throw new IOException("word row");Word w=new Word(a);byId.put(w.id,w);index(glyphs,w.glyph,w);index(sounds,w.phon,w);for(String sense:w.senses)index(bySense,sense,w);}}
        try(BufferedReader r=new BufferedReader(formReader)){String line;while((line=r.readLine())!=null){String[] a=line.split("\t",-1);if(a.length!=3)throw new IOException("form row");forms.computeIfAbsent(a[0],k->new LinkedHashMap<>()).put(a[1],a[2]);}}
    }
    private static <T> void index(Map<String,List<T>> m,String k,T v){m.computeIfAbsent(k,s->new ArrayList<>()).add(v);}
    private static String normalize(String s){return s.trim().toLowerCase(Locale.ROOT).replace('ё','е');}
    public void addAliases(Reader reader)throws IOException{try(BufferedReader r=new BufferedReader(reader)){String line;while((line=r.readLine())!=null){String[] a=line.split("\\t",-1);if(a.length==2&&concepts.containsKey(a[1]))index(conceptsByName,normalize(a[0]),a[1]);}}}
    public Concept concept(String id){return concepts.get(id);}
    public Word word(String id){return byId.get(id);}
    public List<String> conceptIds(String query){return new ArrayList<>(new LinkedHashSet<>(conceptsByName.getOrDefault(normalize(query),Collections.emptyList())));}
    private Comparator<Word> ranking(String concept){return Comparator.<Word>comparingInt(w->w.status.equals("active")?0:w.live()?1:2).thenComparingInt(w->w.primary.equals(concept)?0:1).thenComparingDouble(w->-w.frequency).thenComparing(w->w.id);}
    public List<Word> lookup(String query){
        LinkedHashMap<String,Word> out=new LinkedHashMap<>();query=query.trim();Word direct=byId.get(query);if(direct!=null)out.put(direct.id,direct);
        for(Word w:glyphs.getOrDefault(query,Collections.emptyList()))out.put(w.id,w);
        for(Word w:sounds.getOrDefault(query,Collections.emptyList()))out.put(w.id,w);
        for(String id:conceptIds(query))for(Word w:bySense.getOrDefault(id,Collections.emptyList()))out.put(w.id,w);
        ArrayList<Word> result=new ArrayList<>(out.values());result.sort(ranking(query));return result;
    }
    public List<Word> forSense(String id){ArrayList<Word> list=new ArrayList<>(bySense.getOrDefault(id,Collections.emptyList()));list.sort(ranking(id));return list;}
    public String gloss(Word w){ArrayList<String> result=new ArrayList<>();for(String id:w.senses){Concept c=concepts.get(id);result.add(c==null?id:c.gloss());}return result.isEmpty()?"[historical: no live sense]":String.join("; ",result);}
    public String detail(Word w){StringBuilder b=new StringBuilder(w.phon+" | "+w.id+" | "+w.status+" | "+w.born+"\n");for(String id:w.senses){Concept c=concepts.get(id);if(c!=null)b.append(c.gloss()).append(" [").append(id).append("]\n").append(c.definition.isEmpty()?"":"EN: "+c.definition+"\n");}return b.append("Etymon: ").append(w.etymon).append(w.donor.isEmpty()?"":"\nLoan: "+w.donor).toString();}
    private void addReadings(Map<String,Reading> out,String base,String morphology){for(Word w:glyphs.getOrDefault(base,Collections.emptyList()))if(w.live())out.putIfAbsent(w.id+"/"+morphology,new Reading(w,morphology));}
    /** All analyses, including homographs and merged case/tense endings. */
    public List<Reading> analyseWord(String token,String section){LinkedHashMap<String,Reading> result=new LinkedHashMap<>();addReadings(result,token,"base");
        boolean verb=section.isEmpty()||section.equals("main")||section.equals("actions")||section.equals("modifiers"),noun=!section.equals("main")&&!section.equals("actions");
        if(noun)affixes(result,token,"numbers","cases");if(verb)affixes(result,token,"tenses","moods");
        if(token.startsWith("𐡐")&&token.length()>2)addReadings(result,token.substring("𐡐".length()),"negative");
        if(result.isEmpty())for(Word w:sounds.getOrDefault(token,Collections.emptyList()))if(w.live())result.put(w.id,new Reading(w,"phonetic"));
        ArrayList<Reading> list=new ArrayList<>(result.values());list.sort(Comparator.comparingInt((Reading r)->r.morphology.equals("base")?0:1).thenComparing(r->r.word,ranking("")));return list;}
    private void affixes(Map<String,Reading> result,String token,String one,String two){for(Map.Entry<String,String> a:forms.get(one).entrySet())for(Map.Entry<String,String>b:forms.get(two).entrySet()){String end=a.getValue()+b.getValue();if(!end.isEmpty()&&token.endsWith(end)&&token.length()>end.length()){String base=token.substring(0,token.length()-end.length());addReadings(result,base,a.getKey()+" + "+b.getKey());if(base.startsWith("𐡐")&&base.length()>2)addReadings(result,base.substring("𐡐".length()),"negative + "+a.getKey()+" + "+b.getKey());}}}
    public static List<String> tokenize(String text){ArrayList<String> out=new ArrayList<>();Matcher m=TOKENS.matcher(text);while(m.find())if(!m.group().equals("᛫"))out.add(m.group());return out;}
    public static String number(String token){if(token.length()<3||!token.startsWith("᛬")||!token.endsWith("᛬"))return null;StringBuilder s=new StringBuilder();int[] digits=DIGITS.codePoints().toArray();for(int cp:token.substring(1,token.length()-1).codePoints().toArray()){int i=0;while(i<digits.length&&digits[i]!=cp)i++;if(i==digits.length)return null;s.append(i);}return s.toString();}
    /** Section-aware literal reading. Does not silently pick a literary interpretation. */
    public List<String> analyse(String text,int maxTokens){ArrayList<String> out=new ArrayList<>();String section="";int n=0;for(String token:tokenize(text)){
        boolean marker=false;for(String key:sections){String[] pair=markers.get(key);if(token.equals(pair[0])){section=key;out.add("["+key+"]");marker=true;break;}if(token.equals(pair[1])&&section.equals(key)){section="";marker=true;break;}}if(marker)continue;
        if(++n>maxTokens){out.add("… token limit; analyse the remaining passage separately");break;}
        String index=number(token);if(index!=null){out.add("#"+index+" ["+(section.equals("nouns")?"text reference":section.equals("actions")||section.equals("modifiers")?"local index / reference":"number / reference")+"]");continue;}
        List<Reading> readings=analyseWord(token,section);List<String> parts=new ArrayList<>();for(Reading r:readings){String s=r.word.phon+": "+gloss(r.word)+(r.morphology.equals("base")?"":" ("+r.morphology+")");if(!parts.contains(s))parts.add(s);}
        for(Map.Entry<String,String> e:forms.get("references").entrySet())for(Map.Entry<String,String> a:forms.get("numbers").entrySet())for(Map.Entry<String,String> b:forms.get("cases").entrySet())if(token.equals(e.getValue()+a.getValue()+b.getValue())){String description="reference: "+e.getKey()+" ("+a.getKey()+" / "+b.getKey()+")";if(!parts.contains(description))parts.add(description);}
        for(Map.Entry<String,String> e:forms.get("cases").entrySet())if(token.equals(forms.get("numbers").get("universal")+e.getValue()))parts.add("all / everything ("+e.getKey()+")");
        switch(token){case "s":parts.add("neutral state / zero digit");break;case "𐡐":parts.add("negation");break;case "ũw":parts.add("and");break;case "𐡐w":parts.add("opposition / alternative");break;case "𐡐ᛃ":parts.add("after completion");break;case "𐡀U":parts.add("condition / cause");break;case "T":parts.add("duration");break;case "TUs":parts.add("ability");break;case "ũ":parts.add("purpose");break;case "U":parts.add("interjection");break;default:break;}
        out.add(parts.isEmpty()?"[unknown token "+n+"]":String.join(" / ",parts.subList(0,Math.min(3,parts.size())))+(parts.size()>3?" (+"+(parts.size()-3)+")":""));
    }return out;}
    private Word choose(String query){if(byId.containsKey(query)&&byId.get(query).live())return byId.get(query);List<String> ids=concepts.containsKey(query)?Collections.singletonList(query):conceptIds(query);if(ids.size()>1)throw new IllegalArgumentException("Ambiguous meaning: "+query+"; use concept ID or word ID: "+String.join(", ",ids.subList(0,Math.min(8,ids.size()))));if(ids.size()==1){for(Word w:forSense(ids.get(0)))if(w.live())return w;}List<Word> ws=lookup(query);ws.removeIf(w->!w.live());if(ws.size()==1)return ws.get(0);throw new IllegalArgumentException(ws.isEmpty()?"No live word: "+query:"Ambiguous form: "+query+"; use word ID");}
    /** Construct one simple clause; the user provides semantic roles, not arbitrary Russian syntax. */
    public String build(String subject,String object,String verb,String tense){Word s=choose(subject),v=choose(verb);String ending=forms.get("tenses").get(tense);if(ending==null)throw new IllegalArgumentException("Unknown tense: "+tense);ArrayList<String> nouns=new ArrayList<>();nouns.add(s.glyph+forms.get("cases").get("nominative"));if(!object.isEmpty())nouns.add(choose(object).glyph+forms.get("cases").get("object"));ArrayList<String> states=new ArrayList<>();for(String n:nouns){states.add(n);states.add("s");states.add("s");}ArrayList<String> clauses=new ArrayList<>();for(String key:sections){List<String> tokens=key.equals("nouns")?nouns:key.equals("feelings")||key.equals("modifiers")?states:key.equals("main")?Collections.singletonList(v.glyph+ending):Collections.emptyList();String[] pair=markers.get(key);clauses.add(pair[0]+" "+String.join("᛫",tokens)+" "+pair[1]);}return String.join(" ",clauses);}
    /** Cross-language candidates are linked by sense ID, never phonetic similarity. */
    public List<Word> equivalents(Word source){LinkedHashMap<String,Word> out=new LinkedHashMap<>();for(String sense:source.senses)for(Word w:forSense(sense))if(w.live())out.putIfAbsent(w.id,w);return new ArrayList<>(out.values());}
}
