package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.ServerMobs;
import com.watabou.noosa.TextureFilm;
/** Atlas frame bindings; inherited sprites preserve native animation callbacks. */
public final class ServerSprites {
    private ServerSprites(){}
    public static class Junior extends GhoulSprite { public Junior(){super(true);} }
    public static class Sysadmin extends WarlockSprite { public Sysadmin(){super(true);} }
    public static class Monk extends MonkSprite { public Monk(){super(true);} }
    public static class Senior extends SeniorSprite { public Senior(){super(true);} }
    public static class Marvel extends GolemSprite {
        private final Animation off;
        public Marvel(){super(true);off=new Animation(1,true);off.frames(new TextureFilm(texture,24,24),9);}
        @Override public void idle(){if(off!=null && ch instanceof ServerMobs.Marvel && !((ServerMobs.Marvel)ch).powered())play(off);else super.idle();}
    }
    public static class Robot extends DinosaurSprite { public Robot(){super("junior_robot",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7},new int[]{10,11,12,13});} }
    public static class Server extends DinosaurSprite { public Server(){super("dwarf_server",32,32,new int[]{0,1},new int[]{0,1},new int[]{2,3},new int[]{6,7,8,9});} }
    public static class TeamLead extends DinosaurSprite { public TeamLead(){super("dwarf_teamlead",16,16,new int[]{0,1},new int[]{2,3,4,5},new int[]{6,7},new int[]{8,9,10,11});} }
}
