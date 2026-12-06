// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;

import java.util.Locale;

/** SHA3-512 with a portable Keccak fallback for Android versions without a SHA3 provider. */
public final class JpmHash {
    private JpmHash() {}
    private static final long[] RC={0x1L,0x8082L,0x800000000000808aL,0x8000000080008000L,0x808bL,0x80000001L,0x8000000080008081L,0x8000000000008009L,0x8aL,0x88L,0x80008009L,0x8000000aL,0x8000808bL,0x800000000000008bL,0x8000000000008089L,0x8000000000008003L,0x8000000000008002L,0x8000000000000080L,0x800aL,0x800000008000000aL,0x8000000080008081L,0x8000000000008080L,0x80000001L,0x8000000080008008L};
    private static final int[] ROT={0,1,62,28,27,36,44,6,55,20,3,10,43,25,39,41,45,15,21,8,18,2,61,56,14};
    public static String normalize(String text){String s=text.replaceAll("\\s", "").toLowerCase(Locale.ROOT);if(!s.matches("(?:[0-9a-f]{2}){4,32}"))throw new IllegalArgumentException("Invalid magic address");return s;}
    public static String address(String text){String s=normalize(text);byte[] a=new byte[s.length()/2];for(int i=0;i<a.length;i++)a[i]=(byte)Integer.parseInt(s.substring(i*2,i*2+2),16);return hex(digest(a));}
    public static String hex(byte[] a){StringBuilder s=new StringBuilder();for(byte b:a){s.append("0123456789abcdef".charAt((b>>>4)&15));s.append("0123456789abcdef".charAt(b&15));}return s.toString();}
    public static byte[] digest(byte[] input){return sha3(input,64);}
    /** Portable fallback for devices without a SHA3 JCA provider. */
    public static byte[] sha3(byte[] input,int bytes){
        if(bytes!=32&&bytes!=64)throw new IllegalArgumentException("Unsupported SHA3 length");
        int rate=200-2*bytes;
        long[] a=new long[25];int p=0;
        while(input.length-p>=rate){for(int i=0;i<rate;i++)a[i/8]^=(input[p+i]&255L)<<(8*(i%8));permute(a);p+=rate;}
        int n=input.length-p;for(int i=0;i<n;i++)a[i/8]^=(input[p+i]&255L)<<(8*(i%8));a[n/8]^=6L<<(8*(n%8));a[rate/8-1]^=0x8000000000000000L;permute(a);
        byte[] out=new byte[bytes];for(int i=0;i<bytes;i++)out[i]=(byte)(a[i/8]>>>(8*(i%8)));return out;
    }
    private static void permute(long[] a){long[] b=new long[25],c=new long[5],d=new long[5];for(long rc:RC){
        for(int x=0;x<5;x++)c[x]=a[x]^a[x+5]^a[x+10]^a[x+15]^a[x+20];
        for(int x=0;x<5;x++)d[x]=c[(x+4)%5]^Long.rotateLeft(c[(x+1)%5],1);
        for(int y=0;y<5;y++)for(int x=0;x<5;x++){int i=x+5*y;a[i]^=d[x];b[y+5*((2*x+3*y)%5)]=Long.rotateLeft(a[i],ROT[i]);}
        for(int y=0;y<5;y++)for(int x=0;x<5;x++)a[x+5*y]=b[x+5*y]^((~b[(x+1)%5+5*y])&b[(x+2)%5+5*y]);a[0]^=rc;
    }}
}
