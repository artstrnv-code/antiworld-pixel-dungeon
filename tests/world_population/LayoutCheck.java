import java.util.Random;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
public class LayoutCheck {
 public static void main(String[] args){int count=0;for(int seed=0;seed<1000;seed++){
   Random r=new Random(seed);RegionalBuilder.Layout l=DungeonStructureBuilder.build(RegionalBuilder.Profile.TEARS,r::nextInt);
   for(RegionalBuilder.Chamber h:l.rooms){int openings=0;for(int y=h.y-1;y<=h.y+h.h;y++)for(int x=h.x-1;x<=h.x+h.w;x++){
     if(x!=h.x-1&&x!=h.x+h.w&&y!=h.y-1&&y!=h.y+h.h)continue;
     int c=l.cell(x,y);if(l.open[c]){if(!l.doors.contains(c))throw new AssertionError("unsealed house boundary seed="+seed);openings++;}
   }if(openings!=1)throw new AssertionError("house doors="+openings+" seed="+seed);count++;}
   l=DungeonStructureBuilder.build(RegionalBuilder.Profile.SAUCER,r::nextInt);boolean inside=false;
   for(RegionalBuilder.Chamber h:l.rooms)if(l.entry%l.width>=h.x&&l.entry%l.width<h.x+h.w&&l.entry/l.width>=h.y&&l.entry/l.width<h.y+h.h)inside=true;
   if(!inside||!l.open[l.entry]||!l.connected())throw new AssertionError("saucer entry seed="+seed);count++;
 }System.out.println("House perimeters and saucer entry: "+count+" checks passed");}
}
