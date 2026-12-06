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

public class LostBoy extends WorldNPC {
    {spriteClass=WorldNPCSprites.Boy.class;}
    private int mode; // 0 waiting, 1 escort, 2 helped, 3 disappointed
    private boolean announcement;
    public boolean following(){return mode==1;}
    public void escape(boolean helped){mode=helped?2:3;announcement=true;}
    @Override public boolean interact(Char c){if(mode==1&&c==Dungeon.hero)return yieldTo(c);return super.interact(c);}
    @Override protected void talk(Hero hero){
        if(mode==0)options("first","reply",()->{say("lost");mode=1;});
        else if(mode>=2)say(mode==2?"thanks":"wrong");
    }
    @Override protected boolean act(){observeNPC();
        if(announcement){announcement=false;Game.runOnRenderThread(()->say(mode==2?"thanks":"wrong"));spend(TICK);return true;}
        if(mode==1){if(!Dungeon.level.adjacent(pos,Dungeon.hero.pos)&&stepToward(Dungeon.hero.pos))return true;}
        else if(mode>=2){if(!seen()||pos==Dungeon.level.entrance()){leave(false);return true;}if(stepToward(Dungeon.level.entrance()))return true;}
        spend(TICK);return true;
    }
    @Override public float speed(){return mode>=2?3f:1.25f;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("boy_mode",mode);b.put("boy_announcement",announcement);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);mode=b.getInt("boy_mode");announcement=b.getBoolean("boy_announcement");}
}
