// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.JasgMobs;
import com.shatteredpixel.shatteredpixeldungeon.content.JasgContent;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.WinterJacket;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SnowballMaker;
import com.shatteredpixel.shatteredpixeldungeon.routes.RouteGame;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Bundle;
public class JasgBossLevel extends JasgLevel {
    private boolean defeated;
    @Override protected boolean arena(){return true;}
    public boolean defeated(){return defeated;}
    public void victory(int at){
        if(defeated)return;defeated=true;unseal();GameScene.bossSlain();RouteGame.bossDefeated(JasgContent.BOSS);
        drop(new WinterJacket().identify(),at).sprite.drop();drop(new SnowballMaker().identify(),at).sprite.drop();
        // Optional sign, separate from exit and rewards.
        int p=-1,best=Integer.MAX_VALUE;for(int c=0;c<length();c++)if(clear(c)&&Actor.findChar(c)==null){int d=distance(c,exit());if(d<best){p=c;best=d;}}
        if(p>=0){JasgMobs.Sign sign=new JasgMobs.Sign();sign.pos=p;GameScene.add(sign);}
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("jasg_defeated",defeated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);defeated=b.getBoolean("jasg_defeated");}
}
