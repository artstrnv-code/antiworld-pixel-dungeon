package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
/** Cosmetic only: two authored matrix frames, independent of game rules. */
public final class WalkingCityWakeEffect extends Image {
    private final TextureFilm film;
    private float age;
    private WalkingCityWakeEffect(int cell){
        super("environment/walking_city_fx.png");film=new TextureFilm(texture,16,16);frame(film.get(0));
        PointF p=DungeonTilemap.tileCenterToWorld(cell);x=p.x-8;y=p.y-8;
    }
    public static void show(int cell){GameScene.effect(new WalkingCityWakeEffect(cell));}
    @Override public void update(){super.update();age+=Game.elapsed;if(age>=.4f){killAndErase();return;}if(age>=.15f)frame(film.get(1));alpha(1-age/.4f);}
}
