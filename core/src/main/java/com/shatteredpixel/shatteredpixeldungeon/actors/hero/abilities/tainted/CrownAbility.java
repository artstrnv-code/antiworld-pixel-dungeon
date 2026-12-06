package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CrownVisual;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CrownSurface;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;

/** Native crown interface for both standard class armor and the armorless mage. */
public abstract class CrownAbility extends ArmorAbility {
    private final int icon;
    private final boolean aimed;
    protected CrownAbility(int cost,int icon,boolean aimed){baseChargeUse=cost;this.icon=icon;this.aimed=aimed;}
    @Override public final int icon(){return icon;}
    @Override public final Talent[] talents(){return new Talent[0];} // Tier IV is a later update.
    @Override public String targetingPrompt(){return aimed?Messages.get(CrownAbility.class,"prompt"):null;}
    public static ArmorAbility[] warrior(){return new ArmorAbility[]{new KettlebellThrow(),new StrengthTraining(),new HeavenlyChains()};}
    public static ArmorAbility[] mage(){return new ArmorAbility[]{new VespeneSource(),new DemonSlaying(),new ShadowTablet()};}
    public static boolean mageHasCrown(Hero h){return TaintedMageAPI.isMage(h)&&(h.armorAbility instanceof VespeneSource||h.armorAbility instanceof DemonSlaying||h.armorAbility instanceof ShadowTablet);}
    public static boolean independentCharge(Hero h){return mageHasCrown(h)||Crown33.robotHasCrown(h);}
    public static void useMage(Hero h){
        if(!independentCharge(h))return;
        if(!CrownRules.affordable(h.crownCharge,h.armorAbility.chargeUse(h))){GLog.w(Messages.get(ClassArmor.class,"low_charge"));return;}
        h.armorAbility.use(null,h);
    }
    public static void ensureMageCharge(Hero h){
        if(independentCharge(h)&&h.buff(MageCharge.class)==null)Buff.affect(h,MageCharge.class);
    }
    public static class MageCharge extends Buff {
        @Override public boolean act(){
            if(!(target instanceof Hero)||!independentCharge((Hero)target)){detach();return true;}
            Hero h=(Hero)target;
            if(Regeneration.regenOn())h.crownCharge=CrownRules.recharge(h.crownCharge,TICK,RingOfEnergy.rechargeSpeedMultiplier(h));
            spend(TICK);return true;
        }
    }
    protected final boolean pay(ClassArmor armor,Hero h){
        float cost=chargeUse(h);
        if(independentCharge(h)){
            if(!CrownRules.affordable(h.crownCharge,cost))return false;
            h.crownCharge-=cost;
        }else{
            if(armor==null||!armor.isEquipped(h)||!CrownRules.affordable(armor.charge,cost))return false;
            armor.charge-=cost;
        }
        Item.updateQuickslot();return true;
    }
    protected static void finish(Hero h){Invisibility.dispel();h.spendAndNext(Actor.TICK);}
    protected static void invalid(){GLog.w(Messages.get(CrownAbility.class,"invalid"));}
    protected static boolean visible(Hero h,int p){return h.fieldOfView!=null&&p>=0&&p<h.fieldOfView.length&&h.fieldOfView[p];}
    public static boolean bladeActive(Hero h){return TaintedMageAPI.isMage(h)&&h.buff(ShadowBlade.class)!=null;}
    public static float attackDamage(Hero h,float base){
        if(h.buff(ChainAnchor.class)!=null)base*=2;
        if(bladeActive(h))base+=CrownRules.bladeBonus(h.lvl);
        if(Crown33.injected(h))base*=2;
        return base;
    }
    public static class KettlebellThrow extends CrownAbility {
        public KettlebellThrow(){super(CrownRules.THROW_COST,0,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(!(h.belongings.attackingWeapon() instanceof com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Kettlebell)){
                GLog.w(Messages.get(CrownAbility.class,"need_kettlebell"));return;
            }
            ArrayList<Mob> enemies=new ArrayList<>();
            for(Mob m:Dungeon.level.mobs)if(m.isAlive()&&m.alignment==Char.Alignment.ENEMY&&m.invisible==0&&visible(h,m.pos))enemies.add(m);
            if(enemies.isEmpty()){invalid();return;}
            if(!pay(armor,h))return;
            for(Mob m:enemies)if(m.isAlive()&&h.isAlive()){
                GameScene.effect(new CrownVisual(h.pos,m.pos,"effects/apd_crown_kettlebell.png",true));
                h.attack(m);
            }
            if(h.isAlive())finish(h);
        }
    }
    public static class StrengthTraining extends CrownAbility {
        public StrengthTraining(){super(CrownRules.TRAIN_COST,1,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(!pay(armor,h))return;
            h.STR++;h.sprite.emitter().burst(Speck.factory(Speck.CROWN),12);finish(h);
        }
    }
    public static class HeavenlyChains extends CrownAbility {
        public HeavenlyChains(){super(CrownRules.CHAIN_COST,2,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            Level l=Dungeon.level;
            if(target==null)return;
            if(!visible(h,target)||!l.solid[target]||l.map[target]==Terrain.DOOR||l.map[target]==Terrain.LOCKED_DOOR||h.rooted||h.buff(ChainAnchor.class)!=null){invalid();return;}
            // Trace all cells up to the chosen wall; no teleport through a wall or creature.
            Ballistica line=new Ballistica(h.pos,target,Ballistica.WONT_STOP);
            int dest=h.pos;boolean reached=false;
            for(int i=1;i<line.path.size();i++){
                int p=line.path.get(i);
                if(p==target){reached=true;break;}
                if(l.solid[p]||!l.passable[p]||l.pit[p]||Actor.findChar(p)!=null)break;
                dest=p;
            }
            // The native Ballistica stops before boundary walls; allow the adjacent wall.
            if(!reached&&l.adjacent(dest,target)&&l.solid[target])reached=true;
            if(!reached||!l.adjacent(dest,target)){invalid();return;}
            if(!pay(armor,h))return;
            GameScene.effect(new CrownVisual(h.pos,target,"effects/apd_crown_chain.png",false));
            final int end=dest;
            if(end==h.pos){anchor(h);return;}
            h.busy();h.sprite.jump(h.pos,end,()->{
                h.move(end);l.occupyCell(h);Dungeon.observe();GameScene.updateFog();
                if(h.isAlive())anchor(h);
            });
        }
        private void anchor(Hero h){Buff.prolong(h,ChainAnchor.class,CrownRules.CHAIN_TURNS);finish(h);}
    }
    private abstract static class SurfaceAbility extends CrownAbility {
        private final int kind;
        SurfaceAbility(int cost,int icon,int kind){super(cost,icon,true);this.kind=kind;}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;
            if(!visible(h,target)||!CrownSurface.canPlace(Dungeon.level,target,kind)){invalid();return;}
            if(!pay(armor,h))return;
            CrownSurface.place(target,kind);finish(h);
        }
    }
    public static class VespeneSource extends SurfaceAbility {public VespeneSource(){super(CrownRules.VESPENE_COST,3,CrownSurface.VENT);}}
    public static class DemonSlaying extends CrownAbility {
        public DemonSlaying(){super(CrownRules.BLADE_COST,4,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(!pay(armor,h))return;
            Buff.prolong(h,ShadowBlade.class,CrownRules.BLADE_TURNS);h.sprite.emitter().burst(Speck.factory(Speck.CROWN),8);finish(h);
        }
    }
    public static class ShadowTablet extends SurfaceAbility {public ShadowTablet(){super(CrownRules.TABLET_COST,5,CrownSurface.TABLET);}}
    public static class ChainAnchor extends FlavourBuff {
        {type=buffType.POSITIVE;announced=true;}
        @Override public int icon(){return BuffIndicator.ROOTS;}
    }
    public static class ShadowBlade extends FlavourBuff {
        {type=buffType.POSITIVE;announced=true;}
        @Override public int icon(){return BuffIndicator.WEAPON;}
    }
}
