// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.util.*;
import java.util.function.Consumer;
/** Fresh restricted VM per execution. No JpmGameAPI or library imports are registered. */
public final class JDollarRuntime {
    private JDollarRuntime(){}
    public static JpmInterpreter.Result run(String source,Runnable open,Consumer<String> markdown,Consumer<String> plain){
        return run(source,JDollarEnvironment.alien(open),markdown,plain);
    }
    public static JpmInterpreter.Result run(String source,JDollarEnvironment environment,Consumer<String> markdown,Consumer<String> plain){
        String compiled=JDollarCompiler.compile(source,environment);
        JpmLibraryRegistry registry=new JpmLibraryRegistry();
        final int[] output={0};
        Consumer<String> limit=s->{output[0]+=s.length()+1;if(output[0]>8192)throw new IllegalArgumentException("output limit exceeded");};
        environment.install(registry);
        registry.registerMethod("core.world.jdollar.raw.read",a->{if(a.size()!=1||!(a.get(0) instanceof String))throw new IllegalArgumentException("raw expected");return Long.parseLong((String)a.get(0),2);});
        registry.registerMethod("core.world.jdollar.print.md",a->{if(a.size()!=1)throw new IllegalArgumentException("one parameter expected");String s=String.valueOf(a.get(0));limit.accept(s);markdown.accept(s);return a.get(0);});
        return new JpmInterpreter(registry).run(compiled,p->null,s->{limit.accept(s);plain.accept(s);});
    }
}
