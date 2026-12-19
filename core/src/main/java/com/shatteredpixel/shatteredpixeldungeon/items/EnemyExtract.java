package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.EnemyAlchemyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/** A run-local potion made from three enemy materials. */
public class EnemyExtract extends Potion {
    private static final String FAMILY = "enemy_extract_family";
    private static final String QUINT = "enemy_extract_quint";

    private EnemyAlchemyAPI.Family family = EnemyAlchemyAPI.Family.GENERIC;
    private boolean quintessence;

    public EnemyExtract() { }

    public EnemyExtract(EnemyAlchemyAPI.Family family, boolean quintessence) {
        this.family = family;
        this.quintessence = quintessence;
        image = quintessence ? ItemSpriteSheet.ENEMY_QUINTESSENCE : ItemSpriteSheet.ENEMY_EXTRACT;
    }

    public EnemyAlchemyAPI.Family family() { return family; }
    public boolean quintessence() { return quintessence; }

    @Override public boolean isKnown() { return true; }
    @Override public String name() {
        String familyName = Messages.get(EnemyResource.class, family.key);
        return Messages.get(EnemyExtract.class, quintessence ? "quint_name" : "extract_name", familyName);
    }
    @Override public String desc() {
        return Messages.get(EnemyExtract.class, quintessence ? "quint_desc" : "extract_desc");
    }

    @Override public void apply(Hero hero) {
        EnemyAlchemyAPI.consume(hero, family, quintessence);
        identify();
    }

    @Override public boolean isSimilar(Item item) {
        return item instanceof EnemyExtract
                && ((EnemyExtract) item).family == family
                && ((EnemyExtract) item).quintessence == quintessence
                && super.isSimilar(item);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(FAMILY, family.name());
        bundle.put(QUINT, quintessence);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains(FAMILY)) family = EnemyAlchemyAPI.Family.valueOf(bundle.getString(FAMILY));
        quintessence = bundle.getBoolean(QUINT);
        image = quintessence ? ItemSpriteSheet.ENEMY_QUINTESSENCE : ItemSpriteSheet.ENEMY_EXTRACT;
    }
}
