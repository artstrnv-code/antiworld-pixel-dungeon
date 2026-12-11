// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Non-combat NPC. Bumping into a tourist opens their dialogue. */
public class Tourist extends WorldNPC {
    public int community, line;
    {spriteClass=WorldNPCSprites.TouristArt.class;state=PASSIVE;properties.add(Property.IMMOVABLE);}
    @Override protected void talk(Hero hero){say("line"+Math.floorMod(line,5));}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("community",community);b.put("line",line);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);community=b.getInt("community");line=b.getInt("line");}
    public static class Alt extends Tourist {{spriteClass=WorldNPCSprites.TouristAltArt.class;}}
    public static class Leader extends Tourist {
        {spriteClass=WorldNPCSprites.TouristLeaderArt.class;}
        @Override protected void talk(Hero h){options("question","no",()->say("answer"));}
    }
}
