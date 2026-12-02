import com.shatteredpixel.shatteredpixeldungeon.actors.hero.MyceliumRules;
public class Alpha94Test {
    static int checks;
    static void eq(int expected,int actual){checks++;if(expected!=actual)throw new AssertionError(expected+" != "+actual);}
    public static void main(String[] args){
        for(int d=-30;d<=30;d++){eq(Math.max(10,200-19*Math.min(10,Math.abs(d))),MyceliumRules.weight(d));eq(MyceliumRules.weight(-d),MyceliumRules.weight(d));}
        for(int i=0;i<=120000;i+=17){eq(i/200,MyceliumRules.health(i));eq(i/2000,MyceliumRules.strength(i));eq(i/1000,MyceliumRules.damage(i));eq(1+i/700,MyceliumRules.sporeDamage(i));eq(Math.max(1,10-i/5000),MyceliumRules.interval(i));}
        for(int lvl=1;lvl<=30;lvl++){eq(22+2*(lvl-1),MyceliumRules.hp(0,lvl,false));eq(16,MyceliumRules.hp(1,lvl,false));eq(16+2*Math.max(0,lvl-10),MyceliumRules.hp(2,lvl,false));eq(40,MyceliumRules.hp(3,lvl,false));for(int k=0;k<4;k++)eq(MyceliumRules.hp(k,lvl,false)*(lvl>=30?7:2),MyceliumRules.hp(k,lvl,true));for(int r=0;r<100;r++){float roll=r/100f;eq(lvl>=5&&r<30?1:lvl>=10&&r<60?2:0,MyceliumRules.kind(lvl,roll));eq(lvl>=12&&r<10?2:1,MyceliumRules.offspring(lvl,roll));}}
        for(int i=0;i<=1000;i++)eq(i*3/5,MyceliumRules.cap(i));
        eq(100,Math.round(MyceliumRules.risk(1,0)*100));eq(50,Math.round(MyceliumRules.risk(1,5)*100));eq(0,Math.round(MyceliumRules.risk(0,5)*100));
        System.out.println("Alpha94Test: "+checks+" assertions passed");
    }
}
