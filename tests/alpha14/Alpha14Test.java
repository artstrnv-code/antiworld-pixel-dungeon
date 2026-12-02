import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForgeRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.GnomeOpticsRules;
public class Alpha14Test {
 static int checks;static void check(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
 static int w=ForgeRules.W,c=ForgeRules.C;
 static int p(int x,int y){return x+y*w;}
 public static void main(String[] args){
  int center=p(c,c),entry=p(c,39),exit=p(c,5); boolean[] blocked=new boolean[w*w];Arrays.fill(blocked,true);
  int islands=0,pit=0,bridge=0;
  for(int y=2;y<w-2;y++)for(int x=2;x<w-2;x++){
   boolean h=ForgeRules.hole(x,y), i=ForgeRules.island(x,y), b=ForgeRules.bridge(x,y);
   blocked[p(x,y)]=h&&!i&&!b;if(i)islands++;if(h)pit++;if(b&&!i)bridge++;
  }
  check(pit>400);check(islands>20);check(bridge>40);check(GnomeOpticsRules.connected(w,w,blocked,entry,center));check(GnomeOpticsRules.connected(w,w,blocked,center,exit));
  // Five independent approaches to the island: N,E,S,W,SE.
  for(int[] d:new int[][]{{0,-1},{1,0},{0,1},{-1,0},{1,1}}){int x=c,y=c;while(ForgeRules.hole(x,y)){check(!blocked[p(x,y)]);x+=d[0];y+=d[1];}check(!blocked[p(x,y)]);}
  for(int r=0;r<=ForgeRules.R;r++){
   for(int y=2;y<w-2;y++)for(int x=2;x<w-2;x++)if(ForgeRules.hole(x,y)&&ForgeRules.ring(x,y)<=r)blocked[p(x,y)]=true;
   check(GnomeOpticsRules.connected(w,w,blocked,entry,exit));
  }
  check(blocked[center]);for(int y=2;y<w-2;y++)for(int x=2;x<w-2;x++)if(ForgeRules.hole(x,y))check(blocked[p(x,y)]);
  for(int ht:new int[]{800,1600})for(int hp=0;hp<=ht;hp++){check(ForgeRules.second(hp,ht)==(hp<=ht/2));check(ForgeRules.warn(hp,ht)==(hp<ht*.75));}
  int size=25,from=12+7*size,mirror=17+14*size,hero=12+21*size;boolean[] walls=new boolean[size*size],occ=new boolean[size*size];int[] optics=new int[size*size];double[] normals=new double[size*size];
  Arrays.fill(walls,true);for(int y=2;y<=22;y++)for(int x=2;x<=22;x++)walls[x+y*size]=false;occ[from]=occ[hero]=true;optics[mirror]=1;double a=GnomeOpticsRules.angle(from,mirror,size);normals[mirror]=GnomeOpticsRules.aimNormal(a,GnomeOpticsRules.angle(mirror,hero,size));
  var t=GnomeOpticsRules.trace(size,size,from,a,false,walls,optics,normals,occ);check(t.indirectHits.contains(hero));
  var direct=GnomeOpticsRules.trace(size,size,from,GnomeOpticsRules.angle(from,hero,size),false,walls,optics,normals,occ);check(direct.hits.contains(hero));check(!direct.indirectHits.contains(hero));
  Random rng=new Random(14);for(int run=0;run<20;run++){int[] op=optics.clone();double[] no=normals.clone();int n=1;for(int tries=0;n<38&&tries<10000;tries++){int q=rng.nextInt(size*size);if(walls[q]||occ[q]||t.cells.contains(q)||op[q]!=0)continue;op[q]=n%5==0?2:1;no[q]=rng.nextInt(180);n++;}check(n==38);check(GnomeOpticsRules.trace(size,size,from,a,false,walls,op,no,occ).indirectHits.contains(hero));}
  System.out.println("ALPHA14: "+checks+" geometry, flood, phase and indirect optics checks passed");
 }
}
