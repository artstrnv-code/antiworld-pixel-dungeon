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
/** Explosion is armed on sight; the next action ignites the entire neighbourhood. */
public class BurntSkeleton extends Mob {
 private boolean armed;
 {spriteClass=BurntSkeletonSprite.class;HP=HT=25;defenseSkill=9;EXP=5;maxLvl=12;properties.add(Property.UNDEAD);immunities.add(Burning.class);immunities.add(Fire.class);}
 @Override public int damageRoll(){return Random.NormalIntRange(3,6);}
 @Override public int attackSkill(Char c){return 12;}
 @Override protected boolean act(){if(armed&&paralysed==0){explode();return true;}boolean result=super.act();if(result&&!armed&&enemy==Dungeon.hero&&enemySeen&&Dungeon.hero.invisible<=0){armed=true;if(sprite instanceof BurntSkeletonSprite)((BurntSkeletonSprite)sprite).special();}return result;}
 @Override public void notice(){super.notice();if(!armed&&enemy==Dungeon.hero&&Dungeon.hero.invisible<=0){armed=true;if(sprite instanceof BurntSkeletonSprite)((BurntSkeletonSprite)sprite).special();}}
 private void explode(){for(int p:PathFinder.NEIGHBOURS9){int c=pos+p;if(!Dungeon.level.insideMap(c)||Dungeon.level.solid[c])continue;GameScene.add(Blob.seed(c,4,Fire.class));Fire.burn(c);Char victim=Actor.findChar(c);if(victim!=null&&victim!=this){victim.damage(Random.NormalIntRange(8,12),this);if(victim==Dungeon.hero&&!victim.isAlive())Dungeon.fail(this);}}die(this);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("armed",armed);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);armed=b.getBoolean("armed");}
}
