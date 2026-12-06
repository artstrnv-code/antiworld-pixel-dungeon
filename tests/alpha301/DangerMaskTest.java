import com.shatteredpixel.shatteredpixeldungeon.actors.hero.DangerMask;
import com.watabou.utils.PathFinder;
import java.util.Arrays;

/** No graphical or game dependencies: exercises the original SPD pathfinder. */
public class DangerMaskTest {
    static final int W=11,H=9;
    static int checks;
    static int p(int x,int y){return y*W+x;}
    static boolean[] board(){boolean[] b=new boolean[W*H];for(int y=1;y<H-1;y++)for(int x=1;x<W-1;x++)b[p(x,y)]=true;return b;}
    static void check(boolean ok,String name){checks++;if(!ok)throw new AssertionError(name);}
    static PathFinder.Path route(int from,int to,boolean[] board,DangerMask m){return PathFinder.find(from,to,m.apply(board));}
    public static void main(String[] args){
        PathFinder.setMapSize(W,H);
        int start=p(1,4),goal=p(9,4),plant=p(5,4),enemy=p(6,4);
        boolean[] base=board(),copy=base.clone();
        DangerMask m=new DangerMask(W,H,goal);m.mark(plant);m.enemy(enemy);
        PathFinder.Path path=route(start,goal,base,m);
        check(path!=null,"detour exists");check(path.getLast()==goal,"arrives");
        check(!path.contains(plant),"avoids plant");
        for(int y=3;y<=5;y++)for(int x=5;x<=7;x++)check(!path.contains(p(x,y)),"avoids enemy halo");
        check(Arrays.equals(base,copy),"does not mutate original");
        boolean[] corridor=new boolean[W*H];for(int x=1;x<W-1;x++)corridor[p(x,4)]=true;
        DangerMask block=new DangerMask(W,H,goal);block.mark(plant);
        check(route(start,goal,corridor,block)==null,"no unsafe fallback");
        DangerMask deliberate=new DangerMask(W,H,plant);deliberate.mark(plant);
        check(route(start,plant,corridor,deliberate).getLast()==plant,"explicit plant click");
        deliberate.mark(p(3,4));check(route(start,plant,corridor,deliberate)==null,"another threat remains blocked");
        DangerMask approach=new DangerMask(W,H,enemy);approach.enemy(enemy);boolean[] occupied=base.clone();occupied[enemy]=false;
        check(route(start,enemy,occupied,approach).getLast()==enemy,"explicit enemy approach");
        DangerMask adjacent=new DangerMask(W,H,p(5,4));adjacent.enemy(enemy);
        check(route(start,p(5,4),base,adjacent)!=null,"explicit adjacent goal");
        DangerMask escape=new DangerMask(W,H,goal);escape.mark(start);
        check(route(start,goal,base,escape)!=null,"escape from danger");
        DangerMask before=new DangerMask(W,H,goal);PathFinder.Path old=route(start,goal,base,before);int next=old.getFirst();
        DangerMask after=new DangerMask(W,H,goal);after.mark(next);
        check(route(start,goal,base,after).getFirst()!=next,"replan after threat changes");
        DangerMask blast=new DangerMask(W,H,goal);blast.radius(p(0,4),1);boolean[] filtered=blast.apply(base);
        check(!filtered[p(1,4)]&&filtered[p(9,3)],"radius does not wrap across map edges");
        check(!filtered[p(0,4)],"existing walls stay blocked");
        DangerMask noDanger=new DangerMask(W,H,goal);check(route(start,goal,base,noDanger).equals(PathFinder.find(start,goal,base)),"native route unchanged without hazards");
        // Exhaustively compare random masks to a reference BFS over the same eight-neighbor grid.
        java.util.Random r=new java.util.Random(301);
        for(int n=0;n<1000;n++){
            boolean[] cells=board();DangerMask random=new DangerMask(W,H,goal);
            for(int i=0;i<cells.length;i++)if(cells[i]&&r.nextInt(5)==0)random.mark(i);
            boolean[] pass=random.apply(cells);PathFinder.Path found=PathFinder.find(start,goal,pass);
            int[] dist=new int[W*H];Arrays.fill(dist,-1);java.util.ArrayDeque<Integer> queue=new java.util.ArrayDeque<>();queue.add(start);dist[start]=0;
            while(!queue.isEmpty()){
                int a=queue.remove();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
                    if(dx==0&&dy==0)continue;int x=a%W+dx,y=a/W+dy;if(x<0||x>=W||y<0||y>=H)continue;
                    int b=p(x,y);if(dist[b]<0&&(b==goal||pass[b])){dist[b]=dist[a]+1;queue.add(b);}
                }
            }
            check((found==null)==(dist[goal]<0),"reachability");
            if(found!=null){check(found.size()==dist[goal],"shortest safe route");for(int cell:found)check(cell==goal||pass[cell],"safe cell");}
        }
        System.out.println("DangerMaskTest: "+checks+" checks passed");
    }
}
