// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Ration with three distinct, safe, positive temporary effects. */
public class AstronomersSnack extends Food {
    { image = ItemSpriteSheet.ASTRONOMERS_SNACK; }
    protected int buffCount(){return 3;}
    @Override protected float eatingTime(){int p=Dungeon.hero.pointsInTalent(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.IMPROVED_SNACK);return p>=2?1f:Math.max(1f,super.eatingTime()-p);}
    @Override protected void satisfy(Hero hero) {
        super.satisfy(hero);
        if(hero.pointsInTalent(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent.IMPROVED_SNACK)>=2)com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedMageAPI.cleanseOne(hero);
        int[] choices = {0, 1, 2, 3, 4, 5, 6, 7};
        Random.shuffle(choices);
        float duration = AlphaBalance.SNACK_BUFF_TURNS + eatingTime();
        for (int i = 0; i < buffCount(); i++) {
            switch (choices[i]) {
                case 0: Buff.prolong(hero, Bless.class, duration); break;
                case 1: Buff.prolong(hero, Haste.class, duration); break;
                case 2: Buff.prolong(hero, Invisibility.class, duration); break;
                case 3: Buff.prolong(hero, Levitation.class, duration); break;
                case 4: Buff.prolong(hero, MindVision.class, duration); break;
                case 5: Buff.prolong(hero, Recharging.class, duration); break;
                case 6: Buff.prolong(hero, Stamina.class, duration); break;
                case 7: Buff.prolong(hero, BlobImmunity.class, duration); break;
            }
        }
    }
    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {
        @Override public boolean testIngredients(ArrayList<Item> items) {
            if (!ContentGame.enabled() || items.size() != 3) return false;
            int seeds=0, stones=0, rations=0;
            for (Item item : items) {
                if (item.quantity() < 1) return false;
                if (item instanceof Plant.Seed) seeds++;
                else if (item instanceof Runestone) stones++;
                else if (item.getClass() == Food.class) rations++;
            }
            return seeds == 1 && stones == 1 && rations == 1;
        }
        @Override public int cost(ArrayList<Item> items) { return AlphaBalance.SNACK_ENERGY; }
        @Override public Item brew(ArrayList<Item> items) {
            if (!testIngredients(items)) return null;
            for (Item item : items) item.quantity(item.quantity()-1);
            return sampleOutput(items);
        }
        @Override public Item sampleOutput(ArrayList<Item> items) { return new AstronomersSnack(); }
    }
}
