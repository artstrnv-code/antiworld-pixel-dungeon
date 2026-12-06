import com.shatteredpixel.shatteredpixeldungeon.content.AlienGeometry;
import com.shatteredpixel.shatteredpixeldungeon.content.AlienGuardianProtocol;
import java.util.*;
public class AlienRebalanceTest {
    private static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args){
        final int w=35,h=35;int checks=0;
        // Every exterior target around representative centers, plus every tile adjacent to every legal body.
        for(int cy=3;cy<=31;cy++)for(int cx=3;cx<=31;cx++){
            int center=cy*w+cx;
            for(int y=Math.max(1,cy-3);y<=Math.min(h-2,cy+3);y++)for(int x=Math.max(1,cx-3);x<=Math.min(w-2,cx+3);x++){
                if(Math.max(Math.abs(x-cx),Math.abs(y-cy))!=3)continue;
                int target=x+y*w;
                int[] cells=AlienGeometry.aimedBeam(center,x-cx,y-cy,2,1,w,h,p->false);
                check(Arrays.stream(cells).anyMatch(p->p==target),"adjacent miss "+center+" -> "+target);
                check(Arrays.stream(cells).distinct().count()==cells.length,"duplicate tile");
                for(int p:cells)check(Math.max(Math.abs(p%w-cx),Math.abs(p/w-cy))>2,"body hit");
                checks++;
            }
        }
        for(int center:new int[]{3+3*w,17+17*w,31+31*w,3+31*w,31+3*w}){
            int cx=center%w,cy=center/w;
            for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){
                if(Math.max(Math.abs(x-cx),Math.abs(y-cy))<=2)continue;
                int target=x+y*w;int[] cells=AlienGeometry.aimedBeam(center,x-cx,y-cy,2,1,w,h,p->false);
                check(Arrays.stream(cells).anyMatch(p->p==target),"aimed miss "+center+" -> "+target);checks++;
            }
        }
        int c=17+17*w;int[] beam=AlienGeometry.aimedBeam(c,4,0,2,1,w,h,p->false);
        check(beam.length==42,"three lanes");
        check(AlienGeometry.aimedBeam(c,4,0,2,1,w,h,p->p%w==22).length==6,"wall blocks lanes");
        check(AlienGuardianProtocol.HEALTH==750,"HP");
        check(AlienGuardianProtocol.healthFloor(false,false)==100,"phase one floor");
        check(AlienGuardianProtocol.healthFloor(true,false)==100,"transition guard");
        check(AlienGuardianProtocol.healthFloor(true,true)==0,"phase two vulnerable");
        check(AlienGuardianProtocol.logCount()==5,"all five supplied nonempty lines");
        System.out.println("Arbitrary angle checks: "+checks+"; 7 additional checks passed.");
    }
}
