import com.shatteredpixel.shatteredpixeldungeon.content.*;
import java.util.*;
public class Alpha25Test {
 static int checks;
 static void check(boolean x){checks++;if(!x)throw new AssertionError("check "+checks);}
 public static void main(String[] args){
  for(int n=-10;n<=20;n++){int turns=Alpha25Rules.springTurns(n);float p=0;for(int k=0;k<turns;k++){check(!Alpha25Rules.springReady(p));p=Alpha25Rules.springProgress(p,n);}check(Alpha25Rules.springReady(p));check(Alpha25Rules.springCapacity(n)>=2&&Alpha25Rules.springCapacity(n)<=7);}
  check(Alpha25Rules.springTurns(0)==12);check(Alpha25Rules.springCapacity(0)==2);check(Alpha25Rules.springTurns(10)==7);check(Alpha25Rules.springCapacity(10)==7);
  int w=35,h=35;for(int seed=0;seed<200;seed++){Random r=new Random(seed);boolean[] walk=new boolean[w*h],eligible=new boolean[w*h];for(int c=0;c<walk.length;c++){walk[c]=r.nextFloat()<.75;eligible[c]=walk[c]&&r.nextFloat()<.85;}
   List<Integer> cols=FloodLayout.columns(w,h,walk,eligible,0,12);check(cols.equals(FloodLayout.columns(w,h,walk,eligible,0,12)));check(new HashSet<>(cols).size()==cols.size());
   int[] dist=new int[walk.length];Arrays.fill(dist,9999);ArrayDeque<Integer> q=new ArrayDeque<>();for(int c:cols){check(eligible[c]&&walk[c]);dist[c]=0;q.add(c);}while(!q.isEmpty()){int c=q.remove();for(int y=Math.max(0,c/w-1);y<=Math.min(h-1,c/w+1);y++)for(int x=Math.max(0,c%w-1);x<=Math.min(w-1,c%w+1);x++){int p=x+y*w;if(walk[p]&&dist[p]>dist[c]+1){dist[p]=dist[c]+1;q.add(p);}}}for(int c=0;c<eligible.length;c++)if(eligible[c])check(dist[c]<=12);
  }
  System.out.println("ALPHA25: "+checks+" checks; 200 randomized air maps; spring recharge levels -10..20");
 }
}
