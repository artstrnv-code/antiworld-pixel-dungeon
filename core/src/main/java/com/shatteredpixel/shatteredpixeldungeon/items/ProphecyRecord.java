package com.shatteredpixel.shatteredpixeldungeon.items;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.*;
import com.shatteredpixel.shatteredpixeldungeon.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Notes;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.utils.Bundle;
/** A read-on-pickup inscription; recorded independently of inventory capacity. */
public class ProphecyRecord extends Item {
 private static JsonValue records;private int id;
 {image=ItemSpriteSheet.PROPHECY_TABLET;}
 public ProphecyRecord(){}public ProphecyRecord(int id){this.id=id;refresh();}
 private static JsonValue entry(int id){if(records==null)records=new JsonReader().parse(Gdx.files.internal("apd/prophecy_records.json"));return records.get(id);}
 private boolean tablet(){return id<36;}private void refresh(){image=tablet()?ItemSpriteSheet.PROPHECY_TABLET:ItemSpriteSheet.PROPHECY_NOTE;}
 @Override public String title(){return (tablet()?"APD inscription ":"APD research ")+(100+Math.floorMod(id*37+19,101));}
 private String text(){JsonValue v=entry(id);return tablet()?v.getString("text"):v.getString(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.lang().code().equals("ru")?"ru":"en");}
 @Override public boolean doPickUp(Hero h,int p){String t=title(),s=text();boolean found=false;for(Notes.CustomRecord n:Notes.getRecords(Notes.CustomRecord.class))if(n.title().equals(t)){found=true;break;}if(!found)Notes.add(new Notes.CustomRecord(t,s));h.spendAndNext(1);if(!found)ShatteredPixelDungeon.runOnRenderThread(()->GameScene.show(tablet()?new WndAncientInscription(t,s):new WndMessage(s)));return true;}
 @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("prophecy_record_id",id);}
 @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);id=b.getInt("prophecy_record_id");refresh();}
 @Override public boolean isIdentified(){return true;}@Override public boolean isUpgradable(){return false;}
}
