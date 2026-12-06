import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarRuntime;
import java.util.*;
import java.nio.file.*;
import java.io.*;
public class JDollarManualTest {
    private static void expect(String source,String... expected){
        List<String> out=new ArrayList<>();var r=JDollarRuntime.run(source,()->{},out::add,out::add);
        if(!r.ok()||!out.equals(Arrays.asList(expected)))throw new AssertionError(r.error+" "+out);
    }
    public static void main(String[] args)throws Exception{
        expect("[io]::println.(\"Hello world\"); # comment","Hello world");
        expect("[io]::println.(\"A\\nB\");","A\nB");
        expect("[create]::obj!by[int], x;[create]::obj.[raw], y;[set]::x => 42;[set]::y => 101010;[read]::x;[io]::println!([read]::y);","42","42");
        expect("[io]::println.([math]::add 7, 3);[io]::println.([math]::sub 7, 3);[io]::println.([math]::mul 7, 3);[io]::println.([math]::mod 7, 3);","10","4","21","1");
        expect("[io]::println.([math]::div 7, 3);",String.valueOf(7d/3d));
        expect("[io]::println.([math]::mul ([math]::add (2, 3), 4));","20");
        for(String suffix:List.of("","_ru")){
            Properties p=new Properties();try(Reader r=Files.newBufferedReader(Path.of("core/src/main/assets/messages/journal/journal"+suffix+".properties"))){p.load(r);}
            for(String key:List.of("intro","io","objects","expressions","control","components","compiler","security")){
                String prefix="journal.document.jdollar_standard."+key+".";
                if(p.getProperty(prefix+"title")==null||p.getProperty(prefix+"body")==null)throw new AssertionError(prefix);
            }
            String body=p.getProperty("journal.document.jdollar_standard.io.body");
            if(!body.contains("[io]::println.(\"A\\nB\");"))throw new AssertionError("escaped manual example");
        }
        System.out.println("J$ manual: 6 executable examples and 16 localized chapters verified.");
    }
}
