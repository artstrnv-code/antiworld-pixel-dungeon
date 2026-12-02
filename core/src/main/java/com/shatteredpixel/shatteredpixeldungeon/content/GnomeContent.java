package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrismShard;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfMana;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfLight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfKnowledge;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfUndergroundWaters;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDeterministicChaos;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Continuation of branch 2. Depth 15 reserves the future Forge of Wishes. */
public final class GnomeContent {
 public static final String REGION="gnome_mines", ENTER="gnome_mines.enter", RETURN="gnome_mines.return", BOSS="gnome_wizard", MANA="item.gnome_mana", KNOWLEDGE="item.gnome_knowledge", CHAOS="item.gnome_chaos";
 private GnomeContent(){}
 public static String floor(int d){return REGION+"."+d;}public static String down(int d){return REGION+".down."+d;}public static String up(int d){return REGION+".up."+d;}
 public static boolean opened(String id){return ContentGame.enabled()&&ContentGame.unlockedForRun(id);}
 public static void register(){
  RouteGame.registerRegion(REGION);
  for(int d=11;d<=15;d++)RouteGame.registerFloor(new RouteRegistry.Floor<>(floor(d),REGION,new RouteRegistry.Address(d,RatCityContent.BRANCH),d==15,false,d==15?GnomeBossLevel::new:GnomeRegularLevel::new));
  RouteGame.registerRoute(new RouteRegistry.Route(ENTER,RatCityContent.floor(10),floor(11),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.after("boss.multirat")));
  RouteGame.registerRoute(new RouteRegistry.Route(RETURN,floor(11),RatCityContent.floor(10),"gnome_mines.door",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));
  for(int d=11;d<15;d++){RouteGame.registerRoute(new RouteRegistry.Route(down(d),floor(d),floor(d+1),"entry",RouteRegistry.Direction.DESCEND,RouteRegistry.always()));RouteGame.registerRoute(new RouteRegistry.Route(up(d+1),floor(d+1),floor(d),"exit",RouteRegistry.Direction.ASCEND,RouteRegistry.always()));}
  RouteGame.registerBoss(BOSS,floor(15));RouteGame.registerLocalFall(floor(15));RouteGame.registerEntryMigration(RatCityContent.floor(10),GnomeContent::migrateRatExit);
  MetaGame.registerUnlock(new MetaProgress.Unlock(MANA,e->e.id.equals("boss."+BOSS)));
  MetaGame.registerUnlock(new MetaProgress.Unlock(KNOWLEDGE,e->false));
  MetaGame.registerUnlock(new MetaProgress.Unlock(CHAOS,e->e.id.equals("gnome_wizard.no_subclass")));
  Alpha71.ICONS.put(MANA,ItemSpriteSheet.POTION_TOURMALINE);Alpha71.ICONS.put(KNOWLEDGE,ItemSpriteSheet.SCROLL_UKGUR);Alpha71.ICONS.put(CHAOS,ItemSpriteSheet.STONE_CHAOS);
  ContentGame.registerItem("item.potion_of_mana",Generator.Category.POTION,PotionOfMana.class,MANA,8,RouteRegistry.always());
  ContentGame.registerItem("item.scroll_of_knowledge",Generator.Category.SCROLL,ScrollOfKnowledge.class,KNOWLEDGE,8,RouteRegistry.always());
  ContentGame.registerItem("item.deterministic_chaos",Generator.Category.STONE,StoneOfDeterministicChaos.class,CHAOS,6,RouteRegistry.always());
  ContentGame.registerCraftedItem("item.potion_of_light",PotionOfLight.class);ContentGame.registerCraftedItem("item.underground_waters",ScrollOfUndergroundWaters.class);ContentGame.registerCraftedItem("item.prism_shard",PrismShard.class);
 }
 /** Migrate the old inert exit without touching the ordinary Caves staircase. */
 public static void migrateRatExit(Level l){for(LevelTransition t:l.transitions)if("rat_city.future".equals(t.forkReserved)){t.forkReserved=null;RouteGame.anchor(RouteGame.bind(l,t,ENTER),"gnome_mines.door");}}
}
