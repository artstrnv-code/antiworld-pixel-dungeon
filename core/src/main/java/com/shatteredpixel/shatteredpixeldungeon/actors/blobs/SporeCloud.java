package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
public class SporeCloud extends Blob {
    @Override protected void evolve(){super.evolve();for(int y=area.top;y<area.bottom;y++)for(int x=area.left;x<area.right;x++){int p=x+y*Dungeon.level.width();if(cur[p]<=0)continue;Char c=Actor.findChar(p);if(c!=null&&c.alignment==Char.Alignment.ENEMY&&c.buff(Spores.class)==null)Buff.affect(c,Spores.class);}}
    @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(Speck.factory(Speck.BLUE_LIGHT),.2f);}
    @Override public String tileDesc(){return Messages.get(this,"desc");}
}
