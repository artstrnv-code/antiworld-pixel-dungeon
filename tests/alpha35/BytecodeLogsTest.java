package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.util.*;

/** Standalone tests for diagnostic logs and the documented programs. */
public final class BytecodeLogsTest {
    private static int checks;
    private static void check(boolean value){ checks++; if(!value) throw new AssertionError("check " + checks); }
    private static JpmInterpreter.Result run(JpmInterpreter vm, String code){
        JpmInterpreter.Result r = vm.run(code, prompt -> "test", line -> {});
        if (!r.ok()) throw new AssertionError(r.error + " in " + code);
        return r;
    }
    public static void main(String[] args){
        Random rng = new Random(35);
        int[] categories = new int[5];
        for(int i=0;i<100;i++) categories[BytecodeLogs.category(i)]++;
        check(Arrays.equals(categories,new int[]{45,20,20,10,5}));
        long a=0,b=0;int amin=999,amax=0,bmin=999,bmax=0;
        Set<String> programs = new HashSet<>(); Set<String> logs = new HashSet<>();
        for(int i=0;i<10000;i++){
            int x=BytecodeLogs.interval(1,rng), y=BytecodeLogs.interval(2,rng);
            check(x>=30&&x<=110);check(y>=12&&y<=58);a+=x;b+=y;
            amin=Math.min(amin,x);amax=Math.max(amax,x);bmin=Math.min(bmin,y);bmax=Math.max(bmax,y);
            if(i<1000){
                String log=BytecodeLogs.next(rng);check(log.startsWith("[")&&!log.contains("XXXXXX"));logs.add(log);
                if(log.startsWith("[trace]")) programs.add(log.substring(log.indexOf('\n')+1));
            }
        }
        check(amin==30&&amax==110&&bmin==12&&bmax==58);check(Math.abs(a/10000.0-70)<1);check(Math.abs(b/10000.0-35)<1);
        check(logs.size()>500);check(programs.size()==5);
        // Every key is reachable from the same uniform selector used by real leaks.
        Set<String> selected=new HashSet<>();
        for(int i=0;i<JpmFragmentBook.keys().size();i++){
            final int index=i;
            selected.add(BytecodeLogs.randomKey(new Random(){@Override public int nextInt(int bound){check(index<bound);return index;}}));
        }
        check(selected.equals(JpmFragmentBook.keys()));
        String key="class:com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMindVision";
        String address=AddressReconstructor.recover(key).formatted();
        for(int style=0;style<3;style++)check(BytecodeLogs.leakKey(key,style,123).contains(key+" = "+address));
        try {
            long seed=123456L;
            check(BytecodeLogs.submit(seed).get(10,java.util.concurrent.TimeUnit.SECONDS).equals(BytecodeLogs.next(new Random(seed))));
            java.util.concurrent.Future<String> cancelled=BytecodeLogs.submit(seed);
            BytecodeLogs.cancel(cancelled);
            check(BytecodeLogs.submit(seed).get(10,java.util.concurrent.TimeUnit.SECONDS).startsWith("["));
        } catch(Exception e){throw new AssertionError(e);}
        for(String code:programs){
            JpmLibraryRegistry r=JpmTestLibrary.create();JpmWindowLibrary w=new JpmWindowLibrary();w.register(r);
            JpmInterpreter.Result result=run(new JpmInterpreter(r),code);
            if(w.shown()!=null){check(w.shown().controls().size()==1);check(w.shown().controls().get(0).invoke().output.equals("OK\n"));}
            else check(!result.output.isEmpty());
        }
        JpmInterpreter vm=new JpmInterpreter(JpmTestLibrary.create());
        check(run(vm,"core.io.format.out.print(\"Hello!\")").output.equals("Hello!\n"));
        check(run(vm,"core.io.format.out.print(core.io.format.in.input())").output.equals("test\n"));
        check(run(vm,"core.memory.var.init.name(x);core.memory.var.set.int.x(5);logic {core.lgc.bigger(x,3) && core.lgc.!=(x,4)}|core.io.format.out.print($)").output.equals("true\n"));
        check(run(vm,"core.memory.var.init.name(x);core.memory.var.set.int.x(0);core.math.base.summa(x,1)|core.memory.var.set.int.x($);logic {core.lgc.smaller(x,3)}|? |<<< ::: |> ;core.io.format.out.print(x)").output.equals("3\n"));
        check(run(vm,"core.math.base.summa(2,3)|core.math.base.multiply($,4)|core.io.format.out.print($)").output.equals("20\n"));
        System.out.println("ALPHA35: "+checks+" checks; "+logs.size()+" unique logs; five recovered programs; mean intervals "+a/10000.0+"/"+b/10000.0);
    }
}
