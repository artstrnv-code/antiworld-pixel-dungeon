package com.shatteredpixel.shatteredpixeldungeon.levels;
/** Pure wall-pocket search. Only the selected doorway touches existing open terrain. */
public final class ChallengeShopAnnex {
    private ChallengeShopAnnex(){}
    public static final class Plan {
        public final int x,y,size,door,access;
        public Plan(int x,int y,int size,int door,int access){this.x=x;this.y=y;this.size=size;this.door=door;this.access=access;}
    }
    private static int distance(int a,int b,int w){return Math.max(Math.abs(a%w-b%w),Math.abs(a/w-b/w));}
    public static Plan find(int w,int h,boolean[] wall,boolean[] access,int entry){
        for(int size=8;size>=5;size--){Plan best=null;int score=Integer.MAX_VALUE;
            for(int y=1;y+size<h;y++)for(int x=1;x+size<w;x++){
                boolean ok=true;for(int yy=y;yy<y+size&&ok;yy++)for(int xx=x;xx<x+size;xx++)if(!wall[xx+yy*w]){ok=false;break;}
                if(!ok)continue;
                for(int i=1;i<size-1;i++)for(int side=0;side<4;side++){
                    int door,adj;
                    if(side==0){door=x+i+y*w;adj=door-w;}else if(side==1){door=x+i+(y+size-1)*w;adj=door+w;}else if(side==2){door=x+(y+i)*w;adj=door-1;}else{door=x+size-1+(y+i)*w;adj=door+1;}
                    if(!access[adj]||distance(door,entry,w)<4)continue;
                    int d=distance(door,entry,w);if(d<score){score=d;best=new Plan(x,y,size,door,adj);}
                }
            }
            if(best!=null)return best;
        }
        return null;
    }
}
