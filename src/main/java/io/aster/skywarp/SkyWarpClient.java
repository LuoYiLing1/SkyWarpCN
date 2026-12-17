package io.aster.skywarp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;

/** Lightweight, client-only entry point. No mixins and no Skyblocker/ModernUI hard dependency. */
public final class SkyWarpClient implements ClientModInitializer {
    public static WarpState state;
    public static final WarpOutcomeTracker warpTracker = new WarpOutcomeTracker();

    /** Always use elapsed monotonic time, not the in-game clock. */
    private static long timeMs() { return System.nanoTime() / 1_000_000L; }

    /** Register a pending warp only after successfully validating the target server. */
    public static void beginWarp(String id, net.minecraft.client.Minecraft client) {
        if (client.player == null || client.level == null) return;
        warpTracker.begin(id, client.level,
                client.player.getX(), client.player.getY(), client.player.getZ(), timeMs());
    }

    private static void applyOutcome(WarpOutcomeTracker.Verdict verdict, net.minecraft.client.Minecraft client) {
        if (verdict == null || state == null) return;
        Destination destination = DestinationCatalog.BY_ID.get(verdict.destinationId());
        if (destination == null) return;
        boolean changed = state.applyAutomaticResult(destination, verdict.result());
        if (changed) {
            WarpConfig.save(state);
            if (client.player != null) {
                String result = verdict.result() == WarpOutcomeTracker.Result.SUCCESS ? "已解锁" : "未解锁";
                client.player.sendSystemMessage(Component.literal(
                        "[SkyWarp] " + destination.zh() + " → " + result + "（状态已自动保存）"));
            }
        }
    }
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("skywarp_cn", "travel"));

    @Override
    public void onInitializeClient() {
        state = WarpConfig.load();
        TranslationConfig.load();
        KeyMapping open = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.skywarp_cn.open", InputConstants.Type.KEYSYM, InputConstants.KEY_K, CATEGORY));
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            // The callback fires for system/game messages, including Hypixel's red denial line.
            // Never classify arbitrary player chat as server feedback.
            String serverText = message.getString();
            net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
            client.execute(() -> applyOutcome(warpTracker.serverMessage(serverText, timeMs()), client));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> warpTracker.cancel());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.level != null) {
                applyOutcome(warpTracker.tick(client.level,
                        client.player.getX(), client.player.getY(), client.player.getZ(), timeMs()), client);
            }
            while (open.consumeClick()) {
                if (client.player != null && client.gui.screen() instanceof WarpScreen == false) {
                    client.gui.setScreen(new WarpScreen());
                }
            }
        });
    }
}
