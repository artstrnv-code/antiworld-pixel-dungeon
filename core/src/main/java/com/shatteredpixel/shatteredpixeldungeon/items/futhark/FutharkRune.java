// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.futhark;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;

/** Each rune has a stable class identity for saves, journal, DEV and JPM2. */
public abstract class FutharkRune extends Item {
    public enum Sign { FEHU, URUZ, THURISAZ, ANSUZ, RAIDHO, KENAZ, GEBO, WUNJO, HAGALAZ, NAUTHIZ, ISA, JERA, EIWAZ, PERTHRO, ALGIZ, SOWILO, TIWAZ, BERKANA, EHWAZ, MANNAZ, LAGUZ, INGWAZ, DAGAZ, OTHALA }
    public static final String AC_INVOKE="INVOKE";
    protected final Sign sign;
    protected FutharkRune(Sign sign){this.sign=sign;image=ItemSpriteSheet.FUTHARK_BASE+sign.ordinal();stackable=true;defaultAction=AC_INVOKE;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return 60*quantity();}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(AC_INVOKE);return a;}
    @Override public String actionName(String action,Hero h){return AC_INVOKE.equals(action)?Messages.get(FutharkRune.class,"invoke"):super.actionName(action,h);}
    @Override public void execute(Hero h,String action){
        super.execute(h,action);
        if(!AC_INVOKE.equals(action)||!h.belongings.contains(this))return;
        // Resolve prerequisites before consuming a rune (e.g. no boss in this region).
        if(!FutharkAPI.available(h,sign)){GLog.w(Messages.get(FutharkRune.class,"unavailable"));return;}
        detach(h.belongings.backpack);Catalog.countUse(getClass());
        boolean travelling=FutharkAPI.apply(h,sign,this);
        com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.record(h,this,com.shatteredpixel.shatteredpixeldungeon.actors.hero.ArchaeologistAPI.Kind.RUNE);
        if(!travelling&&h.isAlive())h.spendAndNext(1);
    }
    public boolean archaeologyReplay(Hero h){return FutharkAPI.available(h,sign)&&FutharkAPI.apply(h,sign,this);}
    public static class Fehu extends FutharkRune {public Fehu(){super(Sign.FEHU);}}
    public static class Uruz extends FutharkRune {public Uruz(){super(Sign.URUZ);}}
    public static class Thurisaz extends FutharkRune {public Thurisaz(){super(Sign.THURISAZ);}}
    public static class Ansuz extends FutharkRune {public Ansuz(){super(Sign.ANSUZ);}}
    public static class Raidho extends FutharkRune {public Raidho(){super(Sign.RAIDHO);}}
    public static class Kenaz extends FutharkRune {public Kenaz(){super(Sign.KENAZ);}}
    public static class Gebo extends FutharkRune {public Gebo(){super(Sign.GEBO);}}
    public static class Wunjo extends FutharkRune {public Wunjo(){super(Sign.WUNJO);}}
    public static class Hagalaz extends FutharkRune {public Hagalaz(){super(Sign.HAGALAZ);}}
    public static class Nauthiz extends FutharkRune {public Nauthiz(){super(Sign.NAUTHIZ);}}
    public static class Isa extends FutharkRune {public Isa(){super(Sign.ISA);}}
    public static class Jera extends FutharkRune {public Jera(){super(Sign.JERA);}}
    public static class Eiwaz extends FutharkRune {public Eiwaz(){super(Sign.EIWAZ);}}
    public static class Perthro extends FutharkRune {public Perthro(){super(Sign.PERTHRO);}}
    public static class Algiz extends FutharkRune {public Algiz(){super(Sign.ALGIZ);}}
    public static class Sowilo extends FutharkRune {public Sowilo(){super(Sign.SOWILO);}}
    public static class Tiwaz extends FutharkRune {public Tiwaz(){super(Sign.TIWAZ);}}
    public static class Berkana extends FutharkRune {public Berkana(){super(Sign.BERKANA);}}
    public static class Ehwaz extends FutharkRune {public Ehwaz(){super(Sign.EHWAZ);}}
    public static class Mannaz extends FutharkRune {public Mannaz(){super(Sign.MANNAZ);}}
    public static class Laguz extends FutharkRune {public Laguz(){super(Sign.LAGUZ);}}
    public static class Ingwaz extends FutharkRune {public Ingwaz(){super(Sign.INGWAZ);}}
    public static class Dagaz extends FutharkRune {public Dagaz(){super(Sign.DAGAZ);}}
    public static class Othala extends FutharkRune {public Othala(){super(Sign.OTHALA);}}
    public static final Class<?>[] TYPES={Fehu.class,Uruz.class,Thurisaz.class,Ansuz.class,Raidho.class,Kenaz.class,Gebo.class,Wunjo.class,Hagalaz.class,Nauthiz.class,Isa.class,Jera.class,Eiwaz.class,Perthro.class,Algiz.class,Sowilo.class,Tiwaz.class,Berkana.class,Ehwaz.class,Mannaz.class,Laguz.class,Ingwaz.class,Dagaz.class,Othala.class};
}
