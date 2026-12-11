// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jdollar;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Typed storage for J$. References point at slots, not at copies of slot values.
 * Java objects are never reflected into: terminal capabilities and public snapshots are explicit. */
final class JDollarMemory {
    static final int MAX_ARRAY=8192, MAX_NAMES=256, MAX_CELLS=65536;
    private static final Object UNSET=new Object();
    private final JDollarRuntime.Context vm;
    private int allocations;
    private final Map<String,TypeDef> builtins=new LinkedHashMap<>();

    interface Ref {
        Object get();
        void set(Object value);
        default void translate(String type){throw bad("reference does not support type conversion");}
    }
    private static IllegalArgumentException bad(String message){return JDollarCompiler.bad(message);}
    private void allocate(){if(++allocations>MAX_CELLS)throw new JDollarRuntime.Abort("memory allocation budget exceeded");}
    JDollarMemory(JDollarRuntime.Context vm){this.vm=vm;}
    final Frame global=new Frame(null,null,null,null);
    Frame frame=global;

    final class Frame {
        final Map<String,Slot> names=new LinkedHashMap<>();
        final Frame parent;
        final Object receiver;
        final Fn function;
        final TypeDef owner;
        Frame(Frame parent,Object receiver,Fn function,TypeDef owner){this.parent=parent;this.receiver=receiver;this.function=function;this.owner=owner;}
        Object accessOwner(){return owner==null?this:owner;}
        Slot find(String name){Slot s=names.get(name);return s!=null?s:parent==null?null:parent.find(name);}
        void put(String name,Slot slot){if(names.size()>=MAX_NAMES||names.putIfAbsent(name,slot)!=null)throw bad("duplicate object or scope limit: "+name);}
    }
    final class Slot implements Ref {
        String type;Object value;final Object owner;final boolean secret;boolean alive=true;
        Slot(String type,Object value,Object owner,boolean secret){allocate();this.type=type;this.value=value;this.owner=owner;this.secret=secret;}
        void check(){if(!alive)throw bad("reference points to released memory");if(secret&&owner!=frame.accessOwner())throw bad("private object");}
        @Override public Object get(){check();if(value==UNSET)throw bad("uninitialized object");if(type.equals("raw"))return Long.parseLong((String)value,2);return value;}
        @Override public void set(Object v){check();value=typed(type,v);}
        @Override public void translate(String target){check();Object result=convert(target,get());type=target;value=result;}
    }
    private static final class Property implements Ref {
        final Supplier<Object> getter;final Consumer<Object> setter;
        Property(Supplier<Object> getter,Consumer<Object> setter){this.getter=getter;this.setter=setter;}
        @Override public Object get(){return getter.get();}
        @Override public void set(Object v){if(setter==null)throw bad("read-only property");setter.accept(v);}
    }
    private Ref readOnly(Supplier<Object> getter){return new Property(getter,null);}
    private Ref property(Supplier<Object> getter,Consumer<Object> setter){return new Property(getter,setter);}
    /** Re-check parent privacy/lifetime on every access, including through a leaked link. */
    private Ref guarded(Ref parent,Ref child){return new Ref(){
        private void check(){parent.get();}
        public Object get(){check();return child.get();}
        public void set(Object value){check();child.set(value);}
        public void translate(String type){check();child.translate(type);}
    };}
    final class ArrayValue {
        final String elementType;final List<Slot> values=new ArrayList<>();
        ArrayValue(String elementType){this.elementType=elementType;}
        void resize(int n){while(values.size()>n)values.remove(values.size()-1).alive=false;while(values.size()<n)values.add(new Slot(elementType,initial(elementType),null,false));}
        Ref at(int i){if(i<0||i>=values.size())throw bad("array index out of bounds: "+i);return values.get(i);}
        public String toString(){return elementType+"Array("+values.size()+")";}
    }
    static final class Instruction {
        final String code;
        final JDollarMemory.Frame scope;
        Instruction(String code,JDollarMemory.Frame scope){this.code=code;this.scope=scope;}
        public String toString(){return "instruction";}
    }
    static final class Argument {
        final String name,type;
        Argument(String name,String type){this.name=name;this.type=type;}
    }
    final class Fn {
        final String name;final boolean secret;final ArrayValue instructions=new ArrayValue("instruction");
        List<Argument> arguments=new ArrayList<>();
        Fn(String name,boolean secret){this.name=name;this.secret=secret;}
        String signature(){List<String> parts=new ArrayList<>();for(Argument a:arguments)parts.add(a.name+" "+a.type);return parts.isEmpty()?"void":String.join(", ",parts);}
        void arguments(Object value){
            String spec=text(value).trim();List<Argument> a=new ArrayList<>();Set<String> names=new HashSet<>();
            if(!spec.equals("void"))for(String part:spec.split(",",-1)){
                String[] tokens=part.trim().split("\\s+");if(tokens.length!=2||!tokens[0].matches(JDollarCompiler.ID)||JDollarCompiler.RESERVED.contains(tokens[0])||vm.environment.reserved(tokens[0])||!names.add(tokens[0]))throw bad("invalid function argument: "+part);
                validateType(tokens[1]);a.add(new Argument(tokens[0],tokens[1]));
            }
            if(a.size()>64)throw bad("argument limit");arguments=a;
        }
        public String toString(){return "fn "+name;}
    }
    final class Field {
        final String name,type;final boolean secret;final TypeDef owner;final Object initial;
        Field(String name,String type,boolean secret,TypeDef owner,Object initial){this.name=name;this.type=type;this.secret=secret;this.owner=owner;this.initial=initial;}
        public String toString(){return name+" "+type+(secret?" | private":"");}
    }
    final class TypeDef {
        final String name;final boolean builtin;final List<TypeDef> parents;
        final List<Field> fields=new ArrayList<>();final List<Fn> methods=new ArrayList<>();
        TypeDef(String name,boolean builtin,List<TypeDef> parents){this.name=name;this.builtin=builtin;this.parents=parents;}
        List<TypeDef> order(){LinkedHashSet<TypeDef> seen=new LinkedHashSet<>();walk(this,seen);return new ArrayList<>(seen);}
        private void walk(TypeDef d,Set<TypeDef> seen){if(!seen.add(d))return;for(TypeDef p:d.parents)walk(p,seen);}
        Field field(String name){for(TypeDef t:order())for(Field f:t.fields)if(f!=null&&f.name.equals(name))return f;return null;}
        public String toString(){return "class "+name;}
    }
    final class Instance {
        final TypeDef type;final Map<String,Slot> fields=new LinkedHashMap<>();
        Instance(TypeDef type){this.type=type;}
        Ref field(String name){
            Field f=type.field(name);if(f==null)throw bad("unknown field: "+name);
            Slot s=fields.get(name);
            if(s==null){Object v=f.initial==UNSET?initial(f.type):f.initial;s=new Slot(f.type,v,f.owner,f.secret);fields.put(name,s);}
            return s;
        }
        public String toString(){return type.name+" instance";}
    }

    private static boolean arrayType(String t){return JDollarCompiler.isArrayType(t);}
    private static String elementType(String type){String s=type.substring(0,type.length()-5);switch(s){case "Int":return "int";case "Float":return "float";case "Bool":return "bool";case "Str":case "String":return "str";case "Link":return "link";case "Object":return "object";case "Instruction":return "instruction";default:return s;}}
    private boolean builtinType(String type){return JDollarCompiler.PRIMITIVES.contains(type)||JDollarCompiler.RESERVED.contains(type)||vm.environment.reserved(type);}
    private TypeDef typeDef(String name){
        if(builtinType(name)||arrayType(name)&&isValidType(elementType(name)))return builtins.computeIfAbsent(name,n->new TypeDef(n,true,Collections.emptyList()));
        Slot s=frame.find(name);if(s!=null&&s.get() instanceof TypeDef)return (TypeDef)s.get();throw bad("unknown class: "+name);
    }
    private boolean isValidType(String type){try{validateType(type);return true;}catch(IllegalArgumentException ex){return false;}}
    private void validateType(String type){
        if(JDollarCompiler.PRIMITIVES.contains(type))return;
        if(arrayType(type)){validateType(elementType(type));return;}
        Slot slot=frame.find(type);if(slot!=null&&slot.get() instanceof TypeDef)return;throw bad("unknown type: "+type);
    }
    private Object initial(String type){
        if(arrayType(type))return new ArrayValue(elementType(type));
        switch(type){case "int":return 0L;case "float":return 0d;case "bool":return false;case "str":return "";case "raw":return "0";case "object":case "link":case "instruction":case "fn":case "class":return UNSET;default:return new Instance(typeDef(type));}
    }
    void create(String spec,String name){
        String[] parts=spec.split("\\|",-1);String type=parts[0].trim();validateType(type);
        boolean secret=false;List<TypeDef> parents=new ArrayList<>();
        for(int i=1;i<parts.length;i++){
            String p=parts[i].trim();if(p.equals("private")){if(secret)throw bad("duplicate private modifier");secret=true;}
            else{if(!type.equals("class"))throw bad("only classes inherit");TypeDef parent=typeDef(p);if(parents.contains(parent))throw bad("duplicate parent class");parents.add(parent);}
        }
        Object value;
        if(type.equals("class"))value=new TypeDef(name,false,parents);
        else if(type.equals("fn"))value=new Fn(name,secret);
        else if(arrayType(type)||!JDollarCompiler.PRIMITIVES.contains(type))value=initial(type);
        else value=UNSET;
        frame.put(name,new Slot(type,value,frame.accessOwner(),secret));
    }
    private Object typed(String type,Object value){
        validateType(type);
        switch(type){
            case "int":if(value instanceof Long)return value;break;
            case "float":if(value instanceof Number)return finite(((Number)value).doubleValue());break;
            case "str":if(value instanceof String)return value;break;
            case "bool":if(value instanceof Boolean)return value;break;
            case "raw":String r=String.valueOf(value);if(r.matches("[01]{1,63}"))return r;break;
            case "object":return value;
            case "link":if(value instanceof Ref)return value;break;
            case "instruction":if(value instanceof Instruction)return value;break;
            case "fn":if(value instanceof Fn)return value;break;
            case "class":if(value instanceof TypeDef)return value;break;
            default:
                if(arrayType(type)){if(value instanceof ArrayValue&&((ArrayValue)value).elementType.equals(elementType(type)))return value;}
                else if(value instanceof Instance&&((Instance)value).type.order().contains(typeDef(type)))return value;
        }
        throw bad("expected "+type);
    }
    private Object convert(String target,Object value){
        validateType(target);
        try{
            switch(target){
                case "str":return String.valueOf(value);
                case "int":if(value instanceof Long)return value;if(value instanceof Number){double d=((Number)value).doubleValue();if(!Double.isFinite(d)||d<Long.MIN_VALUE||d>=0x1p63||d!=Math.rint(d))throw bad("lossy int conversion");return (long)d;}if(value instanceof Boolean)return (Boolean)value?1L:0L;return Long.parseLong(text(value));
                case "float":return value instanceof Number?finite(((Number)value).doubleValue()):finite(Double.parseDouble(text(value)));
                case "bool":if(value instanceof Boolean)return value;if(value instanceof Long){long l=(Long)value;if(l==0||l==1)return l==1;}if("true".equals(value)||"false".equals(value))return Boolean.parseBoolean((String)value);throw bad("invalid bool conversion");
                case "raw":if(value instanceof Long&&((Long)value)>=0)return Long.toBinaryString((Long)value);return typed(target,value);
                default:return typed(target,value);
            }
        }catch(NumberFormatException ex){throw bad("cannot translate to "+target);}
    }
    static String text(Object v){if(!(v instanceof String))throw bad("expected str");return (String)v;}
    static long integer(Object v){if(!(v instanceof Long))throw bad("expected int");return (Long)v;}
    static boolean bool(Object v){if(!(v instanceof Boolean))throw bad("expected bool");return (Boolean)v;}
    private static double finite(double v){if(!Double.isFinite(v))throw bad("non-finite number");return v;}
    private static int size(Object v){long n=integer(v);if(n<0||n>MAX_ARRAY)throw bad("size out of range");return (int)n;}
    private int index(String token){if(token.matches("[0-9]+")){try{return Integer.parseInt(token);}catch(NumberFormatException ex){throw bad("index out of range");}}long n=integer(resolve(token).get());if(n<0||n>Integer.MAX_VALUE)throw bad("index out of range");return (int)n;}
    private Slot named(String name){Slot slot=frame.find(name);if(slot==null)throw bad("unknown object: "+name);return slot;}
    Ref link(String name){Object value=named(name).get();if(!(value instanceof Ref))throw bad("expected link: "+name);return (Ref)value;}
    void createLink(Ref target,String name){frame.put(name,new Slot("link",target,frame.accessOwner(),false));}

    /** Resolve an lvalue, including meta-properties used to construct classes and functions. */
    Ref resolve(String path){
        if(path.startsWith("length.")){
            Ref base=resolve(path.substring(7));Object value=base.get();if(!(value instanceof ArrayValue))throw bad("length requires array");ArrayValue a=(ArrayValue)value;
            return guarded(base,property(()->(long)a.values.size(),v->a.resize(size(v))));
        }
        for(String key:List.of("instructions","fields","methods")){
            if(path.startsWith(key+".count`")){
                Ref base=resolve(path.substring(key.length()+7));Object value=base.get();
                if(key.equals("instructions")){Fn fn=fn(value);return guarded(base,property(()->(long)fn.instructions.values.size(),v->fn.instructions.resize(size(v))));}
                TypeDef t=userClass(value);List<?> l=key.equals("fields")?t.fields:t.methods;
                return guarded(base,property(()->(long)l.size(),v->resize(l,size(v))));
            }
            if(path.startsWith(key+".")){
                String tail=path.substring(key.length()+1);int tick=tail.indexOf('`');if(tick<0)throw bad("index required for "+key);
                Ref base=resolve(tail.substring(0,tick));Object value=base.get();int i=index(tail.substring(tick+1));
                if(key.equals("instructions"))return guarded(base,fn(value).instructions.at(i));
                TypeDef t=userClass(value);
                if(key.equals("fields")){
                    range(t.fields,i);return guarded(base,property(()->{Field f=t.fields.get(i);if(f==null)throw bad("uninitialized field");checkPrivate(f.secret,t);return f.toString();},v->setField(t,i,v)));
                }
                range(t.methods,i);return guarded(base,property(()->{Fn f=t.methods.get(i);if(f==null)throw bad("uninitialized method");checkPrivate(f.secret,t);return f;},v->{Fn f=fn(v);for(int j=0;j<t.methods.size();j++)if(j!=i&&t.methods.get(j)!=null&&t.methods.get(j).name.equals(f.name))throw bad("duplicate method: "+f.name);t.methods.set(i,f);}));
            }
        }
        if(path.startsWith("arguments.")){Ref base=resolve(path.substring(10));Fn fn=fn(base.get());return guarded(base,property(fn::signature,fn::arguments));}
        int pos=0;Ref ref;
        if(path.startsWith("[")){
            int close=path.indexOf("]::");if(close<0)throw bad("invalid component property");String object=path.substring(1,close);int start=close+3;pos=boundary(path,start);String name=path.substring(start,pos);
            if(!vm.environment.hasProperty(object,name)&&!(object.equals("tools")&&name.equals("Exception")))throw bad("unknown component property: "+object+"."+name);
            ref=readOnly(()->object.equals("tools")&&name.equals("Exception")?vm.exception:vm.environment.get(object,name));
        }else{
            pos=boundary(path,0);String name=path.substring(0,pos);
            if(name.startsWith("lnk&"))ref=link(name.substring(4));
            else if(name.equals("self")){if(frame.receiver==null)throw bad("self outside method");Object receiver=frame.receiver;ref=readOnly(()->receiver);}
            else ref=named(name);
        }
        while(pos<path.length()){
            char separator=path.charAt(pos++);int end=boundary(path,pos);String token=path.substring(pos,end);if(token.isEmpty())throw bad("empty path component");
            Ref base=ref;Object v=base.get();
            if(separator=='`'){
                int i=index(token);
                if(v instanceof ArrayValue)ref=guarded(base,((ArrayValue)v).at(i));
                else if(v instanceof List){List<?> l=(List<?>)v;range(l,i);ref=guarded(base,readOnly(()->l.get(i)));}
                else throw bad("not an array");
            }else if(separator=='.'){
                if(v instanceof Instance)ref=guarded(base,((Instance)v).field(token));
                else if(v instanceof Map){Map<?,?> map=(Map<?,?>)v;if(!map.containsKey(token))throw bad("unknown snapshot property: "+token);ref=guarded(base,readOnly(()->map.get(token)));}
                else if(v instanceof JDollarEnvironment.PublicValue){JDollarEnvironment.PublicValue publicValue=(JDollarEnvironment.PublicValue)v;ref=guarded(base,readOnly(()->publicValue.property(token)));}
                else if(token.equals("length")&&v instanceof ArrayValue){ArrayValue a=(ArrayValue)v;ref=guarded(base,property(()->(long)a.values.size(),x->a.resize(size(x))));}
                else if(token.equals("length")&&v instanceof List)ref=guarded(base,readOnly(()->(long)((List<?>)v).size()));
                else throw bad("unknown member: "+token);
            }else throw bad("invalid member separator");
            pos=end;
        }
        return ref;
    }
    private static int boundary(String s,int start){int i=start;while(i<s.length()&&s.charAt(i)!='.'&&s.charAt(i)!='`')i++;return i;}
    private static void range(List<?> list,int i){if(i<0||i>=list.size())throw bad("index out of bounds: "+i);}
    private static <T> void resize(List<T> list,int n){while(list.size()>n)list.remove(list.size()-1);while(list.size()<n)list.add(null);}
    private void checkPrivate(boolean secret,TypeDef owner){if(secret&&frame.owner!=owner)throw bad("private class member");}
    private void setField(TypeDef t,int i,Object v){
        String spec=text(v);String[] parts=spec.split("\\|",-1);String[] decl=parts[0].trim().split("\\s+");
        if(decl.length!=2||!decl[0].matches(JDollarCompiler.ID))throw bad("field expects name type");validateType(decl[1]);
        boolean secret=parts.length==2&&parts[1].trim().equals("private");if(parts.length>1&&!secret)throw bad("invalid field modifier");
        for(int j=0;j<t.fields.size();j++)if(j!=i&&t.fields.get(j)!=null&&t.fields.get(j).name.equals(decl[0]))throw bad("duplicate field: "+decl[0]);
        t.fields.set(i,new Field(decl[0],decl[1],secret,t,UNSET));
    }
    private Fn fn(Object v){if(!(v instanceof Fn))throw bad("expected fn");return (Fn)v;}
    private TypeDef userClass(Object v){if(!(v instanceof TypeDef)||((TypeDef)v).builtin)throw bad("expected mutable user class");return (TypeDef)v;}

    Object invoke(String receiver,String method,List<Object> args){
        if(method.equals("return.code")){
            if(args.size()!=1||frame.function==null||!receiver.equals(frame.function.name))throw bad("return outside matching fn");
            throw new JDollarRuntime.ReturnSignal(args.get(0));
        }
        if(receiver.equals("super")){
            if(frame.receiver==null||frame.owner==null)throw bad("super outside class method");return dispatch(frame.receiver,method,args,frame.owner);
        }
        if(receiver.equals("tools")&&(method.equals("while")||method.equals("std!while")))return vm.runLoop(args);
        if(vm.environment.hasMethod(receiver,method))return vm.environment.call(receiver,method,args);
        if(receiver.equals("tools")&&method.equals("std!pause"))throw bad("pause requires the portable terminal");
        if(method.endsWith("!")&&vm.environment.hasMethod(receiver,method.substring(0,method.length()-1)))return vm.environment.call(receiver,method.substring(0,method.length()-1),args);
        Object obj=receiver.equals("self")?frame.receiver:receiver.startsWith("link&")?link(receiver.substring(5)).get():named(receiver).get();
        if(method.equals("call!"))return callable(obj,args);
        return dispatch(obj,method,args,null);
    }
    Object callable(Object value,List<Object> args){
        if(value instanceof Fn)return callFn((Fn)value,null,null,args);
        if(value instanceof Instruction){if(!args.isEmpty())throw bad("instruction takes no arguments");return vm.runInstruction((Instruction)value);}
        throw bad("object is not callable");
    }
    private Object dispatch(Object receiver,String method,List<Object> args,TypeDef after){
        TypeDef type=receiver instanceof Instance?((Instance)receiver).type:receiver instanceof TypeDef?(TypeDef)receiver:null;
        if(type==null)throw bad("object has no method: "+method);
        String plain=method.startsWith("std!")?method.substring(4):method.endsWith("!")?method.substring(0,method.length()-1):method;
        boolean enabled=after==null;
        for(TypeDef t:type.order()){
            if(!enabled){if(t==after)enabled=true;continue;}
            for(Fn fn:t.methods)if(fn!=null&&fn.name.equals(plain)){checkPrivate(fn.secret,t);return callFn(fn,receiver,t,args);}
            if(t.builtin){
                if(t.name.equals("tools")&&plain.equals("while"))return vm.runLoop(args);
                if(vm.environment.hasMethod(t.name,method))return vm.environment.call(t.name,method,args);
                if(vm.environment.hasMethod(t.name,plain))return vm.environment.call(t.name,plain,args);
            }
        }
        throw bad("unknown method: "+type.name+"."+method);
    }
    private Object callFn(Fn fn,Object receiver,TypeDef owner,List<Object> values){
        if(values.size()!=fn.arguments.size())throw bad("expected "+fn.arguments.size()+" arguments");
        Frame old=frame;Frame local=new Frame(global,receiver,fn,owner);frame=local;
        try{
            for(int i=0;i<values.size();i++){Argument a=fn.arguments.get(i);local.put(a.name,new Slot(a.type,typed(a.type,values.get(i)),local.accessOwner(),false));}
            // Fetch the current slot at each instruction: code may modify subsequent instructions.
            for(int i=0;i<fn.instructions.values.size();i++){
                vm.tick();Object v=fn.instructions.at(i).get();if(!(v instanceof Instruction))throw bad("uninitialized instruction");vm.runInstruction((Instruction)v);
            }
            return null;
        }catch(JDollarRuntime.ReturnSignal signal){return signal.value;}
        finally{frame=old;}
    }
}
