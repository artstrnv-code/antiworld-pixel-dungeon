package com.shatteredpixel.shatteredpixeldungeon.items.food;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class MushroomMoonshine extends Food {{image=ItemSpriteSheet.MUSHROOM_MOONSHINE;energy=0;}@Override protected void satisfy(Hero h){for(Mob m:new ArrayList<>(Dungeon.level.mobs))if(m.alignment==Char.Alignment.ENEMY&&Dungeon.level.heroFOV[m.pos]&&!(m instanceof HostileNPC)&&!Char.hasProp(m,Char.Property.BOSS)&&!Char.hasProp(m,Char.Property.MINIBOSS)){int cell=m.pos;if(!TaintedHuntressAPI.growthCell(Dungeon.level,cell)||!TaintedHuntressAPI.roomForFungus(Dungeon.level))continue;m.destroy();if(m.sprite!=null)m.sprite.die();TaintedHuntressAPI.spawnNear(cell,0);}}}
