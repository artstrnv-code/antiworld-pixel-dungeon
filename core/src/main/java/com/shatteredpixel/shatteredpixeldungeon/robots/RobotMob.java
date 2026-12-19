package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarCompiler;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarRuntime;
import com.shatteredpixel.shatteredpixeldungeon.jpm.JpmInterpreter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.DM100Sprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Random;
import java.util.*;

/** A physical ally with no autonomous combat AI. Each successful command spends one turn. */
public class RobotMob extends Mob {
    public RobotRules.Part walk=RobotRules.Part.WALK;
    public final List<Module> modules=new ArrayList<>();
    private static final String OWNER_TRAIL = "robot_owner_trail";
    final RobotNavigation navigation = new RobotNavigation();
    final Map<String,Object> memory=new LinkedHashMap<>();
    public String source="", log="";
    public boolean running;
    private transient String compiled;
    private int nextModule=1;
    public long turn;
    boolean acted;
    private float elapsed=1;
    {spriteClass=DM100Sprite.class;HP=HT=RobotRules.HP;defenseSkill=12;EXP=0;maxLvl=0;lootChance=0;alignment=Alignment.ALLY;state=PASSIVE;properties.add(Property.INORGANIC);}
    public static final class Module {
        public final int id;public final RobotRules.Part kind;public int cooldown;
        Module(int id,RobotRules.Part kind){this.id=id;this.kind=kind;}
    }
    public void install(RobotRules.Part kind){if(kind.module())modules.add(new Module(nextModule++,kind));}
    public void removeModule(int id){for(Module m:new ArrayList<>(modules))if(m.id==id){modules.remove(m);refreshParts();Dungeon.level.drop(new RobotPart(m.kind),pos).sprite.drop();break;}}
    int count(RobotRules.Part p){int n=0;for(Module m:modules)if(m.kind==p)n++;return n;}
    public void refreshParts(){int newHT=RobotRules.HP+20*count(RobotRules.Part.HULL);HP=HP<=0?HP:Math.max(1,Math.min(newHT,HP+newHT-HT));HT=newHT;viewDistance=RobotRules.SENSOR_RANGE+2*count(RobotRules.Part.RADAR);flying=walk==RobotRules.Part.FLY;}
    int armor(){return RobotRules.DR+3*count(RobotRules.Part.ARMOR);}
    @Override public int drRoll(){return super.drRoll()+Random.IntRange(0,armor());}
    @Override public int attackSkill(Char target){return 20;}
    @Override public float speed(){return super.speed()*(1+.15f*count(RobotRules.Part.ACCELERATOR))*(walk==RobotRules.Part.SWIM&&Dungeon.level!=null&&Dungeon.level.water[pos]?2:1);}
    /** The ordinary interaction remains the ally swap. The terminal has a separate gesture. */
    @Override public String info() {
        String hint = DeviceCompat.isDesktop() ? "menu_mouse" : "menu_touch";
        return super.info() + "\n\n_" + Messages.get(RobotMob.class, hint) + "_";
    }

    /** Clear references into the previous floor while preserving robot state. */
    public void onFloorArrival() {
        state = PASSIVE;
        target = previousPos = -1;
        path = null;
        clearEnemy();
        navigation.restore(null);
    }
    @Override protected boolean act(){
        // Do not call Mob.act(): its AI would give the blank a free combat brain.
        if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];
        Dungeon.level.updateFieldOfView(this,fieldOfView);
        turn++;for(Module m:modules)if(m.cooldown>0)m.cooldown--;
        acted=false;elapsed=1;
        if(running&&paralysed<=0&&!source.trim().isEmpty()){
            try{
                if (Dungeon.hero != null && Dungeon.hero.isAlive()) navigation.remember(Dungeon.hero.pos);
                RobotAPI api=new RobotAPI(this);
                if(compiled==null)compiled=JDollarCompiler.compile(source,api.environment());
                JpmInterpreter.Result result=JDollarRuntime.runCompiled(compiled,api.environment(),this::appendLog,this::appendLog);
                if(!result.ok()){appendLog("runtime error: "+result.error);running=false;}
                else Badges.validateWorkingRobot();
            }catch(RuntimeException e){appendLog("runtime error: "+e.getMessage());running=false;}
        }
        spend(elapsed);return true;
    }
    boolean consume(float duration){if(acted||paralysed>0||!isAlive())return false;acted=true;elapsed=Math.max(.05f,duration);return true;}
    boolean step(int to,boolean jump){
        if(acted||rooted||!RobotAPI.validStep(this,to,jump))return false;
        int from=pos;float cost=1f/speed();move(to,!jump);if(pos==from)return false;
        acted=true;elapsed=Math.max(.05f,cost);if(isAlive()&&sprite!=null)moveSprite(from,pos);return true;
    }
    public boolean setProgram(String s){
        try{String next=JDollarCompiler.compile(s,new RobotAPI(this).environment());source=s;compiled=next;running=true;appendLog("[OK] J$ / compiled");return true;}
        catch(RuntimeException ex){appendLog("[ERROR] "+ex.getMessage());return false;}
    }
    public void appendLog(String text){log+=(log.isEmpty()?"":"\n")+text; if(log.length()>6000)log=log.substring(log.length()-6000);}
    @Override public void die(Object cause){
        if(Dungeon.level!=null&&!Dungeon.level.pit[pos]){
            for(RobotRules.Part p:Arrays.asList(RobotRules.Part.BODY,walk,RobotRules.Part.BATTERY))recover(p);
            for(Module m:modules)recover(m.kind);
        }
        super.die(cause);
    }
    private void recover(RobotRules.Part p){if(Random.Float()<RobotRules.RECOVERY)Dungeon.level.drop(new RobotPart(p),pos).sprite.drop();}
    @Override public void storeInBundle(Bundle b){
        super.storeInBundle(b);b.put("robot_walk",walk);b.put("robot_source",source);b.put("robot_running",running);b.put("robot_log",log);b.put("robot_turn",turn);b.put("robot_next_module",nextModule);
        b.put(OWNER_TRAIL, navigation.snapshot());
        String[] kinds=new String[modules.size()];int[] ids=new int[kinds.length],cd=new int[kinds.length];for(int i=0;i<kinds.length;i++){Module m=modules.get(i);kinds[i]=m.kind.name();ids[i]=m.id;cd[i]=m.cooldown;}b.put("robot_modules",kinds);b.put("robot_module_ids",ids);b.put("robot_cooldowns",cd);
        Bundle data=new Bundle();for(Map.Entry<String,Object> e:memory.entrySet()){Bundle v=new Bundle();Object x=e.getValue();if(x instanceof Boolean){v.put("type","bool");v.put("value",(Boolean)x);}else if(x instanceof Long){v.put("type","int");v.put("value",(Long)x);}else if(x instanceof Number){v.put("type","float");v.put("value",x.toString());}else if(x instanceof String){v.put("type","str");v.put("value",(String)x);}else continue;data.put(e.getKey(),v);}b.put("robot_memory",data);
    }
    @Override public void restoreFromBundle(Bundle b){
        super.restoreFromBundle(b);walk=b.getEnum("robot_walk",RobotRules.Part.class);if(walk==null)walk=RobotRules.Part.WALK;source=b.getString("robot_source");log=b.getString("robot_log");running=b.getBoolean("robot_running");turn=b.getLong("robot_turn");nextModule=Math.max(1,b.getInt("robot_next_module"));compiled=null;
        // Earlier saves have no trail and start collecting it on the next turn.
        navigation.restore(b.contains(OWNER_TRAIL) ? b.getIntArray(OWNER_TRAIL) : null);
        modules.clear();String[] kinds=b.getStringArray("robot_modules");int[] ids=b.getIntArray("robot_module_ids"),cd=b.getIntArray("robot_cooldowns");for(int i=0;i<kinds.length&&i<ids.length&&i<cd.length;i++){Module m=new Module(ids[i],RobotRules.Part.valueOf(kinds[i]));m.cooldown=cd[i];modules.add(m);nextModule=Math.max(nextModule,m.id+1);}refreshParts();
        memory.clear();Bundle data=b.getBundle("robot_memory");for(String key:data.isNull()?Collections.<String>emptyList():data.getKeys()){Bundle v=data.getBundle(key);switch(v.getString("type")){case "bool":memory.put(key,v.getBoolean("value"));break;case "int":memory.put(key,v.getLong("value"));break;case "float":memory.put(key,Double.parseDouble(v.getString("value")));break;case "str":memory.put(key,v.getString("value"));break;}}
    }
}
