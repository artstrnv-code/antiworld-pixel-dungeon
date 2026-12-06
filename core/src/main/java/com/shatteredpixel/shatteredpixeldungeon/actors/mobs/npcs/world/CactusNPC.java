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

public class CactusNPC extends WorldNPC {
    {spriteClass=WorldNPCSprites.Cactus.class;properties.add(Property.IMMOVABLE);}
    private boolean gifted,scroll;
    public void scrollRead(){scroll=true;}
    @Override protected void talk(Hero hero){
        if(gifted){say("done");return;}
        // Priority is the most specific class condition, then the scroll, then armour.
        if(hero.heroClass==HeroClass.TAINTED_MAGE&&hero.lvl>9){gifted=true;say("mage");give(new WorldGifts.GoldenThorn());}
        else if(scroll){gifted=true;say("scroll");give(new WorldGifts.RandomTeleportWand());}
        else if(hero.belongings.armor()!=null&&hero.belongings.armor().glyph instanceof com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Thorns){gifted=true;say("armor");give(new WorldGifts.SpecialThorn());}
        else {hero.damage(1,this);say("prick");}
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("gifted",gifted);b.put("scroll",scroll);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);gifted=b.getBoolean("gifted");scroll=b.getBoolean("scroll");}
}
