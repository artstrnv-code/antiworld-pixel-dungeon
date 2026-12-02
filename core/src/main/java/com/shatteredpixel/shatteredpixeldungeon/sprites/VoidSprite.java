package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Frame layout is defined by the authored sprite matrices. */
public class VoidSprite extends MobSprite {
    public VoidSprite(){
        texture("sprites/vanishing.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(2,true);idle.frames(f,0,1);
        run=new Animation(10,true);run.frames(f,2,3);
        attack=new Animation(12,false);attack.frames(f,4,5,0);
        die=new Animation(6,false);die.frames(f,7,8,9,10);play(idle);
    }
    @Override public void onComplete(Animation anim){
        super.onComplete(anim);
        if(anim==die && com.shatteredpixel.shatteredpixeldungeon.Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.VoidLevel)
            ((com.shatteredpixel.shatteredpixeldungeon.levels.VoidLevel)com.shatteredpixel.shatteredpixeldungeon.Dungeon.level).transportAfterVictory();
    }
    public static class Statue extends MobSprite {
        public Statue(){this(0);}
        protected Statue(int frame){texture("sprites/void_statue.png");TextureFilm f=new TextureFilm(texture,16,16);idle=new Animation(1,true);idle.frames(f,frame);run=idle.clone();attack=idle.clone();die=idle.clone();play(idle);}
    }
    public static class ItemStatue extends Statue {public ItemStatue(){super(1);}}
}
