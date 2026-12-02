package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.*;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

/** Stack of 20 one-shot spell uses; no wand is created in the inventory. */
public class MagicBlood extends TargetedSpell {
    {image=ItemSpriteSheet.MAGIC_BLOOD;}
    private static final Class<?>[] EFFECTS={WandOfMagicMissile.class,WandOfBlastWave.class,WandOfCorrosion.class,WandOfCorruption.class,WandOfDisintegration.class,WandOfFireblast.class,WandOfFrost.class,WandOfLightning.class,WandOfLivingEarth.class,WandOfPrismaticLight.class,WandOfRegrowth.class,WandOfTransfusion.class,WandOfWarding.class};
    @Override protected void affectTarget(Ballistica bolt,Hero hero){
        Wand w=(Wand)Reflection.newInstance(Random.element(EFFECTS));
        if(w!=null){w.level(3);w.curCharges=3;w.castEffectFromSpell(hero,bolt.collisionPos,this::onSpellused);}else onSpellused();
    }
    @Override public int value(){return 3*quantity();}
}
