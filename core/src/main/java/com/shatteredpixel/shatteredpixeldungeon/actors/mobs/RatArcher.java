// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatArcherSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.watabou.utils.Random;
public class RatArcher extends Rat {
    {spriteClass=RatArcherSprite.class;HP=HT=12;defenseSkill=5;EXP=3;maxLvl=12;}
    @Override public int damageRoll(){return Random.NormalIntRange(2,5);}
    @Override public int attackSkill(Char target){return 12;}
    @Override protected boolean doAttack(Char target){
        if(Dungeon.level.adjacent(pos,target.pos))return super.doAttack(target);
        if(sprite!=null&&sprite.parent!=null&&(sprite.visible||target.sprite.visible)){
            sprite.attack(target.pos,()->{
                sprite.idle();Item arrow=new Item();arrow.image=ItemSpriteSheet.SPIRIT_ARROW;
                ((MissileSprite)sprite.parent.recycle(MissileSprite.class)).reset(sprite,target.pos,arrow,()->{shoot(target);next();});
            });return false;
        }
        shoot(target);return true;
    }
    private void shoot(Char target){if(target.isAlive())attack(target);Invisibility.dispel(this);spend(attackDelay());}
    @Override protected boolean canAttack(Char target){return super.canAttack(target)
        || (Dungeon.level.distance(pos,target.pos)<=6 && new Ballistica(pos,target.pos,Ballistica.PROJECTILE).collisionPos==target.pos);}
}
