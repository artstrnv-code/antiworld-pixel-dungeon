package com.shatteredpixel.shatteredpixeldungeon.content;

/** GPL-3.0-or-later. Single registration point, before any run is loaded or started. */
public final class ContentBootstrap {
    private static boolean registered;
    private ContentBootstrap() {}
    public static synchronized void register() {
        if (registered) return;
        AlphaItems.register();
        FrozenContent.register();
        TenguItems.register();
        RatCityContent.register();
        GnomeContent.register();
        ForgeContent.register();
        CatacombContent.register();
        ParadiseContent.register();
        BarberUnlocks.register();
        GehennaContent.register();
        DinosaurContent.register();
        ServerContent.register();
        ShadowContent.register();
        Alpha71.register();
        Alpha81.register();
        MirrorContent.register();
        VoidRouteAPI.register();
        BonusRegionAPI.register();
        TearsContent.register();
        JasgContent.register();
        AlienContent.register();
        AncientContent.register();
        ArchaeologyQuest.register();
        TarotRewards.register();
        com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHeroAPI.register();
        com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.WorldPopulationIII.register();
        com.shatteredpixel.shatteredpixeldungeon.journal.ForkJournal.register();
        com.shatteredpixel.shatteredpixeldungeon.debug.DevToolsAPI.registerLab();
        registered = true;
    }
}
