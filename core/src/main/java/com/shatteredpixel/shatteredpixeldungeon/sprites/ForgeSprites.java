package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IndorBoss;
import com.watabou.noosa.TextureFilm;
public final class ForgeSprites {
 private ForgeSprites(){}
 private static class Two extends DinosaurSprite {Two(String n){super(n,16,16,new int[]{0,1},new int[]{0,1},new int[]{1},new int[]{0});}}
 public static class Smith extends Two {public Smith(){super("indor_smith");}}
 public static class Machine extends Two {public Machine(){super("indor_machine");}}
 public static class Elemental extends Two {public Elemental(){super("indor_elemental");zap=attack.clone();} @Override public void zap(int cell){super.zap(cell,()->{idle();((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental)ch).onZapComplete();});}}
 public static class Melting extends Two {public Melting(){super("melting_elemental");}}
 public static class Core extends Two {public Core(){super("indor_core");}}
 public static class Boss extends MobSprite {
  private int current=-1;public Boss(){form(0);}
  public void form(int stage){int f=stage<=1?0:stage<=3?1:stage==4?2:3;if(f==current)return;current=f;alpha(1);texture("sprites/"+new String[]{"indor_boss_statue","indor_boss_statue_molten","indor_boss_winged","indor_boss_final"}[f]+".png");TextureFilm film=new TextureFilm(texture,16,16);idle=new Animation(4,true);idle.frames(film,0,1);run=new Animation(8,true);run.frames(film,0,1,2,3);attack=new Animation(8,false);attack.frames(film,1,2,3);die=new Animation(6,false);die.frames(film,2,3);play(idle);}
  /** Cutscene-only presentation of the native animations, no target/callback. */
  public void cinematicFly(){play(run);}
  public void cinematicStrike(){play(attack,true);}
  @Override public void link(Char ch){super.link(ch);form(((IndorBoss)ch).stage);}
  @Override public void update(){super.update();if(ch instanceof IndorBoss){IndorBoss b=(IndorBoss)ch;form(b.stage);if(b.stage==3){alpha(Math.max(0.10f,1f-b.floodProgress()));y=worldToCamera(ch.pos).y+10*b.floodProgress();}else if(b.stage==6){alpha(0);visible=false;}}}
 }
}
