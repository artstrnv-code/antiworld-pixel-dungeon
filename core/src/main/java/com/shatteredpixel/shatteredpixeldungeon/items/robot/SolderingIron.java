package com.shatteredpixel.shatteredpixeldungeon.items.robot;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.*;
public class SolderingIron extends Item {
    private static final String SERVICE="SERVICE", CROWN="CROWN_ABILITY";
    {image=ItemSpriteSheet.SOLDERING_IRON;unique=true;defaultAction=SERVICE;}
    @Override public boolean isIdentified(){return true;}
    @Override public boolean isUpgradable(){return false;}
    @Override public ArrayList<String> actions(Hero h){ArrayList<String> a=super.actions(h);if(MechanicalHunterAPI.robot(h))a.add(SERVICE);if(com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.Crown33.robotHasCrown(h))a.add(CROWN);return a;}
    @Override public String actionName(String action,Hero h){return CROWN.equals(action)&&h.armorAbility!=null?h.armorAbility.name()+" ("+(int)h.crownCharge+"%)":super.actionName(action,h);}
    @Override public void execute(Hero h,String action){if(CROWN.equals(action)){if(h.belongings.contains(this))com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.tainted.CrownAbility.useMage(h);return;}super.execute(h,action);if(SERVICE.equals(action)&&MechanicalHunterAPI.robot(h)&&h.belongings.contains(this))menu(h);}
    private String status(Hero h){int[] n=MechanicalHunterAPI.materials(h);return Messages.get(this,"status",h.HP,h.HT,h.STR(),n[0],n[1],n[2],n[3]);}
    private String label(Hero h,int op){int[] c=op==1&&h.belongings.getItem(WeldingBadge.class)!=null?new int[4]:MechanicalHunterAPI.cost(h,op);return Messages.get(this,"op"+op)+"  "+c[0]+"/"+c[1]+"/"+c[2]+"/"+c[3];}
    private void menu(Hero h){GameScene.show(new WndOptions(name(),status(h),label(h,0),Messages.get(this,"weld"),Messages.get(this,"upgrade"),Messages.get(this,"ledger")){
        @Override protected void onSelect(int i){if(i==0)perform(h,0,null);else if(i==1)submenu(h,1,3);else if(i==2)submenu(h,4,7);else ledger(h);}});}
    private void submenu(Hero h,int first,int last){String[] labels=new String[last-first+1];for(int i=first;i<=last;i++)labels[i-first]=label(h,i);GameScene.show(new WndOptions(name(),status(h),labels){@Override protected void onSelect(int i){int op=first+i;if(op<=3)GameScene.selectItem(new WndBag.ItemSelector(){public String textPrompt(){return Messages.get(SolderingIron.class,"select");}public boolean itemSelectable(Item i){return MechanicalHunterAPI.canWeld(i,op)&&!i.isEquipped(h);}public void onSelect(Item i){if(i!=null)perform(h,op,i);}});else perform(h,op,null);}});}
    private void perform(Hero h,int op,Item i){if(!MechanicalHunterAPI.perform(h,op,i))GLog.w(Messages.get(this,"unavailable"));}
    private void ledger(Hero h){StringBuilder b=new StringBuilder();for(Item i:h.robotState.weapons)b.append(i.name()).append("\n");for(Item i:h.robotState.armor)b.append(i.name()).append("\n");for(Item i:h.robotState.rings)b.append(i.name()).append("\n");GameScene.show(new WndTitledMessage(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(this),Messages.get(this,"ledger"),b.length()==0?"—":b.toString()));}
}
