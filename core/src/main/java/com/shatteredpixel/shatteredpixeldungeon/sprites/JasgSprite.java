// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.JasgMobs;
/** Approved V2 sheets, without resizing or colour changes. */
public class JasgSprite extends MobSprite {
    protected JasgSprite(String name,int size,int[] i,int[] r,int[] a,int[] d){texture("sprites/jasg_"+name+".png");TextureFilm f=new TextureFilm(texture,size,size);idle=anim(f,3,true,i);run=anim(f,10,true,r);attack=anim(f,10,false,a);zap=attack;operate=attack;die=anim(f,9,false,d);play(idle);}
    private static Animation anim(TextureFilm f,int fps,boolean loop,int[] ids){Animation a=new Animation(fps,loop);Object[] v=new Object[ids.length];for(int k=0;k<ids.length;k++)v[k]=ids[k];a.frames(f,v);return a;}
    public static class Strongman extends JasgSprite {public Strongman(){super("strongman",16,new int[]{0,0,1,0},new int[]{0},new int[]{0},new int[]{11,12,13,14});}}
    public static class Thrower extends JasgSprite {public Thrower(){super("thrower",16,new int[]{0,1,0,0},new int[]{0,2,3,4},new int[]{10,11,12,0},new int[]{5,6,7,8,9});}}
    public static class Advanced extends JasgSprite {public Advanced(){super("advanced_thrower",16,new int[]{0,1,0,0},new int[]{0,2,3,4},new int[]{10,11,12,0},new int[]{5,6,7,8,9});}}
    public static class Fort extends JasgSprite {public Fort(){super("snow_fortification",16,new int[]{0},new int[]{0},new int[]{0},new int[]{0});}private int stage=-1;public void stage(int n){if(n==stage)return;stage=n;idle=anim(new TextureFilm(texture,16,16),1,true,new int[]{n-1});play(idle);}}
    public static class Wood extends JasgSprite {public Wood(){super("wood_fortification",16,new int[]{0},new int[]{0},new int[]{0},new int[]{0});}}
    public static class Sign extends JasgSprite {public Sign(){super("jasg_sign",16,new int[]{0},new int[]{0},new int[]{0},new int[]{0});}}
    public static class Player extends JasgSprite {
        public Player(){super("jasg_player",18,new int[]{0,0,1,0},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12});operate=anim(new TextureFilm(texture,18,18),10,false,new int[]{16,17,16,17});}
        public void stride(int cell){place(cell);play(run);}
        @Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);if(ch instanceof JasgMobs.Player){JasgMobs.Player b=(JasgMobs.Player)ch;if(cell==b.pos&&b.hasCoordinates()){p.x+=(b.fx()-cell%Dungeon.level.width())*16;p.y+=(b.fy()-cell/Dungeon.level.width())*16;}}return p;}
    }
}
