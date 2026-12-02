// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class FrozenRatKingSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    public FrozenRatKingSprite(){texture("sprites/frozen_rat_king.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,5,true,0);run=idle.clone();attack=animation(f,5,false,0);die=animation(f,5,false,0);

        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();return;}super.onComplete(a);}
}
