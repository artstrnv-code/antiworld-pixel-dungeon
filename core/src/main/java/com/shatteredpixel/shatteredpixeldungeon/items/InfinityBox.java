package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.noosa.Game;
import java.util.ArrayList;
public class InfinityBox extends Item {
 public static final String AC_RESTART="RESTART";
 {image=ItemSpriteSheet.INFINITY_BOX;unique=true;defaultAction=AC_RESTART;}
 @Override public boolean isIdentified(){return true;} @Override public boolean isUpgradable(){return false;}
 @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(AC_RESTART);return a;}
 @Override public void execute(Hero h,String action){if(!AC_RESTART.equals(action)){super.execute(h,action);return;}GameScene.show(new WndOptions(name(),Messages.get(this,"confirm"),Messages.get(this,"ac_restart"),Messages.get(this,"cancel")){
 @Override protected void onSelect(int i){if(i==0&&h.isAlive()&&h.belongings.backpack.contains(InfinityBox.this)){InterlevelScene.mode=InterlevelScene.Mode.INFINITY;Game.switchScene(InterlevelScene.class);}}});}
}
