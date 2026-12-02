package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Runtime adapter for the pure safety checks. Never promises a route through a pit or fire. */
public final class IndorSafety {
    private IndorSafety() {}
    private static boolean[] walkable() {
        Level l=Dungeon.level; boolean[] result=new boolean[l.length()];
        for(int p=0;p<result.length;p++)result[p]=l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&!l.solid[p]&&(Actor.findChar(p)==null||Actor.findChar(p)==Dungeon.hero);
        return result;
    }
    private static boolean[] hazards() {
        Level l=Dungeon.level;boolean[] result=new boolean[l.length()];
        for(int p=0;p<result.length;p++)if(l.insideMap(p)){
            result[p]=Blob.volumeAt(p,Fire.class)>0||Blob.volumeAt(p,Electricity.class)>0;
            for(int q:com.watabou.utils.PathFinder.NEIGHBOURS9){int c=p+q;if(c>=0&&c<result.length&&Blob.volumeAt(c,MagicalFireRoom.EternalFire.class)>0){result[p]=true;break;}}
        }
        return result;
    }
    public static boolean canDodge(int[] cells,int delay){
        Level l=Dungeon.level;boolean[] strike=new boolean[l.length()];for(int p:cells)if(p>=0&&p<strike.length)strike[p]=true;
        int steps=Dungeon.hero.rooted||Dungeon.hero.paralysed>0?0:Math.max(0,(int)Math.floor(delay*Dungeon.hero.speed()));
        boolean[] walk=walkable();
        if(Blob.volumeAt(Dungeon.hero.pos,com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects.TrapGas.class)>0)for(int p=0;p<walk.length;p++)if(Blob.volumeAt(p,com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects.TrapGas.class)==0)walk[p]=false;
        return ForgeSafety.escape(l.width(),l.height(),walk,hazards(),strike,Dungeon.hero.pos,steps);
    }
    /** A single fire, outside the player's ignition radius, never across an approach. */
    public static boolean placeFire(){
        Level l=Dungeon.level;boolean[] walk=walkable();boolean[] risk=hazards();int hero=Dungeon.hero.pos;
        ArrayList<Integer> candidates=new ArrayList<>();
        for(int p=0;p<l.length();p++)if(walk[p]&&l.distance(p,hero)>=4&&l.distance(p,hero)<=8&&l.getTransition(p)==null&&Actor.findChar(p)==null&&(!(l instanceof ForgeBossLevel)||!((ForgeBossLevel)l).inFurnace(p)))candidates.add(p);
        Random.shuffle(candidates);
        for(int p:candidates){boolean[] available=walk.clone();for(int q=0;q<available.length;q++)if(risk[q]||l.distance(p,q)<=1)available[q]=false;
            int goal=l.entrance();if(!ForgeSafety.connected(l.width(),l.height(),available,hero,goal)||!ForgeSafety.connected(l.width(),l.height(),available,hero,l.exit()))continue;
            // Keep at least two unblocked neighbouring options and every presently connected floor component connected.
            int neighbours=0;for(int q:com.watabou.utils.PathFinder.NEIGHBOURS8)if(hero+q>=0&&hero+q<available.length&&available[hero+q])neighbours++;
            if(neighbours<2)continue;
            boolean ok=true;for(int q:com.watabou.utils.PathFinder.NEIGHBOURS8){int n=p+q;if(n>=0&&n<available.length&&available[n]&&!ForgeSafety.connected(l.width(),l.height(),available,hero,n)){ok=false;break;}}
            if(!ok)continue;GameScene.add(Blob.seed(p,1,MagicalFireRoom.EternalFire.class));return true;
        }return false;
    }
}
