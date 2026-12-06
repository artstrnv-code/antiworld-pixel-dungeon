package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.PhantomMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
/** Independent unlocks; shares the existing tarot generation pool. */
public final class LastSurvivorRewards {
 private LastSurvivorRewards(){}
 private static final Class<? extends TarotCard>[] CARDS = new Class[]{TarotCard.Fool.class,TarotCard.ReversedFool.class,TarotCard.Magician.class,TarotCard.ReversedMagician.class,TarotCard.Chariot.class,TarotCard.ReversedChariot.class,TarotCard.HangedMan.class,TarotCard.ReversedHangedMan.class,TarotCard.Empress.class,TarotCard.ReversedEmpress.class,TarotCard.Judgement.class,TarotCard.ReversedJudgement.class};
 private static final HeroClass[] HEROES = {HeroClass.WARRIOR,HeroClass.TAINTED_WARRIOR,HeroClass.MAGE,HeroClass.TAINTED_MAGE,HeroClass.HUNTRESS,HeroClass.TAINTED_HUNTRESS,HeroClass.ROGUE,HeroClass.TAINTED_ROGUE,HeroClass.DUELIST,HeroClass.TAINTED_DUELIST,HeroClass.CLERIC,HeroClass.TAINTED_CLERIC};
 private static String id(int i){return "item.tarot_"+CARDS[i].getSimpleName().toLowerCase(java.util.Locale.ROOT);}
 public static void register(){for(int i=0;i<CARDS.length;i++){
 String id=id(i); MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss.last_survivor",HEROES[i].name()));
 MetaGame.registerHeroMarkUnlock(id,"last_survivor",HEROES[i]); ContentGame.registerCraftedItem(id,CARDS[i]); Alpha71.ICONS.put(id,ItemSpriteSheet.lastSurvivorTarot(i));
 } ContentGame.registerCraftedItem("item.phantom_magic_missile",PhantomMagicMissile.class);}
 public static void addCards(ArrayList<Class<? extends TarotCard>> pool){for(int i=0;i<CARDS.length;i++)if(CommanderRewards.opened(id(i)))pool.add(CARDS[i]);}
}
