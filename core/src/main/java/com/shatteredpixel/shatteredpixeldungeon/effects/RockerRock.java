package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Image;
import com.watabou.noosa.Game;
import com.watabou.utils.PointF;
/** Nonblocking flying-rock effect. The guard actor owns the saved explosion timer. */
public final class RockerRock extends Image {
 private final PointF start,end;private float time;
 public RockerRock(int from,int to){super("effects/exploding_rock.png");start=DungeonTilemap.tileCenterToWorld(from);end=DungeonTilemap.tileCenterToWorld(to);originToCenter();x=start.x-width/2;y=start.y-height/2;}
 @Override public void update(){super.update();time+=Game.elapsed;float p=Math.min(1,time/.35f);x=start.x+(end.x-start.x)*p-width/2;y=start.y+(end.y-start.y)*p-height/2-12f*4*p*(1-p);angle=360*p;if(p>=1)killAndErase();}
}
