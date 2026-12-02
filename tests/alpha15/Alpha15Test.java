import com.shatteredpixel.shatteredpixeldungeon.levels.CatacombLayout;
import com.shatteredpixel.shatteredpixeldungeon.content.BarberRules;
import java.util.*;
public class Alpha15Test {
    static int checks;
    static void check(boolean value){checks++;if(!value)throw new AssertionError("check "+checks);}
    static boolean walk(int t){return t==CatacombLayout.FLOOR||t==CatacombLayout.DAMP;}
    public static void main(String[] args){
        int w=CatacombLayout.SIZE;
        int shortest=Integer.MAX_VALUE,longest=0;
        for(int seed=0;seed<500;seed++){
            CatacombLayout l=new CatacombLayout(seed),same=new CatacombLayout(seed);
            check(Arrays.equals(l.tiles,same.tiles)&&l.entry==same.entry&&l.exit==same.exit&&l.traps.equals(same.traps));
            check(l.entry!=l.exit&&walk(l.tiles[l.entry])&&walk(l.tiles[l.exit]));
            Set<Integer> traps=new HashSet<>(l.traps),loot=new HashSet<>(l.loot);
            check(traps.size()==l.traps.size()&&loot.size()==l.loot.size()&&Collections.disjoint(traps,loot));
            check(!traps.contains(l.entry)&&!traps.contains(l.exit)&&!loot.contains(l.entry)&&!loot.contains(l.exit));
            int[] dist=new int[l.tiles.length];Arrays.fill(dist,-1);dist[l.entry]=0;ArrayDeque<Integer> q=new ArrayDeque<>();q.add(l.entry);
            while(!q.isEmpty()){int p=q.remove();for(int n:new int[]{p-1,p+1,p-w,p+w})if(n>=0&&n<dist.length&&dist[n]<0&&walk(l.tiles[n])&&!traps.contains(n)){dist[n]=dist[p]+1;q.add(n);}}
            check(dist[l.exit]>0);shortest=Math.min(shortest,dist[l.exit]);longest=Math.max(longest,dist[l.exit]);
            boolean reachable=true,border=true,validTraps=true,validLoot=true;int wood=0,stone=0;
            for(int p=0;p<dist.length;p++){
                if(walk(l.tiles[p])&&!traps.contains(p)&&dist[p]<0)reachable=false;
                if((p<w||p>=dist.length-w||p%w==0||p%w==w-1)&&l.tiles[p]!=CatacombLayout.WALL)border=false;
                if(traps.contains(p)&&!walk(l.tiles[p]))validTraps=false;
                if(loot.contains(p)&&(!walk(l.tiles[p])||dist[p]<0))validLoot=false;
                if(l.tiles[p]==CatacombLayout.WOOD)wood++;if(l.tiles[p]==CatacombLayout.STONE)stone++;
            }
            check(reachable);check(border);check(validTraps);check(validLoot);check(wood+stone>0);check(traps.size()>=47&&traps.size()<=94);
        }
        check(BarberRules.group(1)==1);for(int i=2;i<=5;i++)check(BarberRules.group(i)==2);check(BarberRules.group(6)==3);check(BarberRules.group(100)==3);
        for(int g=1;g<=3;g++){int old=0;for(int turn=0;turn<=60;turn++){int hp=Math.max(0,600-10*turn);int n=BarberRules.dueLines(g,turn,hp,600);check(n>=old&&n<=BarberRules.lineCount(g));old=n;}check(old==BarberRules.lineCount(g));}
        for(int hp=1;hp<600;hp++){check(BarberRules.knifeChance(hp,600)>=BarberRules.knifeChance(hp+1,600));check(BarberRules.invisChance(hp,600)>=BarberRules.invisChance(hp+1,600));check(BarberRules.teleportCooldown(hp,600)<=BarberRules.teleportCooldown(hp+1,600));}
        System.out.println("ALPHA15: "+shortest+".."+longest+" safe cardinal steps across 500 seeds");System.out.println("PASS "+checks+" checks");
    }
}
