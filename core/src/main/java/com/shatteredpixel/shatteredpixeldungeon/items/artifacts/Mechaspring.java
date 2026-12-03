// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.Alpha25Rules;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
/** The robot cannot equip ordinary artifacts, so this unique mechanism operates from its backpack. */
public class Mechaspring extends Artifact {
    private static final String JUMP="JUMP";
    {image=ItemSpriteSheet.MECHASPRING;unique=true;levelCap=10;chargeCap=2;charge=2;defaultAction=JUMP;levelKnown=true;cursedKnown=true;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(MechanicalHunterAPI.robot(h))a.add(JUMP);return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!JUMP.equals(action)||!MechanicalHunterAPI.robot(h))return;if(charge<=0){GLog.w(Messages.get(this,"empty"));return;}GameScene.selectCell(new CellSelector.Listener(){
        @Override public String prompt(){return Messages.get(Mechaspring.this,"prompt");}
        @Override public void onSelect(Integer cell){Level l=Dungeon.level;if(cell==null||!h.isAlive()||!h.belongings.contains(Mechaspring.this)||charge<=0)return;if(cell==h.pos||!l.insideMap(cell)||!l.heroFOV[cell]||!l.passable[cell]||l.solid[cell]||l.pit[cell]||Actor.findChar(cell)!=null||!AlchemistEffects.canMove(h,cell)||h.rooted){GLog.w(Messages.get(Mechaspring.this,"invalid"));return;}int from=h.pos;charge--;updateQuickslot();h.busy();h.sprite.jump(from,cell,()->{h.move(cell,false);h.sprite.place(h.pos);Dungeon.observe();GameScene.updateFog();h.spendAndNext(1f);});}
    });}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);chargeCap=Alpha25Rules.springCapacity(level());charge=Math.max(0,Math.min(chargeCap,b.getInt("charge")));}
    @Override public boolean doEquip(Hero h){return false;}
    public void tick(){if(charge>=chargeCap){partialCharge=0;return;}partialCharge=Alpha25Rules.springProgress(partialCharge,level());if(Alpha25Rules.springReady(partialCharge)){partialCharge=0;charge++;updateQuickslot();}}
    public void kill(){if(level()>=10)return;if(++exp>=Alpha25Rules.springKills(level())){exp=0;upgrade();chargeCap=Alpha25Rules.springCapacity(level());updateQuickslot();}}
    public static Mechaspring find(Hero h){return h.belongings.getItem(Mechaspring.class);}
    public static class Recharger extends Buff {
        {revivePersists=true;}
        @Override public boolean act(){if(target instanceof Hero){Mechaspring a=find((Hero)target);if(a!=null)a.tick();}spend(TICK);return true;}
    }
}
