package io.aster.skywarp;

import java.util.Locale;

/**
 * Correlates a single user-triggered /warp with server feedback or a plausible teleport.
 * Pure Java so it can be tested without a running Minecraft client.
 *
 * This is deliberately conservative: sending the command is not success. A server denial
 * wins when received; a world change, a large position discontinuity, or an explicit
 * server success message can confirm a warp. Ambiguous responses never change a status.
 */
public final class WarpOutcomeTracker {
    public enum Result { SUCCESS, NOT_UNLOCKED, NONE }
    public record Verdict(String destinationId, Result result) {}

    public static final long TIMEOUT_MS = 12_000L;
    private static final double MIN_JUMP_SQUARED = 24.0 * 24.0;

    private String destinationId;
    private Object originalWorld;
    private double lastX, lastY, lastZ;
    private long startedAt;

    public void begin(String id, Object world, double x, double y, double z, long nowMs) {
        destinationId = id;
        originalWorld = world;
        lastX = x;
        lastY = y;
        lastZ = z;
        startedAt = nowMs;
    }

    public boolean isPending() { return destinationId != null; }

    public void cancel() {
        destinationId = null;
        originalWorld = null;
    }

    /** Hypixel message text (not translated into an arbitrary localization key). */
    public Verdict serverMessage(String message, long nowMs) {
        if (!isPending()) return null;
        if (expired(nowMs)) { cancel(); return null; }
        String s = normalize(message);
        if (unlockedDenial(s)) return finish(Result.NOT_UNLOCKED);
        if (explicitTeleportSuccess(s)) return finish(Result.SUCCESS);
        return null;
    }

    /** Invoked on the client tick while the original /warp command is pending. */
    public Verdict tick(Object currentWorld, double x, double y, double z, long nowMs) {
        if (!isPending()) return null;
        if (expired(nowMs)) { cancel(); return null; }
        if (currentWorld == null) return null;
        if (originalWorld != null && currentWorld != originalWorld)
            return finish(Result.SUCCESS);

        double dx = x - lastX;
        double dy = y - lastY;
        double dz = z - lastZ;
        lastX = x;
        lastY = y;
        lastZ = z;
        if (dx * dx + dy * dy + dz * dz >= MIN_JUMP_SQUARED)
            return finish(Result.SUCCESS);
        return null;
    }

    private boolean expired(long nowMs) {
        return nowMs - startedAt > TIMEOUT_MS || nowMs < startedAt;
    }

    private Verdict finish(Result result) {
        Verdict verdict = new Verdict(destinationId, result);
        cancel();
        return verdict;
    }

    private static String normalize(String message) {
        if (message == null) return "";
        return message.toLowerCase(Locale.ROOT)
                .replaceAll("§[0-9a-fk-or]", "")
                .replaceAll("\\s+", " ").trim();
    }

    /** Require warp-specific text; a random locked quest/plot must not relabel the warp. */
    public static boolean unlockedDenial(String s) {
        s = normalize(s);
        return s.contains("you haven't unlocked this fast travel destination")
                || s.contains("you have not unlocked this fast travel destination")
                || s.contains("warp not unlocked")
                || s.contains("this warp is not unlocked")
                || s.contains("haven't unlocked this location yet")
                || s.contains("you haven't unlocked this warp")
                || s.contains("传送点尚未解锁")
                || s.contains("尚未解锁此传送点")
                || s.contains("尚未解锁该快速传送");
    }

    /** Only unmistakable past-tense success, not 'Warping to server...' progress text. */
    public static boolean explicitTeleportSuccess(String s) {
        s = normalize(s);
        return s.startsWith("you have been teleported to ")
                || s.startsWith("you were successfully warped to ")
                || s.startsWith("successfully warped to ")
                || s.startsWith("successfully teleported to ")
                || s.startsWith("已成功传送至")
                || s.startsWith("成功传送至");
    }
}
