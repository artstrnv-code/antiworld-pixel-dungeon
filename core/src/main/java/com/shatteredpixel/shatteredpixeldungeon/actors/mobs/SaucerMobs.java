// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AlienSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.*;
/** Region enemies share movement, targeting and persistent telegraphs. */
public final class SaucerMobs {
    private SaucerMobs(){}
    public abstract static class Enemy extends HardMobs.Base {
        protected int[] pending=new int[0];protected int mode,wait;private int investigate=-1;
        {viewDistance=10;state=HUNTING;}
        protected boolean visibleHero(){refreshVision();return Dungeon.hero!=null&&Dungeon.hero.isAlive()&&Dungeon.hero.invisible<=0&&fieldOfView[Dungeon.hero.pos];}
        protected boolean pursue(boolean melee){if(!visibleHero()){if(investigate>=0&&pos!=investigate&&!rooted){int old=pos;if(getCloser(investigate)){spend(1f/speed());return moveSprite(old,pos);}}investigate=-1;return wander();}if(melee&&Dungeon.level.adjacent(pos,Dungeon.hero.pos)){attack(Dungeon.hero);spend(TICK);return true;}int old=pos;if(!rooted&&getCloser(Dungeon.hero.pos)){spend(1f/speed());return moveSprite(old,pos);}spend(TICK);return true;}
        @Override public void beckon(int p){super.beckon(p);investigate=p;}
        protected void warn(int[] cells,int type){pending=cells;mode=type;for(int p:cells)GameScene.targetedCell(p,type==4?0x39FF66:0xFF3333,2);}
        protected void fx(int p,String file){if(!Dungeon.level.heroFOV[p])return;com.watabou.noosa.Image im=new com.watabou.noosa.Image("effects/alien_"+file+".png"){
            float left=.3f;@Override public void update(){super.update();left-=com.watabou.noosa.Game.elapsed;alpha(Math.max(0,left/.3f));if(left<=0)killAndErase();}};
            im.point(com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileToWorld(p));GameScene.effect(im);}
        protected int dx(int p){return p%Dungeon.level.width()-pos%Dungeon.level.width();}protected int dy(int p){return p/Dungeon.level.width()-pos/Dungeon.level.width();}
        protected int[] rayCells(int p,boolean bones){Level l=Dungeon.level;return AlienGeometry.aimedBeam(pos,dx(p),dy(p),0,0,l.width(),l.height(),c->l.solid[c]&&!(bones&&(l.map[c]==Terrain.SAUCER_GLASS||l.map[c]==Terrain.SAUCER_PANEL)));}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("saucer_pending",pending);b.put("saucer_mode",mode);b.put("saucer_wait",wait);b.put("saucer_investigate",investigate);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);pending=b.getIntArray("saucer_pending");mode=b.getInt("saucer_mode");wait=b.getInt("saucer_wait");investigate=b.contains("saucer_investigate")?b.getInt("saucer_investigate"):-1;}
    }
    public static class Crawler extends Enemy {
        {spriteClass=AlienSprite.Crawler.class;stats(75,18,28,28,15,5,12,32);baseSpeed=1.7f;properties.add(Property.UNDEAD);}
        @Override protected boolean act(){if(paralysed>0||rooted){spend(TICK);return true;}Level l=Dungeon.level;if(mode!=0){for(int p:pending){if(!l.passable[p]||l.solid[p])break;Char c=Actor.findChar(p);if(c!=null){if(c!=this&&c.alignment!=alignment)c.damage(damageRoll(),this);break;}move(p,false);}if(sprite!=null)sprite.place(pos);mode=0;pending=new int[0];wait=2;spend(TICK);return true;}
            if(wait>0)wait--;if(wait==0&&visibleHero()){int x=dx(Dungeon.hero.pos),y=dy(Dungeon.hero.pos);if((x!=0||y!=0)&&(x==0||y==0||Math.abs(x)==Math.abs(y))){warn(rayCells(Dungeon.hero.pos,false),1);spend(2*TICK);return true;}}return pursue(true);}
    }
    public static class Jumper extends Enemy {
        {spriteClass=AlienSprite.Jumper.class;stats(85,15,26,30,16,5,13,32);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}Level l=Dungeon.level;if(mode!=0){if(!rooted&&pending.length>0){int p=pending[0];if(HardBestiary.free(l,p,true)){int old=pos;move(p,false);if(sprite!=null)sprite.place(pos);}else if(Actor.findChar(p)==Dungeon.hero){for(int q:AlienGeometry.square(p,1,l.width(),l.height()))if(HardBestiary.free(l,q,true)){int old=pos;move(q,false);if(sprite!=null)sprite.place(pos);break;}}}mode=0;wait=3;spend(TICK);return true;}
            if(wait>0)wait--;if(wait==0&&!rooted&&visibleHero()&&l.distance(pos,Dungeon.hero.pos)>2){warn(new int[]{Dungeon.hero.pos},1);spend(2*TICK);return true;}return pursue(true);}
    }
    public static class Spitter extends Enemy {
        {spriteClass=AlienSprite.Spitter.class;stats(68,34,52,28,12,4,13,32);properties.add(Property.UNDEAD);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(mode!=0){Level l=Dungeon.level;for(int p:pending){if(l.solid[p]&&!SaucerTerrain.breakAt(l,p,true))break;fx(p,"bone_projectile");Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){ch.damage(damageRoll(),this);break;}}mode=0;pending=new int[0];wait=2;spend(TICK);return true;}if(wait>0)wait--;if(wait==0&&visibleHero()&&pos!=Dungeon.hero.pos){warn(rayCells(Dungeon.hero.pos,true),1);spend(2*TICK);return true;}return pursue(false);}
    }
    public static class Builder extends Enemy {
        {spriteClass=AlienSprite.Builder.class;stats(80,10,17,25,12,8,10,32);properties.add(Property.INORGANIC);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}Level l=Dungeon.level;if(mode!=0){if(wait<pending.length){SaucerTerrain.build(l,pending[wait++],Terrain.SAUCER_METAL);spend(TICK);return true;}mode=0;wait=5;pending=new int[0];}
            if(wait>0)wait--;if(wait==0&&turns<3&&visibleHero()){turns++;int h=Dungeon.hero.pos,x=dx(h),y=dy(h);int center=h-Integer.signum(Math.abs(x)>=Math.abs(y)?x:0)-Integer.signum(Math.abs(y)>Math.abs(x)?y:0)*l.width();int step=Math.abs(x)>=Math.abs(y)?l.width():1;pending=new int[]{center,center-step,center+step};mode=1;wait=0;spend(TICK);return true;}return pursue(false);}
    }
    public static class Vendor extends Enemy {
        {spriteClass=AlienSprite.Vendor.class;stats(40,0,0,0,8,2,8,32);properties.add(Property.INORGANIC);}
        @Override protected boolean act(){if(paralysed>0){spend(TICK);return true;}if(visibleHero()&&Dungeon.level.distance(pos,Dungeon.hero.pos)<=2){int center=pos;Level l=Dungeon.level;die(this);new Bomb().explode(center);for(Char ch:new ArrayList<Char>(Actor.chars()))if(ch.isAlive()&&l.distance(center,ch.pos)<=2&&ch.pos!=center){Ballistica b=new Ballistica(center,ch.pos,Ballistica.WONT_STOP);int i=b.path.indexOf(ch.pos);if(i>=0&&i+1<b.path.size())WandOfBlastWave.throwChar(ch,new Ballistica(ch.pos,b.path.get(i+1),Ballistica.MAGIC_BOLT),2,false,false,this);}spend(TICK);return true;}return pursue(false);}
    }
    public static class Commander extends Enemy implements MultiCellBody {
        private boolean phase2;private int fistID=-1;private transient Object lastSource;private transient float lastHitTime=Float.NaN;
        {spriteClass=AlienSprite.Commander.class;stats(1200,24,38,34,10,8,50,35);properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);properties.add(Property.UNDEAD);}
        @Override public int[] occupied(Level l){return AlienGeometry.square(pos,2,l.width(),l.height());}
        @Override protected boolean act(){Level l=Dungeon.level;BossHealthBar.assignBoss(this);if(!l.locked)l.seal();if(!phase2&&HP<=HT/5)phase2=true;
            if(paralysed>0){spend(TICK);return true;}
            if(mode!=0){int old=mode;mode=0;HashSet<Char> hits=new HashSet<>();for(int p:pending){if(old==4){GameScene.add(Blob.seed(p,35,CosmoliteGas.class));continue;}Char ch=Actor.findChar(p);if(ch!=null&&ch!=this&&hits.add(ch))ch.damage(old==3?40:damageRoll(),this);if(old==1&&l.heroFOV[p]){com.watabou.utils.PointF a=com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap.tileCenterToWorld(p),b=new com.watabou.utils.PointF(a.x+8,a.y);GameScene.effect(new com.shatteredpixel.shatteredpixeldungeon.effects.Beam.DeathRay(a,b));}if(old==5){fx(p,"fireball");GameScene.add(Blob.seed(p,5,Fire.class));}}
                if(old==3&&pending.length>0){int p=pending[pending.length/2];for(int q:AlienGeometry.square(p,1,l.width(),l.height()))if(HardBestiary.free(l,q,true)){Fist f=new Fist();f.owner=id();HardBestiary.add(l,f,q,true);fistID=f.id();break;}}
                pending=new int[0];spend(TICK);return true;}
            int target=Dungeon.hero.pos;if(phase2&&Random.Int(4)==0){int p=target+Random.IntRange(-3,3)+Random.IntRange(-3,3)*l.width();if(l.insideMap(p)&&l.passable[p])target=p;}
            if(phase2&&turns%2==0){GameScene.add(Blob.seed(pos,15,CosmoliteGas.class));for(int i=0;i<3;i++){int p=Random.Int(l.length());if(l.insideMap(p)&&l.passable[p]&&!l.solid[p])GameScene.add(Blob.seed(p,24,CosmoliteGas.class));}}
            int action=(turns++)%(phase2?7:5);
            if(action==0){warn(AlienGeometry.aimedBeam(pos,dx(target),dy(target),2,1,l.width(),l.height(),p->l.solid[p]),1);}
            else if(action==1){for(int p:AlienGeometry.aimedBeam(pos,dx(target),dy(target),2,0,l.width(),l.height(),c->l.solid[c])){Char ch=Actor.findChar(p);if(ch!=null&&ch!=this){ch.damage(damageRoll(),this);break;}}}
            else if(action==2){for(int p:AlienGeometry.square(target,1,l.width(),l.height()))if(HardBestiary.free(l,p,true)&&l.distance(p,pos)>3){Tengu.ShockerAbility shock=Buff.append(this,Tengu.ShockerAbility.class);shock.shockerPos=p;l.drop(new Tengu.ShockerAbility.ShockerItem(),p).sprite.drop();break;}}
            else if(action==3){for(int x=-2;x<=2;x++)SaucerTerrain.build(l,pos+3*l.width()+x,Terrain.SAUCER_GLASS);}
            else if(action==4){warn(AlienGeometry.square(target,1,l.width(),l.height()),3);}
            else if(action==5){warn(AlienGeometry.square(target,1,l.width(),l.height()),4);}
            else {warn(AlienGeometry.square(target,1,l.width(),l.height()),5);}
            spend(mode != 0 ? 2*TICK : TICK);return true;}
        @Override protected int minimumHealthAfterDamage(){return phase2?0:HT/5;}
        @Override public void damage(int n,Object src){if(src==null)return;if(!(src instanceof Char)){float now=Actor.now();if(lastSource==src&&lastHitTime==now)return;lastSource=src;lastHitTime=now;}// Both direct and fist-transferred damage enter this method; gas retains its original damage.
            if (!(src instanceof com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cosmolite) && n>0) n=Math.max(1,Math.round(n*.65f));
            super.damage(n,src);if(!phase2&&HP<=HT/5){phase2=true;mode=0;pending=new int[0];}}
        @Override public void die(Object cause){if(!phase2){phase2=true;HP=HT/5;return;}super.die(cause);if(Dungeon.level instanceof SaucerLevel.Arena)((SaucerLevel.Arena)Dungeon.level).victory();}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("commander_phase",phase2);b.put("commander_fist",fistID);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase2=b.getBoolean("commander_phase");fistID=b.getInt("commander_fist");}
    }
    public static class Fist extends Enemy {
        int owner;private int life=2;
        {spriteClass=AlienSprite.Fist.class;stats(10000,0,0,0,0,0,0,0);properties.add(Property.IMMOVABLE);properties.add(Property.INORGANIC);}
        @Override protected boolean act(){if(--life<0||!(Actor.findById(owner) instanceof Commander)){alignment=Alignment.NEUTRAL;die(this);}else spend(TICK);return true;}
        @Override public void damage(int n,Object src){Actor a=Actor.findById(owner);if(a instanceof Commander)((Commander)a).damage(n,src);}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("fist_owner",owner);b.put("fist_life",life);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);owner=b.getInt("fist_owner");life=b.getInt("fist_life");}
    }
}
