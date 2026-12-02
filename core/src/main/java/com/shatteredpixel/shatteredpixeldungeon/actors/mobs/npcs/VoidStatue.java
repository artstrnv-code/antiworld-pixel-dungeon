package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.VoidSprite;
/** A permanent replacement, never a container or a sleeping mob. */
public class VoidStatue extends NPC {
    {spriteClass=VoidSprite.Statue.class;properties.add(Property.IMMOVABLE);properties.add(Property.OBJECT);}
    @Override public boolean isInvulnerable(Class effect){return true;}
    @Override public void damage(int dmg,Object src){}
    @Override public void die(Object cause){}
    @Override public boolean interact(Char c){return true;}
    @Override protected boolean act(){spend(TICK);return true;}
    public static class Item extends VoidStatue {{spriteClass=VoidSprite.ItemStatue.class;}}
}
