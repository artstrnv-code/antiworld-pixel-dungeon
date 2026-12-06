package com.shatteredpixel.shatteredpixeldungeon.content;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
/** Dynamic recipe notes for both journal and alchemy panel. */
public final class AlchemyGuideAPI {
    private AlchemyGuideAPI(){}
    public static String notes(){
        Hero h=Dungeon.hero;if(h==null)return "";StringBuilder b=new StringBuilder();
        if(TaintedMageAPI.isMage(h))for(Talent t:new Talent[]{Talent.MAGIC_BLOOD,Talent.MAGIC_LUNCH,Talent.LIQUID_CHARGES})if(h.hasTalent(t))b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"apd_recipe_"+t.name().toLowerCase(java.util.Locale.ROOT)));
        if(TaintedMageAPI.isJeweler(h))b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"apd_recipe_jeweler"));
        if(MetaGame.isUnlocked(TaintedHuntressAPI.MOONSHINE))b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"apd_recipe_moonshine"));
        if(CommanderRewards.opened(CommanderRewards.BLOOD)&&!h.hasTalent(Talent.MAGIC_BLOOD))b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"apd_recipe_magic_blood"));
        b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"commander_recipes"));
        if(MetaGame.isUnlocked(TaintedMageAPI.ATOMIC))b.append("\n\n").append(Messages.get(com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal.class,"apd_recipe_atomic"));return b.toString();
    }
}
