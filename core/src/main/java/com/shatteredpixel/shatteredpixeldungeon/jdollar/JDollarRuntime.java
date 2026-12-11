// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.util.*;
import java.util.function.Consumer;

/** J$ uses the J+- VM for expressions and compiled operations. The terminal owns one
 * object heap, capability table and shared computation budget across all nested blocks. */
public final class JDollarRuntime {
    private JDollarRuntime(){}
    // A large observed floor and inventory can require more than the original
    // 10k primitive VM operations to select one turn. Keep a finite J$-only cap.
    public static final int MAX_STEPS_WITHOUT_ACTION=100_000;
    static final class Abort extends JpmInterpreter.ControlFlow {Abort(String message){super(message);}}
    static final class ReturnSignal extends JpmInterpreter.ControlFlow {final Object value;ReturnSignal(Object value){super("return");this.value=value;}}
    public static JpmInterpreter.Result run(String source,Runnable open,Consumer<String> markdown,Consumer<String> plain){
        return run(source,JDollarEnvironment.alien(open),markdown,plain);
    }
    public static JpmInterpreter.Result run(String source,JDollarEnvironment environment,Consumer<String> markdown,Consumer<String> plain){
        return runCompiled(JDollarCompiler.compile(source,environment),environment,markdown,plain);
    }
    // Only compiled output from the closed J$ grammar is passed here by the terminal.
    public static JpmInterpreter.Result runCompiled(String compiled,JDollarEnvironment environment,Consumer<String> markdown,Consumer<String> plain){
        Context c=new Context(environment,markdown,plain);Object value=null;String error=null;
        try{value=c.block(compiled);}catch(ReturnSignal ex){error="return outside function";}catch(RuntimeException ex){error=ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage();}
        return new JpmInterpreter.Result(c.output.toString(),error,c.steps,value);
    }
    static final class Context {
        final JDollarEnvironment environment;
        final JDollarMemory memory;
        final JpmInterpreter interpreter;
        final JpmLibraryRegistry registry=new JpmLibraryRegistry();
        final Deque<Map<String,Boolean>> marks=new ArrayDeque<>();
        final StringBuilder output=new StringBuilder();
        final Consumer<String> markdown,plain;
        int steps, sinceAction, depth, outputSize;
        long epoch;
        String exception="";
        Context(JDollarEnvironment environment,Consumer<String> markdown,Consumer<String> plain){
            this.environment=Objects.requireNonNull(environment);this.markdown=markdown;this.plain=plain;this.epoch=environment.actionEpoch();
            memory=new JDollarMemory(this);interpreter=new JpmInterpreter(registry);install();
        }
        void tick(){
            environment.checkpoint();
            if(Thread.currentThread().isInterrupted())throw new Abort("execution stopped");
            if(epoch!=environment.actionEpoch()){epoch=environment.actionEpoch();sinceAction=0;}
            if(steps<Integer.MAX_VALUE)steps++;
            if(++sinceAction>MAX_STEPS_WITHOUT_ACTION)throw new Abort("instruction budget exceeded without a game turn");
        }
        Object block(String code){
            tick();if(++depth>JpmInterpreter.MAX_DEPTH){depth--;throw new Abort("call depth limit");}
            marks.push(new HashMap<>());
            try{
                if(code.isEmpty())return null;
                JpmInterpreter.Result result=interpreter.run(code,p->null,s->print(false,s),this::tick);
                if(!result.ok())throw JDollarCompiler.bad(result.error);return result.value;
            }finally{marks.pop();depth--;}
        }
        Object runInstruction(JDollarMemory.Instruction instruction){
            JDollarMemory.Frame old=memory.frame;if(instruction.scope!=null)memory.frame=instruction.scope;
            try{return block(instruction.code);}finally{memory.frame=old;}
        }
        Object runLoop(List<Object> args){
            arity(args,2);JDollarMemory.Instruction condition=instruction(args.get(0)),body=instruction(args.get(1));
            while(JDollarMemory.bool(runInstruction(condition))){tick();runInstruction(body);}return null;
        }
        private void print(boolean md,String text){
            if((long)outputSize+text.length()+1>JpmInterpreter.MAX_OUTPUT)throw new Abort("output limit exceeded");
            outputSize+=text.length()+1;if(!md)output.append(text).append('\n');(md?markdown:plain).accept(text);
        }
        private void op(String name,JpmLibraryRegistry.Method method){registry.registerMethod(JDollarCompiler.PREFIX+name,method);}
        private void install(){
            op("create",a->{arity(a,2);memory.create(str(a,0),str(a,1));return null;});
            op("ref",a->{arity(a,1);return memory.resolve(str(a,0));});
            op("get",a->{arity(a,1);return ref(a.get(0)).get();});
            op("set",a->{arity(a,2);ref(a.get(0)).set(a.get(1));return a.get(1);});
            op("link",a->{arity(a,2);memory.createLink(ref(a.get(0)),str(a,1));return null;});
            op("linkvalue",a->{arity(a,1);return memory.link(str(a,0));});
            op("translate",a->{arity(a,2);ref(a.get(1)).translate(str(a,0));return null;});
            op("nil",a->{arity(a,0);return null;});
            op("instruction",a->{arity(a,1);return new JDollarMemory.Instruction(str(a,0),null);});
            op("print",a->{arity(a,2);print(JDollarMemory.bool(a.get(0)),String.valueOf(a.get(1)));return a.get(1);});
            op("compare",a->{arity(a,3);return compare(str(a,0),a.get(1),a.get(2));});
            op("invoke",a->{if(a.size()<2)throw JDollarCompiler.bad("invalid invocation");return memory.invoke(str(a,0),str(a,1),a.subList(2,a.size()));});
            op("loop",a->{arity(a,3);JDollarMemory.Frame scope=memory.frame;return memory.invoke(str(a,0),"std!while",Arrays.asList(new JDollarMemory.Instruction(str(a,1),scope),new JDollarMemory.Instruction(str(a,2),scope)));});
            op("ifblock",a->{arity(a,3);boolean test=JDollarMemory.bool(a.get(1));marks.peek().put(str(a,0),test);if(test)block(str(a,2));return null;});
            op("elseblock",a->{arity(a,2);Boolean test=marks.peek().remove(str(a,0));if(test==null)throw JDollarCompiler.bad("missing if result");if(!test)block(str(a,1));return null;});
            op("tryblock",a->{arity(a,4);String old=exception;boolean aborted=false;
                try{block(str(a,0));}
                catch(Abort signal){aborted=true;throw signal;}
                catch(JpmInterpreter.ControlFlow signal){throw signal;}
                catch(RuntimeException ex){if(!JDollarMemory.bool(a.get(1)))throw ex;exception=ex.getMessage();block(str(a,2));}
                finally{try{if(!aborted)block(str(a,3));}finally{exception=old;}}return null;});
        }
        private static boolean compare(String op,Object a,Object b){
            if(op.equals("equal")||op.equals("unequal")||op.equals("different")){
                boolean eq=a instanceof Long&&b instanceof Long?a.equals(b):a instanceof Number&&b instanceof Number?Double.compare(((Number)a).doubleValue(),((Number)b).doubleValue())==0:Objects.equals(a,b);
                return op.equals("equal")?eq:!eq;
            }
            int cmp;
            if(a instanceof Long&&b instanceof Long)cmp=Long.compare((Long)a,(Long)b);
            else if(a instanceof Number&&b instanceof Number)cmp=Double.compare(((Number)a).doubleValue(),((Number)b).doubleValue());
            else if(a instanceof String&&b instanceof String)cmp=((String)a).compareTo((String)b);
            else throw JDollarCompiler.bad("incompatible comparison operands");
            switch(op){case "bigger":return cmp>0;case "smaller":return cmp<0;case "biggerEqual":return cmp>=0;case "smallerEqual":return cmp<=0;default:throw JDollarCompiler.bad("unknown comparison");}
        }
        private static void arity(List<?> a,int n){if(a.size()!=n)throw JDollarCompiler.bad("expected "+n+" arguments");}
        private static String str(List<Object> a,int i){return JDollarMemory.text(a.get(i));}
        private static JDollarMemory.Ref ref(Object v){if(!(v instanceof JDollarMemory.Ref))throw JDollarCompiler.bad("expected reference");return (JDollarMemory.Ref)v;}
        private static JDollarMemory.Instruction instruction(Object v){if(!(v instanceof JDollarMemory.Instruction))throw JDollarCompiler.bad("expected instruction");return (JDollarMemory.Instruction)v;}
    }
}
