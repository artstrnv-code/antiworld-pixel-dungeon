// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import java.util.HashMap;
public class ForgetMeNotSkeletonSprite extends MobSprite {
    private final HashMap<String,Animation> extras=new HashMap<>();
    private com.watabou.noosa.Group tether;
    private final java.util.ArrayList<com.watabou.noosa.Image> links=new java.util.ArrayList<>();
    @Override public void update(){
        super.update();
        if(ch==null||!ch.isAlive()||parent==null||com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero==null||!visible){if(tether!=null)tether.visible=false;return;}
        com.shatteredpixel.shatteredpixeldungeon.actors.Char hero=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
        if(hero.sprite==null)return;
        if(tether==null){tether=new com.watabou.noosa.Group();parent.addToBack(tether);}
        tether.visible=true;
        float sx=hero.sprite.x+hero.sprite.width()/2,sy=hero.sprite.y+hero.sprite.height()/2;
        float dx=x+width()/2-sx,dy=y+height()/2-sy;
        int n=Math.max(1,(int)Math.ceil(Math.max(Math.abs(dx),Math.abs(dy))/12));
        int frame=Math.abs(dx)>2*Math.abs(dy)?0:Math.abs(dy)>2*Math.abs(dx)?1:dx*dy<0?2:3;
        while(links.size()<n){com.watabou.noosa.Image img=new com.watabou.noosa.Image("sprites/ice_chain.png");tether.add(img);links.add(img);}
        for(int i=0;i<links.size();i++){com.watabou.noosa.Image img=links.get(i);img.visible=i<n;if(i<n){float t=(i+.5f)/n;img.frame(frame*16,0,16,16);img.x=sx+dx*t-8;img.y=sy+dy*t-8;}}
    }
    @Override public void kill(){if(tether!=null){tether.killAndErase();tether=null;links.clear();}super.kill();}
    @Override public void destroy(){if(tether!=null){tether.killAndErase();tether=null;links.clear();}super.destroy();}
    public ForgetMeNotSkeletonSprite(){texture("sprites/forget_me_not_skeleton.png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,5,true,0,0,1,2,3,0);run=idle.clone();attack=animation(f,15,false,14,15,16,0);die=animation(f,12,false,10,11,12,13);
        extras.put("attack",animation(f,15,false,14,15,16,0));
        extras.put("summon",animation(f,10,false,19,18,17,0));
        extras.put("recall",animation(f,10,false,17,18,19));
        zap=attack.clone();play(idle);
    }
    private Animation animation(TextureFilm f,int fps,boolean loop,Integer... frames){Animation a=new Animation(fps,loop);a.frames(f,(Object[])frames);return a;}
    public void prepareRecall(){die=extras.remove("recall");}
    public void special(String key){Animation a=extras.get(key);if(a!=null)play(a);}
    @Override public synchronized void onComplete(Animation a){if(extras.containsValue(a)&&a!=attack&&a!=zap){idle();return;}super.onComplete(a);}
}
