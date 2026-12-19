// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.scenes;
import java.util.ArrayList;
import java.util.function.Consumer;

/** Reusable ordered visual timeline; gameplay clocks are not advanced by cutscenes. */
public final class CutsceneDirector {
    private static class Shot { final float duration;final Consumer<Float> render;Shot(float d,Consumer<Float> r){duration=d;render=r;} }
    private final ArrayList<Shot> shots=new ArrayList<>();private int index;private float time;private boolean done;
    public CutsceneDirector shot(float seconds,Consumer<Float> draw){if(seconds<=0)throw new IllegalArgumentException("duration");shots.add(new Shot(seconds,draw));return this;}
    public boolean tick(float dt){if(done)return true;time+=Math.max(0,dt);while(index<shots.size()&&time>=shots.get(index).duration){shots.get(index).render.accept(1f);time-=shots.get(index++).duration;}if(index==shots.size()){done=true;return true;}Shot s=shots.get(index);s.render.accept(time/s.duration);return false;}
    public static float lerp(float a,float b,float t){return a+(b-a)*Math.max(0,Math.min(1,t));}
}
