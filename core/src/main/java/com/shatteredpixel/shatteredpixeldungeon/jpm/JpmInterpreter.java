// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

/** Single-line J+- VM. Each run owns fresh memory, imports, pipeline and a bounded instruction budget. */
public final class JpmInterpreter {
    public static final int MAX_SOURCE=32768, MAX_STEPS=10000, MAX_DEPTH=32, MAX_OUTPUT=8192;
    /** Larger trusted host programs (J$); raw J+- keeps its original input limit. */
    public static final int MAX_HOST_SOURCE=2*1024*1024;
    private static final String COMMENT_START="#%^&*//", COMMENT_END="//*\\*&^%#";
    private final JpmLibraryRegistry registry;
    public JpmInterpreter(JpmLibraryRegistry registry){this.registry=Objects.requireNonNull(registry);}
    public static final class Result {
        public final String output,error;public final int steps;public final Object value;
        public Result(String output,String error,int steps,Object value){this.output=output;this.error=error;this.steps=steps;this.value=value;}
        public boolean ok(){return error==null;}
    }
    private static final class Ins {final String text;final boolean pipe;Ins(String t,boolean p){text=t;pipe=p;}}
    /** Internal host control signals are not ordinary catchable script errors. */
    public static class ControlFlow extends RuntimeException {
        public ControlFlow(String message){super(message, null, false, false);}
    }
    private static final class State {
        final Map<String,Object> vars=new HashMap<>();final Set<String> imports=new HashSet<>();
        final StringBuilder out=new StringBuilder();final Function<String,String> input;final Consumer<String> log;Object value;int steps;final Runnable hostTick;
        State(Function<String,String> i,Consumer<String> l){this(i,l,null);}
        State(Function<String,String> i,Consumer<String> l,Runnable hostTick){input=i;log=l;this.hostTick=hostTick;}
        void tick(){++steps;if(hostTick!=null)hostTick.run();else if(steps>MAX_STEPS)throw bad("Instruction budget exceeded");}
        void print(String s){if(out.length()+s.length()+1>MAX_OUTPUT)throw bad("Output limit exceeded");out.append(s).append('\n');log.accept(s);}
    }
    private static IllegalArgumentException bad(String msg){return new IllegalArgumentException(msg);}
    public Result run(String source,Function<String,String> input,Consumer<String> log){
        return execute(source,new State(input,log));
    }
    /** Host-controlled budget for a restricted, possibly turn-based J$ execution. */
    public Result run(String source,Function<String,String> input,Consumer<String> log,Runnable tick){
        return execute(source,new State(input,log,Objects.requireNonNull(tick)));
    }
    /** Deferred callbacks capture a separate memory snapshot and get a new instruction budget per invocation. */
    public final class Deferred {
        private final String code;private final State captured;
        private Deferred(String code,State source){
            this.code=code;compile(code,MAX_SOURCE);captured=new State(source.input,source.log);
            captured.vars.putAll(source.vars);captured.imports.addAll(source.imports);captured.value=source.value;
        }
        public Result invoke(){State next=new State(captured.input,captured.log);next.vars.putAll(captured.vars);next.imports.addAll(captured.imports);next.value=captured.value;return execute(code,next);}
    }
    private Result execute(String source,State s){
        int ptr=0;
        try{
            List<Ins> instructions=compile(source,s.hostTick==null?MAX_SOURCE:MAX_HOST_SOURCE);
            while(ptr<instructions.size()){
                if(ptr<0)throw bad("Jump outside program");s.tick();Ins in=instructions.get(ptr);String t=in.text;int delta=1;
                if(t.startsWith("?")){
                    String[] arms=t.substring(1).trim().split("\\s*:::\\s*",-1);if(arms.length!=2)throw bad("Expected ? jump ::: jump");
                    int yes=jump(arms[0]),no=jump(arms[1]);delta=bool(s.value)?yes:no;
                }else if(t.startsWith("|>")||t.startsWith("|<"))delta=jump(t);
                else s.value=eval(t,s,0);
                if(!in.pipe)s.value=null;
                ptr+=delta;if(ptr<0||ptr>instructions.size())throw bad("Jump outside program");
            }
            return new Result(s.out.toString(),null,s.steps,s.value);
        }catch(ControlFlow signal){throw signal;}catch(RuntimeException ex){return new Result(s.out.toString(),"instruction "+(ptr+1)+": "+(ex.getMessage()==null?ex.getClass().getSimpleName():ex.getMessage()),s.steps,s.value);}
    }
    private static int jump(String t){t=t.trim();if(t.matches("\\|>+"))return t.length()-1;if(t.matches("\\|<+"))return 1-t.length();throw bad("Invalid relative jump");}
    private static void append(List<Ins> out,StringBuilder b,boolean pipe){String t=b.toString().trim();if(!t.isEmpty())out.add(new Ins(t,pipe));b.setLength(0);}
    /** Delimiters inside strings, comments, arguments and logic blocks are not instructions. */
    private static List<Ins> compile(String source,int limit){
        if(source==null||source.length()>limit)throw bad("Source limit exceeded");
        if(source.indexOf('\n')>=0||source.indexOf('\r')>=0)throw bad("J+- requires one physical line");
        List<Ins> out=new ArrayList<>();StringBuilder b=new StringBuilder();Deque<Character> nesting=new ArrayDeque<>();boolean quote=false,escaped=false;
        for(int i=0;i<source.length();i++){
            char c=source.charAt(i);
            if(quote){b.append(c);if(escaped)escaped=false;else if(c=='\\')escaped=true;else if(c=='"')quote=false;continue;}
            if(source.startsWith(COMMENT_START,i)){int end=source.indexOf(COMMENT_END,i+COMMENT_START.length());if(end<0)throw bad("Unclosed comment");i=end+COMMENT_END.length()-1;continue;}
            if(c=='"'){quote=true;b.append(c);continue;}
            if(c=='('||c=='{'){nesting.push(c);if(nesting.size()>MAX_DEPTH)throw bad("Nesting limit exceeded");}
            if(c==')'||c=='}'){if(nesting.isEmpty()||nesting.pop()!=(c==')'?'(':'{'))throw bad("Mismatched delimiter");}
            if(nesting.isEmpty()&&(c==';'||c=='|')){
                boolean isJump=c=='|'&&i+1<source.length()&&(source.charAt(i+1)=='>'||source.charAt(i+1)=='<');
                if(isJump){if(b.toString().trim().startsWith("?")){b.append(c);continue;}append(out,b,true);b.append(c);continue;}
                append(out,b,c=='|');continue;
            }
            b.append(c);
        }
        if(quote||!nesting.isEmpty())throw bad("Unclosed string or block");append(out,b,true);return out;
    }
    private Object eval(String t,State s,int depth){
        if(depth>MAX_DEPTH)throw bad("Expression nesting limit exceeded");s.tick();t=t.trim();
        if(t.startsWith("logic")){int b=t.indexOf('{'),e=t.lastIndexOf('}');if(b!=5&&!(b>5&&t.substring(5,b).trim().isEmpty())||e<b||!t.substring(e+1).trim().matches(":?"))throw bad("Invalid logic block");return logic(t.substring(b+1,e),s,depth+1);}
        if(t.equals("$")){if(s.value==null)throw bad("Empty pipeline");return s.value;}
        if(t.startsWith("\""))return string(t);
        if(t.equals("true")||t.equals("false"))return Boolean.valueOf(t);
        if(t.matches("[-+]?[0-9]+"))return Long.parseLong(t);
        if(t.matches("[-+]?(?:[0-9]+\\.[0-9]*|[0-9]*\\.[0-9]+)"))return finite(Double.parseDouble(t));
        if(t.matches("(?i)[0-9a-f]{2}(?: +[0-9a-f]{2}){3,31}"))return JpmHash.normalize(t);
        if(t.startsWith("core.call.from.")&&t.contains(".event.eval")){
            int start=t.indexOf('{'),end=t.lastIndexOf('}');if(start<0||end!=t.length()-1)throw bad("Invalid event block");
            String name=t.substring(15,start).trim();int dot=name.indexOf('.');if(dot<0||!name.substring(dot+1).equals("event.eval"))throw bad("Invalid event method");
            String hash=JpmHash.address(name.substring(0,dot));if(!s.imports.contains(hash))throw bad("Library not imported");
            if(s.value==null)throw bad("Empty event pipeline");return registry.call(hash,"event.eval",Arrays.asList(s.value,new Deferred(t.substring(start+1,end),s)));
        }
        int open=t.indexOf('(');if(open<0){if(!s.vars.containsKey(t)||s.vars.get(t)==null)throw bad("Unknown or uninitialized variable: "+t);return s.vars.get(t);}
        if(!t.endsWith(")"))throw bad("Invalid call: "+t);String name=t.substring(0,open).trim();List<String> raw=split(t.substring(open+1,t.length()-1),",");
        if(name.equals("core.memory.var.init.name")){arity(raw,1);String key=raw.get(0).trim();if(!key.matches("[A-Za-z_][A-Za-z0-9_]{0,63}")||s.vars.containsKey(key)||s.vars.size()>=256)throw bad("Invalid or duplicate variable");s.vars.put(key,null);return null;}
        if(name.startsWith("core.memory.var.get.")){arity(raw,0);return eval(name.substring(20),s,depth+1);}
        List<Object> a=new ArrayList<>();for(String arg:raw)a.add(eval(arg,s,depth+1));
        if(name.startsWith("core.memory.var.set.")){arity(a,1);String[] v=name.substring(20).split("\\.",-1);if(v.length!=2||!s.vars.containsKey(v[1]))throw bad("Variable was not initialized");Object x=a.get(0);switch(v[0]){case "int":x=integer(x);break;case "float":x=number(x);break;case "str":x=asString(x);break;case "bool":x=bool(x);break;case "hex":x=JpmHash.normalize(asString(x));break;default:throw bad("Unknown type: "+v[0]);}s.vars.put(v[1],x);return x;}
        if(name.equals("core.io.format.out.print")){arity(a,1);s.print(String.valueOf(a.get(0)));return a.get(0);}
        if(name.equals("core.io.format.in.input")){if(a.size()>1)throw bad("input accepts at most one argument");String v=s.input.apply(a.isEmpty()?"":String.valueOf(a.get(0)));if(v==null)throw bad("Input exhausted");return v;}
        if(name.equals("core.libaries.impiort")){arity(a,1);String h=JpmHash.address(asString(a.get(0)));if(!registry.contains(h))throw bad("Unknown library address");s.imports.add(h);return true;}
        if(name.startsWith("core.call.from.")){String tail=name.substring(15);int dot=tail.indexOf('.');if(dot<0)throw bad("Missing library method");String hash=JpmHash.address(tail.substring(0,dot));if(!s.imports.contains(hash))throw bad("Library not imported");return registry.call(hash,tail.substring(dot+1),a);}
        switch(name){
            case "core.math.base.summa":arity(a,2);return arithmetic(a,0);
            case "core.math.base.subtract":arity(a,2);return arithmetic(a,1);
            case "core.math.base.multiply":arity(a,2);return arithmetic(a,2);
            case "core.math.base.divide":arity(a,2);return arithmetic(a,3);
            case "core.math.base.modulo":arity(a,2);return arithmetic(a,4);
            case "core.math.advanced.factoial":arity(a,1);long n=integer(a.get(0)),f=1;if(n<0||n>20)throw bad("Factorial range 0–20");for(long i=2;i<=n;i++)f*=i;return f;
            case "core.math.advanced.power":arity(a,2);return finite(Math.pow(number(a.get(0)),number(a.get(1))));
            case "core.math.advanced.sqrt":arity(a,1);return finite(Math.sqrt(number(a.get(0))));
            case "core.lgc.bigger":arity(a,2);return number(a.get(0))>number(a.get(1));
            case "core.lgc.smaller":arity(a,2);return number(a.get(0))<number(a.get(1));
            case "core.lgc.==":arity(a,2);return equal(a.get(0),a.get(1));
            case "core.lgc.!=":arity(a,2);return !equal(a.get(0),a.get(1));
            default:if(registry.hasMethod(name))return registry.callMethod(name,a);throw bad("Unknown method: "+name);
        }
    }
    private Object logic(String t,State s,int depth){List<String> tokens=split(t,"&&","||");boolean value=bool(eval(tokens.get(0),s,depth));for(int i=1;i<tokens.size();i+=2){boolean next=bool(eval(tokens.get(i+1),s,depth));value=tokens.get(i).equals("&&")?value&&next:value||next;}return value;}
    private static List<String> split(String t,String... delimiters){List<String> out=new ArrayList<>();if(t.trim().isEmpty()){if(delimiters.length>1)throw bad("Empty logic");return out;}int start=0,n=0;boolean q=false,escape=false;for(int i=0;i<t.length();i++){char c=t.charAt(i);if(q){if(escape)escape=false;else if(c=='\\')escape=true;else if(c=='"')q=false;continue;}if(c=='"'){q=true;continue;}if(c=='('||c=='{')n++;else if(c==')'||c=='}')n--;if(n==0)for(String d:delimiters)if(t.startsWith(d,i)){out.add(t.substring(start,i).trim());if(delimiters.length>1)out.add(d);i+=d.length()-1;start=i+1;break;}}out.add(t.substring(start).trim());return out;}
    private static String string(String t){StringBuilder b=new StringBuilder();for(int i=1;i<t.length();i++){char c=t.charAt(i);if(c=='"'){if(i!=t.length()-1)throw bad("Unexpected text after string");return b.toString();}if(c=='\\'){if(++i>=t.length())throw bad("Invalid escape");c=t.charAt(i);if(c=='n')c='\n';else if(c=='t')c='\t';else if(c!='\\'&&c!='"')throw bad("Unknown escape");}b.append(c);}throw bad("Unclosed string");}
    private static void arity(List<?> a,int n){if(a.size()!=n)throw bad("Expected "+n+" arguments");}
    private static boolean bool(Object x){if(x instanceof Boolean)return (Boolean)x;throw bad("Expected bool");}
    private static String asString(Object x){if(x instanceof String)return (String)x;throw bad("Expected str or hex");}
    private static long integer(Object x){if(x instanceof Long)return (Long)x;throw bad("Expected int");}
    private static double number(Object x){if(x instanceof Number)return ((Number)x).doubleValue();throw bad("Expected number");}
    private static double finite(double n){if(!Double.isFinite(n))throw bad("Non-finite arithmetic result");return n;}
    private static boolean equal(Object a,Object b){if(a instanceof Long&&b instanceof Long)return a.equals(b);if(a instanceof Number&&b instanceof Number)return number(a)==number(b);return Objects.equals(a,b);}
    private static Object arithmetic(List<Object> a,int op){Object x=a.get(0),y=a.get(1);if(x instanceof Long&&y instanceof Long&&op!=3){long l=(Long)x,r=(Long)y;switch(op){case 0:return Math.addExact(l,r);case 1:return Math.subtractExact(l,r);case 2:return Math.multiplyExact(l,r);default:return l%r;}}double l=number(x),r=number(y);switch(op){case 0:return finite(l+r);case 1:return finite(l-r);case 2:return finite(l*r);case 3:return finite(l/r);default:return finite(l%r);}}
}
