// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.JasgSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import java.util.*;
/** JASG entities run on the ordinary actor clock, including the sub-cell boss. */
public final class JasgMobs {
    private JasgMobs(){}
    public static Char snowball(int from,int to,Char source,int damage,int cold,boolean burning){
        Level l=Dungeon.level;if(l==null||from==to)return null;
        Ballistica ray=new Ballistica(from,to,Ballistica.PROJECTILE);int hit=ray.collisionPos;
        // Render a real snowball on the existing missile layer; visual callback does not advance the clock.
        if(hit!=from&&Dungeon.hero!=null&&Dungeon.hero.sprite!=null&&Dungeon.hero.sprite.parent!=null&&(l.heroFOV[from]||l.heroFOV[hit])){
            if(source!=null&&source.sprite!=null)source.sprite.zap(hit,()->{if(source.sprite!=null)source.sprite.idle();});
            ((com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite)Dungeon.hero.sprite.parent.recycle(com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite.class)).reset(from,hit,new SnowballVisual(),null);
        }
        if(l.heroFOV[hit])CellEmitter.center(hit).burst(SnowParticle.FACTORY,6);
        Char c=Actor.findChar(hit);if(c==null)c=targetAt(hit);
        if(c==null||c==source||!c.isAlive())return null;
        if(damage>0)c.damage(damage,source==null?new SnowClock():source);
        if(c.isAlive()){Buff.prolong(c,Chill.class,cold);if(burning&&!c.isImmune(AlchemistEffects.BurningCold.class)){Buff.prolong(c,AlchemistEffects.BurningCold.class,cold);Buff.affect(c,AlchemistEffects.ColdTicker.class);}}return c;
    }
    public static class SnowballVisual extends com.shatteredpixel.shatteredpixeldungeon.items.Item {{image=com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.JASG_SNOWBALL;}}
    public static class Strongman extends HardMobs.Base {
        {spriteClass=JasgSprite.Strongman.class;stats(65,0,0,0,0,3,3,14);properties.add(Property.IMMOVABLE);state=PASSIVE;}
        @Override protected boolean act(){spend(TICK);return true;}
        @Override public void beckon(int cell){}
    }
    public static class Thrower extends HardMobs.Base {
        {spriteClass=JasgSprite.Thrower.class;stats(26,2,5,15,6,1,4,14);state=HUNTING;properties.add(Property.IMMOVABLE);}
        protected boolean shot(){if(!seesHero())return false;snowball(pos,Dungeon.hero.pos,this,damageRoll(),4,false);return true;}
        @Override protected boolean act(){if(paralysed==0&&++turns%2==0)shot();spend(TICK);return true;}
        @Override public void beckon(int cell){}
    }
    public static class AdvancedThrower extends Thrower {
        {spriteClass=JasgSprite.Advanced.class;stats(35,3,6,17,8,2,5,14);}
        @Override protected boolean act(){if(paralysed==0&&turns%4==0&&seesHero()&&build(this)){turns++;spend(TICK);return true;}return super.act();}
    }
    public static class Fort extends HardMobs.Base {
        private int stage=1;
        {spriteClass=JasgSprite.Fort.class;stats(10,0,0,0,0,0,0,0);properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);properties.add(Property.STATIC);state=PASSIVE;}
        public void setStage(int n){int old=HT;stage=Math.max(1,Math.min(3,n));HT=JasgRules.fortHP(stage);HP=Math.min(HT,HP+Math.max(0,HT-old));if(sprite instanceof JasgSprite.Fort)((JasgSprite.Fort)sprite).stage(stage);}
        public int stage(){return stage;}
        @Override protected boolean act(){spend(TICK);return true;}
        @Override public void beckon(int cell){}
        @Override public void updateSpriteState(){super.updateSpriteState();if(sprite instanceof JasgSprite.Fort)((JasgSprite.Fort)sprite).stage(stage);}
        @Override public void rollToDropLoot(){}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("jasg_stage",stage);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);stage=Math.max(1,b.getInt("jasg_stage"));}
    }
    public static class WoodFort extends Fort {{spriteClass=JasgSprite.Wood.class;HP=HT=55;}}
    private static boolean build(Char builder){
        Level l=Dungeon.level;ArrayList<Integer> cs=new ArrayList<>();
        for(int o:PathFinder.NEIGHBOURS8){int c=builder.pos+o;if(!l.insideMap(c)||!l.passable[c]||l.solid[c]||l.getTransition(c)!=null||l.heaps.get(c)!=null)continue;Char at=Actor.findChar(c);
            if(at instanceof Fort&&!(at instanceof WoodFort)&&((Fort)at).stage()<3){Fort f=(Fort)at;f.setStage(f.stage()+1);return true;}
            if(at==null&&targetAt(c)==null)cs.add(c);
        }
        if(cs.isEmpty())return false;Fort f=new Fort();f.pos=Random.element(cs);GameScene.add(f);return true;
    }
    public static Player targetAt(int cell){if(!(Dungeon.level instanceof JasgBossLevel))return null;for(Mob m:Dungeon.level.mobs)if(m instanceof Player&&m.isAlive()&&((Player)m).occupies(cell))return (Player)m;return null;}
    public static class Player extends HardMobs.Base {
        private float x=Float.NaN,y=Float.NaN;
        {spriteClass=JasgSprite.Player.class;stats(155,3,7,20,9,2,12,15);properties.add(Property.BOSS);state=HUNTING;}
        public boolean hasCoordinates(){return !Float.isNaN(x);}
        public float fx(){return x;} public float fy(){return y;}
        public int[] occupied(){return hasCoordinates()?JasgRules.cells(x,y,Dungeon.level.width(),Dungeon.level.height()):new int[]{pos};}
        public boolean occupies(int c){for(int p:occupied())if(p==c)return true;return false;}
        private boolean valid(float nx,float ny){Level l=Dungeon.level;for(int c:JasgRules.cells(nx,ny,l.width(),l.height())){if(!l.insideMap(c)||!l.passable[c]||l.solid[c]||l.getTransition(c)!=null)return false;Char a=Actor.findChar(c);if(a!=null&&a!=this)return false;}return true;}
        private void drift(){Level l=Dungeon.level;float dx=Dungeon.hero.pos%l.width()-x,dy=Dungeon.hero.pos/l.width()-y;float length=(float)Math.sqrt(dx*dx+dy*dy);if(length<.001f)return;
            float direction=length>5?1:length<3?-1:0;float vx=direction==0?-dy:dx*direction,vy=direction==0?dx:dy*direction;
            if(Random.Int(2)==0&&direction==0){vx=-vx;vy=-vy;}
            float nx=x+vx/length*JasgRules.STEP,ny=y+vy/length*JasgRules.STEP;
            if(!valid(nx,ny)){nx=x-vy/length*JasgRules.STEP;ny=y+vx/length*JasgRules.STEP;}
            if(!valid(nx,ny))return;int p=Math.round(nx)+Math.round(ny)*l.width();if(p!=pos&&!AlchemistEffects.canMove(this,p))return;
            x=nx;y=ny;if(p!=pos)super.move(p,false);if(sprite instanceof JasgSprite.Player)((JasgSprite.Player)sprite).stride(pos);else if(sprite!=null)sprite.place(pos);
        }
        @Override public void move(int p,boolean travelling){super.move(p,travelling);x=pos%Dungeon.level.width();y=pos/Dungeon.level.width();}
        @Override protected boolean act(){if(!hasCoordinates()){x=pos%Dungeon.level.width();y=pos/Dungeon.level.width();}BossHealthBar.assignBoss(this);if(!Dungeon.level.locked)Dungeon.level.seal();if(paralysed==0){turns++;if(turns%4==0){if(build(this)){if(sprite!=null)sprite.operate(pos,()->{if(sprite!=null)sprite.idle();});}else if(!rooted)drift();}else if(turns%2==0&&seesHero())snowball(pos,Dungeon.hero.pos,this,damageRoll(),5,false);else if(!rooted)drift();}spend(TICK);return true;}
        @Override public void die(Object cause){if(!isAlive()&&Dungeon.level instanceof JasgBossLevel&&((JasgBossLevel)Dungeon.level).defeated())return;int at=pos;super.die(cause);if(Dungeon.level instanceof JasgBossLevel)((JasgBossLevel)Dungeon.level).victory(at);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);if(hasCoordinates()){b.put("jasg_x",x);b.put("jasg_y",y);}}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);x=b.contains("jasg_x")?b.getFloat("jasg_x"):Float.NaN;y=b.contains("jasg_y")?b.getFloat("jasg_y"):Float.NaN;}
    }
    public static class SnowClock extends Blob {
        private int turn;
        @Override protected void evolve(){System.arraycopy(cur,0,off,0,cur.length);for(int n:off)volume+=n;if(++turn%5!=0||Dungeon.hero==null||!Dungeon.hero.isAlive())return;
            Level l=Dungeon.level;int x=Dungeon.hero.pos%l.width(),y=Dungeon.hero.pos/l.width();boolean horizontal=Random.Int(2)==0;int lane=(horizontal?y:x)+Random.IntRange(-2,2);if(lane<2||lane>l.width()-3)return;
            int from=horizontal?2+lane*l.width():lane+2*l.width();int to=horizontal?l.width()-3+lane*l.width():lane+(l.height()-3)*l.width();if(Random.Int(2)==0){int t=from;from=to;to=t;}
            if(!l.solid[from])snowball(from,to,null,0,3,false);
        }
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("jasg_turn",turn);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);turn=b.getInt("jasg_turn");}
    }
    public static class Sign extends NPC {
        {spriteClass=JasgSprite.Sign.class;properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);properties.add(Property.OBJECT);}
        @Override public boolean reset(){return true;}
        @Override protected boolean act(){spend(TICK);return true;}
        @Override public void damage(int damage,Object source){}
        @Override public boolean interact(Char c){if(c!=Dungeon.hero)return false;GameScene.show(new WndOptions("Just a Snow Game",Messages.get(this,"advert"),Messages.get(this,"open"),Messages.get(this,"close")){@Override protected void onSelect(int index){if(index==0)ShatteredPixelDungeon.platform.openURI(JasgContent.URL);}});return true;}
    }
}
