// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.traps;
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
public class BearTrap extends Trap {
 {color=GREY;shape=DIAMOND;}
 @Override public void activate(){Char ch=Actor.findChar(pos);if(ch!=null&&!ch.flying){Buff.prolong(ch,Roots.class,GehennaBalance.BEAR_TRAP_TURNS);if(ch instanceof Mob)Buff.prolong(ch,HazardAssistTracker.class,HazardAssistTracker.DURATION);}}
}
