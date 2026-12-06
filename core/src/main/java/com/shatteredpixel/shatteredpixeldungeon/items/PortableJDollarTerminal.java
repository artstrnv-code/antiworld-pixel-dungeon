// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.ProgrammingChallenge;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJDollar;
import java.util.ArrayList;

/** Challenge equipment, not a consumable or a source of cheat capabilities. */
public final class PortableJDollarTerminal extends Item {
    public static final String AC_OPEN="OPEN";
    {image=ItemSpriteSheet.BEACON;defaultAction=AC_OPEN;unique=true;bones=false;}
    @Override public ArrayList<String> actions(Hero hero){ArrayList<String> a=new ArrayList<>();a.add(AC_OPEN);return a;}
    @Override public void execute(Hero hero,String action){if(AC_OPEN.equals(action)&&ProgrammingChallenge.enabled()&&hero.isAlive())WndJDollar.openPortable();}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public boolean keptThroughLostInventory(){return true;}
    @Override public int value(){return 0;}
    @Override public int energyVal(){return 0;}
}
