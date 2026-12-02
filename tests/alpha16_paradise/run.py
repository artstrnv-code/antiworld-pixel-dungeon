"""Headless regression: compile the actual ParadiseNPC against minimal engine fixtures.
The fixtures model render-thread scheduling, not libGDX rendering.
"""
from pathlib import Path
import tempfile
import subprocess

root = Path(__file__).resolve().parents[2]
base = root / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
pkg = 'com.shatteredpixel.shatteredpixeldungeon'
# Check both explicit hero attack entry points precede weapon/animation logic.
hero = (base / 'actors/hero/Hero.java').read_text()
assert hero.index('if (enemy instanceof ParadiseNPC) return false;') < hero.index('if(!TaintedRogueAPI.canAttack(this))return false;')
attack = hero.split('private boolean actAttack( HeroAction.Attack action ) {', 1)[1]
assert attack.index('if (action.target instanceof ParadiseNPC)') < attack.index('attackTarget = action.target;')
fixtures = {
    pkg+'.Dungeon': f'import {pkg}.actors.Char; import {pkg}.levels.Level; public class Dungeon {{ public static Char hero; public static Level level; }}',
    pkg+'.actors.Char': 'public class Char { public int pos; public boolean alive=true; public boolean isAlive(){return alive;} }',
    pkg+'.actors.mobs.npcs.NPC': f'''import {pkg}.actors.Char; import com.watabou.utils.Bundle; import java.util.*;
public class NPC extends Char {{ public Class<?> spriteClass; public enum Property{{IMMOVABLE}}; public Set<Property> properties=new HashSet<>(); protected boolean[] fieldOfView; protected static final int TICK=1; public boolean isInvulnerable(Class effect){{return false;}} public void damage(int n,Object src){{alive=false;}} public void die(Object src){{alive=false;}} public boolean heroShouldInteract(){{return false;}} public boolean interact(Char c){{return false;}} protected boolean act(){{return false;}} protected void spend(int n){{}} protected boolean getCloser(int dst){{return false;}} protected boolean moveSprite(int old,int pos){{return true;}} public String description(){{return "description";}} public void storeInBundle(Bundle b){{}} public void restoreFromBundle(Bundle b){{}} }}''',
    pkg+'.levels.Level': f'import java.util.*; import {pkg}.actors.Char; public class Level {{public Set<Char> mobs=new HashSet<>();}}',
    pkg+'.levels.ParadiseLevel': f'import {pkg}.actors.mobs.npcs.ParadiseNPC; public class ParadiseLevel extends Level {{public boolean finished; public int wishCalls; public boolean tourFinished(){{return finished;}} public void wishes(){{wishCalls++;}} public int length(){{return 9;}} public int guideStep(ParadiseNPC.Guide g){{return -1;}}}}',
    pkg+'.sprites.ParadiseSprite': 'public class ParadiseSprite {'+''.join('public static class '+n+' extends ParadiseSprite {}' for n in ['Blue','Red','Yellow','Worker','Desk','Column','Throne'])+'}',
    pkg+'.actors.hero.HeroClass': 'public enum HeroClass { WARRIOR; public String title(){return name();}}',
    pkg+'.messages.Messages': 'public class Messages {public static String get(Object o,String key,Object...args){return key;}}',
    pkg+'.scenes.GameScene': f'import {pkg}.windows.WndInfoMob; public class GameScene {{public static int shown; public static void show(WndInfoMob w){{shown++;}}}}',
    pkg+'.windows.WndInfoMob': f'import {pkg}.actors.mobs.npcs.NPC; import com.watabou.noosa.Game; public class WndInfoMob {{public WndInfoMob(NPC n){{if(!Game.rendering)throw new AssertionError("window created outside render thread");}}}}',
    'com.watabou.noosa.Game': 'import java.util.*; public class Game {public static boolean rendering; public static Queue<Runnable> queue=new ArrayDeque<>(); public static void runOnRenderThread(Runnable r){queue.add(r);} public static void flush(){rendering=true;while(!queue.isEmpty())queue.remove().run();rendering=false;}}',
    'com.watabou.utils.Bundle': 'public class Bundle {public void put(String k,String v){} public String getString(String k){return "";}}',
}
main = f'''import {pkg}.Dungeon; import {pkg}.actors.Char; import {pkg}.levels.*; import {pkg}.actors.mobs.npcs.ParadiseNPC; import {pkg}.scenes.GameScene; import com.watabou.noosa.Game;
public class Regression {{
 static int checks; static void check(boolean ok){{checks++;if(!ok)throw new AssertionError("check "+checks);}}
 public static void main(String[] args){{
  Char hero=new Char(), other=new Char(); Dungeon.hero=hero; ParadiseLevel level=new ParadiseLevel();Dungeon.level=level;
  ParadiseNPC[] npcs={{new ParadiseNPC.Guide(),new ParadiseNPC.Blue(),new ParadiseNPC.Red(),new ParadiseNPC.Yellow(),new ParadiseNPC.Worker(),new ParadiseNPC.Desk(),new ParadiseNPC.Column(),new ParadiseNPC.Throne()}};
  for(ParadiseNPC n:npcs){{
   level.mobs.add(n);check(n.heroShouldInteract());check(n.isInvulnerable(Char.class));n.damage(100,hero);n.die(hero);check(n.isAlive());
   int before=GameScene.shown;check(n.interact(hero));check(GameScene.shown==before);Game.flush();check(GameScene.shown==before+1);
   n.interact(other);n.interact(null);Game.flush();check(GameScene.shown==before+1);
   n.interact(hero);Dungeon.level=new Level();Game.flush();check(GameScene.shown==before+1);Dungeon.level=level;
   n.interact(hero);level.mobs.remove(n);Game.flush();check(GameScene.shown==before+1);level.mobs.add(n);
   n.interact(hero);hero.alive=false;Game.flush();check(GameScene.shown==before+1);hero.alive=true;
  }}
  level.finished=true;ParadiseNPC guide=npcs[0];int before=GameScene.shown;guide.interact(other);check(level.wishCalls==0);guide.interact(hero);Game.flush();check(level.wishCalls==1);check(GameScene.shown==before);
  System.out.println("PASS "+checks+" NPC checks; 2 hero attack source checks");
 }}
}}'''
with tempfile.TemporaryDirectory() as d:
    temp = Path(d)
    for name, body in fixtures.items():
        package, cls = name.rsplit('.',1)
        path = temp / (name.replace('.', '/') + '.java')
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text('package '+package+';\n'+body)
    path = temp / (pkg.replace('.', '/') + '/actors/mobs/npcs/ParadiseNPC.java')
    path.write_text((base / 'actors/mobs/npcs/ParadiseNPC.java').read_text())
    (temp/'Regression.java').write_text(main)
    subprocess.run(['javac','-d',str(temp/'classes'),*map(str,temp.rglob('*.java'))],check=True)
    subprocess.run(['java','-cp',str(temp/'classes'),'Regression'],check=True)
