package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.LoyalDisciple;
import com.shatteredpixel.shatteredpixeldungeon.effects.Crown32Visual;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Mechaspring;
import com.shatteredpixel.shatteredpixeldungeon.items.heretic.AnarchistCookbook;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.robot.WeldedWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** Final pair of tainted crown abilities; no tier-IV talents yet. */
public abstract class Crown33 extends CrownAbility {
    protected Crown33(int cost,int icon,boolean aimed){super(cost,icon,aimed);}
    public static ArmorAbility[] duelist(){return new ArmorAbility[]{new SpringCharge(),new InfernalHeat(),new RapidModification()};}
    public static ArmorAbility[] heretic(){return new ArmorAbility[]{new Heresy(),new Bloodletting(),new LethalInjection()};}
    public static boolean robotHasCrown(Hero h){return MechanicalHunterAPI.robot(h)&&h.armorAbility instanceof Crown33;}
    public static boolean injected(Hero h){return HereticAPI.isHeretic(h)&&h.buff(Injection.class)!=null;}
    @Override public int targetedPos(Char user,int dst){return dst;}
    private static void fx(int pos,String asset){GameScene.effect(new Crown32Visual(pos,pos,"effects/apd33_"+asset+".png",1));}
    public static class SpringCharge extends Crown33 {
        public SpringCharge(){super(Crown33Rules.SPRING,12,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            Mechaspring spring=Mechaspring.find(h);
            if(target==null)return;if(spring==null||!spring.crownLanding(h,target)){invalid();return;}
            if(!pay(armor,h))return;fx(h.pos,"spring_recharge_fx");spring.crownJump(h,target);
        }
    }
    public static class InfernalHeat extends Crown33 {
        public InfernalHeat(){super(Crown33Rules.SMELT,13,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            ArrayList<Item> items=new ArrayList<>();items.addAll(h.robotState.weapons);items.addAll(h.robotState.armor);items.addAll(h.robotState.rings);
            if(items.isEmpty()){invalid();return;}String[] labels=new String[items.size()];for(int i=0;i<labels.length;i++)labels[i]=items.get(i).name();
            GameScene.show(new WndOptions(name(),Messages.get(Crown33.class,"smelt_prompt"),labels){
                @Override protected void onSelect(int index){Item i=items.get(index);if(!h.isAlive()||!h.ready||h.armorAbility!=InfernalHeat.this||!(h.robotState.weapons.contains(i)||h.robotState.armor.contains(i)||h.robotState.rings.contains(i)))return;
                    if(pay(armor,h)&&MechanicalHunterAPI.smelt(h,i)){fx(h.pos,"infernal_smelt_fx");finish(h);}
                }
            });
        }
    }
    public static class RapidModification extends Crown33 {
        public RapidModification(){super(Crown33Rules.WELD,14,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            GameScene.selectItem(new WndBag.ItemSelector(){
                public String textPrompt(){return Messages.get(Crown33.class,"weld_prompt");}
                public boolean itemSelectable(Item i){return i instanceof MeleeWeapon&&!(i instanceof WeldedWeapon)&&((MeleeWeapon)i).tier<=2&&!i.isEquipped(h);}
                public void onSelect(Item i){if(i==null||!h.isAlive()||!h.ready||h.armorAbility!=RapidModification.this||!itemSelectable(i)||!h.belongings.contains(i))return;
                    if(pay(armor,h)&&MechanicalHunterAPI.fastWeld(h,(MeleeWeapon)i)){fx(h.pos,"infernal_smelt_fx");finish(h);}
                }
            });
        }
    }
    public static class Heresy extends Crown33 {
        public Heresy(){super(Crown33Rules.HERESY,15,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            int cell=-1;Hunger hunger=h.buff(Hunger.class);
            if(hunger==null||hunger.isStarving()){invalid();return;}
            for(int p:com.watabou.utils.PathFinder.NEIGHBOURS8){int c=h.pos+p;if(Dungeon.level.insideMap(c)&&Dungeon.level.passable[c]&&!Dungeon.level.pit[c]&&Actor.findChar(c)==null){cell=c;break;}}
            if(cell<0){invalid();return;}if(!pay(armor,h))return;
            hunger.affectHunger(-Crown33Rules.HUNGER);
            if(!h.isAlive())return;
            LoyalDisciple ally=new LoyalDisciple();ally.scale(h.lvl);ally.pos=cell;GameScene.add(ally);Dungeon.level.occupyCell(ally);finish(h);
        }
    }
    public static class Bloodletting extends Crown33 {
        public Bloodletting(){super(Crown33Rules.BLOOD,16,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;AnarchistCookbook book=h.belongings.getItem(AnarchistCookbook.class);
            if(book==null||target==h.pos||!visible(h,target)||!Dungeon.level.insideMap(target)){invalid();return;}
            if(!pay(armor,h))return;fx(target,"blood_target_sigil");book.crownAll(h,target);if(h.isAlive())finish(h);
        }
    }
    public static class LethalInjection extends Crown33 {
        public LethalInjection(){super(Crown33Rules.INJECTION,17,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(injected(h)){invalid();return;}if(!pay(armor,h))return;
            Buff.affect(h,Injection.class);fx(h.pos,"lethal_injection_buff");finish(h);
        }
    }
    /** Count direct hero kills, including weapon/enchantment sources, not companion or environmental deaths. */
    public static void enemyKilled(Object cause){Hero h=Dungeon.hero;if(!injected(h))return;
        if(cause==h||cause instanceof Weapon||cause instanceof Weapon.Enchantment){Injection b=h.buff(Injection.class);b.kills=Math.min(Crown33Rules.KILLS,b.kills+1);BuffIndicator.refreshHero();}
    }
    /** World turns (not number of accelerated actions). Saved independently of the crown charge. */
    public static class Injection extends Buff implements Hero.Doom {
        private int left=Crown33Rules.TURNS+1,kills=0;
        {type=buffType.POSITIVE;}
        @Override public int icon(){return BuffIndicator.TIME;}
        @Override public String iconTextDisplay(){return Math.min(Crown33Rules.TURNS,left)+":"+kills;}
        @Override public String desc(){return Messages.get(this,"desc",Math.min(Crown33Rules.TURNS,left),kills);}
        @Override public boolean act(){
            if(!target.isAlive()){detach();return true;}
            if(--left<=0){Char victim=target;detach();if(!Crown33Rules.injectionSurvives(kills)){victim.HP=0;victim.die(this);}return true;}
            BuffIndicator.refreshHero();spend(TICK);return true;
        }
        @Override public void onDeath(){Dungeon.fail(this);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("left",left);b.put("kills",kills);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);left=b.getInt("left");kills=b.getInt("kills");}
    }
}
