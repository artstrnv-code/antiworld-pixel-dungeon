import com.shatteredpixel.shatteredpixeldungeon.content.AncientLexicon;
import java.nio.file.*;
import java.util.*;
public class AncientLexiconTest {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        Path root=Paths.get(args[0]);Map<String,String[]> m=new HashMap<>();
        m.put("nouns",new String[]{"᛭᛫","᛫᛭"});m.put("actions",new String[]{"᛭᛬","᛬᛭"});m.put("feelings",new String[]{"᛬᛫","᛫᛬"});m.put("main",new String[]{"᛭᛭","᛬᛬"});m.put("modifiers",new String[]{"᛭᛬","᛫᛬"});
        String[] names={"L1_2700","L2_2700","L3_2700","L1_3980","L2_3980","L3_3980"};int[] sizes={32533,32517,32481,47600,47491,47480};
        List<String> prophecy=Files.readAllLines(Paths.get(args[1]));
        for(int i=0;i<names.length;i++){
            String n=names[i];String[] sections=i==2||i==5?new String[]{"nouns","main","modifiers"}:i==4?new String[]{"nouns","modifiers","main"}:new String[]{"nouns","actions","feelings","main"};
            AncientLexicon d=new AncientLexicon(n,Files.newBufferedReader(root.resolve("concepts.tsv")),Files.newBufferedReader(root.resolve(n+".tsv")),Files.newBufferedReader(root.resolve(n+"_forms.tsv")),sections,m);d.addAliases(Files.newBufferedReader(root.resolve("aliases_ru.tsv")));
            check(d.size()==sizes[i],n+" size");check(!d.lookup("человек").isEmpty(),n+" human");
            String sentence=d.build("human","water","drink","future");check(d.analyse(sentence,160).stream().noneMatch(s->s.contains("unknown token")),n+" clause");
            if(i==0||i==4)for(int j=i==0?0:18;j<(i==0?18:36);j++)check(d.analyse(prophecy.get(j),2000).stream().noneMatch(s->s.contains("unknown token")),n+" prophecy "+j);
            System.out.println(n+" OK: "+d.size());
        }
        check("12".equals(AncientLexicon.number("᛬Tw᛬")),"numbers");System.out.println("Java lexicon: all six snapshots and 36 inscriptions passed");
    }
}
