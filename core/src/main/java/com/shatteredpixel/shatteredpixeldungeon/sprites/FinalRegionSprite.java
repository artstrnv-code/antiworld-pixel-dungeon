package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.PointF;
public abstract class FinalRegionSprite extends MobSprite {
 protected Animation cast,vanish,last,surrender,stone,laser,strike;
 protected TextureFilm sheet;
 protected void init(String name,int w,int h){texture("sprites/"+name+".png");sheet=new TextureFilm(texture,w,h);}
 protected Animation clip(int fps,boolean loop,int... frames){Animation a=new Animation(fps,loop);Object[] v=new Object[frames.length];for(int i=0;i<v.length;i++)v[i]=frames[i];a.frames(sheet,v);return a;}
 public void strike(){if(strike!=null)play(strike);}
 public void cast(){if(cast!=null)play(cast);}public void laser(){if(laser!=null)play(laser);else cast();}public void vanish(){if(vanish!=null)play(vanish);}public void last(){if(last!=null)play(last);}public void surrender(){if(surrender!=null)play(surrender);}
 @Override public void link(com.shatteredpixel.shatteredpixeldungeon.actors.Char c){super.link(c);idle();}
 @Override public synchronized void onComplete(Animation a){if(animCallback!=null||a==attack||a==operate||a==zap){super.onComplete(a);return;}if(a==cast||a==laser||a==vanish||a==last||a==strike){idle();return;}if(a==surrender)return;super.onComplete(a);}
 public static class Betrayer extends FinalRegionSprite {
  public Betrayer(){init("paradise_betrayer",16,24);stone=clip(3,true,0,1);idle=clip(5,true,2,3,4,5);run=clip(8,true,2,3,4,5);cast=clip(8,false,6,7,8,9);attack=clip(10,false,10,11,12,13);strike=clip(10,false,10,11,12,13);zap=clip(8,false,6,7,8,9);operate=clip(8,false,6,7,8,9);vanish=clip(9,false,14,15,16,17);last=clip(4,false,18,19,20,21);die=clip(5,false,22,23,24);play(stone);}
  @Override public void idle(){if(ch instanceof ParadiseBetrayer&&((ParadiseBetrayer)ch).frozen())play(stone);else super.idle();}
 }
 public static class Djinn extends FinalRegionSprite {
  private final Animation surrenderedPose;
  public Djinn(){init("ancient_djinn",80,96);idle=clip(5,true,0,1,2,3);run=clip(8,true,4,5,6,7);cast=clip(8,false,8,9,10,11);laser=clip(9,false,12,13,14,15);attack=clip(8,false,8,9,10,11);zap=clip(8,false,8,9,10,11);operate=clip(8,false,8,9,10,11);surrender=clip(4,false,18,19,20,21);surrenderedPose=clip(1,true,21);die=clip(4,false,21);play(idle);}
  @Override public PointF worldToCamera(int c){PointF p=super.worldToCamera(c);p.y+=32;return p;}
  @Override public void turnTo(int a,int b){}
  @Override public void idle(){if(ch instanceof AncientDjinn&&((AncientDjinn)ch).surrendered())play(surrenderedPose);else super.idle();}
 }
}
