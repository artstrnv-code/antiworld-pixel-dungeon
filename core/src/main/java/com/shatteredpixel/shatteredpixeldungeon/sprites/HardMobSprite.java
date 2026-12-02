// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.watabou.noosa.TextureFilm;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.HardMobs;

/** Native 16x16 atlases exported from the approved pixel matrices. */
public class HardMobSprite extends MobSprite {
    private String sheet;
    protected HardMobSprite(String file, int[] i, int[] r, int[] a, int[] d) { configure(file,i,r,a,d); }
    protected final void configure(String file, int[] i, int[] r, int[] a, int[] d) {
        sheet=file; texture("sprites/hard_"+file+".png");
        TextureFilm f=new TextureFilm(texture,16,16);
        idle=animation(f,3,true,i); run=animation(f,10,true,r);
        attack=animation(f,10,false,a); zap=attack; operate=attack; die=animation(f,8,false,d);
        play(idle);
    }
    protected Animation animation(TextureFilm f,int fps,boolean loop,int[] ids){
        Animation a=new Animation(fps,loop); Object[] objects=new Object[ids.length];
        for(int i=0;i<ids.length;i++)objects[i]=ids[i]; a.frames(f,objects); return a;
    }
    public static class Snail extends HardMobSprite { public Snail(){super("snail",new int[]{0,1},new int[]{2,3},new int[]{0,1},new int[]{5,6});} }
    public static class NightmareAnt extends HardMobSprite { public NightmareAnt(){super("nightmare_ant",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class GauntAlbinoRat extends HardMobSprite { public GauntAlbinoRat(){super("gaunt_albino_rat",new int[]{0,0,0,1},new int[]{6,7,8,9,10},new int[]{2,3,4,5},new int[]{11,12,13,14});} }
    public static class Snowball extends HardMobSprite { public Snowball(){super("snowball",new int[]{0,1},new int[]{2,3},new int[]{0,1},new int[]{5,6});} }
    public static class GnollConvict extends HardMobSprite {
        private com.watabou.noosa.Image link;
        public GnollConvict(){super("gnoll_convict",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}
        @Override public void draw(){
            if(ch instanceof HardMobs.GnollConvict && ch.isAlive() && visible){
                int prev=((HardMobs.GnollConvict)ch).previousId;
                com.shatteredpixel.shatteredpixeldungeon.actors.Actor a=prev==0?null:com.shatteredpixel.shatteredpixeldungeon.actors.Actor.findById(prev);
                if(a instanceof HardMobs.GnollConvict){
                    Char other=(Char)a;
                    if(other.isAlive()&&other.sprite!=null&&other.sprite.visible){
                        com.watabou.utils.PointF from=center(),to=other.sprite.center();
                        float dx=to.x-from.x,dy=to.y-from.y,dist=(float)Math.hypot(dx,dy);
                        if(dist>0&&dist<40){
                            if(link==null)link=com.shatteredpixel.shatteredpixeldungeon.effects.Effects.get(com.shatteredpixel.shatteredpixeldungeon.effects.Effects.Type.CHAIN);
                            link.camera=camera();link.origin.set(link.width()/2,link.height()/2);
                            link.angle=(float)(Math.atan2(dy,dx)*180/Math.PI)+90;
                            int count=Math.max(1,Math.round(dist/5));
                            for(int i=1;i<count;i++){float t=i/(float)count;link.center(new com.watabou.utils.PointF(from.x+dx*t,from.y+dy*t));link.draw();}
                        }
                    }
                }
            }
            super.draw();
        }
        @Override public void destroy(){if(link!=null){link.destroy();link=null;}super.destroy();}
    }
    public static class SleepingGuard extends HardMobSprite {
        private Animation awakeIdle,sleepIdle;
        public SleepingGuard(){super("sleeping_guard",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});awakeIdle=idle;sleepIdle=animation(new TextureFilm(texture,16,16),2,true,new int[]{9,10});}
        @Override public void update(){
            if(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob && ch.isAlive()){
                com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m=(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob)ch;
                Animation next=m.state==m.SLEEPING?sleepIdle:awakeIdle;
                if(idle!=next){boolean wasIdle=curAnim==idle;idle=next;if(wasIdle)play(idle);}
            }
            super.update();
        }
    }
    public static class Imp extends HardMobSprite { public Imp(){super("imp",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class Torturer extends HardMobSprite { public Torturer(){super("torturer",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class Piper extends HardMobSprite { public Piper(){super("piper",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class Trumpeter extends HardMobSprite { public Trumpeter(){super("trumpeter",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class EggWithinEgg extends HardMobSprite { public EggWithinEgg(){super("egg_within_egg",new int[]{0,1},new int[]{0,1},new int[]{0,1},new int[]{3,4});} }
    public static class RottenEgg extends HardMobSprite { public RottenEgg(){super("rotten_egg",new int[]{0,1},new int[]{0,1},new int[]{0,1},new int[]{3,4});} }
    public static class BeardedElder extends HardMobSprite { public BeardedElder(){super("bearded_elder",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class FlamingAssassin extends HardMobSprite { public FlamingAssassin(){super("flaming_assassin",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class SqlSpecialist extends HardMobSprite { public SqlSpecialist(){super("sql_specialist",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class BackedUpAutomaton extends HardMobSprite { public BackedUpAutomaton(){super("backed_up_automaton",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class OrdinaryDemon extends HardMobSprite { public OrdinaryDemon(){super("ordinary_demon",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class JackInTheBox extends HardMobSprite { public JackInTheBox(){super("jack_in_the_box",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});} }
    public static class Vampire extends HardMobSprite {
        public Vampire(){super("vampire",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});}
        private boolean bat;
        private void form(boolean value){
            if(bat==value)return; bat=value;
            if(bat)configure("vampire_bat",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});
            else configure("vampire",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});
        }
        @Override public void linkVisuals(Char c){super.linkVisuals(c); if(c instanceof HardMobs.Vampire)form(((HardMobs.Vampire)c).batForm());}
        @Override public void update(){ if(ch instanceof HardMobs.Vampire && ch.isAlive())form(((HardMobs.Vampire)ch).batForm()); super.update(); }
    }
    public static class SleepingDead extends HardMobSprite {
        private Animation awakeIdle,sleepIdle;
        public SleepingDead(){super("sleeping_dead",new int[]{0,1},new int[]{2,3},new int[]{4,5},new int[]{7,8});awakeIdle=idle;sleepIdle=animation(new TextureFilm(texture,16,16),2,true,new int[]{9,10});}
        @Override public void update(){
            if(ch instanceof com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob && ch.isAlive()){
                com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m=(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob)ch;
                Animation next=m.state==m.SLEEPING?sleepIdle:awakeIdle;
                if(idle!=next){boolean wasIdle=curAnim==idle;idle=next;if(wasIdle)play(idle);}
            }
            super.update();
        }
    }
}
