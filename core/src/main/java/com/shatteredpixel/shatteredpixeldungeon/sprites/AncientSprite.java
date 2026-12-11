package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AncientMobs;
import com.watabou.noosa.TextureFilm;
/** Uses the approved matrix frame ordering. */
public class AncientSprite extends MobSprite {
    protected AncientSprite(){}
    protected AncientSprite(String file,int size,int[] i,int[] r,int[] a,int[] d){configure(file,size,i,r,a,d);}
    protected void configure(String file,int size,int[] i,int[] r,int[] a,int[] d){texture("sprites/"+file+".png");TextureFilm f=new TextureFilm(texture,size,size);idle=anim(f,5,true,i);run=anim(f,10,true,r);attack=anim(f,12,false,a);zap=attack;operate=attack;die=anim(f,8,false,d);play(idle);}
    private Animation anim(TextureFilm f,int fps,boolean loop,int[] ids){Animation a=new Animation(fps,loop);Object[] v=new Object[ids.length];for(int i=0;i<ids.length;i++)v[i]=ids[i];a.frames(f,v);return a;}
    public static class FloorRat extends AncientSprite {public FloorRat(){super("ancient_floor_rat",16,new int[]{0},new int[]{1,0,2,0},new int[]{3,0},new int[]{4});}}
    public static class CeilingRat extends AncientSprite {public CeilingRat(){super("ancient_ceiling_rat",16,new int[]{0,1,2},new int[]{0,3,4},new int[]{0,3,4},new int[]{5});}}
    public static class FloorSlime extends AncientSprite {public FloorSlime(){super("ancient_floor_slime",16,new int[]{0,2,0},new int[]{0,1,2,1},new int[]{3,0},new int[]{4});}}
    public static class CeilingSlime extends AncientSprite {public CeilingSlime(){super("ancient_ceiling_slime",16,new int[]{0,1,2},new int[]{3,4},new int[]{3,4},new int[]{4});}}
    public static class InvertedFly extends AncientSprite {public InvertedFly(){super("ancient_inverted_fly",16,new int[]{0,1,2,3,4,5},new int[]{0,1,2,3,4,5},new int[]{6,7,8,9},new int[]{10,11,12,13,14});}}
    public static class Vampire extends AncientSprite {
        private int phase=-1;
        public Vampire(){refresh(0);}
        private void refresh(int p){if(phase==p)return;phase=p;
            if(p==0)configure("ancient_vampire_hanging",24,new int[]{0,1,0},new int[]{0,1,0},new int[]{0,2},new int[]{2});
            else if(p==1)configure("ancient_vampire_bat",24,new int[]{0,1,2,3},new int[]{1,2,3,0},new int[]{4,0},new int[]{5});
            else if(p==2)configure("ancient_vampire_duelist",24,new int[]{0},new int[]{1,0,2,0},new int[]{4,0},new int[]{5});
        }
        @Override public void linkVisuals(Char ch){if(ch instanceof AncientMobs.SleepingVampire)refresh(((AncientMobs.SleepingVampire)ch).phase());}
        @Override public void update(){if(ch instanceof AncientMobs.SleepingVampire&&ch.isAlive())refresh(((AncientMobs.SleepingVampire)ch).phase());super.update();}
    }
}
