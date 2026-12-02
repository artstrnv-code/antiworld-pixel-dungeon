package com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import java.util.ArrayList;
public class HereticCross extends MissileWeapon {
    {image=ItemSpriteSheet.CROSS;tier=4;}
    private boolean tainted(){return Dungeon.hero!=null&&Dungeon.hero.heroClass.name().startsWith("TAINTED_");}
    @Override public int image(){return tainted()?ItemSpriteSheet.INVERTED_CROSS:ItemSpriteSheet.CROSS;}
    @Override public int proc(Char attacker,Char defender,int damage){if(attacker instanceof Hero&&!tainted()){attacker.HP=Math.min(attacker.HT,attacker.HP+2);Buff.prolong(attacker,Bless.class,5);}return super.proc(attacker,defender,damage);}
    @Override protected void onThrow(int cell){super.onThrow(cell);if(tainted()){for(int p=0;p<Dungeon.level.length();p++)if(!Dungeon.level.solid[p]&&Dungeon.level.distance(cell,p)<=1)GameScene.add(Blob.seed(p,3,Fire.class));for(Char c:new ArrayList<>(Actor.chars()))if(c.isAlive()&&Dungeon.level.distance(cell,c.pos)<=1&&!Dungeon.level.solid[c.pos])c.damage(4+Dungeon.scalingDepth()/2,this);}}
}
