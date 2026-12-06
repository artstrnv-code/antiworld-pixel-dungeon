import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.util.*;
public class JDollarTest {
    public static void main(String[] args){
        List<String> out=new ArrayList<>();int[] opened={0};
        String source="[create]::obj!by[int], a;\n[create]::obj!by[int], b;\n[set]::a => 3;\n[set]::b => 0;\n[tools]::std!while [bigger] &a, &b:\nbegin\n[io]::println.([read]::a);\n[set]::a => [math]::sub [read]::a, 1;\nend\n[io]::println!([read]::a);";
        System.out.println(JDollarCompiler.compile(source));
        JpmInterpreter.Result r=JDollarRuntime.run(source,()->opened[0]++,out::add,out::add);
        if(!r.ok()||!out.equals(List.of("3","2","1","0")))throw new AssertionError(r.error+" "+out);
        out.clear();r=JDollarRuntime.run("[create]::obj.[raw], y;[set]::y => 11;[io]::println!([read]::y);",()->{},out::add,out::add);
        if(!r.ok()||!out.equals(List.of("3")))throw new AssertionError(r.error);
        for(String command:List.of("alien","[aliendoor]::open!();")){r=JDollarRuntime.run(command,()->opened[0]++,out::add,out::add);if(!r.ok())throw new AssertionError(r.error);}
        if(opened[0]!=2)throw new AssertionError();
        for(String unsafe:List.of("core.world.entity.spawn(1234)","[create]::obj!by[env], door;","$inliner$ j+-:","[set]::aliendoor => 1;","[create]::obj!by[int], aliendoor;","[io]::println.(core.world.entity.spawn(1));")){
            try{JDollarCompiler.compile(unsafe);throw new AssertionError("accepted "+unsafe);}catch(IllegalArgumentException expected){}
        }
        System.out.println("JDollar tests passed");
    }
}
