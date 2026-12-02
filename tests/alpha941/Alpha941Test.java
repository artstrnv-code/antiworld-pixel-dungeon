import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator.Category;
import com.shatteredpixel.shatteredpixeldungeon.items.food.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.watabou.utils.Bundle;
/** Real Kombucha and ContentGame code, minimal fixtures for engine dependencies. */
public class Alpha941Test {
 static int checks;
 static void check(boolean value,String msg){if(!value)throw new AssertionError(msg);checks++;}
 public static void main(String[] args){
  ContentGame.registerItem("item.kombucha",Category.FOOD,Kombucha.class,"tengu.test",3,ctx->true);
  ContentGame.registerItem("item.immortality_shard",Category.FOOD,ImmortalityShard.class,"you.test",3,ctx->true);
  check(ContentGame.registeredItems().get(Kombucha.class).equals("item.kombucha"),"real registration");
  check(ContentGame.registeredItems().get(ImmortalityShard.class).equals("item.immortality_shard"),"shard registration");
  Kombucha k=new Kombucha(); Hero h=new Hero();h.belongings.backpack.items.add(k);
  check(!k.stackable,"independent bottles");check(k.status().equals("10/10"),"full bottle");
  check(k.actions(h).contains("DRINK")&&!k.actions(h).contains("EAT"),"only drink action");
  k.execute(h,"EAT");check(h.belongings.contains(k)&&k.status().equals("10/10"),"EAT cannot consume bottle");
  k.execute(h,"DRINK");check(h.HP==15&&h.hunger.satiety==50&&h.time==1,"first drink");
  Bundle b=new Bundle();k.storeInBundle(b);Kombucha restored=new Kombucha();restored.restoreFromBundle(b);
  check(restored.status().equals("9/10"),"save restore");
  h.ghostForm=true;k.execute(h,"DRINK");check(k.status().equals("9/10"),"ghost restriction");h.ghostForm=false;
  for(int i=2;i<=10;i++){k.execute(h,"DRINK");check(k.status().equals((10-i)+"/10"),"remaining portions");check(h.belongings.contains(k)==(i<10),"detach only on final portion");}
  check(h.HP==60&&h.hunger.satiety==500&&h.time==10,"ten drinks total");
  k.execute(h,"DRINK");check(h.time==10&&h.HP==60,"no eleventh drink");
  System.out.println("ALPHA 9.4.1: "+checks+" checks passed (real items and ContentGame, engine fixtures)");
 }
}
