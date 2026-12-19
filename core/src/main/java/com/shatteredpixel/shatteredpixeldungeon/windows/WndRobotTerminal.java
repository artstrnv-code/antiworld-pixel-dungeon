package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.jdollar.JDollarCompiler;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotAssembly;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotMob;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotPart;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotPrograms;
import com.shatteredpixel.shatteredpixeldungeon.robots.RobotRules;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Editing and physical equipment operations are separate from the script capabilities. */
public final class WndRobotTerminal {
    private static final int PAGE_SIZE = 5;

    private WndRobotTerminal() {}

    private static String t(String key) {
        return Messages.get(WndRobotTerminal.class, key);
    }

    private static boolean valid(RobotMob r, Level level) {
        return level != null && Dungeon.level == level && level.mobs.contains(r) && r.isAlive()
                && Dungeon.hero != null && Dungeon.hero.isAlive() && level.adjacent(r.pos, Dungeon.hero.pos);
    }

    public static void open(RobotMob r) {
        Level level = Dungeon.level;
        Game.runOnRenderThread(() -> {
            if (Game.scene() instanceof GameScene && !Game.switchingScene()) menu(r, level);
        });
    }

    private static String name(RobotRules.Part part) {
        return Messages.get(RobotPart.class, part.name().toLowerCase(Locale.ROOT));
    }

    private static ItemSprite icon(RobotRules.Part kind) {
        return new ItemSprite(RobotPart.imageFor(kind));
    }

    private static void menu(RobotMob r, Level l) {
        if (!valid(r, l)) return;
        String status = (r.running ? "ONLINE" : "OFFLINE") + "\nHP: " + r.HP + "/" + r.HT
                + "\n" + name(r.walk) + "\n" + t("module_count") + ": " + r.modules.size();
        GameScene.show(new WndOptions(icon(r.walk), "DM-CUSTOM #" + r.id(), status, t("edit"),
                r.running ? t("stop") : t("start"), t("install"), t("equipment"), t("logs"), t("help")) {
            @Override protected void onSelect(int index) {
                if (!valid(r, l)) return;
                switch (index) {
                    case 0:
                        editor(r, l, r.source);
                        break;
                    case 1:
                        if (r.running) r.running = false;
                        else if (!r.setProgram(r.source)) {
                            logs(r, l);
                            return;
                        }
                        menu(r, l);
                        break;
                    case 2:
                        RobotAssembly.installPile(r, Dungeon.hero.pos);
                        RobotAssembly.installPile(r, r.pos);
                        menu(r, l);
                        break;
                    case 3: equipment(r, l); break;
                    case 4: logs(r, l); break;
                    case 5: help(r, l); break;
                }
            }
        });
    }

    private static void editor(RobotMob r, Level l, String source) {
        GameScene.show(new WndTextInput("J$ / DM-CUSTOM", t("editor_hint"), source, JDollarCompiler.MAX_SOURCE,
                true, t("compile"), t("close")) {
            { textBox.enableWheelScroll(); }

            @Override public void onSelect(boolean yes, String text) {
                if (!valid(r, l) || !yes) return;
                if (r.setProgram(text)) {
                    menu(r, l);
                } else {
                    GameScene.show(new WndOptions("J$", r.log, t("edit"), t("close")) {
                        @Override protected void onSelect(int index) {
                            if (index == 0 && valid(r, l)) editor(r, l, text);
                        }
                    });
                }
            }
        });
    }

    private static void equipment(RobotMob r, Level l) {
        if (!valid(r, l)) return;
        if (r.modules.isEmpty()) {
            GameScene.show(new WndOptions(t("equipment"), t("no_modules"), t("close")) {
                @Override protected void onSelect(int index) { menu(r, l); }
            });
            return;
        }
        // Keep a stable snapshot across pages, including duplicate module types.
        equipmentPage(r, l, new ArrayList<>(r.modules), 0);
    }

    private static void equipmentPage(RobotMob r, Level l, List<RobotMob.Module> list, int start) {
        if (!valid(r, l)) return;
        int end = Math.min(start + PAGE_SIZE, list.size());
        int count = end - start;
        List<String> labels = new ArrayList<>();
        for (int i = start; i < end; i++) {
            RobotMob.Module m = list.get(i);
            labels.add("#" + m.id + " " + name(m.kind) + " (CD " + m.cooldown + ")");
        }
        int previous = start > 0 ? labels.size() : -1;
        if (previous >= 0) labels.add(t("previous"));
        int next = end < list.size() ? labels.size() : -1;
        if (next >= 0) labels.add(t("next"));
        labels.add(t("close"));

        GameScene.show(new WndOptions(t("equipment"), t("remove_hint"), labels.toArray(new String[0])) {
            @Override protected boolean hasIcon(int index) {
                // Page navigation buttons are not equipment slots.
                return index < count;
            }

            @Override protected Image getIcon(int index) {
                return icon(list.get(start + index).kind);
            }

            @Override protected void onSelect(int index) {
                if (!valid(r, l)) return;
                if (index < count) {
                    RobotMob.Module m = list.get(start + index);
                    GameScene.show(new WndOptions(icon(m.kind), name(m.kind), t("remove_hint"),
                            t("remove"), t("close")) {
                        @Override protected void onSelect(int choice) {
                            if (choice == 0 && valid(r, l)) r.removeModule(m.id);
                            equipment(r, l);
                        }
                    });
                } else if (index == previous) {
                    equipmentPage(r, l, list, start - PAGE_SIZE);
                } else if (index == next) {
                    equipmentPage(r, l, list, end);
                } else {
                    menu(r, l);
                }
            }
        });
    }

    private static void logs(RobotMob r, Level l) {
        GameScene.show(new WndTextInput("J$ / LOG", null, r.log, 6000, true, t("close"), t("close")) {
            { textBox.enableWheelScroll(); }
            @Override public void onSelect(boolean yes, String text) { menu(r, l); }
        });
    }

    private static void help(RobotMob r, Level l) {
        // The help and the editor share one tested program. Opening it is only a draft.
        GameScene.show(new WndTextInput("Robot API 1.0", null,
                t("api_help") + "\n\n" + RobotPrograms.GUARDIAN, 12000, true,
                t("open_guardian"), t("close")) {
            { textBox.enableWheelScroll(); }

            @Override public void onSelect(boolean yes, String text) {
                if (!valid(r, l)) return;
                if (yes) editor(r, l, RobotPrograms.GUARDIAN);
                else menu(r, l);
            }
        });
    }
}
