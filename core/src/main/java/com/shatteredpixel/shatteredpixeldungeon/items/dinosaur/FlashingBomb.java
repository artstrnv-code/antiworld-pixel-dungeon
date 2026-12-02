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
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
/** Follow-up explosions are a level-local saved blob, not detached global timers. */
public class FlashingBomb extends Bomb {{image=ItemSpriteSheet.FLASHING_BOMB;}
 @Override public void explode(int cell){super.explode(cell);GameScene.add(Blob.seed(cell,4,Aftershocks.class));}
 public static class Aftershocks extends Blob {@Override protected void evolve(){for(int p=0;p<cur.length;p++){off[p]=Math.max(0,cur[p]-1);volume+=off[p];if(cur[p]==3||cur[p]==1)new Bomb().explode(p);}}}
}
