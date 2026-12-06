import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import java.util.*;

/** Standalone language regressions; no graphics or game classes required. */
public class JDollarExtendedTest {
    private static int cases;
    private static void expect(String source,String... expected){expect(source,JDollarEnvironment.alien(()->{}),expected);}
    private static void expect(String source,JDollarEnvironment env,String... expected){
        List<String> out=new ArrayList<>();var r=JDollarRuntime.run(source,env,out::add,out::add);
        if(!r.ok()||!out.equals(Arrays.asList(expected)))throw new AssertionError(r.error+" "+out+" expected "+Arrays.toString(expected)+"\n"+source);cases++;
    }
    private static void fails(String source,String expected){
        try{var r=JDollarRuntime.run(source,()->{},s->{},s->{});if(r.ok()||!r.error.contains(expected))throw new AssertionError("expected "+expected+": "+r.error);}
        catch(IllegalArgumentException ex){if(!ex.getMessage().contains(expected))throw new AssertionError(ex);}cases++;
    }
    public static void main(String[] args){
        expect("""
            [create]::obj!by(int), x
            [set]::x => 2
            [create]::link!for(x), a
            [tools]::std!if`mark<same value> [equal] lnk&a, 2:
            begin
              [set]::lnk&a => 7
            end
            [tools]::std!else`mark<same value>:
            begin
              [io]::println!("bad")
            end
            [io]::println!(x)
            [tools]::std!if`mark<second> [bigger] x, 100:
            begin
              [io]::println!("bad")
            end
            [tools]::std!else`mark<second>:
            begin
              [io]::println!("else")
            end
            """, "7","else");
        expect("""
            [create]::obj!by(IntArray), arr
            [set]::length.arr => 5
            [set]::arr`0 => 10
            [create]::link!for(arr`0), x
            [set]::length.arr => 7
            [set]::lnk&x => 15
            [io]::println!(arr`0)
            [io]::println!(arr`6)
            [io]::println!(length.arr)
            [set]::length.arr => 0
            [tools]::std!try`mark<bad-index>:
            begin
              [io]::println!(lnk&x)
            end
            [tools]::std!catch`mark<bad-index>:
            begin
              [io]::println!("caught")
            end
            [tools]::std!finally`mark<bad-index>:
            begin
              [io]::println!("finally")
            end
            """, "15","0","7","caught","finally");
        expect("""
            [create]::obj!by(str), x
            [set]::x => "42"
            [create]::link!for(x), a
            [tools]::translate!(int), x
            [set]::lnk&a => 43
            [io]::println!(x)
            [tools]::std!try`mark<cast>:
            begin
              [set]::x => "invalid"
            end
            [tools]::std!catch`mark<cast>:
            begin
              [io]::println!(x)
            end
            """, "43","43");
        expect("""
            [create]::obj!by(fn), foo
            [set]::instructions.count`foo => 2
            [set]::arguments.foo => name str, n int
            [set]::instructions.foo`0 => {[io]::println!(name)}
            [set]::instructions.foo`1 => {[foo]::return.code(n)}
            [io]::println!([foo]::call!("hello", 42))
            [create]::link!for(foo), bar
            [io]::println!([link&bar]::call!("again", 7))
            [create]::link!for(instructions.foo`0), instructionRef
            [set]::lnk&instructionRef => {[io]::println!("modified")}
            [link&instructionRef]::call!()
            [foo]::call!("unused", 1)
            """, "hello","42","again","7","modified","modified");
        expect("""
            [create]::obj!by(class), proto-counter
            [set]::fields.count`proto-counter => 1
            [set]::fields.proto-counter`0 => value int
            [create]::obj!by(fn), printValue
            [set]::instructions.count`printValue => 1
            [set]::arguments.printValue => void
            [set]::instructions.printValue`0 => {[io]::println!(self.value)}
            [set]::methods.count`proto-counter => 1
            [set]::methods.proto-counter`0 => printValue
            [create]::obj!by(class | proto-counter | tools), Counter
            [create]::obj!by(Counter), counter
            [set]::counter.value => 42
            [counter]::printValue!()
            """, "42");
        expect("""
            [create]::obj!by(class), Base
            [create]::obj!by(fn), greet
            [set]::instructions.count`greet => 1
            [set]::instructions.greet`0 => {[io]::println!("base")}
            [set]::methods.count`Base => 1
            [set]::methods.Base`0 => greet
            [create]::obj!by(class | Base), Child
            [create]::obj!by(fn), greet2
            [set]::instructions.count`greet2 => 1
            [set]::instructions.greet2`0 => {super().greet()}
            [set]::methods.count`Child => 1
            [set]::methods.Child`0 => greet2
            [create]::obj!by(Child), c
            [c]::greet2!()
            """, "base");
        expect("""
            [create]::obj!by(class | tools), myTools
            [create]::obj!by(fn), while
            [set]::instructions.count`while => 2
            [set]::arguments.while => condition instruction, body instruction
            [set]::instructions.while`0 => {[io]::println!("start loop")}
            [set]::instructions.while`1 => {super().while(condition,body)}
            [set]::methods.count`myTools => 1
            [set]::methods.myTools`0 => while
            [create]::obj!by(int), i
            [set]::i => 0
            [myTools]::std!while [smaller] i, 3:
            begin
              [io]::println!(i)
              [set]::i => [math]::add i, 1
            end
            """, "start loop","0","1","2");
        fails("""
            [create]::obj!by(class), C
            [set]::fields.count`C => 1
            [set]::fields.C`0 => hidden int | private
            [create]::obj!by(C), c
            [io]::println!(c.hidden)
            ""","private");
        long[] hp={10};JDollarEnvironment env=new JDollarEnvironment().property("hero","HP",()->hp[0]).method("hero","takeTurn",a->{hp[0]--;return null;});
        expect("""
            [create]::link!for([hero]::HP), hp
            [io]::println!(lnk&hp)
            [hero]::takeTurn()
            [io]::println!(lnk&hp)
            [tools]::std!try`mark<readonly>:
            begin
              [set]::lnk&hp => 100000
            end
            [tools]::std!catch`mark<readonly>:
            begin
              [io]::println!("protected")
            end
            """,env,"10","9","protected");
        fails("[tools]::std!else`mark<unknown>:\nbegin\nend","else without matching if");
        fails("[tools]::std!while [equal] true, true:\nbegin\nend","budget");
        JDollarEnvironment game=new JDollarEnvironment().method("hero","move!to",a->{if(!a.equals(List.of(3L,-2L)))throw new AssertionError(a);return true;})
            .method("hero","move!up",a->{if(!a.equals(List.of(3L)))throw new AssertionError(a);return true;})
            .method("hero","pick!item",a->true).method("hero","use!FromInventory",a->{if(!a.equals(List.of("potion","red")))throw new AssertionError(a);return true;});
        expect("""
            [hero]::move!to(+3 | -2)
            [hero]::move!up(3)
            [hero]::pick!item()
            [hero]::use!FromInventory`potion(red)
            """,game);
        System.out.println("J$ extended: "+cases+" scenarios passed");
    }
}
