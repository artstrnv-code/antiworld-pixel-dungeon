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

/** Persistent buffs use native bundle serialization. */
public final class WorldBlessings {
    private WorldBlessings(){}
    public static class Moon extends Buff {
        {type=buffType.POSITIVE;revivePersists=true;announced=true;}
        private int remainder;
        int bonus(int exp){int n=remainder+exp;remainder=n%5;return n/5;}
        @Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.BLESS;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("moon_xp_remainder",remainder);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);remainder=b.getInt("moon_xp_remainder");}
    }
    public static class Surf extends Buff {{type=buffType.POSITIVE;revivePersists=true;announced=true;}@Override public int icon(){return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.HASTE;}}
    public static float speed(Hero h){float m=h.buff(Moon.class)!=null?1.15f:1f;if(h.buff(Surf.class)!=null&&Dungeon.level!=null&&Dungeon.level.water!=null&&h.pos>=0&&h.pos<Dungeon.level.length()&&Dungeon.level.water[h.pos])m*=1.5f;return m;}
    public static float attack(Hero h){return h.buff(Moon.class)!=null?1.15f:1f;}
    public static int experience(Hero h,int exp){Moon moon=h.buff(Moon.class);return moon!=null&&exp>0?exp+moon.bonus(exp):exp;}
    public static void extraWater(Level l){
        if(water()==1f||l instanceof RegularLevel||Dungeon.bossLevel()||l instanceof MirrorLevel||l instanceof VoidLevel||l instanceof ParadiseLevel||l instanceof MiningLevel)return;
        int count=0;java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();for(int c=0;c<l.length();c++){
            if(l.water[c])count++;
            if(l.map[c]==Terrain.EMPTY&&l.insideMap(c)&&!l.isRegionalSpecial(c)&&l.getTransition(c)==null&&l.heaps.get(c)==null&&l.findMob(c)==null&&l.traps.get(c)==null&&l.plants.get(c)==null)cells.add(c);
        }
        java.util.Collections.shuffle(cells,new java.util.Random(Dungeon.seedCurDepth()^0x5a2fL));for(int i=0;i<Math.min(cells.size(),Math.round(count*.4f));i++)Level.set(cells.get(i),Terrain.WATER,l);
    }
    public static float water(){return Dungeon.hero!=null&&Dungeon.hero.buff(Surf.class)!=null?1.4f:1f;}
}
