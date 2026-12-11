// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
/** Counts successfully consumed upright arcana in this room, including repeated cards. */
public class SleepyGnome extends WorldNPC implements RoomItemEvents.Listener {
    private int arcana;
    {spriteClass=WorldNPCSprites.SleepyGnomeArt.class;properties.add(Property.IMMOVABLE);}
    @Override public boolean heroShouldInteract(){return true;}
    @Override public boolean isImmune(Class effect){return true;}
    @Override protected void talk(Hero hero){} // sleeping, no response or dialogue
    @Override public void itemUsed(Hero hero,Item item){
        if(!(item instanceof TarotCard)||!((TarotCard)item).upright())return;
        if(++arcana>=PopulationIIIRules.ARCANA_REQUIRED){CharmingGremlin gremlin=new CharmingGremlin();gremlin.pos=pos;leave(true);GameScene.add(gremlin);}
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("wp3_arcana",arcana);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);arcana=b.getInt("wp3_arcana");}
}
