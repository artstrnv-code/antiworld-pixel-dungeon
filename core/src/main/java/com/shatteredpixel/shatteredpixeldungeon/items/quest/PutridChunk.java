// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.quest;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import java.util.ArrayList;
public class PutridChunk extends Item {
 {image=ItemSpriteSheet.PUTRID_CHUNK;unique=true;setCursed(true);cursedKnown=true;}
 @Override public ArrayList<String> actions(Hero h){return new ArrayList<>();}
 @Override public boolean isIdentified(){return true;} @Override public boolean isUpgradable(){return false;}
 @Override public boolean doPickUp(Hero h,int pos){if(!super.doPickUp(h,pos))return false;Buff.affect(h,Stench.class);return true;}
 @Override protected void onDetach(){Buff.detach(Dungeon.hero,Stench.class);}
 public static class Stench extends Buff { {revivePersists=true;} @Override public boolean act(){if(Dungeon.hero.belongings.getItem(PutridChunk.class)==null){detach();return true;}GameScene.add(Blob.seed(target.pos,12,ToxicGas.class));spend(8*TICK);return true;}}
}
