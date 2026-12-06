// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.*;
/** Async weather provider chain. Each location has its own 30-minute cache; no GPS. */
public final class WeatherService {
    private WeatherService(){}
    public static final class Location {
        public final String name;public final double latitude,longitude;
        public Location(String name,double latitude,double longitude){this.name=name;this.latitude=latitude;this.longitude=longitude;}
    }
    public static final Location URYUPINSK=new Location("Uryupinsk",50.80,42.03);
    public interface Provider {Boolean rain(Location place)throws IOException;}
    private static final class Cache {volatile long observed,attempted;volatile boolean rain,running;}
    private static final Map<Location,Cache> CACHE=new HashMap<>();
    private static final long TTL=30*60*1000L;
    private static final Provider[] SOURCES={
        p->parseCode(read("https://api.open-meteo.com/v1/forecast?latitude="+p.latitude+"&longitude="+p.longitude+"&current=weather_code")),
        p->parseSite(read("https://wttr.in/"+URLEncoder.encode(p.name,"UTF-8")+"?format=%25C"))
    };
    private static synchronized Cache cache(Location p){return CACHE.computeIfAbsent(p,k->new Cache());}
    public static void refresh(){refresh(URYUPINSK);}
    public static synchronized void refresh(Location place){Cache c=cache(place);long now=System.currentTimeMillis();if(c.running||now-c.attempted<60000||now-c.observed<TTL)return;c.running=true;c.attempted=now;
        Thread t=new Thread(()->{try{for(Provider provider:SOURCES){try{Boolean result=provider.rain(place);if(result!=null){c.rain=result;c.observed=System.currentTimeMillis();break;}}catch(Exception ignored){}}}finally{c.running=false;}},"APD weather");t.setDaemon(true);t.start();}
    public static Boolean current(Location p){refresh(p);Cache c=cache(p);return System.currentTimeMillis()-c.observed<TTL?c.rain:null;}
    public static boolean raining(){return Boolean.TRUE.equals(current(URYUPINSK));}
    static Boolean parseCode(String s){Matcher m=Pattern.compile("\"weather_code\"\\s*:\\s*(\\d+)").matcher(s);if(!m.find())return null;int c=Integer.parseInt(m.group(1));if(c>99)return null;return c>=51&&c<=67||c>=80&&c<=82||c==95||c==96||c==99;}
    static Boolean parseSite(String s){s=s.trim().toLowerCase(Locale.ROOT);if(s.length()>120||s.isEmpty()||s.contains("<")||s.contains("unknown"))return null;if(s.contains("rain")||s.contains("drizzle"))return true;if(s.matches(".*(clear|sunny|cloud|overcast|snow|mist|fog|sleet|ice|thunder).*"))return false;return null;}
    private static String read(String address)throws IOException{HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection();c.setConnectTimeout(3500);c.setReadTimeout(3500);c.setRequestProperty("User-Agent","APD weather/1.0");try{if(c.getResponseCode()!=200)throw new IOException("weather HTTP "+c.getResponseCode());try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>32768)throw new IOException("weather response too large");}return new String(out.toByteArray(),StandardCharsets.UTF_8);}}finally{c.disconnect();}}
}
