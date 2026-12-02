package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MechanicalHunterAPI;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MechanicalCompanionSprite;
import com.watabou.utils.Random;
public class MiniCanAlly extends Mob {
    {HP=HT=30;alignment=Alignment.ALLY;state=WANDERING;intelligentAlly=true;EXP=0;lootChance=0;defenseSkill=10;spriteClass=MechanicalCompanionSprite.class;}
    @Override public boolean isImmune(Class c){return MechanicalHunterAPI.immune(c)||super.isImmune(c);}
    @Override protected boolean act(){MechanicalHunterAPI.wet(this);return super.act();}
    @Override public int damageRoll(){return Random.NormalIntRange(3,8);}
    @Override public int drRoll(){return Random.NormalIntRange(1,3);}
    @Override public int attackSkill(Char target){return 15;}
    @Override public boolean reset(){return true;}
}
