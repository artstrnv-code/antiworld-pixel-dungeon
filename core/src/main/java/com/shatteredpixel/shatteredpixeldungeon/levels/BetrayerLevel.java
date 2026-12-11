package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
/** Last floating-city arena. No ordinary city spawns. */
public class BetrayerLevel extends ParadiseCityLevel {
 @Override public void playLevelMusic(){com.watabou.noosa.audio.Music.INSTANCE.play(Assets.Music.BETRAYER,true);}
 @Override protected boolean arena(){return true;}@Override protected Mob boss(){return new ParadiseBetrayer();}@Override protected String bossId(){return "betrayer";}
 @Override protected boolean build(){int n=49;setSize(n,n);int[] layout=FinalRegionLayout.betrayerArena();int[] terrain={Terrain.CHASM,Terrain.EMPTY,Terrain.SKY_CLOUD,Terrain.WALL};for(int p=0;p<length();p++)map[p]=terrain[layout[p]];
  int in=24+3*n,out=24+45*n;bossPos=24+24*n;map[in]=Terrain.ENTRANCE;map[out]=Terrain.EXIT;
  LevelTransition a=new LevelTransition(this,in,LevelTransition.Type.REGULAR_ENTRANCE),b=new LevelTransition(this,out,LevelTransition.Type.REGULAR_EXIT);transitions.add(a);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,a,AncientContent.up(35)),"entry");RouteGame.anchor(RouteGame.bind(this,b,AncientContent.down(35)),"exit");return true;}
 @Override protected void createMobs(){for(Mob m:mobs)if(m instanceof ParadiseBetrayer)return;bossPos=24+24*width();super.createMobs();}
 @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h,LevelTransition t){if(t.cell()==exit()&&!RouteGame.context().event("boss.betrayer"))return false;return super.activateTransition(h,t);}
}
