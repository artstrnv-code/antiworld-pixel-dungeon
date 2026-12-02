package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndAlchemistGun;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** Unique inventory weapon; no equipment slot is required. */
public class AlchemistGun extends Item {
    public static final String AC_MIX="MIX", AC_FIRE="FIRE";
    private AlchemistGunRules.Mix mixture;
    private int shots, capacity;
    {image=ItemSpriteSheet.ALCHEMIST_GUN;defaultAction=AC_MIX;unique=true; bones=false;}
    public int shots(){return shots;}
    public int capacity(){return capacity;}
    public String mixtureName(){return mixture==null?Messages.get(this,"empty"):nameOf(mixture);}
    public static String nameOf(AlchemistGunRules.Mix m){return Messages.get(AlchemistGun.class,"mix_"+m.name().toLowerCase(java.util.Locale.ROOT));}
    void load(AlchemistGunRules.Mix m,int count){mixture=m;shots=capacity=count;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public int value(){return 0;}
    @Override public String defaultAction(){return shots>0?AC_FIRE:AC_MIX;}
    @Override public String status(){return shots+"/"+capacity;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=new ArrayList<>();if(AlchemistGunAPI.alchemist(h)){a.add(AC_MIX);if(shots>0)a.add(AC_FIRE);}return a;}
    @Override public void execute(Hero h,String action){
        if(!AlchemistGunAPI.alchemist(h)||!h.belongings.contains(this)||!h.ready)return;
        if(!AC_MIX.equals(action)&&!AC_FIRE.equals(action))return;
        // Native item lifecycle cancels movement and any previous targeting listener.
        super.execute(h,action);
        if(AC_MIX.equals(action)){GameScene.show(new WndAlchemistGun(h,this,new Item[3]));return;}
        if(shots<=0||mixture==null){GLog.w(Messages.get(this,"empty"));return;}
        GameScene.selectCell(new CellSelector.Listener(){
            @Override public String prompt(){return Messages.get(AlchemistGun.this,"target");}
            @Override public void onSelect(Integer cell){
                if(cell==null||shots<=0||Dungeon.hero!=h||!h.isAlive()||!h.ready
                        ||!h.belongings.contains(AlchemistGun.this))return;
                // Convert to a primitive: Integer reference equality fails for most map cells.
                final int target=cell.intValue();
                if(!Dungeon.level.insideMap(target)||Dungeon.level.solid[target]||!Dungeon.level.heroFOV[target]){
                    GLog.w(Messages.get(AlchemistGun.this,"invalid_target"));return;
                }
                if(Dungeon.level.distance(h.pos,target)>AlchemistGunRules.RANGE){
                    GLog.w(Messages.get(AlchemistGun.this,"out_of_range",AlchemistGunRules.RANGE));return;
                }
                Ballistica ray=new Ballistica(h.pos,target,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID);
                if(!AlchemistGunRules.reachesTarget(ray.collisionPos,target)){
                    GLog.w(Messages.get(AlchemistGun.this,"blocked_target"));return;
                }
                final AlchemistGunRules.Mix fired=mixture;
                shots--;updateQuickslot();
                QuickSlotButton.target(Actor.findChar(target));
                h.busy();
                h.sprite.zap(target);
                Sample.INSTANCE.play(Assets.Sounds.ZAP);
                // Native projectile feedback; self-target has no flight distance.
                if(target==h.pos){
                    AlchemistEffects.fire(h,target,fired);h.spendAndNext(1f);
                }else{
                    MagicMissile.boltFromChar(h.sprite.parent,MagicMissile.MAGIC_MISSILE,h.sprite,target,()->{
                        AlchemistEffects.fire(h,target,fired);h.spendAndNext(1f);
                    });
                }
            }
        });
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("mixture",mixture==null?"":mixture.name());b.put("shots",shots);b.put("capacity",capacity);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);try{mixture=AlchemistGunRules.Mix.valueOf(b.getString("mixture"));}catch(IllegalArgumentException e){mixture=null;}capacity=Math.max(0,b.getInt("capacity"));shots=mixture==null?0:Math.max(0,Math.min(capacity,b.getInt("shots")));}
}
