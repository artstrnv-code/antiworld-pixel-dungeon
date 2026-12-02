// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.wands;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;

/** Quest-only wand. Uses native boss phase and immunity rules, not raw HP subtraction. */
public class NuclearWand extends Wand {
    { image=ItemSpriteSheet.NUCLEAR_WAND; bones=false; }
    @Override public int initialCharges() { return 3; }
    @Override protected int chargesPerCast() { return Math.max(3,curCharges); }
    @Override public boolean tryToZap(Hero owner,int target) { return super.tryToZap(owner,target) && curCharges>=3; }
    @Override public void onZap(Ballistica bolt) {
        Hero hero=Dungeon.hero;
        int damage=100+buffedLvl();
        // Copy the mob set: boss deaths can spawn or remove actors.
        for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
            if (mob.alignment==Char.Alignment.ENEMY && mob.isAlive()) mob.damage(damage,this);
        }
        ToxicGas toxic=null; ParalyticGas paralytic=null; ConfusionGas confused=null;
        for (int cell=0;cell<Dungeon.level.length();cell++) {
            if (Dungeon.level.solid[cell] || !Dungeon.level.insideMap(cell)) continue;
            toxic=Blob.seed(cell,6,ToxicGas.class);
            paralytic=Blob.seed(cell,6,ParalyticGas.class);
            confused=Blob.seed(cell,6,ConfusionGas.class);
        }
        if(toxic!=null) GameScene.add(toxic);
        if(paralytic!=null) GameScene.add(paralytic);
        if(confused!=null) GameScene.add(confused);
        if(hero.isAlive()) hero.HP=1;
    }
    @Override public void wandUsed() {
        if (cursed) curCharges=1; // native cursed-zap path subtracts one
        partialCharge=0;
        super.wandUsed();
    }
    @Override public void onHit(MagesStaff staff,Char attacker,Char defender,int damage) {
        switch(Random.Int(3)) {
            case 0: GameScene.add(Blob.seed(defender.pos,12,ToxicGas.class)); break;
            case 1: GameScene.add(Blob.seed(defender.pos,12,ParalyticGas.class)); break;
            default: GameScene.add(Blob.seed(defender.pos,12,ConfusionGas.class));
        }
    }
    @Override public String statsDesc() { return Messages.get(this,"stats_desc",100+(levelKnown?buffedLvl():0)); }
    @Override public String upgradeStat1(int level) { return Integer.toString(100+level); }
}
