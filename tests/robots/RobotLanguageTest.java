import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotPrograms;
import java.util.*;

/** Actual J$ compiler/VM, mock game capabilities. No graphics or game simulation. */
public class RobotLanguageTest {
    static int checks;
    static void check(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
    static class Host {
        boolean acted,enemy=true,electrode=true;long distance=4;int moves,attacks;
        final Map<String,Object> memory=new HashMap<>();
        JDollarEnvironment env(){return new JDollarEnvironment(RobotRules.BUDGET)
            .property("hero","Distance",()->distance).property("hero","PositionX",()->8L).property("hero","PositionY",()->3L)
            .property("robot","Acted",()->acted).property("sensors","NearestEnemy",()->enemy?Map.of("HP",10L):null)
            .method("robot","move",a->{if(acted)return false;acted=true;moves++;return true;})
            .method("combat","lightning",a->{if(acted||!enemy||!electrode||a.get(0)==null)return false;acted=true;attacks++;return true;})
            .method("memory","set",a->{memory.put((String)a.get(0),a.get(1));return true;})
            .method("memory","get",a->memory.get(a.get(0)));}
    }
    static JpmInterpreter.Result run(String s,JDollarEnvironment e){return JDollarRuntime.run(s,e,x->{},x->{});}
    static void rejects(String s,JDollarEnvironment env){try{check(!run(s,env).ok(),"unsafe program ran: "+s);}catch(IllegalArgumentException ex){check(true,"rejected by compiler");}}
    public static void main(String[] args)throws Exception{
        String guardian=RobotPrograms.GUARDIAN;Host h=new Host();
        JpmInterpreter.Result result=run(guardian,h.env());check(result.ok(),"guardian compile/execute: "+result.error);check(h.moves==1&&h.attacks==0,"prioritize follow");
        h.distance=2;h.acted=false;result=run(guardian,h.env());
        check(result.ok()&&h.moves==2&&h.attacks==0,"follow when the door is one step away");
        h.distance=1;h.acted=false;result=run(guardian,h.env());check(result.ok()&&h.attacks==1,"attack near hero");
        h.acted=false;h.electrode=false;result=run(guardian,h.env());check(result.ok()&&!h.acted&&h.attacks==1,"no hardware no action");
        h.electrode=true;h.acted=false;result=run("[combat]::lightning!([sensors]::NearestEnemy)\n[combat]::lightning!([sensors]::NearestEnemy)",h.env());check(result.ok()&&h.attacks==2,"single physical action");
        result=run("[memory]::set!(\"x\",42)",h.env());check(result.ok()&&Long.valueOf(42).equals(h.memory.get("x")),"write persistent host memory");
        result=run("[io]::println.([memory]::get!(\"x\"))",h.env());System.out.println("read memory: "+result.output+" error="+result.error);check(result.ok()&&result.output.contains("42"),"read memory next pass");
        rejects("$inliner$ core.world.spawn()",h.env());rejects("[hero]::move!to(1,1)",h.env());rejects("[aliendoor]::open()",h.env());rejects("[set]::[hero]::Distance => 0",h.env());
        String loop="[create]::obj!by(int), n\n[set]::n => 0\n[tools]::std!while [equal] n, 0:\nbegin\n[set]::n => 0\nend";
        result=run(loop,new JDollarEnvironment(RobotRules.BUDGET));check(!result.ok()&&result.error.contains("budget"),"infinite loop abort");check(result.steps<=RobotRules.BUDGET+1,"robot-specific budget");
        check(RobotRules.Part.values().length==19,"19 part kinds");check(Arrays.stream(RobotRules.Part.values()).filter(RobotRules.Part::walking).count()==4,"4 walker types");check(Arrays.stream(RobotRules.Part.values()).filter(RobotRules.Part::weapon).count()==7,"7 weapons");check(RobotRules.RECOVERY==.30f,"recovery rate");
        System.out.println("Robot language/rules: "+checks+" checks passed (mock host)");
    }
}
