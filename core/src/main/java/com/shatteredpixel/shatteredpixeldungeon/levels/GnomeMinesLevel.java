package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.watabou.utils.Random;
import java.util.*;
/** Connected mine chambers; crystal clusters are separate from boss optics and never contain ore. */
public class GnomeMinesLevel extends RatCityLevel {
 {color1=0x394451;color2=0x96b6c4;}
 // A single quest per run: floor 13. Existing generated floors are not rewritten.
 private boolean rockerFloor(){return Dungeon.depth==13 && !(this instanceof GnomeBossLevel);}
 private boolean hasGuitarRoom(){return rockerFloor()&&!com.shatteredpixel.shatteredpixeldungeon.actors.hero.TaintedHuntressAPI.huntress(Dungeon.hero);}
 private boolean guitarRoom(int p){return width()==41 && p%width()>=34;}
 @Override protected ArrayList<Integer> freeCells(boolean avoidEntry,boolean avoidHeaps){ArrayList<Integer> cells=super.freeCells(avoidEntry,avoidHeaps);cells.removeIf(this::guitarRoom);return cells;}
 @Override public int randomRespawnCell(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch){for(int i=0;i<8;i++){int p=super.randomRespawnCell(ch);if(p<0||!guitarRoom(p))return p;}return -1;}
 @Override protected void createItems(){super.createItems();if(rockerFloor()&&width()==41)drop(new com.shatteredpixel.shatteredpixeldungeon.items.quest.RockerGuitar(),38+17*width());}
 @Override public String tilesTex(){return "environment/tiles_gnome_mines.png";}
 @Override public String waterTex(){return "environment/water_gnome_mines.png";}
 @Override public void playLevelMusic(){RegionMusic.play(GnomeContent.REGION,false);}
 @Override protected void stairs(int entry,int exit){
  map[entry]=Terrain.ENTRANCE;map[exit]=Terrain.EXIT;
  LevelTransition a=new LevelTransition(this,entry,LevelTransition.Type.REGULAR_ENTRANCE);transitions.add(a);
  RouteGame.anchor(RouteGame.bind(this,a,Dungeon.depth==11?GnomeContent.RETURN:GnomeContent.up(Dungeon.depth)),"entry");
  if(Dungeon.depth==15){LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,ForgeContent.ENTER),"exit");}
  else{LevelTransition b=new LevelTransition(this,exit,LevelTransition.Type.REGULAR_EXIT);transitions.add(b);RouteGame.anchor(RouteGame.bind(this,b,GnomeContent.down(Dungeon.depth)),"exit");}
 }
 @Override protected boolean build(){
  feeling=Feeling.NONE;setSize(hasGuitarRoom()?41:35,35);int[] cx={6,17,28},cy={6,17,28};
  for(int y:cy)for(int x:cx){int left=Random.IntRange(3,5),right=Random.IntRange(3,5),top=Random.IntRange(3,5),bottom=Random.IntRange(3,5);Painter.fill(this,x-left,y-top,left+right+1,top+bottom+1,Terrain.EMPTY);}
  for(int i=0;i<3;i++){Painter.fill(this,cx[0],cy[i],cx[2]-cx[0]+1,1,Terrain.EMPTY);Painter.fill(this,cx[i],cy[0],1,cy[2]-cy[0]+1,Terrain.EMPTY);}
  stairs(cx[0]+cy[0]*width(),cx[2]+cy[2]*width());
  // Scatter exposed crystal clusters along room edges, including corridor sides; check reachability.
  ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<length();p++)if(insideMap(p)&&map[p]==Terrain.EMPTY&&p%width()!=6&&p%width()!=17&&p%width()!=28&&p/width()!=6&&p/width()!=17&&p/width()!=28)cells.add(p);
  Random.shuffle(cells);int n=0;for(int p:cells){if(n>=48)break;int walls=0;for(int d:new int[]{1,-1,width(),-width()})if(map[p+d]==Terrain.WALL||map[p+d]==Terrain.MINE_CRYSTAL)walls++;if(walls==0&&Random.Int(4)!=0)continue;map[p]=Terrain.MINE_CRYSTAL;boolean[] blocked=new boolean[length()];for(int k=0;k<length();k++)blocked[k]=map[k]==Terrain.WALL||map[k]==Terrain.MINE_CRYSTAL;if(GnomeOpticsRules.allConnected(width(),height(),blocked,cx[0]+cy[0]*width()))n++;else map[p]=Terrain.EMPTY;}
  if(hasGuitarRoom()){
   Painter.fill(this,28,17,8,1,Terrain.EMPTY);
   Painter.fill(this,36,15,4,5,Terrain.EMPTY);
   map[35+17*width()]=Terrain.RED_DOOR;
  }
  return true;
 }
 @Override public Mob createMob(){switch(Random.Int(5)){case 0:return new Spinner();case 1:return new Bat();case 2:return new GnomeMobs.Scurrying();case 3:return new GnomeMobs.Fat();default:return new GnomeMobs.Tamer();}}
 @Override public int mobLimit(){return DifficultyAPI.count(10+Dungeon.depth-11);}
 @Override protected void createMobs(){super.createMobs();for(Mob m:new ArrayList<>(mobs))if(m instanceof GnomeMobs.Tamer){Bat b=new Bat();if(DinosaurMob.spawnNear(this,m.pos,b,false)>=0)((GnomeMobs.Tamer)m).pair(b);}
  if(rockerFloor()&&mobs.stream().noneMatch(m->m instanceof GnomeRocker)){
   ArrayList<Integer> cells=freeCells(true,true);cells.removeIf(p->p%width()>32||!openSpace[p]);if(!cells.isEmpty()){
    GnomeRocker rocker=new GnomeRocker();rocker.pos=Random.element(cells);mobs.add(rocker);
   }
  }
 }
}
