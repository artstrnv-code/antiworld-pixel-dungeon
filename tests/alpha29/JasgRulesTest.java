import com.shatteredpixel.shatteredpixeldungeon.content.JasgRules;
import java.util.*;
public class JasgRulesTest {
    private static int n;
    private static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
    public static void main(String[] args){
        check(JasgRules.fortHP(1)==10);check(JasgRules.fortHP(2)==20);check(JasgRules.fortHP(3)==40);
        check(Arrays.equals(JasgRules.cells(12,12,35,35),new int[]{12+12*35}));
        check(JasgRules.cells(12.5f,12,35,35).length==2);
        check(JasgRules.cells(12.5f,12.5f,35,35).length==4);
        for(int y=2;y<32;y++)for(int x=2;x<32;x++)for(int k=0;k<10;k++)for(int l=0;l<10;l++){
            float xx=x+k*.1f,yy=y+l*.1f;int[] cells=JasgRules.cells(xx,yy,35,35);Set<Integer> set=new HashSet<>();
            check(cells.length>=1&&cells.length<=4);for(int p:cells){check(p>=0&&p<1225);check(set.add(p));}check(set.contains(Math.round(xx)+Math.round(yy)*35));
        }
        for(int i=0;i<=10;i++){check(JasgRules.chill(i)==3+i);check(JasgRules.hits(i)==5+2*i);}
        System.out.println("JASG isolated rule assertions: "+n);
    }
}
