// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import java.util.*;
import java.util.regex.*;

/** Small, closed grammar. No user text is copied into executable J+- identifiers. */
public final class JDollarCompiler {
    public static final int MAX_SOURCE=12000;
    private static final String ID="[A-Za-z_][A-Za-z0-9_]{0,31}";
    private final Map<String,String> types=new LinkedHashMap<>();
    private final List<String> code=new ArrayList<>();
    private List<String> lines;
    private int cursor;
    private final JDollarEnvironment environment;
    private JDollarCompiler(JDollarEnvironment environment){this.environment=Objects.requireNonNull(environment);}
    private static IllegalArgumentException bad(String message){return new IllegalArgumentException(message);}
    private static Matcher match(String regex,String s){Matcher m=Pattern.compile(regex).matcher(s);return m.matches()?m:null;}
    public static String compile(String source){return compile(source,JDollarEnvironment.alien(()->{}));}
    public static String compile(String source,JDollarEnvironment environment){return new JDollarCompiler(environment).program(source);}
    private String program(String source){
        if(source==null||source.length()>MAX_SOURCE)throw bad("source limit");
        lines=split(source);if(lines.size()==1){String alias=environment.alias(lines.get(0));if(alias!=null)return alias+"()";}
        block(false,0);if(code.isEmpty())throw bad("empty program");
        StringBuilder emitted=new StringBuilder();for(String ins:code){if(emitted.length()>0&&emitted.charAt(emitted.length()-1)!='|')emitted.append(';');emitted.append(ins);}String result=emitted.toString();if(result.length()>32768)throw bad("compiled source limit");return result;
    }
    private void block(boolean nested,int depth){
        if(depth>12)throw bad("block nesting limit");
        while(cursor<lines.size()){
            String s=lines.get(cursor++);Matcher m;
            if(s.startsWith("$inliner$"))throw bad("$inliner$ was removed from the current J$ standard for security reasons");
            if(s.equals("end")){if(!nested)throw bad("unexpected end");return;}
            if((m=match("\\[tools]::std!while \\[(bigger|smaller|equal|different)]\\s+&("+ID+"),\\s*&("+ID+"):",s))!=null){
                String op=Map.of("bigger","bigger","smaller","smaller","equal","==","different","!=").get(m.group(1));
                String cond="logic {core.lgc."+op+"("+read(m.group(2))+","+read(m.group(3))+")}";
                if(cursor>=lines.size()||!lines.get(cursor++).equals("begin"))throw bad("expected begin");
                int start=code.size();code.add(cond);code.add("");block(true,depth+1);
                int back=code.size();code.add(jump(start-back));code.set(start+1,"? |> ::: "+jump(code.size()-start-1));
                // The condition must retain its value for the conditional instruction.
                code.set(start,code.get(start)+"|");continue;
            }
            if((m=match("\\[create]::obj(?:!by|\\.)\\[(int|raw)]\\s*,\\s*("+ID+")",s))!=null){
                String name=m.group(2);if(nested)throw bad("declare objects outside loops");
                if((Set.of("io","read","set","create","math","tools").contains(name)||environment.reserved(name))||types.putIfAbsent(name,m.group(1))!=null||types.size()>128)throw bad("reserved or duplicate object");
                code.add("core.memory.var.init.name("+name+")");continue;
            }
            if((m=match("\\[set]::("+ID+")\\s*=>\\s*(.+)",s))!=null){
                String name=m.group(1),type=type(name),value=m.group(2);if(type.equals("raw")){
                    if(!value.matches("[01]{1,63}"))throw bad("raw expects 1–63 binary digits");
                    code.add("core.memory.var.set.str."+name+"(\""+value+"\")");
                }else code.add("core.memory.var.set.int."+name+"("+expr(value,0)+")");continue;
            }
            if((m=match("\\[io]::println([.!])\\((.*)\\)",s))!=null){
                code.add((m.group(1).equals("!")?"core.world.jdollar.print.md":"core.io.format.out.print")+"("+expr(m.group(2),0)+")");continue;
            }
            if((m=match("\\[("+ID+")]::("+ID+")!\\((.*)\\)",s))!=null){
                String target=environment.resolve(m.group(1),m.group(2));if(target==null)throw bad("unknown component method");
                String args=m.group(3).trim();List<String> values=new ArrayList<>();if(!args.isEmpty())for(String arg:splitArgs(args))values.add(expr(arg,0));
                code.add(target+"("+String.join(",",values)+")");continue;
            }
            if((m=match("\\[read]::("+ID+")",s))!=null){code.add("core.io.format.out.print("+read(m.group(1))+")");continue;}
            throw bad("unsupported instruction "+cursor+": "+s);
        }
        if(nested)throw bad("missing end");
    }
    private String type(String name){String t=types.get(name);if(t==null)throw bad("unknown object: "+name);return t;}
    private String read(String name){return type(name).equals("raw")?"core.world.jdollar.raw.read("+name+")":name;}
    private String expr(String source,int depth){
        if(depth>16)throw bad("expression nesting limit");String s=source.trim();Matcher m;
        if(s.matches("-?[0-9]{1,19}")){Long.parseLong(s);return s;}
        if(s.matches("\"(?:[^\"\\\\\\r\\n]|\\\\[nt\"\\\\])*\""))return s;
        if((m=match("\\[read]::("+ID+")",s))!=null)return read(m.group(1));
        if((m=match("\\[math]::(add|sub|mul|div|mod)\\s+(.+)",s))!=null){
            String op=Map.of("add","summa","sub","subtract","mul","multiply","div","divide","mod","modulo").get(m.group(1));
            // Prefix binary form, optionally parenthesized to disambiguate nested expressions.
            String args=m.group(2).trim();if(args.startsWith("(")&&args.endsWith(")"))args=args.substring(1,args.length()-1);
            List<String> a=splitArgs(args);if(a.size()!=2)throw bad("math expects two arguments");
            return "core.math.base."+op+"("+expr(a.get(0),depth+1)+","+expr(a.get(1),depth+1)+")";
        }
        throw bad("unsupported expression: "+s);
    }
    private static List<String> splitArgs(String s){List<String> out=new ArrayList<>();boolean q=false,e=false;int d=0,start=0;for(int i=0;i<s.length();i++){char c=s.charAt(i);if(q){if(e)e=false;else if(c=='\\')e=true;else if(c=='"')q=false;continue;}if(c=='"')q=true;else if(c=='(')d++;else if(c==')')d--;else if(c==','&&d==0){out.add(s.substring(start,i));start=i+1;}}out.add(s.substring(start));return out;}
    private static String jump(int n){if(n==0)throw bad("zero jump");return "|"+String.valueOf(n>0?'>':'<').repeat(Math.abs(n));}
    private static List<String> split(String s){
        List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false,e=false,comment=false;int d=0;
        for(int i=0;i<s.length();i++){char c=s.charAt(i);if(comment){if(c!='\n'&&c!='\r')continue;comment=false;}
            if(q){if(c=='\n'||c=='\r')throw bad("newline in string");b.append(c);if(e)e=false;else if(c=='\\')e=true;else if(c=='"')q=false;continue;}
            if(c=='#'){comment=true;continue;}if(c=='"')q=true;else if(c=='(')d++;else if(c==')'&&--d<0)throw bad("unbalanced parentheses");
            if(d==0&&(c==';'||c=='\n'||c=='\r')){flush(out,b);}else b.append(c);
        }
        if(q||d!=0)throw bad("unclosed string or parentheses");flush(out,b);return out;
    }
    private static void flush(List<String> out,StringBuilder b){String s=b.toString().trim();if(!s.isEmpty())out.add(s);b.setLength(0);}
}
