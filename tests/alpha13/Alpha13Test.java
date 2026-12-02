import com.shatteredpixel.shatteredpixeldungeon.levels.GnomeOpticsRules;
import java.util.*;
/** Engine-independent checks of the same optical rules used by the boss and artifact. */
public final class Alpha13Test {
 static int checks;
 static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 static double delta(double a,double b){return Math.abs((a-b+540)%360-180);}
 static int p(int x,int y){return x+15*y;}
 public static void main(String[] args){
  for(int i=0;i<360;i++)for(int d=-89;d<=89;d++){
   double incoming=GnomeOpticsRules.norm(i+d+180);
   check(delta(GnomeOpticsRules.reflect(incoming,i,false),i-d)<1e-8);
   check(delta(GnomeOpticsRules.reflect(incoming,i,true),i-d/2.0)<1e-8);
  }
  for(int i=0;i<360;i++){double[] a=GnomeOpticsRules.split(i,false),b=GnomeOpticsRules.split(i,true);check(delta(a[0],a[1])==30);check(delta(b[0],b[1])==90);}
  for(int ht=1;ht<=300;ht++)for(int hp=0;hp<=ht;hp++)check(GnomeOpticsRules.phaseTwo(hp,ht)==(5*hp<=2*ht));
  boolean[] walls=new boolean[225],chars=new boolean[225];int[] optic=new int[225];double[] normals=new double[225];
  chars[p(6,7)]=chars[p(10,7)]=true;
  check(GnomeOpticsRules.trace(15,15,p(2,7),0,false,walls,optic,normals,chars).hits.equals(Set.of(p(6,7))));
  check(GnomeOpticsRules.trace(15,15,p(2,7),0,true,walls,optic,normals,chars).hits.equals(Set.of(p(6,7),p(10,7))));
  Arrays.fill(chars,false);chars[p(2,7)]=true;optic[p(5,7)]=1;normals[p(5,7)]=180;
  check(GnomeOpticsRules.trace(15,15,p(2,7),0,false,walls,optic,normals,chars).hits.contains(p(2,7)));
  optic[p(5,7)]=2;Arrays.fill(chars,false);var rays=GnomeOpticsRules.trace(15,15,p(2,7),0,true,walls,optic,normals,chars);check(rays.segments.size()==3);check(rays.cells.contains(p(8,4)));check(rays.cells.contains(p(8,10)));
  Arrays.fill(walls,true);for(int x=1;x<14;x++)walls[p(x,7)]=false;check(GnomeOpticsRules.allConnected(15,15,walls,p(1,7)));walls[p(7,7)]=true;check(!GnomeOpticsRules.connected(15,15,walls,p(1,7),p(13,7)));check(!GnomeOpticsRules.allConnected(15,15,walls,p(1,7)));
  System.out.println("ALPHA13: "+checks+" pure optical and connectivity checks passed");
 }
}
