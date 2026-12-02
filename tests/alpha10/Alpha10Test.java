import com.shatteredpixel.shatteredpixeldungeon.levels.DinosaurRules;
public class Alpha10Test {
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[] args){
 for(int hp=1;hp<=1000;hp++){check(DinosaurRules.phaseFloor(hp,0)==(int)Math.ceil(hp*.75));check(DinosaurRules.phaseFloor(hp,1)==(int)Math.ceil(hp*.25));check(DinosaurRules.phaseFloor(hp,2)==0);}
 for(int w=5;w<=100;w++){int p=2*w+2;for(int x=-1;x<=1;x++)for(int y=-1;y<=1;y++){int[] a=DinosaurRules.arc(p,w,x,y);if(x==0&&y==0){check(a.length==0);continue;}check(a.length==3);check(a[1]==p+x+y*w);check(a[0]!=a[1]&&a[1]!=a[2]&&a[0]!=a[2]);for(int c:a){check(Math.abs(c%w-p%w)<=1);check(Math.abs(c/w-p/w)<=1);check(c!=p);}}}
 for(int c=-2;c<=10;c++){int expected=Math.max(0,Math.min(6,c))*300;check(DinosaurRules.questPoints(c,false)==expected);check(DinosaurRules.questPoints(c,true)==expected+600);}
 System.out.println("ALPHA 10: "+n+" checks passed");}
}
