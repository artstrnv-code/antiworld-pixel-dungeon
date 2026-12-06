import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.GL20;
import com.shatteredpixel.shatteredpixeldungeon.effects.ScreenDistortion;
public class ShaderSmoke extends ApplicationAdapter {
 int frames; ScreenDistortion effect;
 public void create(){effect=new ScreenDistortion();}
 public void render(){
  effect.draw(()->{Gdx.gl.glClearColor(.2f,.5f,.8f,1);Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);},1,.6f,0,1,.016f);
  int err=Gdx.gl.glGetError();if(err!=0)throw new AssertionError("GL error "+err);
  if(++frames==5){try{java.lang.reflect.Field f=ScreenDistortion.class.getDeclaredField("failed");f.setAccessible(true);if(f.getBoolean(effect))throw new AssertionError("shader fallback");}catch(ReflectiveOperationException e){throw new RuntimeException(e);}System.out.println("PASS: shader compiled, framebuffer and five render frames without GL errors");Gdx.app.exit();}
 }
 public void dispose(){effect.dispose();}
 public static void main(String[] args){Lwjgl3ApplicationConfiguration c=new Lwjgl3ApplicationConfiguration();c.setWindowedMode(320,240);c.disableAudio(true);c.setInitialVisible(false);new Lwjgl3Application(new ShaderSmoke(),c);}
}
