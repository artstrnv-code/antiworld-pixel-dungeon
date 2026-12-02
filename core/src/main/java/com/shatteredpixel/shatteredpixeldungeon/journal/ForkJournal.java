// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.journal;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import java.lang.reflect.Modifier;
import java.util.*;
/** Explicit bestiary groups plus automatic inclusion of registered extension items. */
public final class ForkJournal {
    private ForkJournal(){}
    private static boolean concrete(Class<?> c){if(!Modifier.isPublic(c.getModifiers())||Modifier.isAbstract(c.getModifiers()))return false;try{c.getConstructor();return true;}catch(NoSuchMethodException e){return false;}}
    private static void item(Class<?> c){if(!Item.class.isAssignableFrom(c)||!concrete(c))return;
        Catalog cat=MeleeWeapon.class.isAssignableFrom(c)?Catalog.MELEE_WEAPONS:MissileWeapon.class.isAssignableFrom(c)?Catalog.THROWN_WEAPONS:Armor.class.isAssignableFrom(c)?Catalog.ARMOR:Wand.class.isAssignableFrom(c)?Catalog.WANDS:Ring.class.isAssignableFrom(c)?Catalog.RINGS:Artifact.class.isAssignableFrom(c)?Catalog.ARTIFACTS:Trinket.class.isAssignableFrom(c)?Catalog.TRINKETS:ExoticPotion.class.isAssignableFrom(c)?Catalog.EXOTIC_POTIONS:Potion.class.isAssignableFrom(c)?Catalog.POTIONS:ExoticScroll.class.isAssignableFrom(c)?Catalog.EXOTIC_SCROLLS:Scroll.class.isAssignableFrom(c)?Catalog.SCROLLS:Plant.Seed.class.isAssignableFrom(c)?Catalog.SEEDS:Runestone.class.isAssignableFrom(c)?Catalog.STONES:Bomb.class.isAssignableFrom(c)?Catalog.BOMBS:Food.class.isAssignableFrom(c)?Catalog.FOOD:EquipableItem.class.isAssignableFrom(c)?Catalog.MISC_EQUIPMENT:Catalog.MISC_CONSUMABLES;
        Catalog.registerFork(cat,c);
    }
    private static void group(Bestiary cat,Class<?>... types){for(Class<?> c:types)if(concrete(c)&&Mob.class.isAssignableFrom(c))Bestiary.registerFork(cat,c);}
    private static void family(Bestiary cat,Class<?>... types){for(Class<?> type:types)group(cat,type.getDeclaredClasses());}
    public static void register(){
        for(Class<?> c:ContentGame.registeredItems().keySet())item(c);
        extraItems();
        group(Bestiary.BOSSES,IceGolem.class,Harikoto.class,BreedingMachine.class,IndorBoss.class,BarberBoss.class,YouBoss.class,Vanishing.class,GnomeMobs.Wizard.class,ServerMobs.Server.class,TearsBosses.King.class,TearsBosses.Gardener.class);
        group(Bestiary.REGIONAL,Multirat.class,RatArcher.class,RatMage.class,DM50.class,AngryThief.class,BurntSkeleton.class,StiffGnoll.class,FrozenSlime.class,FungalCore.class,FungalSentry.class,FungalSpinner.class,IceImp.class,Zombie.class,Devilberry.class);
        group(Bestiary.RARE,BlackestBandit.class,CriminalShadow.class,Destroyer.class,TearsMobs.Acromant.class);
        group(Bestiary.QUEST,FrozenRat.class,PetrifiedTrickster.class,SteelCrab.class,HostileNPC.class,GnomeRocker.Keykeeper.class);
        group(Bestiary.NEUTRAL,HardMobs.Snail.class,HardMobs.Snowball.class,BonusMobs.Snail.class,BonusMobs.SlimySnail.class,BonusMobs.Phagocyte.class,FrozenRatKing.class,ChainedSkeleton.class,RatMerchant.class,DwarfScientist.class,GnomeRocker.class,ForgeMobs.Core.class,VoidStatue.class,VoidStatue.Item.class);
        family(Bestiary.NEUTRAL,ParadiseNPC.class);
        group(Bestiary.ALLY,FungalMob.class,FungalMob.Rat.class,FungalMob.Gnoll.class,FungalMob.Special.class,MiniCanAlly.class);
        family(Bestiary.REGIONAL,DinosaurMob.class,GnomeMobs.class,ForgeMobs.class,ServerMobs.class,ShadowMobs.class,MirrorMobs.class,HardMobs.class,BonusMobs.class,TearsMobs.class);

    }
    private static void extraItems(){
        item(com.shatteredpixel.shatteredpixeldungeon.items.AlchemistGun.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.DemonMask.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.DwarvenHardReset.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.InfinityBox.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.SealedBubble.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.SporeBag.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmorPlus.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.armor.LightFungalGrowths.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.ForgetMeNot.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PoundOfFlesh.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SuperBrewer.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.AmberMosquito.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.CookerFryer.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FlashingBomb.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.FocusedFireWand.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.Mutagen.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.RedLightBulb.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.Chili.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.CorruptedLiqueur.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.CursedFreedomShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.DevilPineapple.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.GhostKettlebell.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.GlassShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.ImmortalityShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.Kombucha.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.MagicLunch.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.MushroomMoonshine.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.Sake.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.SpoiledAle.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.SuperFood.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.Twix.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.food.Wine.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.heretic.AnarchistCookbook.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.heretic.DarknessShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.keys.RedKey.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.quest.MaskShards.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.quest.PutridChunk.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.quest.RockerGuitar.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.Cannon.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.MiniCan.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.PureOil.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotPart.Gears.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotPart.Metal.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotPart.Screws.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotPart.Stones.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.SolderingIron.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.robot.SteamShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.Earth.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.Freedom.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.Mirror.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.Power.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.Sky.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.shards.IndorShard.WeaponShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.spells.AtomicSpell.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.spells.DefiledShard.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.spells.EnchantedFlute.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.spells.MagicBlood.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.trinkets.HatefulHell.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.trinkets.MeatCube.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.wands.PermanentlyCursedWand.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BarberComb.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.BarberScissors.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Excalibur.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.HereticKnife.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Kettlebell.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LightGlove.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Ogribator.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.BarberBolt.class);
        item(com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HereticCross.class);
    }
}
