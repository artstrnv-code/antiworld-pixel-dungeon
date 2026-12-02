// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForgeBossLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.ArrayList;
/** Original subclass action plus the secret furnace action, independent of subclass. */
public class RatDream extends TengusMask {
 public static final String AC_DREAM="DREAM";
 {image=ItemSpriteSheet.RAT_DREAM;}
 private boolean canDream(){return Dungeon.level instanceof ForgeBossLevel&&((ForgeBossLevel)Dungeon.level).canOpenDream();}
 @Override public ArrayList<String> actions(Hero hero){ArrayList<String> a=super.actions(hero);if(canDream())a.add(AC_DREAM);return a;}
 @Override public String defaultAction(){return canDream()?AC_DREAM:super.defaultAction();}
 @Override public void execute(Hero hero,String action){if(!AC_DREAM.equals(action)){super.execute(hero,action);return;}if(canDream()&&hero.belongings.backpack.contains(this)&&((ForgeBossLevel)Dungeon.level).openDream()){detach(hero.belongings.backpack);GLog.p(Messages.get(this,"dream_used"));hero.spendAndNext(Actor.TICK);}}
}
