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
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
public class OppositionMember extends CommunityMember {
    {spriteClass=WorldNPCSprites.OppositionArt.class;HP=HT=32;defenseSkill=14;}
    @Override protected String faction(){return "opposition";}
    @Override protected boolean stationary(){return !angry;}
    @Override public int attackSkill(Char target){return 24;}
    @Override public int damageRoll(){return Random.NormalIntRange(5,11);}
    @Override protected boolean canAttack(Char victim){return Dungeon.level.distance(pos,victim.pos)<=7&&new Ballistica(pos,victim.pos,Ballistica.MAGIC_BOLT).collisionPos==victim.pos;}
    @Override protected void strike(Char victim){
        int to=victim.pos;
        CommunityVisuals.projectile(this,to,false);
        if(attack(victim)&&victim.isAlive())Buff.affect(victim,Burning.class).reignite(victim);
        if(Dungeon.level.flamable[to])GameScene.add(Blob.seed(to,4,Fire.class));
    }
    public static class Alt extends OppositionMember {{spriteClass=WorldNPCSprites.OppositionAltArt.class;}}
}
