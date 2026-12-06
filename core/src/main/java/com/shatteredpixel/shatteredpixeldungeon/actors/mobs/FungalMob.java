package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.watabou.utils.Random;
/** The three ordinary colony roles and the rare NPC-grown mushroom. */
public class FungalMob extends Mob {
    private int danceTurns;
    public boolean crownFragile, crownThorns;
    public boolean dancing(){return danceTurns>0;}
    @Override public void beckon(int cell){super.beckon(cell);if(kind()==0||kind()==3)danceTurns=6;}
    @Override public void storeInBundle(com.watabou.utils.Bundle b){super.storeInBundle(b);b.put("dance_turns",danceTurns);b.put("crown_fragile",crownFragile);b.put("crown_thorns",crownThorns);}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);danceTurns=b.getInt("dance_turns");crownFragile=b.getBoolean("crown_fragile");crownThorns=b.getBoolean("crown_thorns");}
    {alignment=Alignment.ALLY;state=PASSIVE;EXP=0;lootChance=0;HP=HT=22;spriteClass=FungalSprite.class;properties.add(Property.IMMOVABLE);}
    @Override public boolean isImmune(Class effect){return com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class.isAssignableFrom(effect)||super.isImmune(effect);}
    public int kind(){return 0;}
    public void scale(){if(crownFragile){HT=1;HP=Math.min(HP,1);return;}int lvl=TaintedHuntressAPI.huntress(Dungeon.hero)?Dungeon.hero.lvl:1;int ht=MyceliumRules.hp(kind(),lvl,TaintedHuntressAPI.mother(Dungeon.hero));ht+=Alpha30Talents.mushroomArmor(this);if(com.shatteredpixel.shatteredpixeldungeon.levels.DinosaurTerrain.resin(Dungeon.level,pos))ht=Math.max(1,ht/2);if(ht!=HT){HP=Math.max(1,Math.min(ht,HP+ht-HT));HT=ht;}}
    @Override protected boolean act(){if(danceTurns>0)danceTurns--;scale();return super.act();}
    @Override public void damage(int dmg,Object src){
        if(src instanceof Char&&dmg>=0)com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.retaliate(this,(Char)src);
        super.damage(dmg,src);
    }
    @Override public int damageRoll(){return 0;}
    @Override public boolean reset(){return true;}
    public static class Rat extends FungalMob {
        {HP=HT=16;state=WANDERING;properties.remove(Property.IMMOVABLE);spriteClass=FungalSprite.Rat.class;defenseSkill=5;}
        @Override public int kind(){return 1;}
        @Override public int damageRoll(){return Random.IntRange(1,2);}
        @Override public int attackSkill(Char target){return 10;}
    }
    public static class Gnoll extends Rat {
        {spriteClass=FungalSprite.Gnoll.class;intelligentAlly=true;}
        @Override public int kind(){return 2;}
        @Override public int damageRoll(){int n=Math.max(0,(Dungeon.hero.lvl-10)/2);return Random.IntRange(1+n,2+n);}
        @Override public int attackSkill(Char target){return 10+Math.max(0,Dungeon.hero.lvl-10);}
    }
    public static class Special extends FungalMob {
        {HP=HT=40;spriteClass=FungalSprite.Special.class;}
        @Override public int kind(){return 3;}
    }
}
