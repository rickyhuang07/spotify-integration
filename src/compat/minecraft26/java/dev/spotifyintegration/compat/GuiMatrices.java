package dev.spotifyintegration.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** GUI transforms for Minecraft 26.1.1. */
public final class GuiMatrices {
    private GuiMatrices() {}

    public static void push(GuiGraphicsExtractor context, int x, int y, float scale) {
        var matrices = context.pose();
        matrices.pushMatrix();
        matrices.translate((float) x, (float) y);
        matrices.scale(scale, scale);
    }

    public static void pop(GuiGraphicsExtractor context) { context.pose().popMatrix(); }
}
