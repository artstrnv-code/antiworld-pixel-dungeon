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
public class AngryThief extends Thief {
 private int rage;
 {spriteClass=AngryThiefSprite.class;}
 @Override public float speed(){return super.speed()*GehennaBalance.thiefSpeedMultiplier(rage);}
 @Override public void damage(int dmg,Object src){int before=HP;super.damage(dmg,src);if(isAlive()&&HP<before){rage=Math.min(4,rage+1);if(sprite instanceof AngryThiefSprite)((AngryThiefSprite)sprite).rage();}}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("rage",rage);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);rage=b.getInt("rage");}
}
