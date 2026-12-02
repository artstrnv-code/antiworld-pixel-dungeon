package com.shatteredpixel.shatteredpixeldungeon.content;

import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;
import java.io.IOException;

/** Global encounter count. Run-local encounter number lives in the actor bundle. */
public final class BarberMemory {
    private static final String FILE="fork-barber-memory.dat";
    private BarberMemory(){}
    private static void rememberGroup(int n){com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.recordEvent("barber.memory.group."+BarberRules.group(n));}
    public static synchronized int encounter(){
        // An in-run regeneration must not count as a new encounter.
        for(int g=1;g<=3;g++)if(com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.context().event("barber.memory.group."+g))return g==1?1:g==2?2:6;
        int count=0;
        try{if(FileUtils.fileExists(FILE))count=FileUtils.bundleFromFile(FILE).getInt("encounters");
            count=Math.max(0,count);int next=count==Integer.MAX_VALUE?count:count+1;Bundle b=new Bundle();b.put("encounters",next);FileUtils.bundleToFile(FILE,b);rememberGroup(next);return next;
        }catch(IOException|RuntimeException e){Game.reportException(e);int next=count==Integer.MAX_VALUE?count:Math.max(1,count+1);rememberGroup(next);return next;}
    }
}
