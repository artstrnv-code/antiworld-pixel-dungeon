// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.RefractionAPI;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TearsSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.TearsSurface;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import com.watabou.utils.Random;
import java.util.*;
public final class TearsBosses {
    private TearsBosses(){}
    public abstract static class Base extends HardMobs.Base {
        {properties.add(Property.BOSS);state=HUNTING;lootChance=0;}
        protected int[] warned=new int[0];
        protected boolean warning(int[] cells,float delay){warned=cells;RefractionAPI.warn(cells,delay);spendConstant(delay);return true;}
        protected boolean strike(int d){RefractionAPI.impact(warned,this,d,false);warned=new int[0];spend(TICK);return true;}
        @Override public void notice(){super.notice();BossHealthBar.assignBoss(this);Dungeon.level.seal();}
        protected void activate(){BossHealthBar.assignBoss(this);if(!Dungeon.level.locked)Dungeon.level.seal();}
        @Override public void rollToDropLoot(){}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("warned",warned);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);warned=b.contains("warned")?b.getIntArray("warned"):new int[0];}
    }
    public static class King extends Base {
        {spriteClass=TearsSprite.King.class;stats(360,18,32,30,20,12,0,30);}
        private int phase=1,dry;private boolean dying,finished;
        public int phase(){return phase;}
        @Override protected boolean act(){TearKingLevel l=(TearKingLevel)Dungeon.level;activate();if(sprite instanceof TearsSprite.King)((TearsSprite.King)sprite).phase(phase);
            if(dying){dry++;for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&l.distance(l.entrance(),p)<=dry*3){if(!l.breathable(p)){l.eraseAir(p);l.surface(p,TearsSurface.POCKET,true);if(l.map[p]==Terrain.WATER){Level.set(p,Terrain.EMPTY,l);GameScene.updateMap(p);}}}
                if(l.breathable(pos)){finished=true;GLog.i(Messages.get(this,"last"));super.die(this);l.victory();return true;}spend(TICK);return true;}
            if(paralysed>0)return super.act();if(warned.length>0)return strike(phase==3?24:20);
            turns++;if(turns%5==0)l.spawnBubble();
            if(turns%3==0){LinkedHashSet<Integer> cells=new LinkedHashSet<>();int h=Dungeon.hero.pos,w=l.width();int count=phase==3?5:phase==2?2:1;for(int i=0;i<count;i++){int from=i==0?(h/w)*w+3:i==1?pos:3+Random.IntRange(4,34)*w;int to=i==0?h:i==1?h:34+Random.IntRange(4,34)*w;if(from==to)to++;for(int p:RefractionAPI.ray(from,to,phase,true))cells.add(p);}if(!cells.isEmpty())return warning(cells.stream().mapToInt(Integer::intValue).toArray(),Math.max(2f,Dungeon.hero.cooldown()+1.01f));}
            return super.act();}
        @Override public void damage(int d,Object src){if(dying)return;super.damage(d,src);if(dying)return;int p=HP*3<=HT?3:HP*3<=HT*2?2:1;if(p>phase){phase=p;if(p==2)GLog.w(Messages.get(this,"warning"));}}
        @Override public void die(Object cause){if(finished)return;if(!dying){dying=true;HP=1;phase=3;warned=new int[0];}}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("phase",phase);b.put("dry",dry);b.put("dying",dying);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase=Math.max(1,b.getInt("phase"));dry=b.getInt("dry");dying=b.getBoolean("dying");}
    }
    public static class Gardener extends Base {
        {spriteClass=TearsSprite.Gardener.class;stats(480,24,40,34,23,14,0,30);}
        private boolean defeated;
        @Override protected boolean act(){GardenerBossLevel l=(GardenerBossLevel)Dungeon.level;activate();if(paralysed>0)return super.act();if(warned.length>0)return strike(32);if(Random.Int(3)==0)return super.act();int h=Dungeon.hero.pos;
            switch(Random.Int(5)){
                case 0:{int c=l.free(1);if(c>=0&&Actor.findChar(c)==null){int old=pos;pos=c;l.occupyCell(this);if(sprite!=null){spend(TICK);sprite.jump(old,c,8f,.3f,()->next());return false;}}break;}
                case 1:for(int i=0;i<12;i++){int c=l.free(1);if(c>=0)l.sow(c);}break;
                case 2:{ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&l.distance(h,p)<=2)cells.add(p);return warning(cells.stream().mapToInt(Integer::intValue).toArray(),Math.max(3f,Dungeon.hero.cooldown()+2.01f));}
                case 3:for(int i=0;i<6;i++){int c=l.free(1);if(c>=0){if(Random.Int(2)==0)GameScene.add(Blob.seed(c,5,GardenSlimes.Ordinary.class));else GameScene.add(Blob.seed(c,5,GardenSlimes.Poisonous.class));}}break;
                default:if(l.mobs.size()<30)for(int i=0;i<3;i++){int c=l.free(1);if(c>=0&&Actor.findChar(c)==null){Mob m=l.createMob();m.pos=c;GameScene.add(m);}}break;
            }spend(TICK);return true;}
        @Override public void die(Object cause){if(defeated)return;defeated=true;super.die(cause);((GardenerBossLevel)Dungeon.level).victory();}
    }
}
