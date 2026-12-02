package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.BarberBoss;
import com.watabou.noosa.TextureFilm;

/** All indices match the approved 20x20 manual sprite strip. */
public class BarberSprite extends MobSprite {
    private final Animation chained, free, broken, throwing, hurt;
    public BarberSprite(){texture("sprites/barber.png");TextureFilm f=new TextureFilm(texture,20,20);
        chained=new Animation(2,true);chained.frames(f,0,1);broken=new Animation(8,false);broken.frames(f,2);
        free=new Animation(3,true);free.frames(f,3,4);idle=chained;
        run=new Animation(10,true);run.frames(f,5,6,7,8,9,10);attack=new Animation(10,false);attack.frames(f,11,12,13);
        throwing=new Animation(8,false);throwing.frames(f,14,15);hurt=new Animation(8,false);hurt.frames(f,16);die=new Animation(8,false);die.frames(f,17);play(idle);
    }
    @Override public void link(Char ch){super.link(ch);idle=((BarberBoss)ch).started()?free:chained;play(idle);}
    public void release(){idle=free;play(broken);}
    @Override public void flash(){super.flash();if(ch instanceof BarberBoss&&((BarberBoss)ch).started()&&curAnim==idle)play(hurt);}
    public void throwKnife(int target){turnTo(ch.pos,target);play(throwing);}
    @Override public void update(){super.update();if(ch instanceof BarberBoss&&ch.isAlive())alpha(ch.invisible>0?0f:1f);}
    @Override public void onComplete(Animation a){super.onComplete(a);if(a==broken||a==throwing||a==hurt)idle();}
}
