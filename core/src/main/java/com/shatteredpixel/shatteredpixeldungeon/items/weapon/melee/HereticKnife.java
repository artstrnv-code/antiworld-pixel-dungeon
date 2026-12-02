package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Random;
import java.util.ArrayList;
public class HereticKnife extends MeleeWeapon {
    {image=ItemSpriteSheet.HERETIC_KNIFE;tier=3;}
    @Override public int proc(Char a,Char d,int damage){Buff.affect(d,Bleeding.class).set(Math.max(1,damage/3));return super.proc(a,d,damage);}
    @Override public boolean useTargeting(){return false;}
    @Override protected int baseChargeUse(Hero h,Char target){return 2;}
    @Override protected void duelistAbility(Hero h,Integer target){ArrayList<Char> enemies=new ArrayList<>();for(Char c:Actor.chars())if(c.isAlive()&&c.alignment==Char.Alignment.ENEMY&&Dungeon.level.distance(h.pos,c.pos)==1)enemies.add(c);if(enemies.isEmpty())return;beforeAbilityUsed(h,enemies.get(0));for(Char c:enemies)if(h.isAlive()&&c.isAlive())h.attack(c,1.5f,0,1f);if(h.isAlive()&&Random.Float()<.2f)Buff.affect(h,Bleeding.class).set(4);afterAbilityUsed(h);if(h.isAlive()){h.busy();h.sprite.attack(enemies.get(0).pos,()->h.spendAndNext(h.attackDelay()));}}
    @Override public String abilityInfo(){return Messages.get(this,"ability_desc");}
}
