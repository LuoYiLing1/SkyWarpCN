package io.aster.skywarp;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Separate UTF-8 editable dictionary. Only overrides are stored; packaged defaults stay intact.
 * A corrupted or absent config never prevents the main SkyWarp GUI from launching.
 */
public final class TranslationConfig {
    private TranslationConfig() {}

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("skywarp-cn-translations.properties");
    }

    public static void load() {
        Map<String, String> overrides = new LinkedHashMap<>();
        Path file = path();
        if (Files.isRegularFile(file)) {
            Properties properties = new Properties();
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                properties.load(reader);
                for (String english : properties.stringPropertyNames()) {
                    overrides.put(english, properties.getProperty(english));
                }
            } catch (Exception exception) {
                System.err.println("[SkyWarp CN] Cannot read translations: " + exception);
            }
        }
        ChineseTerminology.replaceOverrides(overrides);
    }

    public static boolean save() {
        Properties properties = new Properties();
        for (Map.Entry<String, String> e : ChineseTerminology.customOverrides().entrySet()) {
            properties.setProperty(e.getKey(), e.getValue());
        }
        Path file = path();
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                properties.store(out, "SkyWarp CN - English original -> customized Chinese translation");
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ignored) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[SkyWarp CN] Cannot save translations: " + e);
            return false;
        }
    }
}
