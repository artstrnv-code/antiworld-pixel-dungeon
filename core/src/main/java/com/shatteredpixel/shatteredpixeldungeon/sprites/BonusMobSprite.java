// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;
/** Sprite sheets exported from the approved matrices; native frame ordering preserved. */
public class BonusMobSprite extends MobSprite {
    protected BonusMobSprite(String file,int[] i,int[] r,int[] a,int[] d){
        texture("sprites/"+file+".png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=anim(f,3,true,i);run=anim(f,10,true,r);attack=anim(f,10,false,a);zap=attack;operate=attack;die=anim(f,8,false,d);play(idle);
    }
    private Animation anim(TextureFilm f,int fps,boolean loop,int[] ids){Animation a=new Animation(fps,loop);Object[] v=new Object[ids.length];for(int i=0;i<ids.length;i++)v[i]=ids[i];a.frames(f,v);return a;}
    public static class DrownedRat extends BonusMobSprite {public DrownedRat(){super("drowned_rat",new int[]{0,0,0,1},new int[]{6,7,8,9,10},new int[]{2,3,4,5,0},new int[]{11,12,13,14});}}
    public static class Snail extends BonusMobSprite {public Snail(){super("settling_snail",new int[]{0,1},new int[]{2,3},new int[]{0,1},new int[]{5,6});}}
    public static class SlimySnail extends BonusMobSprite {public SlimySnail(){super("slimy_snail",new int[]{0,1},new int[]{2,3},new int[]{0,1},new int[]{5,6});}}
    public static class GnollSkeleton extends BonusMobSprite {public GnollSkeleton(){super("gnoll_skeleton",new int[]{0,0,0,1,2,3},new int[]{4,5,6,7,8,9},new int[]{14,15,16},new int[]{10,11,12,13});}}
    public static class SewageSlime extends BonusMobSprite {public SewageSlime(){super("sewage_slime",new int[]{0,1,1,0},new int[]{0,2,3,3,2,0},new int[]{2,3,4,6,5},new int[]{0,5,6,7});}}
    public static class Leukocyte extends BonusMobSprite {public Leukocyte(){super("leukocyte",new int[]{0,1},new int[]{2,3},new int[]{4,5,0},new int[]{7,8});}}
    public static class Phagocyte extends BonusMobSprite {public Phagocyte(){super("phagocyte",new int[]{0,1},new int[]{2,3},new int[]{4,5,0},new int[]{7,8});}}
    public static class RedCell extends BonusMobSprite {public RedCell(){super("red_blood_cell",new int[]{0,1},new int[]{2,3},new int[]{4,5,0},new int[]{7,8});}}
    public static class ATP extends BonusMobSprite {public ATP(){super("atp_molecule",new int[]{0,1},new int[]{2,3},new int[]{4,5,0},new int[]{7,8});}}
    public static class Virus extends BonusMobSprite {public Virus(){super("virus",new int[]{0,1},new int[]{2,3},new int[]{4,5,0},new int[]{7,8});}}
}
