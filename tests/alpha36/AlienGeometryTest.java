import com.shatteredpixel.shatteredpixeldungeon.content.AlienGeometry;
import java.util.*;
public class AlienGeometryTest {
    public static void main(String[] args){int tests=0,w=35,h=35;for(int y=2;y<h-2;y++)for(int x=2;x<w-2;x++){int p=x+y*w;int[] footprint=AlienGeometry.square(p,2,w,h);if(footprint.length!=25||Arrays.stream(footprint).distinct().count()!=25)throw new AssertionError();tests++;
        for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++)if(dx!=0||dy!=0){int[] beam=AlienGeometry.beam(p,dx,dy,2,1,w,h,i->false);for(int cell:beam)if(cell<0||cell>=w*h||Arrays.stream(footprint).anyMatch(c->c==cell))throw new AssertionError();tests++;}}
        int p=17+17*w;int[] ray=AlienGeometry.beam(p,1,0,2,1,w,h,i->false);if(ray.length!=3*14)throw new AssertionError(ray.length);int[] blocked=AlienGeometry.beam(p,1,0,2,1,w,h,i->i%w==22);if(blocked.length!=6)throw new AssertionError(blocked.length);System.out.println("Alien geometry checks: "+(tests+2));}
}
