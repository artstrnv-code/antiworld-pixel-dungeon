"""Exercise the production spray method against a minimal deterministic combat fixture.
Run from the project root: python tests/alpha23/test_spray.py
This tests ordering, targeting and subclass dispatch, not the game engine.
"""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess

base = Path(__file__).resolve().parents[2]
src = base / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
text = (src / 'items/SporeBag.java').read_text(encoding='utf-8')
method = text[text.index('    private void spray('):text.rfind('}')]
fixture = '''
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MyceliumRules;
public class SprayFixture {
    static final String TOXIC="TOXIC", PARALYTIC="PARALYTIC", CORROSIVE="CORROSIVE";
    static int checks, units, seeds, toxic, paralytic, corrosive, spawned;
    static void check(boolean b) { checks++; if (!b) throw new AssertionError(checks); }
    static class Level {
        boolean[] solid = new boolean[25];
        int length(){return 25;}
        int distance(int a,int b){return Math.max(Math.abs(a/5-b/5),Math.abs(a%5-b%5));}
    }
    static class Dungeon { static Level level = new Level(); }
    static class Char {
        enum Alignment { ENEMY, ALLY, NEUTRAL }
        Alignment alignment=Alignment.ENEMY;
        int HP=20,HT=20,hits; boolean infected;
        boolean isAlive(){return HP>0;}
        Object buff(Class<?> c){return infected ? this : null;}
        void damage(int n,Object source){check(infected);hits++; HP-=n; if(HP<=0) units+=700;}
    }
    static class FungalMob extends Char {FungalMob(){alignment=Alignment.ALLY;}}
    static class Hero extends Char {
        int lvl=20,turns; boolean mother; Sprite sprite=new Sprite();
        Hero(){alignment=Alignment.ALLY;}
        void spendAndNext(float t){turns+=(int)t;}
    }
    static class Sprite {void operate(int c){}}
    static class Actor {static Char[] cells=new Char[25]; static Char findChar(int p){return cells[p];}}
    static class Spores {}
    static class Buff {static void affect(Char c,Class<?> k){c.infected=true;}}
    static class Ballistica {
        static final int STOP_TARGET=1,STOP_SOLID=2; Integer collisionPos;
        Ballistica(int from,int to,int mode){collisionPos=Dungeon.level.solid[to]?from:to;}
    }
    static class Blob {
        static Blob seed(int p,int n,Class<?> k){
            if(k==SporeCloud.class) seeds++;
            if(k==ToxicGas.class) toxic++;
            if(k==ParalyticGas.class) paralytic++;
            if(k==CorrosiveGas.class){corrosive++;return new CorrosiveGas();}
            return new Blob();
        }
    }
    static class SporeCloud extends Blob {} static class ToxicGas extends Blob {}
    static class ParalyticGas extends Blob {} static class CorrosiveGas extends Blob {Blob setStrength(int n){check(n==3);return this;}}
    static class GameScene {static void add(Blob b){}}
    static class TaintedHuntressAPI {
        static int sporeDamage(){return MyceliumRules.sporeDamage(units);}
        static boolean mother(Hero h){return h.mother;}
        static void spawn(int p,int k){spawned++;}
    }
    static void reset(){Dungeon.level=new Level();Actor.cells=new Char[25];units=seeds=toxic=paralytic=corrosive=spawned=0;}
    public static void main(String[] args){
        SprayFixture f=new SprayFixture();
        for(String mode:new String[]{"SPRAY",TOXIC,PARALYTIC,CORROSIVE}){
            reset();Hero hero=new Hero();Char first=new Char(),second=new Char(),neutral=new Char(),blocked=new Char(),distant=new Char();
            first.HP=1;second.infected=true;neutral.alignment=Char.Alignment.NEUTRAL;
            Actor.cells[6]=first;Actor.cells[7]=second;Actor.cells[8]=neutral;Actor.cells[11]=hero;Actor.cells[13]=blocked;Actor.cells[24]=distant;Dungeon.level.solid[13]=true;
            f.spray(hero,12,mode);
            check(first.HP==0&&first.infected&&first.hits==1);
            check(second.HP==19&&second.hits==1); // no mid-cast scaling when first target dies
            check(hero.HP==20&&neutral.HP==20&&blocked.HP==20&&distant.HP==20);
            check(hero.turns==1&&seeds==8);
            check(toxic==(mode.equals(TOXIC)?8:0));check(paralytic==(mode.equals(PARALYTIC)?8:0));check(corrosive==(mode.equals(CORROSIVE)?8:0));
        }
        reset();Hero h=new Hero();h.mother=true;units=2100;
        FungalMob fungus=new FungalMob();fungus.HP=10;Actor.cells[6]=fungus;
        Char enemy=new Char();Actor.cells[7]=enemy;f.spray(h,12,"SPRAY");
        check(fungus.HP==15&&fungus.hits==0&&!fungus.infected);
        check(enemy.HP==16&&enemy.infected&&enemy.hits==1);
        check(spawned==1&&h.turns==1);
        System.out.println("Spray fixture: "+checks+" checks passed");
    }
'''+method+'\n}'
with TemporaryDirectory() as d:
    d=Path(d)
    (d/'SprayFixture.java').write_text(fixture,encoding='utf-8')
    subprocess.run(['javac','-encoding','UTF-8','-d',str(d),str(d/'SprayFixture.java'),str(src/'actors/hero/MyceliumRules.java')],check=True)
    subprocess.run(['java','-cp',str(d),'SprayFixture'],check=True)
