// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.HardRules;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.bosses.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RatCityContent;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.RatDream;
import com.shatteredpixel.shatteredpixeldungeon.levels.RatCityBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Six-action boss. Pending jump and cooldown are saved; no regional completion mark. */
public class Multirat extends Mob {
    public static final int HEALTH=150, SUMMON_CAP=8;
    private int actionIndex, cooldown=2, leapTarget=-1;
    private boolean started, defeated;
    {spriteClass=MultiratSprite.class;HP=HT=HEALTH;defenseSkill=13;EXP=20;maxLvl=20;
        properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
    @Override public int damageRoll(){return Random.NormalIntRange(5,10);}
    @Override public int attackSkill(Char target){return 18;}
    @Override public int drRoll(){return super.drRoll()+Random.NormalIntRange(3,6);}
    @Override public void notice(){super.notice();startFight();}
    private void startFight(){
        if(!started&&Dungeon.level instanceof RatCityBossLevel){started=true;BossHealthBar.assignBoss(this);Dungeon.level.seal();yell(Messages.get(this,"notice"));}
    }
    @Override public void damage(int dmg,Object src){
        if(defeated)return;startFight();int before=HP;super.damage(src instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.NuclearWand?dmg:com.shatteredpixel.shatteredpixeldungeon.levels.GehennaRules.bossDamage(dmg,35),src);
        LockedFloor lock=Dungeon.hero.buff(LockedFloor.class);if(lock!=null)lock.addTime(Math.max(0,before-HP)*1.5f);
    }
    private boolean valid(int p){return Dungeon.level.insideMap(p)&&Dungeon.level.passable[p]&&!Dungeon.level.pit[p]&&!Dungeon.level.solid[p];}
    private boolean line(Char target){return new Ballistica(pos,target.pos,Ballistica.MAGIC_BOLT).collisionPos==target.pos;}
    private MultiratSprite art(){return sprite instanceof MultiratSprite?(MultiratSprite)sprite:null;}
    private boolean animate(String type,int target,Runnable effect){
        if(art()!=null&&sprite.visible){art().special(type,target,()->{effect.run();next();});return false;}
        effect.run();return true;
    }
    @Override protected boolean act(){
        if(paralysed>0){if(leapTarget>=0)GameScene.targetedCell(leapTarget,2f);return super.act();}
        if(leapTarget>=0)return resolveLeap();
        if(started&&Dungeon.hero.isAlive()&&state==HUNTING){
            if(invisible>0){spend(TICK);return true;}
            if(cooldown>0)cooldown--;
            else if(Dungeon.hero.invisible<=0){
                // Rotate through skills; skip infeasible moves. No random repeat-lock.
                for(int i=0;i<5;i++){
                    int action=actionIndex++%5;
                    switch(action){
                        case 0: cooldown=2;return animate("vanish",pos,()->{Buff.affect(this,Invisibility.class,3f);spend(TICK);});
                        case 1: if(line(Dungeon.hero)){cooldown=2;return magic(Dungeon.hero);}break;
                        case 2: {RicochetPath.Shot shot=RicochetPath.find(Dungeon.level.width(),Dungeon.level.height(),Dungeon.level.solid,pos,Dungeon.hero.pos);
                            if(shot!=null){cooldown=2;return bow(shot);}break;}
                        case 3: {int p=Dungeon.hero.pos;if(valid(p)&&p!=pos){cooldown=2;return warnLeap(p);}break;}
                        case 4: if(minions()<SUMMON_CAP){cooldown=3;return animate("summon",Dungeon.hero.pos,()->{summon();spend(TICK);});}break;
                    }
                }
            }
        }
        return super.act();
    }
    private boolean magic(Char target){return animate("magic",target.pos,()->{
        if(sprite!=null&&sprite.visible)MagicMissile.boltFromChar(sprite.parent,MagicMissile.MAGIC_MISSILE,sprite,target.pos,null);
        if(target.isAlive()&&line(target)&&hit(this,target,true))hurt(target,Random.NormalIntRange(3,6),new RatMage.MagicBolt());
        spend(TICK);
    });}
    private static class Arrow extends Item {{image=ItemSpriteSheet.SPIRIT_ARROW;}}
    private boolean bow(RicochetPath.Shot shot){return animate("bow",shot.cells[0],()->{
        int bounce=shot.cells[shot.bounce],impact=shot.cells[shot.cells.length-1];Char victim=null;
        int impactIndex=shot.cells.length-1;
        for(int i=0;i<shot.cells.length;i++){
            int p=shot.cells[i];if(Dungeon.level.solid[p]){impactIndex=i;impact=p;break;}
            Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){victim=ch;impactIndex=i;impact=p;break;}
        }
        if(sprite!=null&&sprite.visible&&sprite.parent!=null){
            final int end=impact;
            if(impactIndex<=shot.bounce){((MissileSprite)sprite.parent.recycle(MissileSprite.class)).reset(sprite,end,new Arrow(),()->{});}
            else ((MissileSprite)sprite.parent.recycle(MissileSprite.class)).reset(sprite,bounce,new Arrow(),()->{
                if(sprite.parent!=null)((MissileSprite)sprite.parent.recycle(MissileSprite.class)).reset(bounce,end,new Arrow(),()->{});
            });
        }
        if(victim!=null)attack(victim,0.7f,0f,1f);spend(TICK);
    });}
    private boolean warnLeap(int p){
        leapTarget=p;float delay=TelegraphedAttack.warningTime(Dungeon.hero.cooldown());
        GameScene.targetedCell(p,delay);GLog.w(Messages.get(this,"leap_warn"));Dungeon.hero.interrupt();
        return animate("prepare",p,()->spendConstant(delay));
    }
    private boolean resolveLeap(){
        int p=leapTarget;leapTarget=-1;
        synchronized(TargetedCell.cells){TargetedCell marker=TargetedCell.cells.get(p);if(marker!=null)marker.time=Actor.now()-1;}
        if(!valid(p)){spend(TICK);return true;}
        Char victim=Actor.findChar(p);if(victim!=null&&victim!=this)hurt(victim,Random.NormalIntRange(8,12),this);
        // Never occupy a living character's square. Land on a nearest valid free neighbour instead.
        if(Actor.findChar(p)!=null&&Actor.findChar(p)!=this){
            int alt=-1;for(int d:PathFinder.NEIGHBOURS8)if(valid(p+d)&&Actor.findChar(p+d)==null){alt=p+d;break;}p=alt;
        }
        if(p<0||p==pos){spend(TICK);return true;}
        final int dest=p,from=pos;
        if(art()!=null&&(sprite.visible||Dungeon.level.heroFOV[dest])){
            art().leap(from,dest,()->{move(dest,false);sprite.place(dest);art().special("land",dest,()->{spend(TICK);next();});});return false;
        }
        move(dest,false);if(sprite!=null)sprite.place(dest);spend(TICK);return true;
    }
    private void hurt(Char target,int dmg,Object src){target.damage(dmg,src);if(target==Dungeon.hero&&!target.isAlive())Dungeon.fail(this);}
    private int minions(){int n=0;for(Mob m:Dungeon.level.mobs)if(m instanceof SwarmRat||m instanceof SwarmAlbino||m instanceof SwarmMage||m instanceof SwarmArcher)n++;return n;}
    private void summon(){
        ArrayList<Integer> cells=new ArrayList<>();
        for(int p=0;p<Dungeon.level.length();p++)if(valid(p)&&Dungeon.level.distance(pos,p)<=5&&Actor.findChar(p)==null&&Dungeon.level.getTransition(p)==null)cells.add(p);
        Random.shuffle(cells);int n=Math.min(Math.min(cells.size(),SUMMON_CAP-minions()),Random.IntRange(3,5));
        for(int i=0;i<n;i++){Rat m=DifficultyAPI.hard()&&Random.Int(3)==0?(Random.Int(2)==0?new SwarmMage():new SwarmArcher()):(Random.Int(5)==0?new SwarmAlbino():new SwarmRat());m.pos=cells.get(i);m.state=m.HUNTING;GameScene.add(m);}
    }
    public static class SwarmMage extends RatMage {{EXP=0;loot=null;lootChance=0;properties.add(Property.BOSS_MINION);}}
    public static class SwarmArcher extends RatArcher {{EXP=0;loot=null;lootChance=0;properties.add(Property.BOSS_MINION);}}
    public static class SwarmRat extends Rat {{EXP=0;loot=null;lootChance=0;properties.add(Property.BOSS_MINION);}}
    public static class SwarmAlbino extends Albino {{EXP=0;loot=null;lootChance=0;properties.add(Property.BOSS_MINION);}}
    @Override public void die(Object cause){
        if(defeated)return;defeated=true;super.die(cause);
        if(!(Dungeon.level instanceof RatCityBossLevel))return;
        Dungeon.level.unseal();GameScene.bossSlain();Dungeon.level.drop(new RatDream(),pos).sprite.drop();
        RouteGame.bossDefeated(RatCityContent.BOSS);
        for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m instanceof SwarmRat||m instanceof SwarmAlbino||m instanceof SwarmMage||m instanceof SwarmArcher)m.die(cause);
        if(DifficultyAPI.hard()){java.util.ArrayList<Integer> cells=DifficultyAPI.freeCells(pos,8);for(int i=0;i<Math.min(HardRules.RAT_DEATH_SWARM,cells.size());i++)DifficultyAPI.spawn(new SwarmRat(),cells.get(i));}
    }
    @Override public void updateSpriteState(){super.updateSpriteState();if(started&&!defeated)BossHealthBar.assignBoss(this);if(leapTarget>=0)GameScene.targetedCell(leapTarget,Math.max(1f,cooldown()));}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("skill_index",actionIndex);b.put("skill_cd",cooldown);b.put("jump_cell",leapTarget);b.put("started",started);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);actionIndex=b.getInt("skill_index");cooldown=b.getInt("skill_cd");leapTarget=b.contains("jump_cell")?b.getInt("jump_cell"):-1;started=b.getBoolean("started");}
}
