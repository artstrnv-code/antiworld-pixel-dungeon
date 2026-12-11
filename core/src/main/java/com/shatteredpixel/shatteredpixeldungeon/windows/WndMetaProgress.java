package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import java.util.ArrayList;
import java.util.List;

/** GPL-3.0-or-later. Native SPD windows for profile progress. */
public final class WndMetaProgress {
    private WndMetaProgress() {}
    private static String msg(String key, Object... args) { return Messages.get(WndMetaProgress.class, key, args); }
    private static String summary(MetaProgress.Completion c) {
        return msg("normal_count", c.normal, c.total) + " / " + msg("hard_count", c.hard, c.total);
    }
    private static void show(Window window) { ShatteredPixelDungeon.scene().addToFront(window); }
    public static void open() {
        if (!MetaGame.available()) { show(new WndMessage(msg("error"))); return; }
        MetaProgress.Completion total = MetaGame.completion(HeroClass.values());
        String description = msg("description") + "\n\n" + summary(total)
                + "\n" + msg("unlock_count", MetaGame.unlockedCount(), MetaGame.unlockIds().size())
                + "\n" + msg("dwarf_wins",MetaGame.dwarfWins())
                + "\n" + msg(MetaGame.gameCompleted() ? "complete" : "incomplete");
        show(new WndOptions(msg("title"), description, msg("marks"), msg("unlocks"), msg("difficulty")) {
            @Override protected void onSelect(int index) {
                if (index == 0) heroes(); else if (index == 1) unlocks(); else difficulty();
            }
        });
    }
    public static void difficulty() {
        show(new WndOptions(msg("difficulty"), msg("difficulty_desc")+"\n\n"+msg(MetaGame.selectedDifficulty()==MetaProgress.Difficulty.HARD?"hard":"normal"), msg("normal"), msg(MetaGame.hardAvailable() ? "hard" : "hard_locked")) {
            @Override protected boolean enabled(int i) { return i == 0 || MetaGame.hardAvailable(); }
            @Override protected void onSelect(int i) {
                MetaGame.selectDifficulty(i == 0 ? MetaProgress.Difficulty.NORMAL : MetaProgress.Difficulty.HARD);
            }
        });
    }
    public static void heroes() {
        HeroClass[] heroes = HeroClass.values();
        String[] labels = new String[heroes.length];
        for (int i = 0; i < heroes.length; i++) {
            MetaProgress.Completion c = MetaGame.completion(heroes[i]);
            labels[i] = Messages.titleCase(heroes[i].title()) + " " + c.hard + "/" + c.total;
        }
        show(new WndOptions(msg("marks"), msg("hero_desc"), labels) {
            @Override protected void onSelect(int i) { showMarks(heroes[i]); }
        });
    }
    private static void showMarks(HeroClass hero) {
        List<String> lines = new ArrayList<>(); List<Integer> colors = new ArrayList<>();
        MetaProgress.Completion c = MetaGame.completion(hero);
        lines.add(summary(c)); colors.add(0xffffff);
        for (String id : MetaGame.markIds()) {
            MetaProgress.Mark mark = MetaGame.mark(hero, id);
            lines.add(label("mark_" + id, id) + ": " + msg(mark == MetaProgress.Mark.HARD ? "hard" : mark == MetaProgress.Mark.NORMAL ? "normal" : "none"));
            colors.add(mark == MetaProgress.Mark.HARD ? 0xff6666 : mark == MetaProgress.Mark.NORMAL ? 0xffdd88 : 0x999999);
        }
        show(new Rows(Messages.titleCase(hero.title()), lines, colors));
    }
    public static String unlockLabel(String id){
        String localized=msg("unlock_"+id);
        if(!Messages.NO_TEXT_FOUND.equals(localized)&&!id.equals(localized))return localized;
        Class<?> type=com.shatteredpixel.shatteredpixeldungeon.content.ContentGame.itemClassForUnlock(id);
        if(type!=null){String name=Messages.get(type,"name");if(!Messages.NO_TEXT_FOUND.equals(name))return Messages.titleCase(name);}
        // Unknown IDs from older saves should not leak technical localization keys.
        return id.startsWith("item.")?Messages.titleCase(id.substring(5).replace('_',' ').replace('.',' ')):id;
    }
    private static String label(String key, String fallback) {
        String text = msg(key); return Messages.NO_TEXT_FOUND.equals(text) ? fallback : text;
    }
    private static void unlocks() {
        List<String> lines = new ArrayList<>(); List<Integer> colors = new ArrayList<>();
        for (String id : MetaGame.unlockIds()) {
            boolean unlocked = MetaGame.isUnlocked(id);
            lines.add(unlockLabel(id) + ": " + msg(unlocked ? "opened" : "locked"));
            colors.add(unlocked ? 0xffdd88 : 0x999999);
        }
        show(new Rows(msg("unlocks"), lines, colors));
    }
    private static final class Rows extends Window {
        Rows(String title, List<String> lines, List<Integer> colors) { this(title, lines, colors, 0); }
        Rows(String title, List<String> lines, List<Integer> colors, int page) {
            int width = PixelScene.landscape() ? 144 : 120;
            RenderedTextBlock heading = PixelScene.renderTextBlock(title, 8);
            heading.maxWidth(width-4); heading.setPos(2, 2); heading.hardlight(TITLE_COLOR); add(heading);
            float y = heading.bottom() + 4;
            int pageSize = 8;
            int pages = Math.max(1, (lines.size()+pageSize-1)/pageSize);
            for (int i = page*pageSize; i < Math.min(lines.size(), (page+1)*pageSize); i++) {
                RenderedTextBlock row = PixelScene.renderTextBlock(lines.get(i), 6);
                row.maxWidth(width-4); row.setPos(2, y); row.hardlight(colors.get(i)); add(row); y = row.bottom()+3;
            }
            if (pages > 1) {
                RedButton previous = new RedButton("<") {
                    @Override protected void onClick() { hide(); show(new Rows(title, lines, colors, page-1)); }
                };
                RedButton next = new RedButton(">") {
                    @Override protected void onClick() { hide(); show(new Rows(title, lines, colors, page+1)); }
                };
                previous.setRect(2, y, 28, 16); previous.enable(page > 0); add(previous);
                next.setRect(width-30, y, 28, 16); next.enable(page+1 < pages); add(next);
                RenderedTextBlock pageLabel = PixelScene.renderTextBlock((page+1)+"/"+pages, 6);
                pageLabel.setPos((width-pageLabel.width())/2, y+5); add(pageLabel); y += 18;
            }
            resize(width, (int)Math.ceil(y+2));
        }
    }
}
