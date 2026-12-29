package dev.spotifyintegration.compat;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class HudBridge {
    private HudBridge() {}

    public static void register(Consumer<GuiGraphicsExtractor> renderer) {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("spotify_integration", "hud"),
                (context, tickCounter) -> renderer.accept(context));
    }
}
