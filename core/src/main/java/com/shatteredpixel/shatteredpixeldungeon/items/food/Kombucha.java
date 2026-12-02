package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedRogueAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** A rechargeable-looking bottle with ten finite portions, not a one-shot ration. */
public class Kombucha extends Food {
    private static final String AC_DRINK = "DRINK";
    private static final int MAX_USES = 10;
    private int uses = MAX_USES;
    {
        image = ItemSpriteSheet.KOMBUCHA;
        defaultAction = AC_DRINK;
        // Food is required by Generator.Category.FOOD. Keep each bottle independent.
        stackable = false;
        energy = 0;
        bones = false;
    }

    @Override public String status() { return uses + "/" + MAX_USES; }

    @Override public ArrayList<String> actions(Hero h) {
        ArrayList<String> actions = super.actions(h);
        actions.remove(AC_EAT);
        if (TaintedRogueAPI.canEat(h) && uses > 0) actions.add(AC_DRINK);
        return actions;
    }

    @Override public void execute(Hero h, String action) {
        // Food.execute(EAT) detaches the entire item; never allow that path.
        if (AC_EAT.equals(action)) return;
        if (!AC_DRINK.equals(action)) {
            super.execute(h, action);
            return;
        }
        if (uses <= 0 || !TaintedRogueAPI.canEat(h) || !h.belongings.contains(this)) return;
        super.execute(h, action);
        h.HP = Math.min(h.HT, h.HP + Math.max(1, Math.round(h.HT * .05f)));
        Buff.affect(h, Hunger.class).satisfy(50);
        if (--uses == 0) detach(h.belongings.backpack);
        updateQuickslot();
        h.sprite.operate(h.pos);
        h.spendAndNext(h.ghostForm ? 7f : 1f);
    }

    @Override public void storeInBundle(Bundle b) {
        super.storeInBundle(b);
        b.put("uses", uses);
    }
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        uses = b.contains("uses") ? Math.max(0, Math.min(MAX_USES, b.getInt("uses"))) : MAX_USES;
    }
}
