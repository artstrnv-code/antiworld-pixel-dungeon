// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.HashSet;
public class HydrogenSulfide extends Blob {
    @Override protected void evolve(){super.evolve();HashSet<Char> touched=new HashSet<>();for(int y=area.top;y<area.bottom;y++)for(int x=area.left;x<area.right;x++){int p=x+y*Dungeon.level.width();if(cur[p]<=0)continue;Char ch=Actor.findChar(p);if(ch!=null&&touched.add(ch)&&!Char.hasProp(ch,Char.Property.INORGANIC)&&!ch.isImmune(Poison.class))Buff.affect(ch,Poison.class).set(4);}}
    @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(Speck.factory(Speck.TOXIC),.3f);}
    @Override public String tileDesc(){return Messages.get(this,"desc");}
}
