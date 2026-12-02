package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.DwarvenHardReset;
import java.util.Map;
/** One coherent branch. Deliberately retains native dwarf_king route ID. */
public final class ServerContent {
    public static final String ID="region.dwarf_server";
    private ServerContent(){}
    public static void register(){
        ContentGame.registerRegionVariant(ID,"city",Map.of("city.16",ServerRoomLevel.First.class,"city.17",ServerRoomLevel.Second.class,"city.18",ServerRoomLevel.Third.class,"city.19",ServerRoomLevel.Fourth.class,"city.20",ServerBossLevel.class),null,100);
        ContentGame.registerCraftedItem("item.dwarven_hard_reset",DwarvenHardReset.class);
    }
}
