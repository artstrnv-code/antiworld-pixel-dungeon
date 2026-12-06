import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarPath;
import java.util.Arrays;
/** Verify that relative movement can route around walls without assuming unknown cells. */
public class JDollarPathTest {
    public static void main(String[] args){
        boolean[] walk=new boolean[25];Arrays.fill(walk,true);
        for(int y=0;y<4;y++)walk[y*5+2]=false;
        int start=5,goal=9,steps=0;
        while(start!=goal){int next=JDollarPath.next(5,5,walk,start,goal);if(next<0||!walk[next]||++steps>25)throw new AssertionError("detour");start=next;}
        walk[22]=false;
        if(JDollarPath.next(5,5,walk,5,9)!=-1)throw new AssertionError("blocked route");
        if(JDollarPath.next(5,5,walk,5,5)!=-1)throw new AssertionError("already at target");
        // Corridor with a closed door in its only route.
        boolean[] corridor={true, JDollarPath.walkable(true,true,true,false,true), true};
        if(JDollarPath.next(3,1,corridor,0,2)!=1)throw new AssertionError("closed ordinary door");
        corridor[1]=JDollarPath.walkable(true,false,true,false,false);
        if(JDollarPath.next(3,1,corridor,0,2)!=-1)throw new AssertionError("locked or secret door");
        if(!JDollarPath.walkable(true,true,false,false,false))throw new AssertionError("open door/floor");
        if(JDollarPath.walkable(true,true,false,true,false))throw new AssertionError("pit");
        if(JDollarPath.walkable(false,true,true,false,true))throw new AssertionError("outside map");
        if(JDollarPath.walkable(true,false,true,false,true))throw new AssertionError("nonpassable door");
        if(JDollarPath.walkable(true,true,true,false,false))throw new AssertionError("other solid terrain");
        System.out.println("J$ relative path: 10 scenarios passed");
    }
}
