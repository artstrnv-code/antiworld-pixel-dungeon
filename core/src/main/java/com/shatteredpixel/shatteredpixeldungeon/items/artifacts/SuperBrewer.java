package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.CrownAbility;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class SuperBrewer extends AlchemistsToolkit {
    {image=ItemSpriteSheet.SUPER_BREWER;}
    private static final String AC_CROWN="CROWN_ABILITY";
    @Override public ArrayList<String> actions(Hero hero){
        ArrayList<String> result=super.actions(hero);
        if(CrownAbility.mageHasCrown(hero)&&isEquipped(hero))result.add(AC_CROWN);
        return result;
    }
    @Override public String actionName(String action,Hero hero){
        if(AC_CROWN.equals(action)&&CrownAbility.mageHasCrown(hero))return hero.armorAbility.name()+" ("+(int)hero.crownCharge+"%)";
        return super.actionName(action,hero);
    }
    @Override public String desc(){
        String result=super.desc();
        Hero h=com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
        if(CrownAbility.mageHasCrown(h))result+="\n\n"+com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this,"crown_charge",h.armorAbility.name(),(int)h.crownCharge);
        return result;
    }
    @Override public void execute(Hero hero,String action){
        if(AC_CROWN.equals(action)){if(isEquipped(hero))CrownAbility.useMage(hero);return;}
        super.execute(hero,action);
    }
}
