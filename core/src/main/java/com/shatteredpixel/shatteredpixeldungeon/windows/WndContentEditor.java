package com.shatteredpixel.shatteredpixeldungeon.windows;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.content.*;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Reflection;
import java.util.*;
/** Paged selection: choices only affect a fresh run, not its current generation. */
public final class WndContentEditor {
 private static String m(String k){return Messages.get(WndContentEditor.class,k);}
 private static void show(WndOptions w){ShatteredPixelDungeon.scene().addToFront(w);}
 public static void open(){if(!MetaGame.isUnlocked(ParadiseContent.EDITOR))return;show(new WndOptions(m("title"),m("desc"),m("regions"),m("items"),m("rat")){@Override protected void onSelect(int i){if(i==0)regions();else if(i==1)items(0);else show(new WndOptions(m("rat"),state("branch.rat"),m("random"),m("off")){@Override protected void onSelect(int j){ParadiseProfile.mode("branch.rat",j);open();}});}});}
 private static void regions(){String[] ids={FrozenContent.ID,GehennaContent.ID,DinosaurContent.ID,ServerContent.ID,ShadowContent.ID};String[] names=new String[ids.length];for(int i=0;i<ids.length;i++)names[i]=m(ids[i])+" — "+state(ids[i]);show(new WndOptions(m("regions"),m("desc"),names){@Override protected void onSelect(int i){mode(ids[i],m(ids[i]),()->regions());}});}
 private static String state(String id){return m(ParadiseProfile.mode(id)==1?"off":ParadiseProfile.mode(id)==2?"always":"random");}
 private static void mode(String id,String name,Runnable back){show(new WndOptions(name,state(id),m("random"),m("off"),m("always")){@Override protected void onSelect(int i){ParadiseProfile.mode(id,i);back.run();}});}
 private static void items(int page){List<Map.Entry<Class<? extends Item>,String>> a=new ArrayList<>(ContentGame.editableItems().entrySet());a.sort(Comparator.comparing(Map.Entry::getValue));int start=page*7,end=Math.min(a.size(),start+7);List<String> opts=new ArrayList<>();for(int k=start;k<end;k++){Item i=Reflection.newInstance(a.get(k).getKey());opts.add((i==null?a.get(k).getValue():i.name())+" — "+state(a.get(k).getValue()));}if(page>0)opts.add("<");if(end<a.size())opts.add(">");show(new WndOptions(m("items"),m("desc"),opts.toArray(new String[0])){@Override protected void onSelect(int i){if(i<end-start){var e=a.get(start+i);Item item=Reflection.newInstance(e.getKey());mode(e.getValue(),item==null?e.getValue():item.name(),()->items(page));}else if(page>0&&i==end-start)items(page-1);else items(page+1);}});}
}
