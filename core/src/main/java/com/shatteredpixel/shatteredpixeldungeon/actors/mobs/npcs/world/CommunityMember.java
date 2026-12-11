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
/** Neutral by default. A community is not an ally faction and never seeks arbitrary mobs. */
public abstract class CommunityMember extends NPC {
    public int community;
    protected int defender = -1, destination = -1;
    protected boolean angry;
    { state = WANDERING; EXP = 0; }
    protected abstract String faction();
    protected boolean stationary(){return false;}
    @Override public boolean reset(){return true;}
    @Override public boolean interact(Char other){
        if(other==Dungeon.hero&&!angry){final Level level=Dungeon.level;com.watabou.noosa.Game.runOnRenderThread(()->{if(Dungeon.level==level&&level.mobs.contains(this)&&!angry)talk();});return true;}
        return super.interact(other);
    }
    protected void talk(){GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest(this,Messages.get(this,"greeting")));}
    protected void observeMember(){if(Dungeon.level.heroFOV[pos])Bestiary.setSeen(getClass());}
    protected CommunityRoom home(){return CommunityAPI.roomById(Dungeon.level,community);}
    public void defend(Char attacker,boolean hero){
        if(hero){angry=true;alignment=Alignment.ENEMY;defender=Dungeon.hero.id();}
        else if(!angry&&attacker!=null&&attacker!=this){defender=attacker.id();}
    }
    @Override public void damage(int dmg,Object src){
        if(dmg>0)CommunityAPI.attacked(this,src);
        super.damage(dmg,src==null?this:src);
    }
    protected Char threat(){
        if(angry)return Dungeon.hero;
        Actor a=Actor.findById(defender);
        if(a instanceof Char&&((Char)a).isAlive()&&a!=this)return (Char)a;
        defender=-1;return null;
    }
    protected boolean step(int cell){
        if(cell<0||cell==pos)return false;
        int from=pos;
        if(getCloser(cell)&&pos!=from){spend(1f/speed());moveSprite(from,pos);return true;}
        return false;
    }
    protected void refreshVision(){
        if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];
        Dungeon.level.updateFieldOfView(this,fieldOfView);
    }
    protected boolean fight(Char victim){
        if(victim==null||!victim.isAlive())return false;
        if(canAttack(victim)&&victim.invisible<=0&&!isCharmedBy(victim)){strike(victim);spend(attackDelay());return true;}
        return step(victim.pos);
    }
    protected void strike(Char victim){attack(victim);}
    protected boolean roam(){
        if(stationary())return false;
        CommunityRoom room=home();
        if(destination<0||destination==pos)destination=room==null?CommunityAPI.roamCell(Dungeon.level,pos):room.freeCell(Dungeon.level);
        if(step(destination))return true;destination=-1;return false;
    }
    @Override protected boolean act(){
        observeMember();refreshVision();
        if(paralysed>0){spend(TICK);return true;}
        if(fight(threat())||roam())return true;
        spend(TICK);return true;
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("community",community);b.put("defender",defender);b.put("destination",destination);b.put("angry",angry);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);community=b.getInt("community");defender=b.getInt("defender");destination=b.getInt("destination");angry=b.getBoolean("angry");alignment=angry?Alignment.ENEMY:Alignment.NEUTRAL;}
}
