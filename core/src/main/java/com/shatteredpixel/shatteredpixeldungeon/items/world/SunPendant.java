// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.PopulationIIIRules;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class SunPendant extends Ring {
    {image=ItemSpriteSheet.WORLD_SUN_PENDANT;buffClass=Solar.class;unique=true;}
    @Override public void reset(){super.reset();image=ItemSpriteSheet.WORLD_SUN_PENDANT;}
    @Override public boolean isKnown(){return true;}
    @Override public void setKnown(){if(com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero!=null)super.setKnown();}
    @Override protected RingBuff buff(){return new Solar();}
    public class Solar extends RingBuff {}
    @Override protected String statsInfo(){return Messages.get(this,"stats",11*Math.max(0,com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero==null?level()+1:soloBuffedBonus()));}
    @Override public String upgradeStat1(int level){return "+"+(11*Math.max(0,level+1))+"%";}
    /** Hero attackProc is only invoked after a successful hit. Fire immunities remain native. */
    public static int onHit(Char hero,Char target,int damage){
        int bonus=getBuffedBonus(hero,Solar.class);
        if(bonus<=0||target.alignment!=Char.Alignment.ENEMY||!target.isAlive())return damage;
        if(!target.isImmune(Burning.class))Buff.affect(target,Burning.class).reignite(target);
        return PopulationIIIRules.pendantDamage(damage,bonus);
    }
}
