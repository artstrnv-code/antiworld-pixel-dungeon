// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiaryRules;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Independent per-cell lifetime; no diffusion or additive duration. */
public class SnailTrail extends Blob {
    @Override public void seed(Level l,int cell,int amount){if(cur!=null&&cur[cell]>0)clear(cell);super.seed(l,cell,amount);}
    @Override protected void evolve(){
        for(int p=0;p<cur.length;p++){
            off[p]=HardBestiaryRules.trailNext(cur[p]);volume+=off[p];
            if(cur[p]>0&&Dungeon.hero.isAlive()&&Dungeon.hero.pos==p){Dungeon.hero.damage(2,this);if(!Dungeon.hero.isAlive())Dungeon.fail(this);}
        }
    }
    @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.TOXIC),.25f);}
    @Override public String tileDesc(){return Messages.get(this,"desc");}
}
