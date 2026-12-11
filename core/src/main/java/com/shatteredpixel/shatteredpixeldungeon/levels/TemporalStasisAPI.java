package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.AncientExpansionMobs;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.HighGrass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
/** Terrain IDs are the authoritative, persisted state. Magma wakes on departure or impact. */
public final class TemporalStasisAPI {
 private TemporalStasisAPI(){}
 public static final class MagmaHeat implements com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero.Doom {
  @Override public void onDeath(){com.shatteredpixel.shatteredpixeldungeon.Dungeon.fail(this);com.shatteredpixel.shatteredpixeldungeon.utils.GLog.n(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(AncientSewerLevel.class,"magma_death"));}
 }
 public static boolean dormant(int t){return t>=Terrain.STASIS_WATER&&t<=Terrain.STASIS_SLUDGE_WILD||t==Terrain.STASIS_GRASS||t==Terrain.STASIS_MAGMA;}
 public static void change(Level l,int cell,int t){Level.set(cell,t,l);GameScene.updateMap(cell);}
 public static void enter(Level l,Char ch){if(!ch.flying&&!(ch instanceof AncientExpansionMobs.Miner)&&l.map[ch.pos]!=Terrain.STASIS_MAGMA&&l.map[ch.pos]!=Terrain.STASIS_GRASS)touch(l,ch.pos);if(l instanceof GreatMinesLevel&&l.map[ch.pos]==Terrain.MAGMA&&!ch.flying&&!(ch instanceof AncientExpansionMobs.Miner)&&!ch.isImmune(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class))ch.damage(AncientEncounterRules.MAGMA_STEP_DAMAGE,new MagmaHeat());}
 public static void leave(Level l,Char ch,int old){if(l instanceof ParadiseCityLevel&&ch==com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero&&old!=ch.pos&&l.map[old]==Terrain.SKY_CLOUD)((ParadiseCityLevel)l).collapse(old,true);if(AncientEncounterRules.wakesMagmaOnDeparture(old,ch.pos,ch.flying,ch instanceof AncientExpansionMobs.Miner)&&l.map[old]==Terrain.STASIS_MAGMA)touch(l,old);}
 public static void touch(Level l,int cell){if(l==null||cell<0||cell>=l.length())return;int t=l.map[cell];if(!dormant(t))return;
  if(t==Terrain.STASIS_MAGMA){change(l,cell,Terrain.MAGMA);return;}
  if(t==Terrain.STASIS_GRASS){change(l,cell,Terrain.HIGH_GRASS);HighGrass.trample(l,cell);change(l,cell,Terrain.FURROWED_GRASS);return;}
  int liquid=t>=Terrain.STASIS_SLUDGE?Terrain.ANCIENT_SLUDGE:Terrain.WATER;change(l,cell,liquid);
  if(t==Terrain.STASIS_WATER_WILD||t==Terrain.STASIS_SLUDGE_WILD)LiquidSpreadAPI.spread(l,cell,liquid);
 }
}
