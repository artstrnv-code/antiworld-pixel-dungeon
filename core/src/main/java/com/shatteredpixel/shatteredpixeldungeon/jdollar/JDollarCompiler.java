// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import java.util.*;
import java.util.regex.*;

/** J$ front end. Every emitted instruction is a J+- call to a scoped runtime operation. */
public final class JDollarCompiler {
    // Size guards are deliberately generous; execution still has a per-turn budget.
    public static final int MAX_SOURCE=128*1024;
    public static final int MAX_COMPILED_SOURCE=com.shatteredpixel.shatteredpixeldungeon.jpm.JpmInterpreter.MAX_HOST_SOURCE;
    static final String ID="[A-Za-z_][A-Za-z0-9_-]{0,63}";
    static final String PREFIX="core.world.jdollar.vm.";
    static final Set<String> RESERVED=Set.of("io","read","set","create","math","tools","self","super");
    static final Set<String> PRIMITIVES=Set.of("int","float","str","bool","raw","fn","class","instruction","link","object");
    private final JDollarEnvironment environment;
    private final Set<String> classes=new HashSet<>();
    private final List<String> lines;
    private int cursor;

    private JDollarCompiler(String source,JDollarEnvironment environment){
        this.environment=Objects.requireNonNull(environment);
        if(source==null||source.length()>MAX_SOURCE)throw bad("source limit");
        lines=split(source);
        // Recognize forward class names for instructions stored in a function. Runtime still
        // requires a class to exist before creating an instance or deriving another class.
        for(String s:lines){Matcher m=match("\\[create]::obj!by\\(class(?:\\s*\\|[^)]*)?\\)\\s*,\\s*("+ID+")",s);if(m!=null)classes.add(m.group(1));}
    }
    static IllegalArgumentException bad(String message){return new IllegalArgumentException(message);}
    private static Matcher match(String regex,String s){Matcher m=Pattern.compile(regex,Pattern.DOTALL).matcher(s);return m.matches()?m:null;}
    public static String compile(String source){return compile(source,JDollarEnvironment.alien(()->{}));}
    public static String compile(String source,JDollarEnvironment environment){return new JDollarCompiler(source,environment).program();}
    private String program(){
        if(lines.size()==1){String[] alias=environment.alias(lines.get(0));if(alias!=null)return call("invoke",quote(alias[0]),quote(alias[1]));}
        String result=block(false,0);
        if(result.isEmpty())throw bad("empty program");
        if(result.length()>MAX_COMPILED_SOURCE)throw bad("compiled source limit");return result;
    }
    private String block(boolean nested,int depth){
        if(depth>12)throw bad("block nesting limit");
        List<String> out=new ArrayList<>();Set<String> ifMarks=new HashSet<>();
        while(cursor<lines.size()){
            String s=lines.get(cursor++);Matcher m;
            if(s.equals("end")){if(!nested)throw bad("unexpected end");return String.join(";",out);}
            if(s.startsWith("$inliner$"))throw bad("$inliner$ was removed from the current J$ standard for security reasons");
            if((m=match("\\[("+ID+")]::std!while\\s+\\[(\\w+)]\\s+(.+):",s))!=null){
                String condition=condition(m.group(2),m.group(3));String body=body(depth);
                out.add(call("loop",quote(m.group(1)),quote(condition),quote(body)));continue;
            }
            if((m=match("\\[tools]::std!if`mark<([^<>\\r\\n]+)>\\s+\\[(\\w+)]\\s+(.+):",s))!=null){
                String mark=mark(m.group(1));if(!ifMarks.add(mark))throw bad("duplicate if mark: "+mark);
                out.add(call("ifblock",quote(mark),condition(m.group(2),m.group(3)),quote(body(depth))));continue;
            }
            if((m=match("\\[tools]::std!else`mark<([^<>\\r\\n]+)>:",s))!=null){
                String mark=mark(m.group(1));if(!ifMarks.remove(mark))throw bad("else without matching if: "+mark);
                out.add(call("elseblock",quote(mark),quote(body(depth))));continue;
            }
            if((m=match("\\[tools]::(?:std|Std)!try`mark<([^<>\\r\\n]+)>:",s))!=null){
                String mark=mark(m.group(1)),attempt=body(depth),handler="",cleanup="";boolean hasCatch=false,hasFinally=false;
                if(cursor<lines.size()&&(m=match("\\[tools]::(?:std|Std)!catch`mark<([^<>\\r\\n]+)>:",lines.get(cursor)))!=null){
                    if(!mark.equals(mark(m.group(1))))throw bad("catch mark mismatch");cursor++;handler=body(depth);hasCatch=true;
                }
                if(cursor<lines.size()&&(m=match("\\[tools]::(?:std|Std)!finally`mark<([^<>\\r\\n]+)>:",lines.get(cursor)))!=null){
                    if(!mark.equals(mark(m.group(1))))throw bad("finally mark mismatch");cursor++;cleanup=body(depth);hasFinally=true;
                }
                if(!hasCatch&&!hasFinally)throw bad("try needs catch or finally");
                out.add(call("tryblock",quote(attempt),Boolean.toString(hasCatch),quote(handler),quote(cleanup)));continue;
            }
            out.add(statement(s,depth));
        }
        if(nested)throw bad("missing end");return String.join(";",out);
    }
    private String body(int depth){if(cursor>=lines.size()||!lines.get(cursor++).equals("begin"))throw bad("expected begin");return block(true,depth+1);}
    private String condition(String op,String args){
        if(!Set.of("bigger","smaller","equal","different","unequal","biggerEqual","smallerEqual").contains(op))throw bad("unknown comparison: "+op);
        List<String> a=splitArgs(args,',');if(a.size()!=2)throw bad("comparison expects two operands");return call("compare",quote(op),expr(a.get(0),0),expr(a.get(1),0));
    }
    private String statement(String s,int depth){Matcher m;
        if((m=match("\\[create]::obj(?:!by|\\.)\\[([^]]+)]\\s*,\\s*("+ID+")",s))!=null || (m=match("\\[create]::obj!by\\(([^)]+)\\)\\s*,\\s*("+ID+")",s))!=null){
            String name=m.group(2),spec=m.group(1).trim(),type=spec.split("\\|",-1)[0].trim();
            if(RESERVED.contains(name)||environment.reserved(name))throw bad("reserved object: "+name);
            if(!PRIMITIVES.contains(type)&&!isArrayType(type)&&!classes.contains(type))throw bad("unknown type: "+type);
            for(String part:spec.split("\\|",-1))if(!part.trim().matches(ID))throw bad("invalid type modifier");
            return call("create",quote(spec),quote(name));
        }
        if((m=match("\\[create]::link!for\\((.*)\\)\\s*,\\s*("+ID+")",s))!=null){String name=m.group(2);if(RESERVED.contains(name)||environment.reserved(name))throw bad("reserved link: "+name);return call("link",ref(m.group(1)),quote(name));}
        if((m=match("\\[set]::(.+?)\\s*=>\\s*(.+)",s))!=null){
            String target=m.group(1).trim(),value=m.group(2).trim();
            if(RESERVED.contains(target)||environment.reserved(target))throw bad("reserved target");
            String v;
            if(target.startsWith("arguments."))v=quote(value);
            else if(target.startsWith("fields.")&&!target.startsWith("fields.count`")&&value.matches(ID+"\\s+"+ID+"(?:\\s*\\|\\s*private)?"))v=quote(value);
            else v=expr(value,depth+1);
            return call("set",ref(target),v);
        }
        if((m=match("\\[tools]::translate!\\(("+ID+")\\)\\s*,\\s*(.+)",s))!=null)return call("translate",quote(m.group(1)),ref(m.group(2)));
        if((m=match("\\[io]::println([.!])\\((.*)\\)",s))!=null)return call("print",Boolean.toString(m.group(1).equals("!")),expr(m.group(2),0));
        if((m=match("\\[read]::(.+)",s))!=null)return call("print","false",call("get",ref(m.group(1))));
        return expr(s,depth+1);
    }
    static boolean isArrayType(String type){return type.matches(ID)&&type.endsWith("Array")&&type.length()>5;}
    private String expr(String source,int depth){
        if(depth>20)throw bad("expression nesting limit");String s=source.trim();Matcher m;
        if(s.matches("[01]{20,63}"))return quote(s);
        if(s.matches("[-+]?[0-9]{1,19}")){Long.parseLong(s);return s;}
        if(s.matches("[-+]?(?:[0-9]+\\.[0-9]*|[0-9]*\\.[0-9]+)"))return s;
        if(s.matches("\"(?:[^\"\\\\\\r\\n]|\\\\[nt\"\\\\])*\""))return s;
        if(s.equals("true")||s.equals("false"))return s;
        if(s.equals("null"))return call("nil");
        if(s.startsWith("{")&&s.endsWith("}")){
            JDollarCompiler sub=new JDollarCompiler(s.substring(1,s.length()-1),environment);sub.classes.addAll(classes);
            return call("instruction",quote(sub.block(false,depth+1)));
        }
        if((m=match("\\[read]::(.+)",s))!=null)return call("get",ref(m.group(1)));
        if((m=match("\\[math]::(add|sub|mul|div|mod)\\s+(.+)",s))!=null){
            String op=Map.of("add","summa","sub","subtract","mul","multiply","div","divide","mod","modulo").get(m.group(1));String a=m.group(2).trim();if(a.startsWith("(")&&a.endsWith(")"))a=a.substring(1,a.length()-1);
            List<String> args=splitArgs(a,',');if(args.size()!=2)throw bad("math expects two operands");return "core.math.base."+op+"("+expr(args.get(0),depth+1)+","+expr(args.get(1),depth+1)+")";
        }
        if((m=match("\\[hero]::use!FromInventory`("+ID+")\\((.*)\\)",s))!=null){
            String selector=m.group(2).trim();String arg=selector.matches(ID)?quote(selector):expr(selector,depth+1);
            return call("invoke",quote("hero"),quote("use!FromInventory"),quote(m.group(1)),arg);
        }
        if((m=match("\\[hero]::move!to\\((.*)\\)",s))!=null){List<String> a=splitArgs(m.group(1),'|');if(a.size()!=2)throw bad("move!to expects X | Y");return call("invoke",quote("hero"),quote("move!to"),expr(a.get(0),depth+1),expr(a.get(1),depth+1));}
        if((m=match("\\[([^]\\r\\n]+)]::([A-Za-z_][A-Za-z0-9_!.]*)\\((.*)\\)",s))!=null){
            String receiver=m.group(1),method=m.group(2);if(!receiver.matches(ID)&&!receiver.matches("link&"+ID))throw bad("invalid receiver");
            List<String> a=new ArrayList<>();a.add(quote(receiver));a.add(quote(method));
            for(String part:splitArgs(m.group(3),','))a.add(expr(part,depth+1));return call("invoke",a.toArray(new String[0]));
        }
        if((m=match("super\\(\\)\\.([A-Za-z_][A-Za-z0-9_!.]*)\\((.*)\\)",s))!=null){List<String>a=new ArrayList<>();a.add(quote("super"));a.add(quote(m.group(1)));for(String part:splitArgs(m.group(2),','))a.add(expr(part,depth+1));return call("invoke",a.toArray(new String[0]));}
        if(s.startsWith("link&"))return call("linkvalue",quote(s.substring(5)));
        if(s.startsWith("&"))s=s.substring(1);
        return call("get",ref(s));
    }
    private String ref(String source){String s=source.trim();
        // Paths are data, never executable JVM or J+- identifiers. Index operands may be names or literals.
        String member="(?:\\."+ID+"|`(?:[0-9]+|(?:lnk&)?"+ID+"))*";
        if(!s.matches("(?:lnk&)?"+ID+member)&&!s.matches("\\["+ID+"]::"+ID+member))throw bad("invalid reference: "+s);
        if(s.startsWith("core."))throw bad("unsupported expression: "+s);
        return call("ref",quote(s));
    }
    private static String mark(String s){String m=s.trim();if(m.isEmpty()||m.length()>80)throw bad("invalid mark");return m;}
    static String call(String op,String...args){return PREFIX+op+"("+String.join(",",args)+")";}
    static String quote(String s){return "\""+s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\n").replace("\t","\\t")+"\"";}
    static List<String> splitArgs(String source,char delimiter){return tokenize(source,delimiter,false);}
    private static List<String> split(String source){return tokenize(source,';',true);}
    private static List<String> tokenize(String source,char delimiter,boolean lines){
        List<String> out=new ArrayList<>();StringBuilder b=new StringBuilder();boolean q=false,e=false,comment=false,blockComment=false;int paren=0,braces=0;
        for(int i=0;i<source.length();i++){
            char c=source.charAt(i);
            if(blockComment){
                if(c=='-'&&i+1<source.length()&&source.charAt(i+1)=='-'){blockComment=false;i++;b.append(' ');}
                else if((c=='\n'||c=='\r')&&paren==0&&braces==0)flush(out,b,false);
                continue;
            }
            if(comment){if(c!='\n'&&c!='\r')continue;comment=false;}
            if(q){if(c=='\n'||c=='\r')throw bad("newline in string");b.append(c);if(e)e=false;else if(c=='\\')e=true;else if(c=='"')q=false;continue;}
            if(lines&&(c=='#'||c=='%')){comment=true;continue;}
            if(lines&&c=='-'&&i+1<source.length()&&source.charAt(i+1)=='-'){blockComment=true;i++;b.append(' ');continue;}
            if(c=='"')q=true;else if(c=='(')paren++;else if(c==')')paren--;else if(c=='{')braces++;else if(c=='}')braces--;
            if(paren<0||braces<0)throw bad("unbalanced delimiter");
            if(paren==0&&braces==0&&(c==delimiter||(lines&&(c=='\n'||c=='\r')))){flush(out,b,!lines);}else b.append(c);
        }
        if(blockComment)throw bad("unclosed block comment");
        if(q||paren!=0||braces!=0)throw bad("unclosed string or delimiter");
        if(b.length()>0)flush(out,b,!lines);else if(!lines&&!source.trim().isEmpty())throw bad("empty argument");return out;
    }
    private static void flush(List<String> out,StringBuilder b,boolean strict){String s=b.toString().trim();if(!s.isEmpty())out.add(s);else if(strict)throw bad("empty argument");b.setLength(0);}
}
