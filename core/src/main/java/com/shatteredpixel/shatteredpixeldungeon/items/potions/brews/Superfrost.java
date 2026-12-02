// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items.potions.brews;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Elemental;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.ExoticPotion;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.IceShards;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.SummonElemental;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** A throw-only brew. Normal potions cannot be substituted for an exotic potion. */
public class Superfrost extends Brew {
    public static final int RADIUS=3, TURNS=10, MIN_DAMAGE=25, MAX_DAMAGE=35, COST=6;
    {image=ItemSpriteSheet.SUPERFROST;}
    @Override public void reset(){super.reset();image=ItemSpriteSheet.SUPERFROST;}
    @Override public void shatter(int cell){
        splash(cell);
        ArrayList<Integer> area=new ArrayList<>();
        for(int p=0;p<Dungeon.level.length();p++) if(Dungeon.level.insideMap(p)&&!Dungeon.level.solid[p]
                && Dungeon.level.distance(cell,p)<=RADIUS
                && (p==cell||new Ballistica(cell,p,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos==p)) area.add(p);
        // Damage every initial occupant once, before spawning allies.
        for(int p:area){
            GameScene.add(Blob.seed(p,TURNS,SuperfrostBlizzard.class));
            Char ch=Actor.findChar(p);
            if(ch!=null) {
                ch.damage(Random.NormalIntRange(MIN_DAMAGE,MAX_DAMAGE),this);
                if(ch==Dungeon.hero&&!ch.isAlive())Dungeon.fail(this);
            }
        }
        if(!Dungeon.hero.isAlive()||Random.Int(4)!=0)return;
        area.removeIf(p->!Dungeon.level.passable[p]||Dungeon.level.pit[p]||Actor.findChar(p)!=null||Dungeon.level.getTransition(p)!=null);
        Random.shuffle(area);
        int count=Math.min(area.size(),Random.IntRange(1,2));
        for(int i=0;i<count;i++){
            Elemental.FrostElemental m=new Elemental.FrostElemental();m.pos=area.get(i);
            Buff.affect(m,SummonElemental.InvisAlly.class);m.setSummonedALly();m.HP=m.HT;
            m.state=m.HUNTING;GameScene.add(m);
        }
    }
    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {
        @Override public boolean testIngredients(ArrayList<Item> items){
            if(!com.shatteredpixel.shatteredpixeldungeon.content.ContentGame.enabled()||items.size()!=2)return false;
            int shard=0,potion=0;
            for(Item item:items){
                if(item.quantity()<1||!item.isIdentified())return false;
                if(item instanceof IceShards)shard++;else if(item instanceof ExoticPotion)potion++;else return false;
            }
            return shard==1&&potion==1;
        }
        @Override public int cost(ArrayList<Item> items){return COST;}
        @Override public Item brew(ArrayList<Item> items){
            if(!testIngredients(items))return null;
            for(Item item:items)item.quantity(item.quantity()-1);
            return new Superfrost();
        }
        @Override public Item sampleOutput(ArrayList<Item> items){return new Superfrost();}
    }
}
