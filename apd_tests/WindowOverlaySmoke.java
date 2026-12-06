import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.shatteredpixel.shatteredpixeldungeon.desktop.DesktopPlatformSupport;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.PointerEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.PointerArea;
import java.lang.reflect.Field;

/** Integration smoke test using an actual GL context and engine pointer dispatch. */
public class WindowOverlaySmoke extends ApplicationAdapter {
    static int passed, pointerId;
    static class Floating extends Window {
        Floating(){ super(120,70); enableFloating(100,16); }
        int titleX(){return camera.cameraToScreen(8,5).x;}
        int titleY(){return camera.cameraToScreen(8,5).y;}
        void refresh(){clearFloatingContent(); enableFloating(100,16); finishFloatingRefresh();}
    }
    static void check(boolean cond,String label){if(!cond)throw new AssertionError(label);passed++;System.out.println("PASS: "+label);}
    static void event(int x,int y,int id,PointerEvent.Type type,int button){PointerEvent.addPointerEvent(new PointerEvent(x,y,id,type,button));PointerEvent.processPointerEvents();}
    static void click(int x,int y,int button){int id=++pointerId;event(x,y,id,PointerEvent.Type.DOWN,button);event(x,y,id,PointerEvent.Type.UP,button);}
    public void create(){
        try {
            Game.platform=new DesktopPlatformSupport();Game.width=800;Game.height=600;
            PixelScene.defaultZoom=2;PixelScene.uiCamera=Camera.reset(Camera.createFullscreen(2));
            GameScene scene=new GameScene();Field sf=GameScene.class.getDeclaredField("scene");sf.setAccessible(true);sf.set(null,scene);
            final int[] background={0};PointerArea world=new PointerArea(0,0,400,300){@Override protected void onClick(PointerEvent e){background[0]++;}};world.camera=PixelScene.uiCamera;scene.add(world);
            Floating a=new Floating();scene.addToFront(a);check(GameScene.showingWindow(),"ordinary window blocks hero");
            click(a.titleX(),a.titleY(),PointerEvent.RIGHT);check(a.isPinned(),"right click pins header");check(!GameScene.showingWindow(),"pinned window does not block hero");
            click(10,10,PointerEvent.LEFT);check(background[0]==1&&a.parent==scene,"outside click passes through and leaves overlay open");
            int x=a.titleX(),y=a.titleY(),id=++pointerId;event(x,y,id,PointerEvent.Type.DOWN,PointerEvent.LEFT);event(x+100,y+70,id,PointerEvent.Type.DOWN,PointerEvent.LEFT);event(x+100,y+70,id,PointerEvent.Type.UP,PointerEvent.LEFT);check(a.getOffset().x==50&&a.getOffset().y==35,"drag moves window by zoom-corrected delta");
            check(background[0]==1,"drag release does not click game field");
            a.refresh();check(a.isPinned()&&a.getOffset().x==50,"content refresh retains pin and position");
            Floating b=new Floating();scene.addToFront(b);check(GameScene.showingWindow(),"new ordinary window remains modal");click(b.titleX(),b.titleY(),PointerEvent.RIGHT);check(b.isPinned()&&a.isPinned()&&!GameScene.showingWindow(),"two overlays coexist");
            click(b.titleX(),b.titleY(),PointerEvent.RIGHT);check(!b.isPinned()&&GameScene.showingWindow(),"second right click unpins");click(10,10,PointerEvent.LEFT);check(b.parent==null&&a.parent==scene&&!GameScene.showingWindow(),"outside click closes unpinned only");
            a.hide();check(a.parent==null,"destroy closes pinned window");
            world.destroy();sf.set(null,null);System.out.println("RESULT "+passed+" checks passed");Gdx.app.exit();
        }catch(Throwable t){t.printStackTrace();System.exit(1);}
    }
    public static void main(String[] args){Lwjgl3ApplicationConfiguration config=new Lwjgl3ApplicationConfiguration();config.setWindowedMode(800,600);config.setInitialVisible(false);config.disableAudio(true);new Lwjgl3Application(new WindowOverlaySmoke(),config);}
}
