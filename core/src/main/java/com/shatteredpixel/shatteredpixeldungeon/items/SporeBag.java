package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.FungalMob;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.ArrayList;
/** Infinite, selected-cell spore spray. All gas modes also infect. */
public class SporeBag extends Item {
    private static final String SPRAY="SPRAY",TOXIC="TOXIC",PARALYTIC="PARALYTIC",CORROSIVE="CORROSIVE";
    {image=ItemSpriteSheet.SPORE_BAG;unique=true;defaultAction=SPRAY;usesTargeting=true;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);a.add(SPRAY);if(TaintedHuntressAPI.queen(h)){a.add(TOXIC);if(h.lvl>=20)a.add(PARALYTIC);if(h.lvl>=30)a.add(CORROSIVE);}return a;}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!TaintedHuntressAPI.huntress(h)||!actions(h).contains(action)||!(SPRAY.equals(action)||TOXIC.equals(action)||PARALYTIC.equals(action)||CORROSIVE.equals(action)))return;GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return Messages.get(SporeBag.class,"prompt");}public void onSelect(Integer cell){if(cell==null||Dungeon.hero!=h||!h.ready||!h.belongings.contains(SporeBag.this))return;if(!Dungeon.level.insideMap(cell)||Dungeon.level.solid[cell]||Dungeon.level.distance(h.pos,cell)>6||(h.pos!=cell&&new Ballistica(h.pos,cell,Ballistica.STOP_TARGET|Ballistica.STOP_SOLID).collisionPos.intValue()!=cell.intValue())){GLog.w(Messages.get(SporeBag.class,"invalid"));return;}spray(h,cell,action);}});}
    private void spray(Hero h, int cell, String action) {
        // Resolve power once: a lethal hit can grow a mushroom during this spray.
        final int directDamage = TaintedHuntressAPI.sporeDamage();
        for (int p = 0; p < Dungeon.level.length(); p++) {
            if (Dungeon.level.distance(p, cell) > 1 || Dungeon.level.solid[p]
                    || (cell != p && new Ballistica(cell, p,
                    Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos.intValue() != p)) {
                continue;
            }
            GameScene.add(Blob.seed(p, 3, SporeCloud.class));
            Char c = Actor.findChar(p);
            if (c != null && c.isAlive() && c.alignment == Char.Alignment.ENEMY) {
                // Infect first so a lethal spray can grow fungi via the existing death hook.
                if (c.buff(Spores.class) == null) Buff.affect(c, Spores.class);
                // Direct damage is independent of infection ticks and accuracy rolls.
                c.damage(directDamage, this);
            }
            if (TaintedHuntressAPI.mother(h)) {
                if (c instanceof FungalMob) c.HP = Math.min(c.HT, c.HP + Math.max(1, c.HT / 4));
                else if (c == null && h.lvl >= 20 && p == cell) TaintedHuntressAPI.spawn(p, 0);
            }
            if (TOXIC.equals(action)) GameScene.add(Blob.seed(p, 8, ToxicGas.class));
            if (PARALYTIC.equals(action)) GameScene.add(Blob.seed(p, 8, ParalyticGas.class));
            if (CORROSIVE.equals(action)) {
                GameScene.add(((CorrosiveGas) Blob.seed(p, 8, CorrosiveGas.class)).setStrength(3));
            }
        }
        h.sprite.operate(cell);
        h.spendAndNext(1f);
    }
}
