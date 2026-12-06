// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.JasgMobs;
import com.shatteredpixel.shatteredpixeldungeon.content.JasgRules;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
/** Conventional equipped artifact; gains experience only on hostile hits. */
public class SnowballMaker extends Artifact {
    private static final String THROW="THROW";
    {image=ItemSpriteSheet.SNOWBALL_MAKER;unique=true;levelCap=10;chargeCap=3;charge=3;defaultAction=THROW;levelKnown=true;cursedKnown=true;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(isEquipped(h))a.add(THROW);return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!THROW.equals(action))return;if(!isEquipped(h)||curseDisablesEffect()||charge<=0){GLog.w(Messages.get(this,"unready"));return;}
        GameScene.selectCell(new CellSelector.Listener(){@Override public String prompt(){return Messages.get(SnowballMaker.this,"prompt");}@Override public void onSelect(Integer c){
            if(c==null||!h.isAlive()||!isEquipped(h)||curseDisablesEffect()||charge<=0||!Dungeon.level.insideMap(c)||!Dungeon.level.heroFOV[c]||c==h.pos)return;
            Char target=Actor.findChar(c);if(target==null)target=JasgMobs.targetAt(c);if(target==null||target.alignment!=Char.Alignment.ENEMY)return;
            charge--;Char hit=JasgMobs.snowball(h.pos,c,h,2+level()/3,JasgRules.chill(level()),level()>=9);
            if(hit!=null&&hit.alignment==Char.Alignment.ENEMY&&level()<10&&++exp>=JasgRules.hits(level())){exp=0;upgrade();}updateQuickslot();h.spendAndNext(1f);
        }});
    }
    @Override protected ArtifactBuff passiveBuff(){return new Recharger();}
    public class Recharger extends ArtifactBuff {@Override public boolean act(){if(!isCursed()&&charge<chargeCap){partialCharge+=rechargeSpeedMultiplier(target)/10f;if(partialCharge>=1){partialCharge-=1;gainNativeCharge();updateQuickslot();}}else if(charge>=chargeCap)partialCharge=0;spend(TICK);return true;}}
}
