package com.shatteredpixel.shatteredpixeldungeon.items.heretic;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.CursedWand;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import java.util.ArrayList;
/** Independent spell charges; selection never spends a charge until validated. */
public class AnarchistCookbook extends Item {
    private static final String CAST="CAST";
    protected int charges=4;private float progress;
    private static final int[] COST={2,1,1,1,1,1,3};
    private static final Talent[] TALENT={null,null,null,Talent.CURSED_CHARMS,Talent.BLIGHT,Talent.BLOODY_LIGHT,Talent.EXSANGUINATION};
    {image=ItemSpriteSheet.ANARCHIST_BOOK;unique=true;defaultAction=CAST;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public String status(){return charges+"/"+HereticRules.capacity(Dungeon.hero==null?1:Dungeon.hero.lvl);}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(usableBy(h))a.add(CAST);return a;}
    public void recharge(Hero h,float time){int cap=HereticRules.capacity(h.lvl);if(charges>=cap){progress=0;return;}progress+=time;while(progress>=30&&charges<cap){progress-=30;charges++;}updateQuickslot();}
    protected int castCost(int id){return COST[id];}
    protected boolean usableBy(Hero h){return HereticAPI.isHeretic(h);}
    protected boolean spellAllowed(Hero h,int id){return TALENT[id]==null||h.hasTalent(TALENT[id]);}
    private boolean valid(Hero h,int id){return h==Dungeon.hero&&h.isAlive()&&h.ready&&h.belongings.contains(this)&&usableBy(h)&&charges>=castCost(id)&&spellAllowed(h,id);}
    @Override public void execute(Hero h, String action) {
        super.execute(h, action);
        if (!CAST.equals(action) || !usableBy(h) || !h.belongings.contains(this)) return;
        ArrayList<Integer> ids = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        for (int id = 0; id < COST.length; id++) {
            if (!spellAllowed(h,id)) continue;
            ids.add(id);
            labels.add(Messages.get(this, "spell" + id) + " (" + castCost(id) + ")");
        }
        GameScene.show(new WndOptions(name(), status(), labels.toArray(new String[0])) {
            @Override protected boolean enabled(int i) { return charges >= castCost(ids.get(i)); }
            @Override protected boolean hasIcon(int i) { return true; }
            @Override protected Image getIcon(int i) { return spellIcon(ids.get(i)); }
            @Override protected boolean hasInfo(int i) { return true; }
            @Override protected void onInfo(int i) {
                int id = ids.get(i);
                // Information never casts a spell, spends charges, or closes the list.
                String text = Messages.get(AnarchistCookbook.this, "spell" + id + "_desc");
                GameScene.show(new WndTitledMessage(spellIcon(id),
                        Messages.get(AnarchistCookbook.this, "spell" + id),
                        text + "\n\n" + Messages.get(AnarchistCookbook.this, "spell_cost", castCost(id))));
            }
            @Override protected void onSelect(int i) { castSpell(h, ids.get(i)); }
        });
    }
    private Image spellIcon(int id) {
        return new Image("interfaces/heretic_spells.png", 16*id, 0, 16, 16);
    }
    protected void pay(Hero h,int id){charges-=castCost(id);updateQuickslot();}
    private void finish(Hero h){if(h.isAlive()){h.sprite.operate(h.pos);h.spendAndNext(1f);}}
    private void castSpell(Hero h,int id){if(!valid(h,id))return;
        if(id==0){GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(AnarchistCookbook.class,"choose_item");}public boolean itemSelectable(Item i){return HereticAPI.canCurse(h,i);}public void onSelect(Item i){if(i!=null&&valid(h,id)&&HereticAPI.curse(h,i)){pay(h,id);finish(h);}}});return;}
        if(id==1||id==2||id==6){GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return Messages.get(AnarchistCookbook.class,"choose_target");}public void onSelect(Integer cell){if(cell==null||!valid(h,id)||!Dungeon.level.insideMap(cell)||cell==h.pos||!Dungeon.level.heroFOV[cell])return;Ballistica ray=new Ballistica(h.pos,cell,Ballistica.PROJECTILE);if(ray.collisionPos.intValue()!=cell.intValue())return;Char enemy=Actor.findChar(cell);if(id!=1&&(enemy==null||enemy.alignment!=Char.Alignment.ENEMY))return;pay(h,id);if(id==1){CursedWand.CursedEffect effect=CursedWand.randomValidEffect(AnarchistCookbook.this,h,ray,true);h.busy();h.sprite.zap(cell);effect.FX(AnarchistCookbook.this,h,ray,()->{effect.effect(AnarchistCookbook.this,h,ray,true);finish(h);});return;}if(id==2){Hunger hunger=h.buff(Hunger.class);int n=hunger==null?0:hunger.hunger();enemy.damage(n>=Hunger.STARVING?Random.NormalIntRange(10,20):n>=Hunger.HUNGRY?Random.NormalIntRange(5,10):Random.NormalIntRange(2,5),AnarchistCookbook.this);}else Buff.affect(enemy,Doom.class);finish(h);}});return;}
        pay(h,id);if(id==3)Buff.prolong(h,HereticAPI.Charms.class,30);else if(id==4)Buff.affect(h,HereticAPI.CursedLuck.class).reset();else if(id==5){for(int n=0;n<3&&h.isAlive();n++)h.damage(1,this);if(h.isAlive())Buff.prolong(h,HereticAPI.BloodyLight.class,10);}finish(h);
    }
    public void crownAll(Hero h,int cell){
        ArrayList<Item> candidates=new ArrayList<>();for(Item i:h.belongings)if(HereticAPI.canCurse(h,i))candidates.add(i);
        if(!candidates.isEmpty())HereticAPI.curse(h,Random.element(candidates));
        Char enemy=Actor.findChar(cell);
        if(enemy!=null&&enemy.alignment==Char.Alignment.ENEMY){Hunger hunger=h.buff(Hunger.class);int n=hunger==null?0:hunger.hunger();Buff.affect(enemy,Doom.class);enemy.damage(n>=Hunger.STARVING?Random.NormalIntRange(10,20):n>=Hunger.HUNGRY?Random.NormalIntRange(5,10):Random.NormalIntRange(2,5),h);}
        Buff.prolong(h,HereticAPI.Charms.class,30);Buff.affect(h,HereticAPI.CursedLuck.class).reset();
        for(int n=0;n<3&&h.isAlive();n++)h.damage(1,this);if(!h.isAlive())return;Buff.prolong(h,HereticAPI.BloodyLight.class,10);
        Ballistica ray=new Ballistica(h.pos,cell,Ballistica.STOP_TARGET);
        CursedWand.CursedEffect effect=CursedWand.randomValidEffect(this,h,ray,true);effect.effect(this,h,ray,true);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("charges",charges);b.put("progress",progress);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);charges=b.getInt("charges");progress=b.getFloat("progress");}
}
