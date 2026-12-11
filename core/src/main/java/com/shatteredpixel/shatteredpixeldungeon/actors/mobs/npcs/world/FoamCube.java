// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfMetamorphosis;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
public class FoamCube extends WorldNPC implements RoomItemEvents.Listener {
    {spriteClass=WorldNPCSprites.FoamCubeArt.class;properties.add(Property.IMMOVABLE);}
    @Override public boolean heroShouldInteract(){return true;}
    @Override public boolean isImmune(Class effect){return true;}
    @Override protected void talk(Hero hero){say("face");}
    @Override public void itemUsed(Hero hero,Item item){
        if(!(item instanceof ScrollOfMetamorphosis))return;
        FreedCubeMan man=new FreedCubeMan();man.pos=pos;leave(true);GameScene.add(man);
    }
}
