// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmLibraryRegistry;
import java.util.*;
import java.util.function.Supplier;

/** Explicit capabilities of one terminal. No JVM reflection or public cheat API. */
public final class JDollarEnvironment {
    /** An opaque host snapshot may expose only its explicitly named public properties. */
    public interface PublicValue { Object property(String name); }
    private static final String NAME="[A-Za-z_][A-Za-z0-9_-]{0,63}";
    private final Map<String,String[]> aliases=new LinkedHashMap<>();
    private final Map<String,JpmLibraryRegistry.Method> methods=new LinkedHashMap<>();
    private final Map<String,Supplier<Object>> properties=new LinkedHashMap<>();
    private final Runnable checkpoint;
    private long actionEpoch;
    private int stepLimit=JDollarRuntime.MAX_STEPS_WITHOUT_ACTION;
    public JDollarEnvironment(int stepLimit){this();this.stepLimit=Math.max(1,Math.min(stepLimit,JDollarRuntime.MAX_STEPS_WITHOUT_ACTION));}
    int stepLimit(){return stepLimit;}

    public JDollarEnvironment(){this(()->{});}
    public JDollarEnvironment(Runnable checkpoint){this.checkpoint=Objects.requireNonNull(checkpoint);}
    public JDollarEnvironment method(String object,String method,JpmLibraryRegistry.Method callback){
        if(!object.matches(NAME)||!method.matches("[A-Za-z_][A-Za-z0-9_!`.-]{0,95}"))throw new IllegalArgumentException("invalid component name");
        if(methods.putIfAbsent(key(object,method),Objects.requireNonNull(callback))!=null)throw new IllegalArgumentException("duplicate component method");
        return this;
    }
    public JDollarEnvironment property(String object,String name,Supplier<Object> getter){
        if(!object.matches(NAME)||!name.matches(NAME)||properties.putIfAbsent(key(object,name),Objects.requireNonNull(getter))!=null)
            throw new IllegalArgumentException("invalid or duplicate component property");
        return this;
    }
    public JDollarEnvironment alias(String alias,String object,String method){
        if(!alias.matches(NAME)||!methods.containsKey(key(object,method))||aliases.putIfAbsent(alias,new String[]{object,method})!=null)
            throw new IllegalArgumentException("invalid component alias");
        return this;
    }
    private static String key(String object,String method){return object+"."+method;}
    String[] alias(String name){return aliases.get(name);}
    boolean reserved(String object){
        String prefix=object+".";
        for(String k:methods.keySet())if(k.startsWith(prefix))return true;
        for(String k:properties.keySet())if(k.startsWith(prefix))return true;
        return false;
    }
    boolean hasMethod(String object,String method){return methods.containsKey(key(object,method));}
    boolean hasProperty(String object,String name){return properties.containsKey(key(object,name));}
    Object call(String object,String method,List<Object> args){
        JpmLibraryRegistry.Method callback=methods.get(key(object,method));
        if(callback==null)throw new IllegalArgumentException("unknown component method: "+object+"."+method);
        return callback.call(Collections.unmodifiableList(args));
    }
    Object get(String object,String name){
        Supplier<Object> getter=properties.get(key(object,name));
        if(getter==null)throw new IllegalArgumentException("unknown component property: "+object+"."+name);
        return getter.get();
    }
    void checkpoint(){checkpoint.run();}
    long actionEpoch(){return actionEpoch;}
    /** Only trusted game callbacks may renew the computation budget after a real turn. */
    public void actionCompleted(){actionEpoch++;}
    /** Stationary alien terminal retains its original scoped capability. */
    public static JDollarEnvironment alien(Runnable open){
        return new JDollarEnvironment().method("aliendoor","open",args->{if(!args.isEmpty())throw new IllegalArgumentException("no parameters expected");open.run();return 0L;}).alias("alien","aliendoor","open");
    }
}
