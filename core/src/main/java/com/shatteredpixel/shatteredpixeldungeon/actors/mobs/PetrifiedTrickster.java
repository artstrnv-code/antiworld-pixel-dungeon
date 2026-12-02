// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PetrifiedTricksterSprite;
import com.watabou.utils.Random;
public class PetrifiedTrickster extends FrozenQuestEnemy {
    {spriteClass=PetrifiedTricksterSprite.class;HP=HT=24;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
    @Override protected boolean getCloser(int target){return false;}
    @Override protected boolean getFurther(int target){return false;}
    @Override protected boolean canAttack(Char enemy){return new Ballistica(pos,enemy.pos,Ballistica.PROJECTILE).collisionPos==enemy.pos;}
    private int dart;
    @Override protected boolean doAttack(Char target){
        dart=Random.Int(3);
        if(sprite!=null&&sprite.parent!=null&&target.sprite!=null&&(sprite.visible||target.sprite.visible)){
            String pose=dart==0?"frost_dart":dart==1?"paralytic_dart":"hallucinogenic_dart";
            ((PetrifiedTricksterSprite)sprite).shoot(pose,target.pos,()->{
                com.shatteredpixel.shatteredpixeldungeon.items.Item projectile=new com.shatteredpixel.shatteredpixeldungeon.items.Item();
                projectile.image=com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.QUEST_DART_FROST+dart;
                ((com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite)sprite.parent.recycle(com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite.class)).reset(sprite,target.sprite,projectile,()->{finishShot(target);next();});
            });return false;
        }
        finishShot(target);return true;
    }
    private void finishShot(Char target){if(target.isAlive())attack(target);Invisibility.dispel(this);spend(attackDelay());}
    @Override public int damageRoll(){return Random.NormalIntRange(1,3);}
    @Override public int attackProc(Char enemy,int damage){
        switch(dart){case 0:Buff.prolong(enemy,Chill.class,4f);break;case 1:Buff.prolong(enemy,Paralysis.class,2f);break;default:Buff.prolong(enemy,Vertigo.class,4f);}
        return super.attackProc(enemy,damage);
    }
}
