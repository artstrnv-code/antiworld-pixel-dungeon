package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.ParadiseNPC;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.InfinityBox;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import java.util.Arrays;
/** Safe, fixed garden, with a resumable walking tour. */
public class ParadiseLevel extends Level {
 {viewDistance=99;color1=0x89ab79;color2=0xe0e3cb;}
 private int stage,line,wait; private boolean menu,chosen; private int ending;
 private final int[][] points={{7,36},{10,9},{30,9},{30,29},{10,29},{10,36}};
 private int p(int x,int y){return x+y*width();}
 @Override public String tilesTex(){return "environment/tiles_paradise.png";}
 @Override public String waterTex(){return Assets.Environment.WATER_SEWERS;}
 @Override public void playLevelMusic(){Music.INSTANCE.play(Assets.Music.THEME_1,true);}
 @Override protected boolean build(){feeling=Feeling.NONE;setSize(43,43);Painter.fill(this,2,2,39,39,Terrain.GRASS);Painter.fill(this,5,5,33,33,Terrain.GRASS);Painter.fill(this,19,2,5,39,Terrain.EMPTY);Painter.fill(this,2,19,39,3,Terrain.EMPTY);Painter.fill(this,5,36,33,2,Terrain.EMPTY);Painter.fill(this,18,3,7,2,Terrain.WATER);Painter.fill(this,18,38,7,2,Terrain.WATER);for(int y:new int[]{8,14,26,32})for(int x:new int[]{18,24})map[p(x,y)]=Terrain.HIGH_GRASS;
  for(int x:new int[]{5,25})for(int y:new int[]{5,23}){Painter.fill(this,x,y,13,13,Terrain.WALL);Painter.fill(this,x+1,y+1,11,11,Terrain.EMPTY);map[p(x+6,y+12)]=Terrain.EMPTY;map[p(x+12,y+6)]=Terrain.EMPTY;map[p(x,y+6)]=Terrain.EMPTY;}
  int cell=p(7,39);map[cell]=Terrain.ENTRANCE;LevelTransition t=new LevelTransition(this,cell,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(t);RouteGame.anchor(t,"entry");return true;}
 private void npc(ParadiseNPC n,int x,int y){n.pos=p(x,y);mobs.add(n);}
 @Override protected void createMobs(){npc(new ParadiseNPC.Guide(),7,37);npc(new ParadiseNPC.Blue(),11,7);npc(new ParadiseNPC.Red(),31,7);npc(new ParadiseNPC.Yellow(),11,27);npc(new ParadiseNPC.Desk(),10,7);npc(new ParadiseNPC.Desk(),30,7);npc(new ParadiseNPC.Throne(),11,26);npc(new ParadiseNPC.Column(),6,24);npc(new ParadiseNPC.Column(),16,24);String[] s=ParadiseProfile.statues();for(int y=0;y<6;y++)for(int x=0;x<6;x++){ParadiseNPC.Worker w=new ParadiseNPC.Worker();int i=y*6+x;if(i<s.length)w.hero=s[i];npc(w,26+x*2,24+y*2);}}
 @Override protected void createItems(){itemsToSpawn.clear();}
 @Override public Mob createMob(){return null;} @Override public int mobLimit(){return 0;} @Override public Actor addRespawner(){return null;} @Override public boolean spawnMob(int n){return false;}
 @Override public boolean activateTransition(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h,LevelTransition t){return false;}
 @Override public void updateFieldOfView(Char c,boolean[] f){super.updateFieldOfView(c,f);if(c==Dungeon.hero){Arrays.fill(f,true);Arrays.fill(visited,true);}}
 @Override public int fallCell(boolean pit){return entrance();}
 public boolean tourFinished(){return stage>=points.length&&!chosen;}
 private static final int[] LINES={3,6,4,6,4,1};
 public int guideStep(ParadiseNPC.Guide n){if(chosen){if(ending==4)epilogue();return -1;}if(tourFinished()){wishes();return -1;}int dst=p(points[stage][0],points[stage][1]);if(distance(n.pos,Dungeon.hero.pos)>6)return -1;if(n.pos!=dst && !(Dungeon.hero.pos==dst && distance(n.pos,dst)<=1))return dst;if(distance(n.pos,Dungeon.hero.pos)>4)return -1;if(wait-->0)return -1;if(line<LINES[stage]){GLog.i(Messages.get(this,"tour"+stage+"_"+line++));wait=3;return -1;}stage++;line=0;return -1;}
 public void wishes(){if(menu||chosen||!tourFinished())return;menu=true;Game.runOnRenderThread(()->GameScene.show(new WndOptions(Messages.get(this,"wish"),Messages.get(this,"wish_desc"),Messages.get(this,"immortality"),Messages.get(this,"strength"),Messages.get(this,"agility")){
  @Override protected void onSelect(int i){menu=false;chosen=true;ending=i+1;if(i==0){InfinityBox box=new InfinityBox();if(!box.collect())drop(box,Dungeon.hero.pos);}
   else if(i==1){Dungeon.hero.STR=100;ParadiseProfile.statue(Dungeon.hero.heroClass.name());ParadiseContent.finish("paradise_strength");}else{ParadiseContent.finish("paradise_agility");}}
  @Override public void onBackPressed(){super.onBackPressed();menu=false;chosen=true;ending=4;epilogue();}
 }));}
 private void epilogue(){if(menu)return;menu=true;Game.runOnRenderThread(()->GameScene.show(new WndMessage(Messages.get(this,"refusal")){
  @Override public void hide(){super.hide();GameScene.flash(0xff000000,false);GameScene.show(new WndMessage(Messages.get(ParadiseLevel.this,"epilogue")){
    { com.watabou.noosa.ColorBlock black=new com.watabou.noosa.ColorBlock(com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera.width,com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera.height,0xff000000);black.camera=com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene.uiCamera;addToBack(black); }
    @Override public void hide(){super.hide();ParadiseContent.finish("paradise_peace");}
  });}
 }));}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("tour_stage",stage);b.put("tour_line",line);b.put("tour_wait",wait);b.put("wish_chosen",chosen);b.put("wish_ending",ending);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stage=b.getInt("tour_stage");line=b.getInt("tour_line");wait=b.getInt("tour_wait");chosen=b.getBoolean("wish_chosen");ending=b.getInt("wish_ending");}
}
