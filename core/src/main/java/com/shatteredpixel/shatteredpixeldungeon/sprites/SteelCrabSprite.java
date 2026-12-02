// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class SteelCrabSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    public SteelCrabSprite(){texture("sprites/steel_crab.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,5,true,0,1,0,2);run=animation(f,10,true,3,4,5,6);attack=animation(f,5,false,0,1,0,2);die=animation(f,12,false,10,11,12,13);
        extras.put("windup",animation(f,5,false,7,8,14,8));
        extras.put("sweep",animation(f,12,false,15,9,0));
        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();return;}super.onComplete(a);}
}
