package com.shatteredpixel.shatteredpixeldungeon.sprites;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.WalkingCastleBoss;
import com.shatteredpixel.shatteredpixeldungeon.levels.ModularWeaponAPI;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
public class CityExpansionSprite extends AncientSprite {
 protected CityExpansionSprite(String name){super(name,16,new int[]{0},new int[]{1,0,2,0},new int[]{3},new int[]{4});}
 public static class Spirit extends CityExpansionSprite{public Spirit(){super("paradise_spirit");}}
 public static class Guard extends CityExpansionSprite{public Guard(){super("paradise_guard");}}
 public static class Snomancer extends CityExpansionSprite{public Snomancer(){super("paradise_snomancer");}}
 public static class Jumper extends CityExpansionSprite{public Jumper(){super("paradise_jumper");}}
 public static class Ghost extends CityExpansionSprite{public Ghost(){super("paradise_ghost");}}
 public static class Dispenser extends CityExpansionSprite{public Dispenser(){super("castle_dispenser");}}
 public static class Castle extends AncientSprite {
    private final Image[] modules=new Image[ModularWeaponAPI.COUNT];
    public Castle(){super("castle_body",208,new int[]{0},new int[]{0},new int[]{0},new int[]{0});for(int i=0;i<modules.length;i++){modules[i]=new Image("sprites/castle_weapon_"+ModularWeaponAPI.kind(i)+".png",0,0,16,16);modules[i].originToCenter();}}
    @Override public PointF worldToCamera(int cell){PointF p=super.worldToCamera(cell);p.y+=96;return p;}
    @Override public void turnTo(int from,int to){} // Keep the footprint and attachment coordinates aligned.
    @Override public void draw(){super.draw();if(!(ch instanceof WalkingCastleBoss)||!ch.isAlive()||!visible)return;WalkingCastleBoss boss=(WalkingCastleBoss)ch;
      for(int i=0;i<modules.length;i++){Image m=modules[i];int s=boss.slot(i);m.camera=camera();m.x=x+16*ModularWeaponAPI.x(s);m.y=y+16*ModularWeaponAPI.y(s);m.frame(boss.firing(i)?16:0,0,16,16);m.angle=90*(s/6);m.draw();}}
    @Override public void destroy(){for(Image m:modules)if(m!=null)m.destroy();super.destroy();}
 }
}
