package dev.spotifyintegration.compat;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class GuiTextures {
    private GuiTextures() {}

    public static void drawAlbum(GuiGraphicsExtractor context, Identifier texture) {
        context.blit(RenderPipelines.GUI_TEXTURED, texture, 12, 26, 0, 0, 44, 44, 64, 64, 64, 64);
    }
}
