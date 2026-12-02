// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatMageSprite;
import com.watabou.utils.Random;
public class RatMage extends Rat {
    {spriteClass=RatMageSprite.class;HP=HT=10;defenseSkill=4;EXP=3;maxLvl=12;}
    public static class MagicBolt {}
    @Override public int damageRoll(){return Random.NormalIntRange(1,3);}
    @Override public int attackSkill(Char target){return 11;}
    @Override protected boolean canAttack(Char target){return super.canAttack(target)
        || (Dungeon.level.distance(pos,target.pos)<=6 && new Ballistica(pos,target.pos,Ballistica.MAGIC_BOLT).collisionPos==target.pos);}
    @Override protected boolean doAttack(Char target){
        if(Dungeon.level.adjacent(pos,target.pos))return super.doAttack(target);
        if(sprite!=null&&sprite.parent!=null&&(sprite.visible||target.sprite.visible)){
            sprite.attack(target.pos,()->{
                sprite.idle();
                MagicMissile.boltFromChar(sprite.parent,MagicMissile.MAGIC_MISSILE,sprite,target.pos,()->{cast(target);next();});
            });return false;
        }
        cast(target);return true;
    }
    private void cast(Char target){
        Invisibility.dispel(this);spend(attackDelay());
        if(target.isAlive()&&hit(this,target,true)){
            target.damage(Math.round(Random.NormalIntRange(2,5)*com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.factor(this)),new MagicBolt());
            if(target==Dungeon.hero&&!target.isAlive())Dungeon.fail(this);
        }
    }
}
