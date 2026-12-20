package io.aster.skywarp;

import java.util.Map;

/** Plain Java test. Can run without an installed Minecraft client. */
public final class EditableTranslationsSmokeTest {
    private EditableTranslationsSmokeTest() {}

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        String original = "Heart of the Mountain 达到 II 后，使用 Titanium 和 Mithril 解锁 /warp forge。";
        check(ChineseTerminology.localize(original).contains("山之心 达到 2 级后"), "default translation");
        check(ChineseTerminology.setTranslation("Heart of the Mountain", "山峰之心"), "edit saved");
        String translated = ChineseTerminology.localize(original);
        check(translated.contains("山峰之心 达到 2 级后"), "new translation used in prose: " + translated);
        check(translated.contains("/warp forge"), "warp command unchanged");
        check(ChineseTerminology.segments(translated).stream()
                .anyMatch(s -> "山峰之心".equals(s.text()) && "Heart of the Mountain".equals(s.english())),
                "hover original");
        check(ChineseTerminology.customOverrides().size() == 1, "only edits saved");
        check(ChineseTerminology.setTranslation("Brand-New Material", "全新材料"), "new key");
        check("全新材料".equals(ChineseTerminology.localize("Brand-New Material")), "new key active");
        check(!ChineseTerminology.setTranslation("/warp forge", "错误指令"), "block command changes");
        ChineseTerminology.replaceOverrides(Map.of("Heart of the Mountain", "山峰之心"));
        check(!ChineseTerminology.effective().containsKey("Brand-New Material"), "removed custom key");
        ChineseTerminology.resetTranslation("Heart of the Mountain");
        check("山之心".equals(ChineseTerminology.translationFor("Heart of the Mountain")), "reset builtin");
        check(DestinationCatalog.ALL.size() == 51, "51 destination entries retained");
        System.out.println("EditableTranslationsSmokeTest PASS");
    }
}
