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
    private int charges=4;private float progress;
    private static final int[] COST={2,1,1,1,1,1,3};
    private static final Talent[] TALENT={null,null,null,Talent.CURSED_CHARMS,Talent.BLIGHT,Talent.BLOODY_LIGHT,Talent.EXSANGUINATION};
    {image=ItemSpriteSheet.ANARCHIST_BOOK;unique=true;defaultAction=CAST;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public String status(){return charges+"/"+HereticRules.capacity(Dungeon.hero==null?1:Dungeon.hero.lvl);}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(HereticAPI.isHeretic(h))a.add(CAST);return a;}
    public void recharge(Hero h,float time){int cap=HereticRules.capacity(h.lvl);if(charges>=cap){progress=0;return;}progress+=time;while(progress>=30&&charges<cap){progress-=30;charges++;}updateQuickslot();}
    private boolean valid(Hero h,int id){return h==Dungeon.hero&&h.isAlive()&&h.ready&&h.belongings.contains(this)&&HereticAPI.isHeretic(h)&&charges>=COST[id]&&(TALENT[id]==null||h.hasTalent(TALENT[id]));}
    @Override public void execute(Hero h,String action){super.execute(h,action);if(!CAST.equals(action)||!HereticAPI.isHeretic(h)||!h.belongings.contains(this))return;ArrayList<Integer> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();for(int j=0;j<COST.length;j++){if(TALENT[j]!=null&&!h.hasTalent(TALENT[j]))continue;ids.add(j);labels.add(Messages.get(this,"spell"+j)+" ("+COST[j]+")");}GameScene.show(new WndOptions(name(),status(),labels.toArray(new String[0])){@Override protected boolean enabled(int i){return charges>=COST[ids.get(i)];}@Override protected boolean hasIcon(int i){return true;}@Override protected Image getIcon(int i){return new Image("interfaces/heretic_spells.png",16*ids.get(i),0,16,16);}@Override protected void onSelect(int i){castSpell(h,ids.get(i));}});}
    private void pay(Hero h,int id){charges-=COST[id];updateQuickslot();}
    private void finish(Hero h){if(h.isAlive()){h.sprite.operate(h.pos);h.spendAndNext(1f);}}
    private void castSpell(Hero h,int id){if(!valid(h,id))return;
        if(id==0){GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(AnarchistCookbook.class,"choose_item");}public boolean itemSelectable(Item i){return HereticAPI.canCurse(h,i);}public void onSelect(Item i){if(i!=null&&valid(h,id)&&HereticAPI.curse(h,i)){pay(h,id);finish(h);}}});return;}
        if(id==1||id==2||id==6){GameScene.selectCell(new CellSelector.Listener(){public String prompt(){return Messages.get(AnarchistCookbook.class,"choose_target");}public void onSelect(Integer cell){if(cell==null||!valid(h,id)||!Dungeon.level.insideMap(cell)||cell==h.pos||!Dungeon.level.heroFOV[cell])return;Ballistica ray=new Ballistica(h.pos,cell,Ballistica.PROJECTILE);if(ray.collisionPos.intValue()!=cell.intValue())return;Char enemy=Actor.findChar(cell);if(id!=1&&(enemy==null||enemy.alignment!=Char.Alignment.ENEMY))return;pay(h,id);if(id==1){CursedWand.CursedEffect effect=CursedWand.randomValidEffect(AnarchistCookbook.this,h,ray,true);h.busy();h.sprite.zap(cell);effect.FX(AnarchistCookbook.this,h,ray,()->{effect.effect(AnarchistCookbook.this,h,ray,true);finish(h);});return;}if(id==2){Hunger hunger=h.buff(Hunger.class);int n=hunger==null?0:hunger.hunger();enemy.damage(n>=Hunger.STARVING?Random.NormalIntRange(10,20):n>=Hunger.HUNGRY?Random.NormalIntRange(5,10):Random.NormalIntRange(2,5),AnarchistCookbook.this);}else Buff.affect(enemy,Doom.class);finish(h);}});return;}
        pay(h,id);if(id==3)Buff.prolong(h,HereticAPI.Charms.class,30);else if(id==4)Buff.affect(h,HereticAPI.CursedLuck.class).reset();else if(id==5){for(int n=0;n<3&&h.isAlive();n++)h.damage(1,this);if(h.isAlive())Buff.prolong(h,HereticAPI.BloodyLight.class,10);}finish(h);
    }
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("charges",charges);b.put("progress",progress);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);charges=b.getInt("charges");progress=b.getFloat("progress");}
}
