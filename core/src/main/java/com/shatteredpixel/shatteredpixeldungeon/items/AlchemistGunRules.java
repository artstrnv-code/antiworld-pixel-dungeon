package com.shatteredpixel.shatteredpixeldungeon.items;

import java.util.Arrays;
/** Pure mixture rules: order-independent keys, explicit whitelist and charge counts. */
public final class AlchemistGunRules {
    private AlchemistGunRules() {}
    public enum Reagent { FIRE, ICE, PARALYSIS, CORROSION, GAS }
    public enum Mix { FIRE, ICE, PARALYSIS, CORROSION, GAS, BURNING_COLD, BURNING_GAS, VANISHING, EXPLOSION, REMAINDER, MELTING, SLEEP, DEATH, GAS_TRAP, BLACK_DEATH, BLACK_CLOUDS, SUPERBOMB, ALL_ELEMENTS }
    private static final Mix[][] PAIRS={
        {Mix.FIRE,Mix.BURNING_COLD,Mix.BURNING_GAS,Mix.VANISHING,Mix.EXPLOSION},
        {Mix.BURNING_COLD,Mix.ICE,Mix.REMAINDER,Mix.MELTING,Mix.SLEEP},
        {Mix.BURNING_GAS,Mix.REMAINDER,Mix.PARALYSIS,Mix.DEATH,Mix.GAS_TRAP},
        {Mix.VANISHING,Mix.MELTING,Mix.DEATH,Mix.CORROSION,Mix.BLACK_DEATH},
        {Mix.EXPLOSION,Mix.SLEEP,Mix.GAS_TRAP,Mix.BLACK_DEATH,Mix.GAS}};
    public static Mix mix(int triad, Reagent... ingredients){
        if(ingredients==null||Arrays.stream(ingredients).anyMatch(r->r==null))return null;
        if(ingredients.length==2)return PAIRS[ingredients[0].ordinal()][ingredients[1].ordinal()];
        if(ingredients.length!=3||triad<=0)return null;
        Reagent[] r=ingredients.clone();Arrays.sort(r);
        if(Arrays.equals(r,new Reagent[]{Reagent.PARALYSIS,Reagent.CORROSION,Reagent.GAS}))return Mix.BLACK_CLOUDS;
        if(triad>=2&&Arrays.equals(r,new Reagent[]{Reagent.FIRE,Reagent.CORROSION,Reagent.GAS}))return Mix.SUPERBOMB;
        if(triad>=3&&Arrays.equals(r,new Reagent[]{Reagent.FIRE,Reagent.ICE,Reagent.GAS}))return Mix.ALL_ELEMENTS;
        return null;
    }
    public static int shots(boolean seeds,int points){return seeds?Math.max(0,Math.min(3,points))*2:20;}
    /** Ballistica uses boxed coordinates; compare values, never object identity. */
    public static boolean reachesTarget(Integer collisionPos,int target){
        return collisionPos!=null&&collisionPos.intValue()==target;
    }
    public static final int RANGE=6, GAS_AMOUNT=18, EFFECT_TURNS=5;
    public static float censerChance(int points){return points>=3?.40f:points==2?.20f:0f;}
}
