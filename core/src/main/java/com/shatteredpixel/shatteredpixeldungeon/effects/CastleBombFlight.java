package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
/** A cosmetic arc for launch and reflection. The actor, not this image, determines impact. */
public final class CastleBombFlight extends Image {
 private final PointF from,to;private float age;
 private CastleBombFlight(int a,int b){super("sprites/castle_bomb.png");from=DungeonTilemap.tileCenterToWorld(a);to=DungeonTilemap.tileCenterToWorld(b);x=from.x-8;y=from.y-8;}
 public static void show(int a,int b){if(Game.scene() instanceof GameScene)GameScene.effect(new CastleBombFlight(a,b));}
 @Override public void update(){super.update();age+=Game.elapsed;float t=Math.min(1f,age/.65f);x=from.x+(to.x-from.x)*t-8;y=from.y+(to.y-from.y)*t-8-48*4*t*(1-t);if(t>=1)killAndErase();}
}
