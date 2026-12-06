// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

/** Takes actual damage to charge and level. All coefficients are in AlphaBalance. */
public class StoneSkull extends Artifact {
    public static final String AC_INVOKE = "INVOKE";
    { image = ItemSpriteSheet.STONE_SKULL; levelCap = 10; chargeCap = 2; charge = 2; defaultAction = AC_INVOKE; }
    // Artifact.activate() requires a non-null passive buff. Damage, not elapsed time,
    // is the only charge source; the native recharge API intentionally remains a no-op.
    @Override protected ArtifactBuff passiveBuff() { return new SkullPassive(); }
    public class SkullPassive extends ArtifactBuff {}
    @Override public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if (canInvoke(hero)) actions.add(AC_INVOKE);
        return actions;
    }
    private boolean canInvoke(Hero hero) {
        return isEquipped(hero) && !curseDisablesEffect() && charge > 0 && hero.buff(MagicImmune.class) == null;
    }
    @Override public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (!AC_INVOKE.equals(action)) return;
        if (!canInvoke(hero)) { GLog.w(Messages.get(this, "unavailable")); return; }
        ArrayList<Class<?>> pool = new ArrayList<>(Catalog.SPELLS.items());
        // All concrete alchemical spells from the native catalogue, no extra inventory item.
        Spell spell = (Spell) Reflection.newInstance(Random.element(pool));
        if (spell == null) return;
        charge--;
        updateQuickslot();
        GLog.i(Messages.get(this, "cast", spell.name()));
        Talent.onArtifactUsed(hero);
        spell.castFromArtifact(hero);
    }
    public static void onHeroDamage(Hero hero, int damage) {
        if (damage <= 0 || !hero.isAlive() || hero.buff(MagicImmune.class) != null) return;
        for (StoneSkull skull : hero.belongings.getAllItems(StoneSkull.class)) {
            if (skull.isEquipped(hero) && !skull.curseDisablesEffect()) skull.absorbDamage(damage);
        }
    }
    private void absorbDamage(int damage) {
        if (level() < levelCap && exp >= 0) {
            exp += damage;
            while (level() < levelCap && exp >= com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance.skullLevelCost(level())) {
                exp -= com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance.skullLevelCost(level());
                upgrade();
            }
        }
        if (charge < chargeCap) {
            partialCharge += damage / (float) com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance.SKULL_CHARGE_DAMAGE;
            while (partialCharge >= 0.99999f && charge < chargeCap) { partialCharge = Math.max(0, partialCharge - 1); gainNativeCharge(); }
            if (charge == chargeCap) partialCharge = 0;
        }
        updateQuickslot();
    }
    @Override public Item upgrade() {
        if (level() < levelCap) { super.upgrade(); chargeCap = com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance.skullCapacity(level()); }
        return this;
    }
    @Override public Item level(int value) {
        super.level(value); chargeCap = com.shatteredpixel.shatteredpixeldungeon.content.AlphaBalance.skullCapacity(value); charge = Math.min(charge, chargeCap); return this;
    }
}
