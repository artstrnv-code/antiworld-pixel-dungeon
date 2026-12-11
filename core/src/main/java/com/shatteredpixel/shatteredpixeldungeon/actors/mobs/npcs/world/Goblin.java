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
public class Goblin extends CommunityMember {
    { spriteClass=WorldNPCSprites.GoblinArt.class; HP=HT=32; defenseSkill=12; }
    @Override protected String faction(){return "goblin";}
    @Override public int attackSkill(Char target){return 18+Dungeon.scalingDepth();}
    @Override public int damageRoll(){return Random.NormalIntRange(5+Dungeon.scalingDepth()/2,10+Dungeon.scalingDepth());}
    @Override public int drRoll(){return Random.IntRange(1,4+Dungeon.scalingDepth()/3);}
    @Override protected void talk(){super.talk();}
}
