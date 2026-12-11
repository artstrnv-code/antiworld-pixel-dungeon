// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
public class Limerick extends Item {
    {image=ItemSpriteSheet.WORLD_LIMERICK;stackable=true;defaultAction="USE";}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return 40*quantity();}
    @Override public ArrayList<String> actions(Hero hero){ArrayList<String> a=super.actions(hero);a.add("USE");return a;}
    @Override public void execute(Hero hero,String action){
        super.execute(hero,action);
        if(!"USE".equals(action)||!hero.belongings.contains(this))return;
        if(!SummonAPI.adjacent(hero,new SummonedShadow().scale(hero.lvl))){GLog.w(Messages.get(this,"no_space"));return;}
        detach(hero.belongings.backpack);Catalog.countUse(getClass());hero.spendAndNext(1f);
    }
}
