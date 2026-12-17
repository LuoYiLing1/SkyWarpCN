package io.aster.skywarp;

/** Shared layout calculation for drawing and handling clicks in the detail panel. */
final class DetailGeometry {
    record Rect(int x, int y, int width, int height) {
        boolean contains(double px, double py) {
            return width > 0 && height > 0 && px >= x && px < x + width && py >= y && py < y + height;
        }
    }

    final Rect panel;
    final Rect back;
    final Rect body;
    final Rect wiki;
    final Rect warp;
    final Rect favorite;
    final Rect availability;
    final Rect up;
    final Rect down;
    final boolean compactActions;

    private DetailGeometry(Rect panel, Rect back, Rect body, Rect wiki, Rect warp,
                           Rect favorite, Rect availability, Rect up, Rect down,
                           boolean compactActions) {
        this.panel = panel;
        this.back = back;
        this.body = body;
        this.wiki = wiki;
        this.warp = warp;
        this.favorite = favorite;
        this.availability = availability;
        this.up = up;
        this.down = down;
        this.compactActions = compactActions;
    }

    static DetailGeometry layout(int x, int width, int top, int bottom, boolean editing) {
        int insideX = x + 12;
        int insideW = Math.max(96, width - 24);
        int panelH = Math.max(0, bottom - top);
        boolean compact = panelH < 330;
        int actionY = bottom - 33;

        Rect wiki;
        Rect warp;
        if (compact) {
            int half = (insideW - 6) / 2;
            wiki = new Rect(insideX, actionY, half, 25);
            warp = new Rect(insideX + half + 6, actionY, insideW - half - 6, 25);
        } else {
            wiki = new Rect(insideX, actionY - 24, insideW, 19);
            warp = new Rect(insideX, actionY, insideW, 25);
        }
        int actionsTop = Math.min(wiki.y(), warp.y());
        int editY = actionsTop - 42;
        int half = (insideW - 6) / 2;
        Rect fav = new Rect(insideX, editY, half, 17);
        Rect availability = new Rect(insideX + half + 6, editY, insideW - half - 6, 17);
        Rect up = new Rect(insideX, editY + 20, half, 17);
        Rect down = new Rect(insideX + half + 6, editY + 20, insideW - half - 6, 17);

        int contentTop = top + 49;
        int contentBottom = (editing ? editY : actionsTop) - 7;
        Rect body = new Rect(insideX, contentTop, insideW, Math.max(0, contentBottom - contentTop));
        Rect back = new Rect(x + width - 71, top + 6, 58, 18);
        return new DetailGeometry(new Rect(x, top, width, panelH), back, body,
                wiki, warp, fav, availability, up, down, compact);
    }
}
