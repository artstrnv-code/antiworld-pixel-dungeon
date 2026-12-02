package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BarberBoss;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.CatacombContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

/** Terminal arena. Only the backward stair exists, and it closes for combat. */
public class BarberBossLevel extends CatacombLevel {
    private boolean endingPending, endingShown;
    @Override protected boolean build(){feeling=Feeling.NONE;setSize(51,51);Painter.fill(this,2,2,width()-4,height()-4,Terrain.EMPTY);stairs(width()/2+(height()-4)*width(),-1);return true;}
    @Override protected void createMobs(){if(endingPending||mobs.stream().anyMatch(m->m instanceof BarberBoss))return;BarberBoss b=new BarberBoss();b.pos=width()/2+height()/2*width();mobs.add(b);}
    @Override protected void createItems(){itemsToSpawn.clear();}
    @Override public boolean activateTransition(Hero hero,LevelTransition transition){return !locked&&!endingPending&&super.activateTransition(hero,transition);}
    public void complete(){if(!RouteGame.bossDefeated(CatacombContent.BOSS))return;endingPending=true;GameScene.bossSlain();showEnding();}
    /** A saved pending ending is also resumed on scene recreation. */
    public void showEnding(){if(!endingPending||endingShown)return;endingShown=true;Game.runOnRenderThread(()->{
        if(Dungeon.level!=this||!Dungeon.hero.isAlive()){endingShown=false;return;}
        GameScene.show(new WndMessage(Messages.get(BarberBoss.class,"end1")+"\n\n"+Messages.get(BarberBoss.class,"end2")+"\n\n"+Messages.get(BarberBoss.class,"end3")){
            @Override public void hide(){super.hide();endingShown=false;com.shatteredpixel.shatteredpixeldungeon.content.VoidRouteAPI.endingChoice(()->RouteGame.finish(CatacombContent.ENDING,BarberBoss.class),()->endingPending=false);}
        });
    });}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("barber_ending",endingPending);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);endingPending=b.getBoolean("barber_ending");}
}
