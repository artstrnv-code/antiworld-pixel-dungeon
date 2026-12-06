package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GnomeSprites;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.PrismShard;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.watabou.utils.Random;
/** Gnomes reuse native movement and combat; optics are non-enemy immovable actors. */
public final class GnomeMobs {
 private GnomeMobs(){}
 public static class Scurrying extends Gnome {
  private int flee;
  {spriteClass=GnomeSprites.Scurrying.class;HP=HT=24;low=5;high=10;EXP=7;}
  @Override public void damage(int n,Object src){super.damage(n,src);if(n>0&&isAlive())flee=4;}
  @Override protected boolean act(){if(++turns%4==0)HP=Math.min(HT,HP+1);if(flee>0&&paralysed==0){flee--;int p=retreatCell();if(p!=pos)return fleeTo(p,.5f);}return super.act();}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("flee",flee);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);flee=b.getInt("flee");}
 }
 public static class Fat extends Gnome {
  {spriteClass=GnomeSprites.Fat.class;HP=HT=95;low=2;high=6;EXP=10;}
  @Override protected boolean act(){HP=Math.min(HT,HP+3);return super.act();}
 }
 private static abstract class Gnome extends DinosaurMob {
 protected int retreatCell(){
  if(Dungeon.hero==null||rooted)return pos;Level l=Dungeon.level;int old=pos,best=old;int distance=l.distance(old,Dungeon.hero.pos);
  for(int off:PathFinder.NEIGHBOURS8){int p=old+off;if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&Actor.findChar(p)==null&&l.distance(p,Dungeon.hero.pos)>distance){best=p;distance=l.distance(p,Dungeon.hero.pos);}}
  return best;
 }
 protected boolean fleeTo(int p,float time){int old=pos;move(p);spend(time);return moveSprite(old,p);}
 protected void updateFov(){if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);}
 }
 public static class Tamer extends Gnome {
  private int batId=-1;private boolean paired;
  {spriteClass=GnomeSprites.Tamer.class;HP=HT=38;low=0;high=0;EXP=9;}
  public void pair(Bat bat){batId=bat.id();paired=true;}
  private Bat bat(){Actor a=Actor.findById(batId);return a instanceof Bat&&((Bat)a).isAlive()&&Dungeon.level.mobs.contains(a)?(Bat)a:null;}
  @Override protected boolean act(){
   if(paralysed>0)return super.act();updateFov();Bat b=bat();
   if(!paired){Bat fresh=new Bat();if(DinosaurMob.spawnNear(Dungeon.level,pos,fresh,true)>=0){pair(fresh);b=fresh;}}
   if(b==null){int best=999;for(Mob m:Dungeon.level.mobs)if(m instanceof Bat&&m.isAlive()&&!claimed(m.id(),this)){int d=Dungeon.level.distance(pos,m.pos);if(d<best){best=d;b=(Bat)m;}}if(b!=null){if(best<=2)pair(b);else return stepToward(b.pos);}}
   else if(b.HP<b.HT&&Dungeon.level.distance(pos,b.pos)<=6&&++turns%2==0){b.HP=Math.min(b.HT,b.HP+5);spend(TICK);return true;}
   if(b!=null&&Dungeon.hero!=null&&fieldOfView[Dungeon.hero.pos])b.aggro(Dungeon.hero);
   if(Dungeon.hero!=null&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=6){int p=retreatCell();if(p!=pos)return fleeTo(p,TICK);}
   if(b!=null&&Dungeon.level.distance(pos,b.pos)>5)return stepToward(b.pos);
   spend(TICK);return true;
  }
  private static boolean claimed(int id,Tamer self){for(Mob m:Dungeon.level.mobs)if(m instanceof Tamer&&m!=self&&((Tamer)m).batId==id&&m.isAlive())return true;return false;}
  @Override protected boolean canAttack(Char enemy){return false;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("bat",batId);b.put("paired",paired);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);batId=b.getInt("bat");paired=b.getBoolean("paired");}
 }
 public static class Optic extends Mob {
  public boolean prism,ghost;public double normal;public int life;
  {spriteClass=GnomeSprites.Optic.class;HP=HT=1;alignment=Alignment.NEUTRAL;state=PASSIVE;EXP=0;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
  @Override protected boolean act(){if(life>0&&--life==0){destroy();if(sprite!=null)sprite.killAndErase();return true;}spend(TICK);return true;}
  @Override public boolean isInvulnerable(Class effect){return true;}
  @Override public void damage(int n,Object src){}
  @Override public boolean reset(){return true;}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("prism",prism);b.put("ghost",ghost);b.put("normal",(float)normal);b.put("life",life);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);prism=b.getBoolean("prism");ghost=b.getBoolean("ghost");normal=b.getFloat("normal");life=b.getInt("life");}
 }
 public static class Wizard extends Gnome {
  private boolean started,pending,disintegrate;private float shotAngle;private int cooldown;
  {spriteClass=GnomeSprites.Wizard.class;HP=HT=525;low=14;high=22;EXP=25;maxLvl=30;defenseSkill=26;accuracy=26;properties.add(Property.BOSS);}
  public void upgradeForAlpha14(){if(HT!=525){HP=Math.max(1,Math.round(HP*525f/Math.max(1,HT)));HT=525;}defenseSkill=26;accuracy=26;}
  @Override public int drRoll(){return Random.NormalIntRange(6,13);}
  private void start(){if(!started){started=true;BossHealthBar.assignBoss(this);Dungeon.level.seal();}}
  @Override public void notice(){super.notice();start();}
  @Override public void damage(int n,Object src){if(n>0)start();super.damage(n,src);}
  @Override protected boolean act(){
   upgradeForAlpha14();if(!started)start();
   if(paralysed>0){if(pending)warn();return super.act();}
   if(pending){pending=false;GnomeOptics.fire(pos,shotAngle,disintegrate,disintegrate?34:20,this);spend(TICK);cooldown=1;return true;}
   boolean phase=GnomeOpticsRules.phaseTwo(HP,HT);turns++;
   if(turns%28==0&&teleportAway()){spend(TICK);return true;}
   if(phase&&turns%7==0){ArrayList<Integer> cells=new ArrayList<>();Level l=Dungeon.level;for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.distance(p,Dungeon.hero.pos)>1&&l.distance(p,pos)<=8&&l.passable[p])cells.add(p);Random.shuffle(cells);for(int p:cells)if(GnomeOptics.place(l,p,Random.Int(2)==0,GnomeOpticsRules.aimNormal(GnomeOpticsRules.angle(pos,p,l.width()),GnomeOpticsRules.angle(p,Dungeon.hero.pos,l.width())),0,true,Dungeon.hero.pos,pos)){spend(TICK);return true;}}
   if(cooldown>0)cooldown--;
   if(cooldown==0&&Dungeon.hero.isAlive()){
    boolean dis=phase&&Random.Int(2)==0;double a=choose(dis);
    if(Double.isNaN(a)||!indirect(pos,a,dis)){
     // If a nearby tile allows a reflected shot, move there instead of firing directly.
     int opticalPosition=opticalStep(dis);if(opticalPosition!=pos)return fleeTo(opticalPosition,TICK);
    }
    if(!Double.isNaN(a)){shotAngle=(float)a;disintegrate=dis;pending=true;warn();spend(TICK);return true;}
   }
   int p=retreatCell();if(p!=pos)return fleeTo(p,TICK);if(cooldown==0){for(int off:PathFinder.NEIGHBOURS8){int n=pos+off;if(!rooted&&Dungeon.level.insideMap(n)&&Dungeon.level.passable[n]&&!Dungeon.level.pit[n]&&Actor.findChar(n)==null)return fleeTo(n,TICK);}}spend(TICK);return true;
  }
  private boolean teleportAway(){Level l=Dungeon.level;java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.pit[p]&&l.findMob(p)==null&&Actor.findChar(p)==null&&l.distance(p,Dungeon.hero.pos)>=8&&l.distance(p,pos)>=5)cells.add(p);Random.shuffle(cells);for(int p:cells)if(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.teleportToLocation(this,p))return true;return false;}
  private boolean indirect(int origin,double a,boolean dis){return GnomeOptics.trace(origin,a,dis,true,pos).indirectHits.contains(Dungeon.hero.pos);}
  private double choose(boolean dis){return chooseFrom(pos,dis,false);}
  private double chooseFrom(int origin,boolean dis,boolean indirectOnly){
   Level l=Dungeon.level;ArrayList<Double> angles=new ArrayList<>();
   if(!indirectOnly)angles.add(GnomeOpticsRules.angle(origin,Dungeon.hero.pos,l.width()));
   for(Mob m:l.mobs)if(m instanceof Optic){double a=GnomeOpticsRules.angle(origin,m.pos,l.width());angles.add(a);for(int d=1;d<=2;d++){angles.add(a+d*.5);angles.add(a-d*.5);}}
   if(!indirectOnly)for(int a=0;a<360;a+=10)angles.add((double)a);
   double best=Double.NaN;int score=Integer.MIN_VALUE;
   for(double a:angles){GnomeOpticsRules.Trace t=GnomeOptics.trace(origin,a,dis,true,pos);if(!t.hits.contains(Dungeon.hero.pos)||indirectOnly&&!t.indirectHits.contains(Dungeon.hero.pos))continue;int s=(t.indirectHits.contains(Dungeon.hero.pos)?1000:0)-(t.hits.contains(origin)?100:0);if(s>score){score=s;best=a;}}
   return best;
  }
  private int opticalStep(boolean dis){if(rooted)return pos;Level l=Dungeon.level;int best=pos,score=-1;for(int off:PathFinder.NEIGHBOURS8){int p=pos+off;if(!l.insideMap(p)||!l.passable[p]||l.pit[p]||Actor.findChar(p)!=null)continue;double angle=chooseFrom(p,dis,true);int distance=l.distance(p,Dungeon.hero.pos);if(!Double.isNaN(angle)&&distance>score&&distance>=2){best=p;score=distance;}}return best;}

  private void warn(){GnomeOpticsRules.Trace t=GnomeOptics.trace(pos,shotAngle,disintegrate,false);for(int p:t.cells)GameScene.targetedCell(p,1f);}
  @Override public void updateSpriteState(){super.updateSpriteState();if(started)BossHealthBar.assignBoss(this);if(pending)warn();}
  @Override public void die(Object cause){super.die(cause);if(Dungeon.level instanceof GnomeBossLevel&&RouteGame.bossDefeated("gnome_wizard")){Dungeon.level.unseal();GameScene.bossSlain();Dungeon.level.drop(new PrismShard(),pos).sprite.drop();}}
  @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("started",started);b.put("pending",pending);b.put("dis",disintegrate);b.put("angle",shotAngle);b.put("ray_cd",cooldown);}
  @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);started=b.getBoolean("started");pending=b.getBoolean("pending");disintegrate=b.getBoolean("dis");shotAngle=b.getFloat("angle");cooldown=b.getInt("ray_cd");}
 }
}
