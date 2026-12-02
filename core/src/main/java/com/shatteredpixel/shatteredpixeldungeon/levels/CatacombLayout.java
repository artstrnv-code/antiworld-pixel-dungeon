package com.shatteredpixel.shatteredpixeldungeon.levels;

import java.util.*;

/** Engine-independent room maze. The spanning tree never contains a destructible obstacle. */
public final class CatacombLayout {
    public static final int SIZE=65, ROOMS=7, PITCH=9;
    public static final int WALL=0, FLOOR=1, WOOD=2, STONE=3, DAMP=4;
    public final int[] tiles=new int[SIZE*SIZE];
    public final List<Integer> traps=new ArrayList<>(), loot=new ArrayList<>();
    public final int entry, exit;
    private final Random random;
    private int center(int r){return 5+(r%ROOMS)*PITCH+(5+(r/ROOMS)*PITCH)*SIZE;}
    private List<Integer> neighbours(int r){List<Integer> n=new ArrayList<>();if(r%ROOMS>0)n.add(r-1);if(r%ROOMS<ROOMS-1)n.add(r+1);if(r>=ROOMS)n.add(r-ROOMS);if(r<ROOMS*(ROOMS-1))n.add(r+ROOMS);return n;}
    private void passage(int a,int b,int obstacle){int p=center(a),q=center(b),step=Integer.signum(q-p)*(Math.abs(q-p)>SIZE?SIZE:1);for(int i=0;i<=PITCH;i++,p+=step)tiles[p]=i==PITCH/2?obstacle:FLOOR;}
    public CatacombLayout(long seed){
        random=new Random(seed); int count=ROOMS*ROOMS;
        for(int r=0;r<count;r++){int p=center(r);for(int dy=-3;dy<=3;dy++)for(int dx=-3;dx<=3;dx++)tiles[p+dx+dy*SIZE]=FLOOR;}
        boolean[] seen=new boolean[count];int[] distance=new int[count];boolean[][] tree=new boolean[count][count];
        int first=random.nextInt(count),far=first;ArrayDeque<Integer> stack=new ArrayDeque<>();stack.push(first);seen[first]=true;
        while(!stack.isEmpty()) {int a=stack.peek();List<Integer> n=neighbours(a);n.removeIf(b->seen[b]);if(n.isEmpty()){stack.pop();continue;}int b=n.get(random.nextInt(n.size()));seen[b]=true;tree[a][b]=tree[b][a]=true;distance[b]=distance[a]+1;if(distance[b]>distance[far])far=b;passage(a,b,FLOOR);stack.push(b);}
        entry=center(first);exit=center(far);
        for(int a=0;a<count;a++)for(int b:neighbours(a))if(a<b&&!tree[a][b]&&random.nextInt(100)<55)passage(a,b,random.nextBoolean()?WOOD:STONE);
        // Keep the cross of every room clear: traps and loot are off the guaranteed path.
        for(int r=0;r<count;r++){int p=center(r);List<Integer> side=new ArrayList<>();for(int dy=-3;dy<=3;dy++)for(int dx=-3;dx<=3;dx++)if(dx!=0&&dy!=0){int c=p+dx+dy*SIZE;if(Math.abs(dx)<=2&&Math.abs(dy)<=2)side.add(c);if(random.nextInt(12)==0)tiles[c]=DAMP;}
            Collections.shuffle(side,random);if(r!=first&&r!=far){traps.add(side.remove(0));if(random.nextBoolean())traps.add(side.remove(0));loot.add(side.remove(0));}}
        Collections.shuffle(loot,random);
    }
}
