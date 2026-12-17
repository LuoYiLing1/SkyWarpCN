package io.aster.skywarp;

/** One fast-travel destination. The availability field deliberately is not hardcoded here. */
public record Destination(
        String id,
        String zh,
        String en,
        Region region,
        String command,
        String source,
        String requirement,
        boolean epic,
        boolean unobtainable,
        boolean defaultAvailable
) {
    public enum Region {
        HUB("主城 / 枢纽", "Hub", 0xFF79CFC3),
        FARM("农耕群岛", "Farming", 0xFFDAB777),
        FOREST("森林 / 觅食", "Foraging", 0xFF9FD4A6),
        MINE("矿区 / 水晶", "Mining", 0xFFB2B9E9),
        SPIDER("蜘蛛巢穴", "Spider's Den", 0xFFC69DCD),
        END("末地", "The End", 0xFFBEA4EF),
        NETHER("猩红岛", "Crimson Isle", 0xFFF2A47E),
        FISH("钓鱼群岛", "Fishing", 0xFF8ED1E1),
        EVENT("活动 / 其他", "Events", 0xFFF0C07C);

        public final String zh, en;
        public final int color;
        Region(String zh, String en, int color) {
            this.zh = zh;
            this.en = en;
            this.color = color;
        }
    }
}
