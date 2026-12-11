// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.world;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.Game;
import java.io.IOException;
import java.util.ArrayList;
/** Deliberate easter-egg exception, after a successful save of the still-active run. */
public class PlasticMagnet extends Item {
    {image=ItemSpriteSheet.WORLD_PLASTIC_MAGNET;stackable=true;defaultAction="USE";}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return 1;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add("USE");return a;}
    @Override public void execute(Hero h,String action){
        super.execute(h,action);if(!"USE".equals(action)||!h.belongings.contains(this))return;
        Game.runOnRenderThread(()->{
            if(h!=Dungeon.hero||!h.isAlive()||!h.belongings.backpack.contains(this))return;
            Item spent=detach(h.belongings.backpack);if(spent==null)return;
            try{Dungeon.saveAllChecked();}catch(IOException e){if(spent!=null&&!spent.collect())Dungeon.level.drop(spent,h.pos);ShatteredPixelDungeon.reportException(e);return;}
            Catalog.countUse(getClass());com.shatteredpixel.shatteredpixeldungeon.journal.Journal.saveGlobal();
            throw new RuntimeException("bob incoming");
        });
    }
}
