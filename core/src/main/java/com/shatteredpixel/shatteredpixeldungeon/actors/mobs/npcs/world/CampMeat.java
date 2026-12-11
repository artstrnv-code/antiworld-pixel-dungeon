// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** An individual ration; ordinary meat cannot accidentally satisfy a hospitality contract. */
public class CampMeat extends Food {
    public String camp="";public boolean gift,roasted;
    {stackable=false;energy=Hunger.HUNGRY/2f;image=ItemSpriteSheet.STEAK;}
    public CampMeat(){}
    public CampMeat(String camp,boolean gift,boolean roasted){this.camp=camp;this.gift=gift;this.roasted=roasted;updateArt();}
    private void updateArt(){image=roasted?ItemSpriteSheet.STEAK:ItemSpriteSheet.STEWED;}
    @Override public String name(){return Messages.get(this,roasted?"roasted":"stewed");}
    @Override public int value(){return 8*quantity();}
    @Override public boolean isSimilar(Item other){return this==other;}
    @Override public boolean doPickUp(Hero h,int p){if(!gift&&!CommunityAPI.allowMeat(this,p))return false;return super.doPickUp(h,p);}
    @Override protected void satisfy(Hero h){super.satisfy(h);if(gift)CommunityAPI.ate(this);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("camp",camp);b.put("gift",gift);b.put("roasted",roasted);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);camp=b.getString("camp");gift=b.getBoolean("gift");roasted=b.getBoolean("roasted");updateArt();}
}
