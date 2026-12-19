// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import java.util.Locale;
/** Deliberately empty reward for surviving the Djinn encounter. */
public final class DjinnRewards {
    private DjinnRewards() {}
    public static final String PREFIX="nothing.djinn.", EVENT="encounter.ancient_djinn";
    public static void register(){
        MetaGame.registerMark("ancient_djinn",EVENT);
        for(HeroClass hero:HeroClass.publicHeroes()){
            String id=PREFIX+hero.name().toLowerCase(Locale.ROOT);
            MetaGame.registerUnlock(MetaProgress.Unlock.forHeroEvent(id,EVENT,hero.name()));
            MetaGame.registerHeroMarkUnlock(id,"ancient_djinn",hero);
        }
    }
    public static boolean isNothing(String id){return id.startsWith(PREFIX);}
    public static HeroClass hero(String id){return HeroClass.valueOf(id.substring(PREFIX.length()).toUpperCase(Locale.ROOT));}
}
