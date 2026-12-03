// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.*;
import static com.shatteredpixel.shatteredpixeldungeon.jpm.JpmArguments.*;

/** Engine-independent form model. A console session owns all handles and callbacks. */
public final class JpmWindowLibrary {
    public enum Kind { BUTTON, LABEL, INPUT }
    public static final class Control {
        public final long id; public final Kind kind;
        private String caption,value="";
        private JpmInterpreter.Deferred action;
        private Control(long id,Kind kind,String caption){this.id=id;this.kind=kind;this.caption=caption;}
        public String caption(){return caption;}
        public String value(){return value;}
        public boolean hasAction(){return action!=null;}
        public JpmInterpreter.Result invoke(){if(action==null)throw new IllegalArgumentException("No button event");return action.invoke();}
        public void input(String text){if(kind!=Kind.INPUT)throw new IllegalArgumentException("Not an input");value=JpmArguments.text(text,1024);}
    }
    public static final class Form {
        public final long id;
        private String title;
        private final List<Control> controls=new ArrayList<>();
        private Form(long id,String title){this.id=id;this.title=title;}
        public String title(){return title;}
        public List<Control> controls(){return Collections.unmodifiableList(controls);}
    }
    private final Map<Long,Form> forms=new LinkedHashMap<>();
    private final Map<Long,Control> controls=new LinkedHashMap<>();
    private long next=1;
    private Form current,shown;
    private boolean visibilityChanged;
    public Form shown(){return shown;}
    public boolean visibilityChanged(){return visibilityChanged;}
    public void beginAction(){visibilityChanged=false;}
    public void select(Form f){if(forms.get(f.id)!=f)throw new IllegalArgumentException("Unknown window");current=f;shown=f;}
    private Form form(Object v){Form f=forms.get((long)integer(v,1,10000));if(f==null)throw new IllegalArgumentException("Unknown window");return f;}
    private Control control(Object v){Control c=controls.get((long)integer(v,1,10000));if(c==null)throw new IllegalArgumentException("Unknown control");return c;}
    private Object create(Kind k,List<Object> a){arity(a,0,2);if(current==null)throw new IllegalArgumentException("No current window");if(current.controls.size()>=32||controls.size()>=128)throw new IllegalArgumentException("Control limit exceeded");String label=a.isEmpty()?k.name():text(a.get(0),96);Control c=new Control(next++,k,label);if(a.size()==2){if(k!=Kind.INPUT)throw new IllegalArgumentException("Only inputs accept an initial value");c.input(text(a.get(1),1024));}current.controls.add(c);controls.put(c.id,c);return c.id;}
    public void register(JpmLibraryRegistry registry){
        Map<String,JpmLibraryRegistry.Method> m=new HashMap<>();
        m.put("create.window",a->{arity(a,0,1);if(forms.size()>=12)throw new IllegalArgumentException("Window limit exceeded");String title=a.isEmpty()?"J+-":text(a.get(0),96);Form f=new Form(next++,title);forms.put(f.id,f);current=f;if(shown==null&&!visibilityChanged)shown=f;return f.id;});
        m.put("create.button",a->create(Kind.BUTTON,a));
        m.put("create.label",a->create(Kind.LABEL,a));
        m.put("create.input",a->create(Kind.INPUT,a));
        m.put("window.select",a->{arity(a,1,1);current=form(a.get(0));return current.id;});
        m.put("window.show",a->{arity(a,0,1);Form f=a.isEmpty()?current:form(a.get(0));if(f==null)throw new IllegalArgumentException("No current window");select(f);visibilityChanged=true;return f.id;});
        m.put("window.close",a->{arity(a,0,0);shown=null;visibilityChanged=true;return true;});
        m.put("window.title",a->{arity(a,2,2);Form f=form(a.get(0));f.title=text(a.get(1),96);return f.id;});
        m.put("control.text",a->{arity(a,2,2);Control c=control(a.get(0));c.caption=text(a.get(1),96);return c.id;});
        m.put("input.get",a->{arity(a,1,1);Control c=control(a.get(0));if(c.kind!=Kind.INPUT)throw new IllegalArgumentException("Not an input");return c.value();});
        m.put("input.set",a->{arity(a,2,2);Control c=control(a.get(0));c.input(text(a.get(1),1024));return c.id;});
        m.put("event.eval",a->{arity(a,2,2);Control c=control(a.get(0));if(c.kind!=Kind.BUTTON||!(a.get(1) instanceof JpmInterpreter.Deferred))throw new IllegalArgumentException("Expected button and callback");c.action=(JpmInterpreter.Deferred)a.get(1);return c.id;});
        registry.registerHash("000a81d0e91b02c06dbe9bf6a9f1c511be53bb19db077d1861f1c8b0aa77aa5e8f74777a96244bb00412c03fb801a94beced95623323be35b5c5d19e055e21ef",m);
    }
}
