package com.shatteredpixel.shatteredpixeldungeon.tiles;
import com.watabou.noosa.Tilemap;
import com.watabou.utils.Bundle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.levels.VoidLevel;
/** Persisted floor overlay; frames 0..3 identify linked portal pairs. */
public class VoidDecoration extends CustomTilemap {
    private int frame;
    public VoidDecoration(){texture="sprites/void_portal_pairs.png";}
    public VoidDecoration(int frame){this();this.frame=frame;}
    @Override public Tilemap create(){Tilemap t=super.create();t.map(new int[]{frame},1);return t;}
    @Override public String name(int x,int y){return Messages.get(VoidLevel.class,"portal_name",frame+1);}
    @Override public String desc(int x,int y){return Messages.get(VoidLevel.class,"portal_desc");}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("frame",frame);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);frame=b.getInt("frame");}
}
