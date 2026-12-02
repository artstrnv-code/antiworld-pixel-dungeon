package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
public class FungalSprite extends MobSprite {
    public FungalSprite(){this("sprites/fungal_mushroom.png",16,16,new Integer[]{0,0,1},new Integer[]{0},new Integer[]{0},new Integer[]{2,3,4});}
    protected FungalSprite(String file,int w,int h,Integer[] i,Integer[] r,Integer[] a,Integer[] d){texture(file);TextureFilm f=new TextureFilm(texture,w,h);idle=new Animation(2,true);idle.frames(f,(Object[])i);run=new Animation(10,true);run.frames(f,(Object[])r);attack=new Animation(12,false);attack.frames(f,(Object[])a);die=new Animation(10,false);die.frames(f,(Object[])d);play(idle);}
    public static class Special extends FungalSprite {public Special(){super("sprites/special_mushroom.png",16,16,new Integer[]{0,0,1},new Integer[]{0},new Integer[]{0},new Integer[]{2,3,4});}}
    public static class Rat extends FungalSprite {public Rat(){super("sprites/fungal_rat.png",16,15,new Integer[]{0,0,1},new Integer[]{6,7,8,9,10},new Integer[]{2,3,4,5,0},new Integer[]{11,12,13,14});}}
    public static class Gnoll extends FungalSprite {public Gnoll(){super("sprites/fungal_gnoll.png",12,15,new Integer[]{0,0,1},new Integer[]{4,5,6,7},new Integer[]{2,3,0},new Integer[]{8,9,10});}}
}
