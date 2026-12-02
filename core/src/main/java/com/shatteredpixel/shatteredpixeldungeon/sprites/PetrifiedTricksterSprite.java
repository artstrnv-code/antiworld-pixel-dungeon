// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class PetrifiedTricksterSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    public PetrifiedTricksterSprite(){texture("sprites/petrified_trickster.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,2,true,0,0,1,0);run=idle.clone();attack=animation(f,10,false,7,3,0);die=animation(f,10,false,4,5,6);
        extras.put("frost_dart",animation(f,10,false,7,3,0));
        extras.put("paralytic_dart",animation(f,10,false,8,3,0));
        extras.put("hallucinogenic_dart",animation(f,10,false,9,3,0));
        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void shoot(String key,int target,com.watabou.utils.Callback callback){turnTo(ch.pos,target);Animation a=extras.get(key);animCallback=callback;play(a);}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();if(animCallback!=null){com.watabou.utils.Callback cb=animCallback;animCallback=null;cb.call();}return;}super.onComplete(a);}
}
