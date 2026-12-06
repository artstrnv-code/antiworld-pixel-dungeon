// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/** Common interaction, single-use rewards and movement for friendly world residents. */
public abstract class WorldNPC extends NPC {
    { state = WANDERING; }
    @Override public boolean reset(){return true;}
    @Override public boolean isInvulnerable(Class effect){return true;}
    @Override public void damage(int amount,Object source){} // quest actors cannot be killed by stray AoE
    @Override public void die(Object source){} // departures use leave(), not a combat kill
    @Override public boolean interact(Char other){
        if(other!=Dungeon.hero)return false;
        Game.runOnRenderThread(()->{if(Dungeon.level!=null&&Dungeon.level.mobs.contains(this)){
            Bestiary.setSeen(getClass()); talk(Dungeon.hero);
        }});return true;
    }
    protected abstract void talk(Hero hero);
    protected boolean yieldTo(Char hero){return super.interact(hero);}
    protected void say(String key,Object... args){GameScene.show(new WndQuest(this,Messages.get(this,key,args)));}
    protected void options(String key,String option,Runnable action){
        GameScene.show(new WndOptions(name(),Messages.get(this,key),Messages.get(this,option)){
            @Override protected void onSelect(int index){if(index==0)action.run();}
        });
    }
    protected void give(Item item){if(item==null)return;item.identify();if(!item.collect())Dungeon.level.drop(item,Dungeon.hero.pos);}
    protected void coins(int quantity){WorldPopulation.rewardGold(quantity);GLog.p(Messages.get(WorldNPC.class,"coins",quantity));}
    protected void leave(boolean smoke){
        CharSprite old=sprite;
        destroy();
        if(old!=null)Game.runOnRenderThread(()->{if(smoke&&old.parent!=null)old.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.SMOKE),12);old.killAndErase();});
    }
    protected boolean stepToward(int target){if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);int from=pos;if(target>=0&&getCloser(target)&&pos!=from){spend(1f/speed());moveSprite(from,pos);return true;}return false;}
    protected boolean seen(){return Dungeon.level.heroFOV!=null&&Dungeon.level.heroFOV[pos];}
    protected void observeNPC(){if(seen())Bestiary.setSeen(getClass());}
    @Override protected boolean act(){observeNPC();spend(TICK);return true;}
}
