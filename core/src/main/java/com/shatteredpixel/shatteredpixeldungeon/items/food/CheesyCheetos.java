// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class CheesyCheetos extends Food {
    { image=ItemSpriteSheet.CHEESY_CHEETOS; energy=Hunger.HUNGRY/2f; }
    @Override protected void satisfy(Hero hero) {
        super.satisfy(hero);
        for (Wand wand : hero.belongings.getAllItems(Wand.class)) wand.gainCharge(2);
        for (MagesStaff staff : hero.belongings.getAllItems(MagesStaff.class)) staff.gainCharge(2,false);
        MeleeWeapon.Charger charger=hero.buff(MeleeWeapon.Charger.class);
        if (charger!=null) charger.gainCharge(hero.subClass==HeroSubClass.CHAMPION ? 4 : 2);
        updateQuickslot();
    }
}
