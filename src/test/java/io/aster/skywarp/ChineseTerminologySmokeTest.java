package io.aster.skywarp;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Standalone offline test. Run this main() with javac; no Fabric libraries needed. */
public final class ChineseTerminologySmokeTest {
    private static final Pattern COMMAND = Pattern.compile("/warp [a-z0-9_]+");
    private static final Pattern LATIN = Pattern.compile("[A-Za-z]{2,}");

    private static void assertContains(String value, String expected) {
        if (!value.contains(expected)) throw new AssertionError("Missing: " + expected);
    }

    private static String commands(String s) {
        Matcher matcher = COMMAND.matcher(s);
        StringBuilder commands = new StringBuilder();
        while (matcher.find()) commands.append(matcher.group()).append('|');
        return commands.toString();
    }

    private static boolean gloss(List<ChineseTerminology.Segment> segments, String cn, String en) {
        for (ChineseTerminology.Segment segment : segments) {
            if (segment.text().equals(cn) && en.equals(segment.english())) return true;
        }
        return false;
    }

    public static void main(String[] args) {
        if (DestinationCatalog.ALL.size() != 51 || DestinationGuides.size() != 51)
            throw new AssertionError("Missing destinations/guides");
        var guide = DestinationGuides.get("forge");
        String obtaining = ChineseTerminology.localize(guide.obtaining());
        String requirements = ChineseTerminology.localize(guide.requirements());
        for (String word : List.of("山之心", "矮人锻造厂", "钛", "附魔末影珍珠", "秘银", "25,000", "5 小时"))
            assertContains(obtaining, word);
        assertContains(requirements, "/warp forge");
        assertContains(requirements, "山之心 2 级");
        for (ChineseTerminology.Segment ignored : ChineseTerminology.segments(obtaining)) {}
        var spans = ChineseTerminology.segments(obtaining);
        if (!gloss(spans, "山之心", "Heart of the Mountain")) throw new AssertionError("HotM hover");
        if (!gloss(spans, "矮人锻造厂", "The Forge")) throw new AssertionError("Forge hover");
        if (!gloss(spans, "钛", "Titanium")) throw new AssertionError("Titanium hover");
        if (!gloss(spans, "附魔末影珍珠", "Enchanted Ender Pearl")) throw new AssertionError("Ender Pearl hover");
        if (!gloss(spans, "秘银", "Mithril")) throw new AssertionError("Mithril hover");

        int total = 0;
        for (Destination d : DestinationCatalog.ALL) {
            DestinationGuides.Guide g = DestinationGuides.get(d);
            for (String original : List.of(g.method(), g.obtaining(), g.requirements())) {
                String translated = ChineseTerminology.localize(original);
                if (!commands(original).equals(commands(translated)))
                    throw new AssertionError("Command changed in " + d.id());
                if (translated.isBlank()) throw new AssertionError("Blank result in " + d.id());
                String withoutCommands = COMMAND.matcher(translated).replaceAll("");
                withoutCommands = withoutCommands.replace("MVP+", "");
                if (LATIN.matcher(withoutCommands).find())
                    throw new AssertionError("Untranslated English in " + d.id() + ": " + withoutCommands);
                total++;
            }
            if (d.en().equals(d.zh())) throw new AssertionError("Missing Chinese place: " + d.id());
            if (!gloss(ChineseTerminology.segments(d.zh()), d.zh(), d.en()))
                throw new AssertionError("Missing place hover " + d.id());
            if (!g.wikiUrl().startsWith("https://hypixelskyblock.minecraft.wiki/w/"))
                throw new AssertionError("Wiki URL changed");
        }
        if (total != 153) throw new AssertionError("Wrong total: " + total);
        System.out.println("PASS: 51 locations, 153 guide fields, unchanged warp commands, translations and term hover.");
    }
}
