import com.shatteredpixel.shatteredpixeldungeon.content.TearsRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.TearsLayout;
import java.util.*;
public class Alpha22Test {
    static int checks;
    static void check(boolean yes){checks++;if(!yes)throw new AssertionError("check "+checks);}
    static int[] dist(int source,boolean arena){int n=TearsLayout.SIZE;int[] d=new int[n*n];Arrays.fill(d,-1);ArrayDeque<Integer> q=new ArrayDeque<>();q.add(source);d[source]=0;while(!q.isEmpty()){int c=q.remove();for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++)if(x!=0||y!=0){int a=c%n+x,b=c/n+y,p=a+b*n;if(TearsLayout.open(a,b,arena)&&d[p]<0){d[p]=d[c]+1;q.add(p);}}}return d;}
    public static void main(String[] args){int[] expected={1,2,3,5,9,16,27,47,81,140};for(int i=0;i<expected.length;i++)check(TearsRules.suffocation(i+1)==expected[i]);for(int i=0;i<=40;i++)for(int j=-100;j<=100;j++)check(TearsRules.refill(i,j)==Math.max(0,Math.min(40,i+j)));for(int n=1;n<10000;n++)check(TearsRules.suffocation(n)>=1&&TearsRules.suffocation(n)<=100000);for(boolean a:new boolean[]{false,true}){int[] d=dist(TearsLayout.entry(),a);for(int y=0;y<TearsLayout.SIZE;y++)for(int x=0;x<TearsLayout.SIZE;x++)check((d[x+y*TearsLayout.SIZE]>=0)==TearsLayout.open(x,y,a));check(d[TearsLayout.exit()]>=0);}int n=TearsLayout.SIZE;int max=0;List<int[]> all=new ArrayList<>();for(int y=7;y<=31;y+=12)for(int x=7;x<=31;x+=12)all.add(dist(x+y*n,false));for(int y=0;y<n;y++)for(int x=0;x<n;x++)if(TearsLayout.open(x,y,false)){int best=1000;for(int[] d:all)if(d[x+y*n]>=0)best=Math.min(best,d[x+y*n]);max=Math.max(max,best);check(best<20);}System.out.println("ALPHA22: "+checks+" checks; farthest cell from air column center: "+max+" moves (without mobs)");}
}
