// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.MinerArtifacts;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MinerTrinkets;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Great Autominer rewards use the existing account and run unlock registries. */
public final class MinerRewards {
    private MinerRewards(){}
    public static final String MARK="great_autominer";
    public static final Class<? extends Item>[] ARTIFACTS=new Class[]{MinerArtifacts.HandCannon.class,MinerArtifacts.StalngornSling.class,MinerArtifacts.CharmingRattle.class,MinerArtifacts.Pedometer.class,MinerArtifacts.SeedLauncher.class,MinerArtifacts.WeddingDove.class};
    public static final Class<? extends Item>[] TRINKETS=new Class[]{MinerTrinkets.VLCFA.class,MinerTrinkets.AdvertisingPoster.class,MinerTrinkets.Syrniki.class,MinerTrinkets.BichPacket.class,MinerTrinkets.CategoryYMeat.class,MinerTrinkets.Ossification.class};
    public static String id(Class<?> c){return "item."+RewardClassId.leaf(c);}
    public static boolean available(Class<?> c){return CommanderRewards.opened(id(c));}
    public static void register(){ContentGame.registerCraftedItem("item.ragnarokbag",com.shatteredpixel.shatteredpixeldungeon.items.bags.RagnarokBag.class);MetaGame.registerMark(MARK,"boss."+MARK);for(int i=0;i<6;i++){registerOne(ARTIFACTS[i],HeroClass.valueOf(VampireGearRules.rewardHero(i,false)),Generator.Category.ARTIFACT,i);registerOne(TRINKETS[i],HeroClass.valueOf(VampireGearRules.rewardHero(i,true)),Generator.Category.TRINKET,6+i);}}
    private static void registerOne(Class<? extends Item> c,HeroClass h,Generator.Category category,int icon){String id=id(c);MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss."+MARK,h.name()));MetaGame.registerHeroMarkUnlock(id,MARK,h);ContentGame.registerItem(id,category,c,id,8,RouteRegistry.always());Alpha71.ICONS.put(id,ItemSpriteSheet.MINER_REWARD_BASE+icon);}
}
