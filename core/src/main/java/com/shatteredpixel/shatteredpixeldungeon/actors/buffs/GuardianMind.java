// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
/** Serializable mind effects; visual variation is deterministic and does not consume game RNG. */
public final class GuardianMind {
    private GuardianMind() {}
    public static class Twisted extends FlavourBuff {{type=buffType.NEGATIVE;}}
    public static class Mad extends FlavourBuff {{type=buffType.NEGATIVE;}}
    public static boolean twisted(Char c) { return c != null && c.buff(Twisted.class)!=null; }
    public static boolean mad(Char c) { return c != null && c.buff(Mad.class)!=null; }
    public static void expose(Class<? extends FlavourBuff> effect, float turns) {
        for (Char ch : Actor.chars()) if(ch==Dungeon.hero || Dungeon.level.heroFOV[ch.pos]) Buff.prolong(ch,effect,turns);
        Dungeon.hero.interrupt();
    }
    public static int reverseStep(int origin, int step) {
        int w=Dungeon.level.width(); int x=2*(origin%w)-step%w, y=2*(origin/w)-step/w;
        if(x<0||x>=w||y<0||y>=Dungeon.level.height())return -1;
        int dst=x+y*w;
        return Dungeon.level.insideMap(dst)&&Dungeon.level.passable[dst]&&!Dungeon.level.solid[dst]&&Actor.findChar(dst)==null?dst:-1;
    }
    public static int visualHash(int cell) { int n=cell*0x45d9f3b; n^=n>>>16; return n&0x7fffffff; }
    public static boolean fakeWall(int cell) {
        return mad(Dungeon.hero) && cell!=Dungeon.hero.pos && Dungeon.level.heroFOV[cell]
            && Dungeon.level.map[cell]==Terrain.EMPTY && visualHash(cell)%9==0;
    }
    public static boolean fakeLoot(int cell) {
        return mad(Dungeon.hero) && cell!=Dungeon.hero.pos && Dungeon.level.heroFOV[cell]
            && Dungeon.level.map[cell]==Terrain.EMPTY && Dungeon.level.heaps.get(cell)==null
            && Actor.findChar(cell)==null && visualHash(cell)%13==1;
    }
}
