// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.remains;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
/** Six unique death remnants, using the native one-use remains pipeline. */
public final class TaintedRemains {
    private TaintedRemains(){}
    public static class BrokenKettlebell extends RemainsItem {{image=ItemSpriteSheet.BROKEN_KETTLEBELL;}@Override protected void doEffect(Hero h){Buff.prolong(h,Alpha25Buffs.KettlebellStrength.class,15f);}}
    public static class CrackedFlask extends RemainsItem {{image=ItemSpriteSheet.CRACKED_FLASK;}@Override protected void doEffect(Hero h){switch(Random.Int(4)){case 0:Buff.prolong(h,Haste.class,5f);break;case 1:Buff.prolong(h,Invisibility.class,5f);break;case 2:Buff.prolong(h,MindVision.class,5f);break;default:Buff.prolong(h,Levitation.class,5f);}}}
    public static class FleshScrap extends RemainsItem {{image=ItemSpriteSheet.FLESH_SCRAP;}@Override protected void doEffect(Hero h){h.damage(Random.IntRange(2,4),this);if(h.isAlive())Buff.affect(h,Alpha25Buffs.FleshDefense.class).bonus+=Random.Int(2);}}
    public static class SproutedBag extends RemainsItem {{image=ItemSpriteSheet.SPROUTED_BAG;}@Override protected void doEffect(Hero h){TaintedHuntressAPI.spawnNear(h.pos,0);}}
    public static class WeldingShard extends RemainsItem {{image=ItemSpriteSheet.WELDING_SHARD;}@Override protected void doEffect(Hero h){for(Char c:new java.util.ArrayList<Char>(Actor.chars()))if(c!=h&&Dungeon.level.distance(h.pos,c.pos)<=1)c.damage(Random.IntRange(3,6),this);}}
    public static class BloodyPage extends RemainsItem {{image=ItemSpriteSheet.BLOODY_PAGE;}@Override protected void doEffect(Hero h){Hunger hunger=h.buff(Hunger.class);if(hunger!=null)hunger.affectHunger(-25f);h.earnExp(3,getClass());}}
}
