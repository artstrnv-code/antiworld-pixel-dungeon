// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AlienMobs;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienContent;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmInterpreter;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.Game;
import com.watabou.noosa.ui.Component;
import java.util.*;
/** Terminal with read-only compiler inspection. It never opens the public cheat console. */
public final class WndJDollar {
    private WndJDollar(){}
    public static void open(AlienMobs.Terminal t) {
        final Level level = Dungeon.level;
        // NPC.interact runs on the actor thread. Construct the entire window on
        // the render thread, not just the GameScene.show call.
        Game.runOnRenderThread(() -> {
            if (!(Game.scene() instanceof GameScene) || Game.switchingScene()
                    || level == null || Dungeon.level != level
                    || Dungeon.hero == null || !Dungeon.hero.isAlive()
                    || !level.mobs.contains(t)) {
                return;
            }
            editor(t, level, "");
        });
    }
    private static void editor(AlienMobs.Terminal t,Level l,String source){
        GameScene.show(new WndTextInput("J$ / TERMINAL",com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(WndJDollar.class,"hint"),source,JDollarCompiler.MAX_SOURCE,true,"RUN","CLOSE"){
            @Override public void onSelect(boolean yes,String text){if(!yes||Dungeon.level!=l)return;execute(t,l,text);}
        });
    }
    private static void execute(AlienMobs.Terminal t,Level l,String source){
        List<String> lines=new ArrayList<>();List<Boolean> md=new ArrayList<>();String compiled="";
        try{compiled=JDollarCompiler.compile(source);JpmInterpreter.Result r=JDollarRuntime.run(source,()->{AlienContent.open(l,t);lines.add("[OK] aliendoor.open");md.add(false);},s->{lines.add(s);md.add(true);},s->{lines.add(s);md.add(false);});lines.add(r.ok()?"[OK] "+r.steps+" instructions":"[ERROR] "+r.error);md.add(false);}catch(RuntimeException ex){lines.add("[ERROR] "+ex.getMessage());md.add(false);}
        final String output=compiled;GameScene.show(new Window(){
            {int w=PixelScene.landscape()?210:130,h=PixelScene.landscape()?120:160;resize(w,h);ScrollPane scroll=new ScrollPane(new Component());add(scroll);float y=0;
                // SPD supports **highlight** natively; literal mode disables highlighting.
                for(int i=0;i<lines.size();i++){RenderedTextBlock text=PixelScene.renderTextBlock(6);text.setHightlighting(md.get(i));text.text(lines.get(i),w-4);text.setPos(1,y);scroll.content().add(text);y=text.bottom()+3;}
                scroll.content().setSize(w,y);scroll.setRect(0,0,w,h-20);
                RedButton back=new RedButton("EDIT"){@Override protected void onClick(){hide();editor(t,l,source);}};back.setRect(0,h-18,w/2-1,18);add(back);
                RedButton view=new RedButton("J+-"){@Override protected void onClick(){GameScene.show(new WndTextInput("J+- / COMPILED",com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(WndJDollar.class,"compiled"),output,32768,true,"OK","CLOSE"));}};view.setRect(w/2,h-18,w/2,18);add(view);
            }
        });
    }
}
