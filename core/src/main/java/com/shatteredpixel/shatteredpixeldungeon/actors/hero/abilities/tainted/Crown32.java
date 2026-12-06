package com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.ArmorAbility;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.*;
import com.shatteredpixel.shatteredpixeldungeon.effects.Crown32Visual;
import com.shatteredpixel.shatteredpixeldungeon.items.AlchemistEffects;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.ClassArmor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.levels.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.CrownSurface;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.utils.Bundle;
import java.util.ArrayList;

/** The second pair of tainted crown classes. Native class armor owns the charge. */
public abstract class Crown32 extends CrownAbility {
    protected Crown32(int cost,int icon,boolean aimed){super(cost,icon,aimed);}
    public static ArmorAbility[] rogue(){return new ArmorAbility[]{new BloodInVeins(),new MeatSleep(),new IcyWind()};}
    public static ArmorAbility[] huntress(){return new ArmorAbility[]{new MushroomPoison(),new ColossumDerum(),new ZergRush()};}
    @Override public int targetedPos(Char user,int dst){return dst;}

    public static boolean spectral(Char c){return c!=null&&c.buff(SpectralEnemy.class)!=null;}
    private static boolean rogue(Char c){return c instanceof Hero&&TaintedRogueAPI.rogue((Hero)c);}
    /** Symmetric combat exclusion; alignment is unchanged so other creatures are unaffected. */
    public static boolean blocked(Char a,Char b){return a!=null&&b!=null&&((rogue(a)&&spectral(b))||(spectral(a)&&rogue(b)));}
    public static boolean blockedDamage(Char target,Object source){
        if(source instanceof Char)return blocked((Char)source,target);
        if(Actor.currentActor() instanceof Char&&blocked((Char)Actor.currentActor(),target))return true;
        // Native offensive wand and armor-ability damage is attributed to the hero.
        return spectral(target)&&TaintedRogueAPI.rogue(Dungeon.hero)&&(source instanceof Wand||source instanceof ArmorAbility);
    }
    public static void retaliate(Char mushroom,Char attacker){
        if(mushroom instanceof FungalMob&&((FungalMob)mushroom).crownThorns&&mushroom.isAlive()&&attacker!=null&&attacker.isAlive()&&attacker.alignment==Char.Alignment.ENEMY)
            Buff.affect(attacker,Poison.class).set(Crown32Rules.POISON_TURNS);
    }
    private static boolean enemy(Mob m){return m.isAlive()&&m.alignment==Char.Alignment.ENEMY;}
    private static boolean physicalPossible(Hero h){return !Dungeon.level.pit[h.pos]&&!Dungeon.level.solid[h.pos];}
    private static void materialize(Hero h){TaintedRogueAPI.leave(h);if(h.HP<=0)h.HP=1;}
    private static void fx(int pos,String asset,int frames){GameScene.effect(new Crown32Visual(pos,pos,asset,frames));}

    public static class BloodInVeins extends Crown32 {
        public BloodInVeins(){super(Crown32Rules.BLOOD_COST,6,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(!physicalPossible(h)){invalid();return;}
            ArrayList<Mob> victims=new ArrayList<>();
            for(Mob m:Dungeon.level.mobs)if(enemy(m)&&visible(h,m.pos)&&m.invisible==0&&!Char.hasProp(m,Char.Property.BOSS)&&!spectral(m))victims.add(m);
            if(victims.isEmpty()){invalid();return;}if(!pay(armor,h))return;
            Buff.detach(h,MeatForm.class);materialize(h);
            for(Mob m:victims){Buff.affect(m,SpectralEnemy.class);if(m.isTargeting(h))m.clearEnemy();fx(m.pos,"effects/apd32_ghost_marker.png",1);}
            Buff.affect(h,Bleeding.class).set(Crown32Rules.BLEED_STRENGTH);
            fx(h.pos,"effects/apd32_bleeding_drop.png",1);finish(h);
        }
    }
    public static class MeatSleep extends Crown32 {
        public MeatSleep(){super(Crown32Rules.MEAT_COST,7,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(!TaintedRogueAPI.ghost(h)||!physicalPossible(h)){invalid();return;}
            if(!pay(armor,h))return;
            materialize(h);Buff.affect(h,MeatForm.class).remaining=Crown32Rules.MEAT_TURNS+1;
            // No PoundOfFlesh.consume or materialized() call: no forced aggro/spawn.
            h.spendAndNext(Actor.TICK);
        }
    }
    public static class IcyWind extends Crown32 {
        public IcyWind(){super(Crown32Rules.WIND_COST,8,false);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            ArrayList<Mob> victims=new ArrayList<>();
            for(Mob m:Dungeon.level.mobs)if(enemy(m)&&!spectral(m)&&Dungeon.level.distance(h.pos,m.pos)<=Crown32Rules.WIND_RADIUS&&visible(h,m.pos))victims.add(m);
            if(victims.isEmpty()){invalid();return;}if(!pay(armor,h))return;
            fx(h.pos,"effects/apd32_icy_burst.png",3);
            for(Mob m:victims){fx(m.pos,"effects/apd32_icy_burst.png",3);m.damage(Crown32Rules.windDamage(h.lvl),this);}
            // In ghost form do not dispel invisibility or run materialization.
            if(h.isAlive())h.spendAndNext(Actor.TICK);
        }
    }
    public static class MushroomPoison extends Crown32 {
        public MushroomPoison(){super(Crown32Rules.THORN_COST,9,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;
            Char c=Actor.findChar(target);
            if(!visible(h,target)||!(c instanceof FungalMob)||!c.isAlive()||(((FungalMob)c).kind()!=0&&((FungalMob)c).kind()!=3)||((FungalMob)c).crownThorns){invalid();return;}
            if(!pay(armor,h))return;
            ((FungalMob)c).crownThorns=true;fx(target,"effects/apd32_spiked_mushroom.png",3);finish(h);
        }
    }
    public static class ColossumDerum extends Crown32 {
        public ColossumDerum(){super(Crown32Rules.BOMB_COST,10,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;
            if(!visible(h,target)||!CrownSurface.canPlace(Dungeon.level,target,CrownSurface.FUNGAL_BOMB)){invalid();return;}
            if(!pay(armor,h))return;
            CrownSurface.place(target,CrownSurface.FUNGAL_BOMB);finish(h);
        }
    }
    /** Expands using the terrain at detonation, not at placement. Open doors connect rooms. */
    public static void explode(int origin){
        Level l=Dungeon.level;boolean[] open=new boolean[l.length()];
        for(int p=0;p<open.length;p++)open[p]=l.insideMap(p)&&l.passable[p]&&!l.solid[p]&&!l.pit[p];
        fx(origin,"effects/apd32_spore_trail.png",3);
        TaintedHuntressAPI.spawnCrownColony(Crown32Rules.connected(l.width(),l.height(),origin,open));
    }
    public static class ZergRush extends Crown32 {
        public ZergRush(){super(Crown32Rules.RUSH_COST,11,true);}
        @Override protected void activate(ClassArmor armor,Hero h,Integer target){
            if(target==null)return;Level l=Dungeon.level;
            if(!l.insideMap(target)||target==h.pos||(!l.visited[target]&&!visible(h,target))||!l.passable[target]||l.solid[target]||l.pit[target]||Actor.findChar(target)!=null||h.rooted||!AlchemistEffects.canMove(h,target)){invalid();return;}
            if(!pay(armor,h))return;
            int start=h.pos;
            for(int p:Crown32Rules.line(l.width(),start,target))if(!l.solid[p]&&!l.pit[p]){
                GameScene.add(Blob.seed(p,Crown32Rules.SPORE_TURNS,SporeCloud.class));
                Char c=Actor.findChar(p);if(c!=null&&c.alignment==Char.Alignment.ENEMY&&c.isAlive())Buff.affect(c,Spores.class);
                if(visible(h,p))fx(p,"effects/apd32_spore_trail.png",3);
            }
            GameScene.effect(new Crown32Visual(start,target,"effects/apd32_zerg_dash.png",3));
            ScrollOfTeleportation.appear(h,target);Dungeon.observe();GameScene.updateFog();if(h.isAlive())finish(h);
        }
    }
    /** Permanent, saved native buff. Does not confer global invulnerability. */
    public static class SpectralEnemy extends Buff {{revivePersists=true;type=buffType.NEUTRAL;}}
    /** Saved independent materialization timer; the Pound of Flesh is paused during it. */
    public static class MeatForm extends Buff {
        private float remaining;
        {type=buffType.POSITIVE;}
        @Override public int icon(){return BuffIndicator.TIME;}
        @Override public String desc(){return com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this,"desc",dispTurns(remaining));}
        public void advance(Hero h,float time){remaining-=time;if(remaining<=0){detach();TaintedRogueAPI.enter(h,0,true);}}
        @Override public String iconTextDisplay(){return Integer.toString(Math.max(0,(int)Math.ceil(remaining)));}
        @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("remaining",remaining);}
        @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);remaining=b.getFloat("remaining");}
    }
}
