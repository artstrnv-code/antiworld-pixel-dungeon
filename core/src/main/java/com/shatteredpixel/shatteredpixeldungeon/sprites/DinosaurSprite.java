package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.noosa.TextureFilm;
/** Native-size horizontal atlases, indices from the approved art manifest. */
public class DinosaurSprite extends MobSprite {
 protected DinosaurSprite(String name,int w,int h,int[] idleFrames,int[] moveFrames,int[] attackFrames,int[] deathFrames){texture("sprites/"+name+".png");TextureFilm film=new TextureFilm(texture,w,h);idle=animation(film,3,true,idleFrames);run=animation(film,10,true,moveFrames);attack=animation(film,10,false,attackFrames);die=animation(film,8,false,deathFrames);play(idle);}
 private Animation animation(TextureFilm film,int fps,boolean loop,int[] frames){Animation a=new Animation(fps,loop);Integer[] ids=new Integer[frames.length];for(int i=0;i<ids.length;i++)ids[i]=frames[i];a.frames(film,(Object[])ids);return a;}
 public static class Stegosaurus extends DinosaurSprite {public Stegosaurus(){super("stegosaurus",24,16,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class Tyrannosaurus extends DinosaurSprite {public Tyrannosaurus(){super("tyrannosaurus",24,20,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class FossilTyrannosaurus extends DinosaurSprite {public FossilTyrannosaurus(){super("fossil_tyrannosaurus",24,20,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class Triceratops extends DinosaurSprite {public Triceratops(){super("triceratops",24,20,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class Pterodactyl extends DinosaurSprite {public Pterodactyl(){super("pterodactyl",24,20,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class Hatchling extends DinosaurSprite {public Hatchling(){super("hatchling",16,16,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class Incubator extends DinosaurSprite {public Incubator(){super("incubator",24,20,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class DwarfScientist extends DinosaurSprite {public DwarfScientist(){super("dwarf_scientist",16,16,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class BreedingMachine extends DinosaurSprite {public BreedingMachine(){super("breeding_machine",32,28,new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}}
 public static class DinosaurEgg extends DinosaurSprite {public DinosaurEgg(){super("dinosaur_egg",16,16,new int[]{0},new int[]{0},new int[]{0},new int[]{2});}}
 public static class FreshEgg extends DinosaurSprite {public FreshEgg(){super("fresh_egg",16,16,new int[]{0},new int[]{0},new int[]{0},new int[]{2});}}
 public static class FossilEgg extends DinosaurSprite {public FossilEgg(){super("fossil_egg",16,16,new int[]{0},new int[]{0},new int[]{0},new int[]{2});}}
}
