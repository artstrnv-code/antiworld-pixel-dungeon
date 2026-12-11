// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.watabou.utils.Random;
/** A neutral ordinary creature, no spells, summons or unique combat abilities. */
public class CharmingGremlin extends Mob {
    {spriteClass=WorldNPCSprites.CharmingGremlinArt.class;HP=HT=22;defenseSkill=10;EXP=0;lootChance=0;alignment=Alignment.NEUTRAL;state=WANDERING;}
    @Override protected boolean act(){if(Dungeon.level.heroFOV[pos])Bestiary.setSeen(getClass());return super.act();}
    @Override public int attackSkill(Char target){return 12;}
    @Override public int damageRoll(){return Random.NormalIntRange(3,7);}
    @Override public boolean reset(){return true;}
}
