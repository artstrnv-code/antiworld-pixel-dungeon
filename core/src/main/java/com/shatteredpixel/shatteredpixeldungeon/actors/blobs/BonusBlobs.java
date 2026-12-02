// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;

import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionRules;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.*;
import java.util.Arrays;

/** Persisted clouds, slime and organ contractions. */
public final class BonusBlobs {
    private BonusBlobs(){}
    public static class Slime extends Blob {
        @Override public void seed(Level l,int cell,int amount){if(cur!=null&&cur[cell]>0)clear(cell);super.seed(l,cell,amount);}
        @Override protected void evolve(){for(int p=0;p<cur.length;p++){off[p]=Math.max(0,cur[p]-1);volume+=off[p];if(cur[p]>0&&Dungeon.hero.isAlive()&&Dungeon.hero.pos==p)Buff.affect(Dungeon.hero,BonusBuffs.CausticSlime.class).refresh();}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.TOXIC),.25f);}
        @Override public String tileDesc(){return Messages.get(this,"desc");}
    }
    public static class WhiteCloud extends Blob implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {
        @Override public void onDeath(){Dungeon.fail(this);com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(Messages.get(this,"ondeath"));}
        @Override protected void evolve(){super.evolve();for(Char ch:Actor.chars())if(ch.isAlive()&&ch.pos>=0&&ch.pos<cur.length&&cur[ch.pos]>0&&!ch.isImmune(getClass())){ch.damage(3,this);if(ch.isAlive())Buff.affect(ch,BonusBuffs.Marked.class,8f);}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.STEAM),.2f);}
        @Override public String tileDesc(){return Messages.get(this,"desc");}
    }
    public static class SludgeClock extends Blob {
        @Override protected void evolve(){System.arraycopy(cur,0,off,0,cur.length);for(int n:off)volume+=n;
            Char h=Dungeon.hero;if(h.isAlive()&&!h.flying&&Dungeon.level.map[h.pos]==com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.CUSTOM_DECO_EMPTY)Buff.affect(h,BonusBuffs.CausticSlime.class).refresh();}
    }
    public static class Pulse extends Blob implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {
        @Override public void onDeath(){Dungeon.fail(this);com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(Messages.get(this,"ondeath"));}
        private int turn,center=-1,warningLeft;
        @Override protected void evolve(){
            // Keep one invisible clock cell alive; the warning itself is a separate effect.
            System.arraycopy(cur,0,off,0,cur.length);for(int n:off)volume+=n;
            Level l=Dungeon.level;
            if(center>=0&&--warningLeft<=0){for(Char ch:Actor.chars())if(ch.isAlive()&&l.distance(center,ch.pos)<=BonusRegionRules.LOCAL_RADIUS)ch.damage(BonusRegionRules.LOCAL_DAMAGE,this);center=-1;}
            if(Dungeon.hero.isAlive()&&++turn%BonusRegionRules.PULSE_INTERVAL==0){if(Random.Int(2)==0){GLog.w(Messages.get(this,"global"));com.watabou.noosa.Game.runOnRenderThread(()->{if(com.watabou.noosa.Camera.main!=null)com.watabou.noosa.Camera.main.shake(2f,.3f);});for(Char ch:Actor.chars())if(ch.isAlive())ch.damage(BonusRegionRules.GLOBAL_DAMAGE,this);}
                else if(center<0){center=Dungeon.hero.pos;warningLeft=BonusRegionRules.LOCAL_RADIUS+2+(int)Math.ceil(Math.max(0,Dungeon.hero.cooldown()));Dungeon.hero.interrupt();GLog.w(Messages.get(this,"warning"));for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&l.distance(center,p)<=BonusRegionRules.LOCAL_RADIUS)com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.targetedCell(p,warningLeft);}}
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("turn",turn);b.put("center",center);b.put("warning_left",warningLeft);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turn=b.getInt("turn");center=b.contains("center")?b.getInt("center"):-1;warningLeft=b.contains("warning_left")?b.getInt("warning_left"):4;}
    }
    private static class GameSceneWarning {static void show(int cell){if(Dungeon.level.heroFOV[cell])CellEmitter.get(cell).burst(Speck.factory(Speck.RED_LIGHT),5);}}
}
