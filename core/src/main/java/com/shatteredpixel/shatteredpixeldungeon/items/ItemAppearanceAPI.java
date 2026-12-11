package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.Ring;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import java.util.Map;
import com.shatteredpixel.shatteredpixeldungeon.challenge.ChallengeRules;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.Runestone;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

/** UI-only disguises. Never modify item class, curse, enchantment, identification or RNG. */
public final class ItemAppearanceAPI {
    private ItemAppearanceAPI() {}
    public static int turn(){return Dungeon.hero==null?0:Dungeon.hero.apdActions;}
    public static boolean hidden(Item i){return i!=null&&Dungeon.hero!=null&&Dungeon.isChallenged(Challenges.COLOR_CHAOS)&&!ChallengeRules.revealed(turn(),i.appearanceRevealUntil)&&(i instanceof Runestone||i instanceof Potion||i instanceof Scroll||i instanceof Ring||i instanceof Wand||i instanceof EquipableItem||!i.isIdentified()||i.cursed);}
    public static void reveal(Item i){if(i!=null)i.appearanceRevealUntil=ChallengeRules.revealUntil(turn());}
    public static int index(Item i,int count){
        if(i.appearanceSeed==0){i.appearanceSeed=ChallengeRules.mix(System.identityHashCode(i)^(int)Dungeon.seed);if(i.appearanceSeed==0)i.appearanceSeed=1;}
        return ChallengeRules.appearanceIndex(i.appearanceSeed,turn(),count);
    }
    public static String label(Item i,Map<String,Integer> labels){return new java.util.ArrayList<>(labels.keySet()).get(index(i,labels.size()));}
    public static int icon(Item i,Map<String,Integer> labels){return labels.get(label(i,labels));}
    public static String title(Item i){
        if(!hidden(i))return i.title();
        String name=name(i);
        return i.quantity()>1?name+" ×"+i.quantity():name;
    }
    public static String name(Item i){
        if(!hidden(i))return i.name();
        if(i instanceof Potion)return ((Potion)i).chaosName();
        if(i instanceof Scroll)return ((Scroll)i).chaosName();
        if(i instanceof Ring)return ((Ring)i).chaosName();
        if(i instanceof Runestone)return Messages.get(Challenges.class,"color_chaos_stone")+" "+(index(i,12)+1);
        if(i instanceof Wand)return Messages.get(Challenges.class,"color_chaos_wand")+" "+(index(i,13)+1);
        if(i instanceof Weapon||i instanceof Armor)return i.trueName()+" — "+Messages.get(Challenges.class,"color_chaos_mark"+(index(i,4)+1));
        return Messages.get(Challenges.class,"color_chaos_unknown");
    }
    public static String info(Item i){return Messages.get(Challenges.class,"color_chaos_hidden");}
    public static int image(Item i){
        if(!hidden(i))return i.image();
        if(i instanceof Potion)return ((Potion)i).chaosImage()+(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion?16:0);
        if(i instanceof Scroll)return ((Scroll)i).chaosImage()+(i instanceof com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic.ExoticScroll?16:0);
        if(i instanceof Ring)return ((Ring)i).chaosImage();
        if(i instanceof Runestone)return ItemSpriteSheet.STONE_AGGRESSION+index(i,12);
        if(i instanceof Wand)return ItemSpriteSheet.WAND_MAGIC_MISSILE+index(i,13);
        return i.image();
    }
    private static final int[] COLORS={0xBB3333,0x35AA77,0x4477DD,0xB47DCE,0xE9C44C};
    public static ItemSprite.Glowing glow(Item i){return hidden(i)?new ItemSprite.Glowing(COLORS[index(i,COLORS.length)]):i.glowing();}
}
