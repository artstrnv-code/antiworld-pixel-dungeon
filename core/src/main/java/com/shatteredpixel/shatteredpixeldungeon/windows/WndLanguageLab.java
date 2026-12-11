package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.badlogic.gdx.Gdx;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientLanguageLibrary;
import com.shatteredpixel.shatteredpixeldungeon.content.AncientLexicon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.*;
import com.watabou.noosa.Gizmo;
import java.util.*;

/** Player-facing library and offline translation workbench. No secret prophecy translation. */
public final class WndLanguageLab {
    private WndLanguageLab(){}
    private static boolean ru(){return Messages.lang().code().equals("ru");}
    private static String l(String ru,String en){return ru()?ru:en;}
    private static void show(Window w){ShatteredPixelDungeon.scene().add(w);}
    private static void failure(Exception e){show(new WndMessage(l("Не удалось выполнить запрос: ","Request failed: ")+e.getMessage()));}
    private static java.lang.ref.WeakReference<AncientLexicon> cache=new java.lang.ref.WeakReference<>(null);
    private static AncientLexicon lex(String snapshot)throws Exception{
        AncientLexicon cached=cache.get();if(cached==null||!cached.snapshot.equals(snapshot)){cached=AncientLanguageLibrary.load(snapshot);cache=new java.lang.ref.WeakReference<>(cached);}return cached;
    }
    public static void open(){
        show(new WndOptions(l("Древние языки","Ancient languages"),l("Библиотека на L2. Переводчик не выбирает за вас значение омонима. У части понятий имеется только английское определение.","L2 library. The translator exposes ambiguity; some meanings have English definitions only."),
            l("Издания L2","L2 books"),l("Словарь и переводчик","Dictionary and translator"),l("Связи слов L2","L2 word relations"),l("История слов L2","L2 history"),l("Фонетические варианты","Phonetic variants"),"APD"){
            @Override protected void onSelect(int i){switch(i){case 0:books();break;case 1:snapshots();break;case 2:nativeIndex(0);break;case 3:nativeIndex(1);break;case 4:nativeIndex(2);break;case 5:show(new WndMessage("Antiworld Pixel Dungeon — Shattered Pixel Dungeon fork"));break;}}
        });
    }
    private static void books(){String[] ids={"primer","dictionary","grammar","phonetics","cherry_orchard","sail"};String[] titles={l("Азбука","Primer"),l("Толковый словарь: ядро","Explanatory lexicon: core"),l("Грамматика","Grammar"),l("Фонетический справочник","Phonetics"),l("Вишнёвый сад: фрагмент","Cherry Orchard: excerpt"),l("Парус: смысловой перевод","The Sail: semantic translation")};
        show(new WndOptions("L2 · 3980",l("Тексты без параллельного перевода.","Texts without parallel translations."),titles){@Override protected void onSelect(int i){show(new WndOptions(titles[i],"L2 · 3980",l("Читать","Read"),l("Запись исследователя","Research marginalia")){
                @Override protected void onSelect(int action){try{if(action==0)show(new WndAncientInscription(titles[i],AncientLanguageLibrary.book(ids[i])));else show(new WndMessage(marginalia(i)));}catch(Exception e){failure(e);}}
            });}});}
    private static String marginalia(int i){
        String[] notesRu={"Порядок знаков не соответствует порядку наших букв. Вероятно, после номера приведён образец слова, а не обязательное чтение знака.","По-видимому, автор объясняет слова посредством коротких предложений. Два слова с одним написанием могут иметь совсем разные значения.","В этой книге я различил три секции. Две формы, которые считал разными падежами, выглядят одинаково. Нужно смотреть на их положение.","Нашёл слова с одинаковыми знаками, но разным предполагаемым звучанием. Одной таблицы букв для чтения недостаточно.","Похоже на сценический текст: перед отдельными высказываниями повторяются обозначения двух собеседников. Изложение, судя по всему, сокращено.","В каждой части повторяется один и тот же предмет. Не могу понять, почему он будто бы чего-то желает. Возможно, это образ человека."};
        String[] notesEn={"The signs are not in our alphabetic order. The words after the numbers may be examples rather than obligatory readings.","The writer seems to explain words through short clauses. The same spelling need not have the same meaning.","I distinguish three sections. Two cases I thought distinct have identical forms; their positions may matter.","Some spellings seem to have more than one reading. A table of letters alone cannot explain them.","This appears to be a theatrical text. The two speakers are indicated repeatedly; the passage seems abridged.","Each part returns to the same object. Why does it appear to desire something? It may be a figure for a person."};
        return ru()?notesRu[i]:notesEn[i];
    }
    private static void snapshots(){show(new WndOptions(l("Эпоха и язык","Era and language"),"2700 / 3980",AncientLanguageLibrary.SNAPSHOTS){@Override protected void onSelect(int i){tools(AncientLanguageLibrary.SNAPSHOTS[i]);}});}
    private static void tools(String s){show(new WndOptions(s,l("Поиск по написанию, транскрипции, значению или ID.","Search by spelling, sound, meaning or ID."),l("Словарный поиск","Lookup"),l("Разобрать надпись","Analyse inscription"),l("Составить предложение","Build clause"),l("Другой язык / эпоха","Other language / era")){
        @Override protected void onSelect(int i){if(i==3){snapshots();return;}String title=i==0?l("Слово","Word"):i==1?l("Надпись","Inscription"):l("Конструктор","Constructor");String prompt=i==2?l("Исполнитель | объект | действие | время (необязательно, present/future/past). Используйте начальные формы или ID. Например: человек | вода | питьё | future","Subject | object | action | optional tense (present/future/past). Use lemmas or IDs. Example: human | water | drink | future"):l("Вставьте текст или транскрипцию.","Paste text or phonetic spelling.");
            show(new WndTextInput(title,prompt,"",i==1?2000:240,i==1,l("Искать","Go"),l("Отмена","Cancel")){
                @Override public void onSelect(boolean positive,String text){if(!positive||text.trim().isEmpty())return;try{AncientLexicon d=lex(s);if(i==0)results(d,d.lookup(text),0);else if(i==1)show(new PagedText(s,d.analyse(text,160)));else{String[] a=text.split("\\|",-1);if(a.length<3||a.length>4)throw new IllegalArgumentException("subject | object | action | tense");show(new WndAncientInscription(s,d.build(a[0].trim(),a[1].trim(),a[2].trim(),a.length==4?a[3].trim():"present")));}}catch(Exception e){failure(e);}}
            });}
    });}
    private static String shortText(String t,int length){return t.length()<=length?t:t.substring(0,length)+"…";}
    private static void results(AncientLexicon d,List<AncientLexicon.Word> ws,int page){if(ws.isEmpty()){show(new WndMessage(l("Совпадений нет. Для сложной словоформы используйте разбор надписи.","No matches. Use inscription analysis for inflected forms.")));return;}
        int start=page*5,end=Math.min(start+5,ws.size());ArrayList<String> options=new ArrayList<>();for(int i=start;i<end;i++){AncientLexicon.Word w=ws.get(i);options.add(shortText(w.phon+" · "+d.gloss(w),48));}if(page>0)options.add("<");if(end<ws.size())options.add(">");
        show(new WndOptions(d.snapshot,(start+1)+"–"+end+" / "+ws.size(),options.toArray(new String[0])){@Override protected void onSelect(int i){if(i<end-start){entry(d,ws.get(start+i));}else if(options.get(i).equals("<"))results(d,ws,page-1);else results(d,ws,page+1);}});
    }
    private static void entry(AncientLexicon d,AncientLexicon.Word w){show(new WndOptions(w.phon+" · "+w.id,shortText(d.gloss(w),100),l("Написание","Spelling"),l("Значения и происхождение","Senses and origin"),l("Эквиваленты в другом языке","Other language equivalents")){
        @Override protected void onSelect(int i){if(i==0)show(new WndAncientInscription(w.phon,w.glyph));else if(i==1)show(new PagedText(w.phon,Arrays.asList(d.detail(w).split("\n"))));else show(new WndOptions(l("Целевой язык","Target language"),d.snapshot,AncientLanguageLibrary.SNAPSHOTS){@Override protected void onSelect(int j){try{AncientLexicon target=lex(AncientLanguageLibrary.SNAPSHOTS[j]);results(target,target.equivalents(w),0);}catch(Exception e){failure(e);}}});}
    });}
    private static void nativeIndex(int kind){String file=new String[]{"L2_native_index.tsv","L2_history.tsv","L2_phonetic_examples.tsv"}[kind];show(new WndTextInput("L2",l("Написание, звучание или ID. Пустой ввод — первые записи.","Spelling, sound or ID. Empty input shows first entries."),"",150,false,"OK",l("Отмена","Cancel")){
        @Override public void onSelect(boolean positive,String query){if(!positive)return;try{List<String[]> rows=AncientLanguageLibrary.nativeSearch(file,query.trim(),6);if(rows.isEmpty()){show(new WndMessage(l("Совпадений нет","No matches")));return;}String[] items=new String[rows.size()];for(int i=0;i<items.length;i++){String[] a=rows.get(i);items[i]=kind==0?a[2]+" · "+a[0]:kind==1?a[2]+" → "+a[4]:a[1];}show(new WndOptions("L2",l("До шести совпадений. Уточните запрос для остальных.","Up to six matches. Refine the query for others."),items){@Override protected void onSelect(int i){String[] a=rows.get(i);String text=kind==0?a[1]+"\n\n"+a[3]+"\n\n"+a[4]:kind==1?a[1]+"\n\n"+a[3]:a[0];show(new WndAncientInscription(items[i],text));}});}catch(Exception e){failure(e);}}
    });}
    /** Long text is paginated; no overflowing WndMessage with hundreds of tokens. */
    private static final class PagedText extends Window {
        private final String title;private final ArrayList<String> lines=new ArrayList<>();private final ArrayList<Gizmo> widgets=new ArrayList<>();private int page;
        PagedText(String title,List<String> input){this.title=title;for(String s:input){if(s.length()<=105)lines.add(s);else for(int i=0;i<s.length();i+=105)lines.add(s.substring(i,Math.min(s.length(),i+105)));}if(lines.isEmpty())lines.add("—");render();}
        private void put(Gizmo g){widgets.add(g);add(g);}
        private void render(){for(Gizmo g:widgets){remove(g);g.destroy();}widgets.clear();int w=Math.min(180,PixelScene.uiCamera.width-12);RenderedTextBlock head=PixelScene.renderTextBlock(title,8);head.maxWidth(w-4);head.setPos(2,2);put(head);float y=head.bottom()+3;for(int i=page*4;i<Math.min(lines.size(),page*4+4);i++){RenderedTextBlock t=PixelScene.renderTextBlock(lines.get(i),6);t.maxWidth(w-4);t.setPos(2,y);put(t);y=t.bottom()+3;}
            RedButton prev=new RedButton("<"){@Override protected void onClick(){if(page>0){page--;render();}}};prev.enable(page>0);prev.setRect(2,y,24,16);put(prev);RedButton next=new RedButton(">"){@Override protected void onClick(){if((page+1)*4<lines.size()){page++;render();}}};next.enable((page+1)*4<lines.size());next.setRect(w-26,y,24,16);put(next);RedButton copy=new RedButton("Copy",6){@Override protected void onClick(){Gdx.app.getClipboard().setContents(String.join("\n",lines));}};copy.setRect(28,y,w-56,16);put(copy);resize(w,(int)y+18);}
    }
}
