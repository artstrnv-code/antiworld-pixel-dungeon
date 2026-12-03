// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityOfTearsLevel;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class SealedBubble extends Item {
    private static final String AC_BREATHE="BREATHE";
    {image=ItemSpriteSheet.SEALED_BUBBLE;stackable=true;defaultAction=AC_BREATHE;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(com.shatteredpixel.shatteredpixeldungeon.content.FloodAPI.underwater(Dungeon.level))a.add(AC_BREATHE);return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!AC_BREATHE.equals(action)||!(com.shatteredpixel.shatteredpixeldungeon.content.FloodAPI.underwater(Dungeon.level)))return;if(detach(h.belongings.backpack)==null)return;Buff.affect(h,TearsOxygen.class).change(TearsRules.SEALED);h.spendAndNext(1f);}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
}
