import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import java.util.*;
public class JDollarManualExamplesTest {
    static void check(String code, JDollarEnvironment env, String... expected){
        List<String> out=new ArrayList<>();var result=JDollarRuntime.run(code,env,out::add,out::add);
        if(!result.ok()||!out.equals(Arrays.asList(expected)))throw new AssertionError(result.error+" / "+out+" / "+code);
    }
    public static void main(String[] args){
        int[] pauses={0};JDollarEnvironment env=new JDollarEnvironment().property("world","Depth",()->4L).property("world","SpecialRoom",()->true).method("tools","std!pause",a->{pauses[0]++;return null;});
        check("% a comment\n[create]::obj!by(int), x\n[set]::x => 7\n-- a block comment --\n[io]::println!(x)",env,"7");
        check("[create]::obj!by(IntArray), arr\n[set]::length.arr => 3\n[set]::arr`0 => 10\n[create]::link!for(arr`0), ref\n[set]::lnk&ref => 12\n[io]::println!(arr`0)",env,"12");
        check("[create]::obj!by(fn), double\n[set]::arguments.double => n int\n[set]::instructions.count`double => 1\n[set]::instructions.double`0 => {[double]::return.code([math]::mul (n, 2))}\n[io]::println!([double]::call!(21))",env,"42");
        check("[create]::obj!by(int), i\n[set]::i => 0\n[tools]::std!while [smaller] i, 3:\nbegin\n  [set]::i => [math]::add i, 1\nend\n[tools]::std!if`mark<check> [equal] i, 3:\nbegin\n  [io]::println!(i)\nend\n[tools]::std!else`mark<check>:\nbegin\n  [io]::println!(\"error\")\nend",env,"3");
        check("[create]::obj!by(class), Base\n[set]::fields.count`Base => 1\n[set]::fields.Base`0 => value int\n[create]::obj!by(fn), get\n[set]::instructions.count`get => 1\n[set]::instructions.get`0 => {[get]::return.code(self.value)}\n[set]::methods.count`Base => 1\n[set]::methods.Base`0 => get\n[create]::obj!by(class | Base), Child\n[create]::obj!by(Child), c\n[set]::c.value => 17\n[io]::println!([c]::get!())",env,"17");
        check("[io]::println!([world]::Depth)\n[tools]::std!if`mark<puzzle> [equal] [world]::SpecialRoom, true:\nbegin\n  [tools]::std!pause()\nend",env,"4");
        check("[io]::println.(\"**literal**\")\n[io]::println!(\"**highlight**\")",env,"**literal**","**highlight**");
        check("[tools]::std!try`mark<test>:\nbegin\n  [io]::println!([math]::div (1, 0))\nend\n[tools]::std!catch`mark<test>:\nbegin\n  [io]::println!(\"caught\")\nend\n[tools]::std!finally`mark<test>:\nbegin\n  [io]::println!(\"finally\")\nend",env,"caught","finally");
        check("[io]::println!(\"% -- #\") % ignored\n-- multi\nline --\n[io]::println!(42)",env,"% -- #","42");
        check("[create]::obj!by(int), x\n[set]::x => 3\n[tools]::std!pause()\n[io]::println!(x)",env,"3");
        if(pauses[0]!=2)throw new AssertionError("pause dispatch");
        try{JDollarCompiler.compile("-- unclosed");throw new AssertionError("unclosed comment accepted");}catch(IllegalArgumentException expected){}
        var result=JDollarRuntime.run("[tools]::std!pause()",JDollarEnvironment.alien(()->{}),s->{},s->{});
        if(result.ok()||!result.error.contains("portable"))throw new AssertionError("stationary pause");
        System.out.println("J$ manual examples and new syntax: 12 scenarios passed");
    }
}
