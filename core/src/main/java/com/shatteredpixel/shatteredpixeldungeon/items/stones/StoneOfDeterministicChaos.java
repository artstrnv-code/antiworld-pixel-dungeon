package com.shatteredpixel.shatteredpixeldungeon.items.stones;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;
import java.util.ArrayList;
/** Random native stone effect, no recursive chaos. Inventory effects use the items at the target. */
public class StoneOfDeterministicChaos extends Runestone {
 public static final String AC_USE="USE";
 {image=ItemSpriteSheet.STONE_CHAOS;defaultAction=AC_USE;}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(AC_USE);return a;}
 @Override public void execute(Hero h,String action){super.execute(h,action);if(AC_USE.equals(action)&&h.buff(MagicImmune.class)==null&&h.belongings.contains(this)){detach(h.belongings.backpack);activate(h.pos);Catalog.countUse(getClass());Talent.onRunestoneUsed(h,h.pos,getClass());Invisibility.dispel();h.spendAndNext(1f);}}
 @Override protected void activate(int cell){
  Class<?> type=Random.element(Generator.Category.STONE.classes);if(type==null)return;
  Runestone stone=(Runestone)Reflection.newInstance(type);if(stone==null)return;stone.anonymize();
  if(!(stone instanceof InventoryStone)){
   // Native sleep and fear intentionally exclude the hero; chaos can target the hero as requested.
   if(cell==curUser.pos&&stone instanceof StoneOfDeepSleep){Buff.affect(curUser,MagicalSleep.class);return;}
   if(cell==curUser.pos&&stone instanceof StoneOfFear){Buff.affect(curUser,Terror.class,Terror.DURATION).object=curUser.id();return;}
   stone.activate(cell);return;
  }
  ArrayList<Item> pool=new ArrayList<>();if(cell==curUser.pos){for(Item i:curUser.belongings)pool.add(i);}else{Heap heap=Dungeon.level.heaps.get(cell);if(heap!=null)pool.addAll(heap.items);}
  InventoryStone inventory=(InventoryStone)stone;pool.removeIf(i->!inventory.usableOnItem(i));if(pool.isEmpty())return;Item i=Random.element(pool);
  if(stone instanceof StoneOfDetectMagic)i.cursedKnown=true;
  else if(stone instanceof StoneOfIntuition){if(Random.Int(2)==0)i.identify();}
  else if(stone instanceof StoneOfEnchantment){if(i instanceof Weapon)((Weapon)i).enchant();else if(i instanceof Armor)((Armor)i).inscribe();}
  else if(stone instanceof StoneOfAugmentation){if(i instanceof Weapon)((Weapon)i).augment=Random.element(Weapon.Augment.values());else if(i instanceof Armor)((Armor)i).augment=Random.element(Armor.Augment.values());}
  updateQuickslot();
 }
}
