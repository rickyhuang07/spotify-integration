package dev.spotifyintegration.compat;

import net.minecraft.client.gui.DrawContext;

/** Minecraft 1.21.6+ uses a two-dimensional GUI matrix stack. */
public final class GuiMatrices {
    private GuiMatrices() {}

    public static void push(DrawContext context, int x, int y, float scale) {
        var matrices = context.getMatrices();
        matrices.pushMatrix();
        matrices.translate((float) x, (float) y);
        matrices.scale(scale, scale);
    }

    public static void pop(DrawContext context) { context.getMatrices().popMatrix(); }
}
