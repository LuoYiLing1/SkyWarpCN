package io.aster.skywarp;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** UTF-8 saved preferences. Uses no SkyBlock API tokens or player credentials. */
public final class WarpConfig {
    private WarpConfig() {}
    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("skywarp-cn.properties");
    }

    public static WarpState load() {
        WarpState state = new WarpState();
        Properties properties = new Properties();
        if (Files.isRegularFile(path())) {
            try (Reader input = Files.newBufferedReader(path(), StandardCharsets.UTF_8)) {
                properties.load(input);
            } catch (Exception e) {
                System.err.println("[SkyWarp CN] Cannot read preferences: " + e.getMessage());
            }
        }
        try {
            state.sortMode = WarpState.SortMode.valueOf(properties.getProperty("sort", "AREA"));
        } catch (IllegalArgumentException ignored) { state.sortMode = WarpState.SortMode.AREA; }
        for (Destination dest : DestinationCatalog.ALL) {
            WarpState.Entry entry = state.get(dest);
            String prefix = "warp." + dest.id() + ".";
            entry.favorite = Boolean.parseBoolean(properties.getProperty(prefix + "favorite", "false"));
            try {
                entry.availability = WarpState.Availability.valueOf(properties.getProperty(prefix + "availability", entry.availability.name()));
            } catch (IllegalArgumentException ignored) { /* Future versions may rename statuses. */ }
            try {
                entry.order = Integer.parseInt(properties.getProperty(prefix + "order", Integer.toString(entry.order)));
            } catch (NumberFormatException ignored) { /* Keep default. */ }
        }
        return state;
    }

    public static void save(WarpState state) {
        Properties properties = new Properties();
        properties.setProperty("sort", state.sortMode.name());
        for (Destination dest : DestinationCatalog.ALL) {
            WarpState.Entry entry = state.get(dest);
            String prefix = "warp." + dest.id() + ".";
            properties.setProperty(prefix + "favorite", Boolean.toString(entry.favorite));
            properties.setProperty(prefix + "availability", entry.availability.name());
            properties.setProperty(prefix + "order", Integer.toString(entry.order));
        }
        Path file = path();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (Writer output = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                properties.store(output, "SkyWarp CN - location state / favorites / custom order");
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            System.err.println("[SkyWarp CN] Cannot save preferences: " + e.getMessage());
        }
    }
}
