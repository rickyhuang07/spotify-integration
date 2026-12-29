package dev.spotifyintegration.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class GuiTextures {
    private GuiTextures() {}

    public static void drawAlbum(DrawContext context, Identifier texture) {
        context.drawTexture(texture, 12, 26, 44, 44, 0, 0, 64, 64, 64, 64);
    }
}
