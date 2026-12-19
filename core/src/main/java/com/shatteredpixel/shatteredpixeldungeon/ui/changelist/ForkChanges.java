package com.shatteredpixel.shatteredpixeldungeon.ui.changelist;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import java.util.ArrayList;

/** Localized APD history; the upstream changelog remains available below it. */
public final class ForkChanges {
    private ForkChanges() {}
    public static void addAllChanges(ArrayList<ChangeInfo> changes) {
        changes.add(new ChangeInfo("Antiworld Pixel Dungeon", true, ""));
        for (String version : new String[]{"34","33","32","31","30","29","28","27","26","25","24","23","22","21","20","19","18","17","16","15","14","13","12","11","10","9.6","9.5","9.4","9.3","9.2","9.1","9","8","7","6","5","4","3","2","1"}) {
            String key = "release_" + version.replace('.', '_');
            changes.add(new ChangeInfo("ALPHA " + version, true, Messages.get(ForkChanges.class, key)));
        }
    }
}
