// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
/** Persistent native ally: no duration timer, strength fixed at the summoner's current level. */
public class SummonedShadow extends Mob {
    private int summonerLevel=1;
    {spriteClass=WorldNPCSprites.SummonedShadowArt.class;alignment=Alignment.ALLY;state=WANDERING;intelligentAlly=true;EXP=0;lootChance=0;}
    public SummonedShadow(){scale(1);}
    public SummonedShadow scale(int level){summonerLevel=Math.max(1,level);HP=HT=PopulationIIIRules.shadowHP(summonerLevel);defenseSkill=PopulationIIIRules.shadowDefense(summonerLevel);return this;}
    @Override public int attackSkill(Char target){return PopulationIIIRules.shadowAttack(summonerLevel);}
    @Override public int damageRoll(){return Random.NormalIntRange(PopulationIIIRules.shadowMinDamage(summonerLevel),PopulationIIIRules.shadowMaxDamage(summonerLevel));}
    @Override public boolean reset(){return true;}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("wp3_summoner_level",summonerLevel);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);summonerLevel=Math.max(1,b.getInt("wp3_summoner_level"));defenseSkill=PopulationIIIRules.shadowDefense(summonerLevel);}
}
