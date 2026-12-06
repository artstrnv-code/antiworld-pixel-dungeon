// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.levels.rooms;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.AttractionPortalRoom;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.StandardRoom;
import com.watabou.utils.Point;
import com.watabou.utils.Random;
import java.util.ArrayList;

/** Resolves only random teleports originating in a portal puzzle.
 * UNHANDLED keeps all other teleportation behavior unchanged.
 */
public final class AttractionPortals {
    private AttractionPortals() {}
    public static final int UNHANDLED=-2, BLOCKED=-1;
    private static boolean safe(Level l, Char ch, int c) {
        return l.insideMap(c) && l.passable[c] && !l.solid[c] && !l.pit[c]
                && l.traps.get(c)==null && l.getTransition(c)==null
                && (!Char.hasProp(ch,Char.Property.LARGE)||l.openSpace[c])
                && Actor.findChar(c)==null;
    }
    public static boolean inVault(Level l, Char ch) {
        Room r=RegionalRooms.at(l,ch.pos);
        return r instanceof AttractionPortalRoom && ((AttractionPortalRoom)r).vault(l.cellToPoint(ch.pos));
    }
    public static int destination(Level l, Char ch) {
        Room room=RegionalRooms.at(l,ch.pos);
        if (!(room instanceof AttractionPortalRoom)) return UNHANDLED;
        AttractionPortalRoom portal=(AttractionPortalRoom)room;
        Point pos=l.cellToPoint(ch.pos);
        if (portal.source(pos)) {
            int landing=portal.landing(l);
            if (safe(l,ch,landing)) return landing;
            // If another creature occupies the portal, use another safe cell inside the chamber.
            ArrayList<Integer> free=new ArrayList<>();
            for (Point p:portal.getPoints()) if (portal.vault(p)) {
                int c=l.pointToCell(p); if (safe(l,ch,c)) free.add(c);
            }
            return free.isEmpty()?BLOCKED:Random.element(free);
        }
        if (portal.vault(pos)) {
            ArrayList<Integer> free=new ArrayList<>();
            if(l instanceof RegularLevel) for (Room r:((RegularLevel)l).rooms()) if (r instanceof StandardRoom) {
                for (Point p:r.charPlaceablePoints(l)) {
                    int c=l.pointToCell(p); if (safe(l,ch,c)) free.add(c);
                }
            }
            if(!(l instanceof RegularLevel)) {
                com.watabou.utils.PathFinder.buildDistanceMap(l.entrance(),l.passable);
                for(int c=0;c<l.length();c++)if(!l.isRegionalSpecial(c)&&safe(l,ch,c)&&com.watabou.utils.PathFinder.distance[c]!=Integer.MAX_VALUE)free.add(c);
            }
            if (!free.isEmpty()) return Random.element(free);
            int fallback=portal.sourceFallback(l);
            if (safe(l,ch,fallback)) return fallback;
            for (Point p:portal.getPoints()) if (portal.source(p)) {
                int c=l.pointToCell(p); if (safe(l,ch,c)) return c;
            }
            return BLOCKED;
        }
        return UNHANDLED;
    }
}
