package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import java.util.Arrays;
/** Arena with a single moving 13-cell fortress. All weapon logic lives in its actor. */
public class WalkingCastleLevel extends WalkingCityLevel {
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.WALKING_CASTLE,true);}
    @Override protected boolean arena(){return true;}
    @Override protected Mob boss(){return new WalkingCastleBoss();}
    @Override protected boolean build(){
        int n=81;setSize(n,n);Arrays.fill(map,Terrain.WALL);
        for(int y=1;y<n-1;y++)for(int x=1;x<n-1;x++)map[x+y*n]=Terrain.CITY_STREET;
        for(int y=12;y<70;y+=14)for(int x=12;x<70;x+=14)if(Math.abs(x-40)>8||Math.abs(y-40)>8)
            for(int dy=0;dy<3;dy++)for(int dx=0;dx<4;dx++)map[x+dx+(y+dy)*n]=Terrain.WALL;
        int in=40+3*n,out=40+77*n;bossPos=40+40*n;map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
        LevelTransition a=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE),b=new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT);
        transitions.add(a);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,a,AncientContent.up(30)),"entry");RouteGame.anchor(RouteGame.bind(this,b,AncientContent.down(30)),"exit");return true;
    }
    @Override protected void createMobs(){boolean existing=false;for(Mob m:mobs)if(m instanceof WalkingCastleBoss)existing=true;if(!existing){bossPos=40+40*width();super.createMobs();}if(!RouteGame.context().event("boss.walking_castle"))for(int p:new int[]{9+9*81,71+9*81,9+71*81,71+71*81}){boolean present=false;for(Mob m:mobs)if(m instanceof WalkingCastleBoss.Dispenser&&m.pos==p)present=true;if(present)continue;WalkingCastleBoss.Dispenser d=new WalkingCastleBoss.Dispenser();d.pos=p;map[p]=Terrain.CITY_STREET; mobs.add(d);}}
    @Override protected void createItems(){itemsToSpawn.clear();}
}
