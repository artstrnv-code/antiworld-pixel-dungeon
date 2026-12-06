package com.shatteredpixel.shatteredpixeldungeon.jpm.game;

import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.util.*;

/** Test the standalone library model without importing the real game or publishing raw addresses. */
public final class Alpha27Test {
    static int checks;
    static void check(boolean yes){checks++;if(!yes)throw new AssertionError("check "+checks);}
    static JpmInterpreter.Result run(JpmInterpreter vm,String code){return vm.run(code,p->"test",line->{});}
    static JpmInterpreter.Result ok(JpmInterpreter vm,String code){JpmInterpreter.Result r=run(vm,code);if(!r.ok())throw new AssertionError(r.error);check(true);return r;}
    public static void main(String[] args){
        if(args.length>1)throw new IllegalArgumentException("Pass at most one window library address");
        String address=args.length==0?AddressReconstructor.recover("library:window").formatted():args[0],path="core.call.from."+JpmHash.normalize(address)+".",imp="core.libaries.impiort("+address+");";
        JpmLibraryRegistry registry=JpmTestLibrary.create();JpmWindowLibrary windows=new JpmWindowLibrary();windows.register(registry);
        int[] count={0};registry.registerMethod("core.world.test.increment",a->{JpmArguments.arity(a,1,1);count[0]+=JpmArguments.integer(a.get(0),1,5);return (long)count[0];});
        JpmInterpreter vm=new JpmInterpreter(registry);
        check(!run(vm,path+"create.window()").ok());
        check(!run(vm,"core.libaries.impiort(00 00 00 00)").ok());
        check(ok(vm,"core.world.test.increment(2)|core.io.format.out.print($)").output.equals("2\n"));
        check(!run(vm,"core.world.test.increment(0)").ok());check(count[0]==2);
        check(!run(vm,"core.world.test.increment(\"2\")").ok());
        String program=imp+"core.memory.var.init.name(field);"+path+"create.window(\"A\");"+path+"create.label(\"Label\");"+path+"create.input(\"Input\",\"initial\")|core.memory.var.set.int.field($);"+path+"create.button(\"Run\")|"+path+"event.eval {"+path+"input.get(field)|core.io.format.out.print($);core.world.test.increment(1)}";
        ok(vm,program);JpmWindowLibrary.Form f=windows.shown();check(f!=null&&f.title().equals("A"));check(f.controls().size()==3);
        JpmWindowLibrary.Control field=f.controls().get(1),button=f.controls().get(2);
        check(field.value().equals("initial"));check(button.hasAction());field.input("edited");
        check(button.invoke().output.equals("edited\n"));check(count[0]==3);check(button.invoke().ok());check(count[0]==4);
        check(!run(vm,"core.io.format.out.print(field)").ok());check(!run(vm,path+"create.window()").ok());
        ok(vm,imp+path+"create.window(\"B\")|"+path+"window.show($)");check(windows.shown().title().equals("B"));
        ok(vm,imp+path+"create.button(\"close\")|"+path+"event.eval {"+path+"window.close()}");check(windows.shown().controls().get(0).invoke().ok());check(windows.shown()==null);
        ok(vm,imp+path+"create.window(\"C\")|"+path+"window.show($);"+path+"create.button(\"Self\")|"+path+"event.eval {"+path+"control.text($,\"Changed\")}");
        check(windows.shown().controls().get(0).invoke().ok());check(windows.shown().controls().get(0).caption().equals("Changed"));
        check(!run(vm,imp+path+"input.get(9999)").ok());check(!run(vm,imp+path+"create.label(\"x\",\"y\")").ok());
        for(int i=0;i<9;i++)ok(vm,imp+path+"create.window()");check(!run(vm,imp+path+"create.window()").ok());
        Set<String> hashes=new HashSet<>();for(String key:JpmAddressBook.keys()){String h=JpmAddressBook.hash(key);check(h.matches("[0-9a-f]{128}"));check(hashes.add(h));}
        check(JpmAddressBook.hash("floor:21:5")!=null);check(JpmAddressBook.hash("unknown")==null);
        System.out.println("ALPHA27 library/model checks: "+checks+"; unique hashes: "+hashes.size());
    }
}
