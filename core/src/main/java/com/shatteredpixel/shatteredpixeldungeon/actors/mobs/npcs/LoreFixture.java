// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.*;
import com.shatteredpixel.shatteredpixeldungeon.windows.*;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;

/** Immovable readable objects, plus a neutral pilgrim; no combat or loot. */
public class LoreFixture extends NPC {
    public static final int TABLET=0,PILGRIM=1,TERMINAL=2,RACK=3,GOLD_STATUE=4,INDOR_NOTE=5,MEMORY_STATUE=6,RED_SPIKE=7;
    private static final String[] KEYS={"tablet","pilgrim","terminal","rack","statue","note","memory","spike"};
    public int kind,number,left,top,right,bottom;
    public boolean activated;
    {spriteClass=Art.class;properties.add(Property.IMMOVABLE);properties.add(Property.OBJECT);}
    public LoreFixture(){}
    public LoreFixture(int kind,int number){this.kind=kind;this.number=number;}
    public boolean insideRoom(Level l,int c){return kind<=INDOR_NOTE&&c%l.width()>left&&c%l.width()<right&&c/l.width()>top&&c/l.width()<bottom;}
    private String msg(String key){return Messages.get(LoreFixture.class,key);}
    @Override public String name(){return msg(KEYS[kind]);}
    @Override public String description(){return msg(KEYS[kind]+"_desc");}
    @Override public boolean interact(Char ch){
        if(!(ch instanceof Hero))return true;Hero h=(Hero)ch;
        Game.runOnRenderThread(()->{
            if(kind==MEMORY_STATUE||kind==RED_SPIKE){if(activated&&kind!=MEMORY_STATUE)return;GameScene.show(new WndOptions(name(),description(),msg("touch"),msg("leave")){@Override protected void onSelect(int index){if(index==0)ArchaeologyQuest.touch(h,LoreFixture.this);}});}
            else if(kind==TABLET){String text=new JsonReader().parse(Gdx.files.internal("apd/prophecy_records.json")).get(number).getString("text");GameScene.show(new WndAncientInscription(name(),text));}
            else if(kind==TERMINAL){GameScene.show(new WndMessage(msg("log_"+number)));}
            else GameScene.show(new WndMessage(description()));
        });return true;
    }
    @Override public boolean isInvulnerable(Class effect){return true;}
    @Override public void damage(int dmg,Object source){}
    @Override public void die(Object cause){}
    @Override protected boolean act(){spend(TICK);return true;}
    @Override public boolean reset(){return true;}
    public void refreshSprite(){if(sprite instanceof Art)((Art)sprite).refresh(this);}
    @Override public void storeInBundle(Bundle b){super.storeInBundle(b);b.put("kind",kind);b.put("number",number);b.put("bounds",new int[]{left,top,right,bottom});b.put("activated",activated);}
    @Override public void restoreFromBundle(Bundle b){super.restoreFromBundle(b);kind=b.getInt("kind");number=b.getInt("number");int[] a=b.getIntArray("bounds");if(a.length==4){left=a[0];top=a[1];right=a[2];bottom=a[3];}activated=b.getBoolean("activated");}
    public static class Art extends MobSprite {
        public Art(){texture("sprites/apd_lore_fixtures.png");refresh(null);}
        void refresh(LoreFixture f){TextureFilm film=new TextureFilm(texture,16,16);idle=new Animation(1,true);idle.frames(film,f==null?0:f.kind);run=idle.clone();attack=idle.clone();die=idle.clone();play(idle);if(f!=null&&f.activated)hardlight(0x887744);else resetColor();}
        @Override public void link(Char ch){super.link(ch);refresh((LoreFixture)ch);}
    }
}
