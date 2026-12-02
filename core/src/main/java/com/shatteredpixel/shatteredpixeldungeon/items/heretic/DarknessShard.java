package com.shatteredpixel.shatteredpixeldungeon.items.heretic;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.robot.RobotReward;
import com.shatteredpixel.shatteredpixeldungeon.items.trinkets.Trinket;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.ArrayList;
public class DarknessShard extends RobotReward {
    {image=ItemSpriteSheet.DARKNESS_SHARD;}
    @Override protected void use(Hero h){ArrayList<Trinket> list=new ArrayList<>();for(Item i:h.belongings)if(i instanceof Trinket)list.add((Trinket)i);if(list.isEmpty())return;Trinket t=Random.element(list);t.upgrade();consume(h);}
}
