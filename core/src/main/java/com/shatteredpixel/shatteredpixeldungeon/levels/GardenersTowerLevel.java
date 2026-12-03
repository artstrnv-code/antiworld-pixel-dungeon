// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHuntressAPI;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Devilberry;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfRegrowth;
import com.shatteredpixel.shatteredpixeldungeon.plants.*;
import com.watabou.utils.Random;
public class GardenersTowerLevel extends TearsBranchLevel {
    @Override protected boolean garden(){return true;}
    public static boolean symbiosis(){return TaintedHuntressAPI.huntress(Dungeon.hero);}
    public static boolean plantMob(Mob m){return m instanceof RotHeart||m instanceof RotLasher||m instanceof Devilberry||m instanceof TearsMobs.GardenPlant;}
    public static void neutral(Mob m){if(symbiosis()&&plantMob(m)){m.alignment=Char.Alignment.NEUTRAL;m.state=m.PASSIVE;}}
    public static Plant.Seed dangerous(){return Random.oneOf(new Firebloom.Seed(),new Blindweed.Seed(),new Sorrowmoss.Seed(),new Stormvine.Seed(),new Icecap.Seed());}
    public static Plant.Seed useful(){return Random.oneOf(new Sungrass.Seed(),new Starflower.Seed(),new Earthroot.Seed(),new Swiftthistle.Seed(),new Mageroyal.Seed(),new WandOfRegrowth.Dewcatcher.Seed(),new WandOfRegrowth.Seedpod.Seed());}
    @Override public Mob createMob(){int r=Random.Int(30);return r==0?new RotHeart():r<3?new Devilberry():r<15?new RotLasher():r<23?new TearsMobs.Berry():new TearsMobs.Eye();}
    @Override protected void createMobs(){
        boolean[] available=new boolean[length()];
        for(int c=0;c<length();c++)available[c]=open(c)&&distance(c,entrance())>=5&&findMob(c)==null;
        // Place groups rather than independently sampling cells (which caused sparse and overlapping clusters).
        for(int[] group:GardenPacking.groups(width(),height(),available,100,Random::Int)){
            for(int c:group){Mob m=createMob();neutral(m);put(m,c);}
        }
    }
    @Override protected void createItems(){itemsToSpawn.clear();for(int i=0;i<75;i++){int c=free(1);if(c<0)break;Plant.Seed s=i<36?useful():dangerous();plants.put(c,s.couch(c,this));}for(int i=0;i<3;i++){int c=free(2);if(c>=0){WandOfRegrowth.Lotus l=new WandOfRegrowth.Lotus();l.setLevel(5);put(l,c);}}}
    public void sow(int c){if(open(c)&&plants.get(c)==null&&Actor.findChar(c)==null)plant(dangerous(),c);}
}
