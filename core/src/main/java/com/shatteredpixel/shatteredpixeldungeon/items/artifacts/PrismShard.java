package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import java.util.ArrayList;
/** Unique boss artifact; native artifact slots and passive recharge are retained. */
public class PrismShard extends Artifact {
 public static final String AC_REFLECT="REFLECT",AC_BEAM="BEAM";
 {image=ItemSpriteSheet.PRISM_SHARD;levelCap=10;chargeCap=4;charge=4;unique=true;levelKnown=cursedKnown=true;defaultAction=AC_REFLECT;}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> list=super.actions(h);if(isEquipped(h)&&!curseDisablesEffect()&&h.buff(MagicImmune.class)==null){list.add(AC_REFLECT);if(ArtifactAPI.primary(this))list.add(AC_BEAM);}return list;}
 @Override public void execute(Hero h,String action){super.execute(h,action);boolean beam=AC_BEAM.equals(action);if(!beam&&!AC_REFLECT.equals(action))return;
  if(!isEquipped(h)||curseDisablesEffect()||h.buff(MagicImmune.class)!=null||beam&&!ArtifactAPI.primary(this))return;
  if(charge<=0){GLog.w(Messages.get(this,"empty"));return;}
  GameScene.selectCell(new CellSelector.Listener(){
   public void onSelect(Integer p){if(p==null||p==h.pos||!h.isAlive()||!Dungeon.level.insideMap(p)||!Dungeon.level.heroFOV[p]||!isEquipped(h)||charge<=0)return;
    double direction=GnomeOpticsRules.angle(h.pos,p,Dungeon.level.width());
    if(!beam&&!GnomeOptics.place(Dungeon.level,p,false,direction+180,TaintedMageAPI.isJeweler(h)?-1:10,true,h.pos,h.pos)){GLog.w(Messages.get(PrismShard.this,"blocked"));return;}
    charge--;int damage=GnomeOptics.fire(h.pos,direction,false,4+level()/2,PrismShard.this);exp+=damage;
    while(level()<levelCap&&exp>=12+8*level()){exp-=12+8*level();upgrade();}
    TaintedMageAPI.artifactUsed(h);Invisibility.dispel();updateQuickslot();h.spendAndNext(1f);
   }
   public String prompt(){return Messages.get(PrismShard.this,"prompt");}
  });
 }
 @Override public PrismShard upgrade(){if(level()<levelCap){super.upgrade();chargeCap=4+level();}return this;}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);chargeCap=4+level();}
 @Override protected ArtifactBuff passiveBuff(){return new Recharge();}
 @Override public void charge(Hero h,float amount){if(curseDisablesEffect()||h.buff(MagicImmune.class)!=null)return;partialCharge+=Math.max(0,amount);while(partialCharge>=1&&charge<chargeCap){partialCharge--;gainNativeCharge();}if(charge>=chargeCap)partialCharge=0;updateQuickslot();}
 public class Recharge extends ArtifactBuff { @Override public boolean act(){if(target instanceof Hero)PrismShard.this.charge((Hero)target,Artifact.rechargeSpeedMultiplier(target)/25f);spend(TICK);return true;} }
}
