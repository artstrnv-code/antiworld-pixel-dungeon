// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.tiles;

import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.levels.BonusLevel;
/** Persisted non-water decorative surface, with collision governed by the terrain map. */
public class SettlingSurface extends CustomTilemap {
    private boolean bridge;
    public SettlingSurface(){texture="environment/settling_sludge.png";}
    public SettlingSurface(boolean bridge){this();this.bridge=bridge;configure();}
    private void configure(){texture=bridge?"environment/settling_bridge.png":"environment/settling_sludge.png";}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{0},1);return t;}
    @Override public String name(int x,int y){return Messages.get(BonusLevel.class,bridge?"bridge":"sludge");}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("bridge",bridge);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);bridge=b.getBoolean("bridge");configure();}
}
