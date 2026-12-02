import java.util.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForgeRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.ForgeSafety;
import com.shatteredpixel.shatteredpixeldungeon.levels.GnomeOpticsRules;
public class Alpha141Test {
 static int count; static void check(boolean b){count++;if(!b)throw new AssertionError("check "+count);}
 public static void main(String[] a){
  int w=ForgeRules.BOSS_W,c=w/2,r=ForgeRules.radius(w),center=c+c*w,entry=c+(w-6)*w,exit=c+5*w;
  boolean[] walk=new boolean[w*w];
  for(int y=2;y<w-2;y++)for(int x=2;x<w-2;x++)walk[x+y*w]=!ForgeRules.hole(x,y,w)||ForgeRules.island(x,y,w)||ForgeRules.bridge(x,y,w);
  check(w==55);check(ForgeSafety.connected(w,w,walk,entry,center));check(ForgeSafety.connected(w,w,walk,center,exit));
  for(int d=5;d<r;d++)for(int off=-1;off<=1;off++){check(walk[c+off+(c+d)*w]);check(walk[c+off+(c-d)*w]);check(walk[c+d+(c+off)*w]);check(walk[c-d+(c+off)*w]);if(ForgeRules.hole(c+d+off,c+d,w))check(walk[c+d+off+(c+d)*w]);}
  for(int band=0;band<=r;band++){for(int y=0;y<w;y++)for(int x=0;x<w;x++)if(ForgeRules.hole(x,y,w)&&ForgeRules.ring(x,y,w)<=band)walk[x+y*w]=false;check(ForgeSafety.connected(w,w,walk,entry,exit));}
  int size=9,start=4+4*size;boolean[] floor=new boolean[size*size],hazard=new boolean[size*size],strike=new boolean[size*size];Arrays.fill(floor,true);Arrays.fill(strike,true);strike[start+2]=false;
  check(!ForgeSafety.escape(size,size,floor,hazard,strike,start,1));check(ForgeSafety.escape(size,size,floor,hazard,strike,start,2));check(!ForgeSafety.escape(size,size,floor,hazard,strike,start,0));hazard[start+2]=true;check(!ForgeSafety.escape(size,size,floor,hazard,strike,start,3));
  Arrays.fill(floor,false);floor[start]=floor[start+1]=floor[start+2]=true;check(ForgeSafety.connected(size,size,floor,start,start+2));floor[start+1]=false;check(!ForgeSafety.connected(size,size,floor,start,start+2));
  for(int i=0;i<=700;i++)check((i<=280)==GnomeOpticsRules.phaseTwo(i,700));
  System.out.println("ALPHA14.1: "+count+" geometry, safe-escape and balance checks passed");
 }
}
