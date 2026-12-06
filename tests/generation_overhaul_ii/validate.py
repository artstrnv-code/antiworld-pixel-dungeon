"""Run geometry and painted-floor validator checks without Gradle/libGDX.
The geometry, Terrain flags and DungeonValidator are production sources; only the
Level/Heap/Item/Key API is stubbed. Requires JDK 17+ and Python 3.
"""
from pathlib import Path
import subprocess, tempfile
root=Path(__file__).resolve().parents[2]
base=root/'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
pkg='com.shatteredpixel.shatteredpixeldungeon'
with tempfile.TemporaryDirectory() as d:
    d=Path(d); sources=[]
    def write(rel,code):
        f=d/rel; f.parent.mkdir(parents=True,exist_ok=True); f.write_text(code); sources.append(str(f))
    write('Dungeon.java',f'package {pkg}; public class Dungeon {{ public static int depth=23,branch=7; }}')
    write('items/Item.java',f'package {pkg}.items; public class Item {{ public int quantity(){{return 1;}} }}')
    write('items/Heap.java',f'package {pkg}.items; public class Heap {{ public enum Type{{CHEST,HEAP}} public Type type=Type.CHEST; public java.util.List<Item> items=new java.util.ArrayList<>(); }}')
    write('items/keys/IronKey.java',f'package {pkg}.items.keys; public class IronKey extends {pkg}.items.Item {{ public int depth,branch; public IronKey(int d,int b){{depth=d;branch=b;}} public boolean belongsTo(int d,int b){{return depth==d&&branch==b;}} }}')
    write('levels/Level.java',f'package {pkg}.levels; public class Level {{public final int[] map; private final int w; public final java.util.Map<Integer,{pkg}.items.Heap> heaps=new java.util.HashMap<>(); public final java.util.Map<Integer,Class<? extends {pkg}.items.Item>> regionalSupplyTypes=new java.util.HashMap<>(); public Level(int w,int h){{this.w=w;map=new int[w*h];}} public int width(){{return w;}} public int length(){{return map.length;}} }}')
    write('ValidatorCheck.java', '''import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.builders.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.*;
import java.util.*;
class ValidatorCheck {
  static int checks=0;
  static void expectReject(Runnable r){try{r.run();}catch(IllegalStateException expected){checks++;return;}throw new AssertionError("invalid level accepted");}
  static void verify(RegionalBuilder.Layout a){
    Level l=new Level(a.width,a.height);Arrays.fill(l.map,Terrain.WALL);
    for(int c=0;c<a.open.length;c++)if(a.open[c])l.map[c]=Terrain.EMPTY;
    for(int c:a.doors)l.map[c]=Terrain.DOOR;
    l.map[a.entry]=Terrain.ENTRANCE;l.map[a.exit]=Terrain.EXIT;
    l.map[a.required.get(1).door]=Terrain.LOCKED_DOOR;l.map[a.required.get(2).door]=Terrain.SECRET_DOOR;
    int supply=-1;for(int c=0;c<a.open.length;c++)if(a.open[c]&&!a.protectedCell(c)){supply=c;break;}
    if(supply<0)throw new AssertionError("supply cell");final int keyCell=supply;
    Heap h=new Heap();IronKey key=new IronKey(23,7);h.items.add(key);l.heaps.put(keyCell,h);l.regionalSupplyTypes.put(keyCell,IronKey.class);a.supplyCells.add(keyCell);
    DungeonValidator.requireSupplies(l,a);checks++;
    key.branch=8;expectReject(()->DungeonValidator.requireSupplies(l,a));key.branch=7;
    h.items.clear();h.items.add(new Item());expectReject(()->DungeonValidator.requireSupplies(l,a));h.items.clear();h.items.add(key);
    l.heaps.remove(keyCell);expectReject(()->DungeonValidator.requireSupplies(l,a));l.heaps.put(keyCell,h);
    h.type=Heap.Type.HEAP;expectReject(()->DungeonValidator.requireSupplies(l,a));h.type=Heap.Type.CHEST;
    l.map[a.exit]=Terrain.WALL;expectReject(()->DungeonValidator.requireSupplies(l,a));l.map[a.exit]=Terrain.EXIT;
    l.map[a.required.get(0).door]=Terrain.LOCKED_DOOR;expectReject(()->DungeonValidator.requireSupplies(l,a));
  }
  public static void main(String[] args){
    for(var p:RegionalBuilder.Profile.values())for(int s=0;s<40;s++){Random r=new Random(s);verify(DungeonStructureBuilder.build(p,r::nextInt));}
    for(boolean spiral:new boolean[]{false,true})for(int s=0;s<40;s++){Random r=new Random(s);verify(DungeonStructureBuilder.reactor(r::nextInt,spiral));}
    System.out.println("Painted validator (stub Level/items): "+checks+" checks passed");
  }
}''')
    production=[base/'levels/builders'/f'{n}.java' for n in ('RegionalBuilder','ReactorBuilder','DungeonStructureBuilder')]+[base/'levels/Terrain.java',base/'levels/DungeonValidator.java']
    classes=d/'classes';classes.mkdir()
    subprocess.run(['javac','--release','17','-d',str(classes),*map(str,production),*sources,str(Path(__file__).with_name('StructureCheck.java'))],check=True)
    subprocess.run(['java','-Xmx512m','-cp',str(classes),'StructureCheck'],check=True)
    subprocess.run(['java','-Xmx512m','-cp',str(classes),'ValidatorCheck'],check=True)
