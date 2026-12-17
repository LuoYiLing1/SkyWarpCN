package io.aster.skywarp;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Pure Java data model, independent of Minecraft and the rendering engine. */
public final class WarpState {
    public enum Availability {
        AVAILABLE("已解锁", 0xFF75D7AE),
        UNKNOWN("待确认", 0xFFE6C782),
        LOCKED("未解锁", 0xFFE9A47A),
        DISABLED("不可用", 0xFF9CA8B6);

        public final String text;
        public final int color;
        Availability(String text, int color) { this.text = text; this.color = color; }
        public Availability next() {
            return switch (this) {
                case UNKNOWN -> AVAILABLE;
                case AVAILABLE -> LOCKED;
                case LOCKED -> DISABLED;
                case DISABLED -> UNKNOWN;
            };
        }
    }
    public enum SortMode {
        AREA("地点关系"), STATUS("可用优先"), CUSTOM("我的顺序");
        public final String label;
        SortMode(String label) { this.label = label; }
    }

    public static final class Entry {
        public boolean favorite;
        public Availability availability;
        public int order;
        private Entry(Destination d, int order) {
            this.favorite = false;
            this.availability = d.unobtainable() ? Availability.DISABLED
                    : d.defaultAvailable() ? Availability.AVAILABLE : Availability.UNKNOWN;
            this.order = order;
        }
    }

    private final Map<String, Entry> entries = new HashMap<>();
    public SortMode sortMode = SortMode.AREA;

    public WarpState() {
        int index = 0;
        for (Destination d : DestinationCatalog.ALL) entries.put(d.id(), new Entry(d, index++));
    }

    public Entry get(Destination dest) { return entries.get(dest.id()); }
    public Entry get(String id) { return entries.get(id); }

    public List<Destination> view(Destination.Region region, boolean favoritesOnly, Availability filter, String query) {
        String q = query == null ? "" : query.strip().toLowerCase(Locale.ROOT);
        List<Destination> results = new ArrayList<>();
        for (Destination d : DestinationCatalog.ALL) {
            Entry item = get(d);
            if (region != null && d.region() != region) continue;
            if (favoritesOnly && !item.favorite) continue;
            if (filter != null && item.availability != filter) continue;
            if (!q.isEmpty() && !d.zh().toLowerCase(Locale.ROOT).contains(q)
                    && !d.en().toLowerCase(Locale.ROOT).contains(q)
                    && !d.command().toLowerCase(Locale.ROOT).contains(q)) continue;
            results.add(d);
        }
        results.sort(ordering());
        return results;
    }

    public Comparator<Destination> ordering() {
        Comparator<Destination> comp = Comparator.comparingInt((Destination d) -> get(d).favorite ? 0 : 1);
        if (sortMode == SortMode.AREA) {
            comp = comp.thenComparingInt(d -> d.region().ordinal());
            comp = comp.thenComparingInt(d -> get(d).availability.ordinal());
        } else if (sortMode == SortMode.STATUS) {
            comp = comp.thenComparingInt(d -> get(d).availability.ordinal());
            comp = comp.thenComparingInt(d -> d.region().ordinal());
        }
        return comp.thenComparingInt(d -> get(d).order).thenComparing(Destination::id);
    }

    public void toggleFavorite(Destination d) { get(d).favorite = !get(d).favorite; }
    public void cycleAvailability(Destination d) { get(d).availability = get(d).availability.next(); }

    /** Automatic observations never override a verified AVAILABLE state on a denial. */
    public boolean applyAutomaticResult(Destination d, WarpOutcomeTracker.Result result) {
        Entry entry = get(d);
        if (result == WarpOutcomeTracker.Result.SUCCESS) {
            if (entry.availability == Availability.AVAILABLE || entry.availability == Availability.DISABLED)
                return false;
            entry.availability = Availability.AVAILABLE;
            return true;
        }
        if (result == WarpOutcomeTracker.Result.NOT_UNLOCKED
                && entry.availability == Availability.UNKNOWN) {
            entry.availability = Availability.LOCKED;
            return true;
        }
        return false;
    }

    /** Swap adjacent user-defined positions. Caller may filter by area/search beforehand. */
    public boolean move(Destination d, int direction, List<Destination> visible) {
        if (direction != 1 && direction != -1) return false;
        List<Destination> sameBucket = new ArrayList<>();
        for (Destination other : visible) {
            if (get(other).favorite == get(d).favorite) sameBucket.add(other);
        }
        // When starting from area/status sort, persist the currently visible order
        // before swapping positions. Otherwise the up/down arrow could move a different row.
        if (sortMode != SortMode.CUSTOM) {
            List<Integer> ranks = sameBucket.stream().map(other -> get(other).order).sorted().toList();
            for (int i = 0; i < sameBucket.size(); i++) get(sameBucket.get(i)).order = ranks.get(i);
        }
        int from = sameBucket.indexOf(d);
        int to = from + direction;
        if (from < 0 || to < 0 || to >= sameBucket.size()) return false;
        Entry src = get(d);
        Entry dst = get(sameBucket.get(to));
        int previous = src.order;
        src.order = dst.order;
        dst.order = previous;
        sortMode = SortMode.CUSTOM;
        return true;
    }
}
