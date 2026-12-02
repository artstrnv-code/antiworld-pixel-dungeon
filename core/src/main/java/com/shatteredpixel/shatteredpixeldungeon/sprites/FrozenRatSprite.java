// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class FrozenRatSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    public FrozenRatSprite(){texture("sprites/frozen_rat.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,2,true,0,0,0,1);run=animation(f,6,true,6,7,8,9,10);attack=animation(f,12,false,2,3,4,5,0);die=animation(f,10,false,11,12,13,14);
        extras.put("melee",animation(f,12,false,2,3,4,5,0));
        extras.put("cast",animation(f,7,false,15,16,0));
        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();return;}super.onComplete(a);}
}
