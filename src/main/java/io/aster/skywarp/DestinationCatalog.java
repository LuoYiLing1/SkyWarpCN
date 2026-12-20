package io.aster.skywarp;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

import static io.aster.skywarp.Destination.Region.*;

/**
 * Destinations and requirements are transcribed/summarized from the Hypixel SkyBlock Wiki's
 * Fast Travel and Travel Scrolls pages (checked 2026-12-20).
 * Officially available destinations can change when SkyBlock is updated.
 */
public final class DestinationCatalog {
    private DestinationCatalog() {}

    private static Destination d(String id, String zh, String en, Destination.Region r, String command,
                                 String source, String requirement, boolean epic) {
        return new Destination(id, zh, en, r, command, source, requirement, epic, false, false);
    }
    private static Destination free(String id, String zh, String en, Destination.Region r,
                                    String command, String requirement, boolean always) {
        return new Destination(id, zh, en, r, command, "无需传送卷轴", requirement, false, false, always);
    }
    private static Destination notYet(String id, String zh, String en, Destination.Region r, String command) {
        return new Destination(id, zh, en, r, command, "当前无法正常获取", "卷轴目前不可获取；等待 Hypixel 更新或特殊活动。", true, true, false);
    }

    public static final List<Destination> ALL = List.of(
        free("home", "私人岛屿", "Private Island", HUB, "warp home", "进入自己的 SkyBlock 岛屿；通常无需额外条件。", true),
        free("hub", "主城村庄", "Hub Village", HUB, "warp hub", "SkyBlock 基础传送点。", true),
        free("dungeon_hub", "地下城枢纽", "Dungeon Hub", HUB, "warp dungeon_hub", "可前往 Dungeon Hub；无需传送卷轴。", true),
        free("elizabeth", "伊丽莎白", "Elizabeth", HUB, "warp elizabeth", "主城免费传送点；受服务器开放情况影响。", true),
        free("trade_center", "交易中心", "Trade Center", HUB, "warp stonks", "主城免费传送点；受服务器开放情况影响。", true),
        free("taylor", "泰勒商店", "Taylor's Shop", HUB, "warp taylor", "主城免费传送点；受服务器开放情况影响。", true),
        d("museum", "博物馆", "Museum", HUB, "warp museum", "博物馆里程碑 5", "博物馆里程碑达到 5（累计 500 SkyBlock XP），获得/使用传送卷轴。", false),
        d("castle", "主城城堡遗迹", "Hub Castle / Ruins", HUB, "warp castle", "Lonely Philosopher（孤独哲学家）", "花费 150,000 Coins 购买并使用史诗卷轴；需要 MVP+ 或以上。", true),
        d("wizard", "巫师塔", "Wizard Tower", HUB, "warp wizard", "Grumblefoot 商人", "花费 11,111 Coins 购买并使用稀有卷轴。", false),
        d("rift", "裂隙维度", "The Rift", HUB, "warp rift", "Roger 商人", "支付 5,000 Motes 购买卷轴；还须满足裂隙的进入要求。", false),
        d("da", "暗黑拍卖", "Dark Auction", HUB, "warp da", "Sirius（西里乌斯）", "在暗黑拍卖中成为最高出价者获得史诗卷轴；需要 MVP+ 或以上。", true),
        d("crypts", "主城墓穴", "Hub Crypts", HUB, "warp crypts", "合成", "僵尸 Slayer 等级 IV，解锁配方并合成卷轴；需要 MVP+ 或以上。", true),
        free("carnival", "嘉年华", "Carnival", HUB, "warp carnival", "仅在嘉年华活动期间开放。", false),

        d("barn", "农场谷仓", "The Barn", FARM, "warp barn", "合成", "马铃薯收集等级 VI，解锁配方并合成卷轴。", false),
        d("desert", "沙漠聚居地", "Desert Settlement", FARM, "warp desert", "合成", "可可豆收集等级 V，解锁配方并合成卷轴。", false),
        d("trapper", "猎人小屋", "Trapper's Den", FARM, "warp trapper", "Talbot 商人", "支付 100 Pelts 购买并使用卷轴。", false),
        d("glowing", "发光蘑菇洞", "Glowing Mushroom Cave", FARM, "warp glowing", "Moby 商人", "需要 64 个 Full Chum Bucket、32 个 Glowing Mushroom 换取卷轴。", false),
        free("garden", "花园", "The Garden", FARM, "warp garden", "达到 SkyBlock Level 5；无需传送卷轴。", false),

        d("park", "白桦公园", "Birch Park", FOREST, "warp park", "Charlie 任务奖励", "完成 Charlie 的相关任务，获得并使用卷轴。", false),
        d("jungle", "丛林岛", "Jungle Island", FOREST, "warp jungle", "Joyful Viking 商人", "花费 70,000 Coins 购买史诗卷轴；需要 MVP+ 或以上。", true),
        free("moonglade", "月林沼泽", "Moonglade Marsh / Galatea", FOREST, "warp moonglade", "前往 Galatea / 月林沼泽后可按服务器规则使用传送。", false),
        d("murkwater", "浑水湖", "Murkwater Loch", FOREST, "warp murkwater", "合成", "红树林原木收集等级 I（Mangrove Log I），解锁并合成卷轴。", false),
        d("howling", "嚎叫洞穴", "Howling Cave", FOREST, "warp howl", "Pack Spirit 掉落", "0.025%（1/4000）概率掉落卷轴。", false),
        d("soul", "灵魂洞穴", "Soul Cave", FOREST, "warp soul", "Howling Spirit 掉落", "0.025%（1/4000）概率掉落卷轴。", false),
        d("spirit", "幽灵洞窟", "Spirit Cave", FOREST, "warp spirit", "Wild Spirit 掉落", "0.025%（1/4000）概率掉落卷轴。", false),
        d("restless", "不安洞穴", "Restless Cave", FOREST, "warp restless", "Poochtergeist / Restless Spirit 掉落", "0.05% / 0.025% 概率掉落卷轴。", false),
        d("torrhus", "托鲁斯峡谷", "Torrhus Canyon", FOREST, "warp torrhus", "合成", "Helix Log 收集等级 I，解锁并合成卷轴。", false),
        d("springs", "托鲁斯温泉", "Torrhus Springs", FOREST, "warp springs", "合成", "Ruby Veilshroom 收集等级 I，解锁并合成卷轴。", false),
        d("safari", "小动物游猎入口", "Critter Safari Entrance", FOREST, "warp safari", "托鲁斯峡谷章节", "完成 Torrhus Canyon Chapters 第 3 章获得卷轴。", false),

        d("golemforge", "魔像熔炉", "Golemforge", MINE, "warp golemforge", "魔像熔炉章节", "完成 Golemforge Chapters 第 1 章获得卷轴；已解锁后可在 Rusty 处以 10,000 金币重复购买。", false),
        d("deep", "深层洞穴", "Deep Caverns", MINE, "warp deep", "深层洞穴章节", "完成 Deep Caverns Chapters 第 1 章获得卷轴。", false),
        d("mines", "矮人矿山", "Dwarven Mines", MINE, "warp mines", "委托里程碑 IV", "累计完成 250 次委托（Commission Milestone IV），领取卷轴奖励。", false),
        d("forge", "矮人锻造厂", "The Forge", MINE, "warp forge", "锻造", "锻造卷轴：80 Titanium、16 Enchanted Ender Pearl、48 Mithril、25,000 Coins。", false),
        d("basecamp", "矮人营地", "Dwarven Base Camp", MINE, "warp basecamp", "锻造", "锻造卷轴：1 Flawless Onyx、16 Enchanted Ender Pearl、500,000 Coins。", false),
        free("hollows", "水晶洞穴入口", "Crystal Hollows Entrance", MINE, "warp hollows", "首次访问水晶洞穴后自动解锁；可能需要通行资格（Hollows Pass）。", false),
        d("nucleus", "水晶核心", "Crystal Nucleus", MINE, "warp nucleus", "委托里程碑 VI", "累计完成 750 次委托（Milestone VI），获得卷轴；通常还需 Hollows Pass。", false),

        d("spider", "蜘蛛巢穴", "Spider's Den", SPIDER, "warp spider", "合成", "砂砾收集等级 VIII，解锁并合成卷轴。", false),
        d("mound", "蜘蛛山丘", "Spider Mound", SPIDER, "warp top", "Broodmother 等蜘蛛掉落", "击败蜘蛛获得史诗卷轴（Broodmother 约 0.03%，其他蜘蛛约 0.02%）；需要 MVP+。", true),
        d("arachne", "阿拉克涅圣所", "Arachne's Sanctuary", SPIDER, "warp arachne", "Spider Tamer 商人", "支付 5,000 Spider Essence 获得史诗卷轴；需要 MVP+ 或以上。", true),

        d("end", "末地入口", "The End", END, "warp end", "合成", "末地石收集等级 VIII，解锁并合成卷轴。", false),
        d("dragons", "龙巢", "Dragon's Nest", END, "warp dragons", "Unstable Dragon 掉落", "击败不稳定巨龙有 35% 概率获得史诗卷轴，至少需要 250 Dragon Weight；需要 MVP+。", true),
        d("void", "虚空墓穴", "Void Sepulture", END, "warp void", "合成", "末影人 Slayer 等级 IV，解锁并合成史诗卷轴；需要 MVP+。", true),

        d("isle", "猩红群岛", "Crimson Isle", NETHER, "warp isle", "合成", "荧石粉收集等级 IV，解锁并合成卷轴。", false),
        d("smold", "余烬之墓", "Smoldering Tomb", NETHER, "warp smold", "合成", "烈焰人 Slayer 等级 IV，解锁并合成史诗卷轴；需要 MVP+。", true),
        d("kuudra", "被遗忘的骷髅", "Forgotten Skull", NETHER, "warp kuudra", "Kuudra 战利品", "从 Kuudra 战斗中获取 Dusty Travel Scroll；需要 MVP+。", true),
        notYet("wasteland", "荒野", "The Wasteland", NETHER, "warp wasteland"),
        notYet("scarleton", "绯红镇", "Scarleton", NETHER, "warp scarleton"),
        notYet("dragontail", "龙尾城", "Dragontail", NETHER, "warp dragontail"),

        d("bayou", "回水沼泽", "Backwater Bayou", FISH, "warp bayou", "Backwater Bayou 章节", "完成 Backwater Bayou Chapters 第 2 章获得卷轴。", false),
        d("lotus", "莲花环礁", "Lotus Atoll", FISH, "warp lotus", "Lotus Atoll 章节", "完成 Lotus Atoll Chapters 第 2 章获得卷轴。", false),

        free("jerry", "杰瑞冬日工坊", "Jerry's Workshop", EVENT, "warp jerry", "仅在冬季活动开放（Winter）；会受活动时间和服务器状态限制。", false)
    );

    public static final Map<String, Destination> BY_ID;
    static {
        Map<String, Destination> map = new LinkedHashMap<>();
        for (Destination dest : ALL) {
            if (map.put(dest.id(), dest) != null) throw new IllegalStateException("Duplicate ID: " + dest.id());
        }
        BY_ID = Map.copyOf(map);
    }
}
