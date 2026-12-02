package com.shatteredpixel.shatteredpixeldungeon.items.spells;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.difficulty.DifficultyAPI;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.ArrayList;
public class EnchantedFlute extends Spell {
    public static final int PRICE=1000;
    {image=ItemSpriteSheet.ENCHANTED_FLUTE;}
    @Override protected void onCast(Hero hero){
        ArrayList<Integer> cells=DifficultyAPI.freeCells(hero.pos,5);
        if(cells.size()<4){GLog.w(Messages.get(this,"no_space"));return;}
        Mob[] allies={new Thief(),new AngryThief(),new Bandit(),new BlackestBandit()};
        for(int i=0;i<allies.length;i++){
            Mob mob=allies[i];mob.makeSummonedAlly();DifficultyAPI.spawn(mob,cells.get(i));
        }
        consumeCast(hero);Invisibility.dispel(hero);hero.sprite.operate(hero.pos);hero.spendAndNext(Actor.TICK);
    }
    @Override public int value(){return 100*quantity();}
}
