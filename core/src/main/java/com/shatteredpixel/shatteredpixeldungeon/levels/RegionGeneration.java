// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.connection.ConnectionRoom;
import java.util.HashMap;
import java.util.function.Supplier;

/** Extension hook for builders that use the original ConnectionRoom factory. */
public final class RegionGeneration {
    private RegionGeneration(){}
    private static final HashMap<Integer,Supplier<? extends ConnectionRoom>> connections=new HashMap<>();
    public static void registerConnection(int branch,Supplier<? extends ConnectionRoom> factory){connections.put(branch,factory);}
    public static ConnectionRoom connection(int branch){
        Supplier<? extends ConnectionRoom> factory=connections.get(branch);
        return factory==null?null:factory.get();
    }
}
