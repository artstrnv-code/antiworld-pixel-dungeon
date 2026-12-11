package com.shatteredpixel.shatteredpixeldungeon.content;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Asset bridge. Only one snapshot is held at a time, and never during normal play. */
public final class AncientLanguageLibrary {
    public static final String ROOT="apd/language/";
    public static final String[] SNAPSHOTS={"L1_2700","L2_2700","L3_2700","L1_3980","L2_3980","L3_3980"};
    private AncientLanguageLibrary(){}
    private static Reader open(String name){return new InputStreamReader(Gdx.files.internal(ROOT+name).read(),StandardCharsets.UTF_8);}
    public static AncientLexicon load(String snapshot)throws IOException{
        if(!Arrays.asList(SNAPSHOTS).contains(snapshot))throw new IllegalArgumentException("snapshot");
        JsonValue g=new JsonReader().parse(Gdx.files.internal(ROOT+snapshot+"_syntax.json"));ArrayList<String> sections=new ArrayList<>();Map<String,String[]> markers=new HashMap<>();
        for(JsonValue s:g.get("sections")){String key=s.asString();sections.add(key);JsonValue m=g.get("markers").get(key);markers.put(key,new String[]{m.getString(0),m.getString(1)});}
        AncientLexicon lex=new AncientLexicon(snapshot,open("concepts.tsv"),open(snapshot+".tsv"),open(snapshot+"_forms.tsv"),sections.toArray(new String[0]),markers);lex.addAliases(open("aliases_ru.tsv"));return lex;
    }
    public static String book(String id){if(!Arrays.asList("primer","dictionary","grammar","phonetics","cherry_orchard","sail").contains(id))throw new IllegalArgumentException("book");return Gdx.files.internal(ROOT+id+".txt").readString("UTF-8");}
    /** Search the native index or historical forms without loading the entire table into memory. */
    public static List<String[]> nativeSearch(String file,String query,int max)throws IOException{
        if(!Arrays.asList("L2_native_index.tsv","L2_history.tsv","L2_phonetic_examples.tsv").contains(file))throw new IllegalArgumentException("index");
        List<String[]> out=new ArrayList<>();try(BufferedReader r=new BufferedReader(open(file))){String line;while((line=r.readLine())!=null){String[] row=line.split("\t",-1);if(query.isEmpty()||Arrays.asList(row).contains(query)||(file.equals("L2_phonetic_examples.tsv")&&Arrays.asList(row[1].split(" / ")).contains(query))){out.add(row);if(out.size()>=max)break;}}}return out;
    }
}
