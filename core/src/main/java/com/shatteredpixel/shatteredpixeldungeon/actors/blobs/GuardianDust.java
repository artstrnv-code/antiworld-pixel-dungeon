// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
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
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
/** Each seeded cell counts down independently; dust settles without changing structural terrain. */
public class GuardianDust extends Blob {
    public static boolean convertible(Level level, int cell) {
        if (!level.insideMap(cell) || level.getTransition(cell) != null || Dungeon.bossLevel()) return false;
        switch (level.map[cell]) {
            case Terrain.EMPTY: case Terrain.EMPTY_DECO: case Terrain.GRASS:
            case Terrain.HIGH_GRASS: case Terrain.FURROWED_GRASS: case Terrain.EMBERS:
            case Terrain.WATER: case Terrain.CHASM: case Terrain.ICE:
            case Terrain.TRAP: case Terrain.SECRET_TRAP: case Terrain.INACTIVE_TRAP:
                return true;
            default: return false;
        }
    }
    @Override public void use(BlobEmitter emitter) {
        super.use(emitter); emitter.pour(Speck.factory(Speck.DUST), .3f);
    }
    @Override protected void evolve() {
        boolean changed = false;
        for (int cell=0; cell<cur.length; cell++) {
            int left=Math.max(0,cur[cell]-1); off[cell]=left; volume+=left;
            if (cur[cell]==1 && convertible(Dungeon.level,cell)) {
                if (Dungeon.level.plants.get(cell)!=null) Dungeon.level.plants.get(cell).wither();
                Level.set(cell,Terrain.DUSTY_FLOOR); GameScene.updateMap(cell); changed=true;
            }
        }
        if(changed) Dungeon.observe();
    }
}
