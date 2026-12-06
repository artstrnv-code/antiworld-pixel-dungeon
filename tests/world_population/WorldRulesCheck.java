package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.world;
import java.util.*;
public class WorldRulesCheck {
  static int checks; static void require(boolean ok){checks++;if(!ok)throw new AssertionError("check "+checks);}
  public static void main(String[] args){
    TimeZone utc=TimeZone.getTimeZone("UTC");long day=86400000L,hour=3600000L;
    long midnight=WorldCalendar.FULL_MOON-7*hour;
    require(!WorldCalendar.moonNight(midnight+19*hour,utc));require(WorldCalendar.moonNight(midnight+20*hour,utc));
    require(WorldCalendar.moonNight(midnight+23*hour,utc));require(WorldCalendar.moonNight(midnight+27*hour,utc));
    require(!WorldCalendar.moonNight(midnight+28*hour,utc));require(!WorldCalendar.moonNight(midnight+20*hour+day,utc));
    require(!WorldCalendar.moonNight(midnight+20*hour-day,utc));
    for(int code:new int[]{51,53,55,56,57,61,63,65,66,67,80,81,82,95,96,99})require(Boolean.TRUE.equals(WeatherService.parseCode("{\"current\":{\"weather_code\":"+code+"}}")));
    for(int code:new int[]{0,1,2,3,45,48,71,73,75,77,85,86})require(Boolean.FALSE.equals(WeatherService.parseCode("{\"weather_code\":"+code+"}")));
    require(WeatherService.parseCode("<html>rate limit</html>")==null);require(WeatherService.parseCode("{\"error\":true}")==null);
    require(Boolean.TRUE.equals(WeatherService.parseSite("Light rain shower")));require(Boolean.FALSE.equals(WeatherService.parseSite("Heavy snow")));require(WeatherService.parseSite("<html>403</html>")==null);
    System.out.println("Calendar and weather parsers: "+checks+" checks passed");
  }
}
