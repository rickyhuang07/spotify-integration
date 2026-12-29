package dev.spotifyintegration.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class HudBridge {
    private HudBridge() {}

    public static void register(Consumer<DrawContext> renderer) {
        HudElementRegistry.addLast(Identifier.of("spotify_integration", "hud"),
                (context, tickCounter) -> renderer.accept(context));
    }
}
