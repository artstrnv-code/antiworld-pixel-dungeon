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
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
/** Stationary carnivorous quest plant. Heat heals; cold and ordinary attacks harm it. */
public class Devilberry extends Mob {
 {spriteClass=DevilberrySprite.class;HP=HT=35;defenseSkill=5;EXP=5;maxLvl=15;properties.add(Property.IMMOVABLE);properties.add(Property.STATIC);immunities.add(Burning.class);immunities.add(Fire.class);}
 @Override protected boolean getCloser(int t){return false;} @Override protected boolean getFurther(int t){return false;}
 @Override public int damageRoll(){return Random.NormalIntRange(5,9);} @Override public int attackSkill(Char c){return 13;}
 public void heat(){HP=Math.min(HT,HP+3);}
 @Override public void damage(int dmg,Object src){if(src instanceof Burning||src instanceof Fire||src instanceof Inferno||src instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast){heat();return;}super.damage(dmg,src);}
 @Override public void die(Object cause){super.die(cause);Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.plants.Devilberry.Seed(),pos).sprite.drop();Statistics.questScores[1]+=2000;}
}
