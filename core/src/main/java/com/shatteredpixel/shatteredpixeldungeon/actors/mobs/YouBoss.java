// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.MirrorContent;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MirrorSprites;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndMessage;
import com.watabou.utils.*;
import java.util.ArrayList;
/** Reflection boss: phase one forms last four turns; phase two abilities are independent of form. */
public class YouBoss extends Mob {
    private static final String[] GLITCH={"у вас остались нераспределенные РѕС‡РєРё Р±РѕР»Рё","вы спускакетесь на первый этажээтажэтажэтажээтажэтажэтажээтажэтаж","вы выигр���","0YHRgtC+0YfQvdCw0Y8g0LrRgNGL0YHQsCDRg9C80LjRgNCw0LXRgg==","╫┘ ╬┼ ╙╒▌┼╙╘╫╒┼╘┼ вы"};
    private static final String[] END={"вы, похоже, уничтожили само подземелье","более никто вам не помешает","но вы...","вы заперты в зазеркалье навсегда","или нет?"};
    private int phase=1, form=0, turns=0, actions=0;private boolean started,defeated; private int intermissionAction; private boolean intermissionObserved;
    {spriteClass=MirrorSprites.You.class;HP=HT=2880;defenseSkill=38;EXP=0;maxLvl=30;properties.add(Property.BOSS);state=SLEEPING;}
    public int musicPhase(){return started?phase:0;}
    private void start(){if(started)return;started=true;form=Random.Int(6);state=HUNTING;BossHealthBar.assignBoss(this);Dungeon.level.seal();syncArt();Dungeon.level.playLevelMusic();}
    @Override public void notice(){super.notice();start();}
    @Override public int attackSkill(Char target){return 48;}
    @Override public int damageRoll(){return Random.NormalIntRange(30,48);}
    @Override public int drRoll(){return super.drRoll()+Random.IntRange(5,12);}
    @Override public boolean isInvulnerable(Class effect){return intermission()||super.isInvulnerable(effect);}
    private void syncArt(){if(sprite instanceof MirrorSprites.You)((MirrorSprites.You)sprite).form(phase==2?6:form);}
    @Override public void updateSpriteState(){super.updateSpriteState();syncArt();if(phase==0 && started){if(sprite!=null)sprite.visible=false;}else if(started&&!defeated)BossHealthBar.assignBoss(this);}
    @Override public void damage(int dmg,Object src){if(defeated || (started && phase==0))return;start();int before=HP;if(phase==1){super.damage(dmg,src);if(HP<=0 && phase==1)falseDeath();extendLock(before);return;}super.damage(dmg,src);extendLock(before);}
    /** A living sentinel keeps the arena sealed and prevents kill callbacks. */
    private void falseDeath(){if(phase!=1)return;phase=0;HP=1;intermissionAction=Dungeon.hero.apdActions;intermissionObserved=false; if(sprite instanceof MirrorSprites.You)((MirrorSprites.You)sprite).falseDeath(); com.watabou.noosa.audio.Music.INSTANCE.fadeOut(1f,()->{if(intermission())com.watabou.noosa.audio.Music.INSTANCE.stop();});}
    public boolean intermission(){return started&&phase==0;}
    private void extendLock(int before){LockedFloor lock=Dungeon.hero.buff(LockedFloor.class);if(lock!=null)lock.addTime(Math.max(0,before-HP));}
    @Override protected boolean act(){
        if(intermission()){if(!intermissionObserved){intermissionObserved=true;intermissionAction=Dungeon.hero.apdActions;}else if(Dungeon.hero.apdActions>intermissionAction){phase=2;HP=HT;syncArt();if(sprite!=null){sprite.visible=true;sprite.idle();sprite.flash();}BossHealthBar.assignBoss(this);Dungeon.level.playLevelMusic();}spend(TICK);return true;}
        if(!started||paralysed>0||!Dungeon.hero.isAlive())return super.act();
        if(phase==1){if(turns++>=4){turns=1;form=com.shatteredpixel.shatteredpixeldungeon.content.MirrorRules.nextForm(form,Random.Int(5));syncArt();}if(Random.Int(6)==0)GLog.i(GLITCH[Random.Int(GLITCH.length)]);}
        int move=phase==2?Random.Int(6):form;
        if(phase==2&&Random.Int(4)==0){summon(true);spend(TICK);return true;}
        if((actions++%2)==0&&ability(move)){
            spend(TICK);
            if(sprite!=null&&sprite.visible&&Dungeon.hero.isAlive()){
                sprite.zap(Dungeon.hero.pos,()->{sprite.idle();next();});return false;
            }
            return true;
        }
        return super.act();
    }
    private boolean line(){return new Ballistica(pos,Dungeon.hero.pos,Ballistica.MAGIC_BOLT).collisionPos==Dungeon.hero.pos;}
    private void hurt(int lo,int hi,Object source){Dungeon.hero.damage(Random.NormalIntRange(lo,hi),source);if(!Dungeon.hero.isAlive())Dungeon.fail(this);}
    private boolean ability(int n){
        int target=Dungeon.hero.pos;int dist=Dungeon.level.distance(pos,target);
        switch(n){
            case 0: if(dist<=6){ArrayList<Integer> cells=DifficultyAPI.freeCells(target,1);if(!cells.isEmpty()){int p=cells.get(0);move(p,false);if(sprite!=null)sprite.place(p);for(Char c:new ArrayList<>(Actor.chars()))if(c!=this && c.alignment!=alignment && Dungeon.level.distance(pos,c.pos)<=1){c.damage(Random.NormalIntRange(32,48),this);if(c==Dungeon.hero&&!c.isAlive())Dungeon.fail(this);}return true;}}return false;
            case 1: if(!line())return false;hurt(25,42,new Warlock.DarkBolt());Buff.affect(Dungeon.hero,Burning.class).reignite(Dungeon.hero);return true;
            case 2: Buff.affect(this,Invisibility.class,2f);ArrayList<Integer> cells=DifficultyAPI.freeCells(target,2);if(!cells.isEmpty()){move(cells.get(0),false);if(sprite!=null)sprite.place(pos);}return true;
            case 3: if(!line())return false;attack(Dungeon.hero,1.1f,0f,1f);for(int p:DifficultyAPI.freeCells(target,2)){if(Random.Int(3)==0&&Dungeon.level.map[p]==Terrain.EMPTY){Dungeon.level.plant((Plant.Seed)Generator.randomUsingDefaults(Generator.Category.SEED),p);break;}}return true;
            case 4: Buff.prolong(this,Bless.class,5f);Buff.prolong(this,Adrenaline.class,5f);if(dist<=1)attack(Dungeon.hero);return true;
            default: return summon(false);
        }
    }
    private boolean summon(boolean random){int count=0;for(Mob m:Dungeon.level.mobs)if(m!=this&&m.alignment==Alignment.ENEMY)count++;if(count>=12)return false;ArrayList<Integer> cells=DifficultyAPI.freeCells(pos,5);if(cells.isEmpty())return false;for(int i=0;i<Math.min(2,Math.min(cells.size(),12-count));i++){Mob m=random?MirrorMobs.random():Random.Int(2)==0?new MirrorMobs.Ghost():new MirrorMobs.Bee();m.EXP=0;DifficultyAPI.spawn(m,cells.get(i));}return true;}
    @Override public void die(Object cause){if(defeated)return;if(phase==1){falseDeath();return;}if(intermission()){HP=1;return;}defeated=true;super.die(cause);if(!(Dungeon.level instanceof MirrorBossLevel))return;Dungeon.level.unseal();GameScene.bossSlain();RouteGame.bossDefeated(MirrorContent.BOSS);for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m.alignment==Alignment.ENEMY){m.EXP=0;m.destroy();if(m.sprite!=null)m.sprite.die();}
        for(String line:END)GLog.i(line);
        com.watabou.noosa.Game.runOnRenderThread(()->GameScene.show(new WndMessage(String.join("\n\n",END)){
            @Override public void hide(){super.hide();com.shatteredpixel.shatteredpixeldungeon.content.VoidRouteAPI.endingChoice(()->RouteGame.finish(MirrorContent.ENDING,YouBoss.this),()->{});}
        }));}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("phase",phase);b.put("form",form);b.put("turns",turns);b.put("actions",actions);b.put("started",started);b.put("intermissionAction",intermissionAction);b.put("intermissionObserved",intermissionObserved);b.put("alpha91",true);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);phase=b.getInt("phase");form=b.getInt("form");turns=b.getInt("turns");actions=b.getInt("actions");started=b.getBoolean("started");intermissionAction=b.getInt("intermissionAction");intermissionObserved=b.getBoolean("intermissionObserved");if(!b.getBoolean("alpha91")){HP=Math.max(1,(phase==1?HP-360:HP)*8);HT=2880;}}
}
