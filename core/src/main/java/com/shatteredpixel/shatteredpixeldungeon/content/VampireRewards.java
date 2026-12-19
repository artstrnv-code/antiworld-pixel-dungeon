// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.VampireWeapons;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.VampireArmors;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.DeadHand;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** Permanent class-specific rewards; random drops use the normal run unlock snapshot. */
public final class VampireRewards {
    private VampireRewards() {}
    public static final String MARK="sleeping_vampire";
    public static final Class<? extends Item>[] WEAPONS=new Class[]{VampireWeapons.TwilightSword.class,VampireWeapons.InfernalDagger.class,VampireWeapons.DeadHands.class,VampireWeapons.GoldenCredo.class,VampireWeapons.DonkeyJaw.class,VampireWeapons.BattleStone.class};
    public static final Class<? extends Item>[] ARMORS=new Class[]{VampireArmors.StalngornPlate.class,VampireArmors.LionSkin.class,VampireArmors.EmperorCloak.class,VampireArmors.BoarSkin.class,VampireArmors.GasMask.class,VampireArmors.Candibober.class};
    private static final Generator.Category[] POOLS={Generator.Category.WEP_T5,Generator.Category.WEP_T5,Generator.Category.WEP_T4,Generator.Category.WEP_T3,Generator.Category.WEP_T2,Generator.Category.WEP_T1};
    public static String id(Class<?> c){return "item."+RewardClassId.leaf(c);}
    private static void registerOne(Class<? extends Item> c,HeroClass hero,Generator.Category pool,int sprite,int weight){
        String id=id(c);
        MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss."+MARK,hero.name()));
        MetaGame.registerHeroMarkUnlock(id,MARK,hero);
        ContentGame.registerItem(id,pool,c,id,weight,RouteRegistry.always());
        Alpha71.ICONS.put(id,sprite);
    }
    public static void register(){
        MetaGame.registerMark(MARK,"boss."+MARK);
        for(int i=0;i<6;i++){
            registerOne(WEAPONS[i],HeroClass.valueOf(VampireGearRules.rewardHero(i,false)),POOLS[i],ItemSpriteSheet.VAMPIRE_GEAR_BASE+i,i==0?4:8);
            registerOne(ARMORS[i],HeroClass.valueOf(VampireGearRules.rewardHero(i,true)),Generator.Category.ARMOR,ItemSpriteSheet.VAMPIRE_GEAR_BASE+6+i,i==0?4:8);
        }
        Bestiary.registerFork(Bestiary.ALLY,DeadHand.class);
    }
}
