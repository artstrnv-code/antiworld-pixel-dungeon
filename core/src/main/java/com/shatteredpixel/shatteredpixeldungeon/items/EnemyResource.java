package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.content.EnemyAlchemyAPI;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/** Stackable common or rare material dropped by hostile mobs. */
public class EnemyResource extends Item {
    private static final String FAMILY = "enemy_resource_family";
    private static final String RARE = "enemy_resource_rare";

    private EnemyAlchemyAPI.Family family = EnemyAlchemyAPI.Family.GENERIC;
    private boolean rare;

    { stackable = true; }

    public EnemyResource() { }

    public EnemyResource(EnemyAlchemyAPI.Family family, boolean rare) {
        this.family = family;
        this.rare = rare;
        image = rare && family.rareImage >= 0 ? family.rareImage : family.image;
    }

    public EnemyAlchemyAPI.Family family() { return family; }
    public boolean rare() { return rare; }

    @Override public String name() {
        return Messages.get(EnemyResource.class, rare ? family.rareKey : family.key);
    }

    @Override public String desc() {
        return Messages.get(EnemyResource.class, rare ? "rare_desc" : "common_desc");
    }

    @Override public boolean isSimilar(Item item) {
        return item instanceof EnemyResource
                && ((EnemyResource) item).family == family
                && ((EnemyResource) item).rare == rare
                && super.isSimilar(item);
    }

    @Override public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(FAMILY, family.name());
        bundle.put(RARE, rare);
    }

    @Override public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        if (bundle.contains(FAMILY)) family = EnemyAlchemyAPI.Family.valueOf(bundle.getString(FAMILY));
        rare = bundle.getBoolean(RARE);
        image = rare && family.rareImage >= 0 ? family.rareImage : family.image;
    }
}
