// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.utils;

import java.util.Locale;

/** Version 1 seed codec. Never change the permutation or stream constants for existing codes. */
public final class ExtendedSeed {
    public static final long MOD_LIMIT = 456976L, REGION_LIMIT = 308915776L, BASE_LIMIT = 5429503678976L;
    public final long base, mod, region;
    public final int key;
    public ExtendedSeed(long base, long mod, long region, int key) {
        if (base<0 || base>=BASE_LIMIT || mod<0 || mod>=MOD_LIMIT || region<0 || region>=REGION_LIMIT || key<0 || key>=26)
            throw new IllegalArgumentException("Invalid seed component");
        this.base=base; this.mod=mod; this.region=region; this.key=key;
    }
    // Frozen Fisher-Yates permutations. The last letter selects a mapping, not a gameplay RNG stream.
    private static final int[][] PERMUTATIONS = new int[26][19];
    static {
        for(int k=0;k<26;k++){
            int[] a=PERMUTATIONS[k]; for(int i=0;i<a.length;i++)a[i]=i;
            java.util.Random rng=new java.util.Random(0x4a2b2d5f53454544L ^ (k*0x9e3779b97f4a7c15L));
            for(int i=a.length-1;i>0;i--){int j=rng.nextInt(i+1);int t=a[i];a[i]=a[j];a[j]=t;}
        }
    }
    private static int index(int i,int key) { return PERMUTATIONS[key][i]; }
    private static String digits(long n,int count) {
        char[] a=new char[count]; for(int i=count-1;i>=0;i--){a[i]=(char)('A'+n%26);n/=26;}return new String(a);
    }
    private static long value(String s){long n=0;for(int i=0;i<s.length();i++)n=n*26+s.charAt(i)-'A';return n;}
    public static ExtendedSeed parse(String text){
        if(text==null)return null;
        String s=text.replaceAll("[-\\s]", "").toUpperCase(Locale.ROOT);
        if(!s.matches("[A-Z]{20}"))return null;
        int key=s.charAt(19)-'A';char[] a=new char[19];for(int i=0;i<19;i++)a[index(i,key)]=s.charAt(i);
        String p=new String(a);return new ExtendedSeed(value(p.substring(0,9)),value(p.substring(9,13)),value(p.substring(13)),key);
    }
    public String code(){
        String raw=digits(base,9)+digits(mod,4)+digits(region,6);StringBuilder s=new StringBuilder();
        for(int i=0;i<19;i++){if(i==3||i==6||i==9||i==11||i==13||i==15||i==17)s.append('-');s.append(raw.charAt(index(i,key)));}
        return s.append('-').append((char)('A'+key)).toString();
    }
    public static long mix(long z){z=(z^(z>>>30))*0xbf58476d1ce4e5b9L;z=(z^(z>>>27))*0x94d049bb133111ebL;return z^(z>>>31);}
    public long contentSeed(){return mix(base ^ (mod*0x9e3779b97f4a7c15L) ^ 0x4d4f445f415044L);}
    public long regionSeed(){return mix(base ^ (region*0x9e3779b97f4a7c15L) ^ 0x5245475f415044L);}
    /** Relative custom/native odds: 75–125% of existing odds. Guaranteed drops are untouched. */
    public double modMultiplier(){return .75 + .5*mod/(MOD_LIMIT-1);}
    public int nativeWeight(int original){return Math.max(1,(int)Math.round(original/modMultiplier()));}
}
