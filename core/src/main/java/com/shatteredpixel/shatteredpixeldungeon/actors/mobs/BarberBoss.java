package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BarberSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Chained neutral encounter; one health bar, smoothly changing tactics. */
public class BarberBoss extends DinosaurMob {
    private boolean started, defeated;
    private int encounter, spoken, knifeDelay, teleportWait, specialWait;
    {spriteClass=BarberSprite.class;HP=HT=BarberRules.HP;low=20;high=30;accuracy=30;defenseSkill=12;EXP=0;maxLvl=30;state=PASSIVE;alignment=Alignment.NEUTRAL;properties.add(Property.BOSS);properties.add(Property.IMMOVABLE);}
    public boolean started(){return started;}
    @Override public boolean heroShouldInteract(){return false;}
    @Override public boolean reset(){return true;}
    @Override public void notice(){} // seeing the player never starts combat
    private void greet(){if(encounter>0)return;encounter=BarberMemory.encounter();int g=BarberRules.group(encounter);for(int i=1;i<=BarberRules.introCount(g);i++)yell(Messages.get(this,"intro"+g+"_"+i));}
    private void speak(int until){int g=BarberRules.group(encounter);while(spoken<Math.min(until,BarberRules.lineCount(g)))yell(Messages.get(this,"fight"+g+"_"+(++spoken)));}
    private void start(){if(started)return;greet();started=true;alignment=Alignment.ENEMY;applyInfinityScale();state=HUNTING;properties.remove(Property.IMMOVABLE);Dungeon.level.seal();BossHealthBar.assignBoss(this);if(sprite instanceof BarberSprite)((BarberSprite)sprite).release();}
    @Override public int defenseSkill(Char enemy){return started?super.defenseSkill(enemy):0;}
    @Override public int drRoll(){return Random.IntRange(3,8);}
    @Override public void damage(int n,Object source){if(defeated)return;if(!started)start();super.damage(n,source);if(!defeated){LockedFloor lock=Dungeon.hero.buff(LockedFloor.class);if(lock!=null)lock.addTime(Math.max(0,n));}}
    private void warn(){for(int p:warning)GameScene.targetedCell(p,Math.max(1,knifeDelay));}
    private boolean prepareKnife(){
        Ballistica ray=new Ballistica(pos,Dungeon.hero.pos,Ballistica.PROJECTILE);
        if(ray.collisionPos!=Dungeon.hero.pos)return false;
        warning=ray.subPath(1,ray.dist).stream().mapToInt(Integer::intValue).toArray();
        if(warning.length==0||!IndorSafety.canDodge(warning,BarberRules.KNIFE_WARNING)){warning=new int[0];return false;}
        knifeDelay=BarberRules.KNIFE_WARNING;Invisibility.dispel(this);warn();return true;
    }
    private void throwKnife(){if(warning.length==0)return;int target=warning[warning.length-1];if(sprite instanceof BarberSprite&&sprite.visible)((BarberSprite)sprite).throwKnife(target);
        GameScene.addBarberKnife(pos,target);
        for(int p:warning){if(Dungeon.level.solid[p])break;Char c=Actor.findChar(p);if(c!=null&&c!=this){c.damage(Random.NormalIntRange(30,40),this);if(c==Dungeon.hero&&!c.isAlive())Dungeon.fail(this);break;}}warning=new int[0];specialWait=2;
    }
    private boolean approach(){if(rooted)return false;Level l=Dungeon.level;ArrayList<Integer> cells=new ArrayList<>();for(int p=0;p<l.length();p++)if(l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p]&&Actor.findChar(p)==null&&l.distance(p,Dungeon.hero.pos)<=2&&l.distance(p,Dungeon.hero.pos)>0&&l.distance(p,Dungeon.hero.pos)<l.distance(pos,Dungeon.hero.pos))cells.add(p);
        if(cells.isEmpty())return false;ScrollOfTeleportation.appear(this,Random.element(cells));teleportWait=BarberRules.teleportCooldown(HP,HT);return true;
    }
    @Override protected boolean act(){greet();if(!started||!Dungeon.hero.isAlive()){spend(TICK);return true;}
        if(paralysed>0){if(warning.length>0)warn();spend(TICK);return true;}
        turns++;speak(BarberRules.dueLines(BarberRules.group(encounter),turns,HP,HT));
        if(teleportWait>0)teleportWait--;if(specialWait>0)specialWait--;
        if(warning.length>0){if(--knifeDelay<=0)throwKnife();else warn();spend(TICK);return true;}
        if(fieldOfView==null||fieldOfView.length!=Dungeon.level.length())fieldOfView=new boolean[Dungeon.level.length()];Dungeon.level.updateFieldOfView(this,fieldOfView);
        if(Dungeon.hero.invisible>0){spend(TICK);return true;}
        int d=Dungeon.level.distance(pos,Dungeon.hero.pos);
        if(d>3&&teleportWait==0&&approach()){spend(TICK);return true;}
        if(specialWait==0&&d>=2&&d<=9&&Random.Int(100)<BarberRules.knifeChance(HP,HT)&&prepareKnife()){spend(TICK);return true;}
        if(specialWait==0&&invisible==0&&Random.Int(100)<BarberRules.invisChance(HP,HT)){Buff.affect(this,Invisibility.class,Random.IntRange(2,4));specialWait=4;spend(TICK);return true;}
        if(d==1){enemy=Dungeon.hero;Invisibility.dispel(this);return doAttack(enemy);}
        return stepToward(Dungeon.hero.pos);
    }
    @Override public void updateSpriteState(){super.updateSpriteState();if(started&&!defeated)BossHealthBar.assignBoss(this);if(warning.length>0)warn();}
    @Override public void die(Object cause){if(defeated)return;greet();defeated=true;speak(BarberRules.lineCount(BarberRules.group(encounter)));super.die(cause);if(Dungeon.level instanceof BarberBossLevel)((BarberBossLevel)Dungeon.level).complete();}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("barber_started",started);b.put("barber_encounter",encounter);b.put("barber_spoken",spoken);b.put("barber_knife_delay",knifeDelay);b.put("barber_teleport",teleportWait);b.put("barber_special",specialWait);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);started=b.getBoolean("barber_started");encounter=b.getInt("barber_encounter");spoken=b.getInt("barber_spoken");knifeDelay=b.getInt("barber_knife_delay");teleportWait=b.getInt("barber_teleport");specialWait=b.getInt("barber_special");if(started){alignment=Alignment.ENEMY;state=HUNTING;properties.remove(Property.IMMOVABLE);}}
}
