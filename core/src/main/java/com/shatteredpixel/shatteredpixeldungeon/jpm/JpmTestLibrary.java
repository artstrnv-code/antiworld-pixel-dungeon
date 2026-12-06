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
        registry.registerHash(JpmFragmentBook.hash("library:test"),methods);
        return registry;
    }
}
