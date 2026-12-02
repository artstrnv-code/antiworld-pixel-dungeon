package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.bombs.Bomb;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.ArrayList;
public class Cannon extends Item {
    private static Bomb firing;
    public static int boost(Bomb bomb,int damage){return firing==bomb?Math.max(0,damage*2):damage;}
    private static void fire(Bomb bomb,int cell){firing=bomb;try{bomb.explode(cell);}finally{firing=null;}}
    {image=ItemSpriteSheet.ROBOT_CANNON;defaultAction="FIRE";unique=true;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(MechanicalHunterAPI.tank(h))a.add("FIRE");return a;}
    @Override public void execute(Hero h,String a){super.execute(h,a);if(!"FIRE".equals(a)||!MechanicalHunterAPI.tank(h))return;GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(Cannon.class,"ammo");}public boolean itemSelectable(Item i){return i instanceof Bomb&&((Bomb)i).fuse==null;}public void onSelect(Item i){if(i==null)return;GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return Messages.get(Cannon.class,"prompt");}public void onSelect(Integer cell){if(cell==null||!h.ready||!h.belongings.contains(i)||!h.belongings.contains(Cannon.this)||!Dungeon.level.insideMap(cell)||Dungeon.level.distance(h.pos,cell)>8||Dungeon.level.solid[cell])return;Ballistica ray=new Ballistica(h.pos,cell,Ballistica.PROJECTILE);if(ray.collisionPos.intValue()!=cell.intValue())return;Bomb b=(Bomb)i.detach(h.belongings.backpack);if(b==null)return;h.sprite.operate(cell);fire(b,cell);if(h.isAlive())h.spendAndNext(1f);}});}});}
}
