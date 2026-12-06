// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmLibraryRegistry;
import java.util.*;

/** Trusted, terminal-local components. No user program can register or modify them. */
public final class JDollarEnvironment {
    private static final String NAME="[A-Za-z_][A-Za-z0-9_]{0,31}";
    private final Map<String,String> aliases=new LinkedHashMap<>();
    private final Map<String,JpmLibraryRegistry.Method> methods=new LinkedHashMap<>();
    public JDollarEnvironment method(String object,String method,JpmLibraryRegistry.Method callback){
        if(!object.matches(NAME)||!method.matches(NAME))throw new IllegalArgumentException("invalid component name");
        String key=key(object,method);
        if(methods.putIfAbsent(key,Objects.requireNonNull(callback))!=null)throw new IllegalArgumentException("duplicate component method");
        return this;
    }
    public JDollarEnvironment alias(String alias,String object,String method){
        if(!alias.matches(NAME)||!methods.containsKey(key(object,method))||aliases.putIfAbsent(alias,key(object,method))!=null)
            throw new IllegalArgumentException("invalid component alias");
        return this;
    }
    static String key(String object,String method){return "core.world.jdollar.env."+object+"."+method;}
    String alias(String name){return aliases.get(name);}
    String resolve(String object,String method){String key=key(object,method);return methods.containsKey(key)?key:null;}
    boolean reserved(String object){String prefix="core.world.jdollar.env."+object+".";for(String key:methods.keySet())if(key.startsWith(prefix))return true;return false;}
    void install(JpmLibraryRegistry registry){methods.forEach(registry::registerMethod);}
    /** Existing terminal definition; the old inline source has been replaced by a scoped callback. */
    public static JDollarEnvironment alien(Runnable open){
        return new JDollarEnvironment().method("aliendoor","open",args->{if(!args.isEmpty())throw new IllegalArgumentException("no parameters expected");open.run();return 0L;}).alias("alien","aliendoor","open");
    }
}
