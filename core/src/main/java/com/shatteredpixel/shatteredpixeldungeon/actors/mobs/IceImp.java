// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.IceImpSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
/** A durable ice monster; the warning cell is saved so loading cannot retarget an attack. */
public class IceImp extends Mob {
    private int targetCell=-1, recharge=0;
    {HP=HT=55;EXP=4;maxLvl=9;defenseSkill=5;spriteClass=IceImpSprite.class;}
    @Override public int damageRoll(){return Random.NormalIntRange(3,6);}
    @Override public int attackSkill(Char target){return 12;}
    @Override public void rollToDropLoot(){
        // Always drop a shard, even if the hero has outlevelled the sewer enemies.
        Dungeon.level.drop(new IceShards(),pos).sprite.drop();super.rollToDropLoot();
    }
    @Override protected boolean act(){
        if(paralysed>0 || buff(Terror.class)!=null || buff(Dread.class)!=null){targetCell=-1;return super.act();}
        if(targetCell>=0){
            int p=targetCell;targetCell=-1;recharge=3;
            if(Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p]){
                if(Dungeon.level.heroFOV[p])CellEmitter.center(p).burst(SnowParticle.FACTORY,12);
                Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){ch.damage(Random.NormalIntRange(5,9),new IceGolem.Icicle());if(ch.isAlive())Buff.prolong(ch,Chill.class,3f);if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(this);}
            }
            spend(TICK);return true;
        }
        if(recharge>0)recharge--;
        if(alignment==Alignment.ENEMY && recharge==0 && Dungeon.hero.isAlive() && Dungeon.hero.invisible<=0 && Dungeon.level.heroFOV[pos] && state==HUNTING && Dungeon.level.distance(pos,Dungeon.hero.pos)<=7){
            targetCell=Dungeon.hero.pos;float delay=Math.max(1f,Dungeon.hero.cooldown()+1f);
            GameScene.targetedCell(targetCell,delay);Dungeon.hero.interrupt();spendConstant(delay);return true;
        }
        return super.act();
    }
    @Override public void die(Object cause){
        if(targetCell>=0){
            com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell marker=com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell.cells.get(targetCell);
            if(marker!=null)marker.time=Actor.now()-1;
            targetCell=-1;
        }
        super.die(cause);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("target_cell",targetCell);b.put("recharge",recharge);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);targetCell=b.contains("target_cell")?b.getInt("target_cell"):-1;recharge=b.getInt("recharge");}
}
