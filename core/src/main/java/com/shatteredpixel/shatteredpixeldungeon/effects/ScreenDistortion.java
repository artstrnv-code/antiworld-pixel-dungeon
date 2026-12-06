// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.effects;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.*;
import com.badlogic.gdx.math.Matrix4;
import com.watabou.glscripts.Script;
import com.watabou.glwrap.Texture;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.NoosaScript;
/** Draw once into an offscreen framebuffer, then transform the finished screen. */
public final class ScreenDistortion {
    private FrameBuffer buffer;private SpriteBatch batch;private ShaderProgram shader;private boolean failed;private float time;
    private static final String VERT="attribute vec4 a_position; attribute vec4 a_color; attribute vec2 a_texCoord0; uniform mat4 u_projTrans; varying vec2 v_uv; void main(){v_uv=a_texCoord0;gl_Position=u_projTrans*a_position;}";
    private static final String FRAG="#ifdef GL_ES\nprecision mediump float;\n#endif\n varying vec2 v_uv; uniform sampler2D u_texture; uniform float u_time,u_strength,u_glitch,u_black,u_flash; void main(){vec2 p=v_uv; float t=u_time; float s=u_strength; p.x+=s*(0.014*sin(p.y*24.0+t*2.4)+0.006*sin(p.y*61.0-t*3.2)); p.y+=s*0.010*sin(p.x*20.0-t*1.8); float stripe=floor(p.y*30.0); float noise=fract(sin(stripe*127.1+floor(t*7.0)*311.7)*43758.54); p.x+=u_glitch*(noise-0.5)*0.18*step(0.72,noise); p=clamp(p,0.002,0.998); float shift=0.003*s+0.016*u_glitch; vec3 c=vec3(texture2D(u_texture,clamp(p+vec2(shift,0.0),0.0,1.0)).r,texture2D(u_texture,p).g,texture2D(u_texture,clamp(p-vec2(shift,0.0),0.0,1.0)).b); c=mix(c,c.gbr,0.18*s*(0.5+0.5*sin(t*2.1))); float flash=step(0.92,fract(t/1.6)); c=mix(c,vec3(0.85,0.4,0.85),0.20*s*flash*u_flash); c=mix(c,vec3(noise,0.1,1.0-noise),u_glitch*0.30*step(0.85,noise)*u_flash); gl_FragColor=vec4(clamp(c,0.0,1.0)*(1.0-u_black),1.0);}";
    /** Restore the state owned by Noosa, not just its Java-side caches. */
    private static void restoreNoosa() {
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
        Gdx.gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
        Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
        Gdx.gl.glDepthMask(true);
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
        Blending.useDefault();
        Texture.clear();
        Script.unuse();
        // use() rebinds the shared element buffer and enables vertex attributes.
        NoosaScript.get();
    }

    private static void clearBlack() {
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    private void fallback(Runnable normal, float black, RuntimeException error) {
        failed = true;
        com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.reportException(error);
        dispose();
        restoreNoosa();
        if (black > 0) clearBlack();
        else normal.run();
    }

    public void draw(Runnable normal, float strength, float glitch, float black, float flashes, float dt) {
        if (black >= 1f || (failed && black > 0f)) {
            clearBlack();
            return;
        }
        if (failed || (strength <= 0 && glitch <= 0)) {
            normal.run();
            return;
        }
        int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
        if (w <= 0 || h <= 0) { normal.run(); return; }
        try {
            if (shader == null) {
                shader = new ShaderProgram(VERT, FRAG);
                if (!shader.isCompiled()) throw new IllegalStateException(shader.getLog());
                batch = new SpriteBatch(1, shader);
                batch.disableBlending();
            }
            if (buffer == null || buffer.getWidth() != w || buffer.getHeight() != h) {
                if (buffer != null) { buffer.dispose(); buffer = null; }
                buffer = new FrameBuffer(Pixmap.Format.RGBA8888, w, h, false);
            }
        } catch (RuntimeException e) { fallback(normal, black, e); return; }

        time += Math.max(0, Math.min(dt, .1f));
        // FBO and SpriteBatch creation may change buffer and texture bindings.
        // Restore Noosa BEFORE drawing any scene geometry into the framebuffer.
        try { buffer.begin(); }
        catch (RuntimeException e) { fallback(normal, black, e); return; }
        try {
            restoreNoosa();
            clearBlack();
            normal.run();
        } finally { buffer.end(); }

        RuntimeException postError = null;
        try {
            // Noosa's attributes must not leak into the SpriteBatch mesh.
            NoosaScript noosa = NoosaScript.get();
            noosa.aXY.disable();
            noosa.aUV.disable();
            Script.unuse();
            // SpriteBatch may use client-side vertex and index arrays (GL20).
            // Noosa leaves its shared element buffer bound. With that binding,
            // glDrawElements(Buffer) interprets a native address as a buffer offset.
            // Release both bindings AFTER the scene draw and BEFORE SpriteBatch.
            Quad.releaseIndices();
            Gdx.gl.glBindBuffer(GL20.GL_ARRAY_BUFFER, 0);
            Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
            Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
            Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
            batch.setProjectionMatrix(new Matrix4().setToOrtho2D(0, 0, w, h));
            batch.begin();
            shader.setUniformf("u_time", time);
            shader.setUniformf("u_strength", strength);
            shader.setUniformf("u_glitch", glitch);
            shader.setUniformf("u_black", black);
            shader.setUniformf("u_flash", flashes);
            batch.draw(buffer.getColorBufferTexture(), 0, 0, w, h, 0, 0, w, h, false, true);
            batch.end();
        } catch (RuntimeException e) {
            postError = e;
        } finally {
            // The next frame may be ordinary gameplay, a menu, or a fade.
            restoreNoosa();
        }
        if (postError != null) fallback(normal, black, postError);
    }

    public void dispose(){if(buffer!=null)buffer.dispose();if(batch!=null)batch.dispose();if(shader!=null)shader.dispose();buffer=null;batch=null;shader=null;}
}
