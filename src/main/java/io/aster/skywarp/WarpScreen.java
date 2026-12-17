package io.aster.skywarp;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;

import java.util.ArrayList;
import java.util.List;

/**
 * Vanilla-style custom UI; no mixins or dependencies on other mods.
 * 1.0.10: Restore bilingual destination cards and expose an editable translation dictionary.
 */
public final class WarpScreen extends Screen {
    private static final int BG = 0xFF0A1720;
    private static final int PANEL = 0xFF102530;
    private static final int CARD = 0xFF18313E;
    private static final int HOVER = 0xFF22404E;
    private static final int SELECTED = 0xFF29515B;
    private static final int GOLD = 0xFFF1C984;
    private static final int WHITE = 0xFFF3F6F3;
    private static final int MUTED = 0xFFA3B8BE;
    private static final int TEAL = 0xFF7BD6CB;
    private static final int LINE = 0xFF365362;
    private static final int LOCKED = 0xFFE9A47A;

    private static final int CARD_H = 44;
    private static final int CARD_GAP = 6;
    private static final int DROPDOWN_ROW_H = 22;
    private static final int DROPDOWN_MAX_ROWS = 8;
    private static final int CONTROL_Y = 64;
    private static final int CONTROL_H = 20;

    private final WarpState state = SkyWarpClient.state;
    private EditBox search;
    private Destination.Region category = null;
    private boolean favoritesOnly;
    private boolean editMode;
    private boolean detailsOverlay;
    private WarpState.Availability statusFilter;
    private String selectedId = "hub";
    private String searchText = "";
    private int listOffset;
    private boolean dropdownOpen;
    private int dropdownOffset;
    private int detailScroll;
    private int detailMaxScroll;
    private String hoveredEnglish;

    private int px, py, pw, ph, detailW, mainX, mainW, detailX;
    private int listTop, listBottom, footerTop;
    private int sortBtnW, filterX, filterW, categoryBtnX, categoryBtnW, controlSortX;
    private int sortY, filterY;
    private boolean twoRowToolbar;

    public WarpScreen() {
        super(Component.literal("SkyWarp CN | SkyBlock 传送导航"));
    }

    @Override
    protected void init() {
        super.init();
        pw = Math.min(1010, Math.max(250, width - 18));
        ph = Math.min(630, Math.max(260, height - 18));
        px = (width - pw) / 2;
        py = (height - ph) / 2;

        // Every screen width uses the same region dropdown (no hidden sidebar controls).
        detailW = pw >= 900 && ph >= 370 ? 244 : 0;
        mainX = px + 15;
        mainW = pw - 30 - (detailW > 0 ? detailW + 11 : 0);
        detailX = mainX + mainW + 11;

        categoryBtnX = px + 15;
        twoRowToolbar = pw < 520;
        if (twoRowToolbar) {
            categoryBtnW = Math.max(102, (pw - 36) / 2);
            filterW = pw - 36 - categoryBtnW;
            filterX = categoryBtnX + categoryBtnW + 6;
            filterY = py + CONTROL_Y;
            controlSortX = px + 15;
            sortBtnW = Math.max(30, (pw - 38) / 3);
            sortY = py + CONTROL_Y + CONTROL_H + 4;
        } else {
            categoryBtnW = Math.min(142, Math.max(104, (pw - 30) / 5));
            int controlsW = pw - 30;
            filterW = Math.min(112, Math.max(91, controlsW / 6));
            sortBtnW = Math.max(42, (controlsW - categoryBtnW - filterW - 16) / 3);
            controlSortX = categoryBtnX + categoryBtnW + 4;
            filterX = controlSortX + 3 * (sortBtnW + 4);
            filterY = sortY = py + CONTROL_Y;
        }

        listTop = py + (twoRowToolbar ? 116 : 92);
        footerTop = py + ph - 40;
        listBottom = footerTop - 6;

        search = new EditBox(font, px + pw - 194, py + 25, 173, 19,
                Component.literal("搜索传送地点"));
        search.setMaxLength(80);
        search.setValue(searchText);
        search.setResponder(s -> {
            searchText = s;
            listOffset = 0;
        });
        search.setHint(Component.literal("中文地名 / 英文原名 / 指令"));
        this.addRenderableWidget(search);
    }

    private List<Destination> visible() {
        return state.view(category, favoritesOnly, statusFilter, searchText);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        hoveredEnglish = null;
        g.fill(0, 0, width, height, 0xC8000B12);
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFF33505B);
        g.fill(px, py, px + pw, py + ph, BG);
        g.fill(px, py, px + pw, py + 54, PANEL);
        g.fill(px, py, px + 5, py + 54, TEAL);
        g.fill(px + 17, py + 11, px + 35, py + 33, GOLD);
        g.fill(px + 21, py + 16, px + 31, py + 29, BG);
        text(g, "SKYWARP", px + 45, py + 11, WHITE, true);
        text(g, "CN  /  SKYBLOCK TRAVEL", px + 46, py + 25, MUTED, false);
        text(g, "已收录 " + DestinationCatalog.ALL.size() + " 个地点", px + 46, py + 38, TEAL, false);
        text(g, "查找", px + pw - 225, py + 28, MUTED, false);
        g.fill(px + 15, py + 54, px + pw - 15, py + 55, LINE);

        // IMPORTANT: no header hint text at the same y-coordinate as the toolbar.
        // Edit-mode help appears only in the footer, below the destination content.

        renderFilters(g, mouseX, mouseY);

        List<Destination> destinations = visible();
        if (!destinations.isEmpty() && destinations.stream().noneMatch(d -> d.id().equals(selectedId))) {
            selectedId = destinations.get(0).id();
            detailScroll = 0;
        }
        listOffset = clamp(listOffset, 0, Math.max(0, destinations.size() - visibleCount()));
        listOffset -= listOffset % Math.max(1, listColumns());

        if (detailsOverlay && detailW == 0) {
            renderDetails(g, mouseX, mouseY, mainX, mainW, true);
        } else {
            renderList(g, mouseX, mouseY, destinations);
            if (detailW > 0) renderDetails(g, mouseX, mouseY, detailX, detailW, false);
        }
        renderFooter(g, mouseX, mouseY, destinations);
        super.extractRenderState(g, mouseX, mouseY, delta);
        // Dropdown is drawn last: it overlays the list rather than being hidden behind it.
        if (dropdownOpen) {
            // A popup blocks the controls and cards underneath it.
            hoveredEnglish = null;
            renderDropdown(g, mouseX, mouseY);
        }
        // Draw English terms last, outside the scissored body and dropdown.
        renderEnglishTooltip(g, mouseX, mouseY);
    }

    private void renderFilters(GuiGraphicsExtractor g, int mx, int my) {
        drawButton(g, categoryBtnX, py + CONTROL_Y, categoryBtnW, CONTROL_H,
                regionTitle() + (dropdownOpen ? " ▴" : " ▾"), GOLD,
                hit(mx, my, categoryBtnX, py + CONTROL_Y, categoryBtnW, CONTROL_H), dropdownOpen);
        if (!dropdownOpen && category != null
                && hit(mx, my, categoryBtnX, py + CONTROL_Y, categoryBtnW, CONTROL_H))
            hoveredEnglish = category.en;
        for (int i = 0; i < WarpState.SortMode.values().length; i++) {
            WarpState.SortMode mode = WarpState.SortMode.values()[i];
            int x = controlSortX + i * (sortBtnW + 4);
            drawButton(g, x, sortY, sortBtnW, CONTROL_H, mode.label,
                    mode == state.sortMode ? GOLD : MUTED,
                    hit(mx, my, x, sortY, sortBtnW, CONTROL_H), mode == state.sortMode);
        }
        String filterLabel = statusFilter == null ? "所有状态 ▾" : statusFilter.text + " ▾";
        drawButton(g, filterX, filterY, filterW, CONTROL_H, filterLabel,
                statusFilter == null ? MUTED : statusFilter.color,
                hit(mx, my, filterX, filterY, filterW, CONTROL_H), false);
    }

    private String regionTitle() {
        return favoritesOnly ? "★ 我的收藏" : category == null ? "全部区域" : category.zh;
    }

    private int dropdownX() { return categoryBtnX; }
    private int dropdownY() { return py + CONTROL_Y + CONTROL_H + 2; }
    private int dropdownWidth() { return Math.max(categoryBtnW, Math.min(192, pw - 30)); }
    private int dropdownTotal() { return Destination.Region.values().length + 2; }
    private int dropdownRows() {
        return Math.max(1, Math.min(DROPDOWN_MAX_ROWS,
                (py + ph - 10 - dropdownY() - 6) / DROPDOWN_ROW_H));
    }
    private int dropdownHeight() { return dropdownRows() * DROPDOWN_ROW_H + 4; }

    private void renderDropdown(GuiGraphicsExtractor g, int mx, int my) {
        int x = dropdownX(), y = dropdownY(), w = dropdownWidth(), h = dropdownHeight();
        int rows = dropdownRows();
        dropdownOffset = clamp(dropdownOffset, 0, Math.max(0, dropdownTotal() - rows));
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, LINE);
        g.fill(x, y, x + w, y + h, 0xFF081A23);
        g.enableScissor(x, y + 2, x + w, y + h - 2);
        for (int row = 0; row < rows; row++) {
            int index = dropdownOffset + row;
            if (index >= dropdownTotal()) break;
            int ry = y + 2 + row * DROPDOWN_ROW_H;
            boolean chosen = (index == 0 && category == null && !favoritesOnly)
                    || (index == 1 && favoritesOnly)
                    || (index >= 2 && !favoritesOnly && category == Destination.Region.values()[index - 2]);
            boolean hover = hit(mx, my, x + 2, ry, w - 4, DROPDOWN_ROW_H);
            if (hover && index >= 2) hoveredEnglish = Destination.Region.values()[index - 2].en;
            if (chosen || hover) g.fill(x + 2, ry, x + w - 2, ry + DROPDOWN_ROW_H,
                    chosen ? SELECTED : HOVER);
            int color = index >= 2 ? Destination.Region.values()[index - 2].color
                    : index == 1 ? GOLD : TEAL;
            g.fill(x + 5, ry + 6, x + 8, ry + 17, color);
            String name = index == 0 ? "全部区域" : index == 1 ? "★ 我的收藏"
                    : Destination.Region.values()[index - 2].zh;
            text(g, trim(name, w - 43, 1), x + 13, ry + 7, chosen ? WHITE : MUTED, false);
            if (chosen) text(g, "✓", x + w - 16, ry + 7, GOLD, false);
        }
        g.disableScissor();
        // One small indicator communicates that additional regions can be reached via the wheel.
        if (dropdownOffset > 0) text(g, "▴", x + w - 13, y - 2, TEAL, false);
        if (dropdownOffset + rows < dropdownTotal())
            text(g, "▾", x + w - 13, y + h - 12, TEAL, false);
    }

    private boolean handleDropdownClick(double mx, double my) {
        if (hit(mx, my, categoryBtnX, py + CONTROL_Y, categoryBtnW, CONTROL_H)) {
            dropdownOpen = !dropdownOpen;
            return true;
        }
        if (!dropdownOpen) return false;
        if (hit(mx, my, dropdownX(), dropdownY(), dropdownWidth(), dropdownHeight())) {
            int row = ((int) my - dropdownY() - 2) / DROPDOWN_ROW_H;
            int selected = dropdownOffset + row;
            if (row >= 0 && row < dropdownRows() && selected < dropdownTotal()) {
                favoritesOnly = selected == 1;
                category = selected >= 2 ? Destination.Region.values()[selected - 2] : null;
                listOffset = 0;
                detailsOverlay = false;
                detailScroll = 0;
            }
        }
        dropdownOpen = false;
        // Also consume clicks outside the popup, to prevent accidental warps.
        return true;
    }

    private void renderList(GuiGraphicsExtractor g, int mx, int my, List<Destination> destinations) {
        g.fill(mainX, listTop, mainX + mainW, listBottom, PANEL);
        if (destinations.isEmpty()) {
            scaled(g, "没有匹配的传送地点", mainX + 12, listTop + 24, 1.1f, MUTED);
            text(g, "试试清空搜索或状态筛选。", mainX + 13, listTop + 46, MUTED, false);
            return;
        }

        int cols = listColumns();
        int cardW = cardWidth();
        int rows = visibleGridRows();

        g.enableScissor(mainX, listTop, mainX + mainW, listBottom);
        for (int index = listOffset; index < destinations.size() && index < listOffset + rows * cols; index++) {
            int local = index - listOffset;
            int row = local / cols;
            int col = local % cols;
            int x = mainX + 6 + col * (cardW + CARD_GAP);
            int y = listTop + 6 + row * (CARD_H + CARD_GAP);
            if (y + CARD_H > listBottom - 2) break;

            Destination d = destinations.get(index);
            WarpState.Entry entry = state.get(d);
            boolean selected = selectedId.equals(d.id());
            boolean hovered = hit(mx, my, x, y, cardW, CARD_H);
            int bg = selected ? SELECTED : hovered ? HOVER : CARD;
            g.fill(x, y, x + cardW, y + CARD_H, bg);
            g.fill(x, y, x + 3, y + CARD_H, d.region().color);
            if (selected) g.fill(x + 3, y, x + 5, y + CARD_H, GOLD);

            if (entry.favorite) text(g, "★", x + cardW - 14, y + 5, GOLD, false);
            scaled(g, trim(d.zh(), cardW - 24, 1.10f), x + 10, y + 6, 1.10f, WHITE);
            // Keep destination cards bilingual; the configurable dictionary only translates guide prose.
            scaled(g, trim(d.en(), cardW - 20, .78f), x + 10, y + 20, .78f, MUTED);
            text(g, trim("/" + d.command(), cardW - 90, 1), x + 10, y + 34, MUTED, false);
            int actionW = Math.min(72, cardW / 2 - 8);
            int actionX = x + cardW - actionW - 8;
            drawActionChip(g, actionX, y + 30, actionW, 11, entry.availability,
                    hit(mx, my, actionX, y + 30, actionW, 11));
        }
        g.disableScissor();

        if (destinations.size() > visibleCount()) {
            int trackX = mainX + mainW - 3;
            int track = listBottom - listTop - 10;
            g.fill(trackX, listTop + 5, trackX + 2, listBottom - 5, LINE);
            int thumb = Math.max(18, (visibleCount() * track) / destinations.size());
            int scrollMax = Math.max(1, destinations.size() - visibleCount());
            int top = listTop + 5 + ((track - thumb) * listOffset) / scrollMax;
            g.fill(trackX, top, trackX + 2, top + thumb, TEAL);
        }
    }

    private DetailGeometry detailGeometry(int x, int width, boolean overlay) {
        // In full-width detail mode, reclaim the toolbar's empty height.
        int top = overlay ? py + 58 : listTop;
        return DetailGeometry.layout(x, width, top, listBottom, editMode);
    }

    private void renderDetails(GuiGraphicsExtractor g, int mx, int my, int x, int w, boolean overlay) {
        Destination d = DestinationCatalog.BY_ID.get(selectedId);
        if (d == null) return;
        WarpState.Entry e = state.get(d);
        DetailGeometry geo = detailGeometry(x, w, overlay);
        DetailGeometry.Rect panel = geo.panel;
        DetailGeometry.Rect body = geo.body;
        int inX = x + 12;
        int safeW = Math.max(96, w - 24);
        int top = panel.y();

        g.fill(panel.x(), top, panel.x() + panel.width(), top + panel.height(), PANEL);
        text(g, "LOCATION / 地点详情", inX, top + 5, TEAL, false);
        if (overlay) {
            drawButton(g, geo.back.x(), geo.back.y(), geo.back.width(), geo.back.height(),
                    "返回", MUTED, geo.back.contains(mx, my), false);
        }
        // The detail header is bilingual, just like the original destination list.
        int nameW = Math.max(30, safeW - 101);
        scaled(g, trim(d.zh(), nameW, 1.24f), inX, top + 19, 1.24f, WHITE);
        text(g, trim(d.en(), safeW - 104, 1), inX, top + 34, MUTED, false);
        int pillX = inX + safeW - 92;
        smallPill(g, pillX, top + 22, 92, 17,
                statusLabel(e.availability), statusColor(e.availability));
        g.fill(inX, top + 45, inX + safeW, top + 46, LINE);

        // All 48 guides are displayed in-place. Their first line is the Wiki's
        // Obtaining method, not merely a link; requirements follow in the same scroll pane.
        List<DetailLine> lines = detailLines(d, safeW, e.favorite);
        int contentHeight = 0;
        for (DetailLine line : lines) contentHeight += line.height();
        int viewport = body.height();
        detailMaxScroll = Math.max(0, contentHeight - viewport);
        detailScroll = clamp(detailScroll, 0, detailMaxScroll);
        if (viewport > 0) {
            g.enableScissor(body.x(), body.y(), body.x() + body.width(), body.y() + viewport);
            int lineY = body.y() - detailScroll + 2;
            for (DetailLine line : lines) {
                if (lineY + line.height() > body.y() && lineY < body.y() + viewport) {
                    if (line.scale() == 1) {
                        renderAnnotatedLine(g, line.value(), body.x(), lineY, line.color(),
                                mx, my, body);
                    } else {
                        scaled(g, line.value(), body.x(), lineY, line.scale(), line.color());
                    }
                }
                lineY += line.height();
            }
            g.disableScissor();
            if (detailMaxScroll > 0 && viewport > 13) {
                int barX = body.x() + body.width() - 2;
                g.fill(barX, body.y(), barX + 2, body.y() + viewport, LINE);
                int thumb = Math.max(10, viewport * viewport / Math.max(1, contentHeight));
                int thumbY = body.y() + (viewport - thumb) * detailScroll / detailMaxScroll;
                g.fill(barX, thumbY, barX + 2, thumbY + thumb, TEAL);
            }
        }

        if (editMode) {
            drawDetailButton(g, geo.favorite, e.favorite ? "取消收藏" : "加入收藏", GOLD,
                    mx, my, e.favorite);
            drawDetailButton(g, geo.availability, "状态：" + e.availability.text,
                    statusColor(e.availability), mx, my, false);
            drawDetailButton(g, geo.up, "↑ 上移", WHITE, mx, my, false);
            drawDetailButton(g, geo.down, "↓ 下移", WHITE, mx, my, false);
        }

        drawDetailButton(g, geo.wiki,
                geo.compactActions ? "百科 ↗ 查看原文" : WikiLinks.buttonFor(d),
                GOLD, mx, my, false);
        boolean canWarp = canWarp(e.availability);
        String buttonText = switch (e.availability) {
            case AVAILABLE -> "传送";
            case UNKNOWN -> "尝试传送 · 待确认";
            case LOCKED -> "尝试传送 · 未解锁";
            case DISABLED -> "不可用";
        };
        drawDetailButton(g, geo.warp, buttonText, statusColor(e.availability),
                mx, my, canWarp);
    }

    private void drawDetailButton(GuiGraphicsExtractor g, DetailGeometry.Rect rect, String label,
                                  int tint, int mx, int my, boolean active) {
        drawButton(g, rect.x(), rect.y(), rect.width(), rect.height(), label, tint,
                rect.contains(mx, my), active);
    }

    private record DetailLine(String value, int color, int height, float scale) {}

    private List<DetailLine> detailLines(Destination d, int safeW, boolean favorite) {
        DestinationGuides.Guide guide = DestinationGuides.get(d);
        List<DetailLine> lines = new ArrayList<>();
        lines.add(new DetailLine("获取方式", GOLD, 17, 1));
        for (String line : wrapText(ChineseTerminology.localize(guide.method()), safeW - 8))
            lines.add(new DetailLine(line, GOLD, 14, 1));
        lines.add(new DetailLine("", WHITE, 4, 1));
        for (String line : wrapText(ChineseTerminology.localize(guide.obtaining()), safeW - 8))
            lines.add(new DetailLine(line, WHITE, 13, 1));
        lines.add(new DetailLine("", MUTED, 9, 1));
        lines.add(new DetailLine("解锁条件", GOLD, 17, 1));
        for (String line : wrapText(ChineseTerminology.localize(guide.requirements()), safeW - 8))
            lines.add(new DetailLine(line, MUTED, 13, 1));
        lines.add(new DetailLine("", MUTED, 9, 1));
        for (String line : wrapText("区域：" + d.region().zh + "  ·  /" + d.command(), safeW - 8))
            lines.add(new DetailLine(line, d.region().color, 13, 1));
        if (favorite) lines.add(new DetailLine("★ 已收藏", GOLD, 15, 1));
        lines.add(new DetailLine("", MUTED, 8, 1));
        for (String line : wrapText("来源：空岛生存百科（中文整理；点击百科查看英文原文）", safeW - 8))
            lines.add(new DetailLine(line, MUTED, 13, 1));
        return lines;
    }

    /** Keep translated item names whole at line boundaries so every tooltip stays precise. */
    private List<String> wrapText(String value, int width) {
        int maxW = Math.max(25, width);
        List<String> result = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (ChineseTerminology.Segment segment : ChineseTerminology.segments(value)) {
            String token = segment.text();
            if (segment.english() != null && font.width(token) <= maxW) {
                if (!line.isEmpty() && font.width(line.toString() + token) > maxW) {
                    result.add(line.toString());
                    line.setLength(0);
                }
                line.append(token);
                continue;
            }
            // Commands and prose are never translated; split only to fit the viewport.
            for (int cp : token.codePoints().toArray()) {
                if (cp == '\n') {
                    result.add(line.toString());
                    line.setLength(0);
                    continue;
                }
                String part = new String(Character.toChars(cp));
                if (!line.isEmpty() && font.width(line.toString() + part) > maxW) {
                    result.add(line.toString());
                    line.setLength(0);
                }
                line.append(part);
            }
        }
        if (!line.isEmpty()) result.add(line.toString());
        return result;
    }

    /** Draw each translated name individually, detecting precisely which name is hovered. */
    private void renderAnnotatedLine(GuiGraphicsExtractor g, String source, int x, int y, int color,
                                     int mx, int my, DetailGeometry.Rect clip) {
        int cursor = x;
        for (ChineseTerminology.Segment token : ChineseTerminology.segments(source)) {
            text(g, token.text(), cursor, y, color, false);
            int w = font.width(token.text());
            if (token.english() != null && clip.contains(mx, my)
                    && hit(mx, my, cursor, y, w, 10)) {
                hoveredEnglish = token.english();
                g.fill(cursor, y + 9, cursor + w, y + 10, GOLD);
            }
            cursor += w;
        }
    }

    /** Mouse-following English hint. It is never placed outside the game window. */
    private void renderEnglishTooltip(GuiGraphicsExtractor g, int mx, int my) {
        if (hoveredEnglish == null || hoveredEnglish.isBlank()) return;
        String label = hoveredEnglish;
        int available = Math.max(80, width - 20);
        label = trim(label, Math.min(300, available - 16), 1);
        int boxW = font.width(label) + 16;
        int boxH = 22;
        int x = clamp(mx + 13, 4, Math.max(4, width - boxW - 4));
        int y = my - 27;
        if (y < 4) y = Math.min(height - boxH - 4, my + 14);
        y = clamp(y, 4, Math.max(4, height - boxH - 4));
        g.fill(x - 1, y - 1, x + boxW + 1, y + boxH + 1, LINE);
        g.fill(x, y, x + boxW, y + boxH, 0xFF0A1720);
        g.fill(x, y, x + 3, y + boxH, GOLD);
        text(g, label, x + 9, y + 7, WHITE, false);
    }

    private void renderFooter(GuiGraphicsExtractor g, int mx, int my, List<Destination> list) {
        g.fill(px + 15, footerTop, px + pw - 15, footerTop + 1, LINE);
        String footer = "筛选结果 " + list.size() + "/" + DestinationCatalog.ALL.size()
                + (editMode ? "  ·  编辑状态" : "  ·  滚轮浏览");
        text(g, trim(footer, Math.max(24, pw - 306), 1), px + 19, footerTop + 14, MUTED, false);
        int translateX = translationButtonX();
        drawButton(g, translateX, footerTop + 6, translationButtonWidth(), 24, "译名管理",
                GOLD, hit(mx, my, translateX, footerTop + 6, translationButtonWidth(), 24), false);
        int bx = editButtonX();
        drawButton(g, bx, footerTop + 6, editButtonWidth(), 24, editMode ? "✓ 完成编辑" : "✎ 编辑模式",
                editMode ? GOLD : TEAL, hit(mx, my, bx, footerTop + 6, editButtonWidth(), 24), editMode);
    }

    private int editButtonWidth() { return pw >= 405 ? 124 : 88; }
    private int translationButtonWidth() { return pw >= 405 ? 121 : 96; }
    private int editButtonX() { return px + pw - 15 - editButtonWidth(); }
    private int translationButtonX() { return editButtonX() - 8 - translationButtonWidth(); }

    private void drawButton(GuiGraphicsExtractor g, int x, int y, int w, int h, String title,
                            int color, boolean hovered, boolean active) {
        if (w <= 0 || h <= 0) return;
        g.fill(x, y, x + w, y + h, active ? 0xFF315359 : hovered ? HOVER : CARD);
        g.fill(x, y + h - 1, x + w, y + h, active ? color : LINE);
        String t = trim(title, w - 8, 1);
        text(g, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2, color, false);
    }

    private void drawActionChip(GuiGraphicsExtractor g, int x, int y, int w, int h,
                                WarpState.Availability availability, boolean hovered) {
        g.fill(x, y, x + w, y + h, hovered ? HOVER : 0xFF223640);
        g.fill(x, y + h - 1, x + w, y + h, statusColor(availability));
        String label = trim(actionLabel(availability), w - 6, 1);
        text(g, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, statusColor(availability), false);
    }

    private void smallPill(GuiGraphicsExtractor g, int x, int y, int w, int h, String value, int color) {
        g.fill(x, y, x + w, y + h, 0xFF223640);
        g.fill(x, y, x + 2, y + h, color);
        String shortened = trim(value, w - 8, 1);
        text(g, shortened, x + (w - font.width(shortened)) / 2, y + (h - 8) / 2, color, false);
    }

    private void text(GuiGraphicsExtractor g, String s, int x, int y, int color, boolean shadow) {
        g.text(font, s, x, y, color, shadow);
    }

    private void scaled(GuiGraphicsExtractor g, String s, int x, int y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.text(font, s, 0, 0, color, false);
        g.pose().popMatrix();
    }

    private String trim(String s, int maxPixels, float scale) {
        if (maxPixels <= 2) return "";
        if (font.width(s) * scale <= maxPixels) return s;
        String ellipsis = "…";
        StringBuilder b = new StringBuilder();
        for (int cp : s.codePoints().toArray()) {
            String candidate = b.toString() + new String(Character.toChars(cp)) + ellipsis;
            if (font.width(candidate) * scale > maxPixels) break;
            b.appendCodePoint(cp);
        }
        return b + ellipsis;
    }

    private int listColumns() {
        if (mainW >= 740) return 3;
        if (mainW >= 380) return 2;
        return 1;
    }

    private int cardWidth() {
        int cols = listColumns();
        return (mainW - 12 - (cols - 1) * CARD_GAP) / cols;
    }

    private int visibleGridRows() {
        return Math.max(1, (listBottom - listTop - 10) / (CARD_H + CARD_GAP));
    }

    private int visibleCount() {
        return visibleGridRows() * listColumns();
    }

    private boolean canWarp(WarpState.Availability availability) {
        // Even a previously LOCKED location may be retried to verify a new unlock.
        // DISABLED remains an explicit user block (or an unavailable destination).
        return availability != WarpState.Availability.DISABLED;
    }

    private String actionLabel(WarpState.Availability availability) {
        return switch (availability) {
            case AVAILABLE -> "传送";
            case UNKNOWN -> "待确认";
            case LOCKED -> "尝试";
            case DISABLED -> "不可用";
        };
    }

    private String statusLabel(WarpState.Availability availability) {
        return switch (availability) {
            case AVAILABLE -> "可传送";
            case UNKNOWN -> "待确认";
            case LOCKED -> "未解锁";
            case DISABLED -> "不可用";
        };
    }

    private int statusColor(WarpState.Availability availability) {
        return switch (availability) {
            case AVAILABLE -> TEAL;
            case UNKNOWN -> GOLD;
            case LOCKED -> LOCKED;
            case DISABLED -> MUTED;
        };
    }

    private static boolean hit(double x, double y, int bx, int by, int bw, int bh) {
        return bw > 0 && bh > 0 && x >= bx && x < bx + bw && y >= by && y < by + bh;
    }

    private static int clamp(int value, int a, int b) {
        return Math.max(a, Math.min(b, value));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();

        if (hit(mx, my, translationButtonX(), footerTop + 6, translationButtonWidth(), 24)) {
            dropdownOpen = false;
            if (minecraft != null) minecraft.gui.setScreen(new TranslationScreen(this));
            return true;
        }
        if (hit(mx, my, editButtonX(), footerTop + 6, editButtonWidth(), 24)) {
            editMode = !editMode;
            dropdownOpen = false;
            detailsOverlay = false;
            WarpConfig.save(state);
            return true;
        }

        if (handleDropdownClick(mx, my)) return true;

        if (detailW == 0 && detailsOverlay) {
            if (detailGeometry(mainX, mainW, true).back.contains(mx, my)) {
                detailsOverlay = false;
                return true;
            }
            if (handleDetailClick(mx, my, mainX, mainW)) return true;
            return super.mouseClicked(event, doubleClick);
        }

        for (int i = 0; i < WarpState.SortMode.values().length; i++) {
            int x = controlSortX + i * (sortBtnW + 4);
            if (hit(mx, my, x, sortY, sortBtnW, CONTROL_H)) {
                state.sortMode = WarpState.SortMode.values()[i];
                listOffset = 0;
                WarpConfig.save(state);
                return true;
            }
        }
        if (hit(mx, my, filterX, filterY, filterW, CONTROL_H)) {
            statusFilter = statusFilter == null ? WarpState.Availability.AVAILABLE
                    : switch (statusFilter) {
                        case AVAILABLE -> WarpState.Availability.LOCKED;
                        case LOCKED -> WarpState.Availability.DISABLED;
                        case DISABLED -> WarpState.Availability.UNKNOWN;
                        case UNKNOWN -> null;
                    };
            listOffset = 0;
            return true;
        }

        if (detailW > 0 && handleDetailClick(mx, my, detailX, detailW)) return true;

        if (hit(mx, my, mainX, listTop, mainW, listBottom - listTop)) {
            List<Destination> destinations = visible();
            int cols = listColumns();
            int cardW = cardWidth();
            for (int index = listOffset; index < destinations.size() && index < listOffset + visibleCount(); index++) {
                int local = index - listOffset;
                int row = local / cols;
                int col = local % cols;
                int x = mainX + 6 + col * (cardW + CARD_GAP);
                int y = listTop + 6 + row * (CARD_H + CARD_GAP);
                if (!hit(mx, my, x, y, cardW, CARD_H)) continue;
                Destination d = destinations.get(index);
                WarpState.Entry entry = state.get(d);
                int actionW = Math.min(72, cardW / 2 - 8);
                int actionX = x + cardW - actionW - 8;
                if (!editMode && hit(mx, my, actionX, y + 30, actionW, 11) && canWarp(entry.availability)) {
                    selectedId = d.id();
                    teleportSelected();
                    return true;
                }
                boolean alreadySelected = selectedId.equals(d.id());
                selectedId = d.id();
                if (!alreadySelected) detailScroll = 0;
                if (!editMode && doubleClick && alreadySelected) teleportSelected();
                else if (detailW == 0) detailsOverlay = true;
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean handleDetailClick(double mx, double my, int panelX, int panelW) {
        Destination d = DestinationCatalog.BY_ID.get(selectedId);
        if (d == null) return false;
        WarpState.Entry e = state.get(d);
        DetailGeometry geo = detailGeometry(panelX, panelW, detailW == 0);
        if (geo.wiki.contains(mx, my)) {
            openWiki(d);
            return true;
        }
        if (geo.warp.contains(mx, my) && canWarp(e.availability)) {
            teleportSelected();
            return true;
        }
        if (!editMode) return false;

        if (geo.favorite.contains(mx, my)) {
            state.toggleFavorite(d);
            WarpConfig.save(state);
            return true;
        }
        if (geo.availability.contains(mx, my)) {
            state.cycleAvailability(d);
            WarpConfig.save(state);
            return true;
        }
        List<Destination> visible = visible();
        if (geo.up.contains(mx, my)) {
            state.move(d, -1, visible);
            WarpConfig.save(state);
            return true;
        }
        if (geo.down.contains(mx, my)) {
            state.move(d, 1, visible);
            WarpConfig.save(state);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (dropdownOpen) {
            if (hit(x, y, dropdownX(), dropdownY(), dropdownWidth(), dropdownHeight())) {
                dropdownOffset = clamp(dropdownOffset + (scrollY > 0 ? -1 : 1), 0,
                        Math.max(0, dropdownTotal() - dropdownRows()));
            }
            return true;
        }
        if ((detailW > 0 && hit(x, y, detailX, listTop, detailW, listBottom - listTop))
                || (detailsOverlay && detailGeometry(mainX, mainW, true).panel.contains(x, y))) {
            detailScroll = clamp(detailScroll + (scrollY > 0 ? -24 : 24), 0, detailMaxScroll);
            return true;
        }
        if (hit(x, y, mainX, listTop, mainW, listBottom - listTop) && !detailsOverlay) {
            int step = Math.max(1, listColumns());
            listOffset = clamp(listOffset + (scrollY > 0 ? -step : step), 0,
                    Math.max(0, visible().size() - visibleCount()));
            listOffset -= listOffset % step;
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    private void openWiki(Destination d) {
        // Fixed, verified HTTPS Wiki URLs; open the user's default web browser.
        try {
            Util.getPlatform().openUri(WikiLinks.pageFor(d));
        } catch (RuntimeException ex) {
            if (minecraft != null && minecraft.player != null)
                minecraft.player.sendSystemMessage(Component.literal(
                        "[SkyWarp] 无法打开浏览器，请手动访问：" + WikiLinks.pageFor(d)));
        }
    }

    private void teleportSelected() {
        Destination d = DestinationCatalog.BY_ID.get(selectedId);
        if (d == null || minecraft == null || minecraft.player == null) return;
        WarpState.Availability status = state.get(d).availability;
        if (!canWarp(status)) return;
        if (minecraft.getConnection() == null || minecraft.isLocalServer()) {
            minecraft.player.sendSystemMessage(Component.literal("[SkyWarp] 只能在多人游戏中使用传送。"));
            return;
        }
        String serverAddress = minecraft.getCurrentServer() == null ? null : minecraft.getCurrentServer().ip;
        boolean recognized = SkyBlockAccess.isHypixelAddress(serverAddress) || hasSkyBlockSidebar();
        if (!recognized) {
            minecraft.player.sendSystemMessage(Component.literal(
                    "[SkyWarp] 未识别到 Hypixel / SkyBlock 计分板，已取消传送。请检查是否在 SkyBlock 世界。"));
            return;
        }
        // Register before sending, because a server denial may arrive almost immediately.
        SkyWarpClient.beginWarp(d.id(), minecraft);
        try {
            minecraft.getConnection().sendCommand(d.command());
            onClose();
        } catch (RuntimeException ex) {
            SkyWarpClient.warpTracker.cancel();
            minecraft.player.sendSystemMessage(Component.literal(
                    "[SkyWarp] 传送命令发送失败；未修改地点解锁状态。"));
        }
    }

    private boolean hasSkyBlockSidebar() {
        if (minecraft == null || minecraft.level == null) return false;
        for (DisplaySlot slot : DisplaySlot.values()) {
            if (slot == DisplaySlot.LIST || slot == DisplaySlot.BELOW_NAME) continue;
            Objective objective = minecraft.level.getScoreboard().getDisplayObjective(slot);
            if (objective != null && SkyBlockAccess.isSkyBlockTitle(objective.getDisplayName().getString())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        WarpConfig.save(state);
        super.onClose();
    }
}
