// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.MagicReplayAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BetrayerExtracts;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.items.futhark.FutharkRune;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.watabou.utils.Bundle;
import com.watabou.utils.Bundlable;
import com.watabou.utils.Reflection;
import com.watabou.utils.Random;
import java.util.*;

/** Hidden per-hero magic well. Records effects, not inventory objects. */
public final class ArchaeologistAPI {
    private ArchaeologistAPI() {}
    public enum Kind { SCROLL, DRINK, THROW, WAND, CURSED_WAND, STONE, RUNE, ENCHANTMENT, GLYPH, TAROT, SPELL }
    public static class Effect implements Bundlable {
        public Class<?> type; public Class<?> curse; public Kind kind; public int level;
        public Effect() {}
        Effect(Class<?> type, Kind kind,int level,Class<?> curse){this.type=type;this.kind=kind;this.level=level;this.curse=curse;}
        @Override public void storeInBundle(Bundle b){b.put("type",type);b.put("kind",kind);b.put("level",level);if(curse!=null)b.put("curse",curse);}
        @Override public void restoreFromBundle(Bundle b){type=b.getClass("type");kind=b.getEnum("kind",Kind.class);level=b.getInt("level");if(b.contains("curse"))curse=b.getClass("curse");}
    }
    public static class State implements Bundlable {
        final ArrayList<Effect> pool=new ArrayList<>(), fixed=new ArrayList<>(), queue=new ArrayList<>();
        boolean requested, bursting; int burstSize;
        @Override public void storeInBundle(Bundle b){b.put("pool",pool);b.put("fixed",fixed);b.put("queue",queue);b.put("requested",requested);b.put("bursting",bursting);b.put("burstSize",burstSize);}
        private void read(Bundle b,String key,ArrayList<Effect> out){out.clear();for(Bundlable v:b.getCollection(key))if(v instanceof Effect && ((Effect)v).type!=null && ((Effect)v).kind!=null)out.add((Effect)v);}
        @Override public void restoreFromBundle(Bundle b){read(b,"pool",pool);read(b,"fixed",fixed);read(b,"queue",queue);requested=b.getBoolean("requested");bursting=b.getBoolean("bursting");burstSize=b.getInt("burstSize");}
    }
    public static boolean active(Hero h){return h!=null&&h.heroClass==HeroClass.ARCHAEOLOGIST;}
    private static boolean petrified(Hero h){return h.subClass==HeroSubClass.PETRIFIED;}
    private static boolean perfected(Hero h){return h.subClass==HeroSubClass.PERFECTED;}
    private static int points(Hero h,Talent t){return h.pointsInTalent(t);}
    private static boolean chance(int p){return p>0&&Random.Int(100)<p;}
    private static int capacity(Hero h){return ArchaeologistRules.capacity(petrified(h),points(h,Talent.BEWITCHMENT),points(h,Talent.MAGIC_POOL));}
    public static boolean replaying(Hero h){return active(h)&&h.archaeology.bursting;}
    private static int sealed(Hero h){return points(h,Talent.SEALED_MAGIC);}
    private static int permanent(Hero h){return sealed(h)+h.archaeology.fixed.size();}
    private static int size(Hero h){return permanent(h)+h.archaeology.pool.size();}
    private static void add(Hero h,Effect e){State s=h.archaeology;if(size(h)<capacity(h))s.pool.add(e);if(!petrified(h)&&size(h)>=capacity(h))s.requested=true;}
    public static void record(Hero h,Item item,Kind kind){record(h,item,kind,null);}
    public static void record(Hero h,Item item,Kind kind,Class<?> curse){
        if(!active(h)||replaying(h)||!h.isAlive()||item==null)return;
        Effect e=new Effect(item.getClass(),kind,item.trueLevel(),curse);add(h,e);
        if(chance(ArchaeologistRules.demonismChance(points(h,Talent.DEMONISM))))add(h,e);
        if(kind==Kind.DRINK){
            if(item instanceof BetrayerExtracts.Drinkable&&h.hasTalent(Talent.INFERNAL_K))add(h,e);
            if(petrified(h)&&chance(ArchaeologistRules.trialChance(points(h,Talent.LAZY_COMPUTATION))))add(h,e);
        }
    }
    public static void enchantment(Hero h,Weapon weapon,Weapon.Enchantment enchant){
        if(!active(h)||replaying(h)||enchant==null||points(h,Talent.ARCHAEOLOGY_CURSE)<(enchant.curse()?2:1))return;
        if(chance(15))add(h,new Effect(enchant.getClass(),Kind.ENCHANTMENT,weapon.trueLevel(),null));
    }
    public static void glyph(Hero h,com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor armor,com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor.Glyph glyph){
        if(!active(h)||replaying(h)||glyph==null||points(h,Talent.ARCHAEOLOGY_CURSE)<(glyph.curse()?2:1))return;
        if(chance(15))add(h,new Effect(glyph.getClass(),Kind.GLYPH,armor.trueLevel(),null));
    }
    public static boolean canBind(Hero h,Wand wand){return active(h)&&perfected(h)&&h.archaeology.fixed.size()<points(h,Talent.AUTOLAMP)&&size(h)<capacity(h)&&h.belongings.contains(wand);}
    public static void bind(Hero h,Wand wand){if(!canBind(h,wand))return;h.archaeology.fixed.add(new Effect(wand.getClass(),wand.cursed?Kind.CURSED_WAND:Kind.WAND,wand.trueLevel(),null));wand.detachAll(h.belongings.backpack);if(size(h)>=capacity(h))h.archaeology.requested=true;h.spendAndNext(1);}
    public static void damaged(Hero h,int damage){if(active(h)&&!replaying(h)&&h.isAlive()&&ArchaeologistRules.damageTriggers(petrified(h),perfected(h),damage,h.HT))h.archaeology.requested=true;}
    public static void spotted(Hero h){if(active(h)&&perfected(h)&&!replaying(h))h.archaeology.requested=true;}
    public static Item randomItem(Hero h,java.util.function.Predicate<Item> predicate){ArrayList<Item> items=new ArrayList<>();for(Item i:h.belongings)if(predicate.test(i))items.add(i);return items.isEmpty()?null:Random.element(items);}
    private static void start(Hero h){
        State s=h.archaeology;s.requested=false;if(size(h)==0)return;
        ArrayList<Effect> old=new ArrayList<>(s.pool);s.pool.clear();s.queue.clear();
        if(sealed(h)>0)s.queue.add(new Effect(WandOfMagicMissile.class,Kind.WAND,0,null));
        if(sealed(h)>1)s.queue.add(new Effect(WandOfFrost.class,Kind.WAND,0,null));
        s.queue.addAll(s.fixed);s.queue.addAll(old);Random.shuffle(s.queue);s.burstSize=s.queue.size();s.bursting=true;
        if(perfected(h)){Random.shuffle(old);int n=ArchaeologistRules.retention(old.size(),points(h,Talent.ART_OF_MAGIC));for(int i=0;i<n;i++)s.pool.add(old.get(i));}
    }
    // Called from the hero's turn, not inside the damage/animation callback. This avoids recursive casts.
    public static boolean process(Hero h){
        if(!active(h)||!h.isAlive())return false;State s=h.archaeology;
        if(s.requested&&!s.bursting)start(h);
        if(!s.bursting)return false;
        Level origin=Dungeon.level;
        while(!s.queue.isEmpty()&&h.isAlive()&&Dungeon.level==origin){
            Effect e=s.queue.remove(0);boolean travel=replay(h,e);
            if(travel)return true; // remaining effects are saved and resume on the destination floor
            if(petrified(h)&&rareUseful(e)&&chance(ArchaeologistRules.trialChance(points(h,Talent.ROCK_STABILITY))))if(replay(h,e))return true;
        }
        if(!h.isAlive()||Dungeon.level!=origin)return true;
        finish(h);return false;
    }
    private static boolean rareUseful(Effect e){return e.type==ScrollOfUpgrade.class||e.type==PotionOfStrength.class||e.type==com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing.class||e.type==ScrollOfRemoveCurse.class||e.type==BetrayerExtracts.Dreams.class;}
    private static boolean replay(Hero h,Effect e){
        if(e.kind==Kind.ENCHANTMENT){
            Weapon.Enchantment en=(Weapon.Enchantment)Reflection.newInstance(e.type);Char ch=Actor.findChar(MagicReplayAPI.target(h));
            if(en!=null&&ch!=null&&ch!=h&&ch.alignment==Char.Alignment.ENEMY){Weapon w=new com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.VampireWeapons.BattleStone();w.level(e.level);int base=Math.max(1,h.lvl);int dmg=en.proc(w,h,ch,base)-base;if(ch.isAlive()&&dmg>0)ch.damage(dmg,en);}
            return false;
        }
        if(e.kind==Kind.GLYPH){
            com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor.Glyph glyph=(com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor.Glyph)Reflection.newInstance(e.type);
            Char attacker=Actor.findChar(MagicReplayAPI.target(h));
            if(glyph!=null&&attacker!=null&&attacker!=h){com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor armor=new com.shatteredpixel.shatteredpixeldungeon.items.armor.ClothArmor();armor.level(e.level);glyph.proc(armor,attacker,h,Math.max(1,h.lvl));}return false;
        }
        Item item=(Item)Reflection.newInstance(e.type);if(item==null)return false;item.level(e.level);
        final boolean[] travel={false};
        Item.withEffectContext(h,item,()->{
            int cell=MagicReplayAPI.target(h);
            switch(e.kind){
                case SCROLL: travel[0]=((Scroll)item).archaeologyReplay(h,cell);break;
                case DRINK: ((Potion)item).archaeologyReplay(h,cell);break;
                case THROW: ((Potion)item).anonymize();((Potion)item).shatter(cell);break;
                case WAND: ((Wand)item).archaeologyReplay(h,cell);break;
                case CURSED_WAND: travel[0]=CursedWand.archaeologyReplay(item,h,cell,e.curse);break;
                case STONE: ((Runestone)item).archaeologyReplay(h,cell);break;
                case RUNE: travel[0]=((FutharkRune)item).archaeologyReplay(h);break;
                case SPELL: ((com.shatteredpixel.shatteredpixeldungeon.items.spells.Spell)item).archaeologyReplay(h,cell);break;
                case TAROT: travel[0]=((com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard)item).archaeologyReplay(h,cell);break;
                default: break;
            }
        });return travel[0];
    }

    private static void finish(Hero h){
        State s=h.archaeology;int n=s.burstSize;s.bursting=false;s.burstSize=0;
        ArrayList<Class<? extends Scroll>> known=new ArrayList<>();for(Class<? extends Scroll> c:Scroll.getKnown()){known.add(c);Class<? extends Scroll> exotic=com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll.regToExo.get(c);if(exotic!=null)known.add(exotic);}
        int count=points(h,Talent.PUSH_MY_SCROLL);for(int i=0;i<count&&!known.isEmpty();i++)if(size(h)<capacity(h))s.pool.add(new Effect(Random.element(known),Kind.SCROLL,0,null));
        if(petrified(h)&&h.hasTalent(Talent.INFERNAL_SLEEP)){int rank=points(h,Talent.INFERNAL_SLEEP);Buff.prolong(h,Afterglow.class,Math.max(3,n)*rank);Buff.prolong(h,Bless.class,3f*rank);}
        if(perfected(h)&&h.hasTalent(Talent.CHIAROSCURO))for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(h.pos,m.pos)<=2)m.damage(n*points(h,Talent.CHIAROSCURO),ArchaeologistAPI.class);
        GameScene.flash(0x446F22AA);
    }
    public static class Afterglow extends FlavourBuff {
        { type=buffType.POSITIVE; }
        @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.BLESS;}
        @Override public float iconFadePercent(){return 0;}
    }
    /** DEV may inspect the well without exposing it in ordinary gameplay. */
    public static String debugPool(Hero h){
        if(!com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.isDebugRun()||!active(h))return "—";
        StringBuilder b=new StringBuilder().append(size(h)).append('/').append(capacity(h));
        b.append("\n[fixed: ").append(permanent(h)).append("]");
        for(Effect e:h.archaeology.fixed)b.append("\n* ").append(e.type.getSimpleName()).append(" +").append(e.level);
        for(Effect e:h.archaeology.pool)b.append("\n").append(e.type.getSimpleName()).append(" +").append(e.level);
        if(sealed(h)>0)b.append("\n* WandOfMagicMissile");if(sealed(h)>1)b.append("\n* WandOfFrost");
        for(Effect e:h.archaeology.queue)b.append("\n> ").append(e.type.getSimpleName());
        return b.toString();
    }
    public static int damageBonus(Hero h){return active(h)&&h.buff(Afterglow.class)!=null?2*points(h,Talent.INFERNAL_SLEEP):0;}
    public static int defenseBonus(Hero h){return replaying(h)?2*points(h,Talent.INFERNAL_SLEEP):0;}
    private static final ActionIndicator.Action BURST=new ActionIndicator.Action(){
        @Override public String actionName(){return Messages.get(ArchaeologistAPI.class,"burst");}
        @Override public int actionIcon(){return HeroIcon.ARCHAEOLOGY_BURST;}
        @Override public int indicatorColor(){return 0x66449C;}
        @Override public void doAction(){Hero h=Dungeon.hero;if(active(h)&&petrified(h)&&size(h)>0){h.archaeology.requested=true;h.spendAndNext(1);}}
    };
    public static void maintain(Hero h){if(active(h)&&petrified(h))ActionIndicator.setAction(BURST);else ActionIndicator.clearAction(BURST);}
    public static void classTalents(ArrayList<LinkedHashMap<Talent,Integer>> t){
        put(t.get(0),Talent.SEALED_MAGIC,Talent.BEWITCHMENT,Talent.DEMONISM);
        put(t.get(1),Talent.PUSH_MY_SCROLL,Talent.INFERNAL_K,Talent.ARCHAEOLOGY_CURSE,Talent.MAGIC_POOL);
    }
    public static boolean subclassTalents(HeroSubClass c,ArrayList<LinkedHashMap<Talent,Integer>> t){
        if(c!=HeroSubClass.PETRIFIED&&c!=HeroSubClass.PERFECTED)return false;
        while(t.size()<Talent.MAX_TALENT_TIERS)t.add(new LinkedHashMap<>());
        if(c==HeroSubClass.PETRIFIED)put(t.get(2),Talent.ROCK_STABILITY,Talent.LAZY_COMPUTATION,Talent.INFERNAL_SLEEP);
        else put(t.get(2),Talent.ART_OF_MAGIC,Talent.AUTOLAMP,Talent.CHIAROSCURO);return true;
    }
    private static void put(LinkedHashMap<Talent,Integer> tier,Talent... talents){for(Talent t:talents)tier.putIfAbsent(t,0);}
}
