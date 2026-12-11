package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientContent;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
public class AncientSewerBossLevel extends AncientSewerLevel {
    @Override public int exit(){for(LevelTransition t:transitions)if(AncientContent.FUTURE.equals(t.forkReserved)||"exit".equals(t.forkAnchor))return t.cell();return super.exit();}
    @Override public void restoreFromBundle(com.watabou.utils.Bundle b){super.restoreFromBundle(b);for(LevelTransition t:transitions)if(AncientContent.FUTURE.equals(t.forkReserved)){t.forkReserved=null;RouteGame.bind(this,t,AncientContent.down(15));}}
    @Override protected boolean arena(){return true;}
    @Override protected void createMobs(){if(!RouteGame.context().event("boss."+AncientContent.BOSS)){AncientMobs.SleepingVampire boss=new AncientMobs.SleepingVampire();boss.pos=layout!=null?layout.boss:17+18*width();mobs.add(boss);}}
    @Override protected void createItems(){itemsToSpawn.clear();}
    @Override public void seal(){super.seal();playLevelMusic();}
    @Override public void unseal(){super.unseal();playLevelMusic();}
    @Override public Mob createMob(){return null;}
    @Override public Actor addRespawner(){return null;}
    @Override public boolean spawnMob(int n){return false;}
    @Override public boolean activateTransition(Hero h,LevelTransition t){if(t.cell()==exit()&&!RouteGame.context().event("boss."+AncientContent.BOSS))return false;return super.activateTransition(h,t);}
}
