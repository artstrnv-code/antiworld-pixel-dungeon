package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Inverse cloak: eight turns of physical existence per charge. */
public class PoundOfFlesh extends Artifact {
    public static final String AC_FORM="FORM",AC_DASH="DASH";
    private int remaining=0;
    private boolean dashReady=false,unbounded=false;
    {image=ItemSpriteSheet.POUND_FLESH;levelCap=10;charge=chargeCap=TaintedRogueRules.START_CHARGES;defaultAction=AC_FORM;unique=true;bones=false;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=new ArrayList<>();if(isEquipped(h)&&TaintedRogueAPI.rogue(h)){a.add(AC_FORM);if(dashReady&&!h.ghostForm)a.add(AC_DASH);}return a;}
    @Override public boolean doUnequip(Hero h,boolean collect,boolean single){return false;}
    @Override public int value(){return 0;}
    @Override public String status(){return super.status();}
    @Override public int visiblyUpgraded(){return levelKnown?level():0;}
    @Override public int buffedVisiblyUpgraded(){return levelKnown?level():0;}
    @Override public Item upgrade(){super.upgrade();chargeCap=TaintedRogueRules.cap(level(),unbounded);return this;}
    @Override public void execute(Hero h,String action){
        if(!isEquipped(h)||!TaintedRogueAPI.rogue(h)||h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.MeatForm.class)!=null)return;
        if(AC_DASH.equals(action)){dash(h);return;}
        if(!AC_FORM.equals(action))return;
        if(h.ghostForm){
            if(charge<=0||!TaintedRogueAPI.leave(h)){GLog.w(Messages.get(this,"unavailable"));return;}
            // A zero-HP survival is dangerous; materialization grants just one HP.
            if(h.HP<=0)h.HP=1;
            consume(h);TaintedRogueAPI.materialized(h);
        }else{
            if(TaintedRogueAPI.negative(h)){GLog.w(Messages.get(this,"negative"));return;}
            TaintedRogueAPI.enter(h,0,false);remaining=0;dashReady=false;
        }
        h.spendAndNext(1f);updateQuickslot();
    }
    private void consume(Hero h){
        if(charge<=0)return;
        charge--;remaining=TaintedRogueRules.TURNS_PER_CHARGE;
        dashReady=charge==0&&h.hasTalent(Talent.DIVE_SHADOWS);
        int diff=h.lvl-(1+level()*2)-Math.max(0,level()-6);
        exp+=Math.max(1,Math.round(10f*(float)Math.pow(diff>=0?1.1:.75,Math.abs(diff))));
        if((unbounded||level()<levelCap)&&exp>=(level()+1)*50){upgrade();exp-=level()*50;}
    }
    public void directCharge(int n){charge=Math.min(chargeCap,charge+n);updateQuickslot();}
    @Override public void charge(Hero h,float amount){if(h.ghostForm){partialCharge+=.25f*amount*TaintedRogueRules.RECHARGE_FACTOR;while(partialCharge>=1&&charge<chargeCap){partialCharge--;directCharge(1);}if(charge>=chargeCap)partialCharge=0;}}
    private void dash(Hero h){
        if(!dashReady||h.ghostForm)return;
        GameScene.selectCell(new CellSelector.Listener(){
            @Override public String prompt(){return Messages.get(PoundOfFlesh.this,"dash_prompt");}
            @Override public void onSelect(Integer cell){
                if(cell==null||!dashReady||h.ghostForm||!Dungeon.level.insideMap(cell)||Dungeon.level.distance(h.pos,cell)>5||!Dungeon.level.passable[cell]||Actor.findChar(cell)!=null)return;
                if(h.pointsInTalent(Talent.DIVE_SHADOWS)==1){com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica ray=new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(h.pos,cell,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.PROJECTILE);if(ray.collisionPos!=cell)return;}
                dashReady=false;remaining=2;ScrollOfTeleportation.appear(h,cell);Dungeon.observe();h.spendAndNext(1f);
            }
        });
    }
    @Override protected ArtifactBuff passiveBuff(){return new FleshCycle();}
    public class FleshCycle extends ArtifactBuff {
        @Override public boolean act(){
            if(!(target instanceof Hero)){spend(TICK);return true;}
            Hero h=(Hero)target;
            if(h.buff(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown32.MeatForm.class)!=null){spend(TICK);return true;}
            boolean next=TaintedRogueAPI.bloodied(h);
            if(next!=unbounded){unbounded=next;chargeCap=TaintedRogueRules.cap(level(),unbounded);charge=Math.min(charge,chargeCap);}
            if(h.ghostForm){
                remaining=0;dashReady=false;
                if(charge<chargeCap){float missing=chargeCap-charge;float delay=Math.max(5,45-missing-5*Math.max(0,level()-7)/3f);partialCharge+=TaintedRogueRules.RECHARGE_FACTOR*rechargeSpeedMultiplier(h)/delay;while(partialCharge>=1&&charge<chargeCap){partialCharge--;directCharge(1);}if(charge==chargeCap)partialCharge=0;}
            }else if(--remaining<=0){
                if(charge>0)consume(h);
                else if(!TaintedRogueAPI.negative(h)){TaintedRogueAPI.enter(h,0,false);dashReady=false;}
            }
            updateQuickslot();spend(TICK);return true;
        }
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("remaining",remaining);b.put("dashReady",dashReady);b.put("unbounded",unbounded);}
    @Override public void restoreFromBundle(Bundle b){unbounded=b.getBoolean("unbounded");super.restoreFromBundle(b);chargeCap=TaintedRogueRules.cap(level(),unbounded);remaining=b.getInt("remaining");dashReady=b.getBoolean("dashReady");}
}
