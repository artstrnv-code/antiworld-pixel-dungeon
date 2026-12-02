// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Frame indices match the approved ALPHA5 frames.json. */
public class RatArcherSprite extends MobSprite {
    private Animation hurtFrame;
    public RatArcherSprite(){
        texture("sprites/rat_archer.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(3,true);idle.frames(f,0,1);
        run=new Animation(12,true);run.frames(f,2,3,4,5,6);
        attack=new Animation(10,false);attack.frames(f,7,8,9);
        zap=attack;die=new Animation(10,false);die.frames(f,11,12,13,14);hurtFrame=new Animation(12,false);hurtFrame.frames(f,10,0);play(idle);
    }
    @Override public synchronized void flash(){
        super.flash();if(curAnim==idle&&ch!=null&&ch.isAlive())play(hurtFrame);
    }
    @Override public synchronized void onComplete(Animation anim){
        if(anim==hurtFrame){idle();return;}super.onComplete(anim);
    }
}
