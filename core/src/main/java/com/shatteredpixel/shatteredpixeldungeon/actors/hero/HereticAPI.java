package com.shatteredpixel.shatteredpixeldungeon.actors.hero;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.HereticCross;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.*;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.VelvetPouch;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
/** Shared entry points for the Heretic. Item enchantments are saved with their owner. */
public final class HereticAPI {
    private HereticAPI(){}
    public static final String CROSS="tainted.cleric.cross", KNIFE="tainted.cleric.knife", LIGHT="tainted.cleric.light", SHARD="tainted.cleric.darkness";
    public static boolean isHeretic(Char c){return c instanceof Hero&&((Hero)c).heroClass==HeroClass.TAINTED_CLERIC;}
    public static boolean beggar(Char c){return isHeretic(c)&&((Hero)c).subClass==HeroSubClass.BEGGAR;}
    public static boolean doomed(Hero h){return isHeretic(h)&&h.subClass==HeroSubClass.DOOMED;}
    public static boolean noFood(Item i){return beggar(Dungeon.hero)&&i instanceof Food && !(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotReward);}
    public static void init(Hero h){h.belongings.weapon=new Cudgel();h.belongings.weapon.identify();h.belongings.weapon.activate(h);ClothArmor armor=new ClothArmor();armor.identify();if(!Challenges.isItemBlocked(armor))h.belongings.armor=armor;Food food=new Food();if(!Challenges.isItemBlocked(food))food.collect();new VelvetPouch().collect();Dungeon.LimitedDrops.VELVET_POUCH.drop();new Waterskin().collect();AnarchistCookbook b=new AnarchistCookbook();b.collect();Dungeon.quickslot.setSlot(0,b);}
    public static void talents(ArrayList<LinkedHashMap<Talent,Integer>> tiers){for(Talent t:new Talent[]{Talent.CURSED_CHARMS,Talent.BLIGHT,Talent.BLOOD_FOR_BLOOD})tiers.get(0).put(t,0);for(Talent t:new Talent[]{Talent.BLOODY_LIGHT,Talent.CURSED_PAIN,Talent.EXSANGUINATION})tiers.get(1).put(t,0);}
    public static void spend(Hero h,float time){if(!isHeretic(h))return;AnarchistCookbook b=h.belongings.getItem(AnarchistCookbook.class);if(b!=null)b.recharge(h,time);}
    public static boolean preserve(Item i){return isHeretic(Dungeon.hero)&&Dungeon.hero.hasTalent(Talent.CURSED_PAIN)&&i.cursed;}
    public static boolean cursedEffect(Bundlable e){return e instanceof Weapon.Enchantment&&((Weapon.Enchantment)e).curse()||e instanceof Armor.Glyph&&((Armor.Glyph)e).curse();}
    public static int curses(Item i){int n=0;for(Bundlable e:i.hereticEffects)if(cursedEffect(e))n++;if(i instanceof Weapon&&cursedEffect(((Weapon)i).enchantment))n++;if(i instanceof Armor&&cursedEffect(((Armor)i).glyph))n++;return Math.max(n,i.cursed?1:0);}
    public static int levelBonus(Item i){Hero h=Dungeon.hero;if(!isHeretic(h)||!i.isEquipped(h)||h.buff(Charms.class)==null)return 0;return HereticRules.charm(doomed(h)?curses(i):(curses(i)>0?1:0),h.pointsInTalent(Talent.CURSED_CHARMS));}
    private static Bundlable unique(Item i,Class<?>[] pool,Object nativeEffect){ArrayList<Class<?>> list=new ArrayList<>(Arrays.asList(pool));for(Bundlable e:i.hereticEffects)list.remove(e.getClass());if(nativeEffect!=null)list.remove(nativeEffect.getClass());if(list.isEmpty())return null;return (Bundlable)Reflection.newInstance(Random.element(list));}
    private static Class<?>[] join(Class<?>[] a,Class<?>[] b,Class<?>[] c){ArrayList<Class<?>> out=new ArrayList<>(Arrays.asList(a));out.addAll(Arrays.asList(b));out.addAll(Arrays.asList(c));return out.toArray(new Class<?>[0]);}
    public static String effectInfo(Item i){if(i.hereticEffects.isEmpty()||!i.cursedKnown)return "";StringBuilder s=new StringBuilder("\n\n");s.append(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(HereticAPI.class,"effects",curses(i)));for(Bundlable e:i.hereticEffects){s.append("\n");if(e instanceof Weapon.Enchantment)s.append(((Weapon.Enchantment)e).name());else if(e instanceof Armor.Glyph)s.append(((Armor.Glyph)e).name());}return s.toString();}
    public static boolean canCurse(Hero h,Item i){if(!(i instanceof EquipableItem||i instanceof com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand))return false;if(!doomed(h)||!(i instanceof Weapon||i instanceof Armor))return !i.cursed;return curses(i)<(i instanceof Armor?8:10);}
    public static boolean curse(Hero h,Item i){if(!canCurse(h,i)||!h.belongings.contains(i))return false;
        if(doomed(h)&&i instanceof Weapon){Weapon w=(Weapon)i;Bundlable c=unique(i,Weapon.Enchantment.curses,w.enchantment),e=unique(i,join(Weapon.Enchantment.common,Weapon.Enchantment.uncommon,Weapon.Enchantment.rare),w.enchantment);if(c==null||e==null)return false;i.hereticEffects.add(c);i.hereticEffects.add(e);}
        else if(doomed(h)&&i instanceof Armor){Armor ar=(Armor)i;Bundlable c=unique(i,Armor.Glyph.curses,ar.glyph),e=unique(i,join(Armor.Glyph.common,Armor.Glyph.uncommon,Armor.Glyph.rare),ar.glyph);if(c==null||e==null)return false;i.hereticEffects.add(c);i.hereticEffects.add(e);}
        else if(i instanceof Weapon)((Weapon)i).enchant(Weapon.Enchantment.randomCurse());else if(i instanceof Armor)((Armor)i).inscribe(Armor.Glyph.randomCurse());
        i.setCursed(i.cursedKnown=true);return true;}
    public static float duration(Buff b){return beggar(Dungeon.hero)&&b.type==Buff.buffType.NEGATIVE?1.2f:1;}
    public static int bonusDamage(Hero h){return isHeretic(h)&&h.buff(BloodyLight.class)!=null?2:0;}
    public static float loot(Char c){Hero h=Dungeon.hero;if(!isHeretic(h)||h.buff(CursedLuck.class)==null)return 1;int cursed = 0, negative = 0;for(Item i:h.belongings)if(curses(i)>0)cursed++;for(Buff b:c.buffs())if(b.type==Buff.buffType.NEGATIVE)negative++;return HereticRules.loot(cursed,negative,h.pointsInTalent(Talent.BLIGHT));}
    public static void hit(Hero h,Char enemy){if(enemy==null||!enemy.isAlive())return;if(beggar(h)){int n=Random.Int(13),m=(n+1+Random.Int(12))%13;debuff(enemy,n);debuff(enemy,m);}if(isHeretic(h)&&h.pointsInTalent(Talent.BLIGHT)>=3&&h.buff(CursedLuck.class)!=null&&Random.Float()<.25f)debuff(enemy,Random.Int(13));if((isHeretic(h)||h.heroClass==HeroClass.CLERIC)&&MetaGame.isUnlocked(LIGHT)&&Random.Float()<.04f)Buff.affect(enemy,Bleeding.class).set(3);}
    public static void debuff(Char c,int id){switch(id){case 0:Buff.prolong(c,Weakness.class,8);break;case 1:Buff.prolong(c,Vulnerable.class,8);break;case 2:Buff.prolong(c,Blindness.class,5);break;case 3:Buff.prolong(c,Slow.class,5);break;case 4:Buff.prolong(c,Paralysis.class,3);break;case 5:Buff.prolong(c,Hex.class,8);break;case 6:Buff.affect(c,Poison.class).set(5);break;case 7:Buff.affect(c,Bleeding.class).set(4);break;case 8:Buff.affect(c,Doom.class);break;case 9:Buff.prolong(c,AlchemistEffects.BurningCold.class,8);Buff.affect(c,AlchemistEffects.ColdTicker.class);break;case 10:Buff.prolong(c,AlchemistEffects.Dying.class,8);break;case 11:Buff.affect(c,Corrosion.class).set(4,2);break;default:Buff.prolong(c,Cripple.class,5);}}
    private static float durationFactor(){return beggar(Dungeon.hero)?1.2f:1;}
    public static void hurt(Hero h){if(!isHeretic(h)||!h.isAlive()||Random.Float()>=HereticRules.bloodChance(h.pointsInTalent(Talent.BLOOD_FOR_BLOOD)))return;switch(Random.Int(7)){case 0:Buff.prolong(h,Adrenaline.class,7);break;case 1:Buff.prolong(h,Bless.class,7);break;case 2:Buff.prolong(h,Haste.class,7);break;case 3:Buff.prolong(h,Invisibility.class,7);break;case 4:Buff.prolong(h,MindVision.class,7);break;case 5:Buff.affect(h,Barrier.class).incShield(5);break;default:Buff.prolong(h,Recharging.class,7);}}
    public static class Charms extends FlavourBuff{{type=buffType.POSITIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.UPGRADE;}}
    public static class BloodyLight extends FlavourBuff{{type=buffType.POSITIVE;} @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.WEAPON;}}
    public static class CursedLuck extends Buff {private int left=20, ticks=0;{type=buffType.POSITIVE;}@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.HEX;} public void reset(){left=20;ticks=0;}@Override public boolean act(){if(!target.isAlive()||left<=0){detach();return true;}left--;if(++ticks%3==0)target.damage(1,this);spend(TICK);if(left<=0)detach();return true;}@Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);b.put("ticks",ticks);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");ticks=b.getInt("ticks");}}
    public static void register(){String[] ids={CROSS,KNIFE,LIGHT,SHARD},boss={"tengu","harikoto","yog","you"};int[] icons={ItemSpriteSheet.CROSS,ItemSpriteSheet.HERETIC_KNIFE,ItemSpriteSheet.POWERFUL_LIGHT,ItemSpriteSheet.DARKNESS_SHARD};for(int i=0;i<ids.length;i++){MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(ids[i],"boss."+boss[i],HeroClass.TAINTED_CLERIC.name()));Alpha71.ICONS.put(ids[i],icons[i]);}ContentGame.registerItem("item.heretic_cross",Generator.Category.MIS_T4,HereticCross.class,CROSS,3,c->true);ContentGame.registerItem("item.heretic_knife",Generator.Category.WEP_T3,HereticKnife.class,KNIFE,3,c->true);ContentGame.registerItem("item.darkness_shard",Generator.Category.FOOD,DarknessShard.class,SHARD,3,c->true);ContentGame.registerCraftedItem("item.anarchist_book",AnarchistCookbook.class);}
}
