package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.watabou.noosa.Image;
import com.watabou.noosa.Gizmo;
import java.util.*;

/** Bitmap glyphs in logical order, including supplementary Unicode code points. */
public class WndAncientInscription extends Window {
    private static final String SIGNS="swT𐍐F𐍕𐡀𐡟𐤈𐤇ᛃᛒᛟςϘΩUuũ𐍥𐡐𐡔᛫᛬᛭";
    private final ArrayList<String> lines=new ArrayList<>();
    private final ArrayList<Gizmo> content=new ArrayList<>();
    private final String title,raw;
    private final int w,columns,rows;
    private int page;
    public WndAncientInscription(String title,String text){
        this.title=title;raw=text;
        w=Math.max(100,Math.min(184,PixelScene.uiCamera.width-12));columns=(w-8)/8;rows=8;
        for(String line:text.split("\n",-1)){
            StringBuilder b=new StringBuilder();int count=0;
            for(int cp:line.codePoints().toArray()){
                if(count==columns){lines.add(b.toString());b.setLength(0);count=0;}
                b.appendCodePoint(cp);count++;
            }
            lines.add(b.toString());
        }
        showPage();
    }
    private void clearContent(){for(Gizmo g:content){remove(g);g.destroy();}content.clear();}
    private void put(Gizmo g){content.add(g);add(g);}
    private void showPage(){
        clearContent();RenderedTextBlock t=PixelScene.renderTextBlock(title,7);t.maxWidth(w-8);t.setPos(4,3);put(t);
        int base=(int)t.bottom()+4;int[] alphabet=SIGNS.codePoints().toArray();
        for(int row=0;row<rows&&page*rows+row<lines.size();row++){
            int col=0;for(int cp:lines.get(page*rows+row).codePoints().toArray()){
                int ix=-1;for(int i=0;i<alphabet.length;i++)if(alphabet[i]==cp){ix=i;break;}
                if(ix>=0){Image g=new Image("apd/ancient_glyphs.png",ix*16,0,16,16);g.scale.set(.5f);g.x=4+col*8;g.y=base+row*10;put(g);}
                col++;
            }
        }
        int y=base+rows*10+3;
        RedButton prev=new RedButton("<"){@Override protected void onClick(){if(page>0){page--;showPage();}}};prev.setRect(2,y,22,16);prev.enable(page>0);put(prev);
        RedButton next=new RedButton(">"){@Override protected void onClick(){if((page+1)*rows<lines.size()){page++;showPage();}}};next.setRect(w-24,y,22,16);next.enable((page+1)*rows<lines.size());put(next);
        RedButton copy=new RedButton("Copy",6){@Override protected void onClick(){Gdx.app.getClipboard().setContents(raw);}};copy.setRect(26,y,34,16);put(copy);
        RenderedTextBlock n=PixelScene.renderTextBlock((page+1)+"/"+Math.max(1,(lines.size()+rows-1)/rows),6);n.setPos(62,y+5);put(n);resize(w,y+19);
    }
}
