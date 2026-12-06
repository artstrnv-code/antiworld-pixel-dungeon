// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.builders;
import java.util.function.IntUnaryOperator;

/** Rings or a continuous square spiral, with the exit at the core. */
public final class ReactorBuilder {
    private ReactorBuilder(){}
    public static RegionalBuilder.Layout build(IntUnaryOperator r){return build(r,r.applyAsInt(2)==0);}
    public static RegionalBuilder.Layout build(IntUnaryOperator r,boolean spiral){
        int n=RegionalBuilder.between(r,20,24)*2+1,c=n/2,outer=c-5;
        RegionalBuilder.Layout l=new RegionalBuilder.Layout(n,n);l.spiral=spiral;
        if(spiral){
            int a=c-outer,b=c+outer,x=a,y=a,step=6;
            l.entry=l.cell(x,y);
            while(a<=b){
                l.line(x,y,b,y,3);x=b;
                l.line(x,y,x,b,3);y=b;
                l.line(x,y,a,b,3);x=a;
                if(a+step>b-step)break;
                l.line(x,y,x,a+step,3);y=a+step;
                a+=step;b-=step;
            }
            l.line(x,y,c,y,3);l.line(c,y,c,c,3);
        }else{
            int inner=outer/2;
            for(int radius:new int[]{outer,inner}){
                int a=c-radius,b=c+radius;l.line(a,a,b,a,3);l.line(b,a,b,b,3);l.line(b,b,a,b,3);l.line(a,b,a,a,3);
                // Corner machinery halls widen the ring locally without opening the core.
                for(int x:new int[]{a,b})for(int y:new int[]{a,b}){RegionalBuilder.Chamber room=new RegionalBuilder.Chamber(x-2,y-2,5,5);l.fill(room);l.rooms.add(room);}
            }
            l.line(c,c-outer,c,c-inner,3);l.line(c,c+inner,c,c+outer,3);
            l.line(c-inner,c,c,c,3);if(r.applyAsInt(2)==0)l.line(c,c,c+inner,c,3);
            l.entry=l.cell(c,c-outer);
        }
        l.fill(new RegionalBuilder.Chamber(c-1,c-1,3,3));l.exit=l.cell(c,c);
        // Rotate/reflect whole layout to vary entry and winding without invalidating corridors.
        int rotation=r.applyAsInt(4);boolean mirror=r.applyAsInt(2)==0;
        RegionalBuilder.Layout out=new RegionalBuilder.Layout(n,n);out.spiral=spiral;
        for(int i=0;i<l.open.length;i++)if(l.open[i])out.open[transform(i,n,rotation,mirror)]=true;
        for(RegionalBuilder.Chamber room:l.rooms){
            int a=transform(l.cell(room.x,room.y),n,rotation,mirror),b=transform(l.cell(room.x+room.w-1,room.y+room.h-1),n,rotation,mirror);
            out.rooms.add(new RegionalBuilder.Chamber(Math.min(a%n,b%n),Math.min(a/n,b/n),Math.abs(a%n-b%n)+1,Math.abs(a/n-b/n)+1));
        }
        out.entry=transform(l.entry,n,rotation,mirror);out.exit=transform(l.exit,n,rotation,mirror);
        if(!out.connected())throw new IllegalStateException("disconnected reactor");return out;
    }
    private static int transform(int p,int n,int rotation,boolean mirror){int x=p%n,y=p/n;if(mirror)x=n-1-x;while(rotation-->0){int t=x;x=n-1-y;y=t;}return x+y*n;}
}
