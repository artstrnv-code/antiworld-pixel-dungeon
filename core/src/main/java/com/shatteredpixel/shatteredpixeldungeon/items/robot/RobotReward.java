package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import java.util.ArrayList;
public abstract class RobotReward extends Food {
    {defaultAction="USE";energy=0;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.remove(AC_EAT);a.add("USE");return a;}
    @Override public void execute(Hero h,String a){if("USE".equals(a)){if(h.ready&&h.belongings.contains(this))use(h);}else if(!AC_EAT.equals(a))super.execute(h,a);}
    protected abstract void use(Hero h);
    protected void consume(Hero h){detach(h.belongings.backpack);h.sprite.operate(h.pos);h.spendAndNext(1f);}
}
