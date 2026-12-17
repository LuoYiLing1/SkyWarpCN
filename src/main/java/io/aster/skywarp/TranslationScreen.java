package io.aster.skywarp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** An in-game dictionary editor. Edit originals/translations without touching the JAR. */
public final class TranslationScreen extends Screen {
    private static final int BG = 0xFF0A1720;
    private static final int PANEL = 0xFF102530;
    private static final int CARD = 0xFF18313E;
    private static final int SELECTED = 0xFF29515B;
    private static final int HOVER = 0xFF22404E;
    private static final int GOLD = 0xFFF1C984;
    private static final int WHITE = 0xFFF3F6F3;
    private static final int MUTED = 0xFFA3B8BE;
    private static final int TEAL = 0xFF7BD6CB;
    private static final int LINE = 0xFF365362;
    private static final int ROW_H = 26;

    private final Screen parent;
    private EditBox searchBox;
    private EditBox englishBox;
    private EditBox chineseBox;
    private String searchText = "";
    private String selectedEnglish;
    private String notice = "点击词条编辑，保存后立即应用到获取说明";
    private int noticeColor = MUTED;
    private boolean addingNew;
    private int offset;
    private int px, py, pw, ph, listTop, listBottom, inputY, buttonY;
    private boolean compactButtons;

    public TranslationScreen(Screen parent) {
        super(Component.literal("SkyWarp CN | 翻译管理"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        pw = Math.min(940, Math.max(260, width - 18));
        ph = Math.min(620, Math.max(245, height - 18));
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        compactButtons = pw < 570;
        int editTop = py + ph - (compactButtons ? 113 : 96);
        inputY = editTop + 19;
        buttonY = py + ph - (compactButtons ? 51 : 37);
        listTop = py + 111;
        listBottom = Math.max(listTop + ROW_H, editTop - 8);
        int left = px + 18;
        int inner = pw - 36;
        int half = (inner - 8) / 2;

        searchBox = new EditBox(font, left, py + 61, Math.max(80, Math.min(300, inner)), 19,
                Component.literal("搜索英文原文或中文翻译"));
        searchBox.setMaxLength(100);
        searchBox.setValue(searchText);
        searchBox.setResponder(value -> {
            searchText = value;
            offset = 0;
        });
        searchBox.setHint(Component.literal("搜索原文 / 译名"));
        this.addRenderableWidget(searchBox);

        englishBox = new EditBox(font, left, inputY, half, 20, Component.literal("英文原文"));
        englishBox.setMaxLength(120);
        englishBox.setHint(Component.literal("例如 Heart of the Mountain"));
        this.addRenderableWidget(englishBox);

        chineseBox = new EditBox(font, left + half + 8, inputY, half, 20, Component.literal("中文译名"));
        chineseBox.setMaxLength(120);
        chineseBox.setHint(Component.literal("例如 山之心"));
        this.addRenderableWidget(chineseBox);

        if (selectedEnglish == null) {
            List<String> rows = matchingTerms();
            if (!rows.isEmpty()) selectedEnglish = rows.get(0);
        }
        selectTerm(selectedEnglish);
    }

    private List<String> matchingTerms() {
        Map<String, String> terms = ChineseTerminology.effective();
        String query = searchText.strip().toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (Map.Entry<String, String> term : terms.entrySet()) {
            if (query.isEmpty() || term.getKey().toLowerCase(Locale.ROOT).contains(query)
                    || term.getValue().toLowerCase(Locale.ROOT).contains(query)) {
                result.add(term.getKey());
            }
        }
        result.sort(String.CASE_INSENSITIVE_ORDER);
        return result;
    }

    private void selectTerm(String english) {
        addingNew = false;
        selectedEnglish = english;
        if (english == null) {
            englishBox.setValue("");
            chineseBox.setValue("");
        } else {
            englishBox.setValue(english);
            chineseBox.setValue(ChineseTerminology.translationFor(english));
        }
        englishBox.setEditable(false);
    }

    private void newTerm() {
        addingNew = true;
        selectedEnglish = null;
        englishBox.setEditable(true);
        englishBox.setValue("");
        chineseBox.setValue("");
        info("新词条：填写英文原文和中文译名，然后点击保存", GOLD);
        this.setFocused(englishBox);
    }

    private void saveTerm() {
        String english = addingNew ? englishBox.getValue().strip() : selectedEnglish;
        String chinese = chineseBox.getValue().strip();
        if (english == null || english.isEmpty() || chinese.isEmpty()) {
            info("请先填写英文原文和中文译名。", GOLD);
            return;
        }
        if (addingNew && ChineseTerminology.effective().containsKey(english)) {
            info("该原文已存在，请在词条列表选择它进行修改。", GOLD);
            return;
        }
        if (!ChineseTerminology.setTranslation(english, chinese)) {
            info("原文或译名无效；不支持修改 /warp 指令。", GOLD);
            return;
        }
        boolean saved = TranslationConfig.save();
        selectTerm(english);
        info(saved ? "已保存，自定义译名立即生效。" : "修改已临时生效，但写入配置失败；请检查目录权限。",
                saved ? TEAL : GOLD);
    }

    private void resetTerm() {
        if (selectedEnglish == null) {
            info("请选择需要恢复的词条。", GOLD);
            return;
        }
        String english = selectedEnglish;
        boolean builtin = ChineseTerminology.defaults().containsKey(english);
        ChineseTerminology.resetTranslation(english);
        boolean saved = TranslationConfig.save();
        if (builtin) selectTerm(english);
        else selectTerm(null);
        info(saved ? (builtin ? "已恢复该词条的默认中文译名。" : "已删除新增的自定义词条。") : "已修改但保存到磁盘失败。",
                saved ? TEAL : GOLD);
    }

    private void deleteTerm() {
        if (selectedEnglish == null) {
            info("请先选择词条。", GOLD);
            return;
        }
        if (!ChineseTerminology.hasCustom(selectedEnglish)) {
            info("内置词条不能删除；可修改译名，或用「恢复默认」。", GOLD);
            return;
        }
        resetTerm();
    }

    private void info(String value, int color) {
        notice = value;
        noticeColor = color;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xC8000B12);
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, LINE);
        g.fill(px, py, px + pw, py + ph, BG);
        g.fill(px, py, px + pw, py + 53, PANEL);
        g.fill(px, py, px + 5, py + 53, TEAL);
        text(g, "SKYWARP / 翻译管理", px + 18, py + 12, WHITE);
        text(g, "英文原文 → 自定义中文译名；/warp 指令始终保持不变", px + 18, py + 31, MUTED);
        g.fill(px + 18, py + 53, px + pw - 18, py + 54, LINE);

        int w = pw - 36;
        int half = (w - 8) / 2;
        int left = px + 18;
        List<String> rows = matchingTerms();
        text(g, trim("词条：" + rows.size() + " 项（鼠标滚轮浏览）", Math.max(25, pw - 365)),
                left + Math.min(313, w / 2), py + 67, MUTED);
        text(g, "原文 / ENGLISH", left + 7, py + 91, TEAL);
        text(g, "翻译 / 中文", left + half + 15, py + 91, TEAL);
        g.fill(left, py + 106, left + w, py + 107, LINE);
        g.fill(left, listTop, left + w, listBottom, PANEL);
        int shown = visibleRows();
        offset = clamp(offset, 0, Math.max(0, rows.size() - shown));
        g.enableScissor(left, listTop, left + w, listBottom);
        for (int i = offset; i < rows.size() && i < offset + shown; i++) {
            int y = listTop + (i - offset) * ROW_H;
            if (y + ROW_H > listBottom) break;
            String english = rows.get(i);
            String chinese = ChineseTerminology.translationFor(english);
            boolean selected = !addingNew && english.equals(selectedEnglish);
            boolean hover = hit(mx, my, left + 3, y, w - 6, ROW_H);
            g.fill(left + 3, y + 2, left + w - 3, y + ROW_H - 2,
                    selected ? SELECTED : hover ? HOVER : CARD);
            if (selected) g.fill(left + 3, y + 3, left + 6, y + ROW_H - 3, GOLD);
            text(g, trim(english, half - 22), left + 11, y + 9, WHITE);
            text(g, trim(chinese, half - 40), left + half + 16, y + 9,
                    ChineseTerminology.hasCustom(english) ? GOLD : MUTED);
            if (ChineseTerminology.hasCustom(english))
                g.fill(left + w - 8, y + 6, left + w - 5, y + ROW_H - 6, GOLD);
        }
        g.disableScissor();
        if (rows.size() > shown && listBottom > listTop + 5) {
            int barX = left + w - 2;
            int track = listBottom - listTop;
            g.fill(barX, listTop, barX + 2, listBottom, LINE);
            int thumb = Math.max(10, shown * track / Math.max(1, rows.size()));
            int top = listTop + (track - thumb) * offset / Math.max(1, rows.size() - shown);
            g.fill(barX, top, barX + 2, top + thumb, TEAL);
        }

        int editTop = inputY - 19;
        g.fill(left, editTop - 5, left + w, editTop - 4, LINE);
        text(g, addingNew ? "英文原文（新增）" : "英文原文（内置/已有词条不修改原文）", left, editTop, MUTED);
        text(g, "中文翻译（可修改）", left + half + 8, editTop, TEAL);
        text(g, trim(notice, w - 4), left, buttonY - 15, noticeColor);
        for (int i = 0; i < 5; i++) {
            ButtonRect r = button(i);
            String name = switch (i) {
                case 0 -> "新增词条";
                case 1 -> "保存译名";
                case 2 -> "恢复默认";
                case 3 -> "删除自定义";
                default -> "返回";
            };
            int color = i == 1 ? TEAL : i == 4 ? WHITE : i == 3 ? GOLD : MUTED;
            drawButton(g, r, name, color, r.contains(mx, my));
        }
        super.extractRenderState(g, mx, my, delta);
    }

    private record ButtonRect(int x, int y, int w, int h) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private ButtonRect button(int index) {
        int left = px + 18;
        int w = pw - 36;
        if (compactButtons) {
            int firstRowW = (w - 2 * 5) / 3;
            if (index < 3) return new ButtonRect(left + index * (firstRowW + 5), buttonY,
                    firstRowW, 19);
            int secondW = (w - 5) / 2;
            return new ButtonRect(left + (index - 3) * (secondW + 5), buttonY + 22, secondW, 19);
        }
        int buttonW = (w - 4 * 7) / 5;
        return new ButtonRect(left + index * (buttonW + 7), buttonY, buttonW, 24);
    }

    private int visibleRows() {
        return Math.max(1, (listBottom - listTop) / ROW_H);
    }

    private void drawButton(GuiGraphicsExtractor g, ButtonRect r, String caption, int color, boolean hovered) {
        g.fill(r.x, r.y, r.x + r.w, r.y + r.h, hovered ? HOVER : CARD);
        g.fill(r.x, r.y + r.h - 1, r.x + r.w, r.y + r.h, color);
        String title = trim(caption, r.w - 8);
        text(g, title, r.x + (r.w - font.width(title)) / 2, r.y + (r.h - 8) / 2, color);
    }

    private String trim(String value, int maxW) {
        if (value == null) return "";
        if (font.width(value) <= maxW) return value;
        StringBuilder out = new StringBuilder();
        for (int cp : value.codePoints().toArray()) {
            String next = out.toString() + new String(Character.toChars(cp)) + "…";
            if (font.width(next) > maxW) break;
            out.appendCodePoint(cp);
        }
        return out + "…";
    }

    private void text(GuiGraphicsExtractor g, String label, int x, int y, int color) {
        g.text(font, label, x, y, color, false);
    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(high, value));
    }

    private static boolean hit(double x, double y, int bx, int by, int bw, int bh) {
        return bw > 0 && bh > 0 && x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        for (int i = 0; i < 5; i++) {
            if (button(i).contains(mx, my)) {
                switch (i) {
                    case 0 -> newTerm();
                    case 1 -> saveTerm();
                    case 2 -> resetTerm();
                    case 3 -> deleteTerm();
                    case 4 -> onClose();
                    default -> { }
                }
                return true;
            }
        }
        int left = px + 18;
        if (hit(mx, my, left, listTop, pw - 36, listBottom - listTop)
                && my < listTop + visibleRows() * ROW_H) {
            int row = offset + (int) ((my - listTop) / ROW_H);
            List<String> matches = matchingTerms();
            if (row >= 0 && row < matches.size()) {
                selectTerm(matches.get(row));
                info("编辑中文译名后点击「保存译名」。", MUTED);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (hit(x, y, px + 18, listTop, pw - 36, listBottom - listTop)) {
            int change = scrollY > 0 ? -2 : scrollY < 0 ? 2 : 0;
            offset = clamp(offset + change, 0, Math.max(0, matchingTerms().size() - visibleRows()));
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }
}
