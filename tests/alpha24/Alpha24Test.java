import com.shatteredpixel.shatteredpixeldungeon.levels.GardenPacking;
import com.shatteredpixel.shatteredpixeldungeon.levels.TearsLayout;
import com.shatteredpixel.shatteredpixeldungeon.utils.DungeonSeed;
import java.util.*;

public class Alpha24Test {
    private static int checks;
    private static void check(boolean value) {checks++; if(!value)throw new AssertionError("Check "+checks);}
    private static int distance(int a,int b,int w){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
    private static boolean adjacent(int a,int b,int w){return Math.abs(a%w-b%w)+Math.abs(a/w-b/w)==1;}
    public static void main(String[] args){
        long[] invalid={Long.MIN_VALUE,-1,DungeonSeed.TOTAL_SEEDS,Long.MAX_VALUE};
        for(long seed:invalid){check(!DungeonSeed.isValid(seed));try{DungeonSeed.convertToCode(seed);throw new AssertionError("Invalid seed accepted");}catch(IllegalArgumentException expected){checks++;}}
        for(long seed:new long[]{0,1,26,DungeonSeed.TOTAL_SEEDS-1}){check(DungeonSeed.isValid(seed));check(DungeonSeed.convertFromCode(DungeonSeed.convertToCode(seed))==seed);}
        int w=TearsLayout.SIZE;
        boolean[] available=new boolean[w*w];
        for(int c=0;c<available.length;c++)available[c]=TearsLayout.open(c%w,c/w,false)&&distance(c,TearsLayout.entry(),w)>=5&&c!=TearsLayout.exit();
        int minimum=100,maximum=0, corridorMin=100;
        for(int seed=0;seed<1000;seed++){
            List<int[]> groups=GardenPacking.groups(w,w,available,100,new Random(seed)::nextInt);
            Set<Integer> used=new HashSet<>();int corridor=0;
            for(int[] group:groups){check(group.length>=1&&group.length<=8);for(int i=0;i<group.length;i++){
                int c=group[i];check(available[c]);check(used.add(c));
                if((c%w-3)%12>=9||(c/w-3)%12>=9)corridor++;
                if(i>0){boolean connected=false;for(int j=0;j<i;j++)connected|=adjacent(c,group[j],w);check(connected);}
            }}
            check(used.size()==100);check(corridor>0);
            minimum=Math.min(minimum,used.size());maximum=Math.max(maximum,used.size());corridorMin=Math.min(corridorMin,corridor);
            if(seed<10){List<int[]> repeat=GardenPacking.groups(w,w,available,100,new Random(seed)::nextInt);check(repeat.size()==groups.size());for(int i=0;i<groups.size();i++)check(Arrays.equals(repeat.get(i),groups.get(i)));}
        }
        System.out.println("ALPHA24: "+checks+" checks; 1000 layouts, mobs "+minimum+"–"+maximum+", min corridor plants "+corridorMin);
    }
}
