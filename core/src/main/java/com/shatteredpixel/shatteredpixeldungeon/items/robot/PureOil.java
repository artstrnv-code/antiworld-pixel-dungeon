package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class PureOil extends RobotReward {{image=ItemSpriteSheet.PURE_OIL;}protected void use(Hero h){if(h.HP<h.HT){h.HP=Math.min(h.HT,h.HP+Math.max(1,Math.round(h.HT*.3f)));consume(h);}}}
