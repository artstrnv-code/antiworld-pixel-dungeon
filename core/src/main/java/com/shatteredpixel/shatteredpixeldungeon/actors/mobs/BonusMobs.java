// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionRules;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BonusMobSprite;
import com.watabou.utils.Random;
import com.watabou.utils.PathFinder;

/** Regional creatures reuse native combat, neutral movement and actor serialization. */
public final class BonusMobs {
    private BonusMobs(){}
    public static class DrownedRat extends HardMobs.Base {
        {spriteClass=BonusMobSprite.DrownedRat.class;stats(22,3,7,13,6,2,4,10);}
        @Override public void move(int step,boolean travelling){int old=pos;super.move(step,travelling);if(travelling&&old!=pos&&Random.Int(4)==0)GameScene.add(Blob.seed(old,8,StenchGas.class));}
    }
    public static class Snail extends HardMobs.Snail {{spriteClass=BonusMobSprite.Snail.class;}}
    public static class SlimySnail extends HardMobs.Neutral {
        {spriteClass=BonusMobSprite.SlimySnail.class;stats(24,0,0,0,3,2,0,10);baseSpeed=.5f;}
        @Override public void move(int step,boolean travelling){int old=pos;super.move(step,travelling);if(travelling&&pos!=old)GameScene.add(Blob.seed(old,3,BonusBlobs.Slime.class));}
    }
    public static class GnollSkeleton extends HardMobs.Base {
        {spriteClass=BonusMobSprite.GnollSkeleton.class;stats(28,4,8,14,7,3,5,10);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){if(paralysed==0&&++turns%4==0){int best=-1,d=-1;Level l=Dungeon.level;for(int off:PathFinder.NEIGHBOURS8){int c=pos+off;if(l.insideMap(c)&&l.passable[c]&&l.distance(c,Dungeon.hero.pos)>d){d=l.distance(c,Dungeon.hero.pos);best=c;}}if(best>=0)GameScene.add(Blob.seed(best,8,CorrosiveGas.class).setStrength(2));}return super.act();}
    }
    public static class SewageSlime extends HardMobs.Base {
        {spriteClass=BonusMobSprite.SewageSlime.class;stats(24,3,7,12,5,2,4,10);}
        @Override public int attackProc(Char ch,int damage){if(ch==Dungeon.hero&&Random.Int(BonusRegionRules.MORAL_HIT_DENOMINATOR)==0)Buff.affect(ch,BonusBuffs.EmotionalDamage.class).addStack();return super.attackProc(ch,damage);}
    }
    public static class Leukocyte extends HardMobs.Base {
        {spriteClass=BonusMobSprite.Leukocyte.class;stats(76,10,19,27,18,5,12,28);}
        @Override protected boolean act(){if(paralysed==0&&++turns%4==0&&seesHero()){GameScene.add(Blob.seed(Dungeon.hero.pos,20,BonusBlobs.WhiteCloud.class));}return super.act();}
    }
    public static class Phagocyte extends HardMobs.Base {
        {spriteClass=BonusMobSprite.Phagocyte.class;stats(95,17,28,30,18,8,14,28);alignment=Alignment.NEUTRAL;state=PASSIVE;}
        @Override protected boolean act(){if(Dungeon.hero.buff(BonusBuffs.Marked.class)==null){alignment=Alignment.NEUTRAL;state=PASSIVE;return wander();}alignment=Alignment.ENEMY;state=HUNTING;recentlyAttackedBy.clear();return super.act();}
        @Override protected Char chooseEnemy(){return Dungeon.hero.buff(BonusBuffs.Marked.class)!=null?Dungeon.hero:null;}
        @Override public void aggro(Char ch){if(Dungeon.hero.buff(BonusBuffs.Marked.class)!=null)super.aggro(ch);}
        @Override public void beckon(int c){if(Dungeon.hero.buff(BonusBuffs.Marked.class)!=null)super.beckon(c);}
    }
    public static class RedCell extends HardMobs.Base {
        {spriteClass=BonusMobSprite.RedCell.class;stats(85,13,24,27,17,6,11,28);baseSpeed=.65f;}
        @Override public void rollToDropLoot(){super.rollToDropLoot();if(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.PulsatingPlaceLevel&&Random.Int(4)==0)drop(new com.shatteredpixel.shatteredpixeldungeon.items.SealedBubble());}
    }
    public static class ATP extends HardMobs.Base {
        {spriteClass=BonusMobSprite.ATP.class;stats(32,4,9,27,18,2,8,28);}
        @Override public int attackProc(Char c,int d){switch(Random.Int(5)){case 0:Buff.affect(c,Weakness.class,5f);break;case 1:Buff.affect(c,Vulnerable.class,5f);break;default:Buff.affect(c,BonusBuffs.Marked.class,8f);}return super.attackProc(c,d);}
    }
    public static class Virus extends HardMobs.Base {
        {spriteClass=BonusMobSprite.Virus.class;stats(65,12,23,29,21,4,12,28);state=WANDERING;}
        @Override protected boolean act(){if(paralysed==0)for(Char c:Actor.chars())if(c!=this&&c.isAlive()&&Dungeon.level.distance(pos,c.pos)<=1)Buff.affect(c,Poison.class).set(3f);return super.act();}
        @Override protected Char chooseEnemy(){Char best=null;int dist=Integer.MAX_VALUE;for(Char c:Actor.chars())if(c!=this&&c.isAlive()&&c.invisible<=0&&fieldOfView[c.pos]){int d=Dungeon.level.distance(pos,c.pos);if(d<dist){dist=d;best=c;}}return best;}
    }
}
