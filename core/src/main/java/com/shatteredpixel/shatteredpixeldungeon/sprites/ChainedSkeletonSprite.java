// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class ChainedSkeletonSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    public ChainedSkeletonSprite(){texture("sprites/chained_skeleton_npc.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,2,true,0,0,0,1);run=idle.clone();attack=animation(f,4,false,0,2,0);die=animation(f,8,false,3,4,5,6);
        extras.put("talk",animation(f,4,false,0,2,0));
        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();return;}super.onComplete(a);}
}
