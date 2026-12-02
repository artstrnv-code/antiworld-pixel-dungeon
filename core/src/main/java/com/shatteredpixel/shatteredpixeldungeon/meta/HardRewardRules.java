// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.meta;
import java.util.*;
/** The same rules are used for live wins and migration from ALPHA 8. */
public final class HardRewardRules {
    private HardRewardRules(){}
    public static MetaProgress.Unlock unlock(String id,String boss){return new MetaProgress.Unlock(id,e->e.difficulty==MetaProgress.Difficulty.HARD && e.id.equals("boss."+boss));}
    public static List<String> migrate(MetaProgress profile,Map<String,String> rules,Set<String> wins){
        List<String> newly=new ArrayList<>();
        for(Map.Entry<String,String> rule:rules.entrySet())if(wins.contains(rule.getValue())&&profile.grant(rule.getKey()))newly.add(rule.getKey());
        return newly;
    }
}
