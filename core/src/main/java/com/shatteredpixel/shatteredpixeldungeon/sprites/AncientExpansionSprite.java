package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.watabou.utils.PointF;
public class AncientExpansionSprite extends AncientSprite {
 protected AncientExpansionSprite(String name,int size,int n){super(name,size,new int[]{0},new int[]{1,2},new int[]{3,0},new int[]{n-1});}
 public static class Guardian extends AncientExpansionSprite {public Guardian(){super("ancient_guard",16,5);}}
 public static class Necromancer extends AncientExpansionSprite {public Necromancer(){super("ancient_stone_necromancer",16,4);}}
 public static class Statue extends AncientExpansionSprite {public Statue(){super("ancient_skeleton_statue",16,4);}}
 public static class Runner extends AncientExpansionSprite {public Runner(){super("ancient_thief",16,5);}}
 public static class Gnoll extends AncientExpansionSprite {public Gnoll(){super("ancient_frozen_gnoll",16,5);}}
 public static class Spider extends AncientExpansionSprite {public Spider(){super("ancient_sleepy_spider",16,5);}}
 public static class Miner extends AncientExpansionSprite {public Miner(){super("ancient_antimagma_miner",16,5);}}
 public static class Pylon extends AncientExpansionSprite {public Pylon(){super("ancient_magma_pylon",16,5);}}
 public static class Chimera extends AncientExpansionSprite {public Chimera(){super("ancient_chimera",32,7);}@Override public PointF worldToCamera(int c){PointF p=super.worldToCamera(c);p.x+=8;p.y+=16;return p;}}
 public static class GreatMiner extends AncientExpansionSprite {public GreatMiner(){super("ancient_great_autominer",48,7);}@Override public PointF worldToCamera(int c){PointF p=super.worldToCamera(c);p.y+=16;return p;}}
}
