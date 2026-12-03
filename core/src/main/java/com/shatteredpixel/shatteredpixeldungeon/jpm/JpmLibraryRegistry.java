// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.*;

/** Only explicitly registered callbacks can be executed. Never reflect into JVM methods. */
public final class JpmLibraryRegistry {
    @FunctionalInterface public interface Method { Object call(List<Object> args); }
    private final Map<String,Map<String,Method>> libs=new HashMap<>();
    private final Map<String,Method> direct=new HashMap<>();
    /** Host-only extension points; names and callbacks are registered explicitly. */
    public void registerMethod(String name,Method method){
        if(!name.matches("core\\.world\\.[a-zA-Z0-9_.]+") || direct.putIfAbsent(name,Objects.requireNonNull(method))!=null)throw new IllegalArgumentException("Invalid or duplicate host method");
    }
    boolean hasMethod(String name){return direct.containsKey(name);}
    Object callMethod(String name,List<Object> args){return direct.get(name).call(Collections.unmodifiableList(args));}
    public void registerHash(String hash,Map<String,Method> methods){
        if(!hash.matches("[0-9a-f]{128}")||libs.containsKey(hash))throw new IllegalArgumentException("Invalid library hash");
        Map<String,Method> copy=new HashMap<>();for(Map.Entry<String,Method> e:methods.entrySet()){if(!e.getKey().matches("[a-zA-Z0-9_.]+"))throw new IllegalArgumentException("Invalid method");copy.put(e.getKey(),Objects.requireNonNull(e.getValue()));}libs.put(hash,Collections.unmodifiableMap(copy));
    }
    boolean contains(String hash){return libs.containsKey(hash);}
    Object call(String hash,String method,List<Object> args){Map<String,Method> lib=libs.get(hash);Method fn=lib==null?null:lib.get(method);if(fn==null)throw new IllegalArgumentException("Unknown library method: "+method);return fn.call(Collections.unmodifiableList(args));}
}
