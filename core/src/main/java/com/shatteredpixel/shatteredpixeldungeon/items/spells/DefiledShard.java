package com.shatteredpixel.shatteredpixeldungeon.items.spells;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.MagicalFireRoom;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class DefiledShard extends TargetedSpell {
    {image=ItemSpriteSheet.DEFILED_SHARD;collisionProperties=Ballistica.STOP_TARGET;}
    @Override protected void affectTarget(Ballistica bolt,Hero hero){int c=bolt.collisionPos;if(Dungeon.level.insideMap(c)&&!Dungeon.level.solid[c]){GameScene.add(Blob.seed(c,1,MagicalFireRoom.EternalFire.class));onSpellused();}else hero.next();}
    @Override public int value(){return 50*quantity();}
}
