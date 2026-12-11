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
/** Flying hunter. Flock membership and the migration phase survive level saves. */
public class Harpy extends CommunityMember {
    public boolean migrating;
    {spriteClass=WorldNPCSprites.HarpyArt.class;HP=HT=38;defenseSkill=14;flying=true;baseSpeed=2f;}
    @Override protected String faction(){return "harpy";}
    @Override public int attackSkill(Char target){return 22;}
    @Override public int damageRoll(){return Random.NormalIntRange(8,15);}
    @Override protected boolean canAttack(Char victim){return Dungeon.level.distance(pos,victim.pos)<=6&&new Ballistica(pos,victim.pos,Ballistica.PROJECTILE).collisionPos==victim.pos;}
    @Override protected void strike(Char victim){CommunityVisuals.projectile(this,victim.pos,true);attack(victim);}
    @Override protected boolean act(){
        observeMember();refreshVision();if(WorldMigrationManager.hostile(community)&&!angry)defend(Dungeon.hero,true);
        if(paralysed>0){spend(TICK);return true;}
        Char t=threat();if(t!=null){if(fight(t))return true;spend(TICK);return true;}
        Level l=Dungeon.level;Piranha fish=null;int dist=Integer.MAX_VALUE;
        for(Mob m:l.mobs)if(m instanceof Piranha&&m.isAlive()&&l.distance(pos,m.pos)<dist){fish=(Piranha)m;dist=l.distance(pos,m.pos);}
        if(fish!=null){migrating=false;if(fight(fish)||roam())return true;spend(TICK);return true;}
        LevelTransition up=WorldMigrationManager.up(l);
        if(up==null||l.locked){spend(TICK);return true;}
        // Everyone approaches the same staircase before the first individual leaves.
        migrating=true;
        if(pos==up.cell()&&WorldMigrationManager.ready(this,up.cell())){WorldMigrationManager.depart(this,up);return true;}
        if(pos!=up.cell()){
            int target=up.cell();
            if(Actor.findChar(target)!=null){int best=-1,dd=Integer.MAX_VALUE;for(int n:PathFinder.NEIGHBOURS8){int c=target+n;if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&Actor.findChar(c)==null&&l.distance(pos,c)<dd){best=c;dd=l.distance(pos,c);}}target=best;}
            if(step(target))return true;
        }
        spend(TICK);return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("migrating",migrating);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);migrating=b.getBoolean("migrating");}
}
