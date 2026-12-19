package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarEnvironment;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.*;

/** Capability boundary: scripts receive opaque snapshots and validated actions, never a Char or Level. */
public final class RobotAPI {
    private final RobotMob r;
    private final Level level;
    private final JDollarEnvironment env;
    private int queries;
    private boolean[] cachedPaths;
    private void query(){if(++queries>64)throw new IllegalArgumentException("sensor query budget exceeded");}
    public RobotAPI(RobotMob robot){r=robot;level=Dungeon.level;env=new JDollarEnvironment(RobotRules.BUDGET);register();}
    public JDollarEnvironment environment(){return env;}
    private static long n(int x){return x;}
    private static int integer(Object o){if(!(o instanceof Number))throw new IllegalArgumentException("expected integer");double v=((Number)o).doubleValue();if(v<Integer.MIN_VALUE||v>Integer.MAX_VALUE||v!=Math.rint(v))throw new IllegalArgumentException("invalid integer");return (int)v;}
    private static void args(List<?> a,int size){if(a.size()!=size)throw new IllegalArgumentException("expected "+size+" arguments");}
    private static RobotRules.Part kind(Object o){try{return RobotRules.Part.valueOf(String.valueOf(o).toUpperCase(Locale.ROOT));}catch(IllegalArgumentException e){return null;}}
    private int cell(List<Object> a,int offset){int x=integer(a.get(offset)),y=integer(a.get(offset+1));return x<0||x>=level.width()||y<0||y>=level.height()?-1:x+y*level.width();}
    private boolean seen(int p){return level!=null&&p>=0&&p<level.length()&&r.fieldOfView!=null&&p<r.fieldOfView.length&&r.fieldOfView[p];}
    private boolean seen(Char c){return c!=null&&c.isAlive()&&seen(c.pos)&&(c.invisible<=0||c==r);}
    private boolean hostile(Char c){return c!=null&&c.alignment==Char.Alignment.ENEMY&&c!=Dungeon.hero;}
    private int distance(int p){return level.distance(r.pos,p);}
    private static final class Snapshot implements JDollarEnvironment.PublicValue {
        final Map<String,Object> fields=new HashMap<>();final int id;final boolean module;
        Snapshot(int id,boolean module){this.id=id;this.module=module;}
        Snapshot p(String k,Object v){fields.put(k,v);return this;}
        public Object property(String k){if(!fields.containsKey(k))throw new IllegalArgumentException("unknown property: "+k);return fields.get(k);}
        @Override public String toString(){return (module?"module#":"entity#")+id;}
    }
    private Snapshot entity(Char c){if(!seen(c))return null;return new Snapshot(c.id(),false).p("ID",n(c.id())).p("Name",c.name()).p("HP",n(c.HP)).p("MaxHP",n(c.HT)).p("X",n(c.pos%level.width())).p("Y",n(c.pos/level.width())).p("Distance",n(distance(c.pos))).p("Speed",(double)c.speed()).p("Boss",Char.hasProp(c,Char.Property.BOSS)).p("Hostile",hostile(c)).p("Mechanical",c instanceof RobotMob||MachineDiagnostics.generation(c)>0).p("Attackable",hostile(c));}
    private Char target(Object o){if(!(o instanceof Snapshot)||((Snapshot)o).module||((Snapshot)o).id<1)return null;Actor a=Actor.findById(((Snapshot)o).id);return a instanceof Char&&seen((Char)a)?(Char)a:null;}
    private Snapshot module(RobotMob.Module m){return m==null?null:new Snapshot(m.id,true).p("ID",n(m.id)).p("Type",m.kind.name()).p("Ready",m.cooldown==0).p("Cooldown",n(m.cooldown)).p("Range",n(m.kind.range)).p("MinDamage",n(m.kind.min)).p("MaxDamage",n(m.kind.max));}
    private RobotMob.Module moduleRef(Object o){if(!(o instanceof Snapshot)||!((Snapshot)o).module)return null;for(RobotMob.Module m:r.modules)if(m.id==((Snapshot)o).id)return m;return null;}
    private RobotMob.Module first(RobotRules.Part k,boolean ready){for(RobotMob.Module m:r.modules)if(m.kind==k&&(!ready||m.cooldown==0))return m;return null;}
    private List<Object> entities(int filter){query();List<Char> found=new ArrayList<>();for(Char c:Actor.chars())if(c!=r&&seen(c)&&(filter==0?hostile(c):filter==1?c.alignment==Char.Alignment.ALLY:c instanceof RobotMob))found.add(c);found.sort(Comparator.comparingInt((Char c)->distance(c.pos)).thenComparingInt(Char::id));List<Object> result=new ArrayList<>();for(Char c:found)result.add(entity(c));return result;}
    private Object nearest(int f){List<Object> list=entities(f);return list.isEmpty()?null:list.get(0);}
    private List<Object> modules(RobotRules.Part k,boolean weapons){List<Object> a=new ArrayList<>();for(RobotMob.Module m:r.modules)if((k==null||m.kind==k)&&(!weapons||m.kind.weapon()))a.add(module(m));return a;}
    private int heroPos(){return Dungeon.hero!=null&&Dungeon.hero.isAlive()?Dungeon.hero.pos:-1;}
    private boolean heroVisible(){return seen(Dungeon.hero);}
    private int knownHeroPos(){return heroPos();}
    private int hx(){return knownHeroPos()<0?-1:knownHeroPos()%level.width();}
    private int hy(){return knownHeroPos()<0?-1:knownHeroPos()/level.width();}
    private static boolean walkable(Level level, RobotMob robot, int cell) {
        return level.insideMap(cell) && RobotNavigation.canEnter(level.map[cell],
                level.solid[cell], level.passable[cell], level.avoid[cell], level.pit[cell], robot.flying);
    }

    static boolean validStep(RobotMob robot, int cell, boolean jump) {
        Level level = Dungeon.level;
        if (!walkable(level, robot, cell) || Actor.findChar(cell) != null) return false;
        int distance = level.distance(robot.pos, cell);
        if (!jump) return distance == 1;

        // A jumping chassis can walk through a door, but cannot jump through a solid tile.
        if (level.solid[cell] || robot.walk != RobotRules.Part.JUMP || distance < 1 || distance > 3) return false;
        return new Ballistica(robot.pos, cell, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos == cell;
    }

    private boolean[] paths() {
        query();
        if (cachedPaths == null) {
            cachedPaths = new boolean[level.length()];
            for (int cell = 0; cell < cachedPaths.length; cell++) {
                cachedPaths[cell] = seen(cell) && walkable(level, r, cell);
            }
            for (Char c : Actor.chars()) {
                if (c.pos >= 0 && c.pos < cachedPaths.length) cachedPaths[c.pos] = false;
            }
            cachedPaths[r.pos] = true;
        }
        return cachedPaths.clone();
    }

    private List<Object> path(int p){if(!seen(p))return Collections.emptyList();boolean[] pass=paths();if(!pass[p]&&Actor.findChar(p)==null)return Collections.emptyList();pass[p]=true;PathFinder.Path route=PathFinder.find(r.pos,p,pass);List<Object> out=new ArrayList<>();if(route!=null)for(int step:route)out.add(point(step));return out;}
    private Snapshot point(int p){return new Snapshot(-1,false).p("X",n(p%level.width())).p("Y",n(p/level.width()));}
    private boolean move(int cell) {
        if (cell < 0 || cell >= level.length() || r.acted || cell == r.pos) return false;
        int step;
        if (!seen(cell)) {
            // Owner coordinates are public telemetry. Other unseen destinations remain invalid.
            if (cell != heroPos()) return false;
            step = r.navigation.approach(r.pos, cell, level.width(), paths(), level.map);
        } else {
            boolean[] pass = paths();
            if (!pass[cell] && Actor.findChar(cell) == null) return false;
            pass[cell] = true; // route towards a character, never step onto one
            step = PathFinder.getStep(r.pos, cell, pass);
        }
        // Revalidate after pathfinding. The ordinary Char.move/Level.occupyCell opens doors.
        return step >= 0 && seen(step) && r.step(step, false);
    }

    private int escape(Char c){if(c==null)return -1;int best=-1,dist=distance(c.pos);for(int d:PathFinder.NEIGHBOURS8){int p=r.pos+d;if(seen(p)&&validStep(r,p,false)&&level.distance(p,c.pos)>dist){dist=level.distance(p,c.pos);best=p;}}return best;}
    private boolean line(int p,boolean through){return seen(p)&&new Ballistica(r.pos,p,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID|(through?0:Ballistica.STOP_CHARS)).collisionPos==p;}
    private boolean canUse(RobotMob.Module m,int p,Char c){return m!=null&&m.kind.weapon()&&m.cooldown==0&&!r.acted&&p!=r.pos&&seen(p)&&distance(p)<=m.kind.range&&(m.kind==RobotRules.Part.MORTAR||hostile(c))&&line(p,m.kind==RobotRules.Part.LASER||m.kind==RobotRules.Part.MORTAR);}
    private boolean fire(RobotMob.Module m,int p,Char c){if(!canUse(m,p,c)||!r.consume(1))return false;m.cooldown=m.kind.cooldown;List<Char> victims=new ArrayList<>();if(m.kind==RobotRules.Part.MORTAR){for(Char v:Actor.chars())if(hostile(v)&&seen(v)&&level.distance(p,v.pos)<=1)victims.add(v);}else if(m.kind==RobotRules.Part.LASER){Ballistica ray=new Ballistica(r.pos,p,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID);for(int cell:ray.subPath(1,ray.dist)){Char v=Actor.findChar(cell);if(hostile(v)&&seen(v))victims.add(v);}}else victims.add(c);
        for(Char v:victims){if(v==null||!v.isAlive()||v.isInvulnerable(r.getClass()))continue;int times=m.kind==RobotRules.Part.MACHINEGUN?3:1;for(int i=0;i<times&&v.isAlive();i++)if(Char.hit(r,v,m.kind!=RobotRules.Part.MANIPULATOR)){int damage=Random.IntRange(m.kind.min,m.kind.max);if(m.kind==RobotRules.Part.MANIPULATOR||m.kind==RobotRules.Part.MACHINEGUN)damage=Math.max(0,damage-v.drRoll());v.damage(damage,r);}if(v.isAlive()&&m.kind==RobotRules.Part.FLAMETHROWER)Buff.affect(v,Burning.class).reignite(v);if(v.isAlive()&&m.kind==RobotRules.Part.FREEZER)Buff.prolong(v,Frost.class,2f);}
        if(r.sprite!=null&&r.sprite.visible){
            r.sprite.turnTo(r.pos,p);r.sprite.flash();
            if(r.sprite.parent!=null){
                if(m.kind==RobotRules.Part.ELECTRODE)r.sprite.parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Lightning(r.pos,p,null));
                else if(m.kind==RobotRules.Part.LASER)r.sprite.parent.add(new com.shatteredpixel.shatteredpixeldungeon.effects.Beam.DeathRay(com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(r.pos),com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(p)));
            }
        }return true;}
    private boolean use(RobotRules.Part k,Object t){Char c=target(t);return c!=null&&fire(first(k,true),c.pos,c);}
    private boolean repair(Char c){RobotMob.Module m=first(RobotRules.Part.REPAIR,true);if(m==null||!(c instanceof RobotMob)||c.alignment!=Char.Alignment.ALLY||distance(c.pos)>1||c.HP>=c.HT||!r.consume(1))return false;c.HP=Math.min(c.HT,c.HP+10);m.cooldown=m.kind.cooldown;return true;}
    private void register(){
        env.property("robot","ID",()->n(r.id())).property("robot","HP",()->n(r.HP)).property("robot","MaxHP",()->n(r.HT)).property("robot","DR",()->n(r.armor())).property("robot","Speed",()->(double)r.speed()).property("robot","PositionX",()->n(r.pos%level.width())).property("robot","PositionY",()->n(r.pos/level.width())).property("robot","MovementType",()->r.walk.name()).property("robot","ModuleCount",()->n(r.modules.size())).property("robot","InWater",()->level.water[r.pos]).property("robot","InDanger",()->nearest(0)!=null).property("robot","Acted",()->r.acted);
        env.method("robot","move",a->{args(a,2);return move(cell(a,0));}).method("robot","step",a->{args(a,2);int p=cell(a,0);return seen(p)&&r.step(p,false);}).method("robot","jump",a->{args(a,2);int p=cell(a,0);return seen(p)&&r.step(p,true);}).method("robot","follow",a->{args(a,1);Char c=target(a.get(0));return c!=null&&move(c.pos);}).method("robot","retreat",a->{args(a,1);int p=escape(target(a.get(0)));return p>=0&&r.step(p,false);}).method("robot","wait",a->{args(a,0);return r.consume(1);});
        env.property("hero","PositionX",()->n(hx())).property("hero","PositionY",()->n(hy())).property("hero","HP",()->heroVisible()?n(Dungeon.hero.HP):-1L).property("hero","MaxHP",()->heroVisible()?n(Dungeon.hero.HT):-1L).property("hero","Distance",()->knownHeroPos()<0?-1L:n(distance(knownHeroPos()))).property("hero","Visible",this::heroVisible).property("hero","Alive",()->heroPos()>=0).property("hero","Target",()->entity(QuickSlotButton.lastTarget));
        env.property("sensors","Enemies",()->entities(0)).property("sensors","Allies",()->entities(1)).property("sensors","Robots",()->entities(2)).property("sensors","NearestEnemy",()->nearest(0)).property("sensors","NearestAlly",()->nearest(1)).property("sensors","EnemyCount",()->n(entities(0).size())).property("sensors","Range",()->n(r.viewDistance)).property("sensors","EscapeStep",()->{int p=escape(target(nearest(0)));return p<0?null:point(p);});
        env.method("sensors","cell",a->{args(a,2);int p=cell(a,0);if(!seen(p))return null;return point(p).p("Passable",level.passable[p]).p("Water",level.water[p]).p("Solid",level.solid[p]).p("Occupied",seen(Actor.findChar(p)));}).method("sensors","distance",a->{args(a,1);Char c=target(a.get(0));return c==null?-1L:n(distance(c.pos));}).method("sensors","visible",a->{args(a,1);return target(a.get(0))!=null;}).method("sensors","reachable",a->{args(a,2);return !path(cell(a,0)).isEmpty();}).method("sensors","line",a->{args(a,1);Char c=target(a.get(0));return c!=null&&line(c.pos,false);}).method("sensors","path",a->{args(a,2);return path(cell(a,0));});
        env.property("modules","List",()->modules(null,false)).property("modules","Weapons",()->modules(null,true)).property("modules","Count",()->n(r.modules.size()));
        env.method("modules","has",a->{args(a,1);return first(kind(a.get(0)),false)!=null;}).method("modules","find",a->{args(a,1);return module(first(kind(a.get(0)),false));}).method("modules","findAll",a->{args(a,1);RobotRules.Part k=kind(a.get(0));return k==null?Collections.emptyList():modules(k,false);}).method("modules","ready",a->{args(a,1);return module(first(kind(a.get(0)),true));}).method("modules","get",a->{args(a,1);int id=integer(a.get(0));for(RobotMob.Module m:r.modules)if(m.id==id)return module(m);return null;});
        env.method("combat","use",a->{args(a,2);Char c=target(a.get(1));return c!=null&&fire(moduleRef(a.get(0)),c.pos,c);}).method("combat","useAt",a->{args(a,3);int p=cell(a,1);return seen(p)&&fire(moduleRef(a.get(0)),p,Actor.findChar(p));}).method("combat","canUse",a->{args(a,2);Char c=target(a.get(1));return c!=null&&canUse(moduleRef(a.get(0)),c.pos,c);}).method("combat","canUseAt",a->{args(a,3);int p=cell(a,1);return seen(p)&&canUse(moduleRef(a.get(0)),p,Actor.findChar(p));});
        String[] names={"strike","lightning","laser","burst","flame","freeze"};RobotRules.Part[] weapons={RobotRules.Part.MANIPULATOR,RobotRules.Part.ELECTRODE,RobotRules.Part.LASER,RobotRules.Part.MACHINEGUN,RobotRules.Part.FLAMETHROWER,RobotRules.Part.FREEZER};for(int i=0;i<names.length;i++){RobotRules.Part k=weapons[i];env.method("combat",names[i],a->{args(a,1);return use(k,a.get(0));});}env.method("combat","mortar",a->{args(a,2);int p=cell(a,0);return seen(p)&&fire(first(RobotRules.Part.MORTAR,true),p,Actor.findChar(p));});
        env.method("support","repair",a->{if(a.isEmpty())return repair(r);args(a,1);return repair(target(a.get(0)));}).method("support","shield",a->{args(a,0);RobotMob.Module m=first(RobotRules.Part.SHIELD,true);if(m==null||!r.consume(1))return false;Buff.affect(r,Barrier.class).setShield(15);m.cooldown=m.kind.cooldown;return true;});
        env.method("memory","set",a->{args(a,2);String k=String.valueOf(a.get(0));Object v=a.get(1);if(k.length()>64||r.memory.size()>=128&&!r.memory.containsKey(k)||!(v instanceof String||v instanceof Number||v instanceof Boolean)||v instanceof String&&((String)v).length()>1024)return false;r.memory.put(k,v);return true;}).method("memory","get",a->{args(a,1);return r.memory.get(String.valueOf(a.get(0)));}).method("memory","has",a->{args(a,1);return r.memory.containsKey(String.valueOf(a.get(0)));}).method("memory","remove",a->{args(a,1);return r.memory.remove(String.valueOf(a.get(0)))!=null;}).method("memory","clear",a->{args(a,0);r.memory.clear();return true;});
        env.property("system","Version",()->"1.0").property("system","Turn",()->r.turn).property("system","Depth",()->n(Dungeon.depth)).property("system","Branch",()->n(Dungeon.branch)).method("system","log",a->{args(a,1);r.appendLog(String.valueOf(a.get(0)));return true;}).method("system","stop",a->{args(a,0);r.running=false;return r.consume(1);});
    }
}
