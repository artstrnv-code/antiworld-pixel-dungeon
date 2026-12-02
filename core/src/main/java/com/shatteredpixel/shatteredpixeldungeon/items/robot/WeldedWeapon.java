package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;
/** A fused weapon owns the original objects, including their levels and enchantments. */
public class WeldedWeapon extends MeleeWeapon {
    private MeleeWeapon a=new Rapier(),b=new Rapier();private boolean second;private transient float delay=1f;
    public void rememberDelay(Char c){delay=current().delayFactor(c);}
    public float lastDelay(){return delay;}
    {image=ItemSpriteSheet.STEAM_SHARD;tier=1;}
    public void set(MeleeWeapon first,MeleeWeapon other){a=first;b=other;}
    public MeleeWeapon[] components(){return new MeleeWeapon[]{a,b};}
    public MeleeWeapon current(){return second?b:a;}
    public void advance(){second=!second;}
    @Override public int min(int lvl){return current().min();}
    @Override public int max(int lvl){return current().max();}
    @Override public int STRReq(int lvl){return current().STRReq();}
    @Override public int damageRoll(Char c){return current().damageRoll(c);}
    @Override public float accuracyFactor(Char c,Char target){return current().accuracyFactor(c,target);}
    @Override public float delayFactor(Char c){return current().delayFactor(c);}
    @Override public int reachFactor(Char c){return current().reachFactor(c);}
    @Override public int defenseFactor(Char c){return current().defenseFactor(c);}
    @Override public int proc(Char c,Char target,int damage){return current().proc(c,target,damage);}
    @Override public boolean isUpgradable(){return false;}
    @Override public void storeInBundle(Bundle bnd){super.storeInBundle(bnd);bnd.put("a",a);bnd.put("b",b);bnd.put("second",second);}
    @Override public void restoreFromBundle(Bundle bnd){super.restoreFromBundle(bnd);a=(MeleeWeapon)bnd.get("a");b=(MeleeWeapon)bnd.get("b");second=bnd.getBoolean("second");}
}
