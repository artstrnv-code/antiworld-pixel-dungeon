import com.shatteredpixel.shatteredpixeldungeon.levels.BonusLayout;
import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionRules;
import java.util.*;
public class Alpha21Test {
    static int checks;
    static void yes(boolean value){if(!value)throw new AssertionError("check "+checks);checks++;}
    static void layout(boolean flesh,long seed){
        int[] cells=BonusLayout.create(flesh,seed);int w=BonusLayout.WIDTH,h=BonusLayout.HEIGHT;
        yes(Arrays.equals(cells,BonusLayout.create(flesh,seed)));
        boolean[] seen=new boolean[cells.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(BonusLayout.ENTRY);seen[BonusLayout.ENTRY]=true;
        while(!q.isEmpty()){int p=q.remove();for(int d:new int[]{1,-1,w,-w}){int n=p+d;if(n>=0&&n<cells.length&&!seen[n]&&cells[n]!=BonusLayout.WALL){seen[n]=true;q.add(n);}}}
        yes(seen[BonusLayout.EXIT]);int open=0,sludge=0,bridge=0;
        for(int p=0;p<cells.length;p++){int x=p%w,y=p/w; if(x==0||y==0||x==w-1||y==h-1)yes(cells[p]==BonusLayout.WALL);
            if(cells[p]!=BonusLayout.WALL){open++;yes(seen[p]);}if(cells[p]==BonusLayout.SLUDGE)sludge++;if(cells[p]==BonusLayout.BRIDGE)bridge++;}
        yes(open>500);yes(flesh?sludge==0&&bridge==0:sludge>0&&bridge>0);
    }
    public static void main(String[] args){
        layout(false,1);for(int i=0;i<2000;i++)layout(true,i);
        for(int hp=0;hp<=200;hp++)for(int stacks=0;stacks<=200;stacks++){int d=BonusRegionRules.moralDamage(hp,stacks);yes(d>=0&&d<=stacks&&d<=Math.max(0,hp-1));}
        yes(BonusRegionRules.moralDamage(3,8)==2);yes(BonusRegionRules.moralDamage(1,100)==0);yes(BonusRegionRules.moralDamage(15,4)==4);
        System.out.println("ALPHA21 geometry and nonlethal damage checks: "+checks);
    }
}
