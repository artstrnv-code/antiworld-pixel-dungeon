// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.CommunityRoom;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.*;
import com.watabou.utils.PointF;

/** Scene-local decoration and projectile visuals. They are reconstructed from room data on load. */
public final class CommunityVisuals {
    private CommunityVisuals(){}
    private static final class Tile extends Image {
        final Level level;final int cell,count;final float period;float time;
        Tile(Level l,int c,String texture,int frames,float period){super(texture,0,0,16,16);level=l;cell=c;count=frames;this.period=period;PointF p=DungeonTilemap.tileToWorld(c);x=p.x;y=p.y;}
        @Override public void update(){super.update();visible=Dungeon.level==level&&level.heroFOV[cell];if(count>1){time+=Game.elapsed;frame(((int)(time/period)%count)*16,0,16,16);}}
    }
    public static void install(Group layer,Level l){
        for(CommunityRoom r:CommunityAPI.rooms(l)){
            if(r.kind==CommunityRoom.Kind.GOBLINS){for(int c:r.decorations)layer.add(new Tile(l,c,"sprites/worldprop_goblin_tent.png",1,1));layer.add(new Tile(l,r.center,"sprites/worldprop_goblin_campfire.png",4,.18f));}
            else if(r.kind==CommunityRoom.Kind.TOURISTS){
                for(int y=r.top+1;y<r.bottom;y++)for(int x=r.left+1;x<r.right;x++){int c=x+y*l.width();Tile light=new Tile(l,c,"effects/worldfx_aurora_tile.png",4,.36f);light.time=(x+y)*.11f;light.alpha(.55f);layer.add(light);}
                for(int c:r.decorations)layer.add(new Tile(l,c,"sprites/worldprop_dwarf_willow.png",1,1));layer.add(new Tile(l,r.center,"sprites/worldprop_tourist_red_stone.png",4,.24f));
            }
        }
    }
    public static void projectile(Char from,int to,boolean feather){
        final Level l=Dungeon.level;final int origin=from.pos;
        if(!l.heroFOV[origin]&&!l.heroFOV[to])return;
        Game.runOnRenderThread(()->{if(Dungeon.level!=l)return;if(feather)GameScene.effect(new Shot(origin,to,true));else if(from.sprite!=null&&from.sprite.parent!=null){com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile fire=new com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile();from.sprite.parent.add(fire);fire.reset(com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile.FIRE,origin,to,()->{});}});
    }
    private static final class Shot extends Image {
        final float sx,sy,dx,dy;float time;
        Shot(int from,int to,boolean feather){super(feather?"effects/worldfx_harpy_feather.png":"sprites/worldprop_goblin_campfire.png",0,0,16,16);PointF a=DungeonTilemap.tileToWorld(from),b=DungeonTilemap.tileToWorld(to);sx=x=a.x;sy=y=a.y;dx=b.x-a.x;dy=b.y-a.y;}
        @Override public void update(){super.update();time+=Game.elapsed;float t=Math.min(1f,time/.16f);x=sx+dx*t;y=sy+dy*t;if(t>=1)killAndErase();}
    }
}
