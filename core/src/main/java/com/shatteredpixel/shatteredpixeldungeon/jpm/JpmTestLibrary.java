// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;
import java.util.*;
/** A harmless library for testing import, calls, and deferred blocks. No game actions. */
public final class JpmTestLibrary {
    private JpmTestLibrary(){}
    public static JpmLibraryRegistry create(){
        JpmLibraryRegistry registry=new JpmLibraryRegistry();
        Map<String,JpmLibraryRegistry.Method> methods=new HashMap<>();
        methods.put("echo",a->{if(a.size()!=1)throw new IllegalArgumentException("Expected one argument");return a.get(0);});
        methods.put("event.eval",a->{if(a.size()!=2||!(a.get(1) instanceof JpmInterpreter.Deferred))throw new IllegalArgumentException("Expected callback");return a.get(1);});
        registry.registerHash("83cfb39e1a9f383d6ceceb51f77b4a3145c9827c9173586b9ea407098f001e18ac751a292d00974985f1ba4e6d7b1dbb0d3732d83f2fc6e44f8fea837521bc1d",methods);
        return registry;
    }
}
