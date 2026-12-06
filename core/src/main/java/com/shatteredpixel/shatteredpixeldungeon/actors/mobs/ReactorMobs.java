// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ReactorSprites;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Random;
import java.util.*;
/** Reactor enemies reuse Saucer targeting and HardBestiary spawn safety. */
public final class ReactorMobs {
    private ReactorMobs(){}
    public static class ThirdArm extends SaucerMobs.Enemy {
        {spriteClass=ReactorSprites.ThirdArm.class;stats(100,9,15,34,16,6,15,35);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(visibleHero()&&Dungeon.level.adjacent(pos,Dungeon.hero.pos)){for(int i=0;i<3&&Dungeon.hero.isAlive();i++)attack(Dungeon.hero);spend(TICK);return true;}return pursue(true);}
    }
    public static class Atomic extends SaucerMobs.Enemy {
        {spriteClass=ReactorSprites.Atomic.class;stats(100,18,28,30,12,4,15,35);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}return pursue(true);}
        @Override public void move(int step,boolean travelling){int from=pos;super.move(step,travelling);if(pos!=from&&Dungeon.level instanceof ReactorLevel)ReactorLiquids.put(Dungeon.level,from,Terrain.REACTOR_WASTE);}
    }
    public static class Cleaner extends HardMobs.Neutral {
        {spriteClass=ReactorSprites.Cleaner.class;stats(85,0,0,0,15,6,0,35);properties.add(Property.INORGANIC);}
        @Override protected boolean act(){Level l=Dungeon.level;if(paralysed>0||rooted){spend(TICK);return true;}
            // Neutral.act() bypasses Char.act(), so initialize vision before pathfinding.
            refreshVision();
            if(l.map[pos]==Terrain.REACTOR_WASTE)ReactorLiquids.put(l,pos,Terrain.EMPTY_DECO);
            int target=-1,dist=Integer.MAX_VALUE;for(int p=0;p<l.length();p++)if(l.map[p]==Terrain.REACTOR_WASTE&&l.distance(pos,p)<dist){target=p;dist=l.distance(pos,p);}
            if(target<0)for(Mob m:l.mobs)if(m instanceof Atomic&&l.distance(pos,m.pos)<dist){target=m.pos;dist=l.distance(pos,m.pos);}
            int old=pos;if(target>=0){if(getCloser(target)){spend(1f/speed());return moveSprite(old,pos);}spend(TICK);return true;}return wander();}
        @Override public void move(int p,boolean travelling){super.move(p,travelling);if(Dungeon.level.map[pos]==Terrain.REACTOR_WASTE)ReactorLiquids.put(Dungeon.level,pos,Terrain.EMPTY_DECO);}
    }
    public static class Temporal extends SaucerMobs.Enemy {
        {spriteClass=ReactorSprites.Temporal.class;stats(95,16,27,30,18,5,16,35);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}return pursue(true);}
    }
    public static class SlimedSkeleton extends SaucerMobs.Jumper {
        {spriteClass=ReactorSprites.Slimed.class;stats(110,19,29,33,17,6,16,35);}
        @Override public int attackProc(Char enemy,int damage){int result=super.attackProc(enemy,damage);if(result>0)Buff.affect(enemy,Poison.class).set(6f);return result;}
    }
    public static class Survivor extends SaucerMobs.Enemy implements MultiCellBody {
        @Override public void applyInfinityScale(){} // the arena owns the shared HP pool
        @Override public int[] occupied(Level l){return AlienGeometry.square(pos,1,l.width(),l.height());}
        {spriteClass=ReactorSprites.Survivor.class;stats(ReactorLevel.Arena.TOTAL_HP,25,40,36,12,10,35,40);properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
        @Override protected int minimumHealthAfterDamage(){if(Dungeon.level instanceof ReactorLevel.Arena){int stage=((ReactorLevel.Arena)Dungeon.level).stage();if(stage==0)return HT/2;if(stage==1)return 1;}return 0;}
        @Override public void damage(int damage,Object src){super.damage(damage,src);if(isAlive()&&Dungeon.level instanceof ReactorLevel.Arena)((ReactorLevel.Arena)Dungeon.level).balanceParts();}
        @Override public void die(Object cause){super.die(cause);if(Dungeon.level instanceof ReactorLevel.Arena)((ReactorLevel.Arena)Dungeon.level).victory();}
        @Override protected boolean act(){if(!(Dungeon.level instanceof ReactorLevel.Arena)){spend(TICK);return true;}
            ReactorLevel.Arena l=(ReactorLevel.Arena)Dungeon.level;if(!l.locked)l.seal();l.balanceParts();if(!l.parts().isEmpty()&&l.parts().get(0)==this)BossHealthBar.assignBoss(this);
            if(paralysed>0){spend(TICK);return true;}
            if(mode!=0){int attack=mode;mode=0;
                for(int p:pending)if(l.insideMap(p)){
                    if(attack==1){if(ReactorLiquids.put(l,p,Terrain.ELECTROMEN+Random.Int(3))){Char ch=Actor.findChar(p);if(ch!=null)ReactorLiquids.contact(ch);}}
                    else if(HardBestiary.free(l,p,true)){int count=0;for(Mob m:l.mobs)if(m instanceof Atomic||m instanceof Temporal)count++;if(count<20)HardBestiary.add(l,Random.Int(2)==0?new Atomic():new Temporal(),p,true);}
                }
                pending=new int[0];spend(TICK);return true;
            }
            if(l.distance(pos,Dungeon.hero.pos)<=2&&Random.Int(3)==0){attack(Dungeon.hero);spend(TICK);return true;}
            int action=turns++%2;int center=Dungeon.hero.pos;ArrayList<Integer> cells=new ArrayList<>();
            for(int p:AlienGeometry.square(center,action==0?2:4,l.width(),l.height()))if(l.insideMap(p)&&ReactorLiquids.floor(l.map[p])&&l.getTransition(p)==null)cells.add(p);
            Random.shuffle(cells);int count=Math.min(cells.size(),action==0?8:2);int[] targets=new int[count];for(int i=0;i<count;i++)targets[i]=cells.get(i);
            warn(targets,action==0?1:2);spend(2*TICK);return true;
        }
    }
}
