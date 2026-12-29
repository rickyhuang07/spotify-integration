package dev.spotifyintegration.compat;

import net.minecraft.client.gui.DrawContext;

/** Minecraft 1.21–1.21.5 uses the three-dimensional GUI matrix stack. */
public final class GuiMatrices {
    private GuiMatrices() {}

    public static void push(DrawContext context, int x, int y, float scale) {
        var matrices = context.getMatrices();
        matrices.push();
        matrices.translate(x, y, 0);
        matrices.scale(scale, scale, 1);
    }

    public static void pop(DrawContext context) { context.getMatrices().pop(); }
}
