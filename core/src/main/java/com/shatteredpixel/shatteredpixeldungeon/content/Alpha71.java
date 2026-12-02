// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteRegistry;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.shards.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Locale;
/** ALPHA 7.1 extension registry. Run pools use a snapshot of global unlocks. */
public final class Alpha71 {
    private Alpha71(){}
    public static final String[] HEROES={"warrior","mage","rogue","huntress","duelist","cleric"};
    public static final String[] SHARDS={"freedom","power","mirror","earth","weapon","sky"};
    public static final Class<?>[] TYPES={IndorShard.Freedom.class,IndorShard.Power.class,IndorShard.Mirror.class,IndorShard.Earth.class,IndorShard.WeaponShard.class,IndorShard.Sky.class};
    public static final Map<String,Integer> ICONS=new LinkedHashMap<>();
    private static void simple(String id,String event,int icon){ MetaGame.registerUnlock(new MetaProgress.Unlock(id,e->e.id.equals(event))); ICONS.put(id,icon); }
    private static void pool(String id,Generator.Category cat,Class<? extends Item> type,int weight,String unlock){ ContentGame.registerItem(id,cat,type,unlock,weight,RouteRegistry.always()); }
    public static void register(){
        int[] icons={ItemSpriteSheet.SAKE,ItemSpriteSheet.CURSED_WAND,ItemSpriteSheet.HATEFUL_HELL,ItemSpriteSheet.CHILI,ItemSpriteSheet.TWIX,ItemSpriteSheet.DEVIL_PINEAPPLE};
        for(int i=0;i<6;i++) ICONS.put("harikoto."+HEROES[i],icons[i]); // registered by GehennaContent
        pool("item.sake",Generator.Category.FOOD,Sake.class,3,"harikoto.warrior");
        pool("item.cursed_wand",Generator.Category.WAND,PermanentlyCursedWand.class,4,"harikoto.mage");
        pool("item.hateful_hell",Generator.Category.TRINKET,HatefulHell.class,5,"harikoto.rogue");
        ContentGame.registerCraftedItem("item.chili",Chili.class);
        pool("item.twix",Generator.Category.FOOD,Twix.class,3,"harikoto.duelist");
        pool("item.devil_pineapple",Generator.Category.FOOD,DevilPineapple.class,3,"harikoto.cleric");
        simple("feature.void","boss.dm300",ItemSpriteSheet.WAY_TO_NOWHERE);
        MetaGame.registerMarkUnlock("feature.void","dm300");
        for(String id:new String[]{"item.excalibur","feature.hard","mob.destroyer"}) MetaGame.registerUnlock(new MetaProgress.Unlock(id,e->false));
        ICONS.put("item.excalibur",ItemSpriteSheet.EXCALIBUR); ICONS.put("feature.hard",ItemSpriteSheet.EVERYTHING_IS_AWFUL); ICONS.put("mob.destroyer",ItemSpriteSheet.DESTROYER);
        ContentGame.registerCraftedItem("item.excalibur",Excalibur.class);
        simple("feature.mirror_room","boss.yog",ItemSpriteSheet.MIRROR_ROOM);
        MetaGame.registerMarkUnlock("feature.mirror_room","yog");
        for(int i=0;i<6;i++){
            String id="item.shard_"+SHARDS[i]; HeroClass hero=HeroClass.valueOf(HEROES[i].toUpperCase(Locale.ROOT));
            MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,"boss.yog",hero.name()));
            MetaGame.registerHeroMarkUnlock(id,"yog",hero);
            ICONS.put(id,ItemSpriteSheet.SHARD_FREEDOM+i);
            ContentGame.registerCraftedItem(id,TYPES[i].asSubclass(Item.class));
        }
        ICONS.put(AlphaItems.VESSEL,ItemSpriteSheet.FUSED_VESSEL); ICONS.put(AlphaItems.GLORY,ItemSpriteSheet.SVYATOZAR_GLORY);
        ICONS.put(TenguItems.ALE,ItemSpriteSheet.SLEEPY_ALE); ICONS.put(TenguItems.NUCLEAR,ItemSpriteSheet.NUCLEAR_WAND); ICONS.put(TenguItems.SHADOW,ItemSpriteSheet.CRIMINAL_SHADOW); ICONS.put(TenguItems.BERRY,ItemSpriteSheet.BLUEBERRY); ICONS.put(TenguItems.CHEETOS,ItemSpriteSheet.CHEESY_CHEETOS); ICONS.put(TenguItems.MANGO,ItemSpriteSheet.HOLY_MANGO);
    }
    public static Item randomShard(){
        ArrayList<Class<? extends Item>> eligible=new ArrayList<>();
        for(int i=0;i<6;i++) if(ContentGame.unlockedForRun("item.shard_"+SHARDS[i])) eligible.add(TYPES[i].asSubclass(Item.class));
        return !ContentGame.enabled() || eligible.isEmpty() || Random.Float()>=.05f?null:Reflection.newInstance(eligible.get(Random.Int(eligible.size())));
    }
    public static boolean isDwarf(Char ch){ return (ch instanceof DwarfKing && !(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ServerMobs.Server)) || ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ServerMobs.TeamLead || ch instanceof Ghoul || ch instanceof Monk || ch instanceof Warlock || ch instanceof Golem || ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Blacksmith; }
    public static class DoubleDamage extends FlavourBuff {{type=buffType.POSITIVE;announced=true;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.FURY;} }
    public static class Power extends FlavourBuff {{type=buffType.POSITIVE;announced=true;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.WEAPON;} }
    public static int attack(Hero hero,Char enemy,int damage){
        if(hero.belongings.attackingWeapon() instanceof Excalibur && isDwarf(enemy)) return 0;
        if(hero.buff(Power.class)!=null){
            Weapon weapon=hero.belongings.attackingWeapon() instanceof Weapon?(Weapon)hero.belongings.attackingWeapon():new WornShortsword();
            damage=Weapon.Enchantment.random().proc(weapon,hero,enemy,damage);
        }
        if(hero.buff(DoubleDamage.class)!=null) damage*=2;
        return damage;
    }
}
