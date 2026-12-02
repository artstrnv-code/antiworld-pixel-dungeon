package com.shatteredpixel.shatteredpixeldungeon.items.spells;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.NuclearWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** One application of the native nuclear wand effect, with no inventory wand. */
public class AtomicSpell extends TargetedSpell {
    {image=ItemSpriteSheet.ATOMIC_SPELL;}
    @Override protected void affectTarget(Ballistica bolt,Hero hero){new NuclearWand().castEffectFromSpell(hero,bolt.collisionPos,this::onSpellused);}
    @Override public int value(){return 100*quantity();}
}
