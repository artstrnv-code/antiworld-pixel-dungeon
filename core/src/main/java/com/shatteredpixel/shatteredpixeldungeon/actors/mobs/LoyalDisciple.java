package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown33Rules;
import com.shatteredpixel.shatteredpixeldungeon.sprites.LoyalDiscipleSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
/** Persistent ordinary ally; uses native ally movement and level transitions. */
public class LoyalDisciple extends Mob {
    private int rank=1;
    {alignment=Alignment.ALLY;state=WANDERING;intelligentAlly=true;EXP=0;lootChance=0;spriteClass=LoyalDiscipleSprite.class;scale(1);}
    public void scale(int level){rank=Math.max(1,level);HP=HT=Crown33Rules.discipleHP(rank);defenseSkill=5+rank;}
    @Override public int attackSkill(Char target){return 8+rank;}
    @Override public int damageRoll(){int n=Crown33Rules.discipleDamage(rank);return Random.NormalIntRange(n,n*2);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("rank",rank);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);rank=Math.max(1,b.getInt("rank"));defenseSkill=5+rank;}
}
