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

public class KindDemon extends WorldNPC {
    {spriteClass=WorldNPCSprites.Demon.class;properties.add(Property.IMMOVABLE);}
    public boolean finale;
    @Override protected void talk(Hero hero){
        if(finale){switch(WorldPopulation.joeOutcome()){
            case 1:say("survived");give(new WorldGifts.DemonicSurfboard());break;
            case 2:say("killed");WorldPopulation.empowerYog();break;
            default:say("accident");give(new WorldGifts.JoeCap());break;
        }WorldPopulation.finishJoe();leave(true);}
        else {if(WorldPopulation.markJoe())say("first");else say("waiting");}
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("finale",finale);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);finale=b.getBoolean("finale");}
}
