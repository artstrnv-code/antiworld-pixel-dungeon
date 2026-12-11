package com.shatteredpixel.shatteredpixeldungeon.levels;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
/** A digital ray can point at any target cell, not only the eight compass directions. */
public final class TelegraphedAttackAPI {
    private TelegraphedAttackAPI(){}
    public static int[] slash(Level l,int from,int target,int range){
        return AncientGeometry.ray(l.width(),l.height(),l.solid,from,target,range);
    }
    public static void warn(int[] cells){for(int p:cells)GameScene.targetedCell(p,0xE16E52,1f);}
    public static int hit(int[] cells,Char source,int damage){int dealt=0;java.util.HashSet<Char> victims=new java.util.HashSet<>();for(int p:cells){Char target=Actor.findChar(p);if(target!=null&&target!=source&&target.alignment!=source.alignment&&victims.add(target)){int before=target.HP;target.damage(damage,source);dealt+=Math.max(0,before-target.HP);}}return dealt;}
}
