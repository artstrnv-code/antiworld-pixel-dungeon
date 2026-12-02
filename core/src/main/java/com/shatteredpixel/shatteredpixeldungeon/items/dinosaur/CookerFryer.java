package com.shatteredpixel.shatteredpixeldungeon.items.dinosaur;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Passive inventory effect; uses the same vulnerable item types as Burning. */
public class CookerFryer extends Item {{image=ItemSpriteSheet.COOKER_FRYER;}private float clock;
 @Override public boolean isIdentified(){return true;}@Override public boolean isUpgradable(){return false;}
 public static void tick(Hero h,float time){CookerFryer f=h.belongings.getItem(CookerFryer.class);if(f==null||!h.isAlive())return;f.clock+=time;while(f.clock>=8){f.clock-=8;ArrayList<Item> a=new ArrayList<>();for(Item i:h.belongings.backpack.items)if(!i.unique&&(i instanceof Scroll||i instanceof MysteryMeat||i instanceof FrozenCarpaccio))a.add(i);if(a.isEmpty())continue;Item i=Random.element(a);if(i instanceof Scroll&&Random.Int(3)!=0)continue;i.detach(h.belongings.backpack);if(i instanceof MysteryMeat||i instanceof FrozenCarpaccio){Item cooked=new ChargrilledMeat();if(!cooked.collect())Dungeon.level.drop(cooked,h.pos).sprite.drop();}GameScene.updateItemDisplays=true;}}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("cook_clock",clock);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);clock=b.getFloat("cook_clock");}
}
