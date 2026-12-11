package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary;
import com.shatteredpixel.shatteredpixeldungeon.effects.Chains;
import com.shatteredpixel.shatteredpixeldungeon.effects.Effects;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AncientExpansionSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;

/** Enemies and bosses for the second and third chapters. All pending attacks are saved. */
public final class AncientExpansionMobs {
    private AncientExpansionMobs() {}

    private static int[] square(Level l,int center,int radius) {
        ArrayList<Integer> cells=new ArrayList<>();
        for(int y=-radius;y<=radius;y++)for(int x=-radius;x<=radius;x++){
            int xx=center%l.width()+x,yy=center/l.width()+y;
            if(xx>0&&yy>0&&xx<l.width()-1&&yy<l.height()-1)cells.add(xx+yy*l.width());
        }
        return cells.stream().mapToInt(Integer::intValue).toArray();
    }
    private static void areaHit(int[] cells,Char source,int amount) {
        // One damage event per actor, regardless of its footprint.
        HashSet<Char> victims=new HashSet<>();
        for(int p:cells){Char ch=Actor.findChar(p);if(ch!=null&&ch!=source&&ch.alignment!=source.alignment&&victims.add(ch))ch.damage(amount,source);}
    }
    private static void beam(Char source,int[] cells,int amount) {
        if(cells.length>0)GameScene.effect(new com.shatteredpixel.shatteredpixeldungeon.effects.Beam.DeathRay(
                com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(source.pos),
                com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(cells[cells.length-1])));
        areaHit(cells,source,amount);
    }
    private static void blastVisual(Level l,int p){if(l.heroFOV[p])com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(p).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle.FACTORY,8);}
    private static boolean breakWall(Level l,int p) {
        if(!l.insideMap(p)||l.map[p]!=Terrain.WALL||l.getTransition(p)!=null||l.isRegionalSpecial(p))return false;
        TemporalStasisAPI.change(l,p,Terrain.MAGMA);return true;
    }

    public static class Guardian extends Guard {
        private int grappleCooldown;
        {spriteClass=AncientExpansionSprite.Guardian.class;HP=HT=90;EXP=12;maxLvl=23;defenseSkill=20;}
        @Override public int damageRoll(){return Random.NormalIntRange(17,28);}
        @Override public int attackSkill(Char c){return 29;}
        @Override public void damage(int n,Object source){
            super.damage(n,source);
            if(n>0&&isAlive())for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m!=this&&m.alignment==Alignment.ENEMY&&m.isAlive())m.beckon(Dungeon.hero.pos);
        }
        @Override protected boolean act(){
            if(grappleCooldown>0)grappleCooldown--;
            Level l=Dungeon.level;
            if(paralysed==0&&!rooted&&grappleCooldown==0&&state==HUNTING&&Dungeon.hero.invisible<=0&&l.distance(pos,Dungeon.hero.pos)>3){
                ArrayList<Integer> candidates=CeilingAPI.cells(l,Dungeon.hero.pos,2);Random.shuffle(candidates);
                for(int p:candidates)if(l.distance(pos,p)<=9&&new Ballistica(pos,p,Ballistica.PROJECTILE).collisionPos==p){
                    int old=pos;move(p,false);if(pos==old)continue;
                    if(sprite!=null){sprite.place(pos);if(sprite.parent!=null)sprite.parent.add(new Chains(old,p,Effects.Type.CHAIN,null));}
                    grappleCooldown=5;spend(TICK);return true;
                }
            }
            return super.act();
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("grapple",grappleCooldown);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);grappleCooldown=b.getInt("grapple");}
    }
    public static class Necromancer extends HardMobs.Base {
        {spriteClass=AncientExpansionSprite.Necromancer.class;stats(155,0,0,0,12,7,14,23);properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);state=PASSIVE;}
        @Override protected boolean act(){
            if(paralysed==0&&++turns%4==0){Level l=Dungeon.level;ArrayList<Integer> spots=CeilingAPI.cells(l,pos,Math.max(l.width(),l.height()));Random.shuffle(spots);
                int count=0;for(int p:spots)if(count<3&&l.distance(p,Dungeon.hero.pos)>1){if(CeilingAPI.summon(l,new Statue(),p)){TelegraphedAttackAPI.warn(square(l,p,1));count++;}}
            }
            spend(TICK);return true;
        }
    }
    public static class Statue extends HardMobs.Base {
        private int timer=2;
        {spriteClass=AncientExpansionSprite.Statue.class;stats(1,0,0,0,0,0,0,0);properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);state=PASSIVE;}
        @Override public boolean isInvulnerable(Class effect){return true;}
        @Override public void damage(int n,Object source){}
        @Override public void die(Object source){if(source==this){HP=0;alignment=Alignment.NEUTRAL;super.die(source);}}
        @Override protected boolean act(){int[] area=square(Dungeon.level,pos,1);if(--timer<=0){areaHit(area,this,Random.NormalIntRange(14,24));die(this);return true;}TelegraphedAttackAPI.warn(area);spend(TICK);return true;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("statue_timer",timer);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);timer=b.getInt("statue_timer");}
    }
    public static class Runner extends Thief {
        private int destination=-1;private boolean justHit;
        {spriteClass=AncientExpansionSprite.Runner.class;HP=HT=75;EXP=12;maxLvl=23;defenseSkill=24;baseSpeed=1.6f;}
        @Override public int damageRoll(){return Random.NormalIntRange(12,21);}
        @Override public int attackSkill(Char c){return 27;}
        @Override protected boolean act(){
            Level l=Dungeon.level;if(paralysed>0){spend(TICK);return true;}
            if(!rooted&&Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0&&l.adjacent(pos,Dungeon.hero.pos)&&!justHit){attack(Dungeon.hero);justHit=true;spend(1f/speed());return true;}
            justHit=false;
            if(!rooted){if(destination<0||destination==pos||Random.Int(12)==0){ArrayList<Integer> candidates=CeilingAPI.cells(l,pos,12);if(!candidates.isEmpty())destination=Random.element(candidates);}
                int old=pos;if(destination>=0&&getCloser(destination)){spend(1f/speed());return moveSprite(old,pos);}destination=-1;}
            spend(TICK);return true;
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("run_dest",destination);b.put("run_hit",justHit);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);destination=b.getInt("run_dest");justHit=b.getBoolean("run_hit");}
    }
    public static class FrozenGnoll extends HardMobs.Base {
        private boolean awake;private int[] pending=new int[0];private int origin=-1;
        {spriteClass=AncientExpansionSprite.Gnoll.class;stats(115,0,0,0,15,6,16,29);state=PASSIVE;properties.add(Property.IMMOVABLE);}
        @Override public void damage(int n,Object source){if(n>0)awake=true;super.damage(n,source);}
        @Override protected boolean act(){
            if(!awake||paralysed>0){spend(TICK);return true;}
            Level l=Dungeon.level;
            if(pending.length>0){if(origin>=0)GameScene.effect(new com.shatteredpixel.shatteredpixeldungeon.effects.Beam.DeathRay(com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(origin),com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(pending[pending.length-1])));areaHit(pending,this,Random.NormalIntRange(25,39));pending=new int[0];}
            else if(++turns%2==0){ // A remote beam can originate anywhere, not merely within the gnoll's FOV.
                ArrayList<Integer> options=CeilingAPI.cells(l,Dungeon.hero.pos,10);Random.shuffle(options);
                for(int p:options){int[] ray=TelegraphedAttackAPI.slash(l,p,Dungeon.hero.pos,Math.max(l.width(),l.height()));for(int q:ray)if(q==Dungeon.hero.pos){origin=p;pending=ray;break;}if(pending.length>0)break;}
                if(pending.length==0){origin=Dungeon.hero.pos;pending=new int[]{origin};}TelegraphedAttackAPI.warn(pending);Dungeon.hero.interrupt();
            }spend(TICK);return true;
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("awake",awake);b.put("gnoll_ray",pending);b.put("gnoll_origin",origin);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);awake=b.getBoolean("awake");pending=b.getIntArray("gnoll_ray");origin=b.getInt("gnoll_origin");}
    }
    public static class SleepySpider extends HardMobs.Base {
        private int[] pending=new int[0];
        {spriteClass=AncientExpansionSprite.Spider.class;stats(37,7,14,28,24,2,12,29);baseSpeed=1.4f;}
        @Override protected boolean act(){
            if(paralysed>0){spend(TICK);return true;}Level l=Dungeon.level;
            if(pending.length>0){for(int p:pending)if(!l.solid[p])GameScene.add(Blob.seed(p,10,CorrosiveGas.class).setStrength(5));pending=new int[0];spend(TICK);return true;}
            if(seesHero()){
                if(++turns%4==0){pending=square(l,Dungeon.hero.pos,1);TelegraphedAttackAPI.warn(pending);spend(TICK);return true;}
                if(turns%3==0){Buff.affect(Dungeon.hero,Corrosion.class).set(4f,4);spend(TICK);return true;}
                int old=pos;if(!rooted&&getFurther(Dungeon.hero.pos)){spend(1f/speed());return moveSprite(old,pos);}
                spend(TICK);return true;
            }return wander();
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("spider_cloud",pending);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);pending=b.getIntArray("spider_cloud");}
    }
    public static class Miner extends HardMobs.Neutral {
        {spriteClass=AncientExpansionSprite.Miner.class;stats(85,0,0,0,14,8,0,29);properties.add(Property.INORGANIC);properties.add(Property.FIERY);flying=true;}
        @Override public boolean isImmune(Class effect){return effect==Burning.class||effect==Fire.class||super.isImmune(effect);}
        @Override protected boolean act(){
            if(paralysed>0||rooted){spend(TICK);return true;}Level l=Dungeon.level;
            if(++turns%5==0){ArrayList<Integer> walls=new ArrayList<>();for(int p:AncientGeometry.neighbors8(l.width(),l.height(),pos))if(l.map[p]==Terrain.WALL&&!l.isRegionalSpecial(p))walls.add(p);
                if(!walls.isEmpty()){
                    // Prefer a real shortcut across a short rock barrier, otherwise mine one block.
                    Random.shuffle(walls);ArrayList<Integer> tunnel=new ArrayList<>();
                    for(int first:walls){int dx=first%l.width()-pos%l.width(),dy=first/l.width()-pos/l.width();ArrayList<Integer> candidate=new ArrayList<>();
                        for(int step=1;step<=6;step++){int x=pos%l.width()+dx*step,y=pos/l.width()+dy*step;if(x<=0||y<=0||x>=l.width()-1||y>=l.height()-1)break;int q=x+y*l.width();
                            if(l.isRegionalSpecial(q)||l.getTransition(q)!=null)break;
                            if(l.map[q]==Terrain.WALL&&candidate.size()<5){candidate.add(q);continue;}
                            if(!candidate.isEmpty()&&l.passable[q]&&!l.solid[q])tunnel=candidate;break;
                        }if(!tunnel.isEmpty())break;
                    }
                    if(tunnel.isEmpty())tunnel.add(walls.get(0));boolean changed=false;for(int q:tunnel)changed|=breakWall(l,q);
                    if(changed){Dungeon.observe();spend(TICK);return true;}
                }}
            return wander();
        }
    }

    /** Shared footprint-aware movement, random action selection, persistent pending attacks. */
    public abstract static class LargeBoss extends HardMobs.Base implements MultiCellBody {
        protected int[] pending=new int[0];protected int pendingMode;protected boolean started;
        protected abstract int size();protected abstract String bossId();
        {flying=true;state=PASSIVE;properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
        private int[] footprint(Level l,int at){return AncientEncounterRules.footprint(l.width(),l.height(),at,size());}
        @Override public int[] occupied(Level l){return footprint(l,pos);}
        protected boolean fits(int at){Level l=Dungeon.level;int[] body=footprint(l,at);if(body.length!=size()*size())return false;for(int p:body){Char ch=Actor.findChar(p);if(l.solid[p]||!l.passable[p]||l.pit[p]||l.getTransition(p)!=null||(ch!=null&&ch!=this))return false;}return true;}
        protected void start(){if(!started){started=true;Dungeon.level.seal();BossHealthBar.assignBoss(this);}}
        protected boolean ready(){if(!started){if(Dungeon.level.distance(pos,Dungeon.hero.pos)<=11)start();else return false;}return paralysed==0;}
        @Override public void damage(int n,Object src){if(n>0)start();super.damage(n,src);}
        protected boolean step(boolean teleport){if(rooted)return false;Level l=Dungeon.level;ArrayList<Integer> options=new ArrayList<>();int[] candidates=teleport?square(l,Dungeon.hero.pos,6):AncientGeometry.neighbors8(l.width(),l.height(),pos);
            for(int p:candidates)if(p!=pos&&fits(p))options.add(p);if(options.isEmpty())return false;
            int old=pos,chosen=Random.element(options);if(!teleport&&Random.Int(4)!=0)for(int p:options)if(l.distance(p,Dungeon.hero.pos)<l.distance(chosen,Dungeon.hero.pos))chosen=p;
            move(chosen,!teleport);if(sprite!=null)sprite.place(pos);return old!=pos;}
        protected int range(){int min=Integer.MAX_VALUE;for(int p:occupied(Dungeon.level))min=Math.min(min,Dungeon.level.distance(p,Dungeon.hero.pos));return min;}
        protected void warn(int[] cells,int mode){pending=cells;pendingMode=mode;TelegraphedAttackAPI.warn(cells);Dungeon.hero.interrupt();}
        protected int[] around(int radius){LinkedHashSet<Integer> cells=new LinkedHashSet<>();for(int p:occupied(Dungeon.level))for(int q:square(Dungeon.level,p,radius))if(!occupies(Dungeon.level,q))cells.add(q);return cells.stream().mapToInt(Integer::intValue).toArray();}
        @Override public void die(Object cause){super.die(cause);Dungeon.level.unseal();RouteGame.bossDefeated(bossId());GameScene.bossSlain();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("large_started",started);b.put("large_pending",pending);b.put("large_mode",pendingMode);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);started=b.getBoolean("large_started");pending=b.getIntArray("large_pending");pendingMode=b.getInt("large_mode");if(started)BossHealthBar.assignBoss(this);}
    }
    public static class Chimera extends LargeBoss {
        private int[] visibleTraps=new int[0];
        {spriteClass=AncientExpansionSprite.Chimera.class;stats(510,23,37,35,19,9,40,25);}
        protected int size(){return 2;}protected String bossId(){return "ancient_chimera";}
        private Trap trap(){switch(Random.Int(5)){case 0:return new PoisonDartTrap();case 1:return new BurningTrap();case 2:return new GrippingTrap();case 3:return new ShockingTrap();default:return new ConfusionTrap();}}
        @Override protected boolean act(){Level l=Dungeon.level;if(!ready()){spend(TICK);return true;}
            for(int p:visibleTraps){Trap t=l.traps.get(p,null);if(t!=null&&t.active){t.hide();Level.set(p,Terrain.SECRET_TRAP,l);GameScene.updateMap(p);}}visibleTraps=new int[0];
            if(pendingMode!=0){areaHit(pending,this,damageRoll());pendingMode=0;pending=new int[0];spend(TICK);return true;}
            int choice=Random.Int(HP<=HT/2?7:6);
            switch(choice){
                case 0:if(range()<=1){areaHit(around(1),this,damageRoll());break;}step(false);break;
                case 1:warn(TelegraphedAttackAPI.slash(l,pos,Dungeon.hero.pos,5),1);break;
                case 2:warn(square(l,Dungeon.hero.pos,2),1);break;
                case 3:if(new Ballistica(pos,Dungeon.hero.pos,Ballistica.PROJECTILE).collisionPos==Dungeon.hero.pos){Dungeon.hero.damage(damageRoll(),this);if(Dungeon.hero.isAlive())Buff.affect(Dungeon.hero,Poison.class).set(8f);}else step(false);break;
                case 4:ArrayList<Integer> spots=CeilingAPI.cells(l,Dungeon.hero.pos,4);Random.shuffle(spots);ArrayList<Integer> placed=new ArrayList<>();for(int p:spots)if(placed.size()<3&&l.map[p]==Terrain.EMPTY&&l.traps.get(p,null)==null){Level.set(p,Terrain.TRAP,l);l.setTrap(trap(),p).reveal();placed.add(p);}visibleTraps=placed.stream().mapToInt(Integer::intValue).toArray();break;
                case 6:step(true);break;
                default:step(false);
            }spend(TICK);return true;
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("chimera_traps",visibleTraps);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);visibleTraps=b.getIntArray("chimera_traps");}
    }
    public static class Pylon extends HardMobs.Base {
        public boolean active;
        {spriteClass=AncientExpansionSprite.Pylon.class;stats(75,0,0,0,0,5,0,0);properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);properties.add(Property.FIERY);state=PASSIVE;}
        @Override public boolean isImmune(Class effect){return effect==Burning.class||effect==Fire.class||super.isImmune(effect);}
        @Override public boolean isInvulnerable(Class effect){return !active||super.isInvulnerable(effect);}
        @Override public void damage(int n,Object src){if(active)super.damage(n,src);}
        @Override public void die(Object src){if(active)super.die(src);}
        @Override protected boolean act(){if(active){GameScene.targetedCell(pos,0xFFD146,1f);}if(active&&++turns%5==0){for(Mob m:Dungeon.level.mobs)if(m instanceof GreatMiner){((GreatMiner)m).requestMagma(pos,2);break;}}spend(TICK);return true;}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("active",active);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);active=b.getBoolean("active");}
    }
    public static class GreatMiner extends LargeBoss {
        private int magmaDelay,magmaCooldown;private int phase=1;private boolean invulnerable;private int activePylon=-1;public int[] pylonCells=new int[0];
        {spriteClass=AncientExpansionSprite.GreatMiner.class;stats(780,27,44,39,20,12,50,30);properties.add(Property.INORGANIC);properties.add(Property.FIERY);}
        protected int size(){return 3;}protected String bossId(){return "great_autominer";}
        @Override public boolean isImmune(Class effect){return effect==Burning.class||effect==Fire.class||effect==Inferno.class||effect==MagicalFireRoom.EternalFire.class||super.isImmune(effect);}
        private Pylon active(){if(Dungeon.level==null)return null;for(Mob m:Dungeon.level.mobs)if(m instanceof Pylon&&m.id()==activePylon&&m.isAlive())return (Pylon)m;return null;}
        private void activatePylon(){ArrayList<Pylon> list=new ArrayList<>();for(Mob m:Dungeon.level.mobs)if(m instanceof Pylon&&m.isAlive()&&!((Pylon)m).active)list.add((Pylon)m);if(list.isEmpty()){invulnerable=false;phase++;return;}Pylon p=Random.element(list);p.active=true;activePylon=p.id();invulnerable=true;GameScene.targetedCell(p.pos,0xFFD146,4f);}
        @Override protected int minimumHealthAfterDamage(){return AncientEncounterRules.healthFloor(phase,HT);}
        @Override public boolean isInvulnerable(Class effect){return invulnerable&&active()!=null||super.isInvulnerable(effect);}
        @Override public void damage(int n,Object src){if(n<=0)return;start();if(invulnerable){if(active()!=null){super.damage(n,src);return;}invulnerable=false;activePylon=-1;phase++;}super.damage(n,src);if(isAlive()&&phase<3&&HP<=minimumHealthAfterDamage())activatePylon();}
        public void requestMagma(int center,int radius){if(!started||pendingMode!=0||magmaCooldown>0)return;Level l=Dungeon.level;ArrayList<Integer> hot=new ArrayList<>();for(int p:square(l,center,radius))if(l.map[p]==Terrain.STASIS_MAGMA)hot.add(p);int[] cells=hot.stream().mapToInt(Integer::intValue).toArray();if(cells.length==0||!FinalHazardAPI.canWarn(cells,3))return;pending=cells;pendingMode=3;magmaDelay=3;magmaCooldown=7;FinalHazardAPI.warn(cells,4);}
        @Override protected boolean act(){Level l=Dungeon.level;if(!ready()){spend(TICK);return true;}
            if(magmaCooldown>0)magmaCooldown--;
            if(pendingMode==3){if(--magmaDelay<=0){for(int p:pending)if(l.map[p]==Terrain.STASIS_MAGMA){TemporalStasisAPI.change(l,p,Terrain.MAGMA);Char c=Actor.findChar(p);if(c==Dungeon.hero&&!c.flying&&!c.isImmune(Burning.class))c.damage(AncientEncounterRules.MAGMA_STEP_DAMAGE,new TemporalStasisAPI.MagmaHeat());}FinalHazardAPI.clear(pending);pending=new int[0];pendingMode=0;}spend(TICK);return true;}
            if(invulnerable&&active()==null){invulnerable=false;activePylon=-1;phase++;}
            if(pendingMode!=0){int mode=pendingMode;pendingMode=0;if(mode==1){beam(this,pending,damageRoll()+10);for(int p:pending)if(l.passable[p]&&!l.solid[p])GameScene.add(Blob.seed(p,4,Fire.class));}else if(mode==2){areaHit(pending,this,damageRoll()+8);for(int p:pending){blastVisual(l,p);if(l.map[p]==Terrain.STASIS_MAGMA)TemporalStasisAPI.touch(l,p);}}pending=new int[0];spend(TICK);return true;}
            int choice=Random.Int(phase==1?4:phase==2?7:10);int target=Dungeon.hero.pos;
            switch(choice){
                case 0:case 1:if(magmaCooldown==0){for(int p:square(l,pos,2))if(l.map[p]==Terrain.MAGMA)TemporalStasisAPI.change(l,p,Terrain.STASIS_MAGMA);requestMagma(Random.Int(2)==0?target:pos,2);}break;
                case 2:for(int p:square(l,pos,3))if(Random.Int(3)==0&&breakWall(l,p))blastVisual(l,p);Dungeon.observe();break;
                case 3:if(range()<=1)areaHit(around(1),this,damageRoll());else step(false);break;
                case 4:if(!Tengu.throwBomb(this,Dungeon.hero)){spend(TICK);return true;}spend(TICK);return false;
                case 5:for(int p:square(l,target,1))if(l.passable[p]&&!l.solid[p])GameScene.add(Blob.seed(p,12,SmokeScreen.class));break;
                case 6:warn(TelegraphedAttackAPI.slash(l,pos,target,Math.max(l.width(),l.height())),1);break;
                case 7:requestMagma(target,2);break;
                case 8:for(int p:square(l,target,4))if(l.passable[p]&&!l.solid[p]&&Random.Int(4)==0){boolean wall=false;for(int q:AncientGeometry.neighbors8(l.width(),l.height(),p))if(l.solid[q])wall=true;if(wall)GameScene.add(Blob.seed(p,1,MagicalFireRoom.EternalFire.class));}break;
                case 9:for(int p:square(l,target,1))if(l.passable[p]&&!l.solid[p])GameScene.add(Blob.seed(p,8,Inferno.class));break;
                default:step(false);
            }spend(TICK);return true;
        }
        @Override public void die(Object cause){for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m instanceof Pylon){((Pylon)m).active=true;m.HP=0;m.alignment=Alignment.NEUTRAL;m.die(this);}Blob b=Dungeon.level.blobs.get(MagicalFireRoom.EternalFire.class);if(b!=null)b.fullyClear();super.die(cause);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("miner_phase",phase);b.put("magma_delay",magmaDelay);b.put("magma_cooldown",magmaCooldown);b.put("miner_invulnerable",invulnerable);b.put("miner_pylon",activePylon);b.put("pylon_cells",pylonCells);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase=b.getInt("miner_phase");magmaDelay=b.getInt("magma_delay");magmaCooldown=b.getInt("magma_cooldown");invulnerable=b.getBoolean("miner_invulnerable");activePylon=b.getInt("miner_pylon");pylonCells=b.getIntArray("pylon_cells");}
    }
}
