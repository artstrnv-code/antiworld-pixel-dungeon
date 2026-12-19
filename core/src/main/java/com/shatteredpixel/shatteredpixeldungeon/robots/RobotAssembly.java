package com.shatteredpixel.shatteredpixeldungeon.robots;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.ArrayList;

/** Assembly only consumes parts from ordinary ground heaps, never chests or other loot. */
public final class RobotAssembly {
    private RobotAssembly(){}
    private static RobotPart find(Heap h, RobotRules.Part kind){for(Item i:h.items)if(i instanceof RobotPart&&((RobotPart)i).kind==kind)return (RobotPart)i;return null;}
    private static void take(Heap h,RobotPart p){if(p.quantity()>1){p.quantity(p.quantity()-1);}else h.remove(p);}
    public static void check(int cell){
        if(Dungeon.level==null||!Dungeon.level.insideMap(cell))return;
        Heap h=Dungeon.level.heaps.get(cell,null);if(h==null||h.type!=Heap.Type.HEAP)return;
        Char ch=Actor.findChar(cell);
        if(ch instanceof RobotMob){installPile((RobotMob)ch,cell);return;}
        if(ch!=null&&ch!=Dungeon.hero)return;
        RobotPart body=find(h,RobotRules.Part.BODY), battery=find(h,RobotRules.Part.BATTERY), legs=null;
        for(RobotRules.Part k:RobotRules.Part.values())if(k.walking()&&(legs=find(h,k))!=null)break;
        if(body==null||battery==null||legs==null)return;
        int spawn=cell;
        // Dropping at the hero's feet is normal. Place the completed robot next to the pile.
        if(ch!=null||!valid(spawn)){
            spawn=-1;int w=Dungeon.level.width();
            for(int dy=-1;dy<=1&&spawn<0;dy++)for(int dx=-1;dx<=1;dx++){
                int p=cell+dy*w+dx;if(valid(p)&&Dungeon.level.adjacent(cell,p)){spawn=p;break;}
            }
        }
        if(spawn<0)return;
        RobotMob robot=new RobotMob();robot.pos=spawn;robot.walk=legs.kind;robot.refreshParts();
        take(h,body);take(h,battery);take(h,legs);upgrade(robot,h);
        GameScene.add(robot);GLog.p(Messages.get(RobotPart.class,"assembled"));
    }
    private static boolean valid(int p){return Dungeon.level.insideMap(p)&&Dungeon.level.passable[p]&&!Dungeon.level.pit[p]&&!Dungeon.level.avoid[p]&&Actor.findChar(p)==null;}
    private static void upgrade(RobotMob robot,Heap h){
        for(Item i:new ArrayList<>(h.items))if(i instanceof RobotPart){RobotPart p=(RobotPart)i;if(p.kind.module()){
            int n=p.quantity();for(int j=0;j<n;j++)robot.install(p.kind);h.remove(p);
        }}
        robot.refreshParts();
    }
    /** Replacements/removal are explicit so that spare parts cannot silently vanish. */
    public static void installPile(RobotMob robot,int cell){
        Heap h=Dungeon.level.heaps.get(cell,null);if(h==null||h.type!=Heap.Type.HEAP)return;
        upgrade(robot,h);
        for(RobotRules.Part k:RobotRules.Part.values())if(k.walking()&&k!=robot.walk&&(!Dungeon.level.pit[robot.pos]||k==RobotRules.Part.FLY)){RobotPart p=find(h,k);if(p!=null){take(h,p);RobotRules.Part old=robot.walk;robot.walk=k;robot.refreshParts();Dungeon.level.drop(new RobotPart(old),cell);break;}}
    }
}
