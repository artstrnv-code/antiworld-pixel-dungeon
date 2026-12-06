// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.TrinketCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.journal.Bestiary;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

public class WoundedWarrior extends WorldNPC {
    { spriteClass=WorldNPCSprites.Warrior.class; properties.add(Property.IMMOVABLE); }
    private boolean healed,weaponGiven;
    private Item weapon;
    private Item weapon(){if(weapon==null&&!weaponGiven){weapon=Generator.randomUsingDefaults(Generator.Category.WEP_T2);if(weapon!=null){weapon.level(0);weapon.cursed=false;}}return weapon;}
    public void healFromPotion(){healed=true;}
    public void prepareReward(){weapon();}
    private void giveWeapon(){Item w=weapon();weaponGiven=true;weapon=null;give(w);}
    @Override protected void talk(Hero hero){
        if(healed){if(weaponGiven){say("thanks");coins(30);}else{say("healed",hero.className());giveWeapon();}leave(false);}
        else if(!weaponGiven){say("first",hero.className());giveWeapon();}else say("waiting");
    }
    /** The old floor is saved after this hook. Never duplicate an already claimed weapon. */
    public void abandoned(Level level){if(!healed){Item w=weapon();if(w!=null)level.drop(w,pos).type=Heap.Type.SKELETON;level.drop(new Gold(30),pos).type=Heap.Type.SKELETON;level.mobs.remove(this);Actor.remove(this);}}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("healed",healed);b.put("weapon_given",weaponGiven);if(weapon!=null)b.put("weapon",weapon);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);healed=b.getBoolean("healed");weaponGiven=b.getBoolean("weapon_given");weapon=(Item)b.get("weapon");}
}
