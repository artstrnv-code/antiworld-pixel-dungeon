package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Single-frame artwork; vanilla sprite movement still animates guide translation. */
public class ParadiseSprite extends MobSprite {
 public ParadiseSprite(){this("creator_green");}
 protected ParadiseSprite(String name){texture("sprites/"+name+".png");TextureFilm f=new TextureFilm(texture,16,16);idle=new Animation(1,true);idle.frames(f,0);run=idle.clone();attack=idle.clone();die=idle.clone();play(idle);}
 public static class Blue extends ParadiseSprite{public Blue(){super("creator_blue");}}
 public static class Red extends ParadiseSprite{public Red(){super("creator_red");}}
 public static class Yellow extends ParadiseSprite{public Yellow(){super("creator_yellow");}}
 public static class Worker extends ParadiseSprite{public Worker(){super("worker_statue");}
 @Override public void link(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch){if(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ParadiseNPC.Worker){String hero=((com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ParadiseNPC.Worker)ch).hero;if(!hero.isEmpty()){texture("sprites/paradise_statue_"+hero.toLowerCase(java.util.Locale.ROOT)+".png");TextureFilm f=new TextureFilm(texture,16,16);idle=new Animation(1,true);idle.frames(f,0);run=idle.clone();attack=idle.clone();die=idle.clone();play(idle);}}super.link(ch);}}
 public static class Desk extends ParadiseSprite{public Desk(){super("paradise_desk");}}
 public static class Column extends ParadiseSprite{public Column(){super("paradise_column");}}
 public static class Throne extends ParadiseSprite{public Throne(){super("paradise_throne");}}
}
