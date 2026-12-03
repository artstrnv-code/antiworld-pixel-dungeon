package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
/** The queen's poison lingers for exactly the specified number of blob ticks. */
public class TalentPoisonCloud extends ToxicGas {
    @Override public void seed(Level level,int cell,int duration){int current=cur==null?0:cur[cell];if(duration>current)super.seed(level,cell,duration-current);}
    @Override protected void evolve(){
        java.util.Arrays.fill(off,0);
        int damage=1+Dungeon.scalingDepth()/5;
        for(int p=0;p<cur.length;p++)if(cur[p]>0&&!Dungeon.level.solid[p]){
            off[p]=cur[p]-1;volume+=off[p];Char c=Actor.findChar(p);
            if(c!=null&&c.isAlive()&&!c.isImmune(getClass()))c.damage(damage,this);
        }
    }
}
