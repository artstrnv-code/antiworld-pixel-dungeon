// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import com.shatteredpixel.shatteredpixeldungeon.plants.Devilberry;
import java.util.Map;
/** Registration of the alternative prison, independently of the sewer variant. */
public final class GehennaContent {
 public static final String ID="region.gehenna";
 public static boolean selected(){return ContentGame.regionVariantSelected(ID);}
 public static void register(){
  ContentGame.registerRegionVariant(ID,"prison",Map.of("prison.6",GehennaLevel.First.class,"prison.7",GehennaLevel.Second.class,"prison.8",GehennaLevel.Third.class,"prison.9",GehennaLevel.Fourth.class,"prison.10",GehennaBossLevel.class),null,100);
  ContentGame.registerBossForVariant("harikoto","prison.10",GehennaBossLevel.class);
  for(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass hero:com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.publicHeroes()) if(hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_WARRIOR && hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_MAGE && hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_ROGUE && hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_HUNTRESS && hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_DUELIST && hero!=com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.TAINTED_CLERIC) com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame.registerUnlock(com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress.Unlock.forHeroEvent("harikoto."+hero.name().toLowerCase(java.util.Locale.ROOT),"boss.harikoto",hero.name()));
  ContentGame.registerCraftedItem("item.demon_mask",DemonMask.class);
  ContentGame.registerCraftedItem("item.red_key",RedKey.class);
  ContentGame.registerCraftedItem("item.putrid_chunk",PutridChunk.class);
  ContentGame.registerCraftedItem("item.devilberry_seed",Devilberry.Seed.class);
 }
 private GehennaContent(){}
}
