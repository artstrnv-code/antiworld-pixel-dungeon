import com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules;
import java.util.HashSet;
public class MirrorRulesTest {
    public static void main(String[] args){
        int count=0;
        for(int f=0;f<6;f++){
            HashSet<Integer> next=new HashSet<>();
            for(int d=0;d<5;d++){int n=MirrorRules.nextForm(f,d);if(n==f||n<0||n>=6||!next.add(n))throw new AssertionError("invalid form");count++;}
        }
        for(int d=21;d<=25;d++){if(MirrorRules.localDepth(d)!=d-20)throw new AssertionError("bad floor");count++;}
        try{MirrorRules.nextForm(6,0);throw new AssertionError("invalid form accepted");}catch(IllegalArgumentException expected){count++;}
        try{MirrorRules.localDepth(26);throw new AssertionError("invalid floor accepted");}catch(IllegalArgumentException expected){count++;}
        System.out.println("PASS MirrorRules: "+count+" checks");
    }
}
