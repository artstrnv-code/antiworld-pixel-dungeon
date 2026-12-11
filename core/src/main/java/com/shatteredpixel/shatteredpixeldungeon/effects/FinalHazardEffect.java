package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.*;
import com.watabou.utils.PointF;
/** Short-lived visual only. Logical hits are resolved by the scheduler, never by frames. */
public final class FinalHazardEffect extends Image {
 private final PointF from,to;private final int size,frames;private float age;
 private FinalHazardEffect(String file,int a,int b){super("effects/"+file+".png");size=file.equals("djinn_sand_vortex")?32:16;frames=Math.max(1,(int)width()/size);frame(0,0,size,size);originToCenter();from=DungeonTilemap.tileCenterToWorld(a);to=DungeonTilemap.tileCenterToWorld(b);x=from.x-size/2f;y=from.y-size/2f;if(a!=b)angle=(float)Math.toDegrees(Math.atan2(to.y-from.y,to.x-from.x));}
 public static void showDirected(String file,int p,int dx,int dy){if(Game.scene() instanceof GameScene){FinalHazardEffect e=new FinalHazardEffect(file,p,p);e.angle=(float)Math.toDegrees(Math.atan2(dy,dx));GameScene.effect(e);}}
 public static void show(String file,int a,int b){if(Game.scene() instanceof GameScene)GameScene.effect(new FinalHazardEffect(file,a,b));}
 @Override public void update(){super.update();age+=Game.elapsed;float t=Math.min(1,age/.4f);frame(Math.min(frames-1,(int)(t*frames))*size,0,size,size);x=from.x+(to.x-from.x)*t-size/2f;y=from.y+(to.y-from.y)*t-size/2f;if(t>=1)killAndErase();}
}
