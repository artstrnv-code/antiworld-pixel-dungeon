package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.levels.VoidLevel;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VoidSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;

/** A single boss with concurrent regional abilities, not rotating forms. */
public class Vanishing extends Mob {
    {spriteClass=VoidSprite.class;properties.add(Property.BOSS);state=HUNTING;EXP=0;lootChance=0;}
    private int region=1, turns, summons, focus;
    private boolean enraged, stolen, defeated;
    private Item stolenItem;
    public void configure(int region){this.region=region;HP=HT=65+region*45;defenseSkill=7+region*5;}
    @Override public int damageRoll(){return Random.NormalIntRange(3+region*3,8+region*5);}
    @Override public int attackSkill(Char c){return 10+region*6;}
    @Override public int drRoll(){return Random.IntRange(0,region*2+(region==2?4:0));}
    @Override public float attackDelay(){return region==3?.75f:super.attackDelay();}
    @Override public void notice(){super.notice();BossHealthBar.assignBoss(this);Dungeon.level.seal();}
    @Override protected boolean canAttack(Char c){return super.canAttack(c)||(region>=3 && new Ballistica(pos,c.pos,Ballistica.MAGIC_BOLT).collisionPos==c.pos);}
    @Override protected boolean act(){
        BossHealthBar.assignBoss(this);
        if(!Dungeon.level.locked)Dungeon.level.seal();
        if(paralysed==0 && Dungeon.hero.isAlive() && Dungeon.hero.invisible==0){
            turns++;
            // Spectral necromancer: periodically summon a wraith (maximum three alive).
            if(region==1 && turns%5==0){
                int alive=0;for(Mob m:Dungeon.level.mobs)if(m instanceof Wraith)alive++;
                if(alive<3){Wraith w=Wraith.spawnAt(Dungeon.hero.pos,Wraith.class);if(w!=null){w.adjustStats(4);w.EXP=0;summons++;spend(TICK);return true;}}
            }
            // DM-201: corrosive gas when the hero is at a distance.
            if(region==2 && turns%5==0 && !Dungeon.level.adjacent(pos,Dungeon.hero.pos) && new Ballistica(pos,Dungeon.hero.pos,Ballistica.MAGIC_BOLT).collisionPos==Dungeon.hero.pos){
                GameScene.add(Blob.seed(Dungeon.hero.pos,15,CorrosiveGas.class).setStrength(8));spend(TICK);return true;
            }
            // Senior monk: recover the ability to parry; chaos elemental: curse magic.
            if(region==3 && focus>0)focus--;
            if(region==3 && turns%5==0 && new Ballistica(pos,Dungeon.hero.pos,Ballistica.MAGIC_BOLT).collisionPos==Dungeon.hero.pos){
                spend(TICK);CursedWand.cursedZap(null,this,new Ballistica(pos,Dungeon.hero.pos,Ballistica.STOP_TARGET),()->next());return false;
            }
        }
        return super.act();
    }
    @Override public int attackProc(Char enemy,int damage){
        if(region==1 && enemy instanceof Hero && !stolen){
            // Bandit effects, with theft limited to a non-unique, unupgraded item.
            Hero h=(Hero)enemy;Item item=h.belongings.randomUnequipped();
            if(item!=null&&!item.unique&&item.level()<1){
                Item taken=item.detach(h.belongings.backpack);
                if(taken!=null){stolen=true;stolenItem=taken;Buff.prolong(h,Blindness.class,Blindness.DURATION/2f);Buff.affect(h,Poison.class).set(Random.IntRange(6,7));Buff.prolong(h,Cripple.class,Cripple.DURATION/2f);Item.updateQuickslot();}
            }
        }
        if(region==4)Buff.affect(enemy,Ooze.class).set(Ooze.DURATION);
        return super.attackProc(enemy,damage);
    }
    @Override public int defenseProc(Char enemy,int damage){
        if(region==3&&focus==0){focus=6;return -1;}
        if(region==4&&Dungeon.level.adjacent(pos,enemy.pos))Buff.affect(enemy,Ooze.class).set(Ooze.DURATION);
        return super.defenseProc(enemy,damage);
    }
    @Override public void damage(int damage,Object source){
        super.damage(damage,source);
        if(region==2&&isAlive()&&!enraged&&HP<=HT/2){enraged=true;Buff.affect(this,Barrier.class).setShield(HT/2+1);}
    }
    @Override public void rollToDropLoot(){} // the junction is the reward
    @Override public void die(Object cause){
        if(defeated)return;defeated=true;
        // Do not invoke Mob.die: it includes additional APD loot hooks.
        destroy();if(sprite!=null)sprite.die();
        if(Dungeon.level instanceof VoidLevel){
            for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m instanceof Wraith){m.EXP=0;m.destroy();if(m.sprite!=null)m.sprite.die();}
            ((VoidLevel)Dungeon.level).victory(stolenItem);stolenItem=null;
        }
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("void_region",region);b.put("void_turns",turns);b.put("void_summons",summons);b.put("void_focus",focus);b.put("void_enraged",enraged);b.put("void_stolen",stolen);b.put("void_stolen_item",stolenItem);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);region=b.getInt("void_region");turns=b.getInt("void_turns");summons=b.getInt("void_summons");focus=b.getInt("void_focus");enraged=b.getBoolean("void_enraged");stolen=b.getBoolean("void_stolen");stolenItem=(Item)b.get("void_stolen_item");}
}
