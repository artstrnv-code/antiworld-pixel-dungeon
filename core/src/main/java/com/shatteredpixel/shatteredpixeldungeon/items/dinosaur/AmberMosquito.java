package com.shatteredpixel.shatteredpixeldungeon.items.dinosaur;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.*;
import java.util.ArrayList;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class AmberMosquito extends Item {{image=ItemSpriteSheet.AMBER_MOSQUITO;stackable=true;}@Override public boolean isUpgradable(){return false;}@Override public boolean isIdentified(){return true;}@Override public int value(){return quantity*50;}@Override public int energyVal(){return quantity*3;}}
