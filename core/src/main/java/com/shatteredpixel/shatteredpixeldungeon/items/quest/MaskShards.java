// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.quest;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class MaskShards extends Item {
    private static final String USE="USE";
    {image=ItemSpriteSheet.MASK_SHARDS;stackable=true;defaultAction=USE;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(USE);return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(USE.equals(action)&&h.belongings.contains(this)){detach(h.belongings.backpack);h.earnExp(Math.max(1,h.maxExp()/3),MaskShards.class);h.sprite.operate(h.pos);h.spendAndNext(1f);}}
}
