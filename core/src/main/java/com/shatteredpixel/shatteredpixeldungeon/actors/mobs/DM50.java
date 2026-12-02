// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.*;
/** Older mechanical model: slow movement and a fire stream with a two-turn recovery. */
public class DM50 extends Mob {
 {spriteClass=DM50Sprite.class;HP=HT=30;defenseSkill=8;EXP=6;maxLvl=13;baseSpeed=.75f;properties.add(Property.INORGANIC);immunities.add(Fire.class);immunities.add(Burning.class);}
 @Override public int damageRoll(){return Random.NormalIntRange(4,8);}
 @Override public int attackSkill(Char c){return 11;}
 @Override protected boolean canAttack(Char c){return super.canAttack(c)||new Ballistica(pos,c.pos,Ballistica.MAGIC_BOLT).collisionPos==c.pos;}
 @Override protected boolean doAttack(Char enemy){if(Dungeon.level.adjacent(pos,enemy.pos))return super.doAttack(enemy);Ballistica ray=new Ballistica(pos,enemy.pos,Ballistica.MAGIC_BOLT);spend(4*TICK);Invisibility.dispel(this);for(int cell:ray.subPath(1,ray.dist)){if(!Dungeon.level.solid[cell]){GameScene.add(Blob.seed(cell,2,Fire.class));Fire.burn(cell);}}if(hit(this,enemy,true)){enemy.damage(Math.round(Random.NormalIntRange(3,6)*com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI.factor(this)),this);if(enemy==Dungeon.hero&&!enemy.isAlive())Dungeon.fail(this);}if(sprite!=null&&sprite.visible){sprite.zap(enemy.pos,()->{sprite.idle();next();});return false;}return true;}
}
