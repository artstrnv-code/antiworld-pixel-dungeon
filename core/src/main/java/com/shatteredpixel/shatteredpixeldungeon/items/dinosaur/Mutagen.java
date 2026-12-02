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
public class Mutagen extends Item {{image=ItemSpriteSheet.MUTAGEN;defaultAction="USE";}@Override public ArrayList<String> actions(Hero h){ArrayList<String>a=super.actions(h);a.add("USE");return a;}@Override public void execute(Hero h,String a){if("USE".equals(a)){detach(h.belongings.backpack);h.STR++;h.spendAndNext(1f);}else super.execute(h,a);}@Override public boolean isIdentified(){return true;}@Override public boolean isUpgradable(){return false;}}
