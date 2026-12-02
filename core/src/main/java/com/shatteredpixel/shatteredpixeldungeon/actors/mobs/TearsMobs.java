// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.SealedBubble;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TearsSprite;
import com.watabou.utils.*;
public final class TearsMobs {
    private TearsMobs(){}
    public static class Guard extends HardMobs.Base {
        {spriteClass=TearsSprite.Guard.class;stats(105,7,14,25,15,13,10,25);}
        @Override public int attackProc(Char c,int d){if(c==Dungeon.hero)Buff.affect(c,TearsOxygen.class).change(-TearsRules.GUARD);return super.attackProc(c,d);}
    }
    public static class Elder extends HardMobs.Base {{spriteClass=TearsSprite.Elder.class;stats(55,12,22,26,17,6,10,25);}
        @Override protected boolean act(){if(Dungeon.level instanceof CityOfTearsLevel&&((CityOfTearsLevel)Dungeon.level).breathable(pos)){die(Dungeon.level);return true;}return super.act();}
    }
    public static class Lady extends HardMobs.Base {
        {spriteClass=TearsSprite.Lady.class;stats(75,13,23,26,20,7,10,25);}
        private boolean open;
        @Override protected boolean act(){if(sprite instanceof TearsSprite.Lady)((TearsSprite.Lady)sprite).umbrella(open);if(++turns%3==0&&(open||seesHero())){open=!open;if(sprite instanceof TearsSprite.Lady)((TearsSprite.Lady)sprite).umbrella(open);spend(TICK);return true;}if(open){spend(TICK);return true;}return super.act();}
        @Override protected boolean canAttack(Char c){return !open&&super.canAttack(c);}
        @Override public int defenseProc(Char c,int d){return open?0:super.defenseProc(c,d);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("umbrella",open);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);open=b.getBoolean("umbrella");}
    }
    public static class Mage extends HardMobs.Base {
        {spriteClass=TearsSprite.Mage.class;stats(62,10,20,27,17,4,10,25);}
        @Override protected boolean act(){if(paralysed==0&&seesHero()&&!Dungeon.level.adjacent(pos,Dungeon.hero.pos)&&++turns%2==0){RefractionAPI.impact(RefractionAPI.ray(pos,Dungeon.hero.pos,1,false),this,damageRoll(),false);spend(TICK);return true;}return super.act();}
    }
    public static class Acromant extends HardMobs.Neutral {
        {spriteClass=TearsSprite.Acromant.class;stats(80,0,0,0,15,6,0,25);}
        @Override public void rollToDropLoot(){}
        @Override public void die(Object cause){drop(new SealedBubble().quantity(Random.IntRange(2,4)));super.die(cause);}
    }
    public abstract static class GardenPlant extends HardMobs.Base {
        {properties.add(Property.IMMOVABLE);properties.add(Property.STATIC);state=HUNTING;}
        @Override protected boolean act(){if(GardenersTowerLevel.symbiosis()){alignment=Alignment.NEUTRAL;state=PASSIVE;spend(TICK);return true;}return super.act();}
        @Override protected boolean getCloser(int c){return false;}
        @Override protected boolean getFurther(int c){return false;}
    }
    public static class Berry extends GardenPlant {
        {spriteClass=TearsSprite.Berry.class;stats(65,13,24,30,18,5,12,30);}
        @Override protected boolean canAttack(Char c){return false;}
        @Override protected boolean act(){if(!GardenersTowerLevel.symbiosis()&&paralysed==0&&seesHero()&&!Dungeon.level.adjacent(pos,Dungeon.hero.pos)&&++turns%3==0){RefractionAPI.impact(RefractionAPI.ray(pos,Dungeon.hero.pos,1,true),this,damageRoll(),true);spend(TICK);return true;}return super.act();}
    }
    public static class Eye extends GardenPlant {
        {spriteClass=TearsSprite.Eye.class;stats(60,0,0,0,18,5,10,30);}
        @Override protected boolean canAttack(Char c){return false;}
        @Override protected boolean act(){if(!GardenersTowerLevel.symbiosis()&&paralysed==0&&seesHero()&&++turns%3==0){GardenersTowerLevel l=(GardenersTowerLevel)Dungeon.level;for(int i=0;i<4;i++)l.sow(Dungeon.hero.pos+Random.IntRange(-2,2)+l.width()*Random.IntRange(-2,2));spend(TICK);return true;}return super.act();}
    }
}
