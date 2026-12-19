package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

/** A stack of identical physical parts. IDs are serialized by name, not ordinal. */
public class RobotPart extends Item {
    public RobotRules.Part kind;

    public RobotPart() {
        this(RobotRules.Part.BODY);
    }

    public RobotPart(RobotRules.Part kind) {
        stackable = true;
        setKind(kind);
    }

    // Inventory, ground piles and terminal buttons all use this mapping.
    public static int imageFor(RobotRules.Part kind) {
        switch (kind) {
            case BODY:         return ItemSpriteSheet.ROBOT_PART_BODY;
            case WALK:         return ItemSpriteSheet.ROBOT_PART_WALK;
            case JUMP:         return ItemSpriteSheet.ROBOT_PART_JUMP;
            case SWIM:         return ItemSpriteSheet.ROBOT_PART_SWIM;
            case FLY:          return ItemSpriteSheet.ROBOT_PART_FLY;
            case BATTERY:      return ItemSpriteSheet.ROBOT_PART_BATTERY;
            case MANIPULATOR:  return ItemSpriteSheet.ROBOT_PART_MANIPULATOR;
            case ELECTRODE:    return ItemSpriteSheet.ROBOT_PART_ELECTRODE;
            case LASER:        return ItemSpriteSheet.ROBOT_PART_LASER;
            case MACHINEGUN:   return ItemSpriteSheet.ROBOT_PART_MACHINEGUN;
            case FLAMETHROWER: return ItemSpriteSheet.ROBOT_PART_FLAMETHROWER;
            case MORTAR:       return ItemSpriteSheet.ROBOT_PART_MORTAR;
            case FREEZER:      return ItemSpriteSheet.ROBOT_PART_FREEZER;
            case ARMOR:        return ItemSpriteSheet.ROBOT_PART_ARMOR;
            case HULL:         return ItemSpriteSheet.ROBOT_PART_HULL;
            case REPAIR:       return ItemSpriteSheet.ROBOT_PART_REPAIR;
            case RADAR:        return ItemSpriteSheet.ROBOT_PART_RADAR;
            case SHIELD:       return ItemSpriteSheet.ROBOT_PART_SHIELD;
            case ACCELERATOR:  return ItemSpriteSheet.ROBOT_PART_ACCELERATOR;
            default: throw new IllegalArgumentException("Missing robot sprite for " + kind);
        }
    }

    private void setKind(RobotRules.Part value) {
        kind = value == null ? RobotRules.Part.BODY : value;
        image = imageFor(kind);
    }

    @Override public String name(){return Messages.get(RobotPart.class,kind.name().toLowerCase(java.util.Locale.ROOT));}
    @Override public String desc(){return Messages.get(RobotPart.class,"desc")+(kind.weapon()?"\nDMG "+kind.min+"–"+kind.max+" / CD "+kind.cooldown:"");}
    @Override public boolean isSimilar(Item other){return super.isSimilar(other)&&other instanceof RobotPart&&kind==((RobotPart)other).kind;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return 8*quantity();}
    @Override public void doDrop(Hero hero){int cell=hero.pos;Item part=detachAll(hero.belongings.backpack);if(part==null)return;Heap heap=Dungeon.level.drop(part,cell);if(heap.sprite!=null)heap.sprite.drop(cell);RobotAssembly.check(cell);hero.spendAndNext(TIME_TO_DROP);}
    @Override protected void onThrow(int cell){super.onThrow(cell);RobotAssembly.check(cell);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("robot_part",kind);}
    @Override public void restoreFromBundle(Bundle b) {
        super.restoreFromBundle(b);
        // Saves store the name. Always resolve the current atlas cell on load.
        setKind(b.getEnum("robot_part", RobotRules.Part.class));
    }
}
