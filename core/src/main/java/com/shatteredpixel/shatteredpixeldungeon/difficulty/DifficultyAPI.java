// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.difficulty;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Shared adapter: reads saved run difficulty, never the menu selection. */
public final class DifficultyAPI {
    private DifficultyAPI() {}
    public static boolean hard(){return MetaGame.runDifficulty()==MetaProgress.Difficulty.HARD;}
    public static int count(int n){return HardRules.count(n,hard());}
    public static boolean enemy(Char ch){return hard() && ch instanceof Mob && ch.alignment==Char.Alignment.ENEMY
        && !Char.hasProp(ch,Char.Property.BOSS) && !(ch instanceof Goo.MiniGoo) && !(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC) && !Char.hasProp(ch,Char.Property.OBJECT);}
    public static float factor(Char ch){return enemy(ch)?HardRules.STAT:1f;}
    public static boolean extra(boolean strength){return hard() && HardRules.extraFloors(Dungeon.seed,strength).contains(Dungeon.depth);}
    public static void shop(ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> items){
        if(hard() && Random.Int(100)<HardRules.CATALYST_CHANCE)items.add(new TrinketCatalyst());
    }
    public static ArrayList<Integer> freeCells(int center,int radius){
        ArrayList<Integer> cells=new ArrayList<>(); Level l=Dungeon.level;
        for(int p=0;p<l.length();p++) if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&!l.solid[p]&&l.traps.get(p)==null&&Actor.findChar(p)==null
            && l.getTransition(p)==null && l.distance(center,p)<=radius)cells.add(p);
        Random.shuffle(cells);return cells;
    }
    /** Spawn safely, never on the hero or stairs. */
    public static void spawn(Mob m,int cell){m.pos=cell;m.state=m.HUNTING;GameScene.add(m);Dungeon.level.occupyCell(m);}
    public static void challengeBurst(){
        if(!hard())return;
        int before=Dungeon.challenges;
        Dungeon.challenges=HardRules.extraChallenges(Dungeon.challenges,Challenges.MASKS,Dungeon.seed ^ 0x594f47L);
        for(int i=0;i<Challenges.MASKS.length;i++)if((before&Challenges.MASKS[i])==0&&(Dungeon.challenges&Challenges.MASKS[i])!=0)
            com.shatteredpixel.shatteredpixeldungeon.utils.GLog.w(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get("challenges."+Challenges.NAME_IDS[i]));
    }
}
