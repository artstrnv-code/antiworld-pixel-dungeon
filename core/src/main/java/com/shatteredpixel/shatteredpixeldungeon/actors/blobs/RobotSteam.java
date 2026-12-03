package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
/** Hot steam damages enemies while the robot consumes food as fuel. */
public class RobotSteam extends Blob {
    @Override protected void evolve(){super.evolve();int damage=com.shatteredpixel.shatteredpixeldungeon.actors.hero.Alpha30Rules.steamDamage(Dungeon.hero.pointsInTalent(Talent.BURN));for(int y=area.top;y<area.bottom;y++)for(int x=area.left;x<area.right;x++){int p=x+y*Dungeon.level.width();if(cur[p]>0){Char c=Actor.findChar(p);if(c!=null&&c.isAlive()&&c.alignment==Char.Alignment.ENEMY)c.damage(damage,this);}}}
    @Override public String tileDesc(){return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this,"desc");}
    @Override public void use(BlobEmitter emitter){super.use(emitter);emitter.pour(Speck.factory(Speck.STEAM),.2f);}
}
