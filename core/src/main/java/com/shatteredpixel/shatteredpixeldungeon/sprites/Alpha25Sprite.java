// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Alpha25Mobs;
import com.watabou.noosa.TextureFilm;
/** Animation indices correspond to the exported ALPHA25 strips. */
public class Alpha25Sprite extends HardMobSprite {
    protected Alpha25Sprite(String name){super("a25_"+name,new int[]{0},new int[]{1,2},new int[]{3,0},new int[]{4});}
    public static class RatGuardsman extends Alpha25Sprite {public RatGuardsman(){super("rat_guardsman");}}
    public static class PaintedRat extends Alpha25Sprite {public PaintedRat(){super("painted_rat");}}
    public static class GnomeMiner extends Alpha25Sprite {public GnomeMiner(){super("gnome_miner");}}
    public static class FrogRider extends Alpha25Sprite {public FrogRider(){super("frog_rider");}}
    public static class SleepingGuardian extends Alpha25Sprite {public SleepingGuardian(){super("sleeping_guardian");}}
    public static class Polisher extends Alpha25Sprite {public Polisher(){super("polisher");}}
    public static class GreaterTriton extends Alpha25Sprite {public GreaterTriton(){super("greater_triton");}}
    public static class BubbleMimic extends Alpha25Sprite {
        private boolean shown=true;
        public BubbleMimic(){super("bubble_mimic");}
        @Override public void update(){if(ch instanceof Alpha25Mobs.BubbleMimic&&ch.isAlive()){boolean r=((Alpha25Mobs.BubbleMimic)ch).revealed();if(r!=shown){shown=r;if(r)configure("a25_bubble_mimic",new int[]{2},new int[]{2,3},new int[]{3,2},new int[]{4});else configure("a25_bubble_disguise",new int[]{0,1,2,3},new int[]{0},new int[]{0},new int[]{0});}}super.update();}
    }
}
