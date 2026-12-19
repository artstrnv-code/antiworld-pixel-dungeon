package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;

/** The ordinary, boss-based unlock half of the Tarot deck. */
public final class TarotRewards {
    private TarotRewards() {}

    private static final Class<? extends TarotCard>[] CARDS = new Class[]{
            TarotCard.Sun.class, TarotCard.ReversedSun.class,
            TarotCard.Emperor.class, TarotCard.ReversedEmperor.class,
            TarotCard.Strength.class, TarotCard.ReversedStrength.class,
            TarotCard.Hermit.class, TarotCard.ReversedHermit.class,
            TarotCard.Justice.class, TarotCard.ReversedJustice.class,
            TarotCard.Star.class, TarotCard.ReversedStar.class,
            TarotCard.Temperance.class, TarotCard.ReversedTemperance.class,
            TarotCard.Tower.class, TarotCard.ReversedTower.class,
            TarotCard.World.class, TarotCard.ReversedWorld.class
    };

    private static final String[] EVENTS = {
            "boss.goo", "boss.tengu", "boss.dm300", "boss.dwarf_king", "boss.yog",
            "boss.ice_golem", "boss.multirat", "boss.gnome_wizard", "boss.indor_smith", "boss.barber",
            "boss.harikoto", "boss.breeding_machine", "boss.you", "boss.vanishing", "boss.alien_guardian",
            "boss.old_commander", "boss.last_survivor", "boss.walking_castle"
    };

    public static String id(Class<?> card) { return "item.tarot_" + RewardClassId.leaf(card); }

    public static void register() {
        for (int i = 0; i < CARDS.length; i++) {
            String id = id(CARDS[i]);
            String event = EVENTS[i];
            MetaGame.registerUnlock(new MetaProgress.Unlock(id, e -> event.equals(e.id), event, null, false));
            ContentGame.registerCraftedItem(id, CARDS[i]);
            Catalog.registerFork(Catalog.TAROT, CARDS[i]);
            Alpha71.ICONS.put(id, ItemSpriteSheet.extraTarot(i));
        }
    }

    public static void addCards(ArrayList<Class<? extends TarotCard>> pool) {
        for (Class<? extends TarotCard> card : CARDS) if (CommanderRewards.opened(id(card))) pool.add(card);
    }
}
