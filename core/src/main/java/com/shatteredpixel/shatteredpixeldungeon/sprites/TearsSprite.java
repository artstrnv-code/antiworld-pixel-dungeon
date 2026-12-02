// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Native frame sizes, generated from the approved animation manifest. */
public class TearsSprite extends MobSprite {
    private final int size,height; private final int[] i,r,a,d;
    protected TearsSprite(String file,int size,int[] i,int[] r,int[] a,int[] d){this.size=size;this.height=file.equals("apd_tritonian_mage")?15:file.equals("apd_blooming_eye")?18:size;this.i=i;this.r=r;this.a=a;this.d=d;sheet(file);}
    protected void sheet(String file){texture("sprites/"+file+".png");TextureFilm f=new TextureFilm(texture,size,height);idle=anim(f,3,true,i);run=anim(f,10,true,r);attack=anim(f,10,false,a);zap=attack;operate=attack;die=anim(f,8,false,d);play(idle);}
    protected Animation anim(TextureFilm f,int fps,boolean loop,int[] ids){Animation a=new Animation(fps,loop);Object[] v=new Object[ids.length];for(int i=0;i<ids.length;i++)v[i]=ids[i];a.frames(f,v);return a;}
    public static class Guard extends TearsSprite {public Guard(){super("apd_city_guard",16,new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{8,9,10},new int[]{11,12,13,14});}}
    public static class Elder extends TearsSprite {public Elder(){super("apd_withered_elder",16,new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{0,8,9},new int[]{0,10,11,12,13});}}
    public static class Lady extends TearsSprite {public Lady(){super("apd_city_lady",16,new int[]{0,1,2},new int[]{3,4,5,6,7,8},new int[]{9,10,11},new int[]{12});} private Animation closed=idle,opened=anim(new TextureFilm(texture,16,16),3,true,new int[]{15});public void umbrella(boolean up){idle=up?opened:closed;play(idle);}}
    public static class Mage extends TearsSprite {public Mage(){super("apd_tritonian_mage",12,new int[]{0,1},new int[]{0,2,3,4},new int[]{0,5,6},new int[]{0,7,8,9,10});}}
    public static class Acromant extends TearsSprite {public Acromant(){super("apd_acromant",16,new int[]{0,1},new int[]{0,2,0,3},new int[]{0,1},new int[]{6,7,8,9});}}
    public static class Berry extends TearsSprite {public Berry(){super("apd_berry_bush",16,new int[]{0,1},new int[]{0,1},new int[]{2,3,4,0},new int[]{5,6,7,8});}}
    public static class Eye extends TearsSprite {public Eye(){super("apd_blooming_eye",16,new int[]{0,1,2},new int[]{0,1,2},new int[]{0,1,2},new int[]{7,8,9});}}
    public static class King extends TearsSprite {public King(){super("apd_tear_king_p1",24,new int[]{0,1,2},new int[]{3,4,5,6,7,8},new int[]{9,10,11},new int[]{12,13,14,15});} private int phase=1; public void phase(int n){if(n!=phase){phase=n;sheet("apd_tear_king_p"+n);}}}
    public static class Gardener extends TearsSprite {public Gardener(){super("apd_gardener",24,new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{0,8,9},new int[]{10,11,12,13,19});}}
}
