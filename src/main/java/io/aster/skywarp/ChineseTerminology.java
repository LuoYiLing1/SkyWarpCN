package io.aster.skywarp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.regex.Pattern;

/**
 * Chinese community-style terminology. Game commands are never translated.
 * Chinese names lacking an established community name are readable provisional translations.
 * Every translated name can reveal its original English spelling on hover.
 */
public final class ChineseTerminology {
    public record Term(String chinese, String english) {}
    public record Segment(String text, String english) {}

    private static final Map<String, String> DEFAULTS;
    private static final Map<String, String> OVERRIDES = new LinkedHashMap<>();
    private static volatile List<Term> ENGLISH_TO_CHINESE = List.of();
    private static volatile List<Term> CHINESE_TO_ENGLISH = List.of();

    static {
        Map<String, String> english = new LinkedHashMap<>();
        // Concepts, milestones and types: longer phrases take priority.
        put(english, "Heart of the Mountain", "山之心");
        put(english, "Museum Milestone 5", "博物馆里程碑 5");
        put(english, "Commission Milestone VI", "委托里程碑 6");
        put(english, "SkyBlock Level 5", "空岛等级 5");
        put(english, "SkyBlock Gems", "空岛宝石");
        put(english, "SkyBlock XP", "空岛经验");
        put(english, "MVP+", "MVP+会员");
        put(english, "Commissions", "委托");
        put(english, "Commission", "委托");
        put(english, "Collection", "收集等级");
        put(english, "Chapters", "章节");
        put(english, "Chapter", "章节");
        put(english, "Slayer", "猎杀者");
        put(english, "Mining", "采矿");
        put(english, "Foraging", "觅食");
        put(english, "Combat", "战斗");
        put(english, "Boss", "首领");
        put(english, "Magic Find", "魔法寻获");
        put(english, "Dragon Weight", "巨龙战斗贡献值");
        put(english, "Unobtainable Scrolls", "目前无法获取的卷轴");
        put(english, "Travel Scroll", "旅行卷轴");
        put(english, "NPC", "商人");
        put(english, "Wiki", "百科");
        put(english, "Cocoa Beans", "可可豆");
        put(english, "Glowstone Dust", "荧石粉");
        put(english, "End Stone", "末地石");
        put(english, "Potato", "马铃薯");
        put(english, "Zombie", "僵尸");
        put(english, "Enderman", "末影人");
        put(english, "Redstone", "红石");
        put(english, "Gravel", "砂砾");
        put(english, "Blaze", "烈焰人");
        put(english, "Coal", "煤炭");
        put(english, "SkyBlock", "空岛生存");
        put(english, "Bingo", "宾果模式");

        // The Forge and its recipe, plus other crafting materials.
        put(english, "Flawless Onyx Gemstone", "无瑕玛瑙宝石");
        put(english, "Enchanted Ender Pearl", "附魔末影珍珠");
        put(english, "Enchanted End Stone", "附魔末地石");
        put(english, "Enchanted Gold Ingot", "附魔金锭");
        put(english, "Enchanted Iron Ingot", "附魔铁锭");
        put(english, "Enchanted Redstone Dust", "附魔红石粉");
        put(english, "Enchanted Lapis Lazuli", "附魔青金石");
        put(english, "Enchanted Glowstone Dust", "附魔荧石粉");
        put(english, "Enchanted Cocoa Beans", "附魔可可豆");
        put(english, "Enchanted Cactus Green", "附魔仙人掌绿染料");
        put(english, "Enchanted Blaze Rod", "附魔烈焰棒");
        put(english, "Enchanted Obsidian", "附魔黑曜石");
        put(english, "Enchanted Potato", "附魔马铃薯");
        put(english, "Enchanted Carrot", "附魔胡萝卜");
        put(english, "Enchanted Flint", "附魔燧石");
        put(english, "Absolute Ender Pearl", "绝对末影珍珠");
        put(english, "Revenant Viscera", "复生者内脏");
        put(english, "Full Chum Bucket", "装满的鱼饵桶");
        put(english, "Ruby Veilshroom", "红宝石帷幕菇");
        put(english, "Mangrove Log", "红树林原木");
        put(english, "Helix Log", "螺旋原木");
        put(english, "Glowing Mushroom", "发光蘑菇");
        put(english, "Gold Magmafish", "金色岩浆鱼");
        put(english, "Null Ovoid", "虚无卵体");
        put(english, "Raw Soulflow", "原始灵流");
        put(english, "Inferno Vertex", "炼狱顶点");
        put(english, "Molten Powder", "熔融粉末");
        put(english, "Spider Essence", "蜘蛛精华");
        put(english, "Motes", "裂隙微光");
        put(english, "Pelts", "兽皮");
        put(english, "Mithril", "秘银");
        put(english, "Titanium", "钛");

        // NPCs, creatures and bosses.
        put(english, "Inverted Sirius", "倒置的西里乌斯");
        put(english, "Lonely Philosopher", "孤独哲学家");
        put(english, "Joyful Viking", "快乐维京人");
        put(english, "Soul of the Alpha", "阿尔法之魂");
        put(english, "Howling Spirit", "嚎叫之灵");
        put(english, "Pack Spirit", "狼群之灵");
        put(english, "Wild Spirit", "荒野之灵");
        put(english, "Restless Spirit", "不安之灵");
        put(english, "Poochtergeist", "恶犬幽魂");
        put(english, "Spider Tamer", "蜘蛛驯养师");
        put(english, "Unstable Dragon", "不稳定巨龙");
        put(english, "Broodmother", "育母蜘蛛");
        put(english, "Grumblefoot", "格朗布尔福特");
        put(english, "Elizabeth", "伊丽莎白");
        put(english, "Richard", "理查德");
        put(english, "Zarina", "扎丽娜");
        put(english, "Taylor", "泰勒");
        put(english, "Talbot", "塔尔博特");
        put(english, "Roger", "罗杰");
        put(english, "Rusty", "拉斯蒂");
        put(english, "Sirius", "西里乌斯");
        put(english, "Dulin", "杜林");
        put(english, "Charlie", "查理");
        put(english, "Foxy", "福克西");
        put(english, "Diaz", "迪亚兹");
        put(english, "Moby", "莫比");
        put(english, "Rhys", "瑞斯");
        put(english, "Liz", "莉兹");
        put(english, "Sam", "山姆");
        put(english, "Jerry", "杰瑞");

        // Locations, island names and events.
        put(english, "Dusty Travel Scroll to the Kuudra Skull", "库德拉骷髅遗址的尘封旅行卷轴");
        put(english, "Critter Safari Entrance", "小动物游猎入口");
        put(english, "Backwater Bayou", "回水沼泽");
        put(english, "Moonglade Marsh", "月林沼泽");
        put(english, "Glowing Mushroom Cave", "发光蘑菇洞");
        put(english, "Golemforge", "魔像熔炉");
        put(english, "Soul Cave", "灵魂洞穴");
        put(english, "Spirit Cave", "幽灵洞窟");
        put(english, "Restless Cave", "不安洞穴");
        put(english, "Community Center", "社区中心");
        put(english, "Combat Settlement", "战斗聚居地");
        put(english, "Chivalrous Carnival", "骑士嘉年华");
        put(english, "Jerry's Workshop", "杰瑞冬日工坊");
        put(english, "Trapper's Den", "猎人小屋");
        put(english, "Torrhus Canyon", "托鲁斯峡谷");
        put(english, "Torrhus Springs", "托鲁斯温泉");
        put(english, "Lotus Atoll", "莲花环礁");
        put(english, "Crystal Hollows", "水晶洞穴");
        put(english, "Dark Auction", "暗黑拍卖");
        put(english, "Dwarven Mines", "矮人矿山");
        put(english, "Dungeon Hub", "地下城枢纽");
        put(english, "Crimson Isle", "猩红群岛");
        put(english, "Mushroom Island", "蘑菇岛");
        put(english, "Jungle Island", "丛林岛");
        put(english, "Birch Park", "白桦公园");
        put(english, "Spider Mound", "蜘蛛山丘");
        put(english, "Spider's Den", "蜘蛛巢穴");
        put(english, "Howling Cave", "嚎叫洞穴");
        put(english, "Galatea", "加拉蒂亚");
        put(english, "The Forge", "矮人锻造厂");
        put(english, "The Park", "公园");
        put(english, "Base Camp", "矮人营地");
        put(english, "Scarleton", "绯红镇");
        put(english, "Dragontail", "龙尾城");
        put(english, "Wasteland", "荒野");
        put(english, "Carnival", "嘉年华");
        put(english, "Kuudra", "库德拉");
        put(english, "Hub", "主城");

        DEFAULTS = Collections.unmodifiableMap(new LinkedHashMap<>(english));
        rebuild();
    }

    /** Read-only initial terminology: English original -> default Chinese. */
    public static Map<String, String> defaults() {
        return DEFAULTS;
    }

    /** Only user edits are persisted; defaults ship inside the JAR. */
    public static synchronized Map<String, String> customOverrides() {
        return Map.copyOf(OVERRIDES);
    }

    public static synchronized Map<String, String> effective() {
        Map<String, String> all = new LinkedHashMap<>(DEFAULTS);
        all.putAll(OVERRIDES);
        return Collections.unmodifiableMap(all);
    }

    public static synchronized boolean hasCustom(String english) {
        return OVERRIDES.containsKey(english);
    }

    public static synchronized String translationFor(String english) {
        return OVERRIDES.getOrDefault(english, DEFAULTS.get(english));
    }

    public static synchronized void replaceOverrides(Map<String, String> userOverrides) {
        OVERRIDES.clear();
        for (var entry : userOverrides.entrySet()) {
            String english = entry.getKey();
            String chinese = entry.getValue();
            if (valid(english, chinese) && !chinese.equals(DEFAULTS.get(english))) {
                OVERRIDES.put(english.strip(), chinese.strip());
            }
        }
        rebuild();
    }

    public static synchronized boolean setTranslation(String english, String chinese) {
        if (!valid(english, chinese)) return false;
        String key = english.strip();
        String value = chinese.strip();
        if (value.equals(DEFAULTS.get(key))) OVERRIDES.remove(key);
        else OVERRIDES.put(key, value);
        rebuild();
        return true;
    }

    public static synchronized void resetTranslation(String english) {
        OVERRIDES.remove(english);
        rebuild();
    }

    private static boolean valid(String english, String chinese) {
        if (english == null || chinese == null) return false;
        String a = english.strip(), b = chinese.strip();
        if (a.isEmpty() || b.isEmpty() || a.length() > 120 || b.length() > 120) return false;
        // Commands stay immutable and untranslatable.
        if (a.contains("/warp") || a.contains("/") || a.contains("\n") || a.contains("\r")) return false;
        return !b.contains("\n") && !b.contains("\r");
    }

    private static synchronized void rebuild() {
        Map<String, String> all = new LinkedHashMap<>(DEFAULTS);
        all.putAll(OVERRIDES);
        List<Term> sortedEnglish = new ArrayList<>();
        for (Map.Entry<String, String> entry : all.entrySet()) {
            sortedEnglish.add(new Term(entry.getValue(), entry.getKey()));
        }
        sortedEnglish.sort(Comparator.comparingInt((Term t) -> t.english().length()).reversed());
        ENGLISH_TO_CHINESE = List.copyOf(sortedEnglish);

        Map<String, String> chinese = new LinkedHashMap<>();
        for (Term term : sortedEnglish) chinese.putIfAbsent(term.chinese(), term.english());
        for (Destination d : DestinationCatalog.ALL) chinese.put(d.zh(), d.en());
        for (Destination.Region region : Destination.Region.values()) chinese.put(region.zh, region.en);
        // A user-edited term takes precedence when its translated text equals a built-in place name.
        for (Map.Entry<String, String> entry : OVERRIDES.entrySet()) chinese.put(entry.getValue(), entry.getKey());
        chinese.putIfAbsent("委托", "Commission");
        chinese.putIfAbsent("锻造", "Forging");
        chinese.putIfAbsent("卷轴", "Travel Scroll");
        chinese.putIfAbsent("金币", "Coins");
        chinese.putIfAbsent("里程碑", "Milestone");
        chinese.putIfAbsent("附魔", "Enchanted");
        List<Term> sortedChinese = new ArrayList<>();
        for (Map.Entry<String, String> entry : chinese.entrySet())
            sortedChinese.add(new Term(entry.getKey(), entry.getValue()));
        sortedChinese.sort(Comparator.comparingInt((Term t) -> t.chinese().length()).reversed());
        CHINESE_TO_ENGLISH = List.copyOf(sortedChinese);
    }

    private static void put(Map<String, String> map, String english, String chinese) {
        if (map.putIfAbsent(english, chinese) != null) throw new IllegalArgumentException(english);
    }

    private static boolean commandAt(String text, int start) {
        if (!text.startsWith("/warp ", start)) return false;
        return start == 0 || !Character.isLetterOrDigit(text.charAt(start - 1));
    }

    private static int commandEnd(String text, int start) {
        int p = start + 6;
        while (p < text.length()) {
            char c = text.charAt(p);
            if (!(c >= 'a' && c <= 'z') && !(c >= '0' && c <= '9') && c != '_') break;
            p++;
        }
        return p;
    }

    private static boolean matchEnglish(String text, int start, String english) {
        if (!text.startsWith(english, start)) return false;
        if (start > 0 && Character.isLetter(text.charAt(start - 1))) return false;
        int end = start + english.length();
        return end >= text.length() || !Character.isLetter(text.charAt(end));
    }

    /** Convert wiki-inspired descriptions to Chinese, protecting original /warp commands. */
    public static String localize(String source) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < source.length();) {
            if (commandAt(source, i)) {
                int end = commandEnd(source, i);
                result.append(source, i, end);
                i = end;
                continue;
            }
            Term matched = null;
            for (Term term : ENGLISH_TO_CHINESE) {
                if (matchEnglish(source, i, term.english())) {
                    matched = term;
                    break;
                }
            }
            if (matched != null) {
                result.append(matched.chinese());
                i += matched.english().length();
                continue;
            }
            int cp = source.codePointAt(i);
            result.appendCodePoint(cp);
            i += Character.charCount(cp);
        }
        String localized = result.toString();
        // Convert Roman-number tiers in prose (not /warp commands) to Arabic numerals.
        String[] romans = {"XXII", "XII", "VIII", "VII", "VI", "IV", "III", "II", "V", "I"};
        String[] digits = {"22", "12", "8", "7", "6", "4", "3", "2", "5", "1"};
        for (int i = 0; i < romans.length; i++) {
            localized = localized.replaceAll("(?<![A-Za-z0-9_])" + romans[i]
                    + "(?![A-Za-z0-9_])", digits[i]);
        }
        // Make tier requirements natural Chinese: 山之心达到 2 级后 / 山之心 2 级。
        String hotm = translationFor("Heart of the Mountain");
        if (hotm != null && !hotm.isEmpty()) {
            String prefix = Pattern.quote(hotm);
            localized = localized.replaceAll("(" + prefix + "\\s*达到\\s*)([0-9]+)(\\s*后)", "$1$2 级$3")
                    .replaceAll("(" + prefix + "\\s*)([0-9]+)(\\s*[；，。])", "$1$2 级$3");
            localized = localized.replaceAll("级\\s+后", "级后");
        }
        return localized;
    }

    /** Split Chinese text into exact-match hover spans. Commands are non-interactive. */
    public static List<Segment> segments(String source) {
        List<Segment> result = new ArrayList<>();
        StringBuilder plain = new StringBuilder();
        for (int i = 0; i < source.length();) {
            if (commandAt(source, i)) {
                flush(result, plain);
                int end = commandEnd(source, i);
                result.add(new Segment(source.substring(i, end), null));
                i = end;
                continue;
            }
            Term term = null;
            for (Term candidate : CHINESE_TO_ENGLISH) {
                if (source.startsWith(candidate.chinese(), i)) {
                    term = candidate;
                    break;
                }
            }
            if (term != null) {
                flush(result, plain);
                result.add(new Segment(term.chinese(), term.english()));
                i += term.chinese().length();
            } else {
                int cp = source.codePointAt(i);
                plain.appendCodePoint(cp);
                i += Character.charCount(cp);
            }
        }
        flush(result, plain);
        return List.copyOf(result);
    }

    private static void flush(List<Segment> result, StringBuilder plain) {
        if (!plain.isEmpty()) {
            result.add(new Segment(plain.toString(), null));
            plain.setLength(0);
        }
    }

    public static String englishForChinese(String text) {
        for (Term t : CHINESE_TO_ENGLISH) if (t.chinese().equals(text)) return t.english();
        return null;
    }

    private ChineseTerminology() {}
}
