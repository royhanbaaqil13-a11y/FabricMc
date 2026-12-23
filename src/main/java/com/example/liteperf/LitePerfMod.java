package com.example.liteperf;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class LitePerfMod implements ClientModInitializer {
    private static KeyBinding gcKeyBinding;
    private static long lastGcTime = 0;

    @Override
    public void onInitializeClient() {
        gcKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.liteperf.trigger_gc",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.liteperf.perf"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }
            while (gcKeyBinding.wasPressed()) {
                long now = System.currentTimeMillis();
                if (now - lastGcTime < 3000) {
                    client.player.sendMessage(Text.literal("§e[LitePerf] §7Tunggu sebentar sebelum GC lagi."), true);
                    continue;
                }
                lastGcTime = now;
                Runtime rt = Runtime.getRuntime();
                long beforeMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
                System.gc();
                long afterMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
                client.player.sendMessage(
                        Text.literal("§a[LitePerf] §fGC: §e" + beforeMb + "MB §7-> §a" + afterMb + "MB"),
                        true
                );
            }
        });

        HudRenderCallback.EVENT.register((DrawContext drawContext, float tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client == null || client.options.debugEnabled) {
                return;
            }
            TextRenderer renderer = client.textRenderer;
            Runtime rt = Runtime.getRuntime();
            long usedMb = (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L);
            long maxMb = rt.maxMemory() / (1024L * 1024L);
            int fps = client.getCurrentFps();

            String line1 = "FPS: " + fps;
            String line2 = "RAM: " + usedMb + "/" + maxMb + "MB";

            drawContext.fill(4, 4, 118, 28, 0x80000000);
            drawContext.drawTextWithShadow(renderer, line1, 8, 7, 0xFFFFFF);
            drawContext.drawTextWithShadow(renderer, line2, 8, 17, 0xA0FFA0);
        });
    }
}
