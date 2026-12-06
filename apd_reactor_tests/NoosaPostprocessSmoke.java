import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.BufferUtils;
import com.shatteredpixel.shatteredpixeldungeon.effects.ScreenDistortion;
import com.watabou.glscripts.Script;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Vertexbuffer;
import com.watabou.noosa.NoosaScript;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

/** Exercise real indexed Noosa geometry, not just clearing the framebuffer. */
public class NoosaPostprocessSmoke extends ApplicationAdapter {
    private int frames, draws, expectedIndices;
    private ScreenDistortion effect;
    private Vertexbuffer quad;
    private Texture texture;
    private final float[] identity = new Matrix4().val;
    private final IntBuffer state = BufferUtils.newIntBuffer(1);

    private int integer(int key) {
        state.clear();
        Gdx.gl.glGetIntegerv(key, state);
        return state.get(0);
    }
    private void check(boolean ok, String what) {
        if (!ok) throw new AssertionError(what + " at frame " + frames);
    }
    public void create() {
        effect = new ScreenDistortion();
        NoosaScript.get();
        expectedIndices = integer(GL20.GL_ELEMENT_ARRAY_BUFFER_BINDING);
        check(expectedIndices != 0, "initial index buffer");
        float[] vertices = new float[16];
        Quad.fill(vertices, -.8f, .8f, -.8f, .8f, 0, 1, 0, 1);
        FloatBuffer data = Quad.create();
        data.put(vertices).position(0);
        quad = new Vertexbuffer(data);
        Pixmap pix = new Pixmap(2, 2, Pixmap.Format.RGBA8888);
        pix.setColor(.2f, .6f, .9f, 1); pix.fill();
        texture = new Texture(); texture.bitmap(pix); pix.dispose();
        texture.filter(GL20.GL_NEAREST, GL20.GL_NEAREST);
    }
    private void geometry() {
        NoosaScript script = NoosaScript.get();
        check(integer(GL20.GL_ELEMENT_ARRAY_BUFFER_BINDING) == expectedIndices, "index buffer before scene draw");
        check(integer(GL20.GL_CURRENT_PROGRAM) == script.handle(), "Noosa program before scene draw");
        texture.bind();
        script.uCamera.valueM4(identity);
        script.uModel.valueM4(identity);
        script.lighting(1, 1, 1, 1, 0, 0, 0, 0);
        script.drawQuad(quad);
        script.drawQuadSet(quad, 1, 0);
        draws += 2;
        check(Gdx.gl.glGetError() == GL20.GL_NO_ERROR, "scene GL error");
    }
    public void render() {
        // Simulate Game.render() and alternate postprocessed/ordinary/black frames.
        NoosaScript.get().resetCamera();
        if (frames == 60) Gdx.graphics.setWindowedMode(400, 300);
        if (frames == 90) { effect.dispose(); Script.unuse(); }
        int mode = frames % 6;
        effect.draw(this::geometry, mode == 1 || mode == 2 ? 1 : 0,
                mode == 3 || mode == 4 ? 1 : 0, mode == 4 ? 1 : 0, 1, .016f);
        check(integer(GL20.GL_ELEMENT_ARRAY_BUFFER_BINDING) == expectedIndices, "index buffer after draw");
        check(Gdx.gl.glGetError() == GL20.GL_NO_ERROR, "postprocess GL error");
        if (++frames == 120) {
            try {
                java.lang.reflect.Field failed = ScreenDistortion.class.getDeclaredField("failed");
                failed.setAccessible(true);
                check(!failed.getBoolean(effect), "unexpected shader fallback");
            } catch (ReflectiveOperationException e) { throw new RuntimeException(e); }
            check(draws == 200, "draw count");
            System.out.println("PASS: 120 frames, 200 indexed Noosa draws, effect transitions, resize and recreation; no GL errors or fallback");
            Gdx.app.exit();
        }
    }
    public void dispose() { effect.dispose(); quad.delete(); texture.delete(); Script.reset(); }
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration c = new Lwjgl3ApplicationConfiguration();
        c.setWindowedMode(320, 240); c.disableAudio(true); c.setInitialVisible(false);
        new Lwjgl3Application(new NoosaPostprocessSmoke(), c);
    }
}
