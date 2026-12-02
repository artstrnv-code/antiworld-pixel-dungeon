package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.IndorBoss;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/** Short weak clouds, with no standard burning/poison damage-over-time amplification. */
public class IndorGas extends Blob {
    @Override protected void evolve(){super.evolve();for(int p=0;p<cur.length;p++)if(cur[p]>0){Char c=Actor.findChar(p);if(c!=null&&!(c instanceof IndorBoss)&&c.isAlive()&&!c.isImmune(getClass()))c.damage(1,this);}}
    @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(Speck.factory(Speck.TOXIC),0.4f);}
    @Override public String tileDesc(){return Messages.get(this,"desc");}
    public static class Hot extends IndorGas {
        @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY,0.4f);}
    }
}
