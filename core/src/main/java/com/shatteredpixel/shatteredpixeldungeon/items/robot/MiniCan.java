package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.MiniCanAlly;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.PathFinder;
public class MiniCan extends RobotReward {{image=ItemSpriteSheet.MINI_CAN;}protected void use(Hero h){for(int d:PathFinder.NEIGHBOURS8){int p=h.pos+d;if(Dungeon.level.insideMap(p)&&Dungeon.level.passable[p]&&Actor.findChar(p)==null){MiniCanAlly a=new MiniCanAlly();a.pos=p;GameScene.add(a);consume(h);return;}}}}
