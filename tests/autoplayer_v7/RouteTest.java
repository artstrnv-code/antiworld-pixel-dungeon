import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import java.util.*;

/** Check route metadata against an independent grid flood-fill, including diagonals. */
public class RouteTest {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    static int distance(int w,int a,int b){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
    public static void main(String[] args){
        Random rnd=new Random(0xA7D6);int checked=0;
        for(int i=0;i<400;i++){
            int w=7+rnd.nextInt(15),h=7+rnd.nextInt(15),n=w*h,start=rnd.nextInt(n);
            boolean[] walk=new boolean[n],hazard=new boolean[n],safe=new boolean[n];
            int[] enemies=new int[1+rnd.nextInt(4)];for(int j=0;j<enemies.length;j++)enemies[j]=rnd.nextInt(n);
            for(int c=0;c<n;c++){walk[c]=rnd.nextDouble()>.23;hazard[c]=rnd.nextDouble()<.08;safe[c]=walk[c]&&!hazard[c];for(int e:enemies)if(distance(w,c,e)<=1)safe[c]=false;}
            safe[start]=true;int[] d=new int[n];Arrays.fill(d,-1);d[start]=0;
            // Independent relaxation over the entire grid, rather than a BFS queue.
            boolean changed=true;while(changed){changed=false;for(int c=0;c<n;c++)if(safe[c]){
                for(int b=Math.max(0,c/w-1);b<=Math.min(h-1,c/w+1);b++)for(int a=Math.max(0,c%w-1);a<=Math.min(w-1,c%w+1);a++){
                    int p=a+b*w;if(p!=c&&d[p]>=0&&(d[c]<0||d[p]+1<d[c])){d[c]=d[p]+1;changed=true;}
                }
            }}
            var r=JDollarRetreatRoutes.snapshot(w,h,walk,hazard,start,enemies);
            for(int c=0;c<n;c++){
                var f=r.get(c);check((f==null)==(d[c]<0),"reachability");checked++;
                if(f!=null){check(((Long)f.get("Distance"))==d[c],"shortest distance");int step=((Long)f.get("StepX")).intValue()+w*((Long)f.get("StepY")).intValue();int prev=((Long)f.get("PrevX")).intValue()+w*((Long)f.get("PrevY")).intValue();
                    if(c==start){check(step==start&&prev==start,"start");}else{check(safe[step]&&distance(w,start,step)==1&&d[step]==1,"safe physical first step");check(safe[prev]&&distance(w,c,prev)==1&&d[prev]==d[c]-1,"valid predecessor");}
                }
            }
        }
        System.out.println("400 randomized route maps, "+checked+" cell reachability checks passed");
    }
}
