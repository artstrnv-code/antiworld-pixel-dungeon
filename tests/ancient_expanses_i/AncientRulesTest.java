import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.challenge.ChallengeShopRules;
import java.util.*;
public class AncientRulesTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static boolean[] reach(AncientSewerLayout l,boolean dry){
        boolean[] seen=new boolean[l.cells.length];ArrayDeque<Integer> q=new ArrayDeque<>();q.add(l.entry);seen[l.entry]=true;
        while(!q.isEmpty()){int c=q.remove();for(int n:new int[]{c-1,c+1,c-l.width,c+l.width})if(n>=0&&n<seen.length&&!seen[n]&&l.cells[n]!=0&&(!dry||l.cells[n]<5)){seen[n]=true;q.add(n);}}
        return seen;
    }
    public static void main(String[] args){
        int layouts=0,shops=0;
        for(int seed=0;seed<2000;seed++)for(boolean arena:new boolean[]{false,true}){
            AncientSewerLayout l=AncientSewerLayout.make(seed,arena);boolean[] seen=reach(l,false),dry=reach(l,true),wall=new boolean[seen.length],access=new boolean[seen.length];int[] counts=new int[9];
            check(dry[l.exit],"dry path to exit");if(arena)check(dry[l.boss],"dry path to boss");
            for(int c=0;c<seen.length;c++){
                int x=c%l.width,y=c/l.width,t=l.cells[c];counts[t]++;
                if(x==0||y==0||x==l.width-1||y==l.height-1)check(t==0,"boundary");
                check(t==0||seen[c],"unreachable open tile");wall[c]=t==0&&x>0&&y>0&&x<l.width-1&&y<l.height-1;
                if(dry[c]&&c!=l.entry&&c!=l.exit&&c!=l.boss){int card=0;for(int n:new int[]{c-1,c+1,c-l.width,c+l.width})if(l.cells[n]>0)card++;access[c]=card>=3;}
            }
            for(int t=5;t<=8;t++)check(counts[t]>0,"missing liquid type");
            ChallengeShopAnnex.Plan p=ChallengeShopAnnex.find(l.width,l.height,wall,access,l.entry);
            check(p!=null,"no shop pocket in ancient layout");check(access[p.access],"shop access");check(Math.max(Math.abs(p.door%l.width-l.entry%l.width),Math.abs(p.door/l.width-l.entry/l.width))>=4,"shop at spawn");
            for(int y=p.y;y<p.y+p.size;y++)for(int x=p.x;x<p.x+p.size;x++)check(wall[x+y*l.width],"shop overwrites floor");
            layouts++;shops++;
        }
        check(ChallengeShopRules.hostility(1)==0,"floor 1");check(ChallengeShopRules.hostility(25)==1,"floor 25");check(ChallengeShopRules.hostility(40)==1,"floor 40");check(Math.abs(ChallengeShopRules.hostility(2)-.022)<.0001,"floor 2");check(Math.abs(ChallengeShopRules.hostility(3)-.045)<.001,"floor 3");
        int rolls=0;for(int d=1;d<=40;d++){check(ChallengeShopRules.hostility(d)>=ChallengeShopRules.hostility(d-1),"monotonic");for(int i=0;i<10000;i++){double r=i/10000.0;check(ChallengeShopRules.hostile(d,r)==(r<ChallengeShopRules.hostility(d)),"roll");rolls++;}}
        int w=35,h=35,center=17+17*w,rays=0;boolean[] solid=new boolean[w*h];
        check(AncientGeometry.neighbors8(w,h,center).length==8,"8 neighbors");check(AncientGeometry.neighbors8(w,h,1+w).length==3,"edge neighbors");
        for(int t=0;t<w*h;t++){if(t==center)continue;int[] ray=AncientGeometry.ray(w,h,solid,center,t,8);check(ray.length==8,"range");check(Arrays.stream(ray).distinct().count()==ray.length,"duplicate cell");int dx=t%w-17,dy=t/w-17;if(Math.max(Math.abs(dx),Math.abs(dy))<=8){boolean found=false;for(int c:ray)if(c==t)found=true;check(found,"missed target");}solid[ray[0]]=true;check(AncientGeometry.ray(w,h,solid,center,t,8).length==0,"wall stop");solid[ray[0]]=false;rays++;}
        System.out.println("PASS layouts="+layouts+" shop_plans="+shops+" merchant_rolls="+rolls+" slash_directions="+rays+" flood_geometry=2");
    }
}
