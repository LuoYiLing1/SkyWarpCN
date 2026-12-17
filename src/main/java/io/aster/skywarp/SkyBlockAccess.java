package io.aster.skywarp;

import java.util.Locale;

/** Small, dependency-free helpers for recognizing a SkyBlock session. */
public final class SkyBlockAccess {
    private SkyBlockAccess() {}

    /** Recognizes official Hypixel domains, including optional port and trailing DNS dot. */
    public static boolean isHypixelAddress(String address) {
        if (address == null || address.isBlank()) return false;
        String host = address.strip().toLowerCase(Locale.ROOT);
        // A single colon denotes a port suffix for normal DNS hostnames.
        int colon = host.lastIndexOf(':');
        if (colon > 0 && host.indexOf(':') == colon) host = host.substring(0, colon);
        while (host.endsWith(".")) host = host.substring(0, host.length() - 1);
        return host.equals("hypixel.net") || host.endsWith(".hypixel.net");
    }

    /** SkyBlock scoreboard headings can be styled, space-padded or translated. */
    public static boolean isSkyBlockTitle(String title) {
        if (title == null || title.isBlank()) return false;
        String normalized = title.replaceAll("(?i)§[0-9A-FK-OR]", "")
                .replaceAll("[\\p{Z}\\s]+", "")
                .toUpperCase(Locale.ROOT);
        return normalized.contains("SKYBLOCK") || normalized.contains("空岛生存");
    }
}
