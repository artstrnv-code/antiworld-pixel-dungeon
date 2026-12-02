package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class MechanicalCompanionSprite extends MobSprite {
    public MechanicalCompanionSprite(){texture("sprites/tainted_duelist.png");TextureFilm f=new TextureFilm(texture,12,15);idle=new Animation(2,true);idle.frames(f,0,1);run=new Animation(10,true);run.frames(f,2,3,4,5,6,7);attack=new Animation(12,false);attack.frames(f,13,14,15,0);die=new Animation(8,false);die.frames(f,8,9,10,11,12);play(idle);}
}
