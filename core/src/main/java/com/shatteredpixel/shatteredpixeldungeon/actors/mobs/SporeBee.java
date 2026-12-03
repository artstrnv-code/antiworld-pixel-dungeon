package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SporeBeeSprite;
import com.watabou.utils.Random;
/** Independent allied creature; not a counted fungus and not tied to a honey pot. */
public class SporeBee extends Mob {
    {alignment=Alignment.ALLY;state=WANDERING;flying=true;intelligentAlly=true;EXP=0;lootChance=0;HP=HT=14;defenseSkill=8;spriteClass=SporeBeeSprite.class;}
    @Override public int damageRoll(){return Random.IntRange(1,3);}
    @Override public int attackSkill(Char target){return 12;}
    @Override public int attackProc(Char enemy,int damage){damage=super.attackProc(enemy,damage);if(damage>0&&enemy.alignment==Alignment.ENEMY&&enemy.buff(Spores.class)==null)Buff.affect(enemy,Spores.class);return damage;}
}
