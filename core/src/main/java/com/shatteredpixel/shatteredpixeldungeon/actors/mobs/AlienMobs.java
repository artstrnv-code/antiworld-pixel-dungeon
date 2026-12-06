// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.Beam;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AlienSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJDollar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
/** The droids share movement, warning and laser behavior, not independent copies of the actor loop. */
public final class AlienMobs {
    private AlienMobs(){}
    private static final int[][] DIR={{0,-1},{1,-1},{1,0},{1,1},{0,1},{-1,1},{-1,0},{-1,-1}};
    public abstract static class Droid extends HardMobs.Base {
        protected int direction=-1,warning;
        protected int[] pending=new int[0];
        {properties.add(Property.INORGANIC);immunities.add(Poison.class);state=WANDERING;viewDistance=8;}
        protected boolean step(boolean contact){
            Level l=Dungeon.level;if(direction<0)direction=Random.Int(8);int old=pos;
            for(int i=0;i<8;i++){int d=i==0?direction:(direction+i)%8;int x=pos%l.width()+DIR[d][0],y=pos/l.width()+DIR[d][1];if(x<=0||y<=0||x>=l.width()-1||y>=l.height()-1)continue;int p=x+y*l.width();if(!(l.passable[p]||l.avoid[p])||l.solid[p]||l.pit[p])continue;Char ch=Actor.findChar(p);if(ch==Dungeon.hero&&contact){ch.damage(damageRoll(),this);direction=(d+4)%8;break;}if(ch!=null)continue;direction=d;move(p);break;}
            spend(TICK);return old==pos||moveSprite(old,pos);
        }
        protected int[] line(int dx,int dy,int radius,int width){Level l=Dungeon.level;return AlienGeometry.beam(pos,dx,dy,radius,width,l.width(),l.height(),p->l.solid[p]&&(!(this instanceof Guardian)||l.map[p]!=Terrain.ALIEN_SHELF));}
        protected void mark(int[] cells,int delay){for(int p:cells)GameScene.targetedCell(p,delay);}
        protected void fire(int[] cells,boolean melt){
            Level l=Dungeon.level;HashSet<Char> hits=new HashSet<>();for(int p:cells){if(melt&&l.map[p]==Terrain.ALIEN_SHELF){Level.set(p,Terrain.EMPTY_DECO,l);GameScene.updateMap(p);}Char ch=Actor.findChar(p);if(ch!=null&&ch!=this&&ch.alignment!=alignment&&hits.add(ch))ch.damage(damageRoll(),this);}
            if(!(this instanceof Aimed)&&sprite!=null&&sprite.parent!=null){
                // Draw each hit tile along the real beam direction, including each of the boss's three lanes.
                for(int p:cells)if(l.heroFOV[p]){
                    int dx=Integer.signum(p%l.width()-pos%l.width()),dy=Integer.signum(p/l.width()-pos/l.width());
                    if(this instanceof Guardian){Guardian g=(Guardian)this;dx=g.aimDx;dy=g.aimDy;}
                    float scale=8f/Math.max(1,Math.max(Math.abs(dx),Math.abs(dy)));
                    com.watabou.utils.PointF a=DungeonTilemap.tileCenterToWorld(p),b=DungeonTilemap.tileCenterToWorld(p);
                    a.x-=scale*dx;a.y-=scale*dy;b.x+=scale*dx;b.y+=scale*dy;
                    sprite.parent.add(new Beam.DeathRay(a,b));
                }
            }
            if(melt){l.cleanWalls();Dungeon.observe();}
        }
        protected boolean pendingShot(){if(warning<=0)return false;if(--warning==0){fire(pending,false);pending=new int[0];}spend(TICK);return true;}
        @Override public void beckon(int p){}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("alien_dir",direction);b.put("alien_warning",warning);b.put("alien_pending",pending);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);direction=b.getInt("alien_dir");warning=b.getInt("alien_warning");pending=b.getIntArray("alien_pending");}
    }
    public static class Rolling extends Droid {
        {spriteClass=AlienSprite.Rolling.class;stats(45,8,14,20,12,4,8,28);}
        @Override protected boolean act(){if(paralysed>0||rooted){spend(TICK);return true;}return step(true);}
    }
    public static class Linear extends Droid {
        {spriteClass=AlienSprite.Linear.class;stats(38,10,19,24,14,3,9,28);flying=true;}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(pendingShot())return true;Level l=Dungeon.level;int dx=Dungeon.hero.pos%l.width()-pos%l.width(),dy=Dungeon.hero.pos/l.width()-pos/l.width();if(++turns%2==0&&seesHero()&&(dx==0||dy==0||Math.abs(dx)==Math.abs(dy))&&(dx!=0||dy!=0)){pending=line(Integer.signum(dx),Integer.signum(dy),0,0);warning=1;mark(pending,1);spend(TICK);return true;}return step(false);}
    }
    public static class Aimed extends Droid {
        {spriteClass=AlienSprite.Aimed.class;stats(46,6,12,25,15,3,10,28);flying=true;}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(++turns%3==0&&seesHero()){Ballistica b=new Ballistica(pos,Dungeon.hero.pos,Ballistica.PROJECTILE);fire(new int[]{b.collisionPos},false);if(sprite!=null&&sprite.parent!=null)sprite.parent.add(new Beam.DeathRay(DungeonTilemap.tileCenterToWorld(pos),DungeonTilemap.tileCenterToWorld(b.collisionPos)));spend(TICK);return true;}return step(false);}
    }
    public static class Scatter extends Droid {
        {spriteClass=AlienSprite.Scatter.class;stats(80,12,21,25,10,6,13,28);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(pendingShot())return true;if(++turns%4==0){LinkedHashSet<Integer> cs=new LinkedHashSet<>();int start=Random.Int(2);for(int i=start;i<8;i+=2)for(int p:line(DIR[i][0],DIR[i][1],0,0))cs.add(p);pending=cs.stream().mapToInt(Integer::intValue).toArray();warning=1;mark(pending,1);spend(TICK);return true;}return step(false);}
    }
    public static class Guardian extends Droid implements MultiCellBody {
        private Object lastAreaSource;
        private float lastAreaTime=Float.NaN;
        private int aimDx=1,aimDy=0,phaseTurns,logDelay;
        private boolean emergency;
        {
            spriteClass=AlienSprite.Guardian.class;
            stats(AlienGuardianProtocol.HEALTH,24,38,30,10,8,40,30);
            properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);
            // Same control-effect protections as DM-300, in addition to BOSS/INORGANIC.
            immunities.add(Sleep.class);immunities.add(MagicalSleep.class);
            Collections.addAll(resistances,Terror.class,Charm.class,Vertigo.class,Cripple.class,
                    Chill.class,Frost.class,Roots.class,Slow.class,Paralysis.class);
        }
        @Override public int[] occupied(Level l){return AlienGeometry.square(pos,2,l.width(),l.height());}
        private boolean fits(int p){
            Level l=Dungeon.level;int[] cs=AlienGeometry.square(p,2,l.width(),l.height());
            if(cs.length!=25)return false;
            for(int c:cs){if(!l.insideMap(c)||l.solid[c]||!l.passable[c]||l.getTransition(c)!=null)return false;Char a=Actor.findChar(c);if(a!=null&&a!=this)return false;}
            return true;
        }
        private boolean shift(int dx,int dy){
            Level l=Dungeon.level;int x=pos%l.width()+dx,y=pos/l.width()+dy;
            if(x<0||x>=l.width()||y<0||y>=l.height()||(dx==0&&dy==0))return false;
            int p=x+y*l.width();if(!fits(p))return false;
            int old=pos;super.move(p,false);
            if(sprite!=null){sprite.place(pos);sprite.visible=visible(l,l.heroFOV);}
            return old!=pos;
        }
        @Override public void move(int p,boolean travelling){if(fits(p))super.move(p,travelling);}
        private void recoil(){
            int scale=Math.max(Math.abs(aimDx),Math.abs(aimDy));
            if(scale>0)shift(-Integer.signum(aimDx)*(int)Math.round(Math.abs(aimDx)/(double)scale),
                    -Integer.signum(aimDy)*(int)Math.round(Math.abs(aimDy)/(double)scale));
        }
        private void aim(Level l,int dx,int dy){
            aimDx=dx==0&&dy==0?1:dx;aimDy=dy;
            pending=AlienGeometry.aimedBeam(pos,aimDx,aimDy,2,1,l.width(),l.height(),
                    p->l.solid[p]&&l.map[p]!=Terrain.ALIEN_SHELF);
            warning=2;mark(pending,warning);
        }
        private void reinforce(int amount,int cap){
            Level l=Dungeon.level;int count=0;for(Mob m:l.mobs)if(m instanceof Droid&&m!=this)count++;
            int spawned=0;
            for(int i=0;i<amount&&count<cap;i++){
                // The 5x5 footprint and steel shelving leave few cells within the old radius of 3.
                ArrayList<Integer> cells=new ArrayList<>();
                for(int p=0;p<l.length();p++)if(l.distance(pos,p)<=8&&HardBestiary.free(l,p,true))cells.add(p);
                if(cells.isEmpty())for(int p=0;p<l.length();p++)if(HardBestiary.free(l,p,true))cells.add(p);
                if(cells.isEmpty())break;
                HardBestiary.add(l,((AlienLevel)l).createMob(),Random.element(cells),true);count++;spawned++;
            }
            if(spawned>0)GLog.w(Messages.get(this,"reinforce"));
        }
        private void enterEmergency(){
            if(emergency)return;
            HP=AlienGuardianProtocol.PHASE_HEALTH;emergency=true;phaseTurns=0;logDelay=Random.IntRange(3,5);
            warning=0;pending=new int[0];
            GLog.n(Messages.get(this,"alarm"));
        }
        private void warnBlasts(){
            Level l=Dungeon.level;LinkedHashSet<Integer> centers=new LinkedHashSet<>(),cells=new LinkedHashSet<>();
            ArrayList<Integer> candidates=new ArrayList<>();
            for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!occupies(l,p))candidates.add(p);
            // One blast aims at the hero's current position, the others are scattered through the arena.
            if(candidates.remove(Integer.valueOf(Dungeon.hero.pos)))centers.add(Dungeon.hero.pos);
            int n=Random.IntRange(4,6);
            while(centers.size()<n&&!candidates.isEmpty())centers.add(candidates.remove(Random.Int(candidates.size())));
            for(int center:centers)for(int p:AlienGeometry.square(center,1,l.width(),l.height()))
                if(!l.solid[p]&&!occupies(l,p))cells.add(p);
            pending=cells.stream().mapToInt(Integer::intValue).toArray();
            warning=AlienGuardianProtocol.BLAST_DELAY;mark(pending,warning);
        }
        private void detonate(){
            Level l=Dungeon.level;HashSet<Char> hits=new HashSet<>();
            Sample.INSTANCE.play(Assets.Sounds.BLAST);
            for(int p:pending){
                if(l.heroFOV[p])CellEmitter.center(p).burst(BlastParticle.FACTORY,4);
                Char ch=Actor.findChar(p);
                if(ch!=null&&ch!=this&&ch.alignment!=alignment&&hits.add(ch))ch.damage(Random.NormalIntRange(20,30),this);
            }
            pending=new int[0];
        }
        private boolean emergencyAct(){
            phaseTurns++;
            if(warning>0){if(--warning==0)detonate();else mark(pending,warning);}
            if((phaseTurns-1)%AlienGuardianProtocol.BLAST_PERIOD==0&&warning==0)warnBlasts();
            if((phaseTurns-1)%AlienGuardianProtocol.SUMMON_PERIOD==0)reinforce(Random.IntRange(1,2),AlienGuardianProtocol.EMERGENCY_CAP);
            if(--logDelay<=0){GLog.w(AlienGuardianProtocol.log(Random.Int(AlienGuardianProtocol.logCount())));logDelay=Random.IntRange(3,5);}
            spend(TICK);return true;
        }
        @Override protected boolean act(){
            BossHealthBar.assignBoss(this);if(!Dungeon.level.locked)Dungeon.level.seal();
            if(!emergency&&HP<=AlienGuardianProtocol.PHASE_HEALTH)enterEmergency();
            // The alarm must perform at least one action even after a giant hit or stun.
            if(emergency&&phaseTurns==0)return emergencyAct();
            if(paralysed>0){if(warning>0)mark(pending,warning);spend(TICK);return true;}
            if(emergency)return emergencyAct();
            if(warning>0){
                if(--warning==0){fire(pending,true);pending=new int[0];recoil();}else mark(pending,warning);
                spend(TICK);return true;
            }
            Level l=Dungeon.level;
            int dx=Dungeon.hero.pos%l.width()-pos%l.width(),dy=Dungeon.hero.pos/l.width()-pos/l.width();turns++;
            if(turns%5==0)reinforce(2,AlienGuardianProtocol.FIRST_PHASE_CAP);
            else if(turns%2==0)aim(l,dx,dy);
            else if(!rooted)shift(Integer.signum(dx),Integer.signum(dy));
            spend(TICK);return true;
        }
        @Override public boolean isInvulnerable(Class effect){return (emergency&&phaseTurns==0)||super.isInvulnerable(effect);}
        @Override protected int minimumHealthAfterDamage(){return AlienGuardianProtocol.healthFloor(emergency,phaseTurns>0);}
        @Override protected float directBossResistance(Class effect){
            // Phase II: 50% base multiplier for every damage/effect source, replacing
            // the usual 25% direct-hit protection. Specific immunities/resists still apply.
            return emergency?AlienGuardianProtocol.EMERGENCY_RESISTANCE:super.directBossResistance(effect);
        }
        @Override public void damage(int n,Object src){
            if(src==null)return;
            if(n<0){if(!emergency&&HP<=AlienGuardianProtocol.PHASE_HEALTH)enterEmergency();else if(emergency&&phaseTurns==0)HP=AlienGuardianProtocol.PHASE_HEALTH;return;}
            if(!isAlive()||(emergency&&phaseTurns==0))return;
            // An area effect can visit multiple cells of the same 5x5 body.
            if(!(src instanceof Char)){float now=Actor.now();if(src==lastAreaSource&&now==lastAreaTime)return;lastAreaSource=src;lastAreaTime=now;}
            super.damage(n,src);
            if(!emergency&&HP<=AlienGuardianProtocol.PHASE_HEALTH)enterEmergency();
        }
        @Override public void die(Object cause){
            // Direct kill effects also must respect the transition.
            if(!emergency){enterEmergency();return;}
            if(phaseTurns==0){HP=AlienGuardianProtocol.PHASE_HEALTH;return;}
            super.die(cause);if(Dungeon.level instanceof AlienLevel.Arena)((AlienLevel.Arena)Dungeon.level).victory();
        }
        @Override public void storeInBundle(Bundle b){
            super.storeInBundle(b);b.put("alien_aim_dx",aimDx);b.put("alien_aim_dy",aimDy);
            b.put("alien_emergency",emergency);b.put("alien_phase_turns",phaseTurns);b.put("alien_log_delay",logDelay);
        }
        @Override public void restoreFromBundle(Bundle b){
            super.restoreFromBundle(b);
            // Existing ALPHA36 guardians keep their lost HP, but gain the new maximum.
            if(!b.contains("alien_emergency")&&HT==380){HT=AlienGuardianProtocol.HEALTH;HP+=HT-380;}
            emergency=b.getBoolean("alien_emergency");phaseTurns=b.getInt("alien_phase_turns");logDelay=b.getInt("alien_log_delay");
            if(b.contains("alien_aim_dx")){aimDx=b.getInt("alien_aim_dx");aimDy=b.getInt("alien_aim_dy");}
            else if(direction>=0&&direction<DIR.length){aimDx=DIR[direction][0];aimDy=DIR[direction][1];}
            // Old warnings were generated with the obsolete eight-direction geometry.
            if(!b.contains("alien_aim_dx")){warning=0;pending=new int[0];}
        }
    }
    public static class Terminal extends NPC {
        {spriteClass=AlienSprite.Terminal.class;properties.add(Property.IMMOVABLE);properties.add(Property.OBJECT);properties.add(Property.INORGANIC);}
        @Override public boolean reset(){return true;}
        @Override protected boolean act(){if(Dungeon.level.heroFOV[pos])com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary.setSeen(getClass());spend(TICK);return true;}
        @Override public void damage(int n,Object source){}
        @Override public boolean interact(Char c){if(c!=Dungeon.hero)return false;WndJDollar.open(this);return true;}
    }
    public static class Spikes extends Trap {{color=GREY;shape=GRILL;}@Override public void activate(){Char c=Actor.findChar(pos);if(c!=null&&!c.flying)c.damage(Random.NormalIntRange(8,14),this);}}
    public static class GasTrap extends Trap {{color=YELLOW;shape=WAVES;}@Override public void activate(){GameScene.add(Blob.seed(pos,65,HydrogenSulfide.class));}}
}
