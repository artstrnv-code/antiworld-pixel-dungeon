package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PhantomTome;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.PhantomCookbook;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WallSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SwissKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

public final class CommanderRewards {
 private CommanderRewards(){}
 public static final String WALL="item.commander_wall", KNIFE="item.commander_knife", DOUBLE="feature.commander_double", BLOOD="feature.commander_blood";
 public static boolean opened(String id){return ContentGame.enabled() && ContentGame.unlockedForRun(id);}
 private static void unlock(String id, HeroClass hero){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss.old_commander",hero.name()));MetaGame.registerHeroMarkUnlock(id,"old_commander",hero);}
 public static void register(){
 unlock(WALL,HeroClass.WARRIOR);unlock(KNIFE,HeroClass.TAINTED_WARRIOR);unlock(DOUBLE,HeroClass.MAGE);unlock(BLOOD,HeroClass.TAINTED_MAGE);
 Alpha71.ICONS.put(WALL,ItemSpriteSheet.SCROLL_SLIVSHA);Alpha71.ICONS.put(KNIFE,ItemSpriteSheet.WHIP);Alpha71.ICONS.put(DOUBLE,ItemSpriteSheet.POTION_CRIMSON);Alpha71.ICONS.put(BLOOD,ItemSpriteSheet.MAGIC_BLOOD);
 ContentGame.registerCraftedItem(WALL,WallSpell.class);ContentGame.registerCraftedItem(KNIFE,SwissKnife.class);
 unlock("item.tarot_priestess",HeroClass.HUNTRESS);ContentGame.registerCraftedItem("item.tarot_priestess",TarotCard.Priestess.class);Alpha71.ICONS.put("item.tarot_priestess",ItemSpriteSheet.TAROT_BASE+0);
 unlock("item.tarot_reversedpriestess",HeroClass.TAINTED_HUNTRESS);ContentGame.registerCraftedItem("item.tarot_reversedpriestess",TarotCard.ReversedPriestess.class);Alpha71.ICONS.put("item.tarot_reversedpriestess",ItemSpriteSheet.TAROT_BASE+1);
 unlock("item.tarot_death",HeroClass.ROGUE);ContentGame.registerCraftedItem("item.tarot_death",TarotCard.Death.class);Alpha71.ICONS.put("item.tarot_death",ItemSpriteSheet.TAROT_BASE+2);
 unlock("item.tarot_reverseddeath",HeroClass.TAINTED_ROGUE);ContentGame.registerCraftedItem("item.tarot_reverseddeath",TarotCard.ReversedDeath.class);Alpha71.ICONS.put("item.tarot_reverseddeath",ItemSpriteSheet.TAROT_BASE+3);
 unlock("item.tarot_lovers",HeroClass.DUELIST);ContentGame.registerCraftedItem("item.tarot_lovers",TarotCard.Lovers.class);Alpha71.ICONS.put("item.tarot_lovers",ItemSpriteSheet.TAROT_BASE+4);
 unlock("item.tarot_reversedlovers",HeroClass.TAINTED_DUELIST);ContentGame.registerCraftedItem("item.tarot_reversedlovers",TarotCard.ReversedLovers.class);Alpha71.ICONS.put("item.tarot_reversedlovers",ItemSpriteSheet.TAROT_BASE+5);
 unlock("item.tarot_hierophant",HeroClass.CLERIC);ContentGame.registerCraftedItem("item.tarot_hierophant",TarotCard.Hierophant.class);Alpha71.ICONS.put("item.tarot_hierophant",ItemSpriteSheet.TAROT_BASE+6);
 unlock("item.tarot_reversedhierophant",HeroClass.TAINTED_CLERIC);ContentGame.registerCraftedItem("item.tarot_reversedhierophant",TarotCard.ReversedHierophant.class);Alpha71.ICONS.put("item.tarot_reversedhierophant",ItemSpriteSheet.TAROT_BASE+7);
 ContentGame.registerCraftedItem("item.phantom_tome",PhantomTome.class);ContentGame.registerCraftedItem("item.phantom_cookbook",PhantomCookbook.class);
 }
 public static Item randomCard(){ArrayList<Class<? extends TarotCard>> pool=new ArrayList<>();
 if(opened("item.tarot_priestess"))pool.add(TarotCard.Priestess.class);
 if(opened("item.tarot_reversedpriestess"))pool.add(TarotCard.ReversedPriestess.class);
 if(opened("item.tarot_death"))pool.add(TarotCard.Death.class);
 if(opened("item.tarot_reverseddeath"))pool.add(TarotCard.ReversedDeath.class);
 if(opened("item.tarot_lovers"))pool.add(TarotCard.Lovers.class);
 if(opened("item.tarot_reversedlovers"))pool.add(TarotCard.ReversedLovers.class);
 if(opened("item.tarot_hierophant"))pool.add(TarotCard.Hierophant.class);
 if(opened("item.tarot_reversedhierophant"))pool.add(TarotCard.ReversedHierophant.class);
 LastSurvivorRewards.addCards(pool);CastleRewards.addCards(pool);TarotRewards.addCards(pool);
 return pool.isEmpty() || Random.Float()>=.12f ? null : Reflection.newInstance(Random.element(pool));}
 private static int lootDelta(){int n=0;if(Dungeon.hero==null)return n;TarotCard.NextFloor b=Dungeon.hero.buff(TarotCard.NextFloor.class);if(b==null||b.source==Dungeon.depth+1000*Dungeon.branch)return n;int result=b.penalty+(b.chances>0 && Random.Float()<1-Math.pow(.8,b.chances)?2:0);b.detach();return result;}
 public static int loot(int n){return Math.max(0,n+lootDelta());}
 /** Special floors do not use the regular loot budget. Never delete progression items. */
 public static void decorateSpecial(Level level){
  if((level instanceof RegularLevel && !(level instanceof LastShopLevel) && !(level instanceof MiningLevel) && !(level instanceof VaultLevel)) || level instanceof DeadEndLevel)return;
  Random.pushGenerator(Dungeon.seedCurDepth() ^ 0x5A17CA4DL);
  try{
   int delta=lootDelta();
   if(!Dungeon.bossLevel() && !(level instanceof LastShopLevel)){
    Item card=randomCard();if(card!=null)place(level,card);
   }
   if(opened(DOUBLE))for(Heap heap:level.heaps.valueList())if(heap.type!=Heap.Type.FOR_SALE)for(Item item:heap.items)doublePotion(item);
   for(int i=0;i<delta;i++)place(level,Generator.randomUsingDefaults());
   for(int i=0;i< -delta;i++){
    ArrayList<Heap> choices=new ArrayList<>();for(Heap heap:level.heaps.valueList())if(heap.type==Heap.Type.HEAP&&heap.items.size()==1){Item item=heap.peek();if((item instanceof Potion&&!(item instanceof PotionOfStrength))||(item instanceof Scroll&&!(item instanceof ScrollOfUpgrade)))choices.add(heap);}
    if(choices.isEmpty())break;Heap chosen=Random.element(choices);level.heaps.remove(chosen.pos);
   }
  }finally{Random.popGenerator();}
 }
 private static void place(Level level,Item item){if(item==null)return;ArrayList<Integer> cells=new ArrayList<>();for(int c=0;c<level.length();c++)if(level.insideMap(c)&&level.passable[c]&&!level.pit[c]&&!level.avoid[c]&&level.heaps.get(c)==null&&level.traps.get(c)==null&&level.findMob(c)==null&&level.getTransition(c)==null)cells.add(c);if(!cells.isEmpty())level.drop(item,Random.element(cells));}
 public static Item doublePotion(Item i){if(i instanceof Potion && i.quantity()==1 && !(i instanceof PotionOfStrength) && opened(DOUBLE) && Random.Float()<.15f)i.quantity(2);return i;}
}
