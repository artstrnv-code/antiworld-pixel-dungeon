import com.shatteredpixel.shatteredpixeldungeon.challenge.ChallengeRules;
import com.shatteredpixel.shatteredpixeldungeon.levels.ChestDependencyGenerator;
import java.util.Random;

public class ChallengeOverhaulTest {
    static void check(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        int[] types=new int[3];
        for(int i=0;i<100;i++)types[ChestDependencyGenerator.type(i,true)]++;
        check(types[0]==40&&types[1]==35&&types[2]==25,"distribution");
        Random rng=new Random(0x7e19fa21L);
        int plans=0,locks=0;
        for(int n=0;n<=150;n++)for(int k=0;k<50;k++){
            int[] rolls=new int[n];for(int i=0;i<n;i++)rolls[i]=rng.nextInt(100);
            int[] links=ChestDependencyGenerator.predecessors(rolls);
            int[][] keys=new int[n][3];
            for(int i=0;i<n;i++)if(links[i]>=0){check(links[i]<i,"cycle");keys[links[i]][ChestDependencyGenerator.type(rolls[i],true)]++;locks++;}
            int[] owned=new int[3];
            for(int i=0;i<n;i++){
                int type=ChestDependencyGenerator.type(rolls[i],links[i]>=0);
                if(type!=0){check(owned[type]>0,"unreachable key");owned[type]--;}
                for(int j=1;j<=2;j++)owned[j]+=keys[i][j];
            }
            check(owned[1]==0&&owned[2]==0,"extra key");plans++;
        }
        check(ChallengeRules.fraud(0)&&!ChallengeRules.fraud(1),"fraud 50/50");
        int transitions=0;
        for(int seed=-50;seed<50;seed++)for(int count=2;count<=32;count++)for(int turn=0;turn<100;turn++){
            int a=ChallengeRules.appearanceIndex(seed,turn,count),b=ChallengeRules.appearanceIndex(seed,turn+1,count);
            check(a>=0&&a<count&&b>=0&&b<count&&a!=b,"appearance transition");transitions++;
        }
        for(int turn=0;turn<1000;turn++){
            int expiry=ChallengeRules.revealUntil(turn);
            check(ChallengeRules.revealed(turn+1,expiry)&&!ChallengeRules.revealed(turn+2,expiry),"one turn reveal after reading");
        }
        System.out.println("PASS chest plans="+plans+", locks="+locks+", appearance transitions="+transitions+", reveal checks=1000, fraud=2/2");
    }
}
