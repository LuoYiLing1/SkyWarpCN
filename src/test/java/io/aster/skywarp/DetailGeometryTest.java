package io.aster.skywarp;

/** Standalone, no external test framework required. */
public final class DetailGeometryTest {
    private static void expect(boolean ok, String reason) {
        if (!ok) throw new AssertionError(reason);
    }
    public static void main(String[] args) {
        int checked = 0;
        for (int panelHeight : new int[]{156, 190, 244, 278, 340, 455}) {
            for (int panelWidth : new int[]{220, 244, 360, 688}) {
                for (boolean edit : new boolean[]{false, true}) {
                    DetailGeometry g = DetailGeometry.layout(30, panelWidth, 65, 65 + panelHeight, edit);
                    String size = panelWidth + "x" + panelHeight + (edit ? " edit" : " normal");
                    expect(g.body.height() > 0, "Body vanished: " + size);
                    expect(g.body.y() + g.body.height() <= Math.min(g.wiki.y(), g.warp.y()),
                            "Obtaining text overlaps action buttons: " + size);
                    expect(g.body.y() >= g.panel.y(), "Body starts outside panel: " + size);
                    expect(g.wiki.y() + g.wiki.height() <= g.panel.y() + g.panel.height(),
                            "Wiki button out of bounds: " + size);
                    expect(g.warp.y() + g.warp.height() <= g.panel.y() + g.panel.height(),
                            "Warp button out of bounds: " + size);
                    expect(!g.wiki.contains(g.warp.x() + g.warp.width() / 2.0, g.warp.y() + 12),
                            "Wiki overlaps warp center: " + size);
                    if (edit) {
                        expect(g.body.y() + g.body.height() <= g.favorite.y(),
                                "Obtaining text overlaps edit controls: " + size);
                        expect(g.down.y() + g.down.height() <= Math.min(g.wiki.y(), g.warp.y()),
                                "Edit controls overlap action buttons: " + size);
                    }
                    checked++;
                }
            }
        }
        for (Destination d : DestinationCatalog.ALL) {
            DestinationGuides.Guide guide = DestinationGuides.get(d);
            expect(!guide.method().isBlank(), "Method missing: " + d.id());
            expect(!guide.obtaining().isBlank(), "Obtaining missing: " + d.id());
            expect(!guide.requirements().isBlank(), "Requirements missing: " + d.id());
            expect(guide.wikiUrl().startsWith("https://hypixelskyblock.minecraft.wiki/w/"),
                    "Wiki link missing: " + d.id());
        }
        expect(DestinationGuides.get("mines").obtaining().contains("250"), "Dwarven 250 commissions");
        expect(DestinationGuides.get("mines").obtaining().contains("10,000"), "Rusty price");
        expect(DestinationGuides.get("forge").obtaining().contains("25,000"), "Forge crafting cost");
        System.out.println("PASS: " + checked + " detail layout cases; "
                + DestinationCatalog.ALL.size() + " destination Obtaining guides");
    }
}
