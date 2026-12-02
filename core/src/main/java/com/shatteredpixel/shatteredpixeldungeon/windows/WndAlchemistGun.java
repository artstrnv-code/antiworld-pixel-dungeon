package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.*;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.*;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import java.util.Arrays;

/** Keep the mixer alive during reagent selection; references are not consumed until mixing. */
public class WndAlchemistGun extends Window {
    private static final int WIDTH=128;
    private final Hero hero;
    private final AlchemistGun gun;
    private final Item[] slots;
    private final RedButton[] ingredients=new RedButton[3];
    private final RenderedTextBlock preview,current;
    private final RedButton mix,fire;
    private final HealthBar bar;
    private final float contentY;

    public WndAlchemistGun(Hero h,AlchemistGun gun,Item[] selected){
        this.hero=h;this.gun=gun;this.slots=selected.clone();
        RenderedTextBlock title=PixelScene.renderTextBlock(gun.name(),8);
        title.maxWidth(WIDTH);title.setPos(0,0);add(title);
        float y=title.bottom()+4;
        for(int i=0;i<3;i++){
            final int slot=i;
            ingredients[i]=new RedButton("+"){
                @Override protected void onClick(){choose(slot);}
            };
            ingredients[i].setRect(i*43,y,40,28);add(ingredients[i]);
        }
        contentY=y+32;
        preview=PixelScene.renderTextBlock(6);add(preview);
        mix=new RedButton(Messages.get(AlchemistGun.class,"ac_mix")){
            @Override protected void onClick(){confirmMix();}
        };add(mix);
        current=PixelScene.renderTextBlock(6);add(current);
        bar=new HealthBar();add(bar);
        fire=new RedButton(Messages.get(AlchemistGun.class,"ac_fire")){
            @Override protected void onClick(){hide();gun.execute(hero,AlchemistGun.AC_FIRE);}
        };add(fire);
        refresh();
    }

    private void choose(int slot){
        if(slots[slot]!=null){slots[slot]=null;refresh();return;}
        // The modal mixer stays open below the native bag. This also avoids switching
        // desktop selection into the side inventory and recreating cameras/key listeners.
        GameScene.selectItem(new WndBag.ItemSelector(){
            @Override public String textPrompt(){return Messages.get(AlchemistGun.class,"ingredient");}
            @Override public boolean itemSelectable(Item item){return AlchemistGunAPI.canSelect(hero,item,slots,slot);}
            @Override public void onSelect(Item item){
                if(item!=null&&AlchemistGunAPI.canSelect(hero,item,slots,slot))slots[slot]=item;
                if(parent!=null)refresh();
            }
        });
    }

    private void confirmMix(){
        if(AlchemistGunAPI.preview(hero,slots)==null){refresh();return;}
        if(gun.shots()>0){
            GameScene.show(new WndOptions(gun.name(),Messages.get(AlchemistGun.class,"replace"),
                    Messages.get(AlchemistGun.class,"yes"),Messages.get(AlchemistGun.class,"no")){
                @Override protected void onSelect(int index){if(index==0&&WndAlchemistGun.this.parent!=null)mixNow();}
            });
        }else mixNow();
    }

    private void mixNow(){
        if(AlchemistGunAPI.mix(hero,gun,slots))Arrays.fill(slots,null);
        else GLog.w(Messages.get(AlchemistGun.class,"invalid_mix"));
        refresh();
    }

    private void refresh(){
        for(int i=0;i<3;i++){
            boolean unlocked=i<2||hero.hasTalent(Talent.ALCHEMICAL_TRIAD);
            if(!unlocked||slots[i]!=null&&!hero.belongings.contains(slots[i]))slots[i]=null;
            RedButton button=ingredients[i];
            if(button.icon()!=null){button.icon().destroy();button.icon(null);}
            button.text(!unlocked?"—":slots[i]==null?"+":String.valueOf(i+1));
            if(slots[i]!=null)button.icon(new ItemSprite(slots[i]));
            button.enable(unlocked);
        }
        AlchemistGunRules.Mix result=AlchemistGunAPI.preview(hero,slots);
        String text=result==null?Messages.get(AlchemistGun.class,"invalid_mix"):
                AlchemistGun.nameOf(result)+" · "+AlchemistGunAPI.shots(hero,slots);
        preview.text(text,WIDTH);preview.setPos(0,contentY);
        float y=preview.bottom()+3;
        mix.setRect(0,y,WIDTH,18);mix.enable(result!=null);y+=22;
        current.text(gun.mixtureName()+" · "+gun.status(),WIDTH);current.setPos(0,y);y=current.bottom()+4;
        bar.setRect(0,y,WIDTH,4);bar.level(gun.capacity()==0?0f:gun.shots()/(float)gun.capacity());y+=8;
        fire.setRect(0,y,WIDTH,18);fire.enable(gun.shots()>0);resize(WIDTH,(int)y+20);
    }
}
