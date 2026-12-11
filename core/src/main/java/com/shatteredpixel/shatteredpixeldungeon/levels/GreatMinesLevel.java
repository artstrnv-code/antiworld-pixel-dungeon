package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Assets;import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;import com.watabou.utils.Random;
public class GreatMinesLevel extends AncientExpansionLevel {
 protected int kind(){return 2;}protected String bossId(){return "great_autominer";}protected Mob boss(){return new AncientExpansionMobs.GreatMiner();}
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(locked?Assets.Music.CAVES_BOSS:Assets.Music.CAVES_TENSE,true);}
 @Override public String tilesTex(){return "environment/tiles_great_mines.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_CAVES;}
 @Override public Mob createMob(){switch(Random.Int(3)){case 0:return new AncientExpansionMobs.FrozenGnoll();case 1:return new AncientExpansionMobs.SleepySpider();default:return new AncientExpansionMobs.Miner();}}
 public static class Arena extends GreatMinesLevel {
  @Override protected boolean arena(){return true;}
  @Override public void restoreFromBundle(com.watabou.utils.Bundle b){
   super.restoreFromBundle(b);
   // A saved floor 25 used to have a reserved staircase. Give it the real route,
   // keeping the geometry and existing victory condition unchanged.
   if(com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch==com.shatteredpixel.shatteredpixeldungeon.content.AncientContent.BRANCH
       && com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth==25){
    for(com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition t:transitions){
     if(com.shatteredpixel.shatteredpixeldungeon.content.AncientContent.FUTURE.equals(t.forkReserved)){
      t.forkReserved=null;
      t.type=com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition.Type.REGULAR_EXIT;
      com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame.bind(this,t,com.shatteredpixel.shatteredpixeldungeon.content.AncientContent.down(25));
     }
    }
   }
  }
 }
}
