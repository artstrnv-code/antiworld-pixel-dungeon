// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cosmolite;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import java.util.HashSet;
public class CosmoliteGas extends Blob {
    @Override protected void evolve(){super.evolve();HashSet<Char> hits=new HashSet<>();for(int y=area.top;y<area.bottom;y++)for(int x=area.left;x<area.right;x++){int p=x+y*Dungeon.level.width();if(cur[p]>0){Char c=Actor.findChar(p);if(c!=null&&hits.add(c))Cosmolite.expose(c,5);}}}
    @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.CONFUSION,true),.4f);}
}
