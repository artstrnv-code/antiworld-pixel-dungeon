// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
/** Native 16px sprite sheets; two walk frames, idle and departure frame. */
public class WorldNPCSprites extends MobSprite {
    protected WorldNPCSprites(String name){this(name,false);}
    protected WorldNPCSprites(String name,boolean still){texture("sprites/worldnpc_"+name+".png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(2,true);idle.frames(f,0);run=new Animation(8,true);run.frames(f,still?0:1,still?0:2);attack=new Animation(12,false);attack.frames(f,0,still?0:2,0);die=new Animation(8,false);die.frames(f,still?0:3);play(idle);}
    public static class Warrior extends WorldNPCSprites {public Warrior(){super("warrior");}}
    public static class Vampire extends WorldNPCSprites {public Vampire(){super("vampire");}}
    public static class Boy extends WorldNPCSprites {public Boy(){super("boy");}}
    public static class Ghost extends WorldNPCSprites {public Ghost(){super("ghost");}}
    public static class Demon extends WorldNPCSprites {public Demon(){super("demon");}}
    public static class Cactus extends WorldNPCSprites {public Cactus(){super("cactus");}}
    public static class GoblinArt extends WorldNPCSprites {public GoblinArt(){super("goblin");}}
    public static class GoblinChiefArt extends WorldNPCSprites {public GoblinChiefArt(){super("goblin_chief");}}
    public static class TouristArt extends WorldNPCSprites {public TouristArt(){super("tourist");}}
    public static class TouristAltArt extends WorldNPCSprites {public TouristAltArt(){super("tourist_alt");}}
    public static class TouristLeaderArt extends WorldNPCSprites {public TouristLeaderArt(){super("tourist_leader");}}
    public static class OppositionArt extends WorldNPCSprites {public OppositionArt(){super("opposition_member");}}
    public static class OppositionAltArt extends WorldNPCSprites {public OppositionAltArt(){super("opposition_member_alt");}}
    public static class HarpyArt extends WorldNPCSprites {public HarpyArt(){super("harpy");}}
    public static class SunVampireArt extends WorldNPCSprites {public SunVampireArt(){super("sun_vampire");}}
    public static class SilentShadowArt extends WorldNPCSprites {public SilentShadowArt(){super("silent_shadow");}}
    public static class SpeakingShadowArt extends WorldNPCSprites {public SpeakingShadowArt(){super("speaking_shadow");}}
    public static class SummonedShadowArt extends WorldNPCSprites {public SummonedShadowArt(){super("summoned_shadow");}}
    public static class FoamCubeArt extends WorldNPCSprites {public FoamCubeArt(){super("foam_cube",true);}}
    public static class FreedCubeManArt extends WorldNPCSprites {public FreedCubeManArt(){super("freed_cube_man");}}
    public static class SleepyGnomeArt extends WorldNPCSprites {public SleepyGnomeArt(){super("sleepy_gnome",true);}}
    public static class CharmingGremlinArt extends WorldNPCSprites {public CharmingGremlinArt(){super("charming_gremlin");}}
}
