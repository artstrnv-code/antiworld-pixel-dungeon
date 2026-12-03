// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.game.JpmGameAPI;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import java.io.IOException;
import java.util.*;

/** Public console, with fresh VM state per run. Forms retain only their own session. */
public final class WndJpmConsole {
    private WndJpmConsole(){}
    private static String msg(String k){return Messages.get(WndJpmConsole.class,k);}
    public static void open(){
        if(!JpmGameAPI.available()){GameScene.show(new WndMessage(msg("wait")));return;}
        if(Dungeon.debugRun){editor("");return;}
        GameScene.show(new WndOptions("J+-",msg("warning"),msg("continue"),msg("cancel")){
            @Override protected void onSelect(int index){if(index==0)editor("");}
        });
    }
    private static void editor(String source){
        GameScene.show(new WndTextInput("J+-",null,source,JpmInterpreter.MAX_SOURCE,true,msg("run"),msg("cancel")){
            @Override public void onSelect(boolean yes,String text){
                if(!yes)return;
                if(text.contains("core.io.format.in.input")){
                    GameScene.show(new WndTextInput("J+- / IN",msg("inputs"),"",8192,true,msg("run"),msg("cancel")){
                        @Override public void onSelect(boolean ok,String data){if(ok)execute(text,data);else editor(text);}
                    });
                }else execute(text,"");
            }
        });
    }
    private static void execute(String source,String input){
        if(!JpmGameAPI.available()){GameScene.show(new WndMessage(msg("wait")));return;}
        // Persist the no-achievement flag before the first mutation, even for a script that later fails.
        if(!Dungeon.debugRun){Dungeon.debugRun=true;try{Dungeon.saveAll();}catch(IOException ex){Dungeon.debugRun=false;ShatteredPixelDungeon.reportException(ex);GameScene.show(new WndMessage(msg("save_failed")));return;}}
        try{new Session(source,input).run();}catch(RuntimeException ex){GameScene.show(new WndMessage("J+- / ERROR: "+error(ex)));}
    }
    private static String error(RuntimeException ex){String s=ex.getMessage();return s==null?ex.getClass().getSimpleName():s.substring(0,Math.min(256,s.length()));}
    private static final class Session {
        final String source;
        final ArrayDeque<String> values;
        final JpmGameAPI world;
        final JpmWindowLibrary forms=new JpmWindowLibrary();
        final JpmInterpreter interpreter;
        Session(String source,String input){
            this.source=source;values=new ArrayDeque<>(Arrays.asList(input.split("\\r?\\n",-1)));
            world=new JpmGameAPI();JpmLibraryRegistry registry=JpmTestLibrary.create();world.register(registry);forms.register(registry);interpreter=new JpmInterpreter(registry);
        }
        void run(){world.beginAction();forms.beginAction();complete(interpreter.run(source,p->values.pollFirst(),line->{}),null);}
        void openForm(JpmWindowLibrary.Form f){
            if(f==null)return;if(!world.valid()){GameScene.show(new WndMessage(msg("wait")));return;}
            forms.select(f);
            GameScene.show(new WndJpmForm(f,c->{
                if(!world.valid()){GameScene.show(new WndMessage(msg("wait")));return;}
                if(c.kind==JpmWindowLibrary.Kind.INPUT){
                    GameScene.show(new WndTextInput(c.caption(),null,c.value(),1024,false,msg("continue"),msg("cancel")){
                        @Override public void onSelect(boolean yes,String text){if(!world.valid())return;if(yes)c.input(text);openForm(f);}
                    });
                }else if(c.hasAction()){
                    try{world.beginAction();forms.beginAction();complete(c.invoke(),f);}catch(RuntimeException ex){output("ERROR: "+error(ex),f);}
                }
            },msg("close")));
        }
        void complete(JpmInterpreter.Result r,JpmWindowLibrary.Form fallback){
            try{if(world.finish(r.ok()))return;}catch(RuntimeException ex){output("ERROR: "+error(ex),fallback);return;}
            if(!world.valid())return;
            JpmWindowLibrary.Form next=r.ok()?forms.shown():fallback;
            if(r.ok()&&next!=null&&r.output.isEmpty()){openForm(next);return;}
            String result=r.output+(r.ok()?"\nOK ("+r.steps+")":"\nERROR: "+r.error);
            if(r.ok()&&fallback!=null&&forms.visibilityChanged()&&next==null&&r.output.isEmpty())return;
            output(result,next);
        }
        void output(String text,JpmWindowLibrary.Form next){
            GameScene.show(new WndTextInput("J+- / OUT",null,text,JpmInterpreter.MAX_OUTPUT+1024,true,msg("again"),next==null?msg("close"):msg("continue")){
                @Override public void onSelect(boolean yes,String ignored){if(!world.valid())return;if(yes)editor(source);else if(next!=null)openForm(next);}
            });
        }
    }
}
