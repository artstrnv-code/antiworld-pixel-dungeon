// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.*;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
/** Account unlocks are captured by ContentGame at the start of each run. */
public final class CastleRewards {
 private CastleRewards(){}
 public static final Class<? extends Ring>[] RINGS=new Class[]{RingOfSlowing.class,RingOfNature.class,RingOfEpoch.class,RingOfMagic.class,RingOfGigantism.class,RingOfInformation.class};
 private static final HeroClass[] HEROES={HeroClass.DUELIST,HeroClass.HUNTRESS,HeroClass.ROGUE,HeroClass.MAGE,HeroClass.WARRIOR,HeroClass.CLERIC};
 private static final HeroClass[] TAINTED={HeroClass.TAINTED_WARRIOR,HeroClass.TAINTED_MAGE,HeroClass.TAINTED_ROGUE,HeroClass.TAINTED_HUNTRESS,HeroClass.TAINTED_DUELIST,HeroClass.TAINTED_CLERIC};
 private static final Class<? extends TarotCard>[] CARDS=new Class[]{TarotCard.WheelOfFortune.class,TarotCard.ReversedWheelOfFortune.class,TarotCard.Devil.class,TarotCard.ReversedDevil.class,TarotCard.Moon.class,TarotCard.ReversedMoon.class};
 public static String id(Class<?> c){return "item."+(TarotCard.class.isAssignableFrom(c)?"tarot_":"")+RewardClassId.leaf(c);}
 private static void unlock(String id,HeroClass hero){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss.walking_castle",hero.name()));MetaGame.registerHeroMarkUnlock(id,"walking_castle",hero);}
 public static boolean available(Class<?> c){for(Class<?> r:RINGS)if(c==r)return CommanderRewards.opened(id(c));return true;}
 public static void register(){MetaGame.registerMark("walking_castle","boss.walking_castle");
  for(int i=0;i<6;i++){String id=id(RINGS[i]);unlock(id,HEROES[i]);ContentGame.registerDeckRing(id,RINGS[i],id);Alpha71.ICONS.put(id,ItemSpriteSheet.V7_RING_BASE+i);
   id=id(CARDS[i]);unlock(id,TAINTED[i]);ContentGame.registerCraftedItem(id,CARDS[i]);com.shatteredpixel.shatteredpixeldungeon.journal.Catalog.registerFork(com.shatteredpixel.shatteredpixeldungeon.journal.Catalog.TAROT,CARDS[i]);Alpha71.ICONS.put(id,ItemSpriteSheet.V7_TAROT_BASE+i);}
 }
 public static void addCards(ArrayList<Class<? extends TarotCard>> pool){for(Class<? extends TarotCard> c:CARDS)if(CommanderRewards.opened(id(c)))pool.add(c);}
}
