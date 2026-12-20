package io.aster.skywarp;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A curated Chinese summary for each destination, with its own verified wiki page.
 * Source: hypixelskyblock.minecraft.wiki. Text is paraphrased, not copied.
 * The community wiki and Hypixel rules can change; check the linked page for updates.
 */
public final class DestinationGuides {
    public record Guide(String pagePath, String method, String obtaining, String requirements) {
        public String wikiUrl() { return "https://hypixelskyblock.minecraft.wiki/w/" + pagePath; }
    }

    private static final Map<String, Guide> GUIDES;
    static {
        Map<String, Guide> m = new LinkedHashMap<>();
        m.put("home", new Guide("Private_Island", "无需卷轴",
                "私人岛屿是创建 SkyBlock 档案后的初始区域，通常可直接通过 /warp home 返回。",
                "不需要传送卷轴；前提是已创建并进入自己的 SkyBlock 档案。"));
        m.put("hub", new Guide("Hub", "无需卷轴",
                "主城是离开私人岛屿后抵达的基础公共岛屿。通过私人岛屿入口传送门前往，无需购买卷轴。",
                "首次进入主城后使用基础传送；服务器仍可能限制某些游戏模式。"));
        m.put("dungeon_hub", new Guide("Dungeon_Hub", "访问解锁",
                "从主城的 Dungeon Hub 入口传送门进入地下城枢纽，无需另外合成传送卷轴。",
                "必须先亲自通过主城入口的传送门；只看见入口并不会自动解锁该快速传送。"));
        m.put("elizabeth", new Guide("Elizabeth", "无需卷轴",
                "前往主城社区中心（Community Center）的 Elizabeth。此传送点不是通过消耗卷轴取得。",
                "Elizabeth 的部分功能要求 SkyBlock 等级 3；传送能否使用以游戏内菜单状态为准。"));
        m.put("trade_center", new Guide("Trade_Center", "无需卷轴",
                "交易中心位于主城的 Combat Settlement。可前往 Liz、Richard、Zarina 所在区域，不需要专用旅行卷轴。",
                "部分交易功能只在 Diaz 当选时开放；不代表该地点的所有服务始终可用。"));
        m.put("taylor", new Guide("Taylor", "无需卷轴",
                "主城的 Taylor 经营装扮商店。该快捷地点没有独立的旅行卷轴获得方式。",
                "可到主城寻找 Taylor；装扮商品可能需要 SkyBlock Gems。"));
        m.put("museum", new Guide("Travel_Scroll_to_Museum", "博物馆里程碑奖励",
                "向博物馆捐赠物品，使对应的 SkyBlock XP 达到 500，领取博物馆里程碑 5 奖励，即可首次获得该旅行卷轴。获得过后，可在 Rusty 处花费 1,000,000 金币重复购买。",
                "需要达到 Museum Milestone 5（累计 500 SkyBlock XP）；使用卷轴后解锁 /warp museum。"));
        m.put("castle", new Guide("Travel_Scroll_to_Hub_Castle", "NPC 商店购买",
                "从主城的 Lonely Philosopher（孤独哲学家）处支付 150,000 金币，即可购买前往主城城堡遗迹的史诗旅行卷轴。",
                "史诗品质，使用前需要 MVP+ 或更高游戏等级；使用后解锁 /warp castle。"));
        m.put("wizard", new Guide("Travel_Scroll_to_the_Wizard_Tower", "NPC 商店购买",
                "前往主城巫师塔，在 Grumblefoot 的商店支付 11,111 金币购买稀有旅行卷轴。",
                "无需 MVP+ 的史诗卷轴限制；使用后解锁 /warp wizard。"));
        m.put("rift", new Guide("Travel_Scroll_to_The_Rift", "裂隙商店购买",
                "在裂隙内向 Roger 支付 5,000 Motes 购买。购买后需通过 Inverted Sirius 的末影箱把卷轴带回外部世界，再使用以解锁传送。",
                "需要已经能够进入裂隙并持有足够的 Motes；完成物品转移后才可在外部使用。"));
        m.put("da", new Guide("Travel_Scroll_to_Dark_Auction", "暗黑拍卖竞拍",
                "前往 Dark Auction，参加暗黑拍卖并竞价购买这张卷轴；价格取决于当场的最高有效出价，没有固定的商店售价。",
                "史诗品质，使用卷轴需要 MVP+ 或以上；解锁 /warp da。"));
        m.put("crypts", new Guide("Travel_Scroll_to_Hub_Crypts", "Slayer 配方合成",
                "僵尸 Slayer 达到 IV 后，在配方界面制作：3 个 Revenant Viscera、16 个 Enchanted Ender Pearl、80 个 Enchanted Obsidian。",
                "需要 Zombie Slayer IV 解锁配方；史诗卷轴使用需 MVP+ 或以上。"));
        m.put("carnival", new Guide("Carnival", "活动期间开放",
                "这是由 Foxy 市长的 Chivalrous Carnival 特性开放的活动区域，并非卷轴解锁。活动开启后可在主城参与游乐项目。",
                "必须处于嘉年华开放期间；若活动未开启，/warp carnival 可能不可用。"));
        m.put("barn", new Guide("Travel_Scroll_to_The_Barn", "收集配方合成",
                "马铃薯收集达到 VI 后解锁配方，使用 16 个 Enchanted Ender Pearl、48 个 Enchanted Carrot 和 80 个 Enchanted Potato 合成。",
                "Potato Collection VI；使用卷轴可解锁 /warp barn。"));
        m.put("desert", new Guide("Travel_Scroll_to_Mushroom_Island", "收集配方合成",
                "可可豆收集达到 V 后解锁 Mushroom Island 旅行卷轴配方：16 个 Enchanted Ender Pearl、48 个 Enchanted Cocoa Beans 和 80 个 Enchanted Cactus Green。",
                "Cocoa Beans Collection V；虽然卷轴名称是 Mushroom Island，游戏实际命令是 /warp desert。"));
        m.put("trapper", new Guide("Travel_Scroll_to_the_Trapper%27s_Den", "NPC 商店购买",
                "在 Trapper's Den 与 Talbot 交易，支付 100 Pelts，即可获得相应的稀有旅行卷轴。",
                "需要有 100 Pelts 作为兑换货币；卷轴使用后解锁 /warp trapper。"));
        m.put("glowing", new Guide("Travel_Scroll_to_the_Glowing_Mushroom_Cave", "NPC 材料兑换",
                "在 Glowing Mushroom Cave 找到 Moby，交付 64 个 Full Chum Bucket 和 32 个 Glowing Mushroom，兑换旅行卷轴。",
                "需要事先收集足够的鱼饵桶与发光蘑菇；使用后解锁 /warp glowing。"));
        m.put("garden", new Guide("The_Garden", "无需卷轴",
                "花园是玩家自己的农耕区域。达到开启花园的条件后，按照 Sam 的指引解锁并进入，不需要专用旅行卷轴。",
                "需要达到 SkyBlock Level 5 并完成对应的新手引导；具体以游戏中的花园解锁任务为准。"));
        m.put("park", new Guide("Travel_Scroll_to_The_Park", "Charlie 任务奖励",
                "在 Birch Park 完成 Charlie 提供的任务，可一次性获得通往 The Park 的卷轴。首次领取过后，可在 Rusty 处花 1,000 金币重复购买。",
                "完成 Charlie 的相关任务；使用卷轴后解锁 /warp park。"));
        m.put("jungle", new Guide("Travel_Scroll_to_Jungle_Island", "NPC 商店购买",
                "找到 Joyful Viking（快乐维京人），花费 70,000 金币购买通往 Jungle Island 的史诗旅行卷轴。",
                "史诗品质，使用时需拥有 MVP+ 或更高等级。"));
        m.put("moonglade", new Guide("Moonglade_Marsh", "区域访问解锁",
                "Moonglade Marsh 位于 Galatea，前往该区域主要通过 The Park 的路线和游戏内区域传送。现有卷轴列表没有可确认的 /warp moonglade 专属卷轴条目，因此这里不虚构卷轴获取价格。",
                "Galatea 区域要求 Foraging XII（觅食等级 12）；该命令的实际可用性以服务器为准。"));
        m.put("murkwater", new Guide("Travel_Scroll_to_Murkwater_Loch", "收集配方合成",
                "红树林原木收集达到 I 后，消耗 128 根 Mangrove Log 和 16 个 Enchanted Ender Pearl 合成旅行卷轴。",
                "Mangrove Log Collection I；使用后解锁 /warp murkwater。"));
        m.put("howling", new Guide("Travel_Scroll_to_Howling_Cave", "怪物掉落",
                "击败嚎叫洞穴的狼群之灵，有约 0.025%（约 1/4000）的概率掉落该卷轴。这些掉率可能受 Magic Find 等因素影响。",
                "稀有卷轴，所有玩家均可使用；使用后解锁 /warp howl。"));
        m.put("soul", new Guide("Travel_Scroll_to_Soul_Cave", "怪物掉落",
                "击败灵魂洞穴的嚎叫之灵，有约 0.025%（约 1/4000）的概率掉落该卷轴。这些掉率可能受 Magic Find 等因素影响。",
                "稀有卷轴，所有玩家均可使用；使用后解锁 /warp soul。"));
        m.put("spirit", new Guide("Travel_Scroll_to_Spirit_Cave", "怪物掉落",
                "击败幽灵洞窟的荒野之灵，有约 0.025%（约 1/4000）的概率掉落该卷轴。这些掉率可能受 Magic Find 等因素影响。",
                "稀有卷轴，所有玩家均可使用；使用后解锁 /warp spirit。"));
        m.put("restless", new Guide("Travel_Scroll_to_Restless_Cave", "怪物掉落",
                "击败不安洞穴的恶犬幽魂有约 0.05%，击败不安之灵有约 0.025% 的概率掉落该卷轴。这些掉率可能受 Magic Find 等因素影响。",
                "稀有卷轴，所有玩家均可使用；使用后解锁 /warp restless。"));
        m.put("torrhus", new Guide("Travel_Scroll_to_Torrhus_Canyon", "收集配方合成",
                "Helix Log 收集达到 I 后，用 512 个 Helix Log 和 16 个 Enchanted Ender Pearl 合成通往 Torrhus Canyon 的卷轴。",
                "Helix Log Collection I；使用后解锁 /warp torrhus。"));
        m.put("springs", new Guide("Travel_Scroll_to_Torrhus_Springs", "收集配方合成",
                "Ruby Veilshroom 收集达到 I 后，用 128 个 Ruby Veilshroom 和 16 个 Enchanted Ender Pearl 合成该卷轴。",
                "Ruby Veilshroom Collection I；使用后解锁 /warp springs。"));
        m.put("safari", new Guide("Travel_Scroll_to_Critter_Safari_Entrance", "地区章节奖励",
                "完成 Torrhus Canyon 的第 III 章，首次获得 Critter Safari Entrance 的旅行卷轴。曾获得后，可在 Rusty 花 50,000 金币再次购买。",
                "Torrhus Canyon Chapters III；使用后解锁 /warp safari。"));
        m.put("golemforge", new Guide("Travel_Scroll_to_Golemforge", "地区章节奖励",
                "完成魔像熔炉的第 1 章，可一次性获得通往魔像熔炉的旅行卷轴。曾获得后，可在拉斯蒂处花 10,000 金币再次购买。",
                "魔像熔炉章节第 1 章；使用后解锁 /warp golemforge，也可用 /warp gold 或 /warp golem。"));
        m.put("deep", new Guide("Travel_Scroll_to_Deep_Caverns", "地区章节奖励",
                "完成深层洞穴的第 1 章，即可获得通往深层洞穴的旅行卷轴。",
                "深层洞穴章节第 1 章；使用后解锁 /warp deep。"));
        m.put("mines", new Guide("Travel_Scroll_to_Dwarven_Mines", "委托",
                "通往矮人矿山的旅行卷轴可通过达到委托里程碑 IV 首次获得，该里程碑需要累计完成 250 个委托。一旦领取过该卷轴，就可以用 10,000 金币从 Rusty 处反复购买。",
                "先达到 Mining XII 并完成 Rhys 的前置任务进入矮人矿山，然后完成 250 次委托；消耗卷轴可解锁 /warp mines。"));
        m.put("forge", new Guide("Travel_Scroll_to_the_Dwarven_Forge", "锻造制作",
                "Heart of the Mountain 达到 II 后，在 The Forge 使用 80 个 Titanium、16 个 Enchanted Ender Pearl、48 个 Mithril 及 25,000 金币锻造卷轴；耗时 5 小时。",
                "Heart of the Mountain II；锻造完成并使用卷轴可解锁 /warp forge。"));
        m.put("basecamp", new Guide("Travel_Scroll_to_the_Dwarven_Base_Camp", "锻造制作",
                "Heart of the Mountain 达到 VII 后，在 The Forge 用 1 个 Flawless Onyx Gemstone、16 个 Enchanted Ender Pearl 和 500,000 金币锻造卷轴；耗时 10 小时。",
                "Heart of the Mountain VII；进入 Base Camp 还需按照 Dulin 的指引完成对应前置任务。"));
        m.put("hollows", new Guide("Crystal_Hollows", "自动解锁（无可获取卷轴）",
                "Wiki 的不可获得卷轴列表说明，Crystal Hollows 对应卷轴目前无法作为物品获取，但在玩家解锁该岛屿时会自动应用传送资格。",
                "进入水晶洞穴需要 Heart of the Mountain IV，并按服务器规则办理通行。"));
        m.put("nucleus", new Guide("Travel_Scroll_to_the_Crystal_Nucleus", "委托奖励 · Rusty 补购",
                "累计完成 750 次委托，达到委托里程碑 VI，可以首次获得这张旅行卷轴。领取后可从 Rusty 花费 100,000 金币重复购买。",
                "Commission Milestone VI；使用卷轴后解锁 /warp nucleus；前往水晶洞穴仍需满足地区准入条件。"));
        m.put("spider", new Guide("Travel_Scroll_to_Spider%27s_Den", "收集配方合成",
                "砂砾收集达到 VIII 后，使用 16 个 Enchanted Ender Pearl 和 128 个 Enchanted Flint 合成卷轴。",
                "Gravel Collection VIII；使用后解锁 /warp spider。"));
        m.put("mound", new Guide("Travel_Scroll_to_Spider%27s_Den_Top_of_Nest", "怪物掉落",
                "击败 Spider Mound 的 Broodmother 有几率取得通往巢穴顶部的卷轴。卷轴独立页面列出的基础掉落率为 25%；请以该页面的最新资料为准。",
                "史诗品质，使用需 MVP+ 或以上；解锁 /warp top。"));
        m.put("arachne", new Guide("Travel_Scroll_to_Arachne%27s_Sanctuary", "NPC 商店兑换",
                "前往 Spider's Den 找到 Spider Tamer，支付 5,000 Spider Essence，兑换史诗旅行卷轴。",
                "史诗品质，使用需 MVP+ 或以上；解锁 /warp arachne。"));
        m.put("end", new Guide("Travel_Scroll_to_the_End", "收集配方合成",
                "末地石收集达到 VIII 后，使用 16 个 Enchanted Ender Pearl、48 个 Enchanted Obsidian 和 80 个 Enchanted End Stone 合成卷轴。",
                "End Stone Collection VIII；使用后解锁 /warp end。"));
        m.put("dragons", new Guide("Travel_Scroll_to_Dragon%27s_Nest", "Boss 掉落",
                "击败 Unstable Dragon 时，该卷轴页面列出 35% 的掉落机会，但须对该次战斗贡献至少 250 Dragon Weight 才符合资格。",
                "需满足龙战权重门槛；史诗品质，使用需 MVP+ 或以上。"));
        m.put("void", new Guide("Travel_Scroll_to_the_Void_Sepulture", "Slayer 配方合成",
                "末影人 Slayer 达到 IV 后，使用 3 个 Null Ovoid、16 个 Absolute Ender Pearl 与 80 个 Raw Soulflow 合成卷轴。",
                "Enderman Slayer IV；史诗卷轴使用需 MVP+ 或以上。"));
        m.put("isle", new Guide("Travel_Scroll_to_the_Crimson_Isle", "收集配方合成",
                "荧石粉收集达到 IV 后，用 16 个 Enchanted Ender Pearl 和 128 个 Enchanted Glowstone Dust 合成卷轴。",
                "Glowstone Dust Collection IV；使用后解锁 /warp isle。"));
        m.put("smold", new Guide("Travel_Scroll_to_the_Smoldering_Tomb", "Slayer 配方合成",
                "烈焰人 Slayer 达到 IV 后，用 1 个 Inferno Vertex、4 个 Gold Magmafish、8 个 Enchanted Blaze Rod 和 12 个 Molten Powder 合成卷轴。",
                "Blaze Slayer IV；史诗品质，使用需 MVP+ 或以上。"));
        m.put("kuudra", new Guide("Dusty_Travel_Scroll_to_the_Kuudra_Skull", "Kuudra 战斗奖励",
                "在 Kuudra Boss 战的奖励中，有几率获得 Dusty Travel Scroll to the Kuudra Skull。Wiki 目前没有可靠的固定掉率，因此不填写具体百分比。",
                "需能够参加 Kuudra 战斗；史诗卷轴使用需 MVP+ 或以上。"));
        m.put("wasteland", new Guide("The_Wasteland", "当前不可获取",
                "Wiki 的 Unobtainable Scrolls 列表标记了 Wasteland 旅行卷轴目前不可正常取得；Bingo 玩家可能因特殊规则自动解锁。",
                "普通模式暂不可正常获取对应卷轴；该区域在 Crimson Isle，要求 Combat XXII。"));
        m.put("scarleton", new Guide("Scarleton", "当前不可获取",
                "Wiki 的 Unobtainable Scrolls 列表列有 Scarleton 卷轴，但未提供正常可复现的获取方法。",
                "不可把未开放的卷轴标记成商店可购买；Scarleton 区域要求 Combat XXII。"));
        m.put("dragontail", new Guide("Dragontail", "当前不可获取",
                "Wiki 的 Unobtainable Scrolls 列表包含 Dragontail 卷轴，当前未列出常规获取渠道。",
                "普通玩法中应保持“不可用”标记；该地区需要 Combat XXII。"));
        m.put("bayou", new Guide("Travel_Scroll_to_the_Bayou", "章节奖励 · Rusty 补购",
                "完成 Backwater Bayou 的第 II 章，可首次领取旅行卷轴。首次获得后，可向 Rusty 花费 25,000 金币再次购买。",
                "Backwater Bayou Chapter II；卷轴使用后解锁 /warp bayou。"));
        m.put("lotus", new Guide("Travel_Scroll_to_the_Lotus_Atoll", "章节奖励 · Rusty 补购",
                "完成 Lotus Atoll 的第 II 章，可首次领取卷轴；获得过后可从 Rusty 处花费 50,000 金币反复购买。",
                "Lotus Atoll Chapter II；使用后解锁 /warp lotus。"));
        m.put("jerry", new Guide("Jerry%27s_Workshop", "活动期间开放",
                "Jerry's Workshop 是限时冬季活动岛屿。可从 SkyBlock 菜单、Jerry 或村庄活动入口前往，不需要消耗专用卷轴。",
                "仅在冬季活动开放窗口可以进入，具体时间依服务器活动安排。"));
        for (Destination d : DestinationCatalog.ALL) {
            if (!m.containsKey(d.id())) throw new IllegalStateException("Missing guide for " + d.id());
        }
        if (m.size() != DestinationCatalog.ALL.size())
            throw new IllegalStateException("Guide count mismatch: " + m.size());
        GUIDES = Map.copyOf(m);
    }

    private DestinationGuides() {}
    public static Guide get(Destination d) { return get(d.id()); }
    public static Guide get(String id) {
        Guide guide = GUIDES.get(id);
        if (guide == null) throw new IllegalArgumentException("Unknown destination " + id);
        return guide;
    }
    public static int size() { return GUIDES.size(); }
}
