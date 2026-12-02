// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
/** Special actions have their own frame sequences. Combat resolves through an explicit callback. */
public class MultiratSprite extends MobSprite {
    private Animation hurtFrame;
    private final Animation bow,magic,prepare,air,land,summon,vanish;
    public MultiratSprite(){
        texture("sprites/multirat.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=anim(f,3,true,0,1);run=anim(f,12,true,2,3,4,5,6);
        attack=anim(f,10,false,7,8,0);die=anim(f,10,false,20,21,22);
        bow=anim(f,10,false,9,10,0);magic=anim(f,10,false,11,12,0);zap=magic;
        prepare=anim(f,8,false,13,13);air=anim(f,8,true,14);land=anim(f,10,false,15,0);
        summon=anim(f,9,false,16,17,0);vanish=anim(f,8,false,18,0);hurtFrame=new Animation(12,false);hurtFrame.frames(f,19,0);play(idle);
    }
    private Animation anim(TextureFilm f,int fps,boolean loop,Integer... indices){Animation a=new Animation(fps,loop);a.frames(f,(Object[])indices);return a;}
    public void special(String action,int target,Callback done){
        turnTo(ch.pos,target);
        Animation a;
        switch(action){case "bow":a=bow;break;case "magic":a=magic;break;case "prepare":a=prepare;break;
            case "land":a=land;break;case "summon":a=summon;break;case "vanish":a=vanish;break;default:a=attack;}
        animCallback=()->{idle();if(done!=null)done.call();};play(a);
    }
    public void leap(int from,int to,Callback done){play(air);jump(from,to,done);}
    @Override public synchronized void flash(){
        super.flash();if(curAnim==idle&&ch!=null&&ch.isAlive())play(hurtFrame);
    }
    @Override public synchronized void onComplete(Animation anim){
        if(anim==hurtFrame){idle();return;}super.onComplete(anim);
    }
}
