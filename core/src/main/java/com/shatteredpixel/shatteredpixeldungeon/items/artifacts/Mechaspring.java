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
        @Override public void onSelect(Integer cell){
            Level l=Dungeon.level;if(cell==null||!h.isAlive()||!h.belongings.contains(Mechaspring.this)||charge<=0)return;
            boolean pogo=h.hasTalent(Talent.POGO);
            if(cell==h.pos||!landing(h,l,cell)||(!l.heroFOV[cell]&&(!pogo||!l.visited[cell]))||h.rooted){GLog.w(Messages.get(Mechaspring.this,"invalid"));return;}
            ArrayList<Integer> route=new ArrayList<>();
            if(!pogo||clear(h.pos,cell)){route.add(cell);}else{
                boolean[] pass=new boolean[l.length()];for(int i=0;i<pass.length;i++)pass[i]=landing(h,l,i)&&(l.visited[i]||l.heroFOV[i]);pass[h.pos]=true;
                com.watabou.utils.PathFinder.Path path=com.watabou.utils.PathFinder.find(h.pos,cell,pass);
                if(path==null){GLog.w(Messages.get(Mechaspring.this,"invalid"));return;}
                // Compress a walking path into the longest unobstructed jump segments.
                int from=h.pos;while(!path.isEmpty()){int next=path.removeFirst();while(!path.isEmpty()&&clear(from,path.getFirst()))next=path.removeFirst();route.add(next);from=next;}
            }
            if(route.size()>charge){GLog.w(Messages.get(Mechaspring.this,"empty"));return;}
            h.busy();jumpLeg(h,route,0);
        }

    });}
    public boolean crownLanding(Hero h,int cell){Level l=Dungeon.level;return h.isAlive()&&!h.rooted&&cell!=h.pos&&landing(h,l,cell)&&l.heroFOV[cell];}
    public void crownJump(Hero h,int to){
        charge=chargeCap;partialCharge=0;updateQuickslot();int from=h.pos;
        h.busy();Alpha30Talents.jumpDamage(h,from,level(),true);
        h.sprite.jump(from,to,()->{h.move(to,false);if(!h.isAlive())return;h.sprite.place(h.pos);Alpha30Talents.jumpDamage(h,h.pos,level(),false);Dungeon.observe();GameScene.updateFog();h.spend(1f);h.cleaverAction=h.apdActions;h.next();});
    }
    private boolean landing(Hero h,Level l,int cell){return l.insideMap(cell)&&l.passable[cell]&&!l.solid[cell]&&!l.pit[cell]&&Actor.findChar(cell)==null&&AlchemistEffects.canMove(h,cell);}
    private boolean clear(int from,int to){return new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(from,to,com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_TARGET|com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_SOLID).collisionPos==to;}
    private void jumpLeg(Hero h,ArrayList<Integer> route,int i){
        if(!h.isAlive())return;
        if(i>=route.size()||charge<=0||!landing(h,Dungeon.level,route.get(i))||h.rooted){h.spend(Math.max(1,i));h.cleaverAction=h.apdActions;h.next();return;}
        int from=h.pos,to=route.get(i);charge--;updateQuickslot();Alpha30Talents.jumpDamage(h,from,level(),true);
        h.sprite.jump(from,to,()->{h.move(to,false);if(!h.isAlive())return;h.sprite.place(h.pos);Alpha30Talents.jumpDamage(h,h.pos,level(),false);Dungeon.observe();GameScene.updateFog();jumpLeg(h,route,i+1);});
    }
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
