// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Shared target selection without requiring multiple inheritance from InventoryScroll and ExoticScroll. */
public final class GuardianItemScroll {
    private GuardianItemScroll() {}
    public static boolean eligible(Item item) {
        return item!=null && item.isUpgradable() && (item instanceof EquipableItem || item instanceof Wand || item instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon);
    }
    public static void select(Scroll scroll, com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, boolean corrupt) {
        GameScene.selectItem(new WndBag.ItemSelector(){
            @Override public String textPrompt(){return Messages.get(scroll,"inv_title");}
            @Override public boolean itemSelectable(Item item){return eligible(item);}
            @Override public void onSelect(Item item){
                if(item==null)return;
                scroll.detach(hero.belongings.backpack);scroll.identify();
                if(corrupt)item.corrupt();else item.sanctify();
                Item.updateQuickslot();scroll.readAnimation();
            }
        });
    }
}
