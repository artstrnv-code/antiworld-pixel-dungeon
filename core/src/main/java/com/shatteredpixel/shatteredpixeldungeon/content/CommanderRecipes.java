package com.shatteredpixel.shatteredpixeldungeon.content;

import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Whip;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SwissKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.Pickaxe;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.WallSpell;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import java.util.ArrayList;

public final class CommanderRecipes {
 private CommanderRecipes(){}
 /** Divination consumes a found card rather than manufacturing new cards. */
 public static class Divination extends Recipe {
  public boolean testIngredients(ArrayList<Item> a){if(a.size()!=2)return false;boolean card=false,scroll=false;for(Item i:a){if(i.cursed||!i.isIdentified()||i.quantity()<1)return false;if(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.tarot.TarotCard)card=true;else if(i instanceof ScrollOfIdentify)scroll=true;else return false;}return card&&scroll;}
  public int cost(ArrayList<Item> a){return 2;}
  public Item sampleOutput(ArrayList<Item> a){return new com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ScrollOfDivination();}
  public Item brew(ArrayList<Item> a){if(!testIngredients(a))return null;for(Item i:a)i.quantity(i.quantity()-1);return sampleOutput(a);}
 }
 public static class Craft extends Recipe {
  private final boolean knife;
  public Craft(boolean knife){this.knife=knife;}
  public boolean testIngredients(ArrayList<Item> a){if(!CommanderRewards.opened(knife?CommanderRewards.KNIFE:CommanderRewards.WALL)||a.size()!=(knife?3:2))return false;boolean x=false,y=false,z=false;for(Item i:a){if(i.cursed||!i.isIdentified()||i.quantity()<1)return false;if(knife){if(i instanceof Pickaxe)x=true;else if(i instanceof Whip)y=true;else if(i instanceof MeleeWeapon&&((MeleeWeapon)i).tier==1)z=true;else return false;}else{if(i instanceof IceShards)x=true;else if(i instanceof MetalShard)y=true;else return false;}}return x&&y&&(!knife||z);}
  public int cost(ArrayList<Item> a){return knife?8:4;}
  public Item sampleOutput(ArrayList<Item> a){return knife?new SwissKnife():new WallSpell();}
  public Item brew(ArrayList<Item> a){if(!testIngredients(a))return null;for(Item i:a)i.quantity(i.quantity()-1);return sampleOutput(a);}
 }
}
