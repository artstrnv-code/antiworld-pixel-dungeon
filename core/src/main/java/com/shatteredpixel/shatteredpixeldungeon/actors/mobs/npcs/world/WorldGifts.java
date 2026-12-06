// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.Thorns;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import java.util.ArrayList;

public final class WorldGifts {
    private WorldGifts(){}
    public static abstract class Gift extends Item {
        {unique=true;}
        @Override public boolean isIdentified(){return true;}
        @Override public boolean isUpgradable(){return false;}
    }
    public static abstract class Usable extends Gift {
        {defaultAction="USE";}
        @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add("USE");return a;}
        @Override public void execute(Hero h,String action){super.execute(h,action);if("USE".equals(action)&&h.belongings.backpack.contains(this)&&apply(h)){detach(h.belongings.backpack);com.shatteredpixel.shatteredpixeldungeon.journal.Catalog.countUse(getClass());h.spendAndNext(1f);}}
        protected abstract boolean apply(Hero h);
    }
    public static class DemonicSurfboard extends Usable {
        {image=ItemSpriteSheet.WORLD_SURFBOARD;}
        @Override protected boolean apply(Hero h){Buff.affect(h,WorldBlessings.Surf.class);return true;}
    }
    public static class JoeCap extends Gift {{image=ItemSpriteSheet.WORLD_JOE_CAP;}}
    public static class SpecialThorn extends Usable {
        {image=ItemSpriteSheet.WORLD_THORN;}
        @Override protected boolean apply(Hero h){Armor a=h.belongings.armor();if(a==null||!(a.glyph instanceof Thorns)||a.worldThorns){GLog.w(Messages.get(this,"needs_armor"));return false;}a.worldThorns=true;return true;}
    }
    public static class GoldenThorn extends Gift {{image=ItemSpriteSheet.WORLD_GOLD_THORN;}}
    public static class RandomTeleportWand extends Wand {
        {image=ItemSpriteSheet.WORLD_TELEPORT_WAND;unique=true;}
        @Override public void onZap(Ballistica attack){ScrollOfTeleportation.teleportChar(curUser);}
        @Override public void onHit(MagesStaff staff,Char attacker,Char defender,int damage){}
        @Override public int initialCharges(){return 2;}
    }
}
