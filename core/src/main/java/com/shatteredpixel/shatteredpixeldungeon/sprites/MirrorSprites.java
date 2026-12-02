// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Approved 16x16 sheets; animation tables are generated from frames.json. */
public class MirrorSprites extends MobSprite {
    private static Object[] box(int[] a){Object[] result=new Object[a.length];for(int i=0;i<a.length;i++)result[i]=a[i];return result;}
    protected Animation hurtFrame, eyes, teeth, castFrame;
    protected void sheet(String name,int[] i,int[] r,int[] a,int[] d,int[] h,int[] c){
        texture("sprites/"+name+".png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(6,true);idle.frames(f,box(i));
        run=new Animation(12,true);run.frames(f,box(r));
        attack=new Animation(12,false);attack.frames(f,box(a));
        die=new Animation(9,false);die.frames(f,box(d));
        hurtFrame=new Animation(14,false);hurtFrame.frames(f,box(h));
        castFrame=new Animation(12,false);castFrame.frames(f,box(c));zap=castFrame;
        play(idle);
    }
    @Override public synchronized void flash(){super.flash();if(curAnim==idle&&ch!=null&&ch.isAlive())play(hurtFrame);}
    @Override public synchronized void onComplete(Animation a){if(a==hurtFrame||a==eyes||a==teeth){idle();return;}super.onComplete(a);}
    public static class Snake extends MirrorSprites {public Snake(){sheet("amalgam_snake",new int[]{0,1,2,3},new int[]{4,5,6,7},new int[]{8,9,10,9,0},new int[]{11,12,13,15},new int[]{14,0},new int[]{8,9,10,9,0});}}
    public static class Thief extends MirrorSprites {public Thief(){sheet("amalgam_thief",new int[]{0,1},new int[]{0,2,3,4},new int[]{10,11,12,0},new int[]{5,6,7,8,9,14},new int[]{13,0},new int[]{10,11,12,0});}}
    public static class Warlock extends MirrorSprites {public Warlock(){sheet("amalgam_warlock",new int[]{0,1},new int[]{0,2,3,4},new int[]{0,5,6},new int[]{7,8,9,10,12},new int[]{11,0},new int[]{0,5,6});}}
    public static class Ghoul extends MirrorSprites {private Animation crumple; public void crumple(){hideEmo();play(crumple);} public Ghoul(){sheet("amalgam_ghoul",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{0,8,9},new int[]{0,10,11,12,13,15},new int[]{14,0},new int[]{0,8,9});TextureFilm t=new TextureFilm(texture,16,16);crumple=new Animation(12,false);crumple.frames(t,0,10,11,12,13);}}
    public static class Eye extends MirrorSprites { private Animation charging; public void chargeArt(){play(charging);} public Eye(){sheet("amalgam_eye",new int[]{0,1,2},new int[]{5,6},new int[]{4,3},new int[]{7,8,9,11},new int[]{10,0},new int[]{4,3});TextureFilm t=new TextureFilm(texture,16,16);charging=new Animation(10,true);charging.frames(t,3,4);}}
    public static class Ghost extends MirrorSprites {public Ghost(){sheet("amalgam_ghost",new int[]{0,1},new int[]{0,1},new int[]{0,2,3},new int[]{0,4,5,6,7,9},new int[]{8,0},new int[]{0,2,3});}}
    public static class Bee extends MirrorSprites {public Bee(){sheet("amalgam_bee",new int[]{0,1,2},new int[]{0,1,2},new int[]{3,4,5,6},new int[]{7,8,9,10,12},new int[]{11,0},new int[]{3,4,5,6});}}
    public static class You extends MirrorSprites {
        private int last=-1; private boolean melting;
        public void falseDeath(){melting=true;play(die);}
        @Override public synchronized void onComplete(Animation a){if(melting&&a==die){melting=false;visible=false;return;}super.onComplete(a);}
        public You(){form(0);}
        public void form(int f){if(f==last)return;melting=false;last=f;switch(f){
            case 0:sheet("you_warrior",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 1:sheet("you_mage",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 2:sheet("you_rogue",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 3:sheet("you_huntress",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 4:sheet("you_duelist",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 5:sheet("you_cleric",new int[]{0,1},new int[]{2,3,4,5,6,7},new int[]{13,14,15,0},new int[]{8,9,10,11,12},new int[]{21,22,0},new int[]{16,17,16,17});break;
            case 6:sheet("you_phase2",new int[]{0,1,2,3},new int[]{1,2,3,0},new int[]{2,3,1},new int[]{8,9},new int[]{4,5,0},new int[]{2,3,1});break;
        } {TextureFilm t=new TextureFilm(texture,16,16);eyes=new Animation(12,false);eyes.frames(t,f==6?6:23,0);teeth=new Animation(12,false);teeth.frames(t,f==6?7:24,0);}}
        @Override public synchronized void flash(){if(curAnim==idle&&ch!=null&&ch.isAlive()&&com.watabou.utils.Random.Int(3)==0){play(com.watabou.utils.Random.Int(2)==0?eyes:teeth);}else super.flash();}
    }
}
