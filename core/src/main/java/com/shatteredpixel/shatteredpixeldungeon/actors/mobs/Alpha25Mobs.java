// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.Alpha25Sprite;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.*;
/** Hard-mode regional mobs. All pending attacks and one-shot states are saved. */
public final class Alpha25Mobs {
    private Alpha25Mobs(){}
    public static class RatGuardsman extends HardMobs.Base {
        private boolean lastStand;private int shield;
        {spriteClass=Alpha25Sprite.RatGuardsman.class;stats(36,4,9,14,7,7,5,12);baseSpeed=.6f;}
        @Override public boolean isAlive(){return super.isAlive()||shield>0;}
        @Override public void damage(int dmg,Object src){if(dmg>=0&&shield>0){shield=Math.max(0,shield-dmg);if(shield==0)super.die(src);return;}if(!lastStand&&HP>0&&dmg>0){shield=10;super.damage(dmg,src);if(HP>0){shield=0;}else{lastStand=true;}}else super.damage(dmg,src);}
        @Override protected boolean act(){if(shield>0){shield=Math.max(0,shield-2);if(shield==0){super.die(this);return true;}}return super.act();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("stand",lastStand);b.put("shield",shield);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);lastStand=b.getBoolean("stand");shield=b.getInt("shield");}
    }
    public static class PaintedRat extends HardMobs.Base {
        {spriteClass=Alpha25Sprite.PaintedRat.class;stats(20,3,7,15,8,2,5,12);}
        @Override protected boolean canAttack(Char c){return super.canAttack(c)||ray(c,6);}
        @Override protected boolean doAttack(Char c){
            if(Dungeon.level.adjacent(pos,c.pos))return super.doAttack(c);
            if(sprite!=null&&sprite.parent!=null&&(sprite.visible||c.sprite.visible)){
                sprite.attack(c.pos,()->{sprite.idle();((com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite)sprite.parent.recycle(com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite.class)).reset(sprite,c.pos,new Dart(),()->{shoot(c);next();});});return false;
            }
            shoot(c);return true;
        }
        private void shoot(Char c){if(c.isAlive())attack(c);Invisibility.dispel(this);spend(attackDelay());}
    }
    public static class GnomeMiner extends HardMobs.Base {
        {spriteClass=Alpha25Sprite.GnomeMiner.class;stats(42,6,13,20,13,4,7,19);alignment=Alignment.NEUTRAL;state=PASSIVE;}
        @Override protected boolean act(){if(alignment==Alignment.ENEMY)return super.act();if(paralysed==0&&!rooted&&++turns%4==0){Level l=Dungeon.level;ArrayList<Integer> walls=new ArrayList<>();for(int d:PathFinder.NEIGHBOURS4){int c=pos+d;if(l.insideMap(c)&&l.map[c]==Terrain.WALL&&l.insideMap(c+d)&&l.passable[c+d]&&l.getTransition(c)==null&&!(l instanceof RegularLevel&&((RegularLevel)l).room(c+d) instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom)&&!(l instanceof RegularLevel&&((RegularLevel)l).room(c+d) instanceof com.shatteredpixel.shatteredpixeldungeon.levels.rooms.secret.SecretRoom))walls.add(c);}if(!walls.isEmpty()){int c=Random.element(walls);Level.set(c,Terrain.EMPTY,l);GameScene.updateMap(c);Dungeon.observe();spend(TICK);return true;}}return wander();}
        @Override public void damage(int n,Object src){if(n>0){alignment=Alignment.ENEMY;state=HUNTING;aggro(Dungeon.hero);}super.damage(n,src);}
        @Override public void beckon(int c){if(alignment==Alignment.ENEMY)super.beckon(c);}
    }
    public static class FrogRider extends HardMobs.Base {
        {spriteClass=Alpha25Sprite.FrogRider.class;stats(43,8,16,22,13,3,8,19);baseSpeed=1.6f;}
        @Override protected boolean getCloser(int target){if(rooted)return false;int from=pos;Level l=Dungeon.level;int dx=Integer.signum(target%l.width()-pos%l.width()),dy=Integer.signum(target/l.width()-pos/l.width());int step=dx+dy*l.width();if(step!=0){for(int n=Random.IntRange(2,3);n>=2;n--){int dest=from+n*step;boolean clear=true;for(int i=1;i<=n;i++){int c=from+i*step;if(c<0||c>=l.length()||!l.insideMap(c)||l.solid[c]||l.pit[c]){clear=false;break;}}if(clear&&HardBestiary.free(l,dest,true)){move(dest);if(pos!=from)return true;}}}return super.getCloser(target);}
    }
    public static class SleepingGuardian extends HardMobs.Base {
        public static boolean safeCell(Level l,int c){
            if(!l.insideMap(c)||!l.passable[c]||l.getTransition(c)!=null)return false;
            java.util.ArrayList<Integer> neighbors=new java.util.ArrayList<>();
            for(int d:PathFinder.NEIGHBOURS8){int p=c+d;if(l.insideMap(p)&&l.passable[p]&&!l.pit[p])neighbors.add(p);}
            if(neighbors.size()<3)return false;
            java.util.HashSet<Integer> seen=new java.util.HashSet<>();seen.add(neighbors.get(0));boolean changed=true;
            while(changed){changed=false;for(int p:neighbors)if(!seen.contains(p))for(int q:new java.util.ArrayList<>(seen))if(l.adjacent(p,q)){seen.add(p);changed=true;break;}}
            if(seen.size()!=neighbors.size())return false;
            for(Mob m:l.mobs)if(m instanceof SleepingGuardian&&l.distance(m.pos,c)<=2)return false;
            return true;
        }
        {spriteClass=Alpha25Sprite.SleepingGuardian.class;stats(75,12,22,26,0,0,0,24);properties.add(Property.IMMOVABLE);alignment=Alignment.NEUTRAL;state=PASSIVE;}
        @Override public boolean isInvulnerable(Class effect){return true;}
        @Override public boolean isImmune(Class effect){return true;}
        @Override public void damage(int n,Object src){}
        @Override public void die(Object src){}
        @Override public void beckon(int c){}
        @Override protected boolean act(){if(paralysed==0&&Dungeon.hero.isAlive()&&Dungeon.level.adjacent(pos,Dungeon.hero.pos)){enemy=Dungeon.hero;return doAttack(enemy);}spend(TICK);return true;}
    }
    public static class Polisher extends HardMobs.Neutral {
        {spriteClass=Alpha25Sprite.Polisher.class;stats(55,0,0,0,12,5,0,24);}
        @Override protected boolean act(){if(paralysed>0||rooted){spend(TICK);return true;}Level l=Dungeon.level;ArrayList<Integer> cells=new ArrayList<>();for(int d:PathFinder.NEIGHBOURS4){int c=pos+d;if(l.insideMap(c)&&l.passable[c]&&!l.solid[c]&&!l.pit[c])cells.add(c);}if(cells.isEmpty()){spend(TICK);return true;}int c=Random.element(cells);if(l.heroFOV[c])com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(c).burst(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.factory(com.shatteredpixel.shatteredpixeldungeon.effects.Speck.LIGHT),4);if(c==Dungeon.hero.pos){Dungeon.hero.damage(Random.IntRange(3,6),this);if(Dungeon.hero.isAlive())Buff.prolong(Dungeon.hero,com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Alpha25Buffs.Shiny.class,8f);spend(TICK);return true;}if(HardBestiary.free(l,c,true)){int old=pos;move(c);spend(TICK);return old==pos||moveSprite(old,pos);}spend(TICK);return true;}
    }
    public static class GreaterTriton extends HardMobs.Base {
        private int impact=-1,windup;
        {spriteClass=Alpha25Sprite.GreaterTriton.class;stats(84,13,22,29,14,6,13,25);}
        private void warn(){Level l=Dungeon.level;for(int d:PathFinder.NEIGHBOURS9){int p=impact+d;if(l.insideMap(p)&&!l.solid[p])GameScene.targetedCell(p,1f);}}
        @Override protected boolean act(){if(paralysed>0)return super.act();Level l=Dungeon.level;if(impact>=0){if(windup-->0){warn();spend(TICK);return true;}for(int d:PathFinder.NEIGHBOURS9){int p=impact+d;if(!l.insideMap(p)||l.solid[p])continue;Char c=Actor.findChar(p);if(c!=null&&c!=this)c.damage(p==impact?damageRoll():Random.IntRange(5,9),this);}impact=-1;spend(TICK);return true;}if(seesHero()&&++turns%3==0&&!l.adjacent(pos,Dungeon.hero.pos)){impact=Dungeon.hero.pos;windup=1;warn();spend(TICK);return true;}return super.act();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("impact",impact);b.put("windup",windup);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);impact=b.contains("impact")?b.getInt("impact"):-1;windup=b.getInt("windup");}
    }
    public static class BubbleMimic extends HardMobs.Base {
        private boolean revealed;
        {spriteClass=Alpha25Sprite.BubbleMimic.class;stats(43,8,14,24,15,2,9,25);state=PASSIVE;alignment=Alignment.NEUTRAL;}
        public boolean revealed(){return revealed;}
        private void reveal(){revealed=true;alignment=Alignment.ENEMY;state=HUNTING;aggro(Dungeon.hero);}
        @Override protected boolean act(){if(!revealed){if(Dungeon.level.adjacent(pos,Dungeon.hero.pos)&&Dungeon.hero.isAlive()&&paralysed==0){reveal();Dungeon.hero.damage(damageRoll(),this);}spend(TICK);return true;}return super.act();}
        @Override public void damage(int n,Object src){if(!revealed)reveal();super.damage(n,src);}
        @Override public void beckon(int c){if(revealed)super.beckon(c);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("revealed",revealed);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);revealed=b.getBoolean("revealed");}
    }
}
