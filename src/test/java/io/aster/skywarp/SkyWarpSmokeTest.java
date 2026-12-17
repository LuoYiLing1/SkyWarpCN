package io.aster.skywarp;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Standalone no-JUnit smoke test; run with a Java classpath from an IDE or offline harness. */
public final class SkyWarpSmokeTest {
    private static void require(boolean check, String message) {
        if (!check) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        require(DestinationCatalog.ALL.size() >= 45, "Destinations missing");
        Set<String> ids = new HashSet<>();
        for (Destination d : DestinationCatalog.ALL) {
            require(ids.add(d.id()), "Duplicate ID: " + d.id());
            require(d.command().startsWith("warp "), "Invalid command: " + d.id());
            require(!d.zh().isBlank() && !d.en().isBlank(), "Missing name: " + d.id());
            require(!d.requirement().isBlank(), "Missing requirements: " + d.id());
        }
        require(ids.size() == DestinationCatalog.BY_ID.size(), "Catalog index inconsistency");
        WarpState state = new WarpState();
        Destination home = DestinationCatalog.BY_ID.get("home");
        Destination museum = DestinationCatalog.BY_ID.get("museum");
        Destination removed = DestinationCatalog.BY_ID.get("scarleton");
        require(DestinationGuides.size() == DestinationCatalog.ALL.size(), "All destinations need guides");
        for (Destination dest : DestinationCatalog.ALL) {
            DestinationGuides.Guide guide = DestinationGuides.get(dest);
            require(!guide.method().isBlank() && !guide.obtaining().isBlank() && !guide.requirements().isBlank(),
                    "Incomplete guide: " + dest.id());
            require(WikiLinks.pageFor(dest).startsWith("https://hypixelskyblock.minecraft.wiki/w/"),
                    "Missing per-destination Wiki URL: " + dest.id());
        }
        require(WikiLinks.pageFor(home).contains("Private_Island"), "Home Wiki page");
        require(WikiLinks.pageFor(museum).contains("Travel_Scroll_to_Museum"), "Museum Wiki page");
        require(WikiLinks.pageFor(DestinationCatalog.BY_ID.get("mines")).endsWith("Travel_Scroll_to_Dwarven_Mines"),
                "Dwarven Mines Wiki page");
        require(DestinationGuides.get("mines").obtaining().contains("250"), "Dwarven commission milestone");
        require(DestinationGuides.get("mines").obtaining().contains("10,000"), "Dwarven Rusty repurchase cost");
        require(state.get(home).availability == WarpState.Availability.AVAILABLE, "Home status");
        require(state.get(museum).availability == WarpState.Availability.UNKNOWN, "Museum must not auto-unlock");
        require(state.get(removed).availability == WarpState.Availability.DISABLED, "Unobtainable status");
        state.toggleFavorite(removed);
        require(state.view(null, false, null, "").getFirst() == removed, "Favorites must be first");
        state.cycleAvailability(museum);
        require(state.get(museum).availability == WarpState.Availability.AVAILABLE, "Unknown -> Available");
        List<Destination> hubs = state.view(Destination.Region.HUB, false, null, "");
        require(hubs.size() >= 10, "Area filter");
        require(state.view(null, false, null, "MuseUm").contains(museum), "English search");
        require(state.view(null, false, null, "博物馆").contains(museum), "Chinese search");
        require(state.view(null, false, WarpState.Availability.DISABLED, "").contains(DestinationCatalog.BY_ID.get("wasteland")), "Unavailable filter");
        Destination target = hubs.get(2);
        require(state.move(target, 1, hubs), "Move down from AREA mode");
        require(state.sortMode == WarpState.SortMode.CUSTOM, "Moving should enable custom order");
        WarpConfig.save(state);
        WarpState restored = WarpConfig.load();
        require(restored.get(removed).favorite, "Favorites were not saved");
        require(restored.get(museum).availability == WarpState.Availability.AVAILABLE, "Availability was not saved");
        require(restored.sortMode == WarpState.SortMode.CUSTOM, "Sorting was not saved");
        require(SkyBlockAccess.isHypixelAddress("mc.hypixel.net:25565"), "Official address with port");
        require(SkyBlockAccess.isHypixelAddress("HYPIXEL.NET."), "Official DNS trailing dot");
        require(!SkyBlockAccess.isHypixelAddress("hypixel.net.evil.example"), "Fake hostname");
        require(!SkyBlockAccess.isHypixelAddress("example.org"), "Unrelated hostname");
        require(SkyBlockAccess.isSkyBlockTitle("SKYBLOCK"), "English sidebar");
        require(SkyBlockAccess.isSkyBlockTitle("§6SKY BLOCK"), "Styled/spaced sidebar");
        require(SkyBlockAccess.isSkyBlockTitle("空岛生存"), "Chinese sidebar");
        require(!SkyBlockAccess.isSkyBlockTitle("BED WARS"), "Unrelated sidebar");
        System.out.println("SKYWARP SMOKE TEST PASS: " + DestinationCatalog.ALL.size() + " destinations; sorting, filtering, favorites, status, config persistence");
    }
}
