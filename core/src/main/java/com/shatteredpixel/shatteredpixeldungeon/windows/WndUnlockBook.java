// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.PrisonRewardMobs;
import com.shatteredpixel.shatteredpixeldungeon.content.Alpha71;
import com.shatteredpixel.shatteredpixeldungeon.content.BonusRegionAPI;
import com.shatteredpixel.shatteredpixeldungeon.content.ContentGame;
import com.shatteredpixel.shatteredpixeldungeon.content.DjinnRewards;
import com.shatteredpixel.shatteredpixeldungeon.content.PrisonRewards;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaGame;
import com.shatteredpixel.shatteredpixeldungeon.meta.MetaProgress;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.PrisonRewardSprites;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.Image;
import java.util.*;

/** Read-only view of the live unlock registry. Never grants rewards or constructs gameplay items. */
public final class WndUnlockBook extends Window {
    private static final int PAGE_SIZE = 12;
    private static final String OTHER = "other";
    private static final String HEROES = "heroes";
    private static final String FEATURES = "features";
    private static final String[] BOSS_ORDER = {"goo","ice_golem","tengu","harikoto","dm300","dwarf_king","yog","you","breeding_machine","gnome_wizard","multirat","indor_smith","barber","vanishing","alien_guardian","old_commander","last_survivor","walking_castle","sleeping_vampire","ancient_chimera","great_autominer","betrayer","ancient_djinn"};
    // The older predicate-only registrations do not describe their condition. These are their
    // existing conditions, not an alternative source of unlock eligibility.
    private static final Map<String,String> LEGACY_GROUPS = Map.ofEntries(
            Map.entry("item.fused_vessel","goo"), Map.entry("feature.void","dm300"),
            Map.entry("item.excalibur","dwarf_king"), Map.entry("feature.hard","dwarf_king"),
            Map.entry("mob.destroyer","dwarf_king"), Map.entry("feature.mirror_room","yog"),
            Map.entry("feature.settling_tanks","yog"), Map.entry("feature.pulsating_place","barber"),
            Map.entry("item.embryo","breeding_machine"), Map.entry("item.gnome_mana","gnome_wizard"),
            Map.entry("item.gnome_knowledge","gnome_wizard"), Map.entry("item.gnome_chaos","gnome_wizard"),
            Map.entry("feature.city_of_tears","vanishing"));
    private static final Set<String> SPECIAL = Set.of("item.svyatozar_glory","item.excalibur","feature.hard","mob.destroyer","item.gnome_knowledge","item.gnome_chaos","feature.paradise_editor","item.limerick");
    private static final Map<String,String> ITEM_ALIASES = Map.ofEntries(
            Map.entry("harikoto.huntress","item.chili"),
            Map.entry("tainted.mage.atomic","item.atomic_spell"),
            Map.entry("tainted.mage.flute","item.enchanted_flute"),
            Map.entry("tainted.mage.shard","item.defiled_shard"),
            Map.entry("tainted.huntress.moonshine","item.mushroom_moonshine"),
            Map.entry("hard.cape","item.hard_cape"), Map.entry("hard.mask_shards","item.mask_shards"));
    private static final Class<?>[] PRISON_MOBS = {PrisonRewardMobs.CrabGnoll.class, PrisonRewardMobs.MadCopy.class, PrisonRewardMobs.SteelEagle.class, PrisonRewardMobs.HappyClown.class, PrisonRewardMobs.EternalSleeper.class, PrisonRewardMobs.PrisonZombie.class};
    private static final int[] ROOM_ICONS = {ItemSpriteSheet.GOLD, ItemSpriteSheet.RATION, ItemSpriteSheet.RAT_CHEESE, ItemSpriteSheet.TRAP_MECHANISM, ItemSpriteSheet.GREATSWORD, ItemSpriteSheet.BOMB};
    private static final int[] NOTHING_ICONS = {ItemSpriteSheet.EXCALIBUR, ItemSpriteSheet.VAMPIRE_GEAR_BASE, ItemSpriteSheet.GREATSWORD, ItemSpriteSheet.MINER_REWARD_BASE, ItemSpriteSheet.ARTIFACT_CHAINS, ItemSpriteSheet.ARTIFACT_CHALICE3, ItemSpriteSheet.VAMPIRE_GEAR_BASE+4, ItemSpriteSheet.ARTIFACT_TOME, ItemSpriteSheet.ARTIFACT_BEACON, ItemSpriteSheet.MINER_REWARD_BASE+5, ItemSpriteSheet.ARTIFACT_KEY, ItemSpriteSheet.ARTIFACT_ROSE3};

    private static String msg(String key, Object... args) { return Messages.get(WndUnlockBook.class, key, args); }
    private static boolean hasText(String text) { return text != null && !Messages.NO_TEXT_FOUND.equals(text); }
    private static String bossName(String group) {
        String text = Messages.get(WndMetaProgress.class, "mark_" + group);
        if (hasText(text)) return text;
        text = msg("group_" + group);
        return hasText(text) ? text : Messages.titleCase(group.replace('_', ' '));
    }
    private static HeroClass hero(String id) {
        MetaProgress.Unlock rule = MetaGame.unlockDefinition(id);
        return rule != null && rule.heroId != null ? HeroClass.valueOf(rule.heroId) : null;
    }
    private static String group(String id) {
        MetaProgress.Unlock rule = MetaGame.unlockDefinition(id);
        if (rule != null && rule.eventId != null && rule.eventId.startsWith("boss.")) return rule.eventId.substring(5);
        if (DjinnRewards.isNothing(id)) return "ancient_djinn";
        if (id.startsWith("hero.")) return HEROES;
        if (LEGACY_GROUPS.containsKey(id)) return LEGACY_GROUPS.get(id);
        if (id.startsWith("feature.")) return FEATURES;
        return OTHER;
    }
    private static final class Page {
        final String group;
        final List<String> ids;
        final int open, total;
        Page(String group, List<String> ids, int open, int total) {
            this.group=group; this.ids=ids; this.open=open; this.total=total;
        }
    }
    private static List<Page> pages() {
        Map<String,List<String>> groups = new LinkedHashMap<>();
        for (String id : MetaGame.unlockIds()) if(!com.shatteredpixel.shatteredpixeldungeon.content.ArchaeologyQuest.UNLOCK.equals(id))groups.computeIfAbsent(group(id), k -> new ArrayList<>()).add(id);
        List<String> order = new ArrayList<>(); order.add(HEROES); order.add(FEATURES);
        Collections.addAll(order,BOSS_ORDER);
        for (String name : groups.keySet()) if (!order.contains(name) && !OTHER.equals(name)) order.add(name);
        order.add(OTHER);
        List<Page> result = new ArrayList<>();
        for (String name : order) {
            List<String> ids = groups.get(name);
            if (ids == null || ids.isEmpty()) continue;
            // Six normal heroes followed by the six tainted heroes, independent of registration order.
            ids.sort(Comparator.comparingInt(id -> hero(id) == null ? 100 : hero(id).ordinal()));
            int opened=0; for (String id : ids) if (MetaGame.isUnlocked(id)) opened++;
            for (int i=0; i<ids.size(); i+=PAGE_SIZE) result.add(new Page(name,new ArrayList<>(ids.subList(i,Math.min(i+PAGE_SIZE,ids.size()))),opened,ids.size()));
        }
        result.add(new Page("archaeology_secret",Collections.emptyList(),0,0));
        return result;
    }
    public WndUnlockBook() { this(pages(),0); }
    private WndUnlockBook(List<Page> pages, int index) {
        int w=PixelScene.landscape()?188:120;
        float y=2;
        y=heading(msg("title"),w,y,9,TITLE_COLOR).bottom()+2;
        y=heading(msg("total",MetaGame.unlockedCount(),MetaGame.unlockIds().size()),w,y,6,0xCCCCBB).bottom()+5;
        if (pages.isEmpty()) { resize(w,(int)y+2); return; }
        Page page=pages.get(index);
        y=heading("archaeology_secret".equals(page.group)?"???":bossName(page.group),w,y,8,TITLE_COLOR).bottom()+2;
        y=heading("archaeology_secret".equals(page.group)?"¿¿¿":msg("page_count",page.open,page.total),w,y,6,0xDDCC99).bottom()+4;
        float panelW=(w-6)/2f, panelH=70, top=y;
        for(int side=0;side<2;side++) {
            float x=side*(panelW+2)+2;
            ColorBlock paper=new ColorBlock(panelW,panelH,0xFF67543A);paper.x=x;paper.y=top;add(paper);
            ColorBlock inner=new ColorBlock(panelW-2,panelH-2,0xFF433B2B);inner.x=x+1;inner.y=top+1;add(inner);
        }
        boolean twoHeroRows = page.ids.size()==12;
        for(int i=0;i<page.ids.size();i++) if(hero(page.ids.get(i))==null || hero(page.ids.get(i)).ordinal()!=i) twoHeroRows=false;
        for(int side=0;side<2;side++) {
            float x=2+side*(panelW+2);
            if(twoHeroRows){
                RenderedTextBlock section=PixelScene.renderTextBlock(msg(side==0?"normal_heroes":"tainted_heroes"),6);
                section.maxWidth((int)panelW-4);section.hardlight(0xE4D1A4);section.setPos(x+(panelW-section.width())/2,top+3);add(section);
            }
            float cellW=(panelW-6)/3f;
            for(int n=0;n<6;n++) {
                int i=side*6+n; if(i>=page.ids.size()) break;
                String id=page.ids.get(i); boolean opened=MetaGame.isUnlocked(id);
                StyledButton cell=new StyledButton(Chrome.Type.GREY_BUTTON,"",6){
                    @Override protected void onClick(){ showDetails(id); }
                };
                Image art=preview(id,opened);
                float scale=Math.min(1f,Math.min((cellW-3)/art.width(),18f/art.height()));
                art.scale.set(scale);
                if(!opened) art.hardlight(0x4E4E4E);
                cell.icon(art);cell.setRect(x+3+(n%3)*cellW,top+16+(n/3)*23,cellW-1,22);add(cell);
            }
        }
        y=top+panelH+5;
        StyledButton previous=new StyledButton(Chrome.Type.GREY_BUTTON,"<"){
            @Override protected void onClick(){hide();show(new WndUnlockBook(pages,index-1));}
        };
        StyledButton next=new StyledButton(Chrome.Type.GREY_BUTTON,">"){
            @Override protected void onClick(){hide();show(new WndUnlockBook(pages,index+1));}
        };
        previous.setRect(2,y,24,17); previous.enable(index>0); add(previous);
        next.setRect(w-26,y,24,17); next.enable(index+1<pages.size()); add(next);
        RenderedTextBlock number=PixelScene.renderTextBlock((index+1)+" / "+pages.size(),7);
        number.setPos((w-number.width())/2,y+4);add(number);
        resize(w,(int)y+20);
    }
    private RenderedTextBlock heading(String text,int width,float y,int size,int color){
        RenderedTextBlock block=PixelScene.renderTextBlock(text,size);block.maxWidth(width-4);block.hardlight(color);block.setPos((width-block.width())/2,y);add(block);return block;
    }
    private static void show(Window window){ ShatteredPixelDungeon.scene().addToFront(window); }
    private static int roomIndex(String id){for(int i=0;i<PrisonRewards.ROOM_IDS.length;i++)if(PrisonRewards.roomId(i).equals(id))return i;return -1;}
    private static int mobIndex(String id){for(int i=0;i<PrisonRewards.MOB_IDS.length;i++)if(PrisonRewards.mobId(i).equals(id))return i;return -1;}
    private static Image preview(String id,boolean opened){
        if(DjinnRewards.isNothing(id)) return opened?Icons.INFO.get():new ItemSprite(NOTHING_ICONS[DjinnRewards.hero(id).ordinal()]);
        if(id.startsWith("hero.")) return Icons.get(HeroClass.valueOf(id.substring(5).toUpperCase(Locale.ROOT)));
        if(id.startsWith("tainted.") && id.split("\\.").length==2) return Icons.get(HeroClass.valueOf(id.replace('.','_').toUpperCase(Locale.ROOT)));
        if(id.equals(BonusRegionAPI.TANKS))return new Image("interfaces/unlock_settling_tanks.png");
        if(id.equals(BonusRegionAPI.FLESH))return new Image("interfaces/unlock_pulsating_place.png");
        int room=roomIndex(id); if(room>=0)return new ItemSprite(ROOM_ICONS[room]);
        int mob=mobIndex(id);
        if(mob>=0) {
            // Standalone preview sprites; no live mob/hero or floor is needed.
            switch(mob){
                case 0:return still(new PrisonRewardSprites.CrabGnollArt());
                case 1:return still(new PrisonRewardSprites.MadCopyArt());
                case 2:return still(new PrisonRewardSprites.SteelEagleArt());
                case 3:return still(new PrisonRewardSprites.ClownArt());
                case 4:return still(new PrisonRewardSprites.SleeperArt());
                case 5:return still(new PrisonRewardSprites.ZombieArt());
            }
        }
        Integer icon=Alpha71.ICONS.get(id);
        return icon==null?Icons.INFO.get():new ItemSprite(icon);
    }
    private static Image still(Image sprite){
        Image image=new Image(sprite);
        sprite.destroy();
        return image;
    }
    private static String condition(String id){
        if(id.startsWith("hero.")) {
            HeroClass h=HeroClass.valueOf(id.substring(5).toUpperCase(Locale.ROOT));
            return Messages.get(HeroClass.class,h.name()+"_unlock");
        }
        if(SPECIAL.contains(id))return msg("condition_"+id);
        if(id.equals("feature.challenges")||id.equals("feature.custom_seed")||id.equals("feature.daily"))return msg("victory");
        if(DjinnRewards.isNothing(id))return msg("encounter",bossName("ancient_djinn"),DjinnRewards.hero(id).title());
        MetaProgress.Unlock rule=MetaGame.unlockDefinition(id);
        String group=group(id);
        if(LEGACY_GROUPS.containsKey(id)||rule!=null&&rule.eventId!=null&&rule.eventId.startsWith("boss.")){
            HeroClass h=hero(id);
            if(rule!=null&&rule.hardOnly)return msg("defeat_hard",bossName(group));
            return h==null?msg("defeat",bossName(group)):msg("defeat_as",bossName(group),h.title());
        }
        return msg("condition_unknown");
    }
    private static String description(String id){
        if(DjinnRewards.isNothing(id))return msg("nothing_desc");
        if(id.startsWith("hero."))return HeroClass.valueOf(id.substring(5).toUpperCase(Locale.ROOT)).desc();
        if(id.startsWith("tainted.")&&id.split("\\.").length==2)return HeroClass.valueOf(id.replace('.','_').toUpperCase(Locale.ROOT)).desc();
        int mob=mobIndex(id); if(mob>=0)return Messages.get(PRISON_MOBS[mob],"desc");
        Class<? extends Item> type=ContentGame.itemClassForUnlock(ITEM_ALIASES.getOrDefault(id,id));
        if(type!=null){String desc=Messages.get(type,"desc");if(hasText(desc))return desc;}
        String custom=msg("desc_"+id);if(hasText(custom))return custom;
        return msg("description_unknown");
    }
    private static String name(String id){
        if(DjinnRewards.isNothing(id))return msg("nothing");
        String title=WndMetaProgress.unlockLabel(id);
        int separator=title.indexOf(" — ");return separator<0?title:title.substring(0,separator);
    }
    private static void showDetails(String id){
        boolean opened=MetaGame.isUnlocked(id);
        Image icon=preview(id,opened);
        icon.scale.set(Math.min(1f,Math.min(24f/icon.width(),24f/icon.height())));
        if(!opened)icon.hardlight(0x4E4E4E);
        String body=(opened?description(id)+"\n\n":"")+msg("how_to")+"\n"+condition(id);
        if(!id.startsWith("hero.")&&!id.equals("feature.challenges")&&!id.equals("feature.custom_seed")&&!id.equals("feature.daily"))body+="\n\n"+msg("eligible_run");
        show(new WndTitledMessage(icon,opened?name(id):msg("locked"),body));
    }
}
