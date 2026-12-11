import com.shatteredpixel.shatteredpixeldungeon.jdollar.*;
import com.shatteredpixel.shatteredpixeldungeon.jpm.*;
import java.nio.file.*;
import java.util.*;

/** Tests the real J$ compiler and VM against a model of the public game contract. */
public class V7Test {
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static Map<String,Object> map(Object... kv){Map<String,Object> m=new LinkedHashMap<>();for(int i=0;i<kv.length;i+=2)m.put((String)kv[i],kv[i+1]);return m;}
 static Map<String,Object> item(String id,String kind,String appearance,boolean testable,double rating,boolean eq){return map("Name",id,"ID",id,"Quantity",1L,"PuzzlePrize",false,"Identified",!id.isEmpty(),"Tier",kind.equals("WEAPON")?3L:0L,"Level",0L,"Kind",kind,"Appearance",appearance,"Testable",testable,"Rating",rating,"Equipped",eq,"CurseKnown",true,"Cursed",false,"StrengthRequired",10L,"Actions",kind.equals("FOOD")?List.of("EAT"):List.of());}
 static class Model {
  JDollarEnvironment env=new JDollarEnvironment();long turn=0,x=2,y=2,depth=1,hp=10,hunger=0;int talents=1,keys,drinks,equip,picks,opens,unlocks,stairs,attacks,search,blockedAttempts,escapes;boolean enemy=false,trapHit,avoid,gas,alive=true,blocked=false,lure=false;long ex=6,ey=4;int cap=60;
  String puzzle=""; boolean vault=false; int rested, solved, exitReads, thrown, mined; boolean recoverEnabled=false; int enemyOnRest=-1; List<String> events=new ArrayList<>();List<Map<String,Object>> bag=new ArrayList<>();List<Map<String,Object>> heaps=new ArrayList<>();
  void add(int x,int y,String kind,int count){heaps.add(map("X",(long)x,"Y",(long)y,"Kind",kind,"Count",count));}
  void tick(){turn++;if(lure&&enemy){if(ex-x>1)ex--;else if(x-ex>1)ex++;}env.actionCompleted();if(turn>=cap)alive=false;}
  boolean visibleEnemy(){return enemy&&(!lure||x>=3||ex<=3);}
  double enemySpeed=1.0; boolean enemyHunting=true, enemySurprise=false;
  List<Map<String,Object>> visibleEnemies(){return visibleEnemy()?List.of(map("X",ex,"Y",ey,"Hunting",lure&&enemyHunting,"Speed",enemySpeed,"Boss",false,"Immovable",false,"Attackable",Math.max(Math.abs(ex-x),Math.abs(ey-y))==1,"Surprised",enemySurprise)):List.of();}
  List<Map<String,Object>> retreatRoutes(){return JDollarRetreatRoutes.snapshot(9,9,walk(),new boolean[81],(int)(x+9*y),visibleEnemies().stream().mapToInt(f->((Long)f.get("X")).intValue()+9*((Long)f.get("Y")).intValue()).toArray());}
  boolean trap(long a,long b){return a==4&&b==3;}
  boolean pass(long a,long b){return a>0&&b>0&&a<8&&b<8&&(!lure||b==4);}
  boolean danger(long a,long b){return gas&&a==x&&b==y;}
  boolean[] walk(){boolean[] w=new boolean[81];for(int b=0;b<9;b++)for(int a=0;a<9;a++)w[a+9*b]=pass(a,b)&&!trap(a,b)&&!(visibleEnemy()&&a==ex&&b==ey);w[(int)(x+9*y)]=true;return w;}
  JDollarLootRoutes routes(){return new JDollarLootRoutes(9,9,walk(),new boolean[81],(int)(x+9*y));}
  Map<String,Object> coord(int c){return map("X",(long)c%9,"Y",(long)c/9);}
  List<Map<String,Object>> targets(){List<Map<String,Object>> r=new ArrayList<>();JDollarLootRoutes p=routes();for(var t:heaps){String k=(String)t.get("Kind");if(k.equals("LOCK")&&keys==0)continue;int c=((Long)t.get("X")).intValue()+9*((Long)t.get("Y")).intValue();int d=k.equals("CHEST")||k.equals("LOCK")?p.bestApproach(c):c;if(p.distance(d)<0)continue;int step=p.first(d);r.add(map("X",t.get("X"),"Y",t.get("Y"),"Kind",k,"Distance",(long)p.distance(d),"Ready",p.distance(d)==0,"StepX",(long)step%9,"StepY",(long)step/9));}return r;}
  Model(){
   env.property("world","Turn",()->turn).property("world","Region",()->"sewers").property("world","Depth",()->depth).property("world","Width",()->9L).property("world","Height",()->9L).property("world","EnemyNear",this::visibleEnemy).property("world","EnemyCount",()->visibleEnemy()?1L:0L).property("world","NearestEnemy",()->visibleEnemy()?map("X",ex,"Y",ey,"Hunting",lure,"Speed",1.0,"Boss",false):null);
   env.property("world","Enemies",this::visibleEnemies).property("world","RetreatRoutes",this::retreatRoutes);
   env.property("hero","HP",()->hp).property("hero","MaxHP",()->10L).property("hero","PositionX",()->x).property("hero","PositionY",()->y).property("hero","Hunger",()->hunger).property("hero","Alive",()->alive).property("hero","CanSurprise",()->true).property("hero","Speed",()->1.0).property("hero","LVL",()->2L).property("hero","STR",()->10L).property("hero","InDanger",()->gas).property("hero","InWater",()->false).property("hero","AilmentCount",()->gas?1L:0L);
   env.property("inventory","Items",()->new ArrayList<>(bag));env.property("hero","Equipment",()->{List<Map<String,Object>> r=new ArrayList<>();for(var i:bag)if(Boolean.TRUE.equals(i.get("Equipped")))r.add(i);return r;});
   env.property("hero","TalentList",()->List.of(map("ID","HEARTY_MEAL","Level",0L,"Available",talents>0),map("ID","PROVOKED_ANGER","Level",0L,"Available",talents>0)));
   env.method("hero","talent!upgrade",a->{check(a.get(0).equals("HEARTY_MEAL"),"priority");if(talents>0){talents--;events.add("talent");return true;}return false;});
   env.property("hero","CanRecover",()->recoverEnabled&&hp<10&&!visibleEnemy()&&!gas&&hunger<250);
   env.property("world","PuzzleClues",()->puzzle.isEmpty()?List.of():List.of(map("Kind",puzzle,"Reachable",true,"Ready",true,"Distance",0L,"StepX",x,"StepY",y,"AimX",x+1,"AimY",y)));
   env.property("world","PortalVault",()->vault);
   env.method("hero","recover!",a->{if(!recoverEnabled||visibleEnemy()||gas||hunger>=250)return false;rested++;events.add("rest");if(rested%10==0)hp++;hunger++;if(rested==enemyOnRest){enemy=true;ex=x+1;ey=y;}tick();return true;});
   env.method("hero","throw!checked",a->{var i=(Map<String,Object>)a.get(0);String mode=(String)a.get(3);check((puzzle.equals("FIRE")&&mode.equals("FROST")&&i.get("ID").equals("PotionOfFrost"))||(puzzle.equals("STONE")&&mode.equals("BOMB")&&i.get("ID").equals("Bomb"))||(puzzle.equals("MINE")&&mode.equals("STONE")&&i.get("ID").equals("ThrowingStone")),"correct throw");check(bag.remove(i),"has projectile");events.add("solve:"+puzzle);puzzle="";solved++;thrown++;add(3,2,"POTION",1);tick();return true;});
   env.method("hero","mine!observed",a->{check(puzzle.equals("MASONRY"),"mine known masonry");events.add("mine");puzzle="";solved++;mined++;add(3,2,"POTION",1);tick();return true;});
   env.method("hero","portal!read",a->{var i=(Map<String,Object>)a.get(0);check(i.get("ID").equals("ScrollOfTeleportation")&&bag.remove(i),"known portal scroll");if(vault){vault=false;exitReads++;events.add("portalExit");}else{check(puzzle.equals("RUNE"),"only enter rune room");vault=true;solved++;events.add("portalEnter");add(3,2,"POTION",1);bag.add(item("ScrollOfTeleportation","SCROLL","",false,0,false));}tick();return true;});
   env.property("world","LootTargets",this::targets);
   env.property("world","EscapeStep",()->gas?map("X",x+1,"Y",y):null);
   env.property("world","Frontiers",List::of);
   env.property("world","DownStep",()->{int d=7+9*7;var p=routes();if(p.distance(d)<0)return null;var r=coord(p.first(d));r.put("Ready",p.distance(d)==0);return r;});
   env.property("world","Doors",()->lure?List.of(map("X",3L,"Y",4L)):List.of());
   env.property("world","Map",()->{List<Long> a=new ArrayList<>();for(int b=0;b<9;b++)for(int c=0;c<9;c++)a.add(lure&&c==3&&b==4?5L:pass(c,b)?1L:4L);return a;});
   env.method("hero","avoidTraps!",a->{avoid=(Boolean)a.get(0);return true;});env.method("hero","emotion!show",a->{return true;});
   env.method("inventory","find!",a->{for(var i:bag)if(i.get("ID").equals(a.get(0)))return i;return null;});
   env.method("hero","drink!",a->{var i=(Map<String,Object>)a.get(0);if(!bag.remove(i))throw new IllegalArgumentException();drinks++;events.add("drink:"+i.get("Appearance"));if(i.get("Testable").equals(true)){gas=true;}else if(i.get("ID").equals("PotionOfPurity")){check(puzzle.equals("GAS"),"purity contextual");puzzle="";solved++;add(3,2,"POTION",1);}else hp=10;tick();return true;});
   env.method("hero","use!",a->{if(!bag.remove(a.get(0)))throw new IllegalArgumentException();hunger=0;tick();return true;});
   env.method("hero","read!on",a->{var source=(Map<String,Object>)a.get(0);var target=(Map<String,Object>)a.get(1);if(!bag.remove(source))return false;if(source.get("ID").equals("ScrollOfRemoveCurse"))target.put("Cursed",false);else if(source.get("ID").equals("ScrollOfIdentify"))target.put("Identified",true);else target.put("Level",(Long)target.get("Level")+1);events.add("read:"+source.get("ID"));tick();return true;});
   env.method("hero","equipSafe!",a->{var i=(Map<String,Object>)a.get(0);for(var old:bag)if(old.get("Kind").equals(i.get("Kind")))old.put("Equipped",false);i.put("Equipped",true);equip++;events.add("equip");tick();return true;});
   env.method("hero","loot!take",a->{for(var it=heaps.iterator();it.hasNext();){var t=it.next();if(!t.get("X").equals(a.get(0))||!t.get("Y").equals(a.get(1)))continue;String k=(String)t.get("Kind");if(k.equals("HEAP")&&blocked){blockedAttempts++;return false;}if(k.equals("CHEST")){opens++;t.put("Kind","POTION");events.add("open");tick();return true;}if(k.equals("LOCK")){unlocks++;keys--;it.remove();events.add("unlock");add(5,5,"POTION",2);tick();return true;}if(k.equals("KEY")){keys++;events.add("key");}else{picks++;events.add("pick:"+k);}int count=(Integer)t.get("Count");if(count==1)it.remove();else t.put("Count",count-1);tick();return true;}return false;});
   env.method("hero","step!",a->move((Long)a.get(0),(Long)a.get(1)));
   env.method("hero","move!to",a->move(x+(Long)a.get(0),y+(Long)a.get(1)));
   env.method("hero","attack!",a->{if(!visibleEnemy()||Math.max(Math.abs(ex-x),Math.abs(ey-y))>1)throw new IllegalArgumentException();enemy=false;attacks++;events.add("attack");tick();return true;});
   env.method("hero","stairs!down",a->{check(heaps.stream().noneMatch(t->!t.get("Kind").equals("HEAP")),"descent before loot");stairs++;depth++;events.add("stairs");tick();return true;});
   env.method("world","cell!",a->{long cx=(Long)a.get(0),cy=(Long)a.get(1);if(cx<0||cy<0||cx>=9||cy>=9)throw new IllegalArgumentException();return map("Passable",pass(cx,cy),"Trap",trap(cx,cy),"Danger",danger(cx,cy),"Enemy",visibleEnemy()&&cx==ex&&cy==ey?map("X",ex):null);});
   env.method("world","path!step",a->{int c=((Long)a.get(0)).intValue()+9*((Long)a.get(1)).intValue(),step=routes().first(c);return step<0||step==x+9*y?null:coord(step);});
   env.method("hero","search",a->{search++;tick();return true;});env.method("hero","wait",a->{events.add("wait");tick();return true;});
  }
  boolean move(long a,long b){if(trap(a,b)){trapHit=true;throw new IllegalArgumentException("trap");}if(!pass(a,b)||Math.max(Math.abs(a-x),Math.abs(b-y))!=1)throw new IllegalArgumentException("blocked");x=a;y=b;if(gas){gas=false;escapes++;events.add("escape");}events.add("move:"+a+","+b);tick();return true;}
 }
 static void run(String compiled,Model m){var r=JDollarRuntime.runCompiled(compiled,m.env,s->{},s->{});System.out.println("ok="+r.ok()+" error="+r.error+" turns="+m.turn+" events="+m.events);check(r.ok(),"VM: "+r.error);check(m.avoid&&!m.trapHit,"known trap avoidance");}
 public static void main(String[] args)throws Exception{
  String src=Files.readString(Path.of(args[0])),compiled=JDollarCompiler.compile(src,new JDollarEnvironment());System.out.println("source="+src.length()+" compiled="+compiled.length());
  Model h=new Model();h.add(3,2,"CHEST",2);h.add(4,2,"KEY",1);h.add(5,4,"LOCK",1);h.add(3,4,"HEAP",1);h.bag.add(item("","POTION","red",true,0,false));h.bag.add(item("","POTION","red",true,0,false));h.bag.add(item("","POTION","blue",true,0,false));h.bag.add(item("OldWeapon","WEAPON","",false,2,true));h.bag.add(item("BetterWeapon","WEAPON","",false,7,false));run(compiled,h);check(h.keys==0&&h.unlocks==1&&h.opens==1&&h.picks==5,"hoarder collect stacks, key, lock");check(h.events.indexOf("key")<h.events.indexOf("open"),"key priority");check(h.drinks==2&&h.escapes==2,"appearance memory and escape");check(h.equip==1&&h.talents==0,"equipment and talent");check(h.stairs>0,"descent after collecting");
  Model full=new Model();full.cap=25;full.blocked=true;full.add(2,2,"HEAP",1);full.add(3,2,"KEY",1);full.add(3,4,"POTION",1);run(compiled,full);check(full.keys==1&&full.picks==1&&full.blockedAttempts>=1&&full.blockedAttempts<=2,"blocked heap does not suppress other loot");
  Model lure=new Model();lure.x=4;lure.y=4;lure.enemy=true;lure.lure=true;lure.cap=14;run(compiled,lure);check(lure.events.contains("move:3,4")&&lure.events.contains("move:2,4")&&lure.attacks==1,"door ambush retained");
  Model scroll=new Model();scroll.cap=26;var equipment=item("Sword","WEAPON","",false,7,true);equipment.put("Cursed",true);equipment.put("Identified",false);scroll.bag.add(equipment);scroll.bag.add(item("ScrollOfRemoveCurse","SCROLL","",false,0,false));scroll.bag.add(item("ScrollOfIdentify","SCROLL","",false,0,false));scroll.bag.add(item("ScrollOfUpgrade","SCROLL","",false,0,false));run(compiled,scroll);check(scroll.events.contains("read:ScrollOfRemoveCurse")&&scroll.events.contains("read:ScrollOfIdentify")&&scroll.events.contains("read:ScrollOfUpgrade"),"native scroll requests");
  Model dense=new Model();dense.cap=12;for(int y=1;y<=7;y++)for(int x=1;x<=7;x++)if(!dense.trap(x,y))dense.add(x,y,"HEAP",1);for(int i=0;i<20;i++)dense.bag.add(item("Item"+i,"OTHER","",false,0,false));run(compiled,dense);check(dense.picks>0,"dense floor still acts");
  boolean[] w={true,true,true,true,true},d={false,true,true,true,false};var a=new JDollarLootRoutes(5,1,w,d,0);check(a.distance(4)<0,"no entering gas");var b=new JDollarLootRoutes(5,1,w,d,2);check(b.distance(4)==2&&b.first(4)==3,"escape gas");
  Model rest=new Model();rest.hp=6;rest.recoverEnabled=true;rest.cap=36;rest.bag.add(item("PotionOfHealing","POTION","red",false,0,false));run(compiled,rest);check(rest.rested==30&&rest.hp==9&&rest.drinks==0,"recover 60% to 90%, preserve heal");
  Model interrupt=new Model();interrupt.hp=6;interrupt.recoverEnabled=true;interrupt.enemyOnRest=3;interrupt.cap=12;run(compiled,interrupt);check(interrupt.events.indexOf("attack")>=0&&interrupt.events.subList(0,interrupt.events.indexOf("attack")).stream().filter(v->v.equals("rest")).count()==3,"interrupt recovery on enemy");
  Model starving=new Model();starving.hp=6;starving.hunger=350;starving.recoverEnabled=true;starving.cap=6;run(compiled,starving);check(starving.rested==0,"no rest while hungry");
  for(String[] q:new String[][]{{"FIRE","PotionOfFrost","POTION"},{"GAS","PotionOfPurity","POTION"},{"STONE","Bomb","OTHER"},{"MINE","ThrowingStone","OTHER"},{"MASONRY","Pickaxe","WEAPON"},{"RUNE","ScrollOfTeleportation","SCROLL"}}){Model m=new Model();m.puzzle=q[0];m.cap=22;m.bag.add(item(q[1],q[2],"",false,1,false));run(compiled,m);check(m.solved==1,"solve "+q[0]);check(m.picks>0,"collect prize "+q[0]);if(q[0].equals("RUNE"))check(m.exitReads==1&&m.events.indexOf("portalExit")>m.events.indexOf("pick:POTION"),"portal loot before exit");}
  Model reserve=new Model();reserve.puzzle="FIRE";reserve.cap=15;reserve.bag.add(item("","POTION","blue",true,0,false));run(compiled,reserve);check(reserve.drinks==0,"preserve last unidentified potion for puzzle");
  Model spare=new Model();spare.puzzle="FIRE";spare.cap=15;spare.bag.add(item("","POTION","blue",true,0,false));spare.bag.add(item("","POTION","blue",true,0,false));run(compiled,spare);check(spare.drinks==1&&spare.bag.size()==1,"experiment only on spare potion");
  Model prize=new Model();prize.cap=12;var base=item("BaseWeapon","WEAPON","",false,3,true);var better=item("PuzzleWeapon","WEAPON","",false,5.5,false);better.put("PuzzlePrize",true);better.put("CurseKnown",false);better.put("Identified",false);prize.bag.add(base);prize.bag.add(better);run(compiled,prize);check(prize.equip==1,"puzzle prize is a better bet, not known uncursed");
  Model cursed=new Model();cursed.cap=10;cursed.bag.add(item("BaseWeapon","WEAPON","",false,3,true));var bad=item("CursedPrize","WEAPON","",false,20,false);bad.put("PuzzlePrize",true);bad.put("Cursed",true);cursed.bag.add(bad);run(compiled,cursed);check(cursed.equip==0,"known cursed prize never equipped");
  System.out.println("Puzzle and hoarder regression tests passed");
 }
}
