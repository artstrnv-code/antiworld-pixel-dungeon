package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MeatCube;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.Locale;
/** Central registry and hooks for the twelve class-specific rewards. */
public final class BarberUnlocks {
 public static String id(HeroClass c){return "barber."+c.name().toLowerCase(Locale.ROOT);}
 public static boolean open(HeroClass c){return ContentGame.unlockedForRun(id(c));}
 public static void register(){
  for(HeroClass c:HeroClass.publicHeroes()){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id(c),"boss.barber",c.name()));Alpha71.ICONS.put(id(c),ItemSpriteSheet.BARBER_SCISSORS);}
  MetaGame.registerMark("barber","boss.barber");
  ContentGame.registerItem("item.barber_scissors",Generator.Category.WEP_T3,BarberScissors.class,id(HeroClass.WARRIOR),100,RouteRegistry.always());
  ContentGame.registerItem("item.barber_comb",Generator.Category.WEP_T4,BarberComb.class,id(HeroClass.TAINTED_WARRIOR),100,RouteRegistry.always());
  ContentGame.registerItem("item.ogribator",Generator.Category.WEP_T5,Ogribator.class,id(HeroClass.TAINTED_HUNTRESS),100,RouteRegistry.always());
  ContentGame.registerItem("item.meat_cube",Generator.Category.TRINKET,MeatCube.class,id(HeroClass.TAINTED_CLERIC),100,RouteRegistry.always());
 }
 public static int energy(Item i){return i instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion&&open(HeroClass.MAGE)?i.quantity():0;}
 public static int strength(){return open(HeroClass.TAINTED_MAGE)&&Random.Int(5)==0?2:1;}
 private static final ThreadLocal<Boolean> potion=ThreadLocal.withInitial(()->false);
 public static void potion(boolean active){potion.set(active);}
 public static float duration(Char target,Buff buff,float d){if(target!=Dungeon.hero)return d;if(potion.get()&&open(HeroClass.ROGUE)&&d>0)d+=1;if(buff.type==Buff.buffType.NEGATIVE&&open(HeroClass.CLERIC))d=Math.max(0,d-1);return d;}
 public static Key key(){if(Dungeon.level!=null){for(int t:Dungeon.level.map)if(t==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.LOCKED_DOOR)return new IronKey(Dungeon.depth,Dungeon.branch);for(com.shatteredpixel.shatteredpixeldungeon.items.Heap h:Dungeon.level.heaps.valueList())if(h.type==com.shatteredpixel.shatteredpixeldungeon.items.Heap.Type.LOCKED_CHEST)return new GoldenKey(Dungeon.depth,Dungeon.branch);}return new IronKey(Dungeon.depth,Dungeon.branch);}
}
