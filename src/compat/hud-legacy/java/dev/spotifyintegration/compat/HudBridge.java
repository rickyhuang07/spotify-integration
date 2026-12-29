package dev.spotifyintegration.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.DrawContext;

public final class HudBridge {
    private HudBridge() {}

    @SuppressWarnings("deprecation")
    public static void register(Consumer<DrawContext> renderer) {
        HudRenderCallback.EVENT.register((context, tickCounter) -> renderer.accept(context));
    }
}
