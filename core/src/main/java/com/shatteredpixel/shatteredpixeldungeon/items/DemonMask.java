// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.items;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
public class DemonMask extends TengusMask {{image=ItemSpriteSheet.DEMON_MASK;} @Override public void choose(HeroSubClass way){if(curUser.subClass!=HeroSubClass.NONE)return;super.choose(way);curUser.HP=curUser.HT;}}
