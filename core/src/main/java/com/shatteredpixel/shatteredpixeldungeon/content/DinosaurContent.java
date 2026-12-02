package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.meta.*;
import com.shatteredpixel.shatteredpixeldungeon.routes.*;
import com.shatteredpixel.shatteredpixeldungeon.items.dinosaur.*;
import java.util.Map;
public final class DinosaurContent {
 public static final String ID="region.dinosaur_caves", EMBRYO="item.embryo";
 public static boolean selected(){return ContentGame.regionVariantSelected(ID);}
 public static void register(){ContentGame.registerRegionVariant(ID,"caves",Map.of("caves.11",DinosaurCavesLevel.First.class,"caves.12",DinosaurCavesLevel.Second.class,"caves.13",DinosaurCavesLevel.Third.class,"caves.14",DinosaurCavesLevel.Fourth.class,"caves.15",DinosaurBossLevel.class),null,100);ContentGame.registerBossForVariant("breeding_machine","caves.15",DinosaurBossLevel.class);MetaGame.registerUnlock(new MetaProgress.Unlock(EMBRYO,e->e.id.equals("boss.breeding_machine")));MetaGame.registerMark("breeding_machine","boss.breeding_machine");MetaGame.registerMarkUnlock(EMBRYO,"breeding_machine");Alpha71.ICONS.put(EMBRYO,com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.EMBRYO);
  ContentGame.registerCraftedItem("item.amber_mosquito",AmberMosquito.class);ContentGame.registerCraftedItem("item.focused_fire",FocusedFireWand.class);ContentGame.registerCraftedItem("item.red_bulb",RedLightBulb.class);ContentGame.registerCraftedItem("item.mutagen",Mutagen.class);ContentGame.registerCraftedItem("item.flashing_bomb",FlashingBomb.class);ContentGame.registerCraftedItem("item.cooker_fryer",CookerFryer.class);
  String[] region={"sewers","prison","caves","city","halls"};for(int d=1;d<=24;d++)if(d%5!=0){String id=region[(d-1)/5]+"."+d;ContentGame.registerFloorEvent("embryo."+d,id,EMBRYO,.045,RouteRegistry.always(),l->{int p=l.randomRespawnCell(null);if(p>=0)DinosaurMob.spawnNear(l,p,new DinosaurMob.FossilEgg(),false);});}}
}
