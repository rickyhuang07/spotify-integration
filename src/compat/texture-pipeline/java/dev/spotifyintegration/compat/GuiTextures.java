package dev.spotifyintegration.compat;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class GuiTextures {
    private GuiTextures() {}

    public static void drawAlbum(DrawContext context, Identifier texture) {
        context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, 12, 26, 0, 0, 44, 44, 64, 64, 64, 64);
    }
}
