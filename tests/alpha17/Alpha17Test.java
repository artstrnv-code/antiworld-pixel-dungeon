import com.shatteredpixel.shatteredpixeldungeon.content.VoidRules;
import java.util.*;
public class Alpha17Test {
    static int checks;
    static void check(boolean v){checks++;if(!v)throw new AssertionError("check "+checks);}
    public static void main(String[] args){
        for(int hp=0;hp<=100;hp++)for(int lv=9;lv<=12;lv++)for(int gear=7;gear<=10;gear++)
            for(boolean unlocked:new boolean[]{false,true})for(boolean jumped:new boolean[]{false,true})
                check(VoidRules.eligible(unlocked,hp,100,lv,gear,jumped)==(unlocked&&jumped&&hp>40&&(lv>10||gear>8)));
        check(!VoidRules.eligible(true,1,0,20,20,true));
        check(VoidRules.eligible(true,3,7,10,9,true));
        check(!VoidRules.eligible(true,2,5,11,0,true));
        int w=39,n=w*w;
        for(int seed=0;seed<256;seed++){
            Random r=new Random(seed);boolean[] open=new boolean[n];int[] pairs=new int[n];Arrays.fill(pairs,-1);
            int[][] rooms={{2,2},{22,2},{22,22},{2,22}};
            List<Integer> order=new ArrayList<>(Arrays.asList(0,1,2,3));Collections.shuffle(order,r);
            for(int[] room:rooms){int width=11+r.nextInt(4),height=11+r.nextInt(4);for(int y=room[1];y<room[1]+height;y++)for(int x=room[0];x<room[0]+width;x++)open[x+y*w]=true;}
            for(int i=0;i<3;i++){int[] a=rooms[order.get(i)],b=rooms[order.get(i+1)];int from=a[0]+8+(a[1]+7)*w,to=b[0]+2+(b[1]+2)*w;pairs[from]=to;pairs[to]=from;check(open[from]&&open[to]);}
            int[] a=rooms[order.get(0)],b=rooms[order.get(3)];int start=a[0]+4+(a[1]+4)*w,goal=b[0]+5+(b[1]+5)*w;
            int[] empty=new int[n];Arrays.fill(empty,-1);check(VoidRules.nextStep(start,goal,w,open,empty)==-1);
            for(int direction=0;direction<2;direction++){
                int at=direction==0?start:goal,dest=direction==0?goal:start,steps=0;
                while(at!=dest&&steps++<150){int next=VoidRules.nextStep(at,dest,w,open,pairs);check(next>=0&&open[next]);check(Math.abs(next%w-at%w)<=1&&Math.abs(next/w-at/w)<=1);at=pairs[next]>=0?pairs[next]:next;}
                check(at==dest);
            }
        }
        System.out.println("ALPHA17 rule checks: "+checks);
    }
}
