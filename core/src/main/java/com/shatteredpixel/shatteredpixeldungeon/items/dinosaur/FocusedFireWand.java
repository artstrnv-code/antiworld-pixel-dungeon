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
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfFireblast;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
public class FocusedFireWand extends WandOfFireblast {
 public boolean questLoan;{image=ItemSpriteSheet.FOCUSED_FIRE;}
 @Override public int initialCharges(){return 9;}@Override protected int coneAngle(){return 20;}@Override protected int chargesPerCast(){return 1;}
 @Override public void onZap(Ballistica bolt){for(int i=1;i<bolt.path.size()&&i<=5;i++){int p=bolt.path.get(i);if(Dungeon.level.solid[p]){DinosaurTerrain.melt(p);break;}}super.onZap(bolt);}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("quest_loan",questLoan);}@Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);questLoan=b.getBoolean("quest_loan");}
}
