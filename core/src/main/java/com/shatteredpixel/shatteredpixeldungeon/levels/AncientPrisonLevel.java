package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Assets;import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;import com.watabou.utils.Random;
public class AncientPrisonLevel extends AncientExpansionLevel {
 protected int kind(){return 1;}protected String bossId(){return "ancient_chimera";}protected Mob boss(){return new AncientExpansionMobs.Chimera();}
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(locked?Assets.Music.PRISON_BOSS:Assets.Music.PRISON_TENSE,true);}
 @Override public String tilesTex(){return "environment/tiles_ancient_prison.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_PRISON;}
 @Override public Mob createMob(){switch(Random.Int(4)){case 0:return new AncientExpansionMobs.Guardian();case 1:return new AncientExpansionMobs.Necromancer();case 2:return new AncientExpansionMobs.Runner();default:return new AncientMobs.InvertedFly();}}
 public static class Arena extends AncientPrisonLevel {@Override protected boolean arena(){return true;}}
}
