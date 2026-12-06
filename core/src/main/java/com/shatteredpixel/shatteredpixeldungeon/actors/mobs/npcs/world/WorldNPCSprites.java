// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.noosa.TextureFilm;
/** Native 16px sprite sheets; two walk frames, idle and departure frame. */
public class WorldNPCSprites extends MobSprite {
    protected WorldNPCSprites(String name){texture("sprites/worldnpc_"+name+".png");TextureFilm f=new TextureFilm(texture,16,16);
        idle=new Animation(2,true);idle.frames(f,0);run=new Animation(8,true);run.frames(f,1,2);die=new Animation(8,false);die.frames(f,3);play(idle);}
    public static class Warrior extends WorldNPCSprites {public Warrior(){super("warrior");}}
    public static class Vampire extends WorldNPCSprites {public Vampire(){super("vampire");}}
    public static class Boy extends WorldNPCSprites {public Boy(){super("boy");}}
    public static class Ghost extends WorldNPCSprites {public Ghost(){super("ghost");}}
    public static class Demon extends WorldNPCSprites {public Demon(){super("demon");}}
    public static class Cactus extends WorldNPCSprites {public Cactus(){super("cactus");}}
}
