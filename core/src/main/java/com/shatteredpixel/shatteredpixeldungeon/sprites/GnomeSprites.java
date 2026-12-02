package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.GnomeMobs;
import com.watabou.noosa.TextureFilm;
/** Frame indices from the approved 16x16 atlases. */
public final class GnomeSprites {
 private GnomeSprites(){}
 public static class Scurrying extends DinosaurSprite {public Scurrying(){super("gnome_scurrying",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7,8},new int[]{9,10,11});}}
 public static class Fat extends DinosaurSprite {public Fat(){super("gnome_fat",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7,8},new int[]{9,10,11});}}
 public static class Tamer extends DinosaurSprite {public Tamer(){super("gnome_tamer",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7,8},new int[]{9,10,11});}}
 public static class Wizard extends DinosaurSprite {public Wizard(){super("gnome_wizard",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7,8},new int[]{9,10,11});}}
 // The approved quest artwork has one frame; do not index non-existent frames.
 public static class Rocker extends DinosaurSprite {public Rocker(){super("gnome_rocker",16,16,new int[]{0},new int[]{0},new int[]{0},new int[]{0});}}
 public static class Keykeeper extends DinosaurSprite {public Keykeeper(){super("gnome_keykeeper",16,16,new int[]{0},new int[]{0},new int[]{0},new int[]{0});}}
 public static class Optic extends MobSprite {
  public Optic(){texture("sprites/optical_prism.png");idle=new Animation(1,true);idle.frames(new TextureFilm(texture,16,16),0);run=attack=idle;die=new Animation(1,false);die.frames(new TextureFilm(texture,16,16),0);play(idle);}
  @Override public void link(Char c){super.link(c);GnomeMobs.Optic o=(GnomeMobs.Optic)c;if(!o.prism){texture(o.ghost?"sprites/ghost_mirror.png":"sprites/mirror_rock.png");idle=new Animation(1,true);idle.frames(new TextureFilm(texture,16,16),3);run=attack=idle;die=new Animation(1,false);die.frames(new TextureFilm(texture,16,16),0);play(idle);origin.set(8,8);angle=(float)o.normal;flipHorizontal=false;}renderShadow=false;}
 }
}
