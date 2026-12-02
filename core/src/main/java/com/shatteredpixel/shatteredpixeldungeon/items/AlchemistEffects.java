package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.ChaoticCenser;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Effects are centered on the selected tile and its eight neighbors, not on the hero. */
public final class AlchemistEffects {
    private AlchemistEffects() {}
    private static final int DURATION=AlchemistGunRules.EFFECT_TURNS, GAS=AlchemistGunRules.GAS_AMOUNT;
    public static ArrayList<Integer> area(int cell){
        ArrayList<Integer> result=new ArrayList<>();int w=Dungeon.level.width(),x=cell%w,y=cell/w;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){int xx=x+dx,yy=y+dy,p=xx+yy*w;if(xx>=0&&xx<w&&Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p])result.add(p);}return result;
    }
    private static void cloud(int cell,Class<? extends Blob> type){GameScene.add(Blob.seed(cell,GAS,type));}
    private static void corrosionCloud(int cell){GameScene.add(Blob.seed(cell,GAS,CorrosiveGas.class).setStrength(2+Dungeon.scalingDepth()/5));}
    private static void burn(Char c){Buff.affect(c,Burning.class).reignite(c);}
    private static void cold(Char c){Buff.prolong(c,BurningCold.class,DURATION);Buff.affect(c,ColdTicker.class);}
    private static void poison(Char c){Buff.affect(c,Poison.class).set(DURATION);}
    private static void corrosion(Char c){Buff.affect(c,Corrosion.class).set(DURATION,2+Dungeon.scalingDepth()/5);}
    private static void paralysis(Char c){Buff.prolong(c,Paralysis.class,3f);}
    private static boolean enemy(Char c){return c!=null&&c.alignment==Char.Alignment.ENEMY;}
    public static void fire(Hero h,int center,AlchemistGunRules.Mix mix){
        ArrayList<Integer> cells=area(center);Char censerTarget=null;
        for(int p:cells){Char c=Actor.findChar(p);if(enemy(c)&&censerTarget==null)censerTarget=c;
            // Native damage first: otherwise it would immediately cancel sleep or freezing.
            if(enemy(c)){switch(mix){case FIRE:case ICE:case PARALYSIS:case CORROSION:case GAS:case MELTING:c.damage(2+ h.lvl/6,new AlchemistGun());break;case EXPLOSION:c.damage(12+h.lvl,new AlchemistGun());break;default:break;}if(!c.isAlive())c=null;}
            switch(mix){
                case FIRE:cloud(p,Fire.class);if(enemy(c))burn(c);break;
                case ICE:if(enemy(c))Buff.prolong(c,Chill.class,DURATION);break;
                case PARALYSIS:cloud(p,ParalyticGas.class);if(enemy(c))paralysis(c);break;
                case CORROSION:corrosionCloud(p);if(enemy(c))corrosion(c);break;
                case GAS:cloud(p,ToxicGas.class);if(enemy(c))poison(c);break;
                case BURNING_COLD:if(enemy(c))cold(c);break;
                case BURNING_GAS:cloud(p,BurningGas.class);break;
                case VANISHING:cloud(p,Fire.class);corrosionCloud(p);if(enemy(c)){burn(c);corrosion(c);}break;
                case MELTING:if(enemy(c))Buff.affect(c,Doom.class);break;
                case SLEEP:if(enemy(c))Buff.affect(c,MagicalSleep.class);cloud(p,HeroPoisonGas.class);break;
                case DEATH:if(enemy(c)){paralysis(c);corrosion(c);poison(c);}break;
                case GAS_TRAP:GameScene.add(Blob.seed(p,DURATION+5,TrapGas.class));break;
                case BLACK_DEATH:cloud(p,BlackDeathGas.class);break;
                case BLACK_CLOUDS:cloud(p,ToxicGas.class);cloud(p,ParalyticGas.class);corrosionCloud(p);cloud(p,SmokeScreen.class);break;
                case SUPERBOMB:if(wallCell(h,center,p))GameScene.add(Blob.seed(p,1,MagicalFireRoom.EternalFire.class));break;
                case ALL_ELEMENTS:if(enemy(c)){cold(c);poison(c);Buff.prolong(c,Dying.class,DURATION);}break;
                default:break;
            }
        }
        if(mix==AlchemistGunRules.Mix.REMAINDER)spawn(center,cells);
        if(mix==AlchemistGunRules.Mix.EXPLOSION)recoil(h,center);
        if(censerTarget!=null&&censerTarget.isAlive())ChaoticCenser.gunProc(h,censerTarget);
    }
    private static boolean wallCell(Hero h,int center,int p){
        int dx=Math.abs(h.pos%w()-center%w()),dy=Math.abs(h.pos/w()-center/w());
        return dx>=dy?p%w()==center%w():p/w()==center/w();
    }
    private static int w(){return Dungeon.level.width();}
    private static void spawn(int center,ArrayList<Integer> cells){
        cells.removeIf(p->Actor.findChar(p)!=null||!Dungeon.level.passable[p]);if(cells.isEmpty())return;
        Mob mob=Dungeon.level.createMob();if(mob==null)return;mob.pos=cells.contains(center)?center:Random.element(cells);mob.alignment=Random.Int(2)==0?Char.Alignment.ALLY:Char.Alignment.ENEMY;mob.state=mob.WANDERING;GameScene.add(mob);Buff.prolong(mob,Frost.class,DURATION);
    }
    private static void recoil(Hero h,int center){int dx=Integer.signum(h.pos%w()-center%w()),dy=Integer.signum(h.pos/w()-center/w());if(dx==0&&dy==0)return;int x=h.pos%w()+dx,y=h.pos/w()+dy,p=x+y*w();if(x>=0&&x<w()&&Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p])WandOfBlastWave.throwChar(h,new Ballistica(h.pos,p,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID),1,false,false,new AlchemistGun());}
    public static boolean canMove(Char c,int dst){return Dungeon.level==null||!Dungeon.level.insideMap(c.pos)||Blob.volumeAt(c.pos,TrapGas.class)==0||(Dungeon.level.insideMap(dst)&&Blob.volumeAt(dst,TrapGas.class)>0);}
    public static void moved(Char c){if(c.buff(Dying.class)!=null)c.damage(3+Dungeon.scalingDepth()/5,c.buff(Dying.class));}
    public static class BurningCold extends FlavourBuff {
        {type=buffType.NEGATIVE;announced=true;}
        @Override public int icon(){return BuffIndicator.FROST;}
        // A separate ticker makes this independent of standard Burning/Chill cures.
    }
    public static class ColdTicker extends Buff {
        {type=buffType.NEGATIVE;}
        @Override public boolean act(){if(target.buff(BurningCold.class)==null){detach();return true;}target.damage(3+Dungeon.scalingDepth()/5,this);spend(TICK);return true;}
    }
    public static class Dying extends FlavourBuff {{type=buffType.NEGATIVE;announced=true;}@Override public int icon(){return BuffIndicator.CORRUPT;}}
    public static class BurningGas extends Blob {
        @Override protected void evolve(){super.evolve();for(Char c:new ArrayList<>(Actor.chars()))if(off[c.pos]>0){if(!c.isImmune(Burning.class))c.damage(2,this);if(c.isAlive())Buff.prolong(c,Slow.class,2f);}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.INFERNO),.4f);}
    }
    public static class HeroPoisonGas extends Blob {
        @Override protected void evolve(){super.evolve();Hero h=Dungeon.hero;if(h!=null&&off[h.pos]>0)h.damage(2+Dungeon.scalingDepth()/5,this);}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.TOXIC),.4f);}
    }
    public static class BlackDeathGas extends Blob {
        @Override protected void evolve(){super.evolve();for(Char c:new ArrayList<>(Actor.chars()))if(off[c.pos]>0)Buff.prolong(c,Dying.class,DURATION);}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.CORROSION),.4f);}
    }
    /** Fixed-volume trap: no diffusion beyond the 3x3 boundary. Both gas effects are applied each tick. */
    public static class TrapGas extends Blob {
        @Override protected void evolve(){for(int p=0;p<cur.length;p++){off[p]=Math.max(0,cur[p]-1);volume+=off[p];if(cur[p]>0){Char c=Actor.findChar(p);if(c!=null){if(!c.isImmune(ToxicGas.class))c.damage(1+Dungeon.scalingDepth()/5,this);if(c.isAlive()&&!c.isImmune(ParalyticGas.class))Buff.prolong(c,Paralysis.class,2f);}}}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.TOXIC),.3f);e.pour(Speck.factory(Speck.PARALYSIS),.4f);}
    }
}
