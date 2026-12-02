"""Compile and exercise the actual HeroInfoTab with headless UI fixtures.
Requires Python 3 and JDK 11+. No Gradle or graphical runtime is required.
"""
from pathlib import Path
import re
import subprocess
import tempfile

root = Path(__file__).resolve().parents[2]
base = root / 'core/src/main/java/com/shatteredpixel/shatteredpixeldungeon'
source = (base / 'windows/WndHeroInfo.java').read_text(encoding='utf-8')
# Keep the production constructor and layout unchanged in the test harness.
hero_tab = source[source.index('private static class HeroInfoTab'):source.index('private static class TalentInfoTab')]
classes = (base / 'actors/hero/HeroClass.java').read_text(encoding='utf-8')
classes = re.findall(r'\b([A-Z][A-Z_]+)\s*\(\s*HeroSubClass\.', classes.split('private HeroSubClass[]')[0])
assert len(classes) == 12
sprites = sorted(set(re.findall(r'ItemSpriteSheet\.([A-Z_]+)', hero_tab)))
# Verify the symbols are declared in the real sprite sheet, not only in fixtures.
sheet = (base / 'sprites/ItemSpriteSheet.java').read_text(encoding='utf-8')
for sprite in sprites:
    assert re.search(r'\b' + sprite + r'\s*=', sheet), sprite
constants = ', '.join(f'{s}={i}' for i, s in enumerate(sprites))
fixtures = '''
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
public class HeroInfoRegression {
    static final int MARGIN=2, TITLE_COLOR=1;
    static class Component {
        float width=120, height=125;
        final List<Object> children = new ArrayList<>();
        void add(Object child) { children.add(child); }
        protected void layout() {}
    }
    static class Image {
        float x,y;
        float width(){return 16;}
        float height(){return 16;}
    }
    static class ItemSprite extends Image {
        final int id;
        ItemSprite(int id){this.id=id;}
    }
    static class ItemSpriteSheet { static final int SPRITES; }
    enum Icons { STAIRS, GRASS, TALENT;
        Image get(){return new Image();}
        static Image get(Icons icon){return icon.get();}
    }
    static class RenderedTextBlock {
        final String text;
        float x,y;
        int max;
        RenderedTextBlock(String text){this.text=text;}
        void hardlight(int color){}
        float width(){return 50;}
        float height(){return 24;}
        float top(){return y;}
        float bottom(){return y+height();}
        void setPos(float x,float y){this.x=x;this.y=y;}
        void maxWidth(int max){this.max=max;}
    }
    static class PixelScene {
        static RenderedTextBlock renderTextBlock(String s,int size){return new RenderedTextBlock(s);}
        static void align(Image i){}
    }
    static class Messages { static String titleCase(String s){return s;} }
    enum HeroClass { CLASSES;
        String description;
        String title(){return name();}
        String desc(){return description;}
    }
'''.replace('SPRITES', constants).replace('CLASSES', ', '.join(classes))
checks = '''
    static int cases;
    static void check(boolean condition, String message){
        if(!condition) throw new AssertionError(message);
    }
    static void verify(HeroClass cls,String description){
        cls.description=description;
        HeroInfoTab tab=new HeroInfoTab(cls);
        tab.layout();
        tab.layout(); // repeated resize/layout must also be safe
        String[] paragraphs=description.split("\\n\\n");
        check(tab.info.length==paragraphs.length,"paragraph count");
        int used=Math.min(tab.info.length,tab.icons.length);
        check(tab.children.stream().filter(o->o instanceof Image).count()==used,"unused icons attached");
        for(int i=0;i<paragraphs.length;i++){
            check(tab.info[i].text.equals(paragraphs[i]),"text changed");
            check(tab.info[i].x==(i<used?20:0),"text position");
            check(tab.info[i].max==(i<used?100:120),"text width");
            if(i>0)check(tab.info[i].top()>tab.info[i-1].bottom(),"overlap");
            if(i<used) check(tab.children.contains(tab.icons[i]),"missing icon");
        }
        if(cls==HeroClass.TAINTED_MAGE){
            check(tab.icons.length==4,"mage icon count");
            check(((ItemSprite)tab.icons[3]).id==ItemSpriteSheet.BLOOD_VIAL,"fourth icon");
        }
        cases++;
    }
    static Properties read(Path file)throws IOException{
        Properties p=new Properties();
        try(Reader r=Files.newBufferedReader(file,StandardCharsets.UTF_8)){p.load(r);}
        return p;
    }
    public static void main(String[] args)throws Exception{
        Path dir=Paths.get(args[0]);
        Properties english=read(dir.resolve("actors.properties"));
        int localeCount=0;
        try(DirectoryStream<Path> files=Files.newDirectoryStream(dir,"actors*.properties")){
            for(Path file:files){
                localeCount++;
                Properties lang=read(file);
                for(HeroClass cls:HeroClass.values()){
                    String key="actors.hero.heroclass."+cls.name().toLowerCase(Locale.ROOT)+"_desc";
                    String value=lang.getProperty(key,english.getProperty(key));
                    check(value!=null,"missing "+key);
                    verify(cls,value);
                }
            }
        }
        int realCases=cases;
        for(HeroClass cls:HeroClass.values()){
            for(int n=1;n<=10;n++)verify(cls,String.join("\\n\\n",Collections.nCopies(n,"Test paragraph")));
        }
        System.out.println("PASS: "+realCases+" localization cases ("+localeCount+" files), "+(cases-realCases)+" synthetic cases; "+cases+" total");
    }
}
'''
with tempfile.TemporaryDirectory() as tmp:
    path = Path(tmp) / 'HeroInfoRegression.java'
    path.write_text(fixtures + hero_tab + checks, encoding='utf-8')
    subprocess.run(['javac', '--release', '11', '-encoding', 'UTF-8', str(path)], check=True)
    subprocess.run(['java', '-cp', tmp, 'HeroInfoRegression', str(root / 'core/src/main/assets/messages/actors')], check=True)
