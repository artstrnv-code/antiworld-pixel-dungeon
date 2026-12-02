// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
/** Stationary slime patches, not spreading gas. */
public final class GardenSlimes {
    private GardenSlimes(){}
    public abstract static class Patch extends Blob {
        protected abstract void affect(Char c);
        @Override protected void evolve(){for(int p=0;p<cur.length;p++){off[p]=Math.max(0,cur[p]-1);volume+=off[p];if(cur[p]>0){Char c=Actor.findChar(p);if(c!=null&&c.isAlive()&&!c.flying)affect(c);}}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.TOXIC),.25f);}
        @Override public String tileDesc(){return Messages.get(this,"desc");}
    }
    public static class Ordinary extends Patch {@Override protected void affect(Char c){Buff.affect(c,Ooze.class).set(4f);}}
    public static class Poisonous extends Patch {@Override protected void affect(Char c){Buff.affect(c,Poison.class).set(4f);}}
}
