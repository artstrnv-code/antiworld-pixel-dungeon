// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.utils.Random;
import java.util.*;
/** Sample once; the warning and collision use the same cells. */
public final class RefractionAPI {
    private RefractionAPI(){}
    public static int[] ray(int from,int to,int phase,boolean full){
        Level l=Dungeon.level;int w=l.width();ArrayList<Integer> a=new ArrayList<>();
        Ballistica straight=new Ballistica(from,to,full?Ballistica.STOP_SOLID:Ballistica.STOP_TARGET|Ballistica.STOP_SOLID);
        List<Integer> path=straight.subPath(1,straight.dist);int bend=-1;
        if(l instanceof CityOfTearsLevel)for(int i=1;i<path.size();i++)if(Random.Int(16)<phase){bend=i;break;}
        if(bend<0)return path.stream().mapToInt(Integer::intValue).toArray();
        a.addAll(path.subList(0,bend));int start=path.get(bend-1),next=path.get(bend),x=start%w,y=start/w;
        int dx=Integer.signum(next%w-x),dy=Integer.signum(next/w-y);
        dx=Integer.signum(dx+Random.IntRange(-1,1));dy=Integer.signum(dy+Random.IntRange(-1,1));if(dx==0&&dy==0)dx=1;
        for(int i=bend;i<path.size();i++){x+=dx;y+=dy;if(x<1||y<1||x>=w-1||y>=l.height()-1)break;int p=x+y*w;if(l.solid[p])break;a.add(p);}
        return a.stream().mapToInt(Integer::intValue).toArray();
    }
    /** Refract a player wand without altering other projectiles or regions. */
    public static boolean wand(Ballistica b,int range,boolean penetrate){
        if(!(Dungeon.level instanceof CityOfTearsLevel)||b.dist<2||Random.Int(3)!=0)return false;
        Level l=Dungeon.level;int w=l.width(),limit=Math.min(range,b.dist),bend=Random.IntRange(1,Math.max(1,limit-1));
        if(limit<2)return false;
        ArrayList<Integer> path=new ArrayList<>(b.path.subList(0,bend+1));int start=path.get(bend),next=b.path.get(bend+1),x=start%w,y=start/w;
        int dx=Integer.signum(next%w-x),dy=Integer.signum(next/w-y);int oldX=dx,oldY=dy;
        if(dx==0)dx=Random.Int(2)==0?1:-1;else if(dy==0)dy=Random.Int(2)==0?1:-1;else if(Random.Int(2)==0)dx=0;else dy=0;
        if(dx==oldX&&dy==oldY)return false;
        for(int i=bend;i<limit;i++){x+=dx;y+=dy;if(x<1||y<1||x>=w-1||y>=l.height()-1)break;int c=x+y*w;if(!penetrate&&l.solid[c])break;path.add(c);if(!penetrate&&Actor.findChar(c)!=null)break;}
        b.path=path;b.dist=path.size()-1;b.collisionPos=path.get(b.dist);return true;
    }
    public static void impact(int[] cells,Char source,int damage,boolean red){Set<Integer> unique=new LinkedHashSet<>();for(int p:cells)unique.add(p);for(int p:unique){if(!Dungeon.level.insideMap(p))continue;if(Dungeon.level.heroFOV[p])CellEmitter.get(p).burst(Speck.factory(red?Speck.RED_LIGHT:Speck.STAR),3);Char ch=Actor.findChar(p);if(ch!=null&&ch!=source){ch.damage(damage,source);if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(source);}}}
    public static void warn(int[] cells,float delay){for(int p:cells)GameScene.targetedCell(p,delay);Dungeon.hero.interrupt();}
}
