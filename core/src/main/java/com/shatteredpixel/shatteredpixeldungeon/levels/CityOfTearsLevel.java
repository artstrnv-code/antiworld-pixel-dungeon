// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.content.TearsRules;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.tiles.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.watabou.utils.Random;
public class CityOfTearsLevel extends TearsBranchLevel {
    @Override protected boolean garden(){return false;}
    @Override protected boolean build(){super.build();for(int c=0;c<length();c++)if(map[c]==Terrain.EMPTY||map[c]==Terrain.EMPTY_DECO)map[c]=Terrain.WATER;if(!arena()){
        for(int y=7;y<=31;y+=12)for(int x=7;x<=31;x+=12)for(int dy=0;dy<=1;dy++)for(int dx=0;dx<=1;dx++)surface(p(x+dx,y+dy),TearsSurface.COLUMN,false);
    }return true;}
    public TearsSurface at(int c){for(CustomTilemap t:customTiles)if(t instanceof TearsSurface&&((TearsSurface)t).cell(this)==c)return (TearsSurface)t;return null;}
    public boolean breathable(int c){TearsSurface t=at(c);return t!=null&&(t.kind==TearsSurface.COLUMN||t.kind==TearsSurface.POCKET);}
    public void surface(int c,int kind,boolean live){if(at(c)!=null)return;TearsSurface t=new TearsSurface(kind);t.pos(c,this);customTiles.add(t);if(live)GameScene.add(t,false);}
    public void eraseAir(int c){TearsSurface t=at(c);if(t!=null&&(t.kind==TearsSurface.SMALL||t.kind==TearsSurface.COLUMN))t.remove(this);}
    public void spawnBubble(){java.util.ArrayList<Integer> cells=new java.util.ArrayList<>();for(int c=0;c<length();c++)if(open(c)&&at(c)==null&&Actor.findChar(c)==null&&distance(c,Dungeon.hero.pos)<=8)cells.add(c);if(!cells.isEmpty())surface(Random.element(cells),TearsSurface.SMALL,true);}
    @Override public Mob createMob(){int r=Random.Int(25);return r==0?new TearsMobs.Acromant():r<7?new TearsMobs.Guard():r<13?new TearsMobs.Elder():r<19?new TearsMobs.Lady():new TearsMobs.Mage();}
    @Override protected void createMobs(){for(int i=0;i<18;i++)put(com.shatteredpixel.shatteredpixeldungeon.content.HardBestiary.replace(this,createMob()),free(5));}
    @Override protected void createItems(){for(Item item:itemsToSpawn){int c=free(2);if(c>=0)drop(item,c);}itemsToSpawn.clear();for(int i=0;i<6;i++){int c=free(2);if(c>=0)drop(Generator.randomUsingDefaults(),c);}for(int i=0;i<4;i++){int c=free(1);if(c>=0)drop(new SealedBubble(),c);}for(int i=0;i<25;i++){int c=free(0);if(c>=0)surface(c,TearsSurface.SMALL,false);}}
    @Override public void occupyCell(Char ch){super.occupyCell(ch);if(!ch.isAlive())return;TearsSurface t=at(ch.pos);if(ch==Dungeon.hero){TearsOxygen air=Buff.affect(ch,TearsOxygen.class);if(breathable(ch.pos))air.change(TearsRules.OXYGEN);else if(t!=null&&t.kind==TearsSurface.SMALL){air.change(TearsRules.SMALL);t.remove(this);}}else if(ch instanceof TearsMobs.Elder&&breathable(ch.pos))ch.die(this);else if(ch instanceof TearsMobs.Acromant)eraseAir(ch.pos);}
}
