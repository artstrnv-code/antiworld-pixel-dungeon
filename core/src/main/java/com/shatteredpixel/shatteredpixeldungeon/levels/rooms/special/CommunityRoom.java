// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.keys.RedKey;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.watabou.utils.*;
import java.util.ArrayList;

/** Room-local territory and persistent objects. All positions are actual cells, not decoration offsets. */
public class CommunityRoom extends SpecialRoom {
    public enum Kind { GOBLINS, TOURISTS, OPPOSITION }
    public Kind kind=Kind.GOBLINS;
    public boolean entered,closed,hostile,tookScroll;
    public int center=-1;
    public int[] decorations=new int[0];
    public CommunityRoom(){}
    public CommunityRoom(Kind kind){this.kind=kind;}
    @Override public int minWidth(){return kind==Kind.OPPOSITION?12:9;}
    @Override public int minHeight(){return kind==Kind.OPPOSITION?10:8;}
    @Override public int maxWidth(){return kind==Kind.OPPOSITION?14:11;}
    @Override public int maxHeight(){return kind==Kind.OPPOSITION?12:10;}
    @Override public boolean canPlaceCharacter(Point p,Level l){return false;}
    @Override public boolean canPlaceItem(Point p,Level l){return false;}
    @Override public boolean canPlaceWater(Point p){return false;}
    @Override public boolean canPlaceGrass(Point p){return false;}
    @Override public boolean canPlaceTrap(Point p){return false;}
    public boolean interior(Level l,int c){return c>=0&&c<l.length()&&c%l.width()>left&&c%l.width()<right&&c/l.width()>top&&c/l.width()<bottom;}
    public int door(Level l){return l.pointToCell(entrance());}
    public int id(Level l){return door(l)+1;}
    public String key(Level l){return Dungeon.depth+":"+Dungeon.branch+":"+id(l);}
    public int freeCell(Level l){ArrayList<Integer> list=new ArrayList<>();for(int y=top+1;y<bottom;y++)for(int x=left+1;x<right;x++){int c=x+y*l.width();if(l.passable[c]&&!l.solid[c]&&l.findMob(c)==null&&l.heaps.get(c)==null&&c!=Dungeon.hero.pos&&c!=center&&!isDecoration(c))list.add(c);}return list.isEmpty()?-1:Random.element(list);}
    private boolean reachable(Level l,int door,int target){
        boolean[] seen=new boolean[l.length()];java.util.ArrayDeque<Integer> q=new java.util.ArrayDeque<>();q.add(door);seen[door]=true;
        while(!q.isEmpty()){int p=q.remove();if(p==target)return true;int x=p%l.width(),y=p/l.width();for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++){
            int n=x+dx+(y+dy)*l.width();if(!interior(l,n)||seen[n]||l.map[n]==Terrain.BOOKSHELF||l.findMob(n)!=null)continue;seen[n]=true;q.add(n);
        }}return false;
    }
    private boolean isDecoration(int c){for(int d:decorations)if(c==d)return true;return false;}
    private void place(Level l,Mob m,int cell){m.pos=cell;l.mobs.add(m);if(m instanceof CommunityMember)((CommunityMember)m).community=id(l);if(m instanceof Tourist)((Tourist)m).community=id(l);}
    @Override public void paint(Level l){
        Painter.fill(l,this,Terrain.WALL);Painter.fill(l,this,1,Terrain.EMPTY_SP);
        entrance().set(kind==Kind.OPPOSITION?Door.Type.LOCKED:Door.Type.REGULAR);
        center=(left+right)/2+(top+bottom)/2*l.width();
        int d=door(l);ArrayList<Integer> cells=new ArrayList<>();
        for(int y=top+1;y<bottom;y++)for(int x=left+1;x<right;x++){
            int c=x+y*l.width();if(l.distance(c,d)>1&&c!=center)cells.add(c);
        }
        // Border decorations leave an unobstructed central aisle and entrance.
        ArrayList<Integer> props=new ArrayList<>();
        if(kind==Kind.OPPOSITION){
            for(int y=top+1;y<bottom;y++)for(int x=left+1;x<right;x++){
                int c=x+y*l.width();if(l.distance(c,d)>2&&(x==left+1||x==right-1||(y==top+2||y==bottom-2)&&x%3==0)){Painter.set(l,c,Terrain.BOOKSHELF);cells.remove(Integer.valueOf(c));}
            }
            Random.shuffle(cells);int n=Random.IntRange(12,15);
            for(int i=0;i<n;i++)place(l,i%2==0?new OppositionMember():new OppositionMember.Alt(),cells.remove(cells.size()-1));
            cells.removeIf(c->!reachable(l,d,c));
            for(int i=0;i<5&&!cells.isEmpty();i++)l.drop(Generator.random(Generator.Category.SCROLL),cells.remove(cells.size()-1));
            l.addItemToSpawn(new RedKey());
        }else if(kind==Kind.GOBLINS){
            for(int c:new ArrayList<>(cells))if((c/l.width()==top+1||c/l.width()==bottom-1)&&props.size()<3){props.add(c);cells.remove(Integer.valueOf(c));}
            Random.shuffle(cells);place(l,new GoblinChief(),cells.remove(cells.size()-1));
            for(int i=0;i<4;i++)place(l,new Goblin(),cells.remove(cells.size()-1));
            for(int i=0;i<4;i++)l.drop(new CampMeat(key(l),false,Random.Int(2)==0),cells.remove(cells.size()-1));
        }else{
            for(int c:new ArrayList<>(cells))if((c%l.width()==left+1||c%l.width()==right-1)&&props.size()<4){props.add(c);cells.remove(Integer.valueOf(c));}
            cells.sort((a,b)->Integer.compare(l.distance(a,center),l.distance(b,center)));
            Tourist.Leader leader=new Tourist.Leader();place(l,leader,cells.remove(0));
            for(int i=0;i<4;i++){Tourist t=i%2==0?new Tourist():new Tourist.Alt();t.line=i;place(l,t,cells.remove(0));}
        }
        decorations=props.stream().mapToInt(Integer::intValue).toArray();
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);b.put("entered",entered);b.put("closed",closed);b.put("hostile",hostile);b.put("took_scroll",tookScroll);b.put("center",center);b.put("decorations",decorations);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getEnum("kind",Kind.class);entered=b.getBoolean("entered");closed=b.getBoolean("closed");hostile=b.getBoolean("hostile");tookScroll=b.getBoolean("took_scroll");center=b.getInt("center");decorations=b.getIntArray("decorations");}
}
