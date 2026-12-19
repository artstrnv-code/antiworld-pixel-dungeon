package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.content.EnemyAlchemyAPI;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * A throwable enemy-counter potion made from a family component and a potion.
 *
 * The family determines the theme of the effect, not a damage multiplier:
 * every hit is applied at full strength to every enemy in the splash.
 */
public class EnemyCounterPotion extends Potion {

    static {
        // Counter-potions are always hostile throwable items, never drinkable
        // or subject to the beneficial-potion confirmation dialog.
        mustThrowPots.add(EnemyCounterPotion.class);
    }

    private static final String FAMILY = "enemy_counter_family";
    private static final String ENHANCED = "enemy_counter_enhanced";

    private EnemyAlchemyAPI.Family family = EnemyAlchemyAPI.Family.GENERIC;
    private boolean enhanced;

    public EnemyCounterPotion() { }

    public EnemyCounterPotion(EnemyAlchemyAPI.Family family, boolean enhanced) {
        this.family = family;
        this.enhanced = enhanced;
        image = enhanced ? ItemSpriteSheet.ENEMY_COUNTER_ENHANCED : ItemSpriteSheet.ENEMY_COUNTER;
    }

    public EnemyAlchemyAPI.Family family() { return family; }
    public boolean enhanced() { return enhanced; }

    @Override public boolean isKnown() { return true; }
    @Override public String defaultAction() { return AC_THROW; }

    @Override public ArrayList<String> actions(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.remove(AC_DRINK);
        return actions;
    }

    @Override public void execute(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero, String action) {
        // This item is deliberately throwable only. A stale quickslot action
        // must not turn it into a drinkable potion after a save/load cycle.
        if (AC_DRINK.equals(action)) return;
        super.execute(hero, action);
    }

    @Override public String name() {
        return Messages.get(EnemyCounterPotion.class,
                (enhanced ? "enhanced_name_" : "name_") + family.key);
    }

    @Override public String desc() {
        String familyName = Messages.get(EnemyResource.class, family.key);
        return Messages.get(EnemyCounterPotion.class, enhanced ? "enhanced_desc" : "desc", familyName);
    }

    @Override public void apply(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero hero) {
        // Kept safe for Archaeologist replays and other code paths that call
        // Potion.apply() directly instead of going through the throw selector.
        shatter(hero.pos);
    }

    @Override public void shatter(int cell) {
        splash(cell);
        if (Dungeon.level.heroFOV[cell]) {
            identify();
            GLog.i(Messages.get(Potion.class, "shatter"));
            Sample.INSTANCE.play(Assets.Sounds.SHATTER);
        }

        for (int offset : PathFinder.NEIGHBOURS9) {
            int targetCell = cell + offset;
            if (!Dungeon.level.insideMap(targetCell) || Dungeon.level.solid[targetCell]) continue;
            Char target = Actor.findChar(targetCell);
            if (target == null || !target.isAlive() || target.alignment != Char.Alignment.ENEMY) continue;
            affect(target);
        }
    }

    private void affect(Char target) {
        switch (family) {
            case RODENT:
                target.damage(enhanced ? 12 : 7, this);
                if (target.isAlive()) BuffUtil.bleed(target, enhanced ? 12 : 7);
                if (enhanced && target.isAlive()) BuffUtil.poison(target, 6);
                break;
            case GNOLL:
                target.damage(enhanced ? 14 : 8, this);
                if (target.isAlive()) BuffUtil.cripple(target, enhanced ? 14 : 8);
                if (enhanced && target.isAlive()) BuffUtil.blind(target, 8);
                break;
            case SKELETON:
                target.damage(enhanced ? 16 : 9, this);
                if (target.isAlive()) BuffUtil.burn(target, enhanced ? 6f : 3f);
                if (enhanced && target.isAlive()) BuffUtil.cripple(target, 8);
                break;
            case SPIDER:
                target.damage(enhanced ? 12 : 7, this);
                if (target.isAlive()) BuffUtil.chill(target, enhanced ? 14 : 8);
                if (enhanced && target.isAlive()) BuffUtil.paralyse(target, 3);
                break;
            case DEMON:
                target.damage(enhanced ? 16 : 9, this);
                if (target.isAlive()) BuffUtil.weaken(target, enhanced ? 14 : 8);
                if (enhanced && target.isAlive()) BuffUtil.vulnerable(target, 10);
                break;
            case UNDEAD:
                target.damage(enhanced ? 16 : 9, this);
                if (target.isAlive()) BuffUtil.burn(target, enhanced ? 6f : 3f);
                if (enhanced && target.isAlive()) BuffUtil.corrode(target, 5, 3);
                break;
            case CONSTRUCT:
                target.damage(enhanced ? 14 : 8, this);
                if (target.isAlive()) BuffUtil.corrode(target, enhanced ? 7 : 4, enhanced ? 4 : 2);
                if (enhanced && target.isAlive()) BuffUtil.paralyse(target, 3);
                break;
            case ELEMENTAL:
                target.damage(enhanced ? 14 : 8, this);
                if (target.isAlive()) BuffUtil.chill(target, enhanced ? 16 : 10);
                if (enhanced && target.isAlive()) BuffUtil.paralyse(target, 3);
                break;
            default:
                break;
        }
    }

    @Override public boolean isSimilar(Item item) {
        return item instanceof EnemyCounterPotion
                && ((EnemyCounterPotion) item).family == family
                && ((EnemyCounterPotion) item).enhanced == enhanced
                && super.isSimilar(item);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(FAMILY, family.name());
        bundle.put(ENHANCED, enhanced);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains(FAMILY)) family = EnemyAlchemyAPI.Family.valueOf(bundle.getString(FAMILY));
        enhanced = bundle.getBoolean(ENHANCED);
        image = enhanced ? ItemSpriteSheet.ENEMY_COUNTER_ENHANCED : ItemSpriteSheet.ENEMY_COUNTER;
    }

    /** Small adapter keeps the effect table above readable and centralised. */
    private static final class BuffUtil {
        static void bleed(Char c, float level) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(c, Bleeding.class).set(level); }
        static void poison(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(c, Poison.class).set(duration); }
        static void cripple(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Cripple.class, duration); }
        static void blind(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Blindness.class, duration); }
        static void burn(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(c, Burning.class).reignite(c, duration); }
        static void chill(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Chill.class, duration); }
        static void paralyse(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Paralysis.class, duration); }
        static void weaken(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Weakness.class, duration); }
        static void vulnerable(Char c, float duration) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(c, Vulnerable.class, duration); }
        static void corrode(Char c, float duration, int damage) { com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(c, Corrosion.class).set(duration, damage); }
    }
}
