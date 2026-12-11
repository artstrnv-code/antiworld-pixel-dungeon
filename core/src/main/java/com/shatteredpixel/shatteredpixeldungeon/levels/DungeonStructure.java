// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.RegionalBuilder;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.RegionalRooms;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.*;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Bridges reserved geometry and stock SpecialRoom painters. Each painter gets an
 * isolated prize queue, so it cannot consume a different room's required item. */
public final class DungeonStructure {
    private DungeonStructure(){}
    public static void populate(Level l,RegionalBuilder.Layout layout){
        if(layout.required.size()!=4)throw new IllegalStateException("missing required rooms");
        install(l,layout,layout.required.get(0),puzzle());
        install(l,layout,layout.required.get(1),new StructureVaultRoom(StructureVaultRoom.Kind.LOCKED));
        install(l,layout,layout.required.get(2),new StructureVaultRoom(StructureVaultRoom.Kind.SECRET));
        boolean alien=l instanceof AlienLevel||l instanceof SaucerLevel||l instanceof ReactorLevel;
        install(l,layout,layout.required.get(3),alien?RegionalRooms.pick(22,28):new StructureVaultRoom(StructureVaultRoom.Kind.THEMED));
        if(Random.Int(3)==0){RegionalBuilder.Annex a=layout.annex(9,Random::Int);if(a!=null)install(l,layout,a,puzzle());}
        if(alien&&Random.Int(4)==0){RegionalBuilder.Annex a=layout.annex(9,Random::Int);if(a!=null)install(l,layout,a,RegionalRooms.pick(22,28));}
        DungeonValidator.requireMainRoute(l,layout);
        l.regionalStructure=layout;
    }
    public static void finishGenerated(Level l){
        LootDistributor.packGenerated(l);
        if(l instanceof CityOfTearsLevel&&l.regionalStructure!=null)LootDistributor.cityLoot(l,l.regionalStructure);
        if(l.regionalStructure!=null){
            DungeonValidator.requireSupplies(l,l.regionalStructure);
            l.regionalStructure=null;
            l.regionalSupplyTypes.clear();
        }
    }
    private static SpecialRoom puzzle(){
        // Vial Master cannot use scrolls or potions; do not create puzzles that require them.
        if(com.shatteredpixel.shatteredpixeldungeon.actors.hero.MechanicalHunterAPI.master(Dungeon.hero))
            return Random.Int(2)==0?new MinedPassageRoom():new StoneBarrierRoom();
        // TrapsRoom's original trap table is only valid at depths 0..24.
        switch(Random.Int(Dungeon.depth>=0&&Dungeon.depth<25?7:6)){
            case 0:return new MinedPassageRoom();case 1:return new StoneBarrierRoom();
            case 2:return new AttractionPortalRoom();case 3:return new MagicalFireRoom();
            case 4:return new ToxicGasRoom();case 5:return new PoolRoom();default:return new TrapsRoom();
        }
    }
    private static void install(Level l,RegionalBuilder.Layout layout,RegionalBuilder.Annex a,SpecialRoom room){
        RegionalRooms.bounds(l,room,a);
        ArrayList<Item> pending=new ArrayList<>(l.itemsToSpawn);
        l.itemsToSpawn.clear();ArrayList<Item> supplies;
        try{RegionalRooms.paint(l,room);supplies=new ArrayList<>(l.itemsToSpawn);}
        finally{l.itemsToSpawn.clear();l.itemsToSpawn.addAll(pending);}
        // The return scroll in the portal vault must not be removed by a later Tarot penalty.
        LootDistributor.packRoom(l,room);
        for(Item item:supplies)LootDistributor.supply(l,layout,item);
    }
}
