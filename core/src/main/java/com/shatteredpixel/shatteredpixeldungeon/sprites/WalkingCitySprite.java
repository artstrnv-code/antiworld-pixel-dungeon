package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Warlock;
/** Frame ordering matches the authored five-frame house matrix strips. */
public class WalkingCitySprite extends AncientSprite {
    protected WalkingCitySprite(String file){super(file,16,new int[]{0},new int[]{1,0,2,0},new int[]{3,0},new int[]{4});}
    @Override public void zap(int cell){
        if(ch instanceof Warlock)super.zap(cell,()->{idle();((Warlock)ch).onZapComplete();});
        else if(ch instanceof Elemental)super.zap(cell,()->{idle();((Elemental)ch).onZapComplete();});
        else super.zap(cell);
    }
    public static class Gnome extends WalkingCitySprite {public Gnome(){super("walking_house_gnome");}}
    public static class Mage extends WalkingCitySprite {public Mage(){super("walking_house_warlock");}}
    public static class Fire extends WalkingCitySprite {public Fire(){super("walking_house_fire_elemental");}}
    public static class Frost extends WalkingCitySprite {public Frost(){super("walking_house_frost_elemental");}}
    public static class Shock extends WalkingCitySprite {public Shock(){super("walking_house_storm_elemental");}}
    public static class Monk extends WalkingCitySprite {public Monk(){super("walking_house_monk");}}
}
