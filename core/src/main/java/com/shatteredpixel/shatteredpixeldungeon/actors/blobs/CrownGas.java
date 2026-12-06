package com.shatteredpixel.shatteredpixeldungeon.actors.blobs;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
/** Region dispatch. Existing gas implementations remain shared by all other content. */
public final class CrownGas {
    private CrownGas(){}
    public static void emit(Level l,int p){
        if(l instanceof GehennaLevel||l instanceof GehennaBossLevel){add(p,Inferno.class);}
        else if(l instanceof ShadowZoneLevel){add(p,ConfusionGas.class);add(p,ColdGas.class);}
        else if(l instanceof FrozenSewerLevel||l instanceof FrozenSewerBossLevel||l instanceof JasgLevel){add(p,Freezing.class);}
        else if(l instanceof CityLevel||l instanceof CityBossLevel||l instanceof CityOfTearsLevel){add(p,ParalyticGas.class);}
        else if(l instanceof CavesLevel||l instanceof CavesBossLevel||l instanceof GnomeMinesLevel){add(p,CorrosiveGas.class);}
        else if(l instanceof HallsLevel||l instanceof HallsBossLevel){add(p,Inferno.class);}
        else if(l instanceof GardenersTowerLevel){add(p,ToxicGas.class);}
        else {add(p,ToxicGas.class);}
    }
    private static void add(int p,Class<? extends Blob> type){if(Blob.volumeAt(p,type)<8)GameScene.add(Blob.seed(p,12,type));}
    public static class ColdGas extends Blob {
        @Override protected void evolve(){super.evolve();for(Char c:new java.util.ArrayList<>(Actor.chars()))if(c.pos>=0&&c.pos<off.length&&off[c.pos]>0&&c.isAlive()&&!c.isImmune(AlchemistEffects.BurningCold.class)){Buff.prolong(c,AlchemistEffects.BurningCold.class,3);Buff.affect(c,AlchemistEffects.ColdTicker.class);}}
        @Override public void use(BlobEmitter e){super.use(e);e.pour(Speck.factory(Speck.CONFUSION),.35f);}
        @Override public String tileDesc(){return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this,"desc");}
    }
}
