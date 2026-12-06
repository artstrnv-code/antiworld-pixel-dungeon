package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class LoyalDiscipleSprite extends MobSprite {
    public LoyalDiscipleSprite(){
        texture("sprites/loyal_disciple.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(3,true);idle.frames(f,0,0,2,0);
        run=new Animation(10,true);run.frames(f,0,2,0,3);
        attack=new Animation(12,false);attack.frames(f,0,1,1,0);
        die=new Animation(8,false);die.frames(f,0,4,5,6);
        play(idle);
    }
}
