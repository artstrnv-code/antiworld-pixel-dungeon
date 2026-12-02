// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.particles.Emitter;

/** Fixed 15-turn gas area. Ratmogrify handles HP, original mob, loot and reversion. */
public class RatGas extends Blob {
    @Override protected void evolve(){
        for(int p=0;p<cur.length;p++){
            off[p]=0;
            if(cur[p]<=0||Dungeon.level.solid[p])continue;
            Char ch=Actor.findChar(p);
            if(ch instanceof Mob && !ch.isImmune(RatGas.class))Ratmogrify.transformEnemy((Mob)ch);
            off[p]=cur[p]-1;volume+=off[p];
        }
    }
    @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(new Emitter.Factory(){
        @Override public void emit(Emitter e,int index,float x,float y){Speck s=(Speck)e.recycle(Speck.class);s.reset(index,x,y,Speck.TOXIC);s.hardlight(0x9a7441);}
    },0.4f);}
    @Override public String tileDesc(){return Messages.get(this,"desc");}
}
